import hashlib
import torch
import torch.fx
from typing import Any, Dict, Optional, TYPE_CHECKING
from torch.fx.node import _get_qualified_name, _format_arg
from torch.fx.graph import _parse_stack_trace
from torch.fx.passes.shape_prop import TensorMetadata
from torch.fx._compatibility import compatibility
from itertools import chain

__all__ = ['FxGraphDrawer']
try:
    import pydot
    HAS_PYDOT = True
except ImportError:
    HAS_PYDOT = False

_COLOR_MAP = {
    "placeholder": '"AliceBlue"',
    "call_module": "LemonChiffon1",
    "get_param": "Yellow2",
    "get_attr": "LightGrey",
    "output": "PowderBlue",
}

_HASH_COLOR_MAP = [
    "CadetBlue1", "Coral", "DarkOliveGreen1", "DarkSeaGreen1", "GhostWhite",
    "Khaki1", "LavenderBlush1", "LightSkyBlue", "MistyRose1", "MistyRose2",
    "PaleTurquoise2", "PeachPuff1", "Salmon", "Thistle1", "Thistle3", "Wheat1",
]

_WEIGHT_TEMPLATE = {
    "fillcolor": "Salmon",
    "style": '"filled,rounded"',
    "fontcolor": "#000000",
}

if HAS_PYDOT:
    @compatibility(is_backward_compatible=False)
    class FxGraphDrawer:
        """
        Visualize a torch.fx.Graph with graphviz
        """

        def __init__(
            self,
            graph_module: torch.fx.GraphModule,
            name: str,
            ignore_getattr: bool = False,
            ignore_parameters_and_buffers: bool = False,
            skip_node_names_in_args: bool = True,
            parse_stack_trace: bool = False,
            dot_graph_shape: Optional[str] = None,
        ):
            self._name = name
            self.dot_graph_shape = dot_graph_shape or "record"
            _WEIGHT_TEMPLATE["shape"] = self.dot_graph_shape

            self._dot_graphs = {
                name: self._to_dot(
                    graph_module, name, ignore_getattr, ignore_parameters_and_buffers, 
                    skip_node_names_in_args, parse_stack_trace
                )
            }

            for node in graph_module.graph.nodes:
                if node.op == "call_module":
                    leaf_node = self._get_leaf_node(graph_module, node)
                    if isinstance(leaf_node, torch.fx.GraphModule):
                        self._dot_graphs[f"{name}_{node.target}"] = self._to_dot(
                            leaf_node, f"{name}_{node.target}", ignore_getattr, 
                            ignore_parameters_and_buffers, skip_node_names_in_args, parse_stack_trace
                        )

        def get_dot_graph(self, submod_name=None) -> pydot.Dot:
            return self.get_submod_dot_graph(submod_name) if submod_name else self.get_main_dot_graph()

        def get_main_dot_graph(self) -> pydot.Dot:
            return self._dot_graphs[self._name]

        def get_submod_dot_graph(self, submod_name) -> pydot.Dot:
            return self._dot_graphs[f"{self._name}_{submod_name}"]

        def get_all_dot_graphs(self) -> Dict[str, pydot.Dot]:
            return self._dot_graphs

        def _get_node_style(self, node: torch.fx.Node) -> Dict[str, str]:
            template = {
                "shape": self.dot_graph_shape,
                "fillcolor": _COLOR_MAP.get(node.op, "#CAFFE3"),
                "style": '"filled,rounded"',
                "fontcolor": "#000000",
            }
            if node.op not in _COLOR_MAP:
                target_name = node._pretty_print_target(node.target)
                target_hash = int(hashlib.md5(target_name.encode()).hexdigest()[:8], 16)
                template["fillcolor"] = _HASH_COLOR_MAP[target_hash % len(_HASH_COLOR_MAP)]
            return template

        def _get_leaf_node(self, module: torch.nn.Module, node: torch.fx.Node) -> torch.nn.Module:
            py_obj = module
            for atom in node.target.split("."):
                if not hasattr(py_obj, atom):
                    raise RuntimeError(f"{py_obj} does not have attribute {atom}!")
                py_obj = getattr(py_obj, atom)
            return py_obj

        def _typename(self, target: Any) -> str:
            ret = torch.typename(target) if isinstance(target, torch.nn.Module) else (target if isinstance(target, str) else _get_qualified_name(target))
            return ret.replace("{", r"\{").replace("}", r"\}")

        def _shorten_file_name(self, full_file_name: str, truncate_to_last_n: int = 2):
            splits = full_file_name.split('/')
            return '/'.join(splits[-truncate_to_last_n:]) if len(splits) >= truncate_to_last_n else full_file_name

        def _get_node_label(self, module: torch.fx.GraphModule, node: torch.fx.Node, skip_node_names_in_args: bool, parse_stack_trace: bool) -> str:
            def _get_str_for_args_kwargs(arg):
                if isinstance(arg, tuple):
                    prefix, suffix = r"|args=(\l", r",\n)\l"
                    arg_strs_list = [_format_arg(a, max_list_len=8) for a in arg]
                elif isinstance(arg, dict):
                    prefix, suffix = r"|kwargs={\l", r",\n}\l"
                    arg_strs_list = [f"{k}: {_format_arg(v, max_list_len=8)}" for k, v in arg.items()]
                else: return ""
                if skip_node_names_in_args:
                    arg_strs_list = [a for a in arg_strs_list if "%" not in a]
                if not arg_strs_list: return ""
                arg_strs = prefix + r",\n".join(arg_strs_list) + suffix
                return arg_strs.replace(r"\l", "").replace(r"\n", "") if len(arg_strs_list) == 1 else arg_strs.replace("{", r"\{").replace("}", r"\}")

            label = "{" + f"name=%{node.name}|op_code={node.op}\n"
            if node.op == "call_module":
                leaf_module = self._get_leaf_node(module, node)
                extra = r"\n".join([f"{c}: {getattr(leaf_module, c)}" for c in getattr(leaf_module, "__constants__", [])])
                label += r"\n" + self._typename(leaf_module) + r"\n|" + extra + r"\n"
            else:
                label += f"|target={self._typename(node.target)}" + r"\n"
                if node.args: label += _get_str_for_args_kwargs(node.args)
                if node.kwargs: label += _get_str_for_args_kwargs(node.kwargs)
                label += f"|num_users={len(node.users)}" + r"\n"

            label += self._tensor_meta_to_label(node.meta.get('tensor_meta'))
            buf_meta = node.meta.get('buf_meta')
            if buf_meta:
                label += f"|buf={buf_meta.name}|n_origin={buf_meta.n_origin}\n"
            if parse_stack_trace and node.stack_trace:
                pst = _parse_stack_trace(node.stack_trace)
                label += f"|file={self._shorten_file_name(pst.file)}:{pst.lineno} {pst.code}\n"
            return label + "}"

        def _tensor_meta_to_label(self, tm) -> str:
            if tm is None: return ""
            if isinstance(tm, TensorMetadata): return self._stringify_tensor_meta(tm)
            if isinstance(tm, (list, tuple)): return "".join(self._tensor_meta_to_label(i) for i in tm)
            if isinstance(tm, dict): return "".join(self._tensor_meta_to_label(v) for v in tm.values())
            raise RuntimeError(f"Unsupported tensor meta type {type(tm)}")

        def _stringify_tensor_meta(self, tm: TensorMetadata) -> str:
            res = f"|dtype={tm.dtype}\n|shape={tuple(tm.shape)}\n|requires_grad={tm.requires_grad}\n|stride={tm.stride}\n"
            if tm.is_quantized:
                q = tm.qparams
                if q["qscheme"] in {torch.per_tensor_affine, torch.per_tensor_symmetric}:
                    res += f"|q_scale={q['scale']}\n|q_zero_point={q['zero_point']}\n"
                elif q["qscheme"] in {torch.per_channel_affine, torch.per_channel_symmetric, torch.per_channel_affine_float_qparams}:
                    res += f"|q_per_channel_scale={q['scale']}\n|q_per_channel_zero_point={q['zero_point']}\n|q_per_channel_axis={q['axis']}\n"
                res += f"|qscheme={q['qscheme']}\n"
            return res

        def _get_tensor_label(self, t: torch.Tensor) -> str:
            return f"{t.dtype}{list(t.shape)}\n"

        def _to_dot(self, graph_module, name, ignore_getattr, ignore_params, skip_node_names, parse_stack_trace) -> pydot.Dot:
            dot_graph = pydot.Dot(name, rankdir="TB")
            buf_name_to_subgraph = {}
            for node in graph_module.graph.nodes:
                if ignore_getattr and node.op == "get_attr": continue
                dot_node = pydot.Node(node.name, label=self._get_node_label(graph_module, node, skip_node_names, parse_stack_trace), **self._get_node_style(node))
                buf_meta = node.meta.get('buf_meta')
                if buf_meta and buf_meta.n_origin > 1:
                    buf_name_to_subgraph.setdefault(buf_meta.name, pydot.Cluster(buf_meta.name, label=buf_meta.name)).add_node(dot_node)
                else: dot_graph.add_node(dot_node)
                if node.op == "call_module" and not ignore_params:
                    leaf_module = self._get_leaf_node(graph_module, node)
                    if not isinstance(leaf_module, torch.fx.GraphModule):
                        for pname, ptensor in chain(leaf_module.named_parameters(), leaf_module.named_buffers()):
                            pname1, label1 = f"{node.name}.{pname}", f"{node.name}.{pname}|op_code=get_{'parameter' if isinstance(ptensor, torch.nn.Parameter) else 'buffer'}\l"
                            dot_graph.add_node(pydot.Node(pname1, label="{" + label1 + self._get_tensor_label(ptensor) + "}", **_WEIGHT_TEMPLATE))
                            dot_graph.add_edge(pydot.Edge(pname1, node.name))
            for s in buf_name_to_subgraph.values():
                s.set('color', 'royalblue'); s.set('penwidth', '2'); dot_graph.add_subgraph(s)
            for node in graph_module.graph.nodes:
                if not (ignore_getattr and node.op == "get_attr"):
                    for user in node.users: dot_graph.add_edge(pydot.Edge(node.name, user.name))
            return dot_graph
else:
    if not TYPE_CHECKING:
        @compatibility(is_backward_compatible=False)
        class FxGraphDrawer:
            def __init__(self, *args, **kwargs):
                raise RuntimeError('FXGraphDrawer requires the pydot package to be installed.')