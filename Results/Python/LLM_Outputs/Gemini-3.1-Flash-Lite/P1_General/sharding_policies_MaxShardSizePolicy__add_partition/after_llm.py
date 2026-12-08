# Copyright 2023 The TensorFlow Authors. All Rights Reserved.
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
"""Checkpoint policies that determine how tensors are split into shards."""

import math
from typing import MutableSequence, Sequence, Optional, Tuple

from absl import logging

from tensorflow.python.checkpoint.sharding import sharding_util
from tensorflow.python.eager import context
from tensorflow.python.framework import dtypes
from tensorflow.python.framework import ops
from tensorflow.python.framework import tensor as tensor_lib
from tensorflow.python.framework import tensor_shape
from tensorflow.python.ops import array_ops
from tensorflow.python.ops import string_ops
from tensorflow.python.ops import variables
from tensorflow.python.trackable import base
from tensorflow.python.util import tf_export


@tf_export.tf_export("train.experimental.ShardByTaskPolicy")
class ShardByTaskPolicy(sharding_util.ShardingCallback):
  """Policy that splits tensors into shards based on their device spec task."""

  @property
  def description(self) -> str:
    return "Split tensors into shards based on their device spec task."

  def __call__(
      self,
      shardable_tensors: Sequence[sharding_util.ShardableTensor]
  ) -> Sequence[sharding_util.TensorSliceDict]:
    """Callback to split tensors into shards based on their device spec task."""
    tensors_by_task = {}

    for shardable_tensor in shardable_tensors:
      tensors_by_task.setdefault(shardable_tensor.checkpoint_key, {})[
          shardable_tensor.slice_spec] = shardable_tensor.tensor

    return [tensors_by_task]


_PartitionAxisAndSize = Tuple[int, int]
_OffsetAndShape = Tuple[Sequence[int], Sequence[int]]


@tf_export.tf_export("train.experimental.MaxShardSizePolicy")
class MaxShardSizePolicy(sharding_util.ShardingCallback):
  """Policy that splits tensors into shards with a max shard size."""

  def __init__(self, max_shard_size: int):
    self.max_shard_size = max_shard_size

  @property
  def description(self) -> str:
    return "Split tensors into shards with a max shard size."

  def _get_next_partition(
      self,
      shard_size_remaining: int,
      shape: tensor_shape.TensorShape,
      dtype_size: int,
      num_elems: int
  ) -> _PartitionAxisAndSize:
    if shape.rank is None or shape.rank == 0:
      return 0, math.inf

    min_axis, min_parts = 0, 0
    for axis in range(shape.rank):
      dim_val = shape.dims[axis].value
      bytes_per_slice = (num_elems // dim_val) * dtype_size
      slices_per_shard = max(1, math.floor(shard_size_remaining / bytes_per_slice))
      axis_parts = math.ceil(dim_val / slices_per_shard)
      
      if min_parts == 0 or axis_parts < min_parts:
        min_axis, min_parts = axis, int(axis_parts)
        
    return min_axis, math.ceil(int(shape[min_axis]) / min_parts)

  def _add_partition(
      self,
      root_shardable_tensor: sharding_util.ShardableTensor,
      dtype_size: int,
      working_tensor_offset: Sequence[int],
      part_axis_and_size: _PartitionAxisAndSize,
      shard_size_remaining: int,
      max_shard_size: int,
      tensors_by_shard: MutableSequence[sharding_util.TensorSliceDict],
      large_scalars: MutableSequence[sharding_util.TensorSliceDict],
  ) -> Tuple[Optional[int], Optional[_OffsetAndShape]]:
    root_tensor = root_shardable_tensor.tensor
    root_tensor_shape = root_shardable_tensor.shape
    checkpoint_key = root_shardable_tensor.checkpoint_key

    if root_tensor_shape.rank is None or root_tensor_shape.rank == 0:
      return None, (None, None)

    min_axis, part_size = part_axis_and_size
    slice_offset = list(working_tensor_offset)
    slice_shape = [root_tensor_shape[i] - slice_offset[i] for i in range(root_tensor_shape.rank)]
    slice_shape[min_axis] = part_size
    
    slice_size_in_bytes = int(math.prod(slice_shape)) * dtype_size
    with ops.device(root_shardable_tensor.device):
      tensor_slice = array_ops.slice(root_tensor, begin=slice_offset, size=slice_shape)
    
    slice_spec = variables.Variable.SaveSliceInfo(
        full_name=checkpoint_key,
        full_shape=root_tensor_shape,
        var_offset=slice_offset,
        var_shape=slice_shape).spec.strip()

    if slice_size_in_bytes > max_shard_size:
      logging.warning("Slice %s of tensor %s exceeds max shard size.", slice_spec, checkpoint_key)
      large_scalars.append({checkpoint_key: {slice_spec: tensor_slice}})
    elif slice_size_in_bytes > shard_size_remaining:
      return None, (None, None)
    else:
      if not tensors_by_shard or shard_size_remaining < 1:
        tensors_by_shard.append({})
        shard_size_remaining = max_shard_size
      tensors_by_shard[-1].setdefault(checkpoint_key, {})[slice_spec] = tensor_slice
      shard_size_remaining -= slice_size_in_bytes

    slice_offset[min_axis] += part_size
    remaining_shape = [root_tensor_shape[i] - slice_offset[i] for i in range(root_tensor_shape.rank)]
    return shard_size_remaining, (slice_offset, remaining_shape)

  def __call__(
      self, shardable_tensors: Sequence[sharding_util.ShardableTensor]
  ) -> Sequence[sharding_util.TensorSliceDict]:
    tensors_by_shard, large_scalars = [], []
    shard_size_remaining = self.max_shard_size

    for shardable_tensor in shardable_tensors:
      root_tensor, root_shape = shardable_tensor.tensor, shardable_tensor.shape
      dtype_size = dtypes.as_dtype(shardable_tensor.dtype).size
      total_size = root_shape.num_elements() * dtype_size

      if shardable_tensor.checkpoint_key == base.OBJECT_GRAPH_PROTO_KEY:
        total_size = 0
      elif shardable_tensor.dtype == dtypes.string:
        if not context.executing_eagerly():
          with ops.device(shardable_tensor.device):
            root_tensor = ops.get_default_session().run(root_tensor)
        sizes = [string_ops.string_length(e, unit="BYTE") for e in (root_tensor if root_shape.rank else [root_tensor])]
        sizes = [s.numpy() for s in sizes] if context.executing_eagerly() else ops.get_default_session().run(sizes)
        total_size, dtype_size = sum(sizes), max(sizes)

      if total_size > self.max_shard_size and (root_shape.rank is None or root_shape.rank == 0):
        large_scalars.append({shardable_tensor.checkpoint_key: {shardable_tensor.slice_spec: root_tensor}})
        continue

      working_offset, working_shape, working_size = [0] * root_shape.rank, root_shape, total_size
      while working_size > shard_size_remaining:
        part = self._get_next_partition(shard_size_remaining, working_shape, dtype_size, working_shape.num_elements())
        rem_size, rem_data = self._add_partition(shardable_tensor, dtype_size, working_offset, part, shard_size_remaining, self.max_shard_size, tensors_by_shard, large_scalars)
        if rem_size is None:
          tensors_by_shard.append({}); shard_size_remaining = self.max_shard_size
        else:
          working_offset, working_shape = rem_data
          working_size = int(math.prod(working_shape)) * dtype_size
          shard_size_remaining = rem_size

      if working_shape.num_elements() > 0:
        spec = variables.Variable.SaveSliceInfo(shardable_tensor.checkpoint_key, root_shape, working_offset, working_shape).spec.strip()
        if not tensors_by_shard: tensors_by_shard.append({})
        tensors_by_shard[-1].setdefault(shardable_tensor.checkpoint_key, {})[spec] = array_ops.slice(root_tensor, working_offset, working_shape)
        shard_size_remaining -= working_size

    return tensors_by_shard + large_scalars