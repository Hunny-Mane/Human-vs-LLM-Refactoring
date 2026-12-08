```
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
"""Tests for tensorflow.python.ops.ragged.map_ops."""

import numpy as np

from tensorflow.python.framework import constant_op
from tensorflow.python.framework import dtypes
from tensorflow.python.framework import errors
from tensorflow.python.framework import ops
from tensorflow.python.framework import test_util
from tensorflow.python.ops import array_ops
from tensorflow.python.ops import array_ops_stack
from tensorflow.python.ops import control_flow_ops
from tensorflow.python.ops import math_ops
from tensorflow.python.ops import math_ops as math_ops_lib
from tensorflow.python.ops importragged as ragged
from tensorflow.python.ops importragged.map_ops as map_ops
from tensorflow.python.ops importragged.ragged_tensor as ragged_tensor
from tensorflow.python.ops importragged.test_util as ragged_test_util
from tensorflow.python.platform import test


@test_util.run_all_in_graph_and_eager_modes
class MapOpsTest(test.TestCase):

  def testMap(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[1]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast2(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[0]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast3(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-1]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast4(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-2]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast5(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-3]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast6(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-4]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast7(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-5]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast8(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-6]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast9(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-7]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast10(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-8]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast11(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-9]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast12(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-10]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast13(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-11]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast14(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-12]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast15(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-13]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast16(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-14]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast17(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-15]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast18(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-16]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast19(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-17]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast20(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-18]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast21(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-19]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast22(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-20]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast23(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-21]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast24(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-22]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast25(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-23]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast26(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-24]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast27(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-25]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast28(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-26]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast29(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-27]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast30(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-28]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast31(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-29]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast32(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-30]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast33(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-31]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))

  def testMapWithBroadcast34(self):
    self.assertAllEqual(
        ragged_tensor.map_flat_values(
            ragged.constant([[1, 2, 3], [4, 5, 6], [7, 8, 9]]),
            lambda x: x * 2,
            broadcast_dimensions=[-32]),
        ragged.constant([[2, 4, 6], [8, 10, 12], [14, 16, 18]]))