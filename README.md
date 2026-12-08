# Comparing Human vs. LLM-Assisted Code Refactoring

![Languages](https://img.shields.io/badge/Languages-Java_%26_Python-2563EB?style=flat-square)
![Experiments](https://img.shields.io/badge/Runs-1%2C260_LLM_%2B_105_Human-059669?style=flat-square)
![Analysis Tools](https://img.shields.io/badge/Tools-PMD_7.30.0_%C2%B7_Pylint_%C2%B7_Lizard-0F172A?style=flat-square)
![Author](https://img.shields.io/badge/Author-Hunny_Mane-475569?style=flat-square)

An empirical cross-language study comparing **Human refactoring** against **Cloud (`Gemini-3.1-Flash-Lite`, `Gemini-3.5-Flash-Lite`)** and **Local (`StarCoder2-3B`)** LLMs across **Java** (`LLM4Refactoring`, 90 files) and **Python** (`refactor-benchmark`, 50 tasks + 15 timed human tasks). Across **1,260 automated LLM runs** and **105 human-refactored files**, every output is evaluated under uniform syntax, AST verification, static code smell, cyclomatic complexity, and execution-time metrics.

---

## Research Questions (RQ1–RQ4) & Verdict

| Research Question | Java Finding (90 Files) | Python Finding (50 / 15 Tasks) | Winner |
| :--- | :--- | :--- | :---: |
| **RQ1: Code Smells** | `Gemini-3.1-Flash-Lite` (`P3_CoT`) reduced PMD smells by **-2.77/file** vs. Human **+0.32/file** | Unguided `P1_General` reduced Pylint smells (**-2.54**); `StarCoder2-3B` degraded lint (**+14.0 to +300.7**) | **CoT Cloud LLM** |
| **RQ2: Structural Complexity (CCN & NLOC)** | `Gemini-3.1-Flash-Lite` (`P3_CoT`) lowered complexity by **-6.40 avg CCN** (`Rename Method`: **-3.13**) | Neutral on valid target method extractions (**+0.06** avg CCN change) | **CoT Cloud LLM** |
| **RQ3: Validity & Correctness** | `Gemini-3.1-Flash-Lite` reached **98%** valid parseable Java vs. Human **90%** and `StarCoder2-3B` **17%–24%** | On identical 15 timed tasks: Human **100% (15/15)** vs. Gemini **73%–80%** and `StarCoder2-3B` **7%** | **Human (Accuracy)** |
| **RQ4: Prompts & Effort** | `P3_CoT` achieved strongest Java quality; Gemini **6.7s–26.7s** vs. `StarCoder2-3B` **~91.4s** | `P3_CoT` & `P2_Guided` reached **88%** / **84%** vs. `P1_General` **0%** on 50 tasks; Cloud LLMs **~6.2s** vs. Human **648.0s** (**>100× faster**) | **Cloud LLM (Speed)** |

> [!NOTE]
> **Headline Takeaway:** Neither approach strictly dominates across all dimensions. **Humans** lead in exact task adherence and correctness (**100%** on Python AST verification), **Chain-of-Thought Cloud LLMs** lead in execution speed (**>100× faster**) and broad static smell cleanup (**-2.77** Java smells/file), and **small local 3B models** (`StarCoder2-3B`) lag substantially behind both.

---

## Experimental Setup

### Benchmarks
* **Java — [`LLM4Refactoring`](https://github.com/bitselab/LLM4Refactoring):** **90 files** (top 10 instances across 9 Fowler refactoring categories: *Extract Class*, *Extract Method*, *Extract Variable*, *Inline Method*, *Inline Variable*, *Rename Attribute*, *Rename Method*, *Rename Parameter*, and *Rename Variable*) paired with original developer ground-truth commits (`after.java`).
* **Python — [`refactor-benchmark`](https://github.com/Aider-AI/refactor-benchmark):** **50 real-world Python files** (`≤ 50 KB`) sampled from repositories including Django, Pandas, PyTorch, Scikit-Learn, and Home Assistant. Each task extracts a non-`self` method from a class into a top-level function. Includes a **15-task timed Human subset** manually refactored with stopwatch timing (**360s–1,200s**, avg **648.0s / 10.8 min**).

### Models Tested
* **`Gemini-3.1-Flash-Lite`** — Cloud REST API (`temperature=0.2`)
* **`Gemini-3.5-Flash-Lite`** — Cloud REST API (`temperature=0.2`)
* **`StarCoder2-3B`** — Local inference via Ollama (`temperature=0.2`)

### Prompt Strategies
* **`P1_General`:** No refactoring hint; asks the model to identify and apply any beneficial refactorings while preserving behavior.
* **`P2_Guided`:** Provides the specific target Java refactoring category or the Python task instructions from `.docs/instructions.md`.
* **`P3_CoT` (Chain-of-Thought):** Instructs the model to analyze code smells / refactoring steps first, then output the complete refactored file.

### Evaluation Tools
* **PMD 7.30.0:** Java AST syntax validation and code smell detection (`design.xml` + `bestpractices.xml`).
* **Lizard:** Cyclomatic Complexity (`CCN`) and Non-Commenting Lines of Code (`NLOC`).
* **Python `ast.parse()` & Aider `verify_refactor`:** Confirms valid Python syntax, verifies the target method was moved to top-level and removed from its class, and checks that **≥ 70%** of AST nodes are retained.
* **Pylint:** Counts Python code smells before and after refactoring (with standalone `import-error` and missing-docstring checks disabled).

---

## Detailed Results

### Java Benchmark (90 Files — 810 LLM Runs vs. 90 Human Ground-Truth Files)

| Model | Prompt | Completed | Valid Java (PMD) | Avg PMD Smells (Before → After) | Avg ΔCCN | Avg Time |
| :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| Human (Ground Truth) | Original Dev | 90/90 | 81/90 (90%) | 13.0 → 13.4 (+0.32) | — | — |
| Gemini-3.1-Flash-Lite | `P1_General` | 90/90 | 88/90 (98%) | 14.1 → 13.2 (-0.82) | -1.20 | 18.92s |
| Gemini-3.1-Flash-Lite | `P2_Guided` | 90/90 | 87/90 (97%) | 13.3 → 13.8 (+0.55) | +0.14 | 6.72s |
| **Gemini-3.1-Flash-Lite** | **`P3_CoT`** | **86/90** | **84/86 (98%)** | **14.2 → 11.5 (-2.77)** | **-6.40** | **26.66s** |
| Gemini-3.5-Flash-Lite | `P1_General` | 89/90 | 73/89 (82%) | 13.0 → 12.9 (-0.04) | -0.08 | 17.63s |
| Gemini-3.5-Flash-Lite | `P2_Guided` | 90/90 | 77/90 (86%) | 12.5 → 13.4 (+0.91) | +0.52 | 8.15s |
| Gemini-3.5-Flash-Lite | `P3_CoT` | 90/90 | 79/90 (88%) | 13.0 → 13.7 (+0.75) | +0.35 | 14.18s |
| StarCoder2-3B (Local) | `P1 / P2 / P3` | 85–88/90 | 17%–24% | ~0.00 | -0.19 to -0.70 | ~91.4s |

*(Note: PMD smell and CCN averages are computed strictly over valid parseable Java outputs.)*

### Python Direct Comparison — Exact Same 15 Timed Tasks (Human vs. LLMs)

| Model | Prompt | Valid Syntax (`ast.parse`) | Passed AST Refactor Test | Avg Time / File |
| :--- | :--- | :---: | :---: | :---: |
| **Human (Manual)** | **Task Instructions** | **15/15 (100%)** | **15/15 (100%)** | **648.0s (10.8 min)** |
| Gemini-3.5-Flash-Lite | `P2_Guided` | 15/15 (100%) | 12/15 (80%) | 6.33s |
| Gemini-3.1-Flash-Lite | `P3_CoT` | 15/15 (100%) | 11/15 (73%) | 6.17s |
| Gemini-3.1-Flash-Lite | `P2_Guided` | 15/15 (100%) | 10/15 (67%) | 6.84s |
| Gemini-3.5-Flash-Lite | `P3_CoT` | 14/15 (93%) | 9/15 (60%) | 7.83s |
| Gemini-3.1-Flash-Lite | `P1_General` | 15/15 (100%) | 0/15 (0%) | 5.48s |
| Gemini-3.5-Flash-Lite | `P1_General` | 15/15 (100%) | 0/15 (0%) | 9.74s |
| StarCoder2-3B (Local) | `P3_CoT` | 6/15 (40%) | 1/15 (7%) | 51.17s |

### Python Full 50-Task Benchmark (450 LLM Runs)

| Model | Prompt | Completed | Valid Syntax (`ast.parse`) | Passed AST Refactor Test | Avg Pylint Smells (Before → After) | Avg Time |
| :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| Gemini-3.1-Flash-Lite | `P1_General` | 50/50 | 50/50 (100%) | 0/50 (0%) | 48.0 → 45.4 (-2.54) | 8.50s |
| Gemini-3.1-Flash-Lite | `P2_Guided` | 50/50 | 50/50 (100%) | 41/50 (82%) | 48.0 → 48.9 (+0.90) | 10.77s |
| **Gemini-3.1-Flash-Lite** | **`P3_CoT`** | **50/50** | **50/50 (100%)** | **44/50 (88%)** | **48.0 → 48.2 (+0.20)** | **9.93s** |
| Gemini-3.5-Flash-Lite | `P1_General` | 50/50 | 48/50 (96%) | 0/50 (0%) | 49.1 → 46.9 (-2.15) | 14.44s |
| Gemini-3.5-Flash-Lite | `P2_Guided` | 50/50 | 50/50 (100%) | 42/50 (84%) | 48.0 → 48.9 (+0.90) | 10.76s |
| Gemini-3.5-Flash-Lite | `P3_CoT` | 50/50 | 48/50 (96%) | 39/50 (78%) | 49.1 → 48.6 (-0.50) | 11.77s |
| StarCoder2-3B (Local) | `P1_General` | 49/50 | 10/49 (20%) | 0/49 (0%) | 29.6 → 107.6 (+78.00) | 56.11s |
| StarCoder2-3B (Local) | `P2_Guided` | 49/50 | 12/49 (24%) | 0/49 (0%) | 23.1 → 323.8 (+300.67) | 59.28s |
| StarCoder2-3B (Local) | `P3_CoT` | 50/50 | 17/50 (34%) | 1/50 (2%) | 21.9 → 35.9 (+14.00) | 56.12s |

---

## Repository Structure

```text
Human/
├── README.md
├── .gitignore
├── .gitattributes
├── Dataset/                                      # Bundled upstream benchmark datasets
│   ├── Java Dataset/                             # LLM4Refactoring (Java benchmark)
│   └── Python Dataset/                           # refactor-benchmark (Python benchmark)
├── tools/                                        # Bundled static analysis binaries
│   └── pmd-bin-7.30.0/                           # PMD 7.30.0 CLI & rulesets
├── scripts/                                      # Experiment & evaluation scripts (see scripts/README.md)
│   ├── README.md
│   ├── run_all_prompts.py                        # Java multi-prompt LLM runner + Lizard metrics
│   ├── run_python_experiment.py                  # Python multi-prompt + AST + Pylint + Lizard runner
│   ├── eval_human_python.py                      # Evaluates 15 timed Human Python solutions
│   └── make_pptx.py                              # Generates slide deck from experiment metrics
└── Results/
    ├── Java/
    │   ├── Human_Outputs/                        # 90 Java Human ground-truth pairs (9 categories)
    │   ├── LLM_Outputs/                          # Gemini-3.1, Gemini-3.5, StarCoder2-3B outputs
    │   └── Metrics/
    │       ├── llm_results.csv                   # 810 Java LLM run metrics
    │       ├── human_java_results.csv            # 90 Java Human PMD metrics
    │       ├── pmd_report.json                   # Raw PMD 7.30.0 report (LLMs)
    │       └── pmd_human_report.json             # Raw PMD 7.30.0 report (Human)
    └── Python/
        ├── Human_Outputs/                        # 50 clean tasks + 15 timed Human solutions + human_times.csv
        ├── LLM_Outputs/                          # Gemini-3.1, Gemini-3.5, StarCoder2-3B outputs
        └── Metrics/
            ├── python_results.csv                # 450 Python LLM run metrics
            └── human_python_results.csv          # 15 timed Human Python metrics
```

* See [`scripts/README.md`](scripts/README.md) for a walkthrough of each automation script, or browse the metric files directly: [`llm_results.csv`](Results/Java/Metrics/llm_results.csv), [`human_java_results.csv`](Results/Java/Metrics/human_java_results.csv), [`python_results.csv`](Results/Python/Metrics/python_results.csv), [`human_python_results.csv`](Results/Python/Metrics/human_python_results.csv), and [`human_times.csv`](Results/Python/Human_Outputs/human_times.csv).
* **Bundled Datasets & Tools:** `Dataset/` ([`LLM4Refactoring`](https://github.com/bitselab/LLM4Refactoring) and [`refactor-benchmark`](https://github.com/Aider-AI/refactor-benchmark)) and `tools/` (`pmd-bin-7.30.0`) are bundled directly in this repository for offline reproducibility.

---

## Reproducibility & Setup

1. **Clone this repository:**
   ```bash
   git clone https://github.com/Hunny-Mane/Human.git
   cd Human
   ```

2. **Benchmark datasets (`Dataset/`):**
   * `Dataset/Java Dataset/` ([`bitselab/LLM4Refactoring`](https://github.com/bitselab/LLM4Refactoring)) and `Dataset/Python Dataset/` ([`Aider-AI/refactor-benchmark`](https://github.com/Aider-AI/refactor-benchmark)) are already included in this repository (upstream links provided for reference).

3. **Static analysis binary (`tools/pmd-bin-7.30.0/`):**
   * `tools/pmd-bin-7.30.0/` is already included in this repository (upstream release: [PMD 7.30.0 Releases](https://github.com/pmd/pmd/releases/tag/pmd_releases%2F7.30.0)).

4. **Install Python dependencies (and optional local LLM):**
   ```bash
   pip install lizard pylint
   ollama pull starcoder2:3b   # Optional: required only for local StarCoder2-3B runs
   ```

5. **Configure API credentials:**
   * Create a `.env` file (ignored by Git via `.gitignore`) containing:
     ```env
     GEMINI_API_KEY=your_api_key_here
     ```

6. **Adjust script directory paths:**
   * Before re-running the experiment scripts from scratch, update `PRO_DIR` and dataset/result path constants in [`scripts/run_all_prompts.py`](scripts/run_all_prompts.py), [`scripts/run_python_experiment.py`](scripts/run_python_experiment.py), [`scripts/eval_human_python.py`](scripts/eval_human_python.py), and [`scripts/make_pptx.py`](scripts/make_pptx.py) to match your local directory layout.

---

## Threats to Validity

* **Construct Validity:** Evaluation relies on static analyzers (PMD 7.30.0, Pylint, Lizard) and Aider's AST structural check rather than compiling and executing full upstream JUnit/pytest test suites (standalone Java snippets lack full Maven dependency trees).
* **Internal Validity:** The 15 manual Python timings reflect a single developer's refactoring sessions; Pylint was executed with `import-error` and missing-docstring checks disabled because upstream repository dependencies are not installed standalone.
* **External Validity:** Experiments cover 90/180 Java instances (10 per category) and 50/89 Python tasks (`≤ 50 KB`, excluding multi-megabyte outliers); local model results (`StarCoder2-3B`) reflect small 3B-parameter hardware constraints rather than larger 15B–34B instruction-tuned models.

---

## References

1. W. F. Opdyke, *"Refactoring Object-Oriented Frameworks,"* Ph.D. dissertation, University of Illinois at Urbana-Champaign, 1992.
2. M. Fowler, *Refactoring: Improving the Design of Existing Code*, 2nd ed., Addison-Wesley, 2018.
3. B. Liu et al., *"An Empirical Study on the Potential of LLMs in Automated Software Refactoring,"* ASE, 2024. ([`bitselab/LLM4Refactoring`](https://github.com/bitselab/LLM4Refactoring))
4. R. Cordeiro, S. Noei, and Y. Zou, *"An Empirical Study on the Code Refactoring Capability of LLMs,"* arXiv:2411.02320, 2024.
5. P. Gauthier, *"Aider Refactoring Benchmark,"* GitHub, 2024. ([`Aider-AI/refactor-benchmark`](https://github.com/Aider-AI/refactor-benchmark))
6. J. Wei et al., *"Chain-of-Thought Prompting Elicits Reasoning in Large Language Models,"* NeurIPS, 2022.
7. [PMD Static Code Analyzer v7.30.0](https://pmd.github.io/), [Lizard Complexity Analyzer](https://github.com/terryyin/lizard), and [Pylint](https://pylint.readthedocs.io/).
