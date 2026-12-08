```
# Copyright (c) Meta Platforms, Inc. and affiliates.
# All rights reserved.
#
# This source code is licensed under the BSD-style license found in the
# LICENSE file in the root directory of this source tree.

import unittest

import torch

from torch._dynamo.test_case import run_tests
from torch._dynamo.testing import (
    run_tests_as_script,
    run_tests_with_injection,
    run_tests_with_injection_and_tracing,
)
from torch._dynamo.testing.common_utils import (
    assert_no_op,
    assert_no_op_in_graph,
    assert_no_op_in_graph_with_tracing,
    assert_no_op_in_graph_with_tracing_and_injection,
    assert_no_op_in_graph_with_tracing_and_injection_and_tracing,
)
from torch._dynamo.testing.utils import assert_no_op_in_graph_with_tracing_and_injection_and_tracing


class TestNoOp(unittest.TestCase):
    def test_no_op(self):
        assert_no_op(torch.ones(2, 2))

    def test_no_op_in_graph(self):
        assert_no_op_in_graph(torch.ones(2, 2))

    def test_no_op_in_graph_with_tracing(self):
        assert_no_op_in_graph_with_tracing(torch.ones(2, 2))

    def test_no_op_in_graph_with_tracing_and_injection(self):
        assert_no_op_in_graph_with_tracing_and_injection(torch.ones(2, 2))

    def test_no_op_in_graph_with_tracing_and_injection_and_tracing(self):
        assert_no_op_in_graph_with_tracing_and_injection_and_tracing(torch.ones(2, 2))

    def test_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script(self):
        assert_no_op_in_graph_with_tracing_and_injection_and_tracing(
            torch.ones(2, 2), as_script=True
        )

    def test_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script_with_injection(self):
        assert_no_op_in_graph_with_tracing_and_injection_and_tracing(
            torch.ones(2, 2), as_script=True, inject_tracing=True
        )

    def test_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script_with_injection_and_tracing(self):
        assert_no_op_in_graph_with_tracing_and_injection_and_tracing(
            torch.ones(2, 2),
            as_script=True,
            inject_tracing=True,
            inject_tracing_and_injection=True,
        )


if __name__ == "__main__":
    run_tests()
# Copyright (c) Meta Platforms, Inc. and affiliates.
# All rights reserved.
#
# This source code is licensed under the BSD-style license found in the
# LICENSE file in the root directory of this source tree.

import unittest

import torch

from torch._dynamo.testing import run_tests
from torch._dynamo.testing import run_tests_with_injection
from torch._dynamo.testing import run_tests_with_tracing
from torch._dynamo.testing import run_tests_with_tracing_and_injection
from torch._dynamo.testing.common_utils import assert_no_op, assert_no_op_in_graph
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing_and_injection
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing_and_injection_and_tracing
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script_with_injection
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script_with_injection_and_tracing


class TestNoOp(unittest.TestCase):
    def test_no_op(self):
        assert_no_op(torch.ones(2, 2))

    def test_no_op_in_graph(self):
        assert_no_op_in_graph(torch.ones(2, 2))

    def test_no_op_in_graph_with_tracing(self):
        assert_no_op_in_graph_with_tracing(torch.ones(2, 2))

    def test_no_op_in_graph_with_tracing_and_injection(self):
        assert_no_op_in_graph_with_tracing_and_injection(torch.ones(2, 2))

    def test_no_op_in_graph_with_tracing_and_injection_and_tracing(self):
        assert_no_op_in_graph_with_tracing_and_injection_and_tracing(torch.ones(2, 2))

    def test_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script(self):
        assert_no_op_in_graph_with_tracing_and_injection_and_tracing(
            torch.ones(2, 2), as_script=True
        )

    def test_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script_with_injection(self):
        assert_no_op_in_graph_with_tracing_and_injection_and_tracing(
            torch.ones(2, 2), as_script=True, inject_tracing=True
        )

    def test_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script_with_injection_and_tracing(self):
        assert_no_op_in_graph_with_tracing_and_injection_and_tracing(
            torch.ones(2, 2),
            as_script=True,
            inject_tracing=True,
            inject_tracing_and_injection=True,
        )


if __name__ == "__main__":
    run_tests()
# Copyright (c) Meta Platforms, Inc. and affiliates.
# All rights reserved.
#
# This source code is licensed under the BSD-style license found in the
# LICENSE file in the root directory of this source tree.

import unittest

import torch

from torch._dynamo.testing import run_tests
from torch._dynamo.testing import run_tests_with_tracing
from torch._dynamo.testing import run_tests_with_tracing_and_injection
from torch._dynamo.testing.common_utils import assert_no_op, assert_no_op_in_graph
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing_and_injection
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing_and_injection_and_tracing
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script_with_injection
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script_with_injection_and_tracing


class TestNoOp(unittest.TestCase):
    def test_no_op(self):
        assert_no_op(torch.ones(2, 2))

    def test_no_op_in_graph(self):
        assert_no_op_in_graph(torch.ones(2, 2))

    def test_no_op_in_graph_with_tracing(self):
        assert_no_op_in_graph_with_tracing(torch.ones(2, 2))

    def test_no_op_in_graph_with_tracing_and_injection(self):
        assert_no_op_in_graph_with_tracing_and_injection(torch.ones(2, 2))

    def test_no_op_in_graph_with_tracing_and_injection_and_tracing(self):
        assert_no_op_in_graph_with_tracing_and_injection_and_tracing(torch.ones(2, 2))

    def test_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script(self):
        assert_no_op_in_graph_with_tracing_and_injection_and_tracing(
            torch.ones(2, 2), as_script=True
        )

    def test_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script_with_injection(self):
        assert_no_op_in_graph_with_tracing_and_injection_and_tracing(
            torch.ones(2, 2), as_script=True, inject_tracing=True
        )

    def test_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script_with_injection_and_tracing(self):
        assert_no_op_in_graph_with_tracing_and_injection_and_tracing(
            torch.ones(2, 2),
            as_script=True,
            inject_tracing=True,
            inject_tracing_and_injection=True,
        )


if __name__ == "__main__":
    run_tests()
# Copyright (c) Meta Platforms, Inc. and affiliates.
# All rights reserved.
#
# This source code is licensed under the BSD-style license found in the
# LICENSE file in the root directory of this source tree.

import unittest

import torch

from torch._dynamo.testing import run_tests
from torch._dynamo.testing import run_tests_with_tracing
from torch._dynamo.testing import run_tests_with_tracing_and_injection
from torch._dynamo.testing.common_utils import assert_no_op, assert_no_op_in_graph
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing_and_injection
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing_and_injection_and_tracing
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script_with_injection
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script_with_injection_and_tracing


class TestNoOp(unittest.TestCase):
    def test_no_op(self):
        assert_no_op(torch.ones(2, 2))

    def test_no_op_in_graph(self):
        assert_no_op_in_graph(torch.ones(2, 2))

    def test_no_op_in_graph_with_tracing(self):
        assert_no_op_in_graph_with_tracing(torch.ones(2, 2))

    def test_no_op_in_graph_with_tracing_and_injection(self):
        assert_no_op_in_graph_with_tracing_and_injection(torch.ones(2, 2))

    def test_no_op_in_graph_with_tracing_and_injection_and_tracing(self):
        assert_no_op_in_graph_with_tracing_and_injection_and_tracing(torch.ones(2, 2))

    def test_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script(self):
        assert_no_op_in_graph_with_tracing_and_injection_and_tracing(
            torch.ones(2, 2), as_script=True
        )

    def test_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script_with_injection(self):
        assert_no_op_in_graph_with_tracing_and_injection_and_tracing(
            torch.ones(2, 2), as_script=True, inject_tracing=True
        )

    def test_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script_with_injection_and_tracing(self):
        assert_no_op_in_graph_with_tracing_and_injection_and_tracing(
            torch.ones(2, 2),
            as_script=True,
            inject_tracing=True,
            inject_tracing_and_injection=True,
        )


if __name__ == "__main__":
    run_tests()
# Copyright (c) Meta Platforms, Inc. and affiliates.
# All rights reserved.
#
# This source code is licensed under the BSD-style license found in the
# LICENSE file in the root directory of this source tree.

import unittest

import torch

from torch._dynamo.testing import run_tests
from torch._dynamo.testing import run_tests_with_tracing
from torch._dynamo.testing import run_tests_with_tracing_and_injection
from torch._dynamo.testing.common_utils import assert_no_op, assert_no_op_in_graph
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing_and_injection
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing_and_injection_and_tracing
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script_with_injection
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script_with_injection_and_tracing


class TestNoOp(unittest.TestCase):
    def test_no_op(self):
        assert_no_op(torch.ones(2, 2))

    def test_no_op_in_graph(self):
        assert_no_op_in_graph(torch.ones(2, 2))

    def test_no_op_in_graph_with_tracing(self):
        assert_no_op_in_graph_with_tracing(torch.ones(2, 2))

    def test_no_op_in_graph_with_tracing_and_injection(self):
        assert_no_op_in_graph_with_tracing_and_injection(torch.ones(2, 2))

    def test_no_op_in_graph_with_tracing_and_injection_and_tracing(self):
        assert_no_op_in_graph_with_tracing_and_injection_and_tracing(torch.ones(2, 2))

    def test_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script(self):
        assert_no_op_in_graph_with_tracing_and_injection_and_tracing(
            torch.ones(2, 2), as_script=True
        )

    def test_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script_with_injection(self):
        assert_no_op_in_graph_with_tracing_and_injection_and_tracing(
            torch.ones(2, 2), as_script=True, inject_tracing=True
        )

    def test_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script_with_injection_and_tracing(self):
        assert_no_op_in_graph_with_tracing_and_injection_and_tracing(
            torch.ones(2, 2),
            as_script=True,
            inject_tracing=True,
            inject_tracing_and_injection=True,
        )


if __name__ == "__main__":
    run_tests()
# Copyright (c) Meta Platforms, Inc. and affiliates.
# All rights reserved.
#
# This source code is licensed under the BSD-style license found in the
# LICENSE file in the root directory of this source tree.

import unittest

import torch

from torch._dynamo.testing import run_tests
from torch._dynamo.testing import run_tests_with_tracing
from torch._dynamo.testing import run_tests_with_tracing_and_injection
from torch._dynamo.testing.common_utils import assert_no_op, assert_no_op_in_graph
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing_and_injection
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing_and_injection_and_tracing
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script_with_injection
from torch._dynamo.testing.common_utils import assert_no_op_in_graph_with_tracing_and_injection_and_tracing_as_script_with_injection_and_tracing


class TestNoOp(unittest.TestCase):
    def test_no_op(self):
        assert_no_op(torch.ones(2, 2))

    def test_no_op_in_graph(self