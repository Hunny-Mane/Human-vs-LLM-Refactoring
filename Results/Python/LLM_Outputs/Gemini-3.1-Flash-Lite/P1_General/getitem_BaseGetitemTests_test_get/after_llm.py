import numpy as np
import pytest

import pandas as pd
import pandas._testing as tm


class BaseGetitemTests:
    """Tests for ExtensionArray.__getitem__."""

    def test_iloc_series(self, data):
        ser = pd.Series(data)
        expected = pd.Series(data[:4])

        result = ser.iloc[:4]
        tm.assert_series_equal(result, expected)

        result = ser.iloc[[0, 1, 2, 3]]
        tm.assert_series_equal(result, expected)

    def test_iloc_frame(self, data):
        df = pd.DataFrame({"A": data, "B": np.arange(len(data), dtype="int64")})
        expected_frame = pd.DataFrame({"A": data[:4]})
        expected_series = pd.Series(data[:4], name="A")

        # slice -> frame
        tm.assert_frame_equal(df.iloc[:4, [0]], expected_frame)

        # sequence -> frame
        tm.assert_frame_equal(df.iloc[[0, 1, 2, 3], [0]], expected_frame)

        # slice/sequence -> series
        tm.assert_series_equal(df.iloc[:4, 0], expected_series)
        tm.assert_series_equal(df.iloc[:4, 0], expected_series)

        # GH#32959 slice columns with step
        tm.assert_frame_equal(df.iloc[:, ::2], df[["A"]])
        tm.assert_frame_equal(df[["B", "A"]].iloc[:, ::2], df[["B"]])

    def test_iloc_frame_single_block(self, data):
        # GH#32959 null slice along index, slice along columns with single-block
        df = pd.DataFrame({"A": data})

        for slice_obj in [slice(None), slice(None, 1), slice(None, 2), slice(None, None, 2), slice(-1, None)]:
            tm.assert_frame_equal(df.iloc[:, slice_obj], df)

        tm.assert_frame_equal(df.iloc[:, 1:2], df.iloc[:, :0])

    def test_loc_series(self, data):
        ser = pd.Series(data)
        expected = pd.Series(data[:4])

        tm.assert_series_equal(ser.loc[:3], expected)
        tm.assert_series_equal(ser.loc[[0, 1, 2, 3]], expected)

    def test_loc_frame(self, data):
        df = pd.DataFrame({"A": data, "B": np.arange(len(data), dtype="int64")})
        expected_frame = pd.DataFrame({"A": data[:4]})
        expected_series = pd.Series(data[:4], name="A")

        tm.assert_frame_equal(df.loc[:3, ["A"]], expected_frame)
        tm.assert_frame_equal(df.loc[[0, 1, 2, 3], ["A"]], expected_frame)
        tm.assert_series_equal(df.loc[:3, "A"], expected_series)
        tm.assert_series_equal(df.loc[:3, "A"], expected_series)

    def test_loc_iloc_frame_single_dtype(self, data):
        # GH#27110 bug in ExtensionBlock.iget caused df.iloc[n] to incorrectly return a scalar
        df = pd.DataFrame({"A": data})
        
        expected_loc = pd.Series([data[2]], index=["A"], name=2, dtype=data.dtype)
        tm.assert_series_equal(df.loc[2], expected_loc)

        expected_iloc = pd.Series([data[-1]], index=["A"], name=len(data) - 1, dtype=data.dtype)
        tm.assert_series_equal(df.iloc[-1], expected_iloc)

    def test_getitem_scalar(self, data):
        assert isinstance(data[0], data.dtype.type)
        assert isinstance(pd.Series(data)[0], data.dtype.type)

    def test_getitem_invalid(self, data):
        msg = (
            r"only integers, slices \(`:`\), ellipsis \(`...`\), numpy.newaxis "
            r"\(`None`\) and integer or boolean arrays are valid indices"
        )
        with pytest.raises(IndexError, match=msg):
            data["foo"]
        with pytest.raises(IndexError, match=msg):
            data[2.5]

        ub = len(data)
        msg = "|".join([
            "list index out of range", "index out of bounds", "Out of bounds access",
            f"loc must be an integer between -{ub} and {ub}",
            f"index {ub+1} is out of bounds for axis 0 with size {ub}",
            f"index -{ub+1} is out of bounds for axis 0 with size {ub}",
        ])
        with pytest.raises(IndexError, match=msg):
            data[ub + 1]
        with pytest.raises(IndexError, match=msg):
            data[-ub - 1]

    def test_getitem_scalar_na(self, data_missing, na_cmp, na_value):
        assert na_cmp(data_missing[0], na_value)

    def test_getitem_empty(self, data):
        result = data[[]]
        assert len(result) == 0
        assert isinstance(result, type(data))
        tm.assert_extension_array_equal(result, data[np.array([], dtype="int64")])

    def test_getitem_mask(self, data):
        mask = np.zeros(len(data), dtype=bool)
        
        # Empty mask
        result = data[mask]
        assert len(result) == 0 and isinstance(result, type(data))
        
        ser = pd.Series(data)
        result = ser[mask]
        assert len(result) == 0 and result.dtype == data.dtype

        # Non-empty mask
        mask[0] = True
        assert len(data[mask]) == 1 and isinstance(data[mask], type(data))
        assert len(ser[mask]) == 1 and ser[mask].dtype == data.dtype

    def test_getitem_mask_raises(self, data):
        msg = f"Boolean index has wrong length: 2 instead of {len(data)}"
        with pytest.raises(IndexError, match=msg):
            data[np.array([True, False])]
        with pytest.raises(IndexError, match=pd.array([True, False], dtype="boolean")):
            data[pd.array([True, False], dtype="boolean")]

    def test_getitem_boolean_array_mask(self, data):
        mask = pd.array(np.zeros(data.shape, dtype="bool"), dtype="boolean")
        
        result = data[mask]
        assert len(result) == 0 and isinstance(result, type(data))
        
        mask[:5] = True
        expected = data.take([0, 1, 2, 3, 4])
        tm.assert_extension_array_equal(data[mask], expected)
        tm.assert_series_equal(pd.Series(data)[mask], pd.Series(expected))

    def test_getitem_boolean_na_treated_as_false(self, data):
        mask = pd.array(np.zeros(data.shape, dtype="bool"), dtype="boolean")
        mask[:2] = pd.NA
        mask[2:4] = True

        tm.assert_extension_array_equal(data[mask], data[mask.fillna(False)])
        tm.assert_series_equal(pd.Series(data)[mask], pd.Series(data)[mask.fillna(False)])

    @pytest.mark.parametrize("idx", [[0, 1, 2], pd.array([0, 1, 2], dtype="Int64"), np.array([0, 1, 2])],
                             ids=["list", "integer-array", "numpy-array"])
    def test_getitem_integer_array(self, data, idx):
        result = data[idx]
        assert len(result) == 3 and isinstance(result, type(data))
        tm.assert_extension_array_equal(result, data.take([0, 1, 2]))
        tm.assert_series_equal(pd.Series(data)[idx], pd.Series(data.take([0, 1, 2])))

    @pytest.mark.parametrize("idx", [[0, 1, 2, pd.NA], pd.array([0, 1, 2, pd.NA], dtype="Int64")],
                             ids=["list", "integer-array"])
    def test_getitem_integer_with_missing_raises(self, data, idx):
        with pytest.raises(ValueError, match="Cannot index with an integer indexer containing NA values"):
            data[idx]

    @pytest.mark.xfail(reason="Tries label-based and raises KeyError")
    @pytest.mark.parametrize("idx", [[0, 1, 2, pd.NA], pd.array([0, 1, 2, pd.NA], dtype="Int64")],
                             ids=["list", "integer-array"])
    def test_getitem_series_integer_with_missing_raises(self, data, idx):
        ser = pd.Series(data, index=[chr(100 + i) for i in range(len(data))])
        with pytest.raises(ValueError, match="Cannot index with an integer indexer containing NA values"):
            ser[idx]

    def test_getitem_slice(self, data):
        assert isinstance(data[slice(0)], type(data))
        assert isinstance(data[slice(1)], type(data))

    def test_getitem_ellipsis_and_slice(self, data):
        tm.assert_extension_array_equal(data[..., :], data)
        tm.assert_extension_array_equal(data[:, ...], data)
        tm.assert_extension_array_equal(data[..., :3], data[:3])
        tm.assert_extension_array_equal(data[:3, ...], data[:3])
        tm.assert_extension_array_equal(data[..., ::2], data[::2])
        tm.assert_extension_array_equal(data[::2, ...], data[::2])

    def test_get(self, data):
        s = pd.Series(data, index=[2 * i for i in range(len(data))])
        assert s.get(4) == s.iloc[2]
        tm.assert_series_equal(s.get([4, 6]), s.iloc[[2, 3]])
        tm.assert_series_equal(s.get(slice(2)), s.iloc[[0, 1]])
        assert s.get(-1) is None
        assert s.get(s.index.max() + 1) is None

        s_labeled = pd.Series(data[:6], index=list("abcdef"))
        assert s_labeled.get("c") == s_labeled.iloc[2]
        tm.assert_series_equal(s_labeled.get(slice("b", "d")), s_labeled.iloc[[1, 2, 3]])
        assert s_labeled.get("Z") is None

        with tm.assert_produces_warning(FutureWarning):
            assert s.get(4) == s.iloc[4]
            assert s.get(-1) == s.iloc[-1]
            assert s.get(len(s)) is None

        s_raw = pd.Series(data)
        with tm.assert_produces_warning(None):
            s2 = s_raw[::2]
        assert s2.get(1) is None

    def test_take_sequence(self, data):
        result = pd.Series(data)[[0, 1, 3]]
        assert result.iloc[0] == data[0] and result.iloc[1] == data[1] and result.iloc[2] == data[3]

    def test_take(self, data, na_value, na_cmp):
        result = data.take([0, -1])
        assert result.dtype == data.dtype and result[0] == data[0] and result[1] == data[-1]

        result = data.take([0, -1], allow_fill=True, fill_value=na_value)
        assert na_cmp(result[1], na_value)

        with pytest.raises(IndexError, match="out of bounds"):
            data.take([len(data) + 1])

    def test_take_empty(self, data, na_value, na_cmp):
        empty = data[:0]
        result = empty.take([-1], allow_fill=True)
        assert na_cmp(result[0], na_value)

        msg = "cannot do a non-empty take from an empty axes|out of bounds"
        with pytest.raises(IndexError, match=msg):
            empty.take([-1])
        with pytest.raises(IndexError, match="cannot do a non-empty take"):
            empty.take([0, 1])

    def test_take_negative(self, data):
        n = len(data)
        tm.assert_extension_array_equal(data.take([0, -n, n - 1, -1]), data.take([0, 0, n - 1, n - 1]))

    def test_take_non_na_fill_value(self, data_missing):
        fill_value = data_missing[1]
        na = data_missing[0]
        arr = data_missing._from_sequence([na, fill_value, na], dtype=data_missing.dtype)
        tm.assert_extension_array_equal(arr.take([-1, 1], fill_value=fill_value, allow_fill=True), arr.take([1, 1]))

    def test_take_pandas_style_negative_raises(self, data, na_value):
        with pytest.raises(ValueError, match=""):
            data.take([0, -2], fill_value=na_value, allow_fill=True)

    @pytest.mark.parametrize("allow_fill", [True, False])
    def test_take_out_of_bounds_raises(self, data, allow_fill):
        with pytest.raises(IndexError, match="out of bounds|out-of-bounds"):
            data[:3].take(np.asarray([0, 3]), allow_fill=allow_fill)

    def test_take_series(self, data):
        s = pd.Series(data)
        expected = pd.Series(
            data._from_sequence([data[0], data[len(data) - 1]], dtype=s.dtype),
            index=[0, len(data) - 1],
        )
        tm.assert_series_equal(s.take([0, -1]), expected)

    def test_reindex(self, data, na_value):
        s = pd.Series(data)
        tm.assert_series_equal(s.reindex([0, 1, 3]), pd.Series(data.take([0, 1, 3]), index=[0, 1, 3]))

        n = len(data)
        expected = pd.Series(data._from_sequence([na_value, data[0], na_value], dtype=s.dtype), index=[-1, 0, n])
        tm.assert_series_equal(s.reindex([-1, 0, n]), expected)

    def test_reindex_non_na_fill_value(self, data_missing):
        valid, na = data_missing[1], data_missing[0]
        arr = data_missing._from_sequence([na, valid], dtype=data_missing.dtype)
        result = pd.Series(arr).reindex([0, 1, 2], fill_value=valid)
        expected = pd.Series(data_missing._from_sequence([na, valid, valid], dtype=data_missing.dtype))
        tm.assert_series_equal(result, expected)

    def test_loc_len1(self, data):
        res = pd.DataFrame({"A": data}).loc[[0], "A"]
        assert res.ndim == 1 and res._mgr.arrays[0].ndim == 1
        if hasattr(res._mgr, "blocks"):
            assert res._mgr._block.ndim == 1

    def test_item(self, data):
        s = pd.Series(data)
        assert s[:1].item() == data[0]
        msg = "can only convert an array of size 1 to a Python scalar"
        with pytest.raises(ValueError, match=msg):
            s[:0].item()
        with pytest.raises(ValueError, match=msg):
            s.item()