import json
import logging
import math
from typing import Dict, List, Optional, Sequence, Tuple, Union

import torchgen.api.cpp as cpp
from torchgen.context import native_function_manager
from torchgen.model import (
    Argument,
    BackendIndex,
    BaseTy,
    BaseType,
    FunctionSchema,
    NativeFunctionsGroup,
    NativeFunctionsViewGroup,
    OptionalType,
    SelfArgument,
    TensorOptionsArguments,
    Type,
)
from torchgen.static_runtime import config

logger: logging.Logger = logging.getLogger(__name__)


def has_alias(
    arguments: Sequence[Union[Argument, SelfArgument, TensorOptionsArguments]]
) -> bool:
    for arg in arguments:
        annotation = getattr(arg, "annotation", None)
        if annotation and getattr(annotation, "alias_set", ()):
            return True
    return False


BLOCKED_OPS = frozenset((
    "sparse_sampled_addmm", "hspmm", "linalg_svdvals", "sspaddmm", "coalesce",
    "_indices", "indices", "_values", "values", "crow_indices", "col_indices",
    "floor_divide", "ger", "conj_physical", "binary_cross_entropy", "arccosh",
    "cholesky", "lu_solve", "linalg_cholesky", "linalg_householder_product",
    "linalg_ldl_solve", "_compute_linear_combination", "_make_dual", "_fw_primal",
    "_index_reduce", "_new_zeros_with_same_feature_meta", "_conj_physical",
    "binary_cross_entropy_with_logits", "bincount", "conv_tbc", "copy",
    "_copy_from", "_copy_from_and_resize", "count_nonzero",
    "cudnn_affine_grid_generator", "cudnn_affine_grid_generator_backward",
    "cudnn_grid_sampler", "diag_embed", "embedding", "embedding_dense_backward",
    "_embedding_bag_dense_backward", "_embedding_bag_per_sample_weights_backward",
    "grid_sampler_2d", "_grid_sampler_2d_cpu_fallback", "grid_sampler_3d",
    "isnan", "mkldnn_linear", "median", "nanmedian", "_sparse_sparse_matmul",
    "batch_norm_backward_elemt", "_euclidean_dist", "pixel_shuffle",
    "pixel_unshuffle", "channel_shuffle", "_reshape_nested_backward", "relu",
    "prelu", "celu", "slice_scatter", "select_scatter", "diagonal_scatter",
    "sum", "_mkldnn_transpose", "_nested_tensor_from_mask", "_nested_from_padded",
    "_nested_tensor_size", "_nested_from_padded_and_nested_example",
    "_standard_gamma_grad", "_dirichlet_grad", "native_norm", "_sparse_softmax",
    "_sparse_softmax_backward_data", "_sparse_log_softmax",
    "_sparse_log_softmax_backward_data", "zero", "_sparse_addmm", "sparse_mask",
    "_sparse_mask_projection", "_to_dense", "_coalesce", "_coalesced",
    "copy_sparse_to_sparse", "to_sparse", "to_sparse_csr", "to_sparse_csc",
    "to_mkldnn", "quantize_per_tensor_dynamic", "quantize_per_channel",
    "q_per_channel_scales", "q_per_channel_zero_points", "int_repr",
    "_make_per_channel_quantized_tensor", "set", "lift", "lift_fresh",
    "lift_fresh_copy", "masked_scatter", "_masked_softmax",
    "_masked_softmax_backward", "put", "index_reduce", "trace",
    "_cholesky_solve_helper", "dist", "max", "_torch_cuda_cu_linker_symbol_op",
    "glu_jvp", "glu_backward_jvp", "hardswish_backward",
    "rrelu_with_noise_backward", "mkldnn_adaptive_avg_pool2d_backward",
    "_adaptive_avg_pool2d_backward", "_adaptive_avg_pool3d_backward", "isinf",
    "linalg_lu_solve", "linalg_vecdot", "linalg_matrix_exp", "linalg_eigvalsh",
    "_test_warn_in_autograd", "_test_autograd_multiple_dispatch_view",
    "_test_autograd_multiple_dispatch_view_copy", "_segment_reduce",
    "_segment_reduce_backward", "_fw_primal_copy", "_make_dual_copy",
    "view_as_real_copy", "view_as_complex_copy", "_conj_copy", "_neg_view_copy",
    "diagonal_copy", "detach_copy", "squeeze_copy", "t_copy", "unsqueeze_copy",
    "_indices_copy", "_values_copy", "indices_copy", "values_copy",
    "crow_indices_copy", "col_indices_copy", "ccol_indices",
    "ccol_indices_copy", "row_indices", "row_indices_copy", "unfold_copy",
    "alias_copy", "_triton_multi_head_attention", "special_airy_ai",
    "special_bessel_j0", "special_bessel_j1", "special_bessel_y0",
    "special_bessel_y1", "special_chebyshev_polynomial_t",
    "special_chebyshev_polynomial_u", "special_chebyshev_polynomial_v",
    "special_chebyshev_polynomial_w", "special_hermite_polynomial_h",
    "special_hermite_polynomial_he", "special_laguerre_polynomial_l",
    "special_legendre_polynomial_p", "special_modified_bessel_i0",
    "special_modified_bessel_i1", "special_modified_bessel_k0",
    "special_modified_bessel_k1", "special_scaled_modified_bessel_k0",
    "special_scaled_modified_bessel_k1", "special_shifted_chebyshev_polynomial_t",
    "special_shifted_chebyshev_polynomial_u",
    "special_shifted_chebyshev_polynomial_v",
    "special_shifted_chebyshev_polynomial_w", "special_spherical_bessel_j0",
    "_foobar", "_nested_tensor_strides",
))


def is_supported(g: Union[NativeFunctionsGroup, NativeFunctionsViewGroup]) -> bool:
    if isinstance(g, NativeFunctionsViewGroup):
        base_op_name, func = g.view.root_name, g.view.func
    else:
        base_op_name, func = g.out.func.name.name.base, g.out.func

    if config.is_hand_written(g) or base_op_name in BLOCKED_OPS:
        logger.info("BLOCKED/HAND-WRITTEN: %s", base_op_name)
        return False

    for arg in func.schema_order_arguments():
        if not ivalue_type_conversion_method(arg.type):
            logger.info("NOT SUPPORTED TYPE CONVERTING: %s", func)
            return False

    if isinstance(g, NativeFunctionsViewGroup):
        if "at::Tensor" != cpp.returns_type(func.returns, symint=False).cpp_type():
            logger.info("NON-TENSOR RET TYPE: %s", str(func))
            return False
        return True

    for arg in g.functional.func.schema_order_arguments():
        if not ivalue_type_conversion_method(arg.type):
            logger.info("NOT SUPPORTED TYPE CONVERTING: %s", g.functional.func)
            return False

    if not g.structured:
        if not hasattr(g, "out") or not str(func).endswith("Tensor(a!) out) -> Tensor(a!)") or not str(func.name).endswith(".out"):
            return False

    if "at::Tensor &" != cpp.returns_type(func.returns, symint=False).cpp_type():
        logger.info("NON_TENSOR RET TYPE: %s", func)
        return False

    if has_alias(func.arguments.non_out):
        logger.info("INPUTS ALIAS: %s", base_op_name)
        return False
    return True


def ivalue_type_conversion_method(arg_type: Union[BaseType, OptionalType, Type]) -> Optional[Tuple[bool, str]]:
    type_conversion_methods = {
        BaseTy.Tensor: ((True, "toTensor()"), (False, "toOptional<at::Tensor>()")),
        BaseTy.int: ((False, "toInt()"), (False, "toOptional<int64_t>()")),
        BaseTy.bool: ((False, "toBool()"), (False, "toOptional<bool>()")),
        BaseTy.Scalar: ((False, "toScalar()"), (False, "toOptional<at::Scalar>()")),
        BaseTy.ScalarType: ((False, "toScalarType()"), (False, "toOptional<at::ScalarType>()")),
        BaseTy.str: ((False, "toStringView()"), (False, "toOptional<c10::string_view>()")),
    }

    if isinstance(arg_type, BaseType):
        base_ty_object = arg_type.name
    elif isinstance(arg_type, OptionalType) and isinstance(arg_type.elem, BaseType):
        base_ty_object = arg_type.elem.name
    else:
        return None

    if base_ty_object not in type_conversion_methods:
        return None
    methods = type_conversion_methods[base_ty_object]
    return methods[0] if isinstance(arg_type, BaseType) else methods[1]


should_use_int_tensor_ops_ = frozenset((
    "bitwise_not", "bitwise_and", "bitwise_or", "bitwise_xor",
    "bitwise_left_shift", "bitwise_right_shift", "gcd", "lcm", "scatter",
    "gather", "_convert_indices_from_coo_to_csr",
    "_convert_indices_from_csr_to_coo",
))
should_use_complex_tensor_ops_ = frozenset(("view_as_real", "imag", "_conj"))


def should_use_int_tensor(op_name: str) -> bool:
    return op_name in should_use_int_tensor_ops_


def should_use_complex_tensor(op_name: str) -> bool:
    return op_name in should_use_complex_tensor_ops_


test_tensor_dim_ops_1_ = frozenset((
    "addmv", "index_add", "_convert_indices_from_coo_to_csr",
    "_convert_indices_from_csr_to_coo", "nll_loss_backward", "dot", "vdot",
    "outer", "ger",
))
test_tensor_dim_ops_2_ = frozenset(
    ("addmm", "mm", "nuclear_norm", "diag", "_addmm_activation", "matrix_H", "t")
)


def test_tensor_dim(op_name: str) -> int:
    if op_name in test_tensor_dim_ops_1_:
        return 1
    if op_name in test_tensor_dim_ops_2_:
        return 2
    return 3


test_tensor_shape_json: Dict[str, str] = json.loads('{"view_as_complex": "{2, 2}"}')


def test_tensor_shape(op_name: str) -> str:
    return test_tensor_shape_json.get(op_name, "")


def test_value_expression(arg_type: Union[BaseType, OptionalType, Type], index: int, op_name: str) -> str:
    tensor_size_ex = test_tensor_shape(op_name)
    if not tensor_size_ex:
        num_tensors = 16 if index == 0 else 64
        num_dim = test_tensor_dim(op_name)
        size_per_dim = math.ceil(num_tensors / float(num_dim))
        size_per_dim += size_per_dim % 2
        tensor_size_ex = "{" + ",".join([str(size_per_dim)] * num_dim) + "}"
    
    if should_use_int_tensor(op_name):
        tensor_expression = f"at::randint(1, 100, {tensor_size_ex}, at::kInt)"
    elif should_use_complex_tensor(op_name):
        tensor_expression = f"at::randn({tensor_size_ex}, at::kComplexFloat)"
    else:
        tensor_expression = f"at::rand({tensor_size_ex})"

    value_expressions = {
        BaseTy.Tensor: tensor_expression,
        BaseTy.int: "1",
        BaseTy.bool: "false",
        BaseTy.Scalar: "2",
        BaseTy.ScalarType: "at::ScalarType::Float",
        BaseTy.str: '"floor"',
    }

    base_ty_object = arg_type.name if isinstance(arg_type, BaseType) else arg_type.elem.name
    return value_expressions[base_ty_object]


def generate_test_value_definitions(schema: FunctionSchema, index: int) -> str:
    schema_name = schema.name.name.base
    arg_map = {arg.name: test_value_expression(arg.type, index, schema_name) for arg in schema.schema_order_arguments()}
    config.override_test_values(arg_map, schema_name, index)
    return ";\n    ".join(f"auto {k}{index} = {v}" for k, v in arg_map.items()) + ";"


def generate_test_value_names(schema: FunctionSchema, index: int) -> str:
    return ",".join(f"{arg.name}{index}" for arg in schema.schema_order_arguments())


generate_test_ir_arguments_base_ty_to_type_str_ = {
    BaseTy.Tensor: "Tensor", BaseTy.int: "int", BaseTy.float: "float",
    BaseTy.str: "str", BaseTy.Scalar: "int", BaseTy.ScalarType: "int",
    BaseTy.bool: "bool",
}


def generate_test_ir_arguments(schema: FunctionSchema) -> List[Tuple[str, Optional[str]]]:
    def ir_argument(arg: Argument) -> Tuple[str, Optional[str]]:
        t = arg.elem if isinstance(arg.type, OptionalType) else arg.type
        type_str = generate_test_ir_arguments_base_ty_to_type_str_.get(t.name)
        if type_str and isinstance(arg.type, OptionalType):
            type_str = f"{type_str}?"
        return ("%" + arg.name, type_str)
    return [ir_argument(arg) for arg in schema.schema_order_arguments()]


def generate_arg_extraction(schema: FunctionSchema) -> str:
    arg_populations = []
    for i, arg in enumerate(schema.schema_order_arguments()):
        is_ref, method = ivalue_type_conversion_method(arg.type)
        arg_populations.append(f"const auto{'&' if is_ref else ''} {arg.name} = p_node->Input({i}).{method}")
    return ";\n    ".join(arg_populations) + ";"


def get_kernel_name(g: NativeFunctionsGroup, backend_index: BackendIndex) -> str:
    kernel = backend_index.get_kernel(g.functional)
    return kernel.kernel if (not g.structured and kernel) else cpp.name(g.functional.func)


def get_out_kernel_name(g: NativeFunctionsGroup, backend_index: BackendIndex) -> str:
    kernel = backend_index.get_kernel(g.out)
    return kernel.kernel if (not g.structured and kernel) else cpp.name(g.out.func)


def generate_non_out_variant_call(g: NativeFunctionsGroup, backend_index: BackendIndex) -> str:
    args = ",".join(arg.name for arg in g.functional.func.schema_order_arguments())
    ns = "cpu" if g.structured else "native"
    return f'at::{ns}::{get_kernel_name(g, backend_index)}({args})'


def generate_call_to_view_ops(g: NativeFunctionsViewGroup, backend_index: BackendIndex) -> str:
    kernel = backend_index.get_kernel(g.view)
    name = kernel.kernel if kernel else cpp.name(g.view.func)
    args = ",".join(arg.name for arg in g.view.func.schema_order_arguments())
    return f'at::native::{name}({args})'


def generate_out_variant_call(g: NativeFunctionsGroup, backend_index: BackendIndex) -> str:
    schema = g.out.func
    arg_names = [out_arg.name for out_arg in schema.arguments.out] if g.structured else []
    for arg in schema.arguments.non_out:
        arg_names.append(arg.argument.name if isinstance(arg, SelfArgument) else arg.name)
    if not g.structured:
        arg_names.append(schema.arguments.out[0].name)
    ns = "cpu" if g.structured else "native"
    return f"at::{ns}::{get_out_kernel_name(g, backend_index)}({','.join(arg_names)})"


no_memory_resize_ops = frozenset((
    "isin.Scalar_Tensor", "index_add", "dot", "vdot", "nuclear_norm", "histc",
    "l1_loss", "multi_margin_loss", "multilabel_margin_loss", "nll_loss",
    "nll_loss2d", "prod",
))


def should_check_resize(schema: FunctionSchema) -> bool:
    s = str(schema)
    return s[:s.find("(")] not in no_memory_resize_ops


def op_name_from_group(g: NativeFunctionsGroup) -> str:
    return g.functional.func.name.name.base


class GenOpDispatcher:
    def out_variant(self, groups: Sequence[NativeFunctionsGroup], backend_index: BackendIndex) -> str:
        if not groups: return ""
        variants = []
        for g in groups:
            with native_function_manager(g):
                variants.append(self.out_variant_op_generator(g, backend_index))
        op_name = op_name_from_group(groups[0])
        return f"\nREGISTER_OPERATOR_FUNCTOR(aten::{op_name}, aten_{op_name}, [](Node* n) -> SROperator {{\n      {''.join(variants)}\n      LogAndDumpSchema(n);\n      return nullptr;\n    }});"

    def view(self, groups: Sequence[NativeFunctionsViewGroup], backend_index: BackendIndex) -> str:
        if not groups: return ""
        variants = []
        for g in groups:
            with native_function_manager(g):
                variants.append(self.view_op_generator(g, backend_index))
        op_name = config.func_name_base_str(groups[0])
        return f"\nREGISTER_NATIVE_OPERATOR_FUNCTOR(aten::{op_name}, aten_{op_name}, [](Node* n) -> SROperator {{\n      {''.join(variants)}\n      LogAndDumpSchema(n);\n      return nullptr;\n    }});"

    def out_variant_op_generator(self, g: NativeFunctionsGroup, backend_index: BackendIndex) -> str:
        schema = str(g.functional.func)
        out_var = str(g.out.func.arguments.out[0].name)
        return f"""
      if (n->matches(torch::schema("aten::{schema}"))) {{
        return [](ProcessedNode* p_node) {{
          {generate_arg_extraction(g.functional.func)}
          if (p_node->Output(0).isNone()) {{
            p_node->Output(0) = {generate_non_out_variant_call(g, backend_index)};
            return;
          }}
          auto& {out_var} = p_node->Output(0).toTensor();
          fastResizeToZero({out_var});
          {generate_out_variant_call(g, backend_index)};
        }};
      }}"""

    def view_op_generator(self, g: NativeFunctionsViewGroup, backend_index: BackendIndex) -> str:
        schema = str(g.view.func)
        return f"""
      if (n->matches(torch::schema("aten::{schema}"))) {{
        return [](ProcessedNode* p_node) {{
          {generate_arg_extraction(g.view.func)}
            p_node->Output(0) = {generate_call_to_view_ops(g, backend_index)};
        }};
      }}"""


class GenOpTestCase:
    def out_variant(self, groups: Sequence[NativeFunctionsGroup]) -> str:
        return "\n".join(self.out_variant_op_test_case_generator(g) for g in groups)

    def view(self, groups: Sequence[NativeFunctionsViewGroup]) -> str:
        return "\n".join(self.view_op_test_case_generator(g) for g in groups)

    def out_variant_op_test_case_generator(self, g: NativeFunctionsGroup) -> str:
        schema = g.functional.func
        op_name = op_name_from_group(g)
        type_variant = str(schema)[:str(schema).find("(")].replace(".", "_")
        args = generate_test_ir_arguments(schema)
        decl = ", ".join(f"{n}: {t}" if t else n for n, t in args)
        names = ", ".join(n for n, _ in args)
        resize = "true" if should_check_resize(schema) else "false"
        return f"""
TEST(StaticRuntime, autogen_{type_variant}) {{
  const std::string script = R"IR(graph({decl}): %bias: None = prim::Constant() %ret = aten::{op_name}({names}) %cloned = aten::clone(%ret, %bias) return (%cloned))IR";
  {generate_test_value_definitions(schema, 0)}
  std::vector<IValue> args{{{generate_test_value_names(schema, 0)}}};
  testStaticRuntime(script, args, {{}}, false, false, {resize});
  {generate_test_value_definitions(schema, 1)}
  std::vector<IValue> args2{{{generate_test_value_names(schema, 1)}}};
  testStaticRuntime(script, args, args2, false, false, {resize});
}}"""

    def view_op_test_case_generator(self, g: NativeFunctionsViewGroup) -> str:
        schema = g.view.func
        op_name = g.view.root_name
        type_variant = str(schema)[:str(schema).find("(")].replace(".", "_")
        args = generate_test_ir_arguments(schema)
        decl = ", ".join(f"{n}: {t}" if t else n for n, t in args)
        names = ", ".join(n for n, _ in args)
        return f"""
TEST(StaticRuntime, autogen_{type_variant}) {{
  const std::string script = R"IR(graph({decl}): %bias: None = prim::Constant() %ret = aten::{op_name}({names}) %cloned = aten::clone(%ret, %bias) return (%cloned))IR";
  {generate_test_value_definitions(schema, 0)}
  std::vector<IValue> args{{{generate_test_value_names(schema, 0)}}};
  testStaticRuntime(script, args);
}}"""