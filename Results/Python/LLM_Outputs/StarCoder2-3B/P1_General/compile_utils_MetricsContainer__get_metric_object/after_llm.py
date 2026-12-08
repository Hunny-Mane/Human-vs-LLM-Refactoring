```
# Copyright 2019 The TensorFlow Authors. All Rights Reserved.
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
"""Tests for `tf.keras.metrics.Metric`."""

from __future__ import absolute_import
from __future__ import division
from __future__ import print_function

from absl.testing import parameterized
import numpy as np
from tensorflow.python.data.ops import dataset_ops
from tensorflow.python.data.util import nest
from tensorflow.python.eager import context
from tensorflow.python.framework import constant_op
from tensorflow.python.framework import dtypes
from tensorflow.python.framework import errors
from tensorflow.python.framework import ops
from tensorflow.python.framework import test_util
from tensorflow.python.keras import keras_parameterized
from tensorflow.python.keras.engine import data_adapter
from tensorflow.python.keras.engine import input_layer
from tensorflow.python.keras.engine import training
from tensorflow.python.keras.layers import core as core_layers
from tensorflow.python.keras.metrics import Metric
from tensorflow.python.keras.metrics import metric_wrapper
from tensorflow.python.keras.metrics import sparse_categorical_accuracy
from tensorflow.python.keras.metrics import sparse_top_k_categorical_accuracy
from tensorflow.python.keras.metrics import top_k_categorical_accuracy
from tensorflow.python.keras.optimizer_v2 import gradient_descent
from tensorflow.python.keras.optimizer_v2 import optimizer_v2
from tensorflow.python.keras.optimizer_v2 import sgd
from tensorflow.python.keras.optimizer_v2 import utils
from tensorflow.python.keras.utils import tf_utils
from tensorflow.python.platform import test
from tensorflow.python.platform import tf_logging as logging
from tensorflow.python.training import gradient_descent as gradient_descent_lib
from tensorflow.python.training import training_ops
from tensorflow.python.training import training_util
from tensorflow.python.training import training_utils
from tensorflow.python.training import util as training_util
from tensorflow.python.util import nest
from tensorflow.python.util import nest_utils
from tensorflow.python.util import tf_decorator
from tensorflow.python.util import tf_inspect


@tf_decorator.define_scope
class MyMetric(Metric):

  def __init__(self):
    super(MyMetric, self).__init__(name='my_metric')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric2(Metric):

  def __init__(self):
    super(MyMetric2, self).__init__(name='my_metric2')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric3(Metric):

  def __init__(self):
    super(MyMetric3, self).__init__(name='my_metric3')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric4(Metric):

  def __init__(self):
    super(MyMetric4, self).__init__(name='my_metric4')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric5(Metric):

  def __init__(self):
    super(MyMetric5, self).__init__(name='my_metric5')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric6(Metric):

  def __init__(self):
    super(MyMetric6, self).__init__(name='my_metric6')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric7(Metric):

  def __init__(self):
    super(MyMetric7, self).__init__(name='my_metric7')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric8(Metric):

  def __init__(self):
    super(MyMetric8, self).__init__(name='my_metric8')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric9(Metric):

  def __init__(self):
    super(MyMetric9, self).__init__(name='my_metric9')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric10(Metric):

  def __init__(self):
    super(MyMetric10, self).__init__(name='my_metric10')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric11(Metric):

  def __init__(self):
    super(MyMetric11, self).__init__(name='my_metric11')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric12(Metric):

  def __init__(self):
    super(MyMetric12, self).__init__(name='my_metric12')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric13(Metric):

  def __init__(self):
    super(MyMetric13, self).__init__(name='my_metric13')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric14(Metric):

  def __init__(self):
    super(MyMetric14, self).__init__(name='my_metric14')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric15(Metric):

  def __init__(self):
    super(MyMetric15, self).__init__(name='my_metric15')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric16(Metric):

  def __init__(self):
    super(MyMetric16, self).__init__(name='my_metric16')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric17(Metric):

  def __init__(self):
    super(MyMetric17, self).__init__(name='my_metric17')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric18(Metric):

  def __init__(self):
    super(MyMetric18, self).__init__(name='my_metric18')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric19(Metric):

  def __init__(self):
    super(MyMetric19, self).__init__(name='my_metric19')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric20(Metric):

  def __init__(self):
    super(MyMetric20, self).__init__(name='my_metric20')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric21(Metric):

  def __init__(self):
    super(MyMetric21, self).__init__(name='my_metric21')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric22(Metric):

  def __init__(self):
    super(MyMetric22, self).__init__(name='my_metric22')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric23(Metric):

  def __init__(self):
    super(MyMetric23, self).__init__(name='my_metric23')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric24(Metric):

  def __init__(self):
    super(MyMetric24, self).__init__(name='my_metric24')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric25(Metric):

  def __init__(self):
    super(MyMetric25, self).__init__(name='my_metric25')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric26(Metric):

  def __init__(self):
    super(MyMetric26, self).__init__(name='my_metric26')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric27(Metric):

  def __init__(self):
    super(MyMetric27, self).__init__(name='my_metric27')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric28(Metric):

  def __init__(self):
    super(MyMetric28, self).__init__(name='my_metric28')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric29(Metric):

  def __init__(self):
    super(MyMetric29, self).__init__(name='my_metric29')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric30(Metric):

  def __init__(self):
    super(MyMetric30, self).__init__(name='my_metric30')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric31(Metric):

  def __init__(self):
    super(MyMetric31, self).__init__(name='my_metric31')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric32(Metric):

  def __init__(self):
    super(MyMetric32, self).__init__(name='my_metric32')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric33(Metric):

  def __init__(self):
    super(MyMetric33, self).__init__(name='my_metric33')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric34(Metric):

  def __init__(self):
    super(MyMetric34, self).__init__(name='my_metric34')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric35(Metric):

  def __init__(self):
    super(MyMetric35, self).__init__(name='my_metric35')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric36(Metric):

  def __init__(self):
    super(MyMetric36, self).__init__(name='my_metric36')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric37(Metric):

  def __init__(self):
    super(MyMetric37, self).__init__(name='my_metric37')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric38(Metric):

  def __init__(self):
    super(MyMetric38, self).__init__(name='my_metric38')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric39(Metric):

  def __init__(self):
    super(MyMetric39, self).__init__(name='my_metric39')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric40(Metric):

  def __init__(self):
    super(MyMetric40, self).__init__(name='my_metric40')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric41(Metric):

  def __init__(self):
    super(MyMetric41, self).__init__(name='my_metric41')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric42(Metric):

  def __init__(self):
    super(MyMetric42, self).__init__(name='my_metric42')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric43(Metric):

  def __init__(self):
    super(MyMetric43, self).__init__(name='my_metric43')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric44(Metric):

  def __init__(self):
    super(MyMetric44, self).__init__(name='my_metric44')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric45(Metric):

  def __init__(self):
    super(MyMetric45, self).__init__(name='my_metric45')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric46(Metric):

  def __init__(self):
    super(MyMetric46, self).__init__(name='my_metric46')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric47(Metric):

  def __init__(self):
    super(MyMetric47, self).__init__(name='my_metric47')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_decorator.define_scope
class MyMetric48(Metric):

  def __init__(self):
    super(MyMetric48, self).__init__(name='my_metric48')

  def update_state(self, y_true, y_pred, sample_weight=None):
    self.result.assign_add(y_pred)


@tf_