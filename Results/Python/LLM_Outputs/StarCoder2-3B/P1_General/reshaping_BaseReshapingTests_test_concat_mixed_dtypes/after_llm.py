```
import numpy as np
import pytest

import pandas as pd
from pandas import (
    DataFrame,
    Index,
    Series,
    Timestamp,
    date_range,
    period_range,
    to_datetime,
)
import pandas._testing as tm
from pandas.core.arrays import PeriodArray
from pandas.core.arrays.datetimes import DatetimeArray


@pytest.fixture(params=["datetime64", "datetime64[ns]"])
def datetime64_ns(request):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_tz(request):
    return request.param


@pytest.fixture(params=["datetime64[ns, UTC]"])
def datetime64_ns_tz_utc(request):
    return request.param


@pytest.fixture(params=["datetime64[ns, Asia/Tokyo]"])
def datetime64_ns_tz_asia_tokyo(request):
    return request.param


@pytest.fixture(params=["datetime64[ns, Asia/Tokyo]"])
def datetime64_ns_tz_asia_tokyo_tz(request):
    return request.param


@pytest.fixture(params=["datetime64[ns, Asia/Tokyo]"])
def datetime64_ns_tz_asia_tokyo_tz_utc(request):
    return request.param


@pytest.fixture(params=["datetime64[ns, Asia/Tokyo]"])
def datetime64_ns_tz_asia_tokyo_tz_utc_naive(request):
    return request.param


@pytest.fixture(params=["datetime64[ns, Asia/Tokyo]"])
def datetime64_ns_tz_asia_tokyo_tz_naive(request):
    return request.param


@pytest.fixture(params=["datetime64[ns, Asia/Tokyo]"])
def datetime64_ns_tz_asia_tokyo_tz_naive_utc(request):
    return request.param


@pytest.fixture(params=["datetime64[ns, Asia/Tokyo]"])
def datetime64_ns_tz_asia_tokyo_tz_naive_utc_naive(request):
    return request.param


@pytest.fixture(params=["datetime64[ns, Asia/Tokyo]"])
def datetime64_ns_tz_asia_tokyo_tz_naive_utc_naive_tz(request):
    return request.param


@pytest.fixture(params=["datetime64[ns, UTC]"])
def datetime64_ns_tz_utc_naive(request):
    return request.param


@pytest.fixture(params=["datetime64[ns, UTC]"])
def datetime64_ns_tz_utc_naive_tz(request):
    return request.param


@pytest.fixture(params=["datetime64[ns, UTC]"])
def datetime64_ns_tz_utc_naive_tz_naive(request):
    return request.param


@pytest.fixture(params=["datetime64[ns, UTC]"])
def datetime64_ns_tz_utc_naive_tz_naive_utc(request):
    return request.param


@pytest.fixture(params=["datetime64[ns, UTC]"])
def datetime64_ns_tz_utc_naive_tz_naive_utc_naive(request):
    return request.param


@pytest.fixture(params=["datetime64[ns, UTC]"])
def datetime64_ns_tz_utc_naive_tz_naive_utc_naive_tz(request):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive(request):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz(request):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive(request):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc(request):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive(request):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz(request):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive(request):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz(request):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive(request):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz(request):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive(request):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz(request):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive(
    request,
):
    return request.param


@pytest.fixture(params=["datetime64[ns]"])
def datetime64_ns_naive_tz_naive_utc_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_naive_tz_na