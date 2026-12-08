```
"""
Tests for the pandas.plotting.scatter_matrix module.
"""
import numpy as np
import pytest

from pandas.plotting._misc import scatter_matrix

import pandas as pd
from pandas import (
    DataFrame,
    Series,
    concat,
    date_range,
    datetools,
    read_csv,
    to_datetime,
)
import pandas._testing as tm


@pytest.fixture(params=[DataFrame, Series])
def df(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df2(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df3(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df4(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df5(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df6(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df7(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df8(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df9(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df10(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df11(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df12(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df13(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df14(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df15(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df16(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df17(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df18(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df19(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df20(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df21(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df22(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df23(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df24(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df25(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df26(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df27(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df28(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df29(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df30(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df31(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df32(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df33(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df34(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df35(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df36(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df37(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df38(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df39(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df40(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df41(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df42(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df43(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df44(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df45(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest.fixture(params=[DataFrame, Series])
def df46(request):
    return DataFrame(
        {
            "a": [1, 2, 3],
            "b": [1, 2, 3],
            "c": [1, 2, 3],
            "d": [1, 2, 3],
            "e": [1, 2, 3],
        }
    )


@pytest