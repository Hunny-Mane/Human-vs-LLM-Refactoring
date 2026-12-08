import logging
from typing import cast, List

from ...._dynamo.utils import counters

from ... import config, ir
from ...codecache import code_hash, get_path
from ...ir import ComputedBuffer, CUDATemplateBuffer, Pointwise
from ...scheduler import (
    BaseSchedulerNode,
    BaseScheduling,
    FusedSchedulerNode,
    Scheduler,
    SchedulerNode,
)
from ...utils import get_fused_kernel_name, get_kernel_metadata, sympy_product
from ...virtualized import V
from ..common import IndentedBuffer

from .cutlass_epilogue_gen import CUTLASSEVTOpNotImplementedError

log = logging.getLogger(__name__)


class CUDACPPScheduling(BaseScheduling):
    """
    Partial Scheduling implementation for CUDA C++ Kernels.
    This class is intended to be used in combination with TritonScheduling,
    and delegated to by CUDACombinedScheduling.

    It handles fusion decisions and CUDA C++ specific template code generation.
    """

    def __init__(self, scheduler: Scheduler):
        super().__init__()
        self.scheduler = scheduler

    def group_fn(self, sizes):
        return tuple(V.graph.sizevars.simplify(sympy_product(s)) for s in sizes)

    def is_cuda_cpp_template(self, node: BaseSchedulerNode) -> bool:
        return isinstance(node, SchedulerNode) and isinstance(
            node.node, CUDATemplateBuffer
        )

    def is_cuda_cpp_fused_template(self, node: BaseSchedulerNode) -> bool:
        return isinstance(node, FusedSchedulerNode) and self.is_cuda_cpp_template(
            node.get_template_node()
        )

    def _can_fuse_epilogue_impl(
        self,
        cuda_template_buffer: CUDATemplateBuffer,
        epilogue_nodes: List[ir.IRNode],
        additional_node: ir.IRNode,
    ) -> bool:
        """
        Check if the given node can be fused with the epilogue.
        """
        if not isinstance(cuda_template_buffer, CUDATemplateBuffer) or \
           not cuda_template_buffer.template.can_fuse_epilogue or \
           not isinstance(additional_node, ComputedBuffer) or \
           not isinstance(additional_node.data, Pointwise):
            return False

        node_name = additional_node.get_computed_buffer_name()
        if node_name is None:
            return False

        read_names = additional_node.get_read_names()
        if not epilogue_nodes:
            if cuda_template_buffer.name not in read_names:
                return False
        else:
            last_epilogue_node = cast(ir.ComputedBuffer, epilogue_nodes[-1])
            last_epilogue_name = (
                last_epilogue_node.name or last_epilogue_node.data.name
            )
            if last_epilogue_name not in read_names:
                return False

        if additional_node.layout != cuda_template_buffer.layout:
            return False

        try:
            from torch._inductor.codegen.cuda.cutlass_epilogue_gen import (
                CutlassEVTEpilogueArgumentFormatter,
                CutlassEVTEpilogueTypeFormatter,
            )

            template_name = cast(str, cuda_template_buffer.name)
            CutlassEVTEpilogueTypeFormatter.ir_to_evt_string(
                template_name, "anything", [additional_node]
            )
            CutlassEVTEpilogueArgumentFormatter.ir_to_evt_argument_string(
                template_name, [additional_node]
            )
        except CUTLASSEVTOpNotImplementedError as e:
            not_implemented_op = str(e)
            if not_implemented_op.startswith("_op_"):
                not_implemented_op = not_implemented_op[4:]
            log.warning(
                f"Cannot fuse epilogue node {additional_node} into {cuda_template_buffer.name}. "
                f"Reason: {not_implemented_op}"
            )
            return False
        return True

    @staticmethod
    def _unwrap_epilogue_nodes(fused_node: FusedSchedulerNode) -> List[ir.IRNode]:
        nodes = fused_node.get_nodes()
        template_node = fused_node.get_template_node()
        nodes.remove(template_node)
        return [n.node for n in nodes]

    def can_fuse_vertical(
        self, node1: BaseSchedulerNode, node2: BaseSchedulerNode
    ) -> bool:
        if not isinstance(node2, SchedulerNode):
            return False

        if self.is_cuda_cpp_template(node1):
            return self._can_fuse_epilogue_impl(
                cast(CUDATemplateBuffer, node1.node), [], node2.node
            )
        elif self.is_cuda_cpp_fused_template(node1):
            fnode1 = cast(FusedSchedulerNode, node1)
            return self._can_fuse_epilogue_impl(
                fnode1.get_template_node().node,
                self._unwrap_epilogue_nodes(fnode1),
                node2.node,
            )
        return False

    def define_kernel(self, src_code: str, node_schedule) -> str:
        wrapper = V.graph.wrapper_code
        if src_code in wrapper.src_to_kernel:
            return wrapper.src_to_kernel[src_code]

        fused_name = (
            get_fused_kernel_name(node_schedule, config.triton.descriptive_names)
            if config.triton.descriptive_names
            else ""
        )
        kernel_name = "_".join(["cuda", fused_name, wrapper.next_kernel_suffix()])
        wrapper.src_to_kernel[src_code] = kernel_name
        src_code = src_code.replace("KERNEL_NAME", kernel_name)

        _, _, kernel_path = get_path(code_hash(src_code), "py")

        compile_wrapper = IndentedBuffer()
        compile_wrapper.writeline("async_compile.cuda(r'''")
        compile_wrapper.splice(src_code, strip=True)
        compile_wrapper.writeline("''', 'so')")

        origins, detailed_origins = get_kernel_metadata(node_schedule, wrapper)
        metadata_comment = f"# kernel path: {kernel_path}\n{origins}\n{detailed_origins}"
        wrapper.define_kernel(
            kernel_name, compile_wrapper.getvalue(), metadata_comment
        )
        return kernel_name

    def codegen_template(
        self, template_node: BaseSchedulerNode, epilogue_nodes: List[SchedulerNode]
    ):
        counters["inductor"]["cuda_epilogue_fusion_counter"] += len(epilogue_nodes)
        assert self.is_cuda_cpp_template(template_node)
        
        template_node = cast(SchedulerNode, template_node)
        _, (numel, rnumel) = template_node.group
        assert rnumel == 1
        
        ctb: CUDATemplateBuffer = cast(CUDATemplateBuffer, template_node.node)
        epilogue_ir_nodes: List[ir.Buffer] = [n.node for n in epilogue_nodes]
        assert all(isinstance(n, ir.ComputedBuffer) for n in epilogue_ir_nodes)
        
        kernel, render = ctb.make_kernel_render(ctb, epilogue_nodes=epilogue_ir_nodes)
        with kernel:
            for node in [template_node, *epilogue_nodes]:
                node.mark_run()
            src_code = render()

        with V.set_kernel_handler(kernel):
            kernel_name = self.define_kernel(src_code, [template_node, *epilogue_nodes])
        
        kernel.call_kernel(kernel_name, ctb, epilogue_ir_nodes)
        V.graph.removed_buffers |= kernel.removed_buffers
        self.scheduler.free_buffers()