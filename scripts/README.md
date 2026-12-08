# Scripts Guide (In Simple Words)

This folder contains the 4 Python scripts used to run our experiments, measure code quality, and build the presentation. Everything was automated so that every model and prompt was tested in the exact same way.

---

## 1. `run_all_prompts.py` — Java LLM Refactoring & Metrics
* **What it does:** Automatically sends all **90 Java files** (top 10 from each of the 9 refactoring categories) to our 3 AI models (`Gemini-3.1-Flash-Lite`, `Gemini-3.5-Flash-Lite`, and local `StarCoder2-3B`) using all **3 prompts** (`P1_General`, `P2_Guided`, `P3_CoT`).
* **How it checks the code:**
  * Saves `before.java`, `after_llm.java`, and `raw_response.txt` side-by-side.
  * Measures **Cyclomatic Complexity (`CCN`)**, **Lines of Code (`NLOC`)**, and **Method Count** using **Lizard**.
  * Checks if brackets `{}` and `()` match, and records how many seconds each run took.
  * *(After this script finished, we ran **PMD 7.30.0** on all saved Java files to count real Design & Best-Practice code smells and check Java syntax parsing.)*
* **Output saved:** `Results/Java/Metrics/llm_results.csv` and `Results/Java/LLM_Outputs/`.

---

## 2. `run_python_experiment.py` — Python LLM Refactoring & AST Testing
* **What it does:** Picks **50 real Python files** (under 50 KB) from `refactor-benchmark` and runs the exact same 3 AI models and 3 prompts on them.
* **How it checks the code:**
  * **`ast.parse()`:** Checks if the AI's output is valid Python syntax with no syntax errors.
  * **AST Refactor Test (`verify_refactor`):** Checks if the target method was actually moved out of its class into a top-level function without skipping code.
  * **Pylint:** Counts Python code smells before vs. after.
  * **Lizard:** Measures complexity (`CCN`) and size (`NLOC`).
* **Output saved:** `Results/Python/Metrics/python_results.csv` and `Results/Python/LLM_Outputs/`.

---

## 3. `eval_human_python.py` — Human Python Evaluation & Comparison
* **What it does:** Evaluates the **15 Python files** that were refactored manually by hand (`after_human.py`) and reads the stopwatch times from `human_times.csv`.
* **How it checks the code:** Runs the exact same Python syntax (`ast.parse`), AST refactoring test (`verify_refactor`), complexity, and size checks used on the AI models, and prints a direct side-by-side comparison on the exact same 15 tasks.
* **Output saved:** `Results/Python/Metrics/human_python_results.csv`.

---

## 4. `make_pptx.py` — Presentation Generator
* **What it does:** Generates our **15-slide 16:9 PowerPoint presentation (`Presentation.pptx`)** directly from our experiment tables and numbers, including bar charts, KPI cards, and comparison tables.
