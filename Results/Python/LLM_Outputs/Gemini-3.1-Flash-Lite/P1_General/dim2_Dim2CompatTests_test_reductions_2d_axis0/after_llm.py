"""
Tests for 2D compatibility.
"""
import numpy as np
import pytest

from pandas._libs.missing import is_matching_na

from pandas.core.dtypes.common import (
    is_bool_dtype,
    is_integer_dtype,
)

import pandas as pd
import pandas._testing as tm
from pandas.core.arrays.integer import NUMPY_INT_TO_DTYPE


class Dim2CompatTests:
    # Note: these are ONLY for ExtensionArray subclasses that support 2D arrays.
    #  i.e. not for pyarrow-backed EAs.

    @pytest.fixture(autouse=True)
    def skip_if_doesnt_support_2d(self, dtype, request):
        if not dtype._supports_2d:
            # In cases where we are mixed in to ExtensionTests, we only want to
            #  skip tests that are defined in Dim2CompatTests
            if request.node._obj.__qualname__.startswith("Dim2CompatTests"):
                pytest.skip(f"{dtype} does not support 2D.")

    def test_transpose(self, data):
        arr2d = data.repeat(2).reshape(-1, 2)
        assert arr2d.shape[0] != arr2d.shape[-1]
        assert arr2d.T.shape == arr2d.shape[::-1]

    def test_frame_from_2d_array(self, data):
        arr2d = data.repeat(2).reshape(-1, 2)
        df = pd.DataFrame(arr2d)
        expected = pd.DataFrame({0: arr2d[:, 0], 1: arr2d[:, 1]})
        tm.assert_frame_equal(df, expected)

    def test_swapaxes(self, data):
        arr2d = data.repeat(2).reshape(-1, 2)
        result = arr2d.swapaxes(0, 1)
        tm.assert_extension_array_equal(result, arr2d.T)

    def test_delete_2d(self, data):
        arr2d = data.repeat(3).reshape(-1, 3)

        # axis = 0
        result = arr2d.delete(1, axis=0)
        expected = data.delete(1).repeat(3).reshape(-1, 3)
        tm.assert_extension_array_equal(result, expected)

        # axis = 1
        result = arr2d.delete(1, axis=1)
        expected = data.repeat(2).reshape(-1, 2)
        tm.assert_extension_array_equal(result, expected)

    def test_take_2d(self, data):
        arr2d = data.reshape(-1, 1)
        result = arr2d.take([0, 0, -1], axis=0)
        expected = data.take([0, 0, -1]).reshape(-1, 1)
        tm.assert_extension_array_equal(result, expected)

    def test_repr_2d(self, data):
        for shape in [(1, -1), (-1, 1)]:
            res = repr(data.reshape(shape))
            assert res.count(f"<{type(data).__name__}") == 1

    def test_reshape(self, data):
        arr2d = data.reshape(-1, 1)
        assert arr2d.shape == (data.size, 1)
        assert len(arr2d) == len(data)

        with pytest.raises(ValueError):
            data.reshape((data.size, 2))
        with pytest.raises(ValueError):
            data.reshape(data.size, 2)

    def test_getitem_2d(self, data):
        arr2d = data.reshape(1, -1)

        result = arr2d[0]
        tm.assert_extension_array_equal(result, data)

        for idx in [1, -2]:
            with pytest.raises(IndexError):
                arr2d[idx]

        for slc in [slice(None), (slice(None), slice(None))]:
            tm.assert_extension_array_equal(arr2d[slc], arr2d)

        tm.assert_extension_array_equal(arr2d[:, 0], data[[0]])
        tm.assert_extension_array_equal(data[:, np.newaxis], arr2d.T)

    def test_iter_2d(self, data):
        arr2d = data.reshape(1, -1)
        objs = list(iter(arr2d))
        assert len(objs) == arr2d.shape[0]

        for obj in objs:
            assert isinstance(obj, type(data))
            assert obj.dtype == data.dtype
            assert obj.ndim == 1
            assert len(obj) == arr2d.shape[1]

    def test_tolist_2d(self, data):
        arr2d = data.reshape(1, -1)
        result = arr2d.tolist()
        assert result == [data.tolist()]
        assert all(isinstance(x, list) for x in result)

    def test_concat_2d(self, data):
        left = type(data)._concat_same_type([data, data]).reshape(-1, 2)
        right = left.copy()

        # axis=0
        result = left._concat_same_type([left, right], axis=0)
        expected = data._concat_same_type([data] * 4).reshape(-1, 2)
        tm.assert_extension_array_equal(result, expected)

        # axis=1
        result = left._concat_same_type([left, right], axis=1)
        assert result.shape == (len(data), 4)
        tm.assert_extension_array_equal(result[:, :2], left)
        tm.assert_extension_array_equal(result[:, 2:], right)

        with pytest.raises(ValueError, match="axis 2 is out of bounds"):
            left._concat_same_type([left, right], axis=2)

    @pytest.mark.parametrize("method", ["backfill", "pad"])
    def test_fillna_2d_method(self, data_missing, method):
        arr = data_missing.repeat(2).reshape(2, 2)
        result = arr._pad_or_backfill(method=method, limit=None)
        expected = data_missing._pad_or_backfill(method=method).repeat(2).reshape(2, 2)
        tm.assert_extension_array_equal(result, expected)

        arr2 = arr[::-1]
        result2 = arr2._pad_or_backfill(method=method, limit=None)
        expected2 = data_missing[::-1]._pad_or_backfill(method=method).repeat(2).reshape(2, 2)
        tm.assert_extension_array_equal(result2, expected2)

    @pytest.mark.parametrize("method", ["mean", "median", "var", "std", "sum", "prod"])
    def test_reductions_2d_axis_none(self, data, method):
        arr2d = data.reshape(1, -1)
        try:
            expected = getattr(data, method)()
            result = getattr(arr2d, method)(axis=None)
            assert is_matching_na(result, expected) or result == expected
        except Exception as err:
            with pytest.raises(type(err)):
                getattr(arr2d, method)(axis=None)

    @pytest.mark.parametrize("method", ["mean", "median", "var", "std", "sum", "prod"])
    @pytest.mark.parametrize("min_count", [0, 1])
    def test_reductions_2d_axis0(self, data, method, min_count):
        if min_count == 1 and method not in ["sum", "prod"]:
            pytest.skip(f"min_count not relevant for {method}")

        arr2d = data.reshape(1, -1)
        kwargs = {"ddof": 0} if method in ["std", "var"] else {"min_count": min_count} if method in ["sum", "prod"] else {}

        try:
            result = getattr(arr2d, method)(axis=0, **kwargs)
        except Exception as err:
            with pytest.raises(type(err)):
                getattr(data, method)()
            return

        def get_reduction_result_dtype(dtype):
            if dtype.itemsize == 8: return dtype
            return NUMPY_INT_TO_DTYPE[np.dtype(int if dtype.kind in "ib" else "uint")]

        if method in ["sum", "prod"]:
            expected = data.astype(get_reduction_result_dtype(data.dtype)) if data.dtype.kind in "iub" else data
            if min_count == 0:
                expected = expected.fillna(1 if method == "prod" else 0)
            tm.assert_extension_array_equal(result, expected)
        elif method == "median":
            tm.assert_extension_array_equal(result, data)
        elif method in ["mean", "std", "var"]:
            d = data.astype("Float64") if is_integer_dtype(data) or is_bool_dtype(data) else data
            tm.assert_extension_array_equal(result, d if method == "mean" else d - d)

    @pytest.mark.parametrize("method", ["mean", "median", "var", "std", "sum", "prod"])
    def test_reductions_2d_axis1(self, data, method):
        arr2d = data.reshape(1, -1)
        try:
            result = getattr(arr2d, method)(axis=1)
        except Exception as err:
            with pytest.raises(type(err)):
                getattr(data, method)()
            return
        assert result.shape == (1,)
        expected_scalar = getattr(data, method)()
        assert is_matching_na(result[0], expected_scalar) or result[0] == expected_scalar


class NDArrayBacked2DTests(Dim2CompatTests):
    def test_copy_order(self, data):
        arr2d = data.repeat(2).reshape(-1, 2)
        assert arr2d._ndarray.flags["C_CONTIGUOUS"]
        assert arr2d.copy()._ndarray.flags["C_CONTIGUOUS"]
        assert arr2d.copy("F")._ndarray.flags["F_CONTIGUOUS"]
        assert arr2d.copy("K")._ndarray.flags["C_CONTIGUOUS"]
        assert arr2d.T.copy("K")._ndarray.flags["F_CONTIGUOUS"]

        with pytest.raises(ValueError, match="order must be one of"):
            arr2d.copy("Q")

        arr_nc = arr2d[::2]
        assert arr_nc.copy()._ndarray.flags["C_CONTIGUOUS"]
        assert arr_nc.copy("C")._ndarray.flags["C_CONTIGUOUS"]
        assert arr_nc.copy("F")._ndarray.flags["F_CONTIGUOUS"]
        assert arr_nc.copy("K")._ndarray.flags["C_CONTIGUOUS"]