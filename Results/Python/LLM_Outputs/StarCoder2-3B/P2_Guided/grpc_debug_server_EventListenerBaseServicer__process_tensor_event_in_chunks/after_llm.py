```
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
"""Tests for tensorflow.python.debug.lib.debug_graphs."""

from __future__ import absolute_import
from __future__ import division
from __future__ import print_function

import os
import tempfile
import unittest

from tensorflow.python.debug.lib import debug_graphs
from tensorflow.python.framework import graph_util
from tensorflow.python.framework import ops
from tensorflow.python.platform import test


class DebugGraphTest(test.TestCase):

  def setUp(self):
    self._graph = ops.Graph()
    with self._graph.as_default():
      self._a = ops.constant(1.0, name="a")
      self._b = ops.constant(2.0, name="b")
      self._c = ops.constant(3.0, name="c")
      self._d = ops.constant(4.0, name="d")
      self._e = ops.constant(5.0, name="e")
      self._f = ops.constant(6.0, name="f")
      self._g = ops.constant(7.0, name="g")
      self._h = ops.constant(8.0, name="h")
      self._i = ops.constant(9.0, name="i")
      self._j = ops.constant(10.0, name="j")
      self._k = ops.constant(11.0, name="k")
      self._l = ops.constant(12.0, name="l")
      self._m = ops.constant(13.0, name="m")
      self._n = ops.constant(14.0, name="n")
      self._o = ops.constant(15.0, name="o")
      self._p = ops.constant(16.0, name="p")
      self._q = ops.constant(17.0, name="q")
      self._r = ops.constant(18.0, name="r")
      self._s = ops.constant(19.0, name="s")
      self._t = ops.constant(20.0, name="t")
      self._u = ops.constant(21.0, name="u")
      self._v = ops.constant(22.0, name="v")
      self._w = ops.constant(23.0, name="w")
      self._x = ops.constant(24.0, name="x")
      self._y = ops.constant(25.0, name="y")
      self._z = ops.constant(26.0, name="z")

  def test_debug_graph_with_no_debug_nodes(self):
    self._graph.add_to_collection("foo", self._a)
    self._graph.add_to_collection("bar", self._b)
    self._graph.add_to_collection("baz", self._c)
    self._graph.add_to_collection("qux", self._d)
    self._graph.add_to_collection("quux", self._e)
    self._graph.add_to_collection("quuz", self._f)
    self._graph.add_to_collection("corge", self._g)
    self._graph.add_to_collection("grault", self._h)
    self._graph.add_to_collection("garply", self._i)
    self._graph.add_to_collection("waldo", self._j)
    self._graph.add_to_collection("fred", self._k)
    self._graph.add_to_collection("plugh", self._l)
    self._graph.add_to_collection("xyzzy", self._m)
    self._graph.add_to_collection("thud", self._n)
    self._graph.add_to_collection("wibble", self._o)
    self._graph.add_to_collection("wobble", self._p)
    self._graph.add_to_collection("wubble", self._q)
    self._graph.add_to_collection("waddle", self._r)
    self._graph.add_to_collection("waddlewaddle", self._s)
    self._graph.add_to_collection("wobblewobble", self._t)
    self._graph.add_to_collection("wobblewubble", self._u)
    self._graph.add_to_collection("waddlewobble", self._v)
    self._graph.add_to_collection("waddlewubble", self._w)
    self._graph.add_to_collection("waddlewaddlewaddle", self._x)
    self._graph.add_to_collection("wobblewobblewobble", self._y)
    self._graph.add_to_collection("wobblewubblewubble", self._z)
    self._graph.add_to_collection("waddlewaddlewaddlewaddle", self._a)
    self._graph.add_to_collection("wobblewobblewobblewobble", self._b)
    self._graph.add_to_collection("wobblewubblewubblewubble", self._c)
    self._graph.add_to_collection("waddlewaddlewaddlewaddlewaddle", self._d)
    self._graph.add_to_collection("wobblewobblewobblewobblewobble", self._e)
    self._graph.add_to_collection("wobblewubblewubblewubblewubble", self._f)
    self._graph.add_to_collection("waddlewaddlewaddlewaddlewaddlewaddle",
                                  self._g)
    self._graph.add_to_collection("wobblewobblewobblewobblewobblewobble",
                                  self._h)
    self._graph.add_to_collection("wobblewubblewubblewubblewubblewubble",
                                  self._i)
    self._graph.add_to_collection("waddlewaddlewaddlewaddlewaddlewaddlewaddle",
                                  self._j)
    self._graph.add_to_collection("wobblewobblewobblewobblewobblewobblewobble",
                                  self._k)
    self._graph.add_to_collection("wobblewubblewubblewubblewubblewubblewubble",
                                  self._l)
    self._graph.add_to_collection("waddlewaddlewaddlewaddlewaddlewaddlewaddlewaddle",
                                  self._m)
    self._graph.add_to_collection("wobblewobblewobblewobblewobblewobblewobblewobble",
                                  self._n)
    self._graph.add_to_collection("wobblewubblewubblewubblewubblewubblewubblewubble",
                                  self._o)
    self._graph.add_to_collection("waddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddle",
                                  self._p)
    self._graph.add_to_collection("wobblewobblewobblewobblewobblewobblewobblewobblewobble",
                                  self._q)
    self._graph.add_to_collection("wobblewubblewubblewubblewubblewubblewubblewubblewubble",
                                  self._r)
    self._graph.add_to_collection("waddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddle",
                                  self._s)
    self._graph.add_to_collection("wobblewobblewobblewobblewobblewobblewobblewobblewobblewobble",
                                  self._t)
    self._graph.add_to_collection("wobblewubblewubblewubblewubblewubblewubblewubblewubblewubble",
                                  self._u)
    self._graph.add_to_collection("waddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddle",
                                  self._v)
    self._graph.add_to_collection("wobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobble",
                                  self._w)
    self._graph.add_to_collection("wobblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubble",
                                  self._x)
    self._graph.add_to_collection("waddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddle",
                                  self._y)
    self._graph.add_to_collection("wobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobble",
                                  self._z)
    self._graph.add_to_collection("waddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddle",
                                  self._a)
    self._graph.add_to_collection("wobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobble",
                                  self._b)
    self._graph.add_to_collection("wobblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubble",
                                  self._c)
    self._graph.add_to_collection("waddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddle",
                                  self._d)
    self._graph.add_to_collection("wobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobble",
                                  self._e)
    self._graph.add_to_collection("wobblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubble",
                                  self._f)
    self._graph.add_to_collection("waddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddle",
                                  self._g)
    self._graph.add_to_collection("wobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobble",
                                  self._h)
    self._graph.add_to_collection("wobblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubble",
                                  self._i)
    self._graph.add_to_collection("waddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddle",
                                  self._j)
    self._graph.add_to_collection("wobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobble",
                                  self._k)
    self._graph.add_to_collection("wobblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubble",
                                  self._l)
    self._graph.add_to_collection("waddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddle",
                                  self._m)
    self._graph.add_to_collection("wobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobble",
                                  self._n)
    self._graph.add_to_collection("wobblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubble",
                                  self._o)
    self._graph.add_to_collection("waddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddle",
                                  self._p)
    self._graph.add_to_collection("wobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobble",
                                  self._q)
    self._graph.add_to_collection("wobblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubble",
                                  self._r)
    self._graph.add_to_collection("waddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddle",
                                  self._s)
    self._graph.add_to_collection("wobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobble",
                                  self._t)
    self._graph.add_to_collection("wobblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubble",
                                  self._u)
    self._graph.add_to_collection("waddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddle",
                                  self._v)
    self._graph.add_to_collection("wobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobble",
                                  self._w)
    self._graph.add_to_collection("wobblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubble",
                                  self._x)
    self._graph.add_to_collection("waddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddle",
                                  self._y)
    self._graph.add_to_collection("wobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobble",
                                  self._z)
    self._graph.add_to_collection("waddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddle",
                                  self._a)
    self._graph.add_to_collection("wobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobble",
                                  self._b)
    self._graph.add_to_collection("wobblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubble",
                                  self._c)
    self._graph.add_to_collection("waddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddle",
                                  self._d)
    self._graph.add_to_collection("wobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobble",
                                  self._e)
    self._graph.add_to_collection("wobblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubble",
                                  self._f)
    self._graph.add_to_collection("waddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddle",
                                  self._g)
    self._graph.add_to_collection("wobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobble",
                                  self._h)
    self._graph.add_to_collection("wobblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubble",
                                  self._i)
    self._graph.add_to_collection("waddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddlewaddle",
                                  self._j)
    self._graph.add_to_collection("wobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobblewobble",
                                  self._k)
    self._graph.add_to_collection("wobblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubblewubble