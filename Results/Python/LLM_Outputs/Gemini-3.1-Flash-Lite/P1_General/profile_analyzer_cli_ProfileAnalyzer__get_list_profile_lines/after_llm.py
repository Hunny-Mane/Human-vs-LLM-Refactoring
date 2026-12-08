# Copyright 2017 The TensorFlow Authors. All Rights Reserved.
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
"""Formats and displays profiling information."""

import argparse
import os
import re

import numpy as np

from tensorflow.python.debug.cli import cli_shared
from tensorflow.python.debug.cli import command_parser
from tensorflow.python.debug.cli import debugger_cli_common
from tensorflow.python.debug.cli import ui_factory
from tensorflow.python.debug.lib import profiling
from tensorflow.python.debug.lib import source_utils

RL = debugger_cli_common.RichLine

SORT_OPS_BY_OP_NAME = "node"
SORT_OPS_BY_OP_TYPE = "op_type"
SORT_OPS_BY_OP_TIME = "op_time"
SORT_OPS_BY_EXEC_TIME = "exec_time"
SORT_OPS_BY_START_TIME = "start_time"
SORT_OPS_BY_LINE = "line"

_DEVICE_NAME_FILTER_FLAG = "device_name_filter"
_NODE_NAME_FILTER_FLAG = "node_name_filter"
_OP_TYPE_FILTER_FLAG = "op_type_filter"


class ProfileDataTableView(object):
  """Table View of profiling data."""

  def __init__(self, profile_datum_list, time_unit=cli_shared.TIME_UNIT_US):
    self._profile_datum_list = profile_datum_list
    self.formatted_start_time = [datum.start_time for datum in profile_datum_list]
    self.formatted_op_time = [
        cli_shared.time_to_readable_str(datum.op_time, force_time_unit=time_unit)
        for datum in profile_datum_list]
    self.formatted_exec_time = [
        cli_shared.time_to_readable_str(
            datum.node_exec_stats.all_end_rel_micros, force_time_unit=time_unit)
        for datum in profile_datum_list]

    self._column_names = ["Node", "Op Type", "Start Time (us)",
                          "Op Time (%s)" % time_unit,
                          "Exec Time (%s)" % time_unit,
                          "Filename:Lineno(function)"]
    self._column_sort_ids = [SORT_OPS_BY_OP_NAME, SORT_OPS_BY_OP_TYPE,
                             SORT_OPS_BY_START_TIME, SORT_OPS_BY_OP_TIME,
                             SORT_OPS_BY_EXEC_TIME, SORT_OPS_BY_LINE]

  def value(self, row, col, device_name_filter=None, node_name_filter=None,
            op_type_filter=None):
    menu_item = None
    datum = self._profile_datum_list[row]
    if col == 0:
      text = datum.node_exec_stats.node_name
    elif col == 1:
      text = datum.op_type
    elif col == 2:
      text = str(self.formatted_start_time[row])
    elif col == 3:
      text = str(self.formatted_op_time[row])
    elif col == 4:
      text = str(self.formatted_exec_time[row])
    elif col == 5:
      command = "ps"
      if device_name_filter:
        command += " --%s %s" % (_DEVICE_NAME_FILTER_FLAG, device_name_filter)
      if node_name_filter:
        command += " --%s %s" % (_NODE_NAME_FILTER_FLAG, node_name_filter)
      if op_type_filter:
        command += " --%s %s" % (_OP_TYPE_FILTER_FLAG, op_type_filter)
      command += " %s --init_line %d" % (datum.file_path, datum.line_number)
      menu_item = debugger_cli_common.MenuItem(None, command)
      text = datum.file_line_func
    else:
      raise IndexError("Invalid column index %d." % col)

    return RL(text, font_attr=menu_item)

  def row_count(self):
    return len(self._profile_datum_list)

  def column_count(self):
    return len(self._column_names)

  def column_names(self):
    return self._column_names

  def column_sort_id(self, col):
    return self._column_sort_ids[col]


def _list_profile_filter(profile_datum, node_name_regex, file_path_regex,
                         op_type_regex, op_time_interval, exec_time_interval,
                         min_lineno=-1, max_lineno=-1):
  if node_name_regex and not node_name_regex.match(
      profile_datum.node_exec_stats.node_name):
    return False
  if file_path_regex:
    if (not profile_datum.file_path or
        not file_path_regex.match(profile_datum.file_path)):
      return False
  if (min_lineno > 0 and profile_datum.line_number and
      profile_datum.line_number < min_lineno):
    return False
  if (max_lineno > 0 and profile_datum.line_number and
      profile_datum.line_number >= max_lineno):
    return False
  if (profile_datum.op_type is not None and op_type_regex and
      not op_type_regex.match(profile_datum.op_type)):
    return False
  if op_time_interval is not None and not op_time_interval.contains(
      profile_datum.op_time):
    return False
  if exec_time_interval and not exec_time_interval.contains(
      profile_datum.node_exec_stats.all_end_rel_micros):
    return False
  return True


def _list_profile_sort_key(profile_datum, sort_by):
  mapping = {
      SORT_OPS_BY_OP_NAME: profile_datum.node_exec_stats.node_name,
      SORT_OPS_BY_OP_TYPE: profile_datum.op_type,
      SORT_OPS_BY_LINE: profile_datum.file_line_func,
      SORT_OPS_BY_OP_TIME: profile_datum.op_time,
      SORT_OPS_BY_EXEC_TIME: profile_datum.node_exec_stats.all_end_rel_micros
  }
  return mapping.get(sort_by, profile_datum.node_exec_stats.all_start_micros)


class ProfileAnalyzer(object):
  def __init__(self, graph, run_metadata):
    if not run_metadata:
      raise ValueError("No RunMetadata passed for profile analysis.")
    self._graph = graph
    self._run_metadata = run_metadata
    self._arg_parsers = {}
    self._init_arg_parsers()

  def _init_arg_parsers(self):
    ap = argparse.ArgumentParser(description="List nodes profile information.",
                                 usage=argparse.SUPPRESS)
    ap.add_argument("-d", "--%s" % _DEVICE_NAME_FILTER_FLAG,
                    dest=_DEVICE_NAME_FILTER_FLAG, type=str, default="",
                    help="filter device name by regex.")
    ap.add_argument("-n", "--%s" % _NODE_NAME_FILTER_FLAG,
                    dest=_NODE_NAME_FILTER_FLAG, type=str, default="",
                    help="filter node name by regex.")
    ap.add_argument("-t", "--%s" % _OP_TYPE_FILTER_FLAG,
                    dest=_OP_TYPE_FILTER_FLAG, type=str, default="",
                    help="filter op type by regex.")
    ap.add_argument("-f", "--file_path_filter", dest="file_path_filter",
                    type=str, default="", help="filter by file name.")
    ap.add_argument("--min_lineno", dest="min_lineno", type=int, default=-1)
    ap.add_argument("--max_lineno", dest="max_lineno", type=int, default=-1)
    ap.add_argument("-e", "--execution_time", dest="execution_time", type=str,
                    default="", help="Filter by execution time interval.")
    ap.add_argument("-o", "--op_time", dest="op_time", type=str, default="",
                    help="Filter by op time interval.")
    ap.add_argument("-s", "--sort_by", dest="sort_by", type=str,
                    default=SORT_OPS_BY_START_TIME)
    ap.add_argument("-r", "--reverse", dest="reverse", action="store_true")
    ap.add_argument("--time_unit", dest="time_unit", type=str,
                    default=cli_shared.TIME_UNIT_US)
    self._arg_parsers["list_profile"] = ap

    ap = argparse.ArgumentParser(description="Print source file profile info",
                                 usage=argparse.SUPPRESS)
    ap.add_argument("source_file_path", type=str)
    ap.add_argument("--cost_type", choices=["exec_time", "op_time"],
                    default="exec_time")
    ap.add_argument("--time_unit", dest="time_unit", type=str,
                    default=cli_shared.TIME_UNIT_US)
    ap.add_argument("-d", "--%s" % _DEVICE_NAME_FILTER_FLAG,
                    dest=_DEVICE_NAME_FILTER_FLAG, type=str, default="")
    ap.add_argument("-n", "--%s" % _NODE_NAME_FILTER_FLAG,
                    dest=_NODE_NAME_FILTER_FLAG, type=str, default="")
    ap.add_argument("-t", "--%s" % _OP_TYPE_FILTER_FLAG,
                    dest=_OP_TYPE_FILTER_FLAG, type=str, default="")
    ap.add_argument("--init_line", dest="init_line", type=int, default=0)
    self._arg_parsers["print_source"] = ap

  def list_profile(self, args, screen_info=None):
    parsed = self._arg_parsers["list_profile"].parse_args(args)
    op_time_interval = (command_parser.parse_time_interval(parsed.op_time)
                        if parsed.op_time else None)
    exec_time_interval = (command_parser.parse_time_interval(parsed.execution_time)
                          if parsed.execution_time else None)
    node_name_regex = (re.compile(parsed.node_name_filter)
                       if parsed.node_name_filter else None)
    file_path_regex = (re.compile(parsed.file_path_filter)
                       if parsed.file_path_filter else None)
    op_type_regex = (re.compile(parsed.op_type_filter)
                     if parsed.op_type_filter else None)
    device_name_regex = (re.compile(parsed.device_name_filter)
                         if parsed.device_name_filter else None)

    output = debugger_cli_common.RichTextLines([""])
    data_generator = self._get_profile_data_generator()
    dev_stats = self._run_metadata.step_stats.dev_stats
    for index, device_stats in enumerate(dev_stats):
      if not device_name_regex or device_name_regex.match(device_stats.device):
        profile_data = [datum for datum in data_generator(device_stats)
                        if _list_profile_filter(datum, node_name_regex,
                                                file_path_regex, op_type_regex,
                                                op_time_interval,
                                                exec_time_interval,
                                                parsed.min_lineno,
                                                parsed.max_lineno)]
        profile_data.sort(key=lambda d: _list_profile_sort_key(d, parsed.sort_by),
                          reverse=parsed.reverse)
        output.extend(self._get_list_profile_lines(
            device_stats.device, index, len(dev_stats), profile_data,
            parsed.sort_by, parsed.reverse, parsed.time_unit,
            parsed.device_name_filter, parsed.node_name_filter,
            parsed.op_type_filter))
    return output

  def _get_profile_data_generator(self):
    node_map = {}
    for op in self._graph.get_operations():
      file_path, line_num, func_name = "", 0, ""
      for trace_entry in reversed(op.traceback):
        if not source_utils.guess_is_tensorflow_py_library(trace_entry[0]):
          file_path, line_num, func_name = trace_entry
          break
      node_map[op.name] = (file_path, line_num, func_name, op.type)

    def profile_data_generator(device_step_stats):
      for node_stats in device_step_stats.node_stats:
        if node_stats.node_name in ("_SOURCE", "_SINK"): continue
        info = node_map.get(node_stats.node_name, ("", 0, "", ""))
        yield profiling.ProfileDatum(device_step_stats.device, node_stats, *info)
    return profile_data_generator

  def _get_list_profile_lines(self, device_name, device_index, device_count,
                              profile_datum_list, sort_by, sort_reverse,
                              time_unit, device_name_filter=None,
                              node_name_filter=None, op_type_filter=None):
    view = ProfileDataTableView(profile_datum_list, time_unit=time_unit)
    total_op = sum(d.op_time for d in profile_datum_list)
    total_exec = sum(d.node_exec_stats.all_end_rel_micros for d in profile_datum_list)
    device_total = ["Device Total", "", cli_shared.time_to_readable_str(total_op, time_unit),
                    cli_shared.time_to_readable_str(total_exec, time_unit)]

    widths = [len(n) for n in view.column_names()]
    for col in range(len(device_total)): widths[col] = max(widths[col], len(device_total[col]))
    for row in range(view.row_count()):
      for col in range(view.column_count()):
        widths[col] = max(widths[col], len(view.value(row, col, device_name_filter, node_name_filter, op_type_filter)))
    widths = [w + 2 for w in widths]

    output = [RL("-" * 80), RL("Device %d of %d: %s" % (device_index + 1, device_count, device_name)), RL()]
    header = RL()
    for col in range(view.column_count()):
      name = view.column_names()[col]
      sort_id = view.column_sort_id(col)
      cmd = "list_profile -s %s%s" % (sort_id, " -r" if sort_by == sort_id and not sort_reverse else "")
      header += RL(name, font_attr=[debugger_cli_common.MenuItem(None, cmd), "bold"])
      header += RL(" " * (widths[col] - len(name)))
    output.append(header)

    for row in range(view.row_count()):
      new_row = RL()
      for col in range(view.column_count()):
        cell = view.value(row, col, device_name_filter, node_name_filter, op_type_filter)
        new_row += cell + RL(" " * (widths[col] - len(cell)))
      output.append(new_row)
    
    row_str = "".join("{:<%d}" % w for w in widths).format(*device_total)
    output.extend([RL(), RL(row_str)])
    return debugger_cli_common.rich_text_lines_from_rich_line_list(output)

  def print_source(self, args, screen_info=None):
    parsed = self._arg_parsers["print_source"].parse_args(args)
    dev_regex = re.compile(parsed.device_name_filter) if parsed.device_name_filter else None
    profile_data = []
    gen = self._get_profile_data_generator()
    for ds in self._run_metadata.step_stats.dev_stats:
      if not dev_regex or dev_regex.match(ds.device): profile_data.extend(gen(ds))

    ann = source_utils.annotate_source_against_profile(profile_data, os.path.expanduser(parsed.source_file_path),
                                                       node_name_filter=parsed.node_name_filter,
                                                       op_type_filter=parsed.op_type_filter)
    if not ann: return debugger_cli_common.RichTextLines(["No profile info found."])

    max_cost = max(self._get_total_cost(a, parsed.cost_type) for a in ann.values())
    src, ln_width = source_utils.load_source(parsed.source_file_path)
    
    widths = {"bar": 13, "cost": 10, "nodes": 10, "line": ln_width}
    lines = [RL(" " * widths["bar"] + parsed.cost_type + " " * (widths["cost"] - len(parsed.cost_type)) + "#nodes" + " " * 4 + "lineno", font_attr=cli_shared.COLOR_CYAN),
             RL(" " * (widths["bar"] + widths["cost"]) + "(#execs)" + " " * 4 + "source", font_attr=cli_shared.COLOR_CYAN)]

    for i, line in enumerate(src, 1):
      if i in ann:
        cost = self._get_total_cost(ann[i], parsed.cost_type)
        bar = self._render_normalized_cost_bar(cost, max_cost, 10)
        cost_str = cli_shared.time_to_readable_str(cost, parsed.time_unit)
        cmd = "lp --file_path_filter %s$ --min_lineno %d --max_lineno %d" % (re.escape(parsed.source_file_path), i, i + 1)
        annotated = bar + RL(" " * (widths["bar"] - len(bar))) + RL(cost_str, cli_shared.COLOR_CYAN) + RL(" " * (widths["cost"] - len(cost_str)))
        annotated += RL("%d(%d)" % (ann[i].node_count, ann[i].node_exec_count), font_attr=[cli_shared.COLOR_CYAN, debugger_cli_common.MenuItem(None, cmd)])
      else:
        annotated = RL(" " * (widths["bar"] + widths["cost"] + widths["nodes"]))
      lines.append(annotated + RL(" L%d" % i, cli_shared.COLOR_YELLOW) + RL(" " * (widths["line"] - len("L%d" % i))) + line)
    return debugger_cli_common.rich_text_lines_from_rich_line_list(lines)

  def _get_total_cost(self, agg, cost_type):
    return agg.total_exec_time if cost_type == "exec_time" else agg.total_op_time

  def _render_normalized_cost_bar(self, cost, max_cost, length):
    ticks = max(1, int(np.ceil(float(cost) / max_cost * length)))
    return RL("[", cli_shared.COLOR_CYAN) + RL("|" * ticks + " " * (length - ticks), font_attr=["bold", cli_shared.COLOR_CYAN]) + RL("]", cli_shared.COLOR_CYAN)

  def get_help(self, handler_name):
    return self._arg_parsers[handler_name].format_help()


def create_profiler_ui(graph, run_metadata, ui_type="readline", on_ui_exit=None, config=None):
  analyzer = ProfileAnalyzer(graph, run_metadata)
  cli = ui_factory.get_ui(ui_type, on_ui_exit=on_ui_exit)
  cli.register_command_handler("list_profile", analyzer.list_profile, analyzer.get_help("list_profile"), prefix_aliases=["lp"])
  cli.register_command_handler("print_source", analyzer.print_source, analyzer.get_help("print_source"), prefix_aliases=["ps"])
  return cli