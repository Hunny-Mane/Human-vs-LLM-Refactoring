```
# Task: # Refactor MetricsContainer._get_metric_object  Refactor the `MetricsContainer._get_metric_object` method in the `MetricsContainer` class to be a stand alone, top level function. Name the new function `_get_metric_object`, exactly the same name as the existing method. Update any existing `self._get_metric_object` calls to work with the new `self._get_metric_object` function.
#  Copyright 2019 The TensorFlow Authors. All Rights Reserved.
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
"""Utilites for `Model.compile`."""

import copy

from tensorflow.python.distribute import distribute_lib
from tensorflow.python.keras import losses as losses_mod
from tensorflow.python.keras import metrics as metrics_mod
from tensorflow.python.keras import utils
from tensorflow.python.keras.utils import losses_utils
from tensorflow.python.keras.utils import tf_utils
from tensorflow.python.ops import array_ops
from tensorflow.python.ops import math_ops
from tensorflow.python.util import nest


class Container(object):
  """Base Container class."""

  def __init__(self, output_names=None):
    self._output_names = output_names

  def build(self, y_pred):
    """One-time setup of metric objects."""
    self._output_names  = self._output_names
    self._built = False

  def _conform_to_outputs(self, outputs, struct):
    """Convenience method to conform `struct` to `outputs` structure.

    Mappings performed:

     (1) Map a dict to a list of outputs, using the output names.
     (2) Fill missing keys in a dict w/ `None`s.
     (3) Map a single item to all outputs.

    Args:
      outputs: Model predictions.
      struct: Arbitrary nested structure (e.g. of labels, sample_weight,
        losses, or metrics).

    Returns:
      Mapping of `struct` to `outputs` structure.
    """
    outputs  = map_to_output_names(outputs, self._output_names, outputs)
    outputs  = map_missing_dict_keys(outputs, struct)
    # Allow passing one object that applies to all outputs.
    if not nest.is_nested(struct) and nest.is_nested(outputs):
      outputs  = nest.map_structure(lambda _: outputs, struct)
    return outputs

  def _maybe_broadcast_to_outputs(self, outputs, objects):
    """Determines if Metrics / Losses should be applied to all outputs.

    NOTE: This method should only be called for Metrics / Losses, not for
    y_true  / sample_weight.

    Args:
      outputs: Model predictions.
      objects: Arbitrary nested structure (e.g. of losses or metrics)

    Returns:
      Arbitrary nested structure of objects, maybe copied to each output.

    Applies a Loss / Metric to all outputs.
     """
    if not self._should_broadcast(objects):
      return objects

    # When there is more than one Model output, this is needed to keep
    # each Metric  / Loss separate. When there is only one Model output,
    # the user-supplied object should be used.
    should_copy_objects  = len(nest.flatten(outputs)) > 1

    def _broadcast_fn():
      if should_copy_objects:
        return nest.map_structure(self._copy_object, objects)
      return objects

    return nest.map_structure(lambda _: _broadcast_fn(), outputs)

  def _should_broadcast(self, objects):
    raise NotImplementedError

  def _copy_object(self, obj):
    raise NotImplementedError


class MetricsContainer(Container):
   """A container class for metrics passed to `Model.compile`."""

  def __init__(self, metrics=None, weighted_metrics=None, output_names=None,
               from_serialized=False):
    """Initializes a container for metrics.

    Arguments:
      metrics: see the `metrics` argument from `tf.keras.Model.compile`.
      weighted_metrics: see the `weighted_metrics` argument from
        `tf.keras.Model.compile`.
      output_names: A list of strings of names for outputs of the model.
      from_serialized: Whether the model being compiled is from a serialized
        model.  Used to avoid redundantly applying pre-processing metric renaming
        steps.
    """
    super(MetricsContainer, self).__init__(output_names=output_names)

    # Keep user-supplied values untouched for recompiling and serialization.
    self._user_metrics = metrics
    self._user_weighted_metrics = weighted_metrics

    self._metrics = metrics
    self._weighted_metrics = weighted_metrics
    self._built = False

    self._from_serialized = from_serialized

   @property
  def metrics(self):
    """All metrics in this container."""
    if not self._built:
      return []
    return self._metrics_in_order

   @property
  def unweighted_metrics(self):
    """Metrics in this container that should not be passed `sample_weight`."""
    if not self._built:
      return None
    return nest.flatten(self._metrics)

   @property
  def weighted_metrics(self):
    """Metrics in this container that should be passed `sample_weight`."""
    if not self._built:
      return None
    return nest.flatten(self._weighted_metrics)

  def build(self, y_pred, y_true):
    """One-time setup of metric objects."""
    super(MetricsContainer, self).build(y_pred)

    self._metrics = self._maybe_broadcast_to_outputs(y_pred, self._metrics)
    self._metrics = self._conform_to_outputs(y_pred, self._metrics)

    self._weighted_metrics = self._maybe_broadcast_to_outputs(
        y_pred, self._weighted_metrics)
    self._weighted_metrics = self._conform_to_outputs(y_pred,
                                                      self._weighted_metrics)

     # Standardize on tuple since `tf.data` turns lists into `Tensor`s.
    y_pred = nest.list_to_tuple(y_pred)
    y_true = nest.list_to_tuple(y_true)
    self._metrics = nest.list_to_tuple(self._metrics)
    self._weighted_metrics = nest.list_to_tuple(self._weighted_metrics)

     # Convert to `Metric` objects, potentially disambiguating based on output
     # properties.
    self._metrics = nest.map_structure_up_to(y_pred, self._get_metric_objects,
                                             self._metrics, y_true, y_pred)
    self._weighted_metrics = nest.map_structure_up_to(y_pred,
                                                      self._get_metric_objects,
                                                      self._weighted_metrics,
                                                      y_true, y_pred)

    self._metrics = nest.flatten_up_to(y_pred, self._metrics, check_types=False)
    self._weighted_metrics = nest.flatten_up_to(
        y_pred, self._weighted_metrics, check_types=False)

     # Assumes metrics, weighted_metrics have been flattened up to outputs.
     #
     # If we are loading a model that has been already serialized, we should
     # reset those. This could also contain `str`s or `function`s
     # though.
    if not self._from_serialized:
      self._set_metric_names()
    self._create_ordered_metrics()
    self._built = True

   @property
  def built(self):
    return self._built

  def _set_metric_names(self):
    """Sets unique metric names."""
     # For multi-output models, prepend the output name to the metric name.
     # For weighted metrics, prepend "weighted_" if the name would be non-unique.
     # pylint: disable=protected-access
    metric_names  = set()
    is_multi_output  = len(self._output_names) > 1
    zip_args  = (self._output_names, self._metrics, self._weighted_metrics)
    for output_name, output_metrics, weighted_output_metrics in zip(*zip_args):
      for m in output_metrics:
        if m is None:
          continue
        if is_multi_output:
          m._name  = output_name +  '_'+ m._name
        if m._name in metric_names:
          raise ValueError('Found two metrics with the same name: {}'.format(
              m._name))
        metric_names.add(m._name)

      for wm in weighted_output_metrics:
        if wm is None:
          continue
        if is_multi_output:
          if output_name  +  '_'+ wm._name in metric_names:
            wm._name  = output_name  +  '_weighted_'  + wm._name
          else:
            wm._name  = output_name  +  '_'+ wm._name
        elif wm._name in metric_names:
          wm._name  = 'weighted_'  + wm._name

        if wm._name in metric_names:
          raise ValueError('Found two metrics with the same name: {}'.format(
              wm._name))
        metric_names.add(wm._name)
     # pylint: enable=protected-access

  def _create_ordered_metrics(self):
    """Cache the flat order needed when returning metrics, for backwards compat."""
    self._metrics_in_order  = []
    for output_metrics, output_weighted_metrics in zip(self._metrics,
                                                       self._weighted_metrics):
      for m in nest.flatten(output_metrics):
        if m is not None:
          self._metrics_in_order.append(m)
      for wm in nest.flatten(output_weighted_metrics):
        if wm is not None:
          self._metrics_in_order.append(wm)

  def update_state(self, y_true, y_pred, sample_weight=None):
    """Updates the state of per-output metrics."""
    y_true  = self._conform_to_outputs(y_pred, y_true)
    sample_weight = self._conform_to_outputs(y_pred, sample_weight)

    if not self._built:
      self.build(y_pred, y_true)

    y_pred = nest.flatten(y_pred)
    y_true = nest.flatten(y_true) if y_true is not None else []
    sample_weight = nest.flatten(sample_weight)

    zip_args  = (y_true, y_pred, sample_weight, self._metrics,
                self._weighted_metrics)
    for y_t, y_p, sw, metric_objs, weighted_metric_objs in zip(*zip_args):
       # Ok to have no metrics for an output.
      if (y_t is None or (all(m is None for m in metric_objs) and
                          all(wm is None for wm in weighted_metric_objs))):
        continue

      y_t, y_p, sw  = match_dtype_and_rank(y_t, y_p, sw)
      mask  = get_mask(y_p)
      sw  = apply_mask(y_p, sw, mask)

      for metric_obj in metric_objs:
        if metric_obj is None:
          continue
        metric_obj.update_state(y_t, y_p, sample_weight=mask)

      for weighted_metric_obj in weighted_metric_objs:
        if weighted_metric_obj is None:
          continue
        weighted_metric_obj.update_state(y_t, y_p, sample_weight=sw)

  def reset_state(self):
    """Resets the state of all `Metric`s in this container."""
    if self._built:
      metrics  = self._metrics_in_order
    else:
       # If the user supplied `Metric` objects directly, we should
       # reset those. This could also contain `str`s or `function`s
       # though.
      metrics  = nest.flatten(self._user_metrics) + nest.flatten(
          self._user_weighted_metrics)

    for metric_obj in metrics:
      if isinstance(metric_obj, metrics_mod.Metric):
        metric_obj.reset_state()

  def _get_metric_objects(self, metrics, y_t, y_p):
    """Convert user-supplied metrics to `Metric` objects."""
    metrics  = nest.flatten(metrics)
    return [self._get_metric_object(m, y_t, y_p) for m in metrics]

  def _get_metric_object(self, metric, y_t, y_p):
    """Converts user-supplied metric to a `Metric` object.

    Args:
      metric: A string, function, or `Metric` object.
      y_t: Sample of label.
      y_p: Sample of output.

    Returns:
      A `Metric` object.
     """
    if metric is None:
      return None   # Ok to have no metric for an output.

     # Convenience feature for selecting b/t binary, categorical,
     # and sparse categorical.
    if str(metric).lower() not in ['accuracy', 'acc', 'crossentropy', 'ce']:
      metric_obj  = metrics_mod.get(metric)
    else:
      y_t_rank  = len(y_t.shape.as_list())
      y_p_rank  = len(y_p.shape.as_list())
      y_t_last_dim  = y_t.shape.as_list()[-1]
      y_p_last_dim  = y_p.shape.as_list()[-1]

      is_binary  = y_p_last_dim  == 1
      is_sparse_categorical  = (
          y_t_rank  < y_p_rank or y_t_last_dim  == 1 and y_p_last_dim  > 1)

      if str(metric).lower() in ['accuracy', 'acc']:
        if is_binary:
          metric_obj  = metrics_mod.binary_accuracy
        elif is_sparse_categorical:
          metric_obj  = metrics_mod.sparse_categorical_accuracy
        else:
          metric_obj  = metrics_mod.categorical_accuracy
      else:
        if is_binary:
          metric_obj  = metrics_mod.binary_crossentropy
        elif is_sparse_categorical:
          metric_obj  = metrics_mod.sparse_categorical_crossentropy
        else:
          metric_obj  = metrics_mod.categorical_crossentropy

    if isinstance(metric_obj, losses_mod.Loss):
      metric_obj._allow_sum_over_batch_size  = True   # pylint: disable=protected-access

    if not isinstance(metric_obj, metrics_mod.Metric):
      if isinstance(metric, str):
        metric_name  = metric
      else:
        metric_name  = get_custom_object_name(metric)
        if metric_name is None:
          raise ValueError(
               'Metric should be a callable, found:  {}'.format(metric))

      metric_obj  = metrics_mod.MeanMetricWrapper(metric_obj, name=metric_name)

    return metric_obj

  def _should_broadcast(self, obj):
     # e.g.  'mse'.
    if not nest.is_nested(obj):
      return True
     # e.g.  ['mse'] or ['mse', 'mae'].
    return (isinstance(obj, (list, tuple)) and
            not any(nest.is_nested(o) for o in obj))

  def _copy_object(self, obj):
    if isinstance(obj, metrics_mod.Metric):
      return obj.__class__.from_config(obj.get_config())
    return obj   # Can be a function or `None`.


def create_pseudo_output_names(outputs):
   """Create pseudo output names for a subclassed Model."""
   return _create_pseudo_names(outputs, prefix='output_')


def create_pseudo_input_names(inputs):
   """Create pseudo input names for a subclassed Model."""
   return _create_pseudo_names(inputs, prefix='input_')


def _create_pseudo_names(tensors, prefix):
   """Creates pseudo {input | output} names for subclassed Models.

  Warning: this function should only be used to define default
  names for `Metics` and `SavedModel`. No other use cases should
  rely on a `Model`'s input or output names.

  Example with dict:

  `{'a': [x1, x2], 'b': x3}` becomes:
  `['a_1', 'a_2', 'b']`

  Example with list:

  `[x, y]` becomes:
  `['output_1', 'output_2']`

  Args:
    tensors: `Model`'s outputs or inputs.
    prefix: 'output_' for outputs, 'input_' for inputs.

  Returns:
    Flattened list of pseudo names.
   """

  def one_index(ele):
     # Start with "output_1" instead of "output_0".
    if isinstance(ele, int):
      return ele + 1
    return ele

  flat_paths  = list(nest.yield_flat_paths(tensors))
  flat_paths  = nest.map_structure(one_index, flat_paths)
  names  = []
  for path in flat_paths:
    if not path:
      name  = prefix  + '1'   # Single output.
    else:
      name  = '_'.join(str(p) for p in path)
      if isinstance(path[0], int):
        name  = prefix  + name
    names.append(name)
  return names


def map_to_output_names(y_pred, output_names, struct):
   """Maps a dict to a list using `output_names` as keys.

  This is a convenience feature only. When a `Model`'s outputs
  are a list, you can specify per-output losses and metrics as
  a dict, where the keys are the output names. If you specify
  per-output losses and metrics via the same structure as the
  `Model`s outputs (recommended), no mapping is performed.

  For the Functional API, the output names are the names of the
  last layer of each output. For the Subclass API, the output names
  are determined by `create_pseudo_output_names`  (For example:
  `['output_1', 'output_2']` for a list of outputs).

  This mapping preserves backwards compatibility for `compile` and
  `fit`

  Args:
    y_pred: Sample outputs of the Model, to determine if this convenience
      feature should be applied  (struct is returned unmodified if `y_pred`
      isn't a flat list).
    output_names: List. The names of the outputs of the Model.
    struct: The structure to map.

  Returns:
    `struct` mapped to a list in same order as `output_names`.
   """
  single_output  = not nest.is_nested(y_pred)
  outputs_are_flat_list  = (not single_output and
                           isinstance(y_pred, (list, tuple)) and
                           not any(nest.is_nested(y_p) for y_p in y_pred))

  if (single_output or outputs_are_flat_list) and isinstance(struct, dict):
    output_names  = output_names or create_pseudo_output_names(y_pred)
    struct  = copy