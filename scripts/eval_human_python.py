import ast
import csv
import re
from pathlib import Path

pro = Path("pro")
ht_dir = pro / "human_python_tasks"
times = list(csv.DictReader(open(ht_dir / "human_times.csv", encoding="utf-8-sig")))
py_llm = list(csv.DictReader(open(pro / "python_results.csv", encoding="utf-8")))

ordered_tasks = []
before_map = {}
for r in py_llm:
    t = r["task"]
    if t not in before_map:
        ordered_tasks.append(t)
        before_map[t] = {
            "nloc_before": int(r["nloc_before"]),
            "ccn_before": int(r["ccn_before"]),
            "funcs_before": int(r["funcs_before"]),
            "smells_before": int(r["smells_before"]),
        }


def parse_test_metadata(test_file):
    text = test_file.read_text(encoding="utf-8", errors="ignore")
    m_method = re.search(r'method\s*=\s*["\']([^"\']+)["\']', text)
    m_mc = re.search(r"method_children\s*=\s*(\d+)", text)
    m_cls = re.search(r'class_name\s*=\s*["\']([^"\']+)["\']', text)
    m_cc = re.search(r"class_children\s*=\s*(\d+)", text)
    if not (m_method and m_mc and m_cls and m_cc):
        return {}
    return {
        "method": m_method.group(1),
        "method_children": int(m_mc.group(1)),
        "class_name": m_cls.group(1),
        "class_children": int(m_cc.group(1)),
    }


def verify_ast_refactor(code, meta):
    if not meta:
        return False
    try:
        tree = ast.parse(code)
    except SyntaxError:
        return False
    top_funcs = [n for n in tree.body if isinstance(n, (ast.FunctionDef, ast.AsyncFunctionDef)) and n.name == meta["method"]]
    if not top_funcs:
        return False
    if sum(1 for _ in ast.walk(top_funcs[0])) < meta["method_children"] * 0.7:
        return False
    classes = [n for n in tree.body if isinstance(n, ast.ClassDef) and n.name == meta["class_name"]]
    if not classes:
        return False
    if [n for n in classes[0].body if isinstance(n, (ast.FunctionDef, ast.AsyncFunctionDef)) and n.name == meta["method"]]:
        return False
    return True


def ast_metrics(code):
    nloc = len([ln for ln in code.splitlines() if ln.strip() and not ln.strip().startswith("#")])
    try:
        tree = ast.parse(code)
    except SyntaxError:
        return nloc, 0, 0, False
    funcs = [n for n in ast.walk(tree) if isinstance(n, (ast.FunctionDef, ast.AsyncFunctionDef))]
    branch_types = (ast.If, ast.For, ast.AsyncFor, ast.While, ast.ExceptHandler, ast.IfExp)
    total_ccn = 0
    for fn in funcs:
        total_ccn += 1 + sum(1 for n in ast.walk(fn) if isinstance(n, branch_types))
    return nloc, total_ccn, len(funcs), True


h_rows = []
for idx, t in enumerate(times[:15]):
    orig_task = ordered_tasks[idx]
    cdir = ht_dir / t["clean_name"]
    af = cdir / "after_human.py"
    tf = cdir / "test_ref.py"
    code = af.read_text(encoding="utf-8", errors="ignore")
    nloc_a, ccn_a, funcs_a, ast_ok = ast_metrics(code)
    meta = parse_test_metadata(tf)
    ref_ok = verify_ast_refactor(code, meta) if ast_ok else False
    bm = before_map[orig_task]
    h_rows.append({
        "model": "Human",
        "clean_name": t["clean_name"],
        "task": orig_task,
        "time_sec": float(t["time_sec"]),
        "nloc_before": bm["nloc_before"],
        "nloc_after": nloc_a,
        "ccn_before": bm["ccn_before"],
        "ccn_after": ccn_a,
        "funcs_before": bm["funcs_before"],
        "funcs_after": funcs_a,
        "ast_ok": ast_ok,
        "refactor_ok": ref_ok,
    })

with open(pro / "human_python_results.csv", "w", encoding="utf-8", newline="") as f:
    w = csv.DictWriter(f, fieldnames=list(h_rows[0].keys()))
    w.writeheader()
    w.writerows(h_rows)

print("Human Python 15-task summary:")
print("  ast_ok:", sum(1 for r in h_rows if r["ast_ok"]), "/ 15")
print("  refactor_ok:", sum(1 for r in h_rows if r["refactor_ok"]), "/ 15")
print("  avg time_sec:", round(sum(r["time_sec"] for r in h_rows) / 15, 1), f"({round(sum(r['time_sec'] for r in h_rows)/900, 1)} mins)")

same15 = set(r["task"] for r in h_rows)
print("\n--- LLMs on EXACT SAME 15 Python tasks ---")
for m in ["Gemini-3.1-Flash-Lite", "Gemini-3.5-Flash-Lite", "StarCoder2-3B"]:
    for p in ["P1_General", "P2_Guided", "P3_CoT"]:
        sub = [r for r in py_llm if r["model"] == m and r["prompt"] == p and r["task"] in same15]
        ok = [r for r in sub if r["status"] == "OK"]
        valid = [r for r in ok if r["ast_ok"] == "True"]
        passed = [r for r in ok if r["refactor_ok"] == "True"]
        avg_t = sum(float(r["time_sec"]) for r in ok) / len(ok) if ok else 0
        print(f"{m:22s} | {p:10s} | ast_ok:{len(valid):2d}/{len(sub)} | refactor_ok:{len(passed):2d}/{len(sub)} | time:{avg_t:.2f}s")
