import ast
import csv
import json
import re
import subprocess
import time
import urllib.error
import urllib.request
from pathlib import Path

try:
    import lizard
    HAS_LIZARD = True
except ImportError:
    HAS_LIZARD = False

PRO_DIR = Path(r"C:\Users\hunny\OneDrive\Desktop\SW Refact\pro")
PY_DATASET_DIR = PRO_DIR / "refactor-benchmark" / "refactor-benchmark"
RESULTS_DIR = PRO_DIR / "results_python"
CSV_PATH = PRO_DIR / "python_results.csv"
REPORT_PATH = PRO_DIR / "PYTHON_FINAL_REPORT.md"

MAX_TASKS = 50
MAX_FILE_BYTES = 50000

MODELS = [
    ("Gemini-3.1-Flash-Lite", "google", "gemini-3.1-flash-lite", 4),
    ("Gemini-3.5-Flash-Lite", "google", "gemini-3.5-flash-lite", 4),
    ("StarCoder2-3B", "ollama", "starcoder2:3b", 1),
]

PROMPTS = ["P1_General", "P2_Guided", "P3_CoT"]


def load_env(path: Path) -> dict:
    env = {}
    if not path.exists():
        return env
    for line in path.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if line and not line.startswith("#") and "=" in line:
            k, v = line.split("=", 1)
            env[k.strip()] = v.strip()
    return env


def analyze_python(code: str) -> dict:
    clean = code.strip()
    if not clean:
        return {"nloc": 0, "ccn_total": 0, "funcs": 0, "ast_ok": False}

    try:
        ast.parse(clean)
        ast_ok = True
    except SyntaxError:
        ast_ok = False

    if HAS_LIZARD:
        try:
            info = lizard.analyze_file.analyze_source_code("temp.py", clean)
            funcs = info.function_list
            ccns = [f.cyclomatic_complexity for f in funcs]
            return {
                "nloc": info.nloc,
                "ccn_total": sum(ccns),
                "funcs": len(funcs),
                "ast_ok": ast_ok,
            }
        except Exception:
            pass

    lines = [ln for ln in clean.splitlines() if ln.strip() and not ln.strip().startswith("#")]
    return {"nloc": len(lines), "ccn_total": 0, "funcs": 0, "ast_ok": ast_ok}


def count_pylint_smells(py_file: Path) -> int:
    try:
        proc = subprocess.run(
            ["python", "-m", "pylint", str(py_file), "--output-format=json", "--disable=import-error,missing-module-docstring,missing-class-docstring,missing-function-docstring"],
            capture_output=True, text=True, timeout=30
        )
        data = json.loads(proc.stdout) if proc.stdout.strip() else []
        return len(data)
    except Exception:
        return -1


def parse_test_metadata(test_file: Path) -> dict:
    text = test_file.read_text(encoding="utf-8", errors="ignore")
    m_method = re.search(r'method\s*=\s*["\']([^"\']+)["\']', text)
    m_mc = re.search(r'method_children\s*=\s*(\d+)', text)
    m_cls = re.search(r'class_name\s*=\s*["\']([^"\']+)["\']', text)
    m_cc = re.search(r'class_children\s*=\s*(\d+)', text)
    if not (m_method and m_mc and m_cls and m_cc):
        return {}
    return {
        "method": m_method.group(1),
        "method_children": int(m_mc.group(1)),
        "class_name": m_cls.group(1),
        "class_children": int(m_cc.group(1)),
    }


def verify_ast_refactor(code: str, meta: dict) -> bool:
    """Check Aider's refactor-benchmark criteria via Python AST."""
    if not meta:
        return False
    try:
        tree = ast.parse(code)
    except SyntaxError:
        return False

    top_funcs = [n for n in tree.body if isinstance(n, (ast.FunctionDef, ast.AsyncFunctionDef)) and n.name == meta["method"]]
    if not top_funcs:
        return False
    func_nodes = sum(1 for _ in ast.walk(top_funcs[0]))
    if func_nodes < meta["method_children"] * 0.7:
        return False

    classes = [n for n in tree.body if isinstance(n, ast.ClassDef) and n.name == meta["class_name"]]
    if not classes:
        return False
    class_methods = [n for n in classes[0].body if isinstance(n, (ast.FunctionDef, ast.AsyncFunctionDef)) and n.name == meta["method"]]
    if class_methods:
        return False
    return True


def extract_code(text: str) -> str:
    m = re.search(r"```(?:python|py)?\s*\n(.*?)```", text, re.DOTALL | re.IGNORECASE)
    if m:
        return m.group(1).strip()
    return text.strip()


def normalize_ws(text: str) -> str:
    return re.sub(r"\s+", " ", text).strip()


def build_google_prompt(prompt_name: str, instructions: str, before_code: str) -> str:
    if prompt_name == "P1_General":
        return (
            "You are a software refactoring expert.\n"
            "Review the following Python code to identify any potential refactoring opportunities.\n"
            "Refactor the code while keeping the exact same program behavior, and return ONLY the complete refactored Python file inside a ```python code block.\n\n"
            f"```python\n{before_code}\n```\n"
        )
    if prompt_name == "P3_CoT":
        return (
            "You are a software refactoring expert.\n"
            f"Task:\n{instructions}\n\n"
            "First, briefly list step-by-step the refactoring steps needed while preserving behavior.\n"
            "Then, return the complete refactored Python file inside a ```python code block (do not skip any code with '...').\n\n"
            f"```python\n{before_code}\n```\n"
        )
    return (
        "You are a software refactoring expert.\n"
        f"Task:\n{instructions}\n\n"
        "Keep the exact same program behavior and return ONLY the complete refactored Python file inside a ```python code block (do not skip any code with '...').\n\n"
        f"```python\n{before_code}\n```\n"
    )


def build_ollama_prompt(prompt_name: str, instructions: str, before_code: str) -> str:
    inst_oneline = " ".join(instructions.splitlines())
    if prompt_name == "P1_General":
        return (
            "# Task: Review the Python code below and refactor any code smells while preserving behavior.\n"
            f"{before_code}\n\n"
            "# Complete refactored Python code:\n```python\n"
        )
    if prompt_name == "P3_CoT":
        return (
            f"# Task: {inst_oneline}\n"
            "# Step 1: Analyze the code smells. Step 2: Output the complete refactored Python code.\n"
            f"{before_code}\n\n"
            "# Complete refactored Python code:\n```python\n"
        )
    return (
        f"# Task: {inst_oneline}\n"
        f"{before_code}\n\n"
        "# Complete refactored Python code:\n```python\n"
    )


def call_google(model_id: str, prompt: str, api_key: str) -> str:
    url = f"https://generativelanguage.googleapis.com/v1beta/models/{model_id}:generateContent?key={api_key}"
    payload = json.dumps({
        "contents": [{"parts": [{"text": prompt}]}],
        "generationConfig": {"temperature": 0.2},
    }).encode("utf-8")

    for attempt in range(5):
        req = urllib.request.Request(url, data=payload, headers={"Content-Type": "application/json"})
        try:
            with urllib.request.urlopen(req, timeout=180) as r:
                data = json.loads(r.read().decode("utf-8"))
                return data["candidates"][0]["content"]["parts"][0]["text"]
        except urllib.error.HTTPError as e:
            body = e.read().decode("utf-8", errors="ignore")
            if e.code in (429, 500, 503) and attempt < 4:
                wait = 30 * (attempt + 1) if e.code == 429 else 15 * (attempt + 1)
                print(f"  [{model_id}] HTTP {e.code}, waiting {wait}s...", flush=True)
                time.sleep(wait)
                continue
            raise RuntimeError(f"HTTP {e.code}: {body[:160]}")
    raise RuntimeError(f"{model_id} failed after retries")


def call_ollama(model_id: str, prompt: str) -> str:
    url = "http://localhost:11434/api/generate"
    payload = json.dumps({
        "model": model_id,
        "prompt": prompt,
        "stream": False,
        "options": {"temperature": 0.2, "num_predict": 4500},
    }).encode("utf-8")
    req = urllib.request.Request(url, data=payload, headers={"Content-Type": "application/json"})
    with urllib.request.urlopen(req, timeout=420) as r:
        data = json.loads(r.read().decode("utf-8"))
        return data.get("response", "")


def load_done_keys() -> set:
    done = set()
    if not CSV_PATH.exists():
        return done
    with open(CSV_PATH, "r", encoding="utf-8", newline="") as f:
        for row in csv.DictReader(f):
            done.add((row["model"], row["prompt"], row["task"]))
    return done


def append_row(row: dict, fieldnames: list):
    for _ in range(5):
        try:
            exists = CSV_PATH.exists()
            with open(CSV_PATH, "a", encoding="utf-8", newline="") as f:
                w = csv.DictWriter(f, fieldnames=fieldnames)
                if not exists:
                    w.writeheader()
                w.writerow(row)
            return
        except PermissionError:
            time.sleep(2)


def generate_report():
    if not CSV_PATH.exists():
        return
    rows = list(csv.DictReader(open(CSV_PATH, "r", encoding="utf-8", newline="")))
    lines = [
        "# Final Report: Automated LLM-Assisted Python Refactoring",
        "",
        "## 1. What We Tested",
        f"- **Dataset:** `refactor-benchmark` (Top {MAX_TASKS} real Python files under 50 KB from Django, Pandas, PyTorch, Scikit-Learn, Home Assistant, etc.)",
        "- **Prompts:** `P1_General`, `P2_Guided` (from `.docs/instructions.md`), `P3_CoT` (Chain-of-Thought)",
        "- **Models:** `Gemini-3.1-Flash-Lite`, `Gemini-3.5-Flash-Lite`, `StarCoder2-3B`",
        "- **Evaluation Tools:** Python `ast.parse` (syntax), Aider AST `verify_refactor` (did it move the method without skipping code?), `Lizard` (complexity/size), and `Pylint` (code smells)",
        "",
        "## 2. Results by Model and Prompt",
        "",
        "| Model | Prompt | Completed | Valid Python (`ast.parse`) | Passed AST Refactor Test | Avg Pylint Smells (Before → After) | Avg CCN Change | Avg Time |",
        "| :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |",
    ]
    for label, _, _, _ in MODELS:
        for p in PROMPTS:
            sub = [r for r in rows if r["model"] == label and r["prompt"] == p]
            if not sub:
                continue
            ok = [r for r in sub if r["status"] == "OK"]
            valid = [r for r in ok if r["ast_ok"] == "True"]
            passed = [r for r in ok if r["refactor_ok"] == "True"]
            avg_t = sum(float(r["time_sec"]) for r in ok) / len(ok) if ok else 0
            if valid:
                sb = sum(int(r["smells_before"]) for r in valid if int(r["smells_before"]) >= 0)
                sa = sum(int(r["smells_after"]) for r in valid if int(r["smells_after"]) >= 0)
                cnt = sum(1 for r in valid if int(r["smells_before"]) >= 0 and int(r["smells_after"]) >= 0)
                smell_str = f"{sb/cnt:.1f} → {sa/cnt:.1f} ({(sa-sb)/cnt:+.2f})" if cnt else "N/A"
                ccn_d = sum(int(r["ccn_after"]) - int(r["ccn_before"]) for r in valid) / len(valid)
            else:
                smell_str = "N/A"
                ccn_d = 0.0
            lines.append(
                f"| **{label}** | {p} | {len(ok)}/{len(sub)} | {len(valid)}/{len(ok)} ({100*len(valid)/len(ok) if ok else 0:.0f}%) | "
                f"{len(passed)}/{len(ok)} ({100*len(passed)/len(ok) if ok else 0:.0f}%) | {smell_str} | {ccn_d:+.2f} | {avg_t:.2f}s |"
            )

    lines += [
        "",
        "## 3. Saved Files",
        "- Master CSV: `pro/python_results.csv`",
        "- Side-by-side Python files: `pro/results_python/<Model>/<Prompt>/<Task>/`",
    ]
    REPORT_PATH.write_text("\n".join(lines), encoding="utf-8")
    print(f"\nPython report saved to {REPORT_PATH}", flush=True)


def main():
    env = load_env(PRO_DIR / ".env")
    api_key = env.get("GEMINI_API_KEY", "")
    if not api_key or "paste_your" in api_key:
        raise RuntimeError("Missing GEMINI_API_KEY in pro/.env")

    candidates = []
    for d in sorted(PY_DATASET_DIR.iterdir()):
        if not d.is_dir():
            continue
        pys = [f for f in d.glob("*.py") if not f.name.endswith("_test.py")]
        tests = list(d.glob("*_test.py"))
        inst_file = d / ".docs" / "instructions.md"
        if pys and tests and inst_file.exists():
            sz = pys[0].stat().st_size
            if sz <= MAX_FILE_BYTES:
                candidates.append((sz, d.name, pys[0], tests[0], inst_file))

    candidates.sort(key=lambda x: x[0])
    tasks = candidates[:MAX_TASKS]
    print(f"Selected {len(tasks)} Python tasks (<= {MAX_FILE_BYTES} bytes). lizard={HAS_LIZARD}", flush=True)

    # Pre-compute pylint smells for each before.py once
    before_smells_cache = {}
    for _, tname, py_file, _, _ in tasks:
        before_smells_cache[tname] = count_pylint_smells(py_file)

    fieldnames = [
        "model", "prompt", "task", "status", "time_sec",
        "nloc_before", "nloc_after", "ccn_before", "ccn_after",
        "funcs_before", "funcs_after", "ast_ok", "refactor_ok",
        "changed", "smells_before", "smells_after", "smells_diff", "error"
    ]
    done = load_done_keys()

    for label, provider, model_id, pause_sec in MODELS:
        for prompt_name in PROMPTS:
            todo = [t for t in tasks if (label, prompt_name, t[1]) not in done]
            if not todo:
                continue
            print(f"\n=== {label} | {prompt_name} ({len(todo)} remaining) ===", flush=True)
            for idx, (_, tname, py_file, test_file, inst_file) in enumerate(todo, 1):
                before_code = py_file.read_text(encoding="utf-8", errors="ignore")
                instructions = inst_file.read_text(encoding="utf-8", errors="ignore").strip()
                meta = parse_test_metadata(test_file)
                m_before = analyze_python(before_code)
                sb = before_smells_cache[tname]

                case_dir = RESULTS_DIR / label / prompt_name / tname
                case_dir.mkdir(parents=True, exist_ok=True)
                (case_dir / "before.py").write_text(before_code, encoding="utf-8")

                print(f"[{label} | {prompt_name} {idx}/{len(todo)}] {tname}...", flush=True)
                t0 = time.time()
                try:
                    if provider == "google":
                        raw = call_google(model_id, build_google_prompt(prompt_name, instructions, before_code), api_key)
                    else:
                        raw = call_ollama(model_id, build_ollama_prompt(prompt_name, instructions, before_code))
                    elapsed = round(time.time() - t0, 2)
                    (case_dir / "raw_response.txt").write_text(raw, encoding="utf-8")
                    code_out = extract_code(raw)
                    out_file = case_dir / "after_llm.py"
                    out_file.write_text(code_out, encoding="utf-8")

                    m_out = analyze_python(code_out)
                    ref_ok = verify_ast_refactor(code_out, meta) if m_out["ast_ok"] else False
                    sa = count_pylint_smells(out_file) if m_out["ast_ok"] else -1

                    append_row({
                        "model": label, "prompt": prompt_name, "task": tname,
                        "status": "OK" if code_out else "EMPTY", "time_sec": elapsed,
                        "nloc_before": m_before["nloc"], "nloc_after": m_out["nloc"],
                        "ccn_before": m_before["ccn_total"], "ccn_after": m_out["ccn_total"],
                        "funcs_before": m_before["funcs"], "funcs_after": m_out["funcs"],
                        "ast_ok": m_out["ast_ok"], "refactor_ok": ref_ok,
                        "changed": normalize_ws(before_code) != normalize_ws(code_out),
                        "smells_before": sb, "smells_after": sa,
                        "smells_diff": (sa - sb) if (sb >= 0 and sa >= 0) else 0, "error": ""
                    }, fieldnames)
                except Exception as e:
                    elapsed = round(time.time() - t0, 2)
                    append_row({
                        "model": label, "prompt": prompt_name, "task": tname,
                        "status": "ERROR", "time_sec": elapsed,
                        "nloc_before": m_before["nloc"], "nloc_after": 0,
                        "ccn_before": m_before["ccn_total"], "ccn_after": 0,
                        "funcs_before": m_before["funcs"], "funcs_after": 0,
                        "ast_ok": False, "refactor_ok": False, "changed": False,
                        "smells_before": sb, "smells_after": -1, "smells_diff": 0,
                        "error": str(e)[:180]
                    }, fieldnames)
                done.add((label, prompt_name, tname))
                time.sleep(pause_sec)

    generate_report()
    print("\nPYTHON EXPERIMENT ALL DONE!", flush=True)


if __name__ == "__main__":
    main()
