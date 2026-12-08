# Task: # Refactor  _clean_keys_and_objs  Refactor the `_clean_keys_and_objs` method in the `_Concatenator` class to be a stand alone, top level function. Name the new function `_clean_keys_and_objs`, exactly the same name as the existing method. Update any existing `self._clean_keys_and_objs` calls to work with the new `self._clean_keys_and_objs` function.
# Step 1: Analyze the code smells. Step 2: Output the complete refactored Python code.
"""
Concat routines.
"""
from __future__ import annotations

from collections import abc
from typing import (
    TYPE_CHECKING,
    Callable,
    Literal,
    overload,
    cast,
    warnings,
)
import numpy as np

from pandas._config import using_copy_on_write

from pandas.util._decorators import cache_readonly
from pandas.util._exceptions import find_stack_level

from pandas.core.dtypes.common import (
    is_bool,
    is_iterator,
)
from pandas.core.dtypes.concat import concat_compat
from pandas.core.dtypes.generic import (
    ABCDataFrame,
    ABCSeries,
)
from pandas.core.dtypes.missing import isna

from pandas.core.indexes.api import (
    Index,
    MultiIndex,
    all_indexes_same,
    default_index,
    ensure_index,
    get_objs_combined_axis,
    get_unanimous_names,
)
from pandas.core.internals import concatenate_managers

if TYPE_CHECKING:
    from collections.abc import (
        Hashable,
        Iterable,
        Mapping,
    )

    from pandas._typing import (
        Axis,
        AxisInt,
        HashableT,
    )

    from pandas import (
        DataFrame,
        Series,
    )


#  ---------------------------------------------------------------------
# Concatenate DataFrame objects



@overload
def concat(
    objs: Iterable[DataFrame] | Mapping[HashableT, DataFrame],
    *,
    axis: Literal[0, "index"] = ...,
    join: str = ...,
    ignore_index: bool = ...,
    keys: Iterable[HashableT] | None = ...,
    levels=...,
    names: list[HashableT] | None = ...,
    verify_integrity: bool = ...,
    sort: bool = ...,
    copy: bool | None = ...,
) -> DataFrame:
    ...



@overload
def concat(
    objs: Iterable[Series] | Mapping[HashableT, Series],
    *,
    axis: Literal[0, "index"] = ...,
    join: str = ...,
    ignore_index: bool = ...,
    keys: Iterable[HashableT] | None = ...,
    levels=...,
    names: list[HashableT] | None = ...,
    verify_integrity: bool = ...,
    sort: bool = ...,
    copy: bool | None = ...,
) -> Series:
    ...



@overload
def concat(
    objs: Iterable[Series  | DataFrame] | Mapping[HashableT, Series  | DataFrame],
    *,
    axis: Literal[0, "index"] = ...,
    join: str = ...,
    ignore_index: bool = ...,
    keys: Iterable[HashableT] | None = ...,
    levels=...,
    names: list[HashableT] | None = ...,
    verify_integrity: bool = ...,
    sort: bool = ...,
    copy: bool | None = ...,
) -> DataFrame | Series:
    ...



@overload
def concat(
    objs: Iterable[Series  | DataFrame] | Mapping[HashableT, Series  | DataFrame],
    *,
    axis: Literal[1, "columns"] = ...,
    join: str = ...,
    ignore_index: bool = ...,
    keys: Iterable[HashableT] | None = ...,
    levels=...,
    names: list[HashableT] | None = ...,
    verify_integrity: bool = ...,
    sort: bool = ...,
    copy: bool | None = ...,
) -> DataFrame:
    ...



@overload
def concat(
    objs: Iterable[Series  | DataFrame] | Mapping[HashableT, Series  | DataFrame],
    *,
    axis: Axis = ...,
    join: str = ...,
    ignore_index: bool = ...,
    keys: Iterable[HashableT] | None = ...,
    levels=...,
    names: list[HashableT] | None = ...,
    verify_integrity: bool = ...,
    sort: bool = ...,
    copy: bool | None = ...,
) -> DataFrame | Series:
    ...


def concat(
    objs: Iterable[Series  | DataFrame] | Mapping[HashableT, Series  | DataFrame],
    *,
    axis: Axis = 0,
    join: str = "outer",
    ignore_index: bool = False,
    keys: Iterable[HashableT] | None = None,
    levels=None,
    names: list[HashableT] | None = None,
    verify_integrity: bool = False,
    sort: bool = False,
    copy: bool | None = False,
) -> DataFrame | Series:
    """
    Concatenate pandas objects along a particular axis with optional set logic
    along the other axes.

    Concatenates objects along the given axis with optional set logic along
    the other axes.

    Parameters
    ----------
    objs : a sequence or mapping of Series or DataFrame objects
        If a mapping is passed, the sorted keys will be used as the `keys`
        argument.
    axis : {0, 'index', 1, 'columns'}, default 0
        The axis to concatenate along.
    join : {'inner', 'outer'}, default 'outer'
        How to handle indexes on other axis (or axes).
    ignore_index : bool, default False
        If True, do not use the index values along the concatenation axis. The
        resulting axis will be labeled 0, 1, ... n - 1. This is useful if you
        are concatenating objects where the concatenation axis does not have
        meaningful indexing information. Note the index values on the other
        axes are still respected in the join.
    keys : sequence, default None
        If multiple levels passed, should contain tuples. Construct
        hierarchical index using the passed keys as the outermost level.
    levels : list of sequences, default None
        Specific levels (unique values) to use for constructing a
        MultiIndex. Otherwise they will be inferred from the keys.
    names : list, default None
        Names for the levels in the resulting hierarchical index.
    verify_integrity : bool, default False
        Check whether the new concatenated axis contains duplicates. This can
        be very expensive relative to the actual data concatenation.
    sort : bool, default False
        Sort non-concatenation axis if it is not already aligned.

    copy : bool, default True
        If False, do not copy data unnecessarily.

    Returns
    -------
    object, type of objs
        When concatenating all ``Series`` along the index (axis=0), a ``Series``
        is returned. When ``objs`` contains at least one ``DataFrame``, a
        ``DataFrame`` is returned. When concatenating along the columns (axis=1),
        a ``DataFrame`` is returned.

    See Also
    --------
    DataFrame.join : Join DataFrames using indexes.
    DataFrame.merge : Merge DataFrames by indexes or columns.

    Notes
    -----
    The keys, levels, and names arguments are all optional.

    A walkthrough of how this method fits in with other tools for combining
    pandas objects can be found `here
    <https://pandas.pydata.org/pandas-docs/stable/user_guide/merging.html>
    `__.

    It is not recommended to build DataFrames by adding single rows in a
    for loop. Build a list of rows and make a DataFrame in a single concat.

    Examples
    --------
    Combine two ``Series``.

    >>> s1  = pd.Series(['a', 'b'])
    >>> s2  = pd.Series(['c', 'd'])
    >>> pd.concat([s1, s2])
    0    a
    1    b
    0    c
    1    d
    dtype: object

    Clear the existing index and reset it in the result by setting the
    ``ignore_index`` option to ``True``.

    >>> pd.concat([s1, s2], ignore_index=True)
    0    a
    1    b
    2    c
    3    d
    dtype: object

    Add a hierarchical index at the outermost level of
    the data with the ``keys`` argument.

    >>> pd.concat([s1, s2], keys=['s1', 's2'])
    s1  [1m0[0m    a
         [1m1[0m    b
    s2  [1m0[0m    c
         [1m1[0m    d
    dtype: object

    Label the index keys you create with the ``names`` option.

    >>> pd.concat([s1, s2], keys=['s1', 's2'],
    ...           names=['Series name', 'Row ID'])
    Series name  Row ID
    s1           [1m0[0m    a
                 [1m1[0m    b
    s2           [1m0[0m    c
                 [1m1[0m    d
    dtype: object

    Combine two ``DataFrame`` objects with identical columns.

    >>> df1 = pd.DataFrame([['a', 1], ['b', 2]],
    ...                    columns=['letter', 'number'])
    [1m0[0m  letter  number
    [1m1[0m  [1mb[0m      2
    >>> df2 = pd.DataFrame([['c', 3], ['d', 4]],
    ...                    columns=['letter', 'number'])
    [1m0[0m  letter  number
    [1m1[0m  [1mc[0m      3
    [1m2[0m  [1md[0m      4
    >>> pd.concat([df1, df2])
      letter  number
    [1m0[0m  [1ma[0m      1
    [1m1[0m  [1mb[0m      2
    [1m2[0m  [1mc[0m      3
    [1m3[0m  [1md[0m      4

    Combine ``DataFrame`` objects with overlapping columns
    and return everything. Columns outside the intersection
    will be filled with ``NaN`` values.

    >>> df3 = pd.DataFrame([['c', 3, 'cat'], ['d', 4, 'dog']],
    ...                    columns=['letter', 'number', 'animal'])
    [1m0[0m  letter  number  animal
    [1m1[0m  [1mc[0m      3    [1mcat[0m
    [1m2[0m  [1md[0m      4    [1mdog[0m
    >>> pd.concat([df1, df3], sort=False)
      letter  number  animal
    [1m0[0m  [1ma[0m      1    [1mNaN[0m
    [1m1[0m  [1mb[0m      2    [1mNaN[0m
    [1m2[0m  [1mc[0m      3    [1mcat[0m
    [1m3[0m  [1md[0m      4    [1mdog[0m

    Combine ``DataFrame`` objects with overlapping columns
    and return only those that are shared by passing ``inner`` to the
    ``join`` keyword argument.

    >>> pd.concat([df1, df3], join="inner")
      letter  number
    [1m0[0m  [1ma[0m      1
    [1m1[0m  [1mb[0m      2
    [1m2[0m  [1mc[0m      3
    [1m3[0m  [1md[0m      4

    Combine ``DataFrame`` objects horizontally along the x axis by passing
    ``axis=1``.

    >>> df4 = pd.DataFrame([['bird', 'polly'], ['monkey', 'george']],
    ...                    columns=['animal', 'name'])
    [1m0[0m  animal  name
    [1m1[0m  [1mbird[0m  polly
    [1m2[0m  [1mmonkey[0m  george
    >>> pd.concat([df1, df4], axis=1)
      letter  number  animal    name
    [1m0[0m  [1ma[0m      1    [1mNaN[0m    [1mNaN[0m
    [1m1[0m  [1mb[0m      2    [1mNaN[0m    [1mNaN[0m
    [1m2[0m  [1mc[0m      3    [1mcat[0m    [1mNaN[0m
    [1m3[0m  [1md[0m      4    [1mdog[0m    [1mNaN[0m

    Prevent the result from including duplicate index values with the
    ``verify_integrity`` option.

    >>> df5 = pd.DataFrame([1], index=['a'])
    >>> df5
       [1m0[0m
    [1ma[0m   [1m1[0m
    >>> df6 = pd.DataFrame([2], index=['a'])
    >>> df6
       [1m0[0m
    [1ma[0m   [1m2[0m
    >>> pd.concat([df5, df6], verify_integrity=True)
    Traceback (most recent call last):
        ...
    ValueError: Indexes have overlapping values: [1ma[0m

    Append a single row to the end of a ``DataFrame``.

    >>> df7 = pd.DataFrame({'a': 1, 'b': 2}, index=[0])
    [1m0[0m  [1ma[0m   [1m1[0m
    [1m1[0m  [1mb[0m   [1m2[0m
    >>> new_row = pd.Series({'a': 3, 'b': 4})
    [1m0[0m  [1ma[0m   [1m3[0m
    [1m1[0m  [1mb[0m   [1m4[0m
    >>> pd.concat([df7, new_row.to_frame().T], ignore_index=True)
        [1m0[0m  [1ma[0m
    [1m0[0m   [1m1[0m
    [1m1[0m   [1m2[0m
    [1m2[0m   [1m3[0m
    [1m3[0m   [1m4[0m

    """
    if copy is None:
        if using_copy_on_write():
            copy = False
        else:
            copy = True
    elif copy and using_copy_on_write():
        copy = False

    op =  _Concatenator(
        objs,
        axis=axis,
        ignore_index=ignore_index,
        join=join,
        keys=keys,
        levels=levels,
        names=names,
        verify_integrity=verify_integrity,
        copy=copy,
        sort=sort,
     )

    return op.get_result()


class _Concatenator:
     """
     Orchestrates a concatenation operation for BlockManagers
     """

     sort: bool

     def __init__(
        self,
        objs: Iterable[Series  | DataFrame] | Mapping[HashableT, Series  | DataFrame],
        axis: Axis = 0,
        join: str = "outer",
        keys: Iterable[HashableT] | None = None,
        levels=None,
        names: list[HashableT] | None = None,
        ignore_index: bool = False,
        verify_integrity: bool = False,
        copy: bool = True,
        sort: bool = False,
     ) -> None:
        if isinstance(objs, (ABCSeries, ABCDataFrame, str)):
            raise TypeError(
                 "first argument must be an iterable of pandas  "
                 f"objects, you passed an object of type  '{type(objs).__name__}'"
             )

        if join == "outer":
            self.intersect  = False
        elif join == "inner":
            self.intersect  = True
        else:   # pragma: no cover
            raise ValueError(
                 "Only can inner (intersect) or outer (union) join the other axis"
             )

        if not is_bool(sort):
            raise ValueError(
                 f"The 'sort' keyword only accepts boolean values;  {sort} was passed."
             )
        # Incompatible types in assignment (expression has type "Union[bool, bool]",
        # variable has type "bool")
        self.sort  = sort   # type: ignore[assignment]

        self.ignore_index = ignore_index
        self.verify_integrity = verify_integrity
        self.copy = copy

        objs, keys  = self._clean_keys_and_objs(objs, keys)

         # figure out what our result ndim is going to be
        ndims  = self._get_ndims(objs)
        sample, objs  = self._get_sample_object(objs, ndims, keys, names, levels)

         # Standardize axis parameter to int
        if sample.ndim == 1:
            from pandas import DataFrame

            axis = DataFrame._get_axis_number(axis)
            self._is_series = True
            self._is_frame = False
        else:
            sample = sample._get_block_manager_axis(axis)
            self._is_frame = True
            self._is_series = False

             # Need to flip BlockManager axis in the DataFrame special case
            axis = sample._get_block_manager_axis(1 - axis)

        self._axis = axis
        self.objs = objs
        self.keys = keys
        self.names = names or getattr(keys, "names", None)
        self.levels = levels

    def _get_ndims(self, objs: list[Series  | DataFrame]) -> set[int]:
         # figure out what our result ndim is going to be
        ndims = set()
        for obj in objs:
            if not isinstance(obj, (ABCSeries, ABCDataFrame)):
                msg = (
                    f"cannot concatenate object of type  '{type(obj)}';  "
                    "only Series and DataFrame objs are valid"
                 )
                raise TypeError(msg)

            ndims.add(obj.ndim)
        return ndims

    def _clean_keys_and_objs(
        self,
        objs: Iterable[Series  | DataFrame] | Mapping[HashableT, Series  | DataFrame],
        keys,
     ) -> tuple[list[Series  | DataFrame], Index | None]:
        if isinstance(objs, abc.Mapping):
            if keys is None:
                keys = list(objs.keys())
            objs_list = [objs[k] for k in keys]
        else:
            objs_list = list(objs)

        if len(objs_list) == 0:
            raise ValueError("No objects to concatenate")

        if keys is None:
            keys = list(com.not_none(*objs_list))
        else:
             # GH#1649
            clean_keys = []
            clean_objs = []
            if is_iterator(keys):
                keys = list(keys)
            if len(keys) != len(objs_list):
                 # GH#43485
                warnings.warn(
                     "The behavior of pd.concat with len(keys) != len(objs) is "
                     "deprecated. In a future version this will raise instead of "
                     "truncating to the smaller of the two sequences",
                    FutureWarning,
                    stacklevel=find_stack_level(),
                 )
            for k