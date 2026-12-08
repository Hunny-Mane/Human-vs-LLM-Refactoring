```
# Task: # Refactor ProfileAnalyzer._get_list_profile_lines  Refactor the `get_list_profile_lines` method in the `ProfileAnalyzer` class to be a stand alone, top level function. Name the new function `_get_list_profile_lines`, exactly the same name as the existing method. Update any existing `self._get_list_profile_lines` calls to work with the new `get_list_profile_lines` function.
# Step 1: Analyze the code smells. Step 2: Output the complete refactored Python code.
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
# limitations under the license.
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

SORT_OPS_BY_OP_NAME  = "node"
SORT_OPS_BY_OP_TYPE  = "op_type"
SORT_OPS_BY_OP_TIME  = "op_time"
SORT_OPS_BY_EXEC_TIME  = "exec_time"
SORT_OPS_BY_START_TIME  = "start_time"
SORT_OPS_BY_LINE  = "line"

_DEVICE_NAME_FILTER_FLAG  = "device_name_filter"
_NODE_NAME_FILTER_FLAG  = "node_name_filter"
_OP_TYPE_FILTER_FLAG  = "op_type_filter"


class ProfileDataTableView(object):
  """Table View of profiling data."""

  def __init__(self, profile_datum_list, time_unit=cli_shared.TIME_UNIT_US):
    """Constructor.

    Args:
      profile_datum_list: List of `ProfileDatum` objects.
      time_unit: must be in cli_shared.TIME_UNITS.
    """
    self._profile_datum_list  = profile_datum_list
    self.formatted_start_time  = [
        datum.start_time for datum in profile_datum_list]
    self.formatted_op_time  = [
        cli_shared.time_to_readable_str(datum.op_time,
                                        force_time_unit=time_unit)
        for datum in profile_datum_list]
    self.formatted_exec_time  = [
        cli_shared.time_to_readable_str(
            datum.node_exec_stats.all_end_rel_micros,
            force_time_unit=time_unit)
        for datum in profile_datum_list]

    self._column_names  = ["Node",
                           "Op Type",
                           "Start Time  (us)",
                           "Op Time  (%s)" % time_unit,
                           "Exec Time  (%s)" % time_unit,
                           "Filename:Lineno(function)"]
    self._column_sort_ids  = [SORT_OPS_BY_OP_NAME, SORT_OPS_BY_OP_TYPE,
                              SORT_OPS_BY_START_TIME, SORT_OPS_BY_OP_TIME,
                              SORT_OPS_BY_EXEC_TIME, SORT_OPS_BY_LINE]

  def value(self,
            row,
            col,
            device_name_filter=None,
            node_name_filter=None,
            op_type_filter=None):
    """Get the content of a cell of the table.

    Args:
      row: (int) row index.
      col: (int) column index.
      device_name_filter: Regular expression to filter by device name.
      node_name_filter: Regular expression to filter by node name.
      op_type_filter: Regular expression to filter by op type.

    Returns:
      A debuggre_cli_common.RichLine object representing the content of the
      cell, potentially with a clickable MenuItem.

    Raises:
      IndexError: if row index is out of range.
    """
    menu_item  = None
    if col == 0:
      text = self._profile_datum_list[row].node_exec_stats.node_name
    elif col == 1:
      text = self._profile_datum_list[row].op_type
    elif col == 2:
      text = str(self.formatted_start_time[row])
    elif col == 3:
      text = str(self.formatted_op_time[row])
    elif col == 4:
      text = str(self.formatted_exec_time[row])
    else:
      text = self._profile_datum_list[row].file_line_func
    if text:
      command = "ps"
      if device_name_filter:
        command +=  " --%s %s"  % (_DEVICE_NAME_FILTER_FLAG,
                                 device_name_filter)
      if node_name_filter:
        command +=  " --%s %s"  % (_NODE_NAME_FILTER_FLAG, node_name_filter)
      if op_type_filter:
        command +=  " --%s %s"  % (_OP_TYPE_FILTER_FLAG, op_type_filter)
      command +=  "  %s --init_line %d"  % (
          self._profile_datum_list[row].file_path,
          self._profile_datum_list[row].line_number)
      menu_item = debugger_cli_common.MenuItem(None, command)
      text = self._profile_datum_list[row].file_line_func

    return RL(text, font_attr=menu_item)

  def row_count(self):
    return len(self._profile_datum_list)

  def column_count(self):
    return len(self._column_names)

  def column_names(self):
    return self._column_names

  def column_sort_id(self, col):
    return self._column_sort_ids[col]


def  _list_profile_filter(
    profile_datum,
    node_name_regex,
    file_path_regex,
    op_type_regex,
    op_time_interval,
    exec_time_interval,
    min_lineno=-1,
    max_lineno=-1):
  """Filter function for list_profile command.

  Args:
    profile_datum: A `ProfileDatum` object.
    node_name_regex: Regular expression pattern object to filter by node name.
    file_path_regex: Regular expression pattern object to filter by file path.
    op_type_regex: Regular expression pattern object to filter by op type.
    op_time_interval: `Interval` for filtering op time.
    exec_time_interval: `Interval` for filtering exec time.
    min_lineno: Lower bound for 1-based line number, inclusive.
      If <= 0, has no effect.
    max_lineno: Upper bound for 1-based line number, exclusive.
      If <= 0, has no effect.
     # TODO(cais): Maybe filter by function name.

  Returns:
    True iff profile_datum should be included.
  """
  if node_name_regex and not node_name_regex.match(profile_datum.node_exec_stats.node_name):
    return False
  if file_path_regex and (not profile_datum.file_path or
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
  if op_time_interval and not op_time_interval.contains(profile_datum.op_time):
    return False
  if exec_time_interval and not exec_time_interval.contains(
      profile_datum.node_exec_stats.all_end_rel_micros):
    return False
  return True


def  _list_profile_sort_key(profile_datum, sort_by):
   """Get a profile_datum property to sort by in list_profile command.

   Args:
     profile_datum: A `ProfileDatum` object.
     sort_by: (string) indicates a value to sort by.
       Must be one of SORT_OPS_BY_OP_NAME, SORT_OPS_BY_OP_TYPE,
       SORT_OPS_BY_OP_TIME, SORT_OPS_BY_EXEC_TIME, SORT_OPS_BY_START_TIME,
       SORT_OPS_BY_LINE.

   Returns:
     profile_datum property to sort by.
   """
   if sort_by == SORT_OPS_BY_OP_NAME:
     return profile_datum.node_exec_stats.node_name
   elif sort_by == SORT_OPS_BY_OP_TYPE:
     return profile_datum.op_type
   elif sort_by == SORT_OPS_BY_LINE:
     return profile_datum.file_line_func
   elif sort_by == SORT_OPS_BY_OP_TIME:
     return profile_datum.op_time
   elif sort_by == SORT_OPS_BY_EXEC_TIME:
     return profile_datum.node_exec_stats.all_end_rel_micros
   else:   # sort by start time
     return profile_datum.node_exec_stats.all_start_micros


class ProfileAnalyzer(object):
   """Analyzer for profiling data."""

   def __init__(self, graph, run_metadata):
     """ProfileAnalyzer constructor.

     Args:
       graph: (tf.Graph) Python graph object.
       run_metadata: A `RunMetadata` protobuf object.

     Raises:
       ValueError: If run_metadata is None.
     """
     self._graph  = graph
     if not run_metadata:
       raise ValueError("No RunMetadata passed for profile analysis.")
     self._run_metadata  = run_metadata
     self._arg_parsers  = {}
     ap = argparse.ArgumentParser(
         description="List nodes profile information.",
         usage=argparse.SUPPRESS)
     ap.add_argument(
         "-d",
         "--%s"  %  _DEVICE_NAME_FILTER_FLAG,
         dest=_DEVICE_NAME_FILTER_FLAG,
         type=str,
         default="",
         help="filter device name by regex.")
     ap.add_argument(
         "-n",
         "--%s"  %  _NODE_NAME_FILTER_FLAG,
         dest=_NODE_NAME_FILTER_FLAG,
         type=str,
         default="",
         help="filter node name by regex.")
     ap.add_argument(
         "-t",
         "--%s"  %  _OP_TYPE_FILTER_FLAG,
         dest=_OP_TYPE_FILTER_FLAG,
         type=str,
         default="",
         help="filter op type by regex.")
     # TODO(annarev): allow file filtering at non-stack top position.
     ap.add_argument(
         "-f",
         "--file_path_filter",
         dest="file_path_filter",
         type=str,
         default="",
         help="filter by file name at the top position of node's creation "
              "stack that does not belong to TensorFlow library.")
     ap.add_argument(
         "--min_lineno",
         dest="min_lineno",
         type=int,
         default=-1,
         help="(Inclusive) lower bound for 1-based line number in source file. "
              "If <= 0, has no effect.")
     ap.add_argument(
         "--max_lineno",
         dest="max_lineno",
         type=int,
         default=-1,
         help="(Exclusive) upper bound for 1-based line number in source file. "
              "If <= 0, has no effect.")
     ap.add_argument(
         "-e",
         "--execution_time",
         dest="execution_time",
         type=str,
         default="",
         help="Filter by execution time interval "
              "(includes compute plus pre- and post-processing time). "
              "Supported units are s, ms and us (default). "
              "E.g.  -e >100s,  -e <100,  -e [100us,1000ms]")
     ap.add_argument(
         "-o",
         "--op_time",
         dest="op_time",
         type=str,
         default="",
         help="Filter by op time interval (only includes compute time). "
              "Supported units are s, ms and us (default). "
              "E.g.  -e >100s,  -e <100,  -e [100us,1000ms]")
     ap.add_argument(
         "-s",
         "--sort_by",
         dest="sort_by",
         type=str,
         default=SORT_OPS_BY_START_TIME,
         help=("the field to sort the data by: (%s)"  %
               " |  ".join([SORT_OPS_BY_OP_NAME, SORT_OPS_BY_OP_TYPE,
                           SORT_OPS_BY_START_TIME, SORT_OPS_BY_OP_TIME,
                           SORT_OPS_BY_EXEC_TIME, SORT_OPS_BY_LINE])))
     ap.add_argument(
         "-r",
         "--reverse",
         dest="reverse",
         action="store_true",
         help="sort the data in reverse (descending) order")
     ap.add_argument(
         "--time_unit",
         dest="time_unit",
         type=str,
         default=cli_shared.TIME_UNIT_US,
         help="Time unit ("  + "  |  ".join(cli_shared.TIME_UNITS) +  ")")
     ap.add_argument(
         "-d",
         "--%s"  %  _DEVICE_NAME_FILTER_FLAG,
         dest=_DEVICE_NAME_FILTER_FLAG,
         type=str,
         default="",
         help="Filter device name by regex.")
     ap.add_argument(
         "-n",
         "--%s"  %  _NODE_NAME_FILTER_FLAG,
         dest=_NODE_NAME_FILTER_FLAG,
         type=str,
         default="",
         help="Filter node name by regex.")
     ap.add_argument(
         "-t",
         "--%s"  %  _OP_TYPE_FILTER_FLAG,
         dest=_OP_TYPE_FILTER_FLAG,
         type=str,
         default="",
         help="Filter op type by regex.")
     ap.add_argument(
         "--init_line",
         dest="init_line",
         type=int,
         default=0,
         help="The 1-based line number to scroll to initially.")

     self._arg_parsers["list_profile"]  = ap

     ap = argparse.ArgumentParser(
         description="Print a Python source file with line-level profile "
                     "information",
         usage=argparse.SUPPRESS)
     ap.add_argument(
         "source_file_path",
         type=str,
         help="Path to the source_file_path")
     ap.add_argument(
         "--cost_type",
         type=str,
         choices=["exec_time", "op_time"],
         default="exec_time",
         help="Type of cost to display")
     ap.add_argument(
         "--time_unit",
         dest="time_unit",
         type=str,
         default=cli_shared.TIME_UNIT_US,
         help="Time unit ("  + "  |  ".join(cli_shared.TIME_UNITS) +  ")")
     ap.add_argument(
         "-d",
         "--%s"  %  _DEVICE_NAME_FILTER_FLAG,
         dest=_DEVICE_NAME_FILTER_FLAG,
         type=str,
         default="",
         help="Filter device name by regex.")
     ap.add_argument(
         "-n",
         "--%s"  %  _NODE_NAME_FILTER_FLAG,
         dest=_NODE_NAME_FILTER_FLAG,
         type=str,
         default="",
         help="Filter node name by regex.")
     ap.add_argument(
         "-t",
         "--%s"  %  _OP_TYPE_FILTER_FLAG,
         dest=_OP_TYPE_FILTER_FLAG,
         type=str,
         default="",
         help="Filter op type by regex.")

     self._arg_parsers["print_source"]  = ap

   def list_profile(self, args, screen_info=None):
     """Command handler for list_profile.

     List per-operation profile information.

     Args:
       args: Command-line arguments, excluding the command prefix, as a list of
         str.
       screen_info: Optional dict input containing screen information such as
         cols.

     Returns:
       Output text lines as a RichTextLines object.
     """
     screen_cols  = 80
     if screen_info and "cols" in screen_info:
       screen_cols = screen_cols

     parsed  = self._arg_parsers["list_profile"].parse_args(args)
     op_time_interval  = (command_parser.parse_time_interval(parsed.op_time)
                          if parsed.op_time else None)
     exec_time_interval  = (
         command_parser.parse_time_interval(parsed.execution_time)
         if parsed.execution_time else None)
     node_name_regex  = (re.compile(parsed.node_name_filter)
                         if parsed.node_name_filter else None)
     file_path_regex  = (re.compile(parsed.file_path_filter)
                         if parsed.file_path_filter else None)
     op_type_regex  = (re.compile(parsed.op_type_filter)
                       if parsed.op_type_filter else None)

     output  = debugger_cli_common.RichTextLines([""])
     device_name_regex  = (re.compile(parsed.device_name_filter)
                           if parsed.device_name_filter else None)
     data_generator  = self._get_profile_data_generator()
     device_count  = len(self._run_metadata.step_stats.dev_stats)
     for index in range(device_count):
       device_stats  = self._run_metadata.step_stats.dev_stats[index]
       if device_name_regex and not device_name_regex.match(device_stats.device):
         continue
       profile_data = [
           datum for datum in data_generator(device_stats)
           if _list_profile_filter(
               datum, node_name_regex, file_path_regex, op_type_regex,
               op_time_interval, exec_time_interval,
               min_lineno=parsed.min_lineno, max_lineno=parsed.max_lineno)]
       profile_data = sorted(
           profile_data,
           key=lambda datum: _list_profile_sort_key(datum, parsed.sort_by),
           reverse=parsed.reverse)
       output.extend(
           self._get_list_profile_lines(
               device_stats.device, index, device_count,
               profile_data, parsed.sort_by,