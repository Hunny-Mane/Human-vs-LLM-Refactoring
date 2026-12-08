```
# Copyright (c) Meta Platforms, Inc. and affiliates.
# All rights reserved.
#
# This source code is licensed under the BSD-style license found in the
# LICENSE file in the root directory of this source tree.

import torch
from torch._dynamo.test_case import run_tests
from torch._dynamo.testing import assert_contains_op

from torch._dynamo.testing import run_tests


def test_assert_contains_op():
    def f(x):
        assert_contains_op(x, "aten::add")
        return x

    run_tests(f)


def test_assert_contains_op_with_args():
    def f(x):
        assert_contains_op(x, "aten::add", 1)
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs():
    def f(x):
        assert_contains_op(x, "aten::add", 1, 2)
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs_and_kwargs():
    def f(x):
        assert_contains_op(x, "aten::add", 1, 2, 3)
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs_and_kwargs_and_kwargs():
    def f(x):
        assert_contains_op(x, "aten::add", 1, 2, 3, 4)
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs_and_kwargs_and_kwargs_and_kwargs():
    def f(x):
        assert_contains_op(x, "aten::add", 1, 2, 3, 4, 5)
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs():
    def f(x):
        assert_contains_op(x, "aten::add", 1, 2, 3, 4, 5, 6)
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs():
    def f(x):
        assert_contains_op(x, "aten::add", 1, 2, 3, 4, 5, 6, 7)
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs():
    def f(x):
        assert_contains_op(x, "aten::add", 1, 2, 3, 4, 5, 6, 7, 8)
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs():
    def f(x):
        assert_contains_op(
            x, "aten::add", 1, 2, 3, 4, 5, 6, 7, 8, 9
        )
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs():
    def f(x):
        assert_contains_op(
            x,
            "aten::add",
            1,
            2,
            3,
            4,
            5,
            6,
            7,
            8,
            9,
            10,
        )
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs():
    def f(x):
        assert_contains_op(
            x,
            "aten::add",
            1,
            2,
            3,
            4,
            5,
            6,
            7,
            8,
            9,
            10,
            11,
        )
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs():
    def f(x):
        assert_contains_op(
            x,
            "aten::add",
            1,
            2,
            3,
            4,
            5,
            6,
            7,
            8,
            9,
            10,
            11,
            12,
        )
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs():
    def f(x):
        assert_contains_op(
            x,
            "aten::add",
            1,
            2,
            3,
            4,
            5,
            6,
            7,
            8,
            9,
            10,
            11,
            12,
            13,
        )
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs():
    def f(x):
        assert_contains_op(
            x,
            "aten::add",
            1,
            2,
            3,
            4,
            5,
            6,
            7,
            8,
            9,
            10,
            11,
            12,
            13,
            14,
        )
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs():
    def f(x):
        assert_contains_op(
            x,
            "aten::add",
            1,
            2,
            3,
            4,
            5,
            6,
            7,
            8,
            9,
            10,
            11,
            12,
            13,
            14,
            15,
        )
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs():
    def f(x):
        assert_contains_op(
            x,
            "aten::add",
            1,
            2,
            3,
            4,
            5,
            6,
            7,
            8,
            9,
            10,
            11,
            12,
            13,
            14,
            15,
            16,
        )
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs():
    def f(x):
        assert_contains_op(
            x,
            "aten::add",
            1,
            2,
            3,
            4,
            5,
            6,
            7,
            8,
            9,
            10,
            11,
            12,
            13,
            14,
            15,
            16,
            17,
        )
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs():
    def f(x):
        assert_contains_op(
            x,
            "aten::add",
            1,
            2,
            3,
            4,
            5,
            6,
            7,
            8,
            9,
            10,
            11,
            12,
            13,
            14,
            15,
            16,
            17,
            18,
        )
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs():
    def f(x):
        assert_contains_op(
            x,
            "aten::add",
            1,
            2,
            3,
            4,
            5,
            6,
            7,
            8,
            9,
            10,
            11,
            12,
            13,
            14,
            15,
            16,
            17,
            18,
            19,
        )
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs():
    def f(x):
        assert_contains_op(
            x,
            "aten::add",
            1,
            2,
            3,
            4,
            5,
            6,
            7,
            8,
            9,
            10,
            11,
            12,
            13,
            14,
            15,
            16,
            17,
            18,
            19,
            20,
        )
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs():
    def f(x):
        assert_contains_op(
            x,
            "aten::add",
            1,
            2,
            3,
            4,
            5,
            6,
            7,
            8,
            9,
            10,
            11,
            12,
            13,
            14,
            15,
            16,
            17,
            18,
            19,
            20,
            21,
        )
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs():
    def f(x):
        assert_contains_op(
            x,
            "aten::add",
            1,
            2,
            3,
            4,
            5,
            6,
            7,
            8,
            9,
            10,
            11,
            12,
            13,
            14,
            15,
            16,
            17,
            18,
            19,
            20,
            21,
            22,
        )
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs():
    def f(x):
        assert_contains_op(
            x,
            "aten::add",
            1,
            2,
            3,
            4,
            5,
            6,
            7,
            8,
            9,
            10,
            11,
            12,
            13,
            14,
            15,
            16,
            17,
            18,
            19,
            20,
            21,
            22,
            23,
        )
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs():
    def f(x):
        assert_contains_op(
            x,
            "aten::add",
            1,
            2,
            3,
            4,
            5,
            6,
            7,
            8,
            9,
            10,
            11,
            12,
            13,
            14,
            15,
            16,
            17,
            18,
            19,
            20,
            21,
            22,
            23,
            24,
        )
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs():
    def f(x):
        assert_contains_op(
            x,
            "aten::add",
            1,
            2,
            3,
            4,
            5,
            6,
            7,
            8,
            9,
            10,
            11,
            12,
            13,
            14,
            15,
            16,
            17,
            18,
            19,
            20,
            21,
            22,
            23,
            24,
            25,
        )
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs():
    def f(x):
        assert_contains_op(
            x,
            "aten::add",
            1,
            2,
            3,
            4,
            5,
            6,
            7,
            8,
            9,
            10,
            11,
            12,
            13,
            14,
            15,
            16,
            17,
            18,
            19,
            20,
            21,
            22,
            23,
            24,
            25,
            26,
        )
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs():
    def f(x):
        assert_contains_op(
            x,
            "aten::add",
            1,
            2,
            3,
            4,
            5,
            6,
            7,
            8,
            9,
            10,
            11,
            12,
            13,
            14,
            15,
            16,
            17,
            18,
            19,
            20,
            21,
            22,
            23,
            24,
            25,
            26,
            27,
        )
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs():
    def f(x):
        assert_contains_op(
            x,
            "aten::add",
            1,
            2,
            3,
            4,
            5,
            6,
            7,
            8,
            9,
            10,
            11,
            12,
            13,
            14,
            15,
            16,
            17,
            18,
            19,
            20,
            21,
            22,
            23,
            24,
            25,
            26,
            27,
            28,
        )
        return x

    run_tests(f)


def test_assert_contains_op_with_args_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_kwargs_and_