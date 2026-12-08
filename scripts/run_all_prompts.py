import csv
import difflib
import json
import re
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
DATASET_DIR = PRO_DIR / "LLM4Refactoring" / "data" / "dataset"
RESULTS_DIR = PRO_DIR / "results"
CSV_PATH = PRO_DIR / "llm_results.csv"
REPORT_PATH = PRO_DIR / "LLM_EXPERIMENT_REPORT.md"

REF_TYPES = [
    "Extract Class",
    "Extract Method",
    "Extract Variable",
    "Inline Method",
    "Inline Variable",
    "Rename Attribute",
    "Rename Method",
    "Rename Parameter",
    "Rename Variable",
]

# Run Gemini first (fast), then StarCoder2-3B (local)
MODELS = [
    ("Gemini-3.5-Flash-Lite", "google", "gemini-3.5-flash-lite", 4),
    ("Gemini-3.1-Flash-Lite", "google", "gemini-3.1-flash-lite", 4),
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


def analyze_java(code: str) -> dict:
    clean = code.strip()
    if not clean:
        return {"nloc": 0, "ccn_total": 0, "ccn_max": 0, "funcs": 0, "brace_ok": False}

    brace_ok = (clean.count("{") == clean.count("}")) and (clean.count("(") == clean.count(")")) and ("{" in clean)

    if HAS_LIZARD:
        try:
            info = lizard.analyze_file.analyze_source_code("Temp.java", clean)
            funcs = info.function_list
            ccns = [f.cyclomatic_complexity for f in funcs]
            return {
                "nloc": info.nloc,
                "ccn_total": sum(ccns),
                "ccn_max": max(ccns) if ccns else 0,
                "funcs": len(funcs),
                "brace_ok": brace_ok,
            }
        except Exception:
            pass

    lines = [ln for ln in clean.splitlines() if ln.strip() and not ln.strip().startswith("//")]
    return {"nloc": len(lines), "ccn_total": 0, "ccn_max": 0, "funcs": 0, "brace_ok": brace_ok}


def extract_code(text: str) -> str:
    m = re.search(r"```(?:java)?\s*\n(.*?)```", text, re.DOTALL | re.IGNORECASE)
    if m:
        return m.group(1).strip()
    return text.strip()


def normalize_ws(text: str) -> str:
    return re.sub(r"\s+", " ", text).strip()


def diff_ratio(a: str, b: str) -> float:
    if not a.strip() or not b.strip():
        return 0.0
    return round(difflib.SequenceMatcher(None, normalize_ws(a), normalize_ws(b)).ratio(), 4)


def build_google_prompt(prompt_name: str, ref_type: str, before_code: str) -> str:
    if prompt_name == "P1_General":
        return (
            "You are a software refactoring expert.\n"
            "Review the following Java code to identify any potential refactoring opportunities.\n"
            "If there are opportunities, refactor the code while keeping the exact same program behavior, "
            "and return ONLY the complete refactored Java code inside a ```java code block.\n\n"
            f"```java\n{before_code}\n```\n"
        )
    if prompt_name == "P3_CoT":
        return (
            "You are a software refactoring expert.\n"
            f"Refactor the following Java code using the '{ref_type}' refactoring technique while keeping the exact same program behavior.\n"
            "First, briefly list step-by-step the code smells or issues you see in the code.\n"
            "Then, return the complete refactored Java code inside a ```java code block.\n\n"
            f"```java\n{before_code}\n```\n"
        )
    return (
        "You are a software refactoring expert.\n"
        f"Refactor the following Java code using the '{ref_type}' refactoring technique.\n"
        "Keep the exact same program behavior and return ONLY the complete refactored Java code inside a ```java code block.\n\n"
        f"```java\n{before_code}\n```\n"
    )


def build_ollama_prompt(prompt_name: str, ref_type: str, before_code: str) -> str:
    if prompt_name == "P1_General":
        return (
            "// Task: Review the Java code below and refactor any code smells while preserving behavior.\n"
            f"{before_code}\n\n"
            "// Refactored Java code:\n"
            "```java\n"
        )
    if prompt_name == "P3_CoT":
        return (
            f"// Task: Step 1 - Identify code smells for {ref_type}. Step 2 - Refactor the Java code below while preserving behavior.\n"
            f"{before_code}\n\n"
            "// Refactored Java code:\n"
            "```java\n"
        )
    return (
        f"// Task: Refactor the Java code below using {ref_type} while preserving behavior.\n"
        f"{before_code}\n\n"
        f"// Refactored Java code ({ref_type}):\n"
        "```java\n"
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


def clean_old_gemma_rows():
    if not CSV_PATH.exists():
        return
    with open(CSV_PATH, "r", encoding="utf-8", newline="") as f:
        r = csv.DictReader(f)
        fields = r.fieldnames
        rows = [row for row in r if "Gemma" not in row["model"]]
    with open(CSV_PATH, "w", encoding="utf-8", newline="") as f:
        w = csv.DictWriter(f, fieldnames=fields)
        w.writeheader()
        w.writerows(rows)


def load_done_keys() -> set:
    done = set()
    if not CSV_PATH.exists():
        return done
    with open(CSV_PATH, "r", encoding="utf-8", newline="") as f:
        for row in csv.DictReader(f):
            done.add((row["model"], row["prompt"], row["category"], row["instance_id"]))
    return done


def append_row(row: dict, fieldnames: list):
    for _ in range(5):
        try:
            exists = CSV_PATH.exists()
            with open(CSV_PATH, "a", encoding="utf-8", newline="") as f:
                writer = csv.DictWriter(f, fieldnames=fieldnames)
                if not exists:
                    writer.writeheader()
                writer.writerow(row)
            return
        except PermissionError:
            time.sleep(2)
    fallback = PRO_DIR / "llm_results_pending.csv"
    exists = fallback.exists()
    with open(fallback, "a", encoding="utf-8", newline="") as f:
        writer = csv.DictWriter(f, fieldnames=fieldnames)
        if not exists:
            writer.writeheader()
        writer.writerow(row)


def generate_report():
    if not CSV_PATH.exists():
        return
    with open(CSV_PATH, "r", encoding="utf-8", newline="") as f:
        rows = list(csv.DictReader(f))

    lines = [
        "# Multi-Prompt Java LLM Refactoring Report",
        "",
        "## 1. What We Tested",
        "- **Dataset:** `LLM4Refactoring` (All 9 categories, top 10 examples each = 90 Java files)",
        "- **Prompts:** `P1_General` (no hint), `P2_Guided` (category hint), `P3_CoT` (step-by-step reasoning)",
        "- **Models:** `Gemini-3.5-Flash-Lite`, `Gemini-3.1-Flash-Lite`, `StarCoder2-3B`",
        "",
        "## 2. Results by Model and Prompt",
        "",
        "| Model | Prompt | Completed | Syntax OK (Braces) | Changed Code | Avg Complexity Change (CCN) | Avg Size Change (Lines) | Avg Time (sec) |",
        "| :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |",
    ]
    for label, _, _, _ in MODELS:
        for p in PROMPTS:
            m_rows = [r for r in rows if r["model"] == label and r["prompt"] == p]
            if not m_rows:
                continue
            ok_rows = [r for r in m_rows if r["status"] == "OK"]
            n = len(m_rows)
            n_ok = len(ok_rows)
            if n_ok == 0:
                lines.append(f"| **{label}** | {p} | 0/{n} | 0/0 | 0/0 | - | - | - |")
                continue
            brace_ok = sum(1 for r in ok_rows if r["brace_ok"] == "True")
            changed = sum(1 for r in ok_rows if r["changed"] == "True")
            avg_ccn = sum(int(r["ccn_after"]) - int(r["ccn_before"]) for r in ok_rows) / n_ok
            avg_nloc = sum(int(r["nloc_after"]) - int(r["nloc_before"]) for r in ok_rows) / n_ok
            avg_time = sum(float(r["time_sec"]) for r in ok_rows) / n_ok
            lines.append(
                f"| **{label}** | {p} | {n_ok}/{n} | {brace_ok}/{n_ok} ({100*brace_ok/n_ok:.0f}%) | "
                f"{changed}/{n_ok} ({100*changed/n_ok:.0f}%) | {avg_ccn:+.2f} | {avg_nloc:+.2f} | {avg_time:.2f}s |"
            )

    lines += [
        "",
        "## 3. Saved Files",
        "- Master CSV: `pro/llm_results.csv`",
        "- Side-by-side code folders: `pro/results/<Model>/<Prompt>/<Category>/<ID>/`",
    ]
    REPORT_PATH.write_text("\n".join(lines), encoding="utf-8")
    print(f"\nReport saved to {REPORT_PATH}", flush=True)


def main():
    env = load_env(PRO_DIR / ".env")
    api_key = env.get("GEMINI_API_KEY", "")
    if not api_key or "paste_your" in api_key:
        raise RuntimeError("Missing GEMINI_API_KEY in pro/.env")

    clean_old_gemma_rows()
    done = load_done_keys()

    instances = []
    for rt in REF_TYPES:
        rt_dir = DATASET_DIR / rt
        if not rt_dir.exists():
            continue
        ids = sorted([d.name for d in rt_dir.iterdir() if d.is_dir()], key=lambda x: int(x) if x.isdigit() else 999)
        for iid in ids[:10]:
            b_file = rt_dir / iid / "before.java"
            if b_file.exists():
                instances.append((rt, iid, b_file))

    fieldnames = [
        "model", "prompt", "category", "instance_id", "status", "time_sec",
        "nloc_before", "nloc_after", "ccn_before", "ccn_after",
        "ccn_max_before", "ccn_max_after", "funcs_before", "funcs_after",
        "brace_ok", "changed", "similarity_to_before", "error"
    ]

    print(f"Loaded {len(instances)} instances. Running P1_General & P3_CoT (skipping already-done P2_Guided)...", flush=True)

    for label, provider, model_id, pause_sec in MODELS:
        for prompt_name in PROMPTS:
            todo = [(rt, iid, bf) for (rt, iid, bf) in instances if (label, prompt_name, rt, iid) not in done]
            if not todo:
                print(f"=== {label} | {prompt_name}: Already complete! ===", flush=True)
                continue
            print(f"\n=== {label} | {prompt_name} ({len(todo)} remaining) ===", flush=True)
            for idx, (rt, iid, b_file) in enumerate(todo, 1):
                before_code = b_file.read_text(encoding="utf-8", errors="ignore")
                m_before = analyze_java(before_code)

                case_dir = RESULTS_DIR / label / prompt_name / rt / iid
                case_dir.mkdir(parents=True, exist_ok=True)
                (case_dir / "before.java").write_text(before_code, encoding="utf-8")

                print(f"[{label} | {prompt_name} {idx}/{len(todo)}] {rt} #{iid}...", flush=True)
                t0 = time.time()
                try:
                    if provider == "google":
                        raw = call_google(model_id, build_google_prompt(prompt_name, rt, before_code), api_key)
                    else:
                        raw = call_ollama(model_id, build_ollama_prompt(prompt_name, rt, before_code))
                    elapsed = round(time.time() - t0, 2)
                    (case_dir / "raw_response.txt").write_text(raw, encoding="utf-8")
                    code_out = extract_code(raw)
                    (case_dir / "after_llm.java").write_text(code_out, encoding="utf-8")

                    m_out = analyze_java(code_out)
                    append_row({
                        "model": label, "prompt": prompt_name, "category": rt, "instance_id": iid,
                        "status": "OK" if code_out else "EMPTY", "time_sec": elapsed,
                        "nloc_before": m_before["nloc"], "nloc_after": m_out["nloc"],
                        "ccn_before": m_before["ccn_total"], "ccn_after": m_out["ccn_total"],
                        "ccn_max_before": m_before["ccn_max"], "ccn_max_after": m_out["ccn_max"],
                        "funcs_before": m_before["funcs"], "funcs_after": m_out["funcs"],
                        "brace_ok": m_out["brace_ok"],
                        "changed": normalize_ws(before_code) != normalize_ws(code_out),
                        "similarity_to_before": diff_ratio(before_code, code_out), "error": ""
                    }, fieldnames)
                except Exception as e:
                    elapsed = round(time.time() - t0, 2)
                    append_row({
                        "model": label, "prompt": prompt_name, "category": rt, "instance_id": iid,
                        "status": "ERROR", "time_sec": elapsed,
                        "nloc_before": m_before["nloc"], "nloc_after": 0,
                        "ccn_before": m_before["ccn_total"], "ccn_after": 0,
                        "ccn_max_before": m_before["ccn_max"], "ccn_max_after": 0,
                        "funcs_before": m_before["funcs"], "funcs_after": 0,
                        "brace_ok": False, "changed": False, "similarity_to_before": 0.0,
                        "error": str(e)[:180]
                    }, fieldnames)
                done.add((label, prompt_name, rt, iid))
                time.sleep(pause_sec)

    generate_report()
    print("\nALL 3 PROMPTS COMPLETE!", flush=True)


if __name__ == "__main__":
    main()
