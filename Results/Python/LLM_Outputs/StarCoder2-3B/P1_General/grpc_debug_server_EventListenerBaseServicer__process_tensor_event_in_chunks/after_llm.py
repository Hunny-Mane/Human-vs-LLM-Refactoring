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
"""Tests for tensorflow.python.framework.errors_impl."""

from __future__ import absolute_import
from __future__ import division
from __future__ import print_function

import os
import tempfile

from tensorflow.python.framework import errors_impl
from tensorflow.python.platform import test


class ErrorTest(test.TestCase):

  def testError(self):
    self.assertRaises(errors_impl.Error, errors_impl.Error)

  def testUnimplementedError(self):
    self.assertRaises(errors_impl.UnimplementedError, errors_impl.UnimplementedError)

  def testNotFoundError(self):
    self.assertRaises(errors_impl.NotFoundError, errors_impl.NotFoundError)

  def testInvalidArgumentError(self):
    self.assertRaises(errors_impl.InvalidArgumentError, errors_impl.InvalidArgumentError)

  def testOutOfRangeError(self):
    self.assertRaises(errors_impl.OutOfRangeError, errors_impl.OutOfRangeError)

  def testUnimplementedErrorWithMessage(self):
    self.assertRaises(errors_impl.UnimplementedError, errors_impl.UnimplementedError, 'foo')

  def testNotFoundErrorWithMessage(self):
    self.assertRaises(errors_impl.NotFoundError, errors_impl.NotFoundError, 'foo')

  def testInvalidArgumentErrorWithMessage(self):
    self.assertRaises(errors_impl.InvalidArgumentError, errors_impl.InvalidArgumentError, 'foo')

  def testOutOfRangeErrorWithMessage(self):
    self.assertRaises(errors_impl.OutOfRangeError, errors_impl.OutOfRangeError, 'foo')

  def testUnimplementedErrorWithMessageAndCause(self):
    self.assertRaises(errors_impl.UnimplementedError, errors_impl.UnimplementedError, 'foo', 'bar')

  def testNotFoundErrorWithMessageAndCause(self):
    self.assertRaises(errors_impl.NotFoundError, errors_impl.NotFoundError, 'foo', 'bar')

  def testInvalidArgumentErrorWithMessageAndCause(self):
    self.assertRaises(errors_impl.InvalidArgumentError, errors_impl.InvalidArgumentError, 'foo', 'bar')

  def testOutOfRangeErrorWithMessageAndCause(self):
    self.assertRaises(errors_impl.OutOfRangeError, errors_impl.OutOfRangeError, 'foo', 'bar')

  def testUnimplementedErrorWithMessageAndCauseAndTraceback(self):
    self.assertRaises(errors_impl.UnimplementedError, errors_impl.UnimplementedError, 'foo', 'bar', 'baz')

  def testNotFoundErrorWithMessageAndCauseAndTraceback(self):
    self.assertRaises(errors_impl.NotFoundError, errors_impl.NotFoundError, 'foo', 'bar', 'baz')

  def testInvalidArgumentErrorWithMessageAndCauseAndTraceback(self):
    self.assertRaises(errors_impl.InvalidArgumentError, errors_impl.InvalidArgumentError, 'foo', 'bar', 'baz')

  def testOutOfRangeErrorWithMessageAndCauseAndTraceback(self):
    self.assertRaises(errors_impl.OutOfRangeError, errors_impl.OutOfRangeError, 'foo', 'bar', 'baz')

  def testUnimplementedErrorWithMessageAndTraceback(self):
    self.assertRaises(errors_impl.UnimplementedError, errors_impl.UnimplementedError, 'foo', 'baz')

  def testNotFoundErrorWithMessageAndTraceback(self):
    self.assertRaises(errors_impl.NotFoundError, errors_impl.NotFoundError, 'foo', 'baz')

  def testInvalidArgumentErrorWithMessageAndTraceback(self):
    self.assertRaises(errors_impl.InvalidArgumentError, errors_impl.InvalidArgumentError, 'foo', 'baz')

  def testOutOfRangeErrorWithMessageAndTraceback(self):
    self.assertRaises(errors_impl.OutOfRangeError, errors_impl.OutOfRangeError, 'foo', 'baz')

  def testUnimplementedErrorWithCause(self):
    self.assertRaises(errors_impl.UnimplementedError, errors_impl.UnimplementedError, 'foo', 'bar')

  def testNotFoundErrorWithCause(self):
    self.assertRaises(errors_impl.NotFoundError, errors_impl.NotFoundError, 'foo', 'bar')

  def testInvalidArgumentErrorWithCause(self):
    self.assertRaises(errors_impl.InvalidArgumentError, errors_impl.InvalidArgumentError, 'foo', 'bar')

  def testOutOfRangeErrorWithCause(self):
    self.assertRaises(errors_impl.OutOfRangeError, errors_impl.OutOfRangeError, 'foo', 'bar')

  def testUnimplementedErrorWithTraceback(self):
    self.assertRaises(errors_impl.UnimplementedError, errors_impl.UnimplementedError, 'foo', 'bar', 'baz')

  def testNotFoundErrorWithTraceback(self):
    self.assertRaises(errors_impl.NotFoundError, errors_impl.NotFoundError, 'foo', 'bar', 'baz')

  def testInvalidArgumentErrorWithTraceback(self):
    self.assertRaises(errors_impl.InvalidArgumentError, errors_impl.InvalidArgumentError, 'foo', 'bar', 'baz')

  def testOutOfRangeErrorWithTraceback(self):
    self.assertRaises(errors_impl.OutOfRangeError, errors_impl.OutOfRangeError, 'foo', 'bar', 'baz')

  def testUnimplementedErrorWithMessageAndCauseAndTracebackAndMessage(self):
    self.assertRaises(errors_impl.UnimplementedError, errors_impl.UnimplementedError, 'foo', 'bar', 'baz', 'qux')

  def testNotFoundErrorWithMessageAndCauseAndTracebackAndMessage(self):
    self.assertRaises(errors_impl.NotFoundError, errors_impl.NotFoundError, 'foo', 'bar', 'baz', 'qux')

  def testInvalidArgumentErrorWithMessageAndCauseAndTracebackAndMessage(self):
    self.assertRaises(errors_impl.InvalidArgumentError, errors_impl.InvalidArgumentError, 'foo', 'bar', 'baz', 'qux')

  def testOutOfRangeErrorWithMessageAndCauseAndTracebackAndMessage(self):
    self.assertRaises(errors_impl.OutOfRangeError, errors_impl.OutOfRangeError, 'foo', 'bar', 'baz', 'qux')

  def testUnimplementedErrorWithMessageAndCauseAndTracebackAndMessageAndCause(self):
    self.assertRaises(errors_impl.UnimplementedError, errors_impl.UnimplementedError, 'foo', 'bar', 'baz', 'qux', 'quux')

  def testNotFoundErrorWithMessageAndCauseAndTracebackAndMessageAndCause(self):
    self.assertRaises(errors_impl.NotFoundError, errors_impl.NotFoundError, 'foo', 'bar', 'baz', 'qux', 'quux')

  def testInvalidArgumentErrorWithMessageAndCauseAndTracebackAndMessageAndCause(self):
    self.assertRaises(errors_impl.InvalidArgumentError, errors_impl.InvalidArgumentError, 'foo', 'bar', 'baz', 'qux', 'quux')

  def testOutOfRangeErrorWithMessageAndCauseAndTracebackAndMessageAndCause(self):
    self.assertRaises(errors_impl.OutOfRangeError, errors_impl.OutOfRangeError, 'foo', 'bar', 'baz', 'qux', 'quux')

  def testUnimplementedErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTraceback(self):
    self.assertRaises(errors_impl.UnimplementedError, errors_impl.UnimplementedError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge')

  def testNotFoundErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTraceback(self):
    self.assertRaises(errors_impl.NotFoundError, errors_impl.NotFoundError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge')

  def testInvalidArgumentErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTraceback(self):
    self.assertRaises(errors_impl.InvalidArgumentError, errors_impl.InvalidArgumentError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge')

  def testOutOfRangeErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTraceback(self):
    self.assertRaises(errors_impl.OutOfRangeError, errors_impl.OutOfRangeError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge')

  def testUnimplementedErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessage(self):
    self.assertRaises(errors_impl.UnimplementedError, errors_impl.UnimplementedError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault')

  def testNotFoundErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessage(self):
    self.assertRaises(errors_impl.NotFoundError, errors_impl.NotFoundError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault')

  def testInvalidArgumentErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessage(self):
    self.assertRaises(errors_impl.InvalidArgumentError, errors_impl.InvalidArgumentError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault')

  def testOutOfRangeErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessage(self):
    self.assertRaises(errors_impl.OutOfRangeError, errors_impl.OutOfRangeError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault')

  def testUnimplementedErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCause(self):
    self.assertRaises(errors_impl.UnimplementedError, errors_impl.UnimplementedError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault', 'garply')

  def testNotFoundErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCause(self):
    self.assertRaises(errors_impl.NotFoundError, errors_impl.NotFoundError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault', 'garply')

  def testInvalidArgumentErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCause(self):
    self.assertRaises(errors_impl.InvalidArgumentError, errors_impl.InvalidArgumentError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault', 'garply')

  def testOutOfRangeErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCause(self):
    self.assertRaises(errors_impl.OutOfRangeError, errors_impl.OutOfRangeError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault', 'garply')

  def testUnimplementedErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTraceback(self):
    self.assertRaises(errors_impl.UnimplementedError, errors_impl.UnimplementedError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault', 'garply', 'waldo')

  def testNotFoundErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTraceback(self):
    self.assertRaises(errors_impl.NotFoundError, errors_impl.NotFoundError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault', 'garply', 'waldo')

  def testInvalidArgumentErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTraceback(self):
    self.assertRaises(errors_impl.InvalidArgumentError, errors_impl.InvalidArgumentError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault', 'garply', 'waldo')

  def testOutOfRangeErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTraceback(self):
    self.assertRaises(errors_impl.OutOfRangeError, errors_impl.OutOfRangeError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault', 'garply', 'waldo')

  def testUnimplementedErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessage(self):
    self.assertRaises(errors_impl.UnimplementedError, errors_impl.UnimplementedError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault', 'garply', 'waldo', 'fred')

  def testNotFoundErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessage(self):
    self.assertRaises(errors_impl.NotFoundError, errors_impl.NotFoundError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault', 'garply', 'waldo', 'fred')

  def testInvalidArgumentErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessage(self):
    self.assertRaises(errors_impl.InvalidArgumentError, errors_impl.InvalidArgumentError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault', 'garply', 'waldo', 'fred')

  def testOutOfRangeErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessage(self):
    self.assertRaises(errors_impl.OutOfRangeError, errors_impl.OutOfRangeError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault', 'garply', 'waldo', 'fred')

  def testUnimplementedErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCause(self):
    self.assertRaises(errors_impl.UnimplementedError, errors_impl.UnimplementedError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault', 'garply', 'waldo', 'fred', 'plugh')

  def testNotFoundErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCause(self):
    self.assertRaises(errors_impl.NotFoundError, errors_impl.NotFoundError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault', 'garply', 'waldo', 'fred', 'plugh')

  def testInvalidArgumentErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCause(self):
    self.assertRaises(errors_impl.InvalidArgumentError, errors_impl.InvalidArgumentError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault', 'garply', 'waldo', 'fred', 'plugh')

  def testOutOfRangeErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCause(self):
    self.assertRaises(errors_impl.OutOfRangeError, errors_impl.OutOfRangeError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault', 'garply', 'waldo', 'fred', 'plugh')

  def testUnimplementedErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTraceback(self):
    self.assertRaises(errors_impl.UnimplementedError, errors_impl.UnimplementedError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault', 'garply', 'waldo', 'fred', 'plugh', 'xyzzy')

  def testNotFoundErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTraceback(self):
    self.assertRaises(errors_impl.NotFoundError, errors_impl.NotFoundError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault', 'garply', 'waldo', 'fred', 'plugh', 'xyzzy')

  def testInvalidArgumentErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTraceback(self):
    self.assertRaises(errors_impl.InvalidArgumentError, errors_impl.InvalidArgumentError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault', 'garply', 'waldo', 'fred', 'plugh', 'xyzzy')

  def testOutOfRangeErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTraceback(self):
    self.assertRaises(errors_impl.OutOfRangeError, errors_impl.OutOfRangeError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault', 'garply', 'waldo', 'fred', 'plugh', 'xyzzy')

  def testUnimplementedErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessage(self):
    self.assertRaises(errors_impl.UnimplementedError, errors_impl.UnimplementedError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault', 'garply', 'waldo', 'fred', 'plugh', 'xyzzy', 'thud')

  def testNotFoundErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessage(self):
    self.assertRaises(errors_impl.NotFoundError, errors_impl.NotFoundError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault', 'garply', 'waldo', 'fred', 'plugh', 'xyzzy', 'thud')

  def testInvalidArgumentErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessage(self):
    self.assertRaises(errors_impl.InvalidArgumentError, errors_impl.InvalidArgumentError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault', 'garply', 'waldo', 'fred', 'plugh', 'xyzzy', 'thud')

  def testOutOfRangeErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessage(self):
    self.assertRaises(errors_impl.OutOfRangeError, errors_impl.OutOfRangeError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault', 'garply', 'waldo', 'fred', 'plugh', 'xyzzy', 'thud')

  def testUnimplementedErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCause(self):
    self.assertRaises(errors_impl.UnimplementedError, errors_impl.UnimplementedError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault', 'garply', 'waldo', 'fred', 'plugh', 'xyzzy', 'thud', 'thud')

  def testNotFoundErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCause(self):
    self.assertRaises(errors_impl.NotFoundError, errors_impl.NotFoundError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault', 'garply', 'waldo', 'fred', 'plugh', 'xyzzy', 'thud', 'thud')

  def testInvalidArgumentErrorWithMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCauseAndTracebackAndMessageAndCause(self):
    self.assertRaises(errors_impl.InvalidArgumentError, errors_impl.InvalidArgumentError, 'foo', 'bar', 'baz', 'qux', 'quux', 'corge', 'grault