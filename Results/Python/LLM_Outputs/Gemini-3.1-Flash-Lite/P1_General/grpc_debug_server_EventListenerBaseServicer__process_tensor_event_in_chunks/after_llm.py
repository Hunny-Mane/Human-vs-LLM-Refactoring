# Copyright 2016 The TensorFlow Authors. All Rights Reserved.
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#     http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
# ==============================================================================
"""gRPC debug server in Python."""
import collections
import json
import queue
import threading
import time
from concurrent import futures

import grpc

from tensorflow.core.debug import debug_service_pb2
from tensorflow.core.framework import graph_pb2
from tensorflow.python.debug.lib import debug_graphs
from tensorflow.python.debug.lib import debug_service_pb2_grpc
from tensorflow.python.platform import tf_logging as logging
from tensorflow.python.util import compat

DebugWatch = collections.namedtuple("DebugWatch",
                                    ["node_name", "output_slot", "debug_op"])


def _state_change(new_state, node_name, output_slot, debug_op):
    state_change = debug_service_pb2.EventReply.DebugOpStateChange()
    state_change.state = new_state
    state_change.node_name = node_name
    state_change.output_slot = output_slot
    state_change.debug_op = debug_op
    return state_change


class EventListenerBaseStreamHandler:
    """Per-stream handler of EventListener gRPC streams."""

    def on_core_metadata_event(self, event):
        raise NotImplementedError("on_core_metadata_event() is not implemented")

    def on_graph_def(self, graph_def, device_name, wall_time):
        raise NotImplementedError("on_graph_def() is not implemented")

    def on_value_event(self, event):
        raise NotImplementedError("on_value_event() is not implemented")


class EventListenerBaseServicer(debug_service_pb2_grpc.EventListenerServicer):
    """Base Python class for gRPC debug server."""

    def __init__(self, server_port, stream_handler_class):
        self._server_port = server_port
        self._stream_handler_class = stream_handler_class
        self._server_lock = threading.Lock()
        self._server_started = False
        self._stop_requested = False
        self._debug_ops_state_change_queue = queue.Queue()
        self._gated_grpc_debug_watches = set()
        self._breakpoints = set()

    def SendEvents(self, request_iterator, context):
        graph_def_chunks = {}
        tensor_chunks = {}
        stream_handler = None

        for event in request_iterator:
            if not stream_handler:
                stream_handler = self._stream_handler_class()

            if event.summary and event.summary.value:
                maybe_tensor_event = self._process_tensor_event_in_chunks(
                    event, tensor_chunks)
                if maybe_tensor_event:
                    reply = stream_handler.on_value_event(maybe_tensor_event)
                    yield self._process_debug_op_state_changes(reply)
            elif event.graph_def:
                maybe_graph_def, device, wall_time = (
                    self._process_encoded_graph_def_in_chunks(
                        event, graph_def_chunks))
                if maybe_graph_def:
                    reply = stream_handler.on_graph_def(
                        maybe_graph_def, device, wall_time)
                    yield self._process_debug_op_state_changes(reply)
            elif event.log_message.message:
                reply = stream_handler.on_core_metadata_event(event)
                yield self._process_debug_op_state_changes(reply)

    def _process_debug_op_state_changes(self, event_reply=None):
        event_reply = event_reply or debug_service_pb2.EventReply()
        while not self._debug_ops_state_change_queue.empty():
            state_change = self._debug_ops_state_change_queue.get()
            key = (state_change.node_name, state_change.output_slot,
                   state_change.debug_op)
            state = state_change.state

            if state == debug_service_pb2.EventReply.DebugOpStateChange.READ_WRITE:
                logging.info("Adding breakpoint %s:%d:%s", *key)
                self._breakpoints.add(key)
            elif state == debug_service_pb2.EventReply.DebugOpStateChange.READ_ONLY:
                logging.info("Adding watchpoint %s:%d:%s", *key)
                self._breakpoints.discard(key)
            elif state == debug_service_pb2.EventReply.DebugOpStateChange.DISABLED:
                logging.info("Removing watchpoint/breakpoint: %s:%d:%s", *key)
                if key not in self._breakpoints:
                    logging.warn("Attempting to remove non-existent key: %s", key)
                self._breakpoints.discard(key)

            event_reply.debug_op_state_changes.add().CopyFrom(state_change)
        return event_reply

    def _process_tensor_event_in_chunks(self, event, tensor_chunks):
        value = event.summary.value[0]
        metadata = json.loads(compat.as_text(value.metadata.plugin_data.content))
        num_chunks = metadata["numChunks"]
        if num_chunks <= 1:
            return event

        key = f"{metadata['device']}_{value.node_name}_{int(event.wall_time)}"
        if key not in tensor_chunks:
            tensor_chunks[key] = [None] * num_chunks

        chunks = tensor_chunks[key]
        chunks[metadata["chunkIndex"]] = value.tensor if value.tensor.tensor_content else event

        if None not in chunks:
            if value.tensor.tensor_content:
                event.summary.value[0].tensor.tensor_content = b"".join(
                    c.tensor_content for c in chunks)
                del tensor_chunks[key]
                return event
            merged = chunks[0]
            for chunk in chunks[1:]:
                merged.summary.value[0].tensor.string_val.extend(
                    chunk.summary.value[0].tensor.string_val)
            return merged

    def _process_encoded_graph_def_in_chunks(self, event, graph_def_chunks):
        parts = event.graph_def.split(b"|", 3)
        key, idx, num = parts[0], int(parts[1]), int(parts[2])
        if key not in graph_def_chunks:
            graph_def_chunks[key] = [None] * num
        graph_def_chunks[key][idx] = parts[3]

        if all(graph_def_chunks[key]):
            _, device, wall_time = key.split(b",")
            graph_def = graph_pb2.GraphDef()
            graph_def.ParseFromString(b"".join(graph_def_chunks.pop(key)))
            self._process_graph_def(graph_def)
            return graph_def, device, int(wall_time)
        return None, None, None

    def _process_graph_def(self, graph_def):
        for node in graph_def.node:
            if debug_graphs.is_debug_node(node.name) and node.attr["gated_grpc"].b:
                name, slot, _, op = debug_graphs.parse_debug_node_name(node.name)
                self._gated_grpc_debug_watches.add(DebugWatch(name, slot, op))

    def run_server(self, blocking=True):
        with self._server_lock:
            if self._stop_requested or self._server_started:
                raise ValueError("Server state invalid for start")
            self.server = grpc.server(futures.ThreadPoolExecutor(max_workers=10),
                                      options=[("grpc.max_receive_message_length", -1),
                                               ("grpc.max_send_message_length", -1)])
            debug_service_pb2_grpc.add_EventListenerServicer_to_server(self, self.server)
            self.server.add_insecure_port(f"[::]:{self._server_port}")
            self.server.start()
            self._server_started = True

        if blocking:
            while not self._stop_requested:
                time.sleep(1.0)

    def stop_server(self, grace=1.0):
        with self._server_lock:
            if not self._server_started or self._stop_requested:
                raise ValueError("Server state invalid for stop")
            self._stop_requested = True
            return self.server.stop(grace=grace)

    def request_watch(self, node_name, output_slot, debug_op, breakpoint=False):
        state = (debug_service_pb2.EventReply.DebugOpStateChange.READ_WRITE if breakpoint
                 else debug_service_pb2.EventReply.DebugOpStateChange.READ_ONLY)
        self._debug_ops_state_change_queue.put(_state_change(state, node_name, output_slot, debug_op))

    def request_unwatch(self, node_name, output_slot, debug_op):
        self._debug_ops_state_change_queue.put(_state_change(
            debug_service_pb2.EventReply.DebugOpStateChange.DISABLED, node_name, output_slot, debug_op))

    @property
    def breakpoints(self):
        return self._breakpoints

    def gated_grpc_debug_watches(self):
        return list(self._gated_grpc_debug_watches)

    def SendTracebacks(self, request, context):
        return debug_service_pb2.EventReply()

    def SendSourceFiles(self, request, context):
        return debug_service_pb2.EventReply()