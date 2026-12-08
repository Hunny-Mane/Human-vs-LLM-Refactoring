"""
Tests for pandas.core.arrays.interval.IntervalArray.
"""
import datetime
import operator

import numpy as np
import pytest

from pandas import (
    DataFrame,
    Index,
    Interval,
    IntervalIndex,
    Series,
    Timestamp,
    date_range,
    to_datetime,
)
import pandas._libs.interval as lib_interval
from pandas.core.arrays import IntervalArray
from pandas.core.arrays.interval import (
    IntervalOps,
    IntervalOpsMixin,
    _interval_ops,
)
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.arrays.interval import _interval_ops as interval_ops
from pandas.core.