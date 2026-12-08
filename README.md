# Comparing Human vs. LLM-Assisted Code Refactoring

**Author:** Hunny Mane  

An empirical cross-language study comparing **Human refactoring** against **LLM-assisted refactoring** across **Java** (`LLM4Refactoring`, 90 files) and **Python** (`refactor-benchmark`, 50 files + 15 timed Human tasks).

---

## Repository Structure

```text
pro/
├── README.md
├── .gitignore
├── scripts/                          # Automation & evaluation scripts
│   ├── run_all_prompts.py            # Java multi-prompt LLM runner
│   ├── run_python_experiment.py      # Python multi-prompt + AST + Pylint runner
│   ├── eval_human_python.py          # Evaluates manual Human Python files
│   └── make_pptx.py                  # Generates Presentation.pptx
└── Results/                          # Organized cleanly by language
    ├── Java/
    │   ├── Human_Outputs/            # 90 Java Human ground-truth files (9 categories)
    │   ├── LLM_Outputs/              # Gemini-3.1, Gemini-3.5, StarCoder2-3B outputs
    │   └── Metrics/                  # llm_results.csv, human_java_results.csv, PMD JSONs
    └── Python/
        ├── Human_Outputs/            # 50 clean Python tasks + 15 timed Human solutions
        ├── LLM_Outputs/              # Gemini-3.1, Gemini-3.5, StarCoder2-3B outputs
        └── Metrics/                  # python_results.csv, human_python_results.csv
```

*(External datasets in `Java Dataset/` and `Python Dataset/` and `tools/` are excluded via `.gitignore`.)*

---

## Key Results Summary

* **Models Tested:** `Gemini-3.1-Flash-Lite`, `Gemini-3.5-Flash-Lite`, `StarCoder2-3B` (local via Ollama)
* **Prompts Tested:** `P1_General` (no hint), `P2_Guided` (category/task hint), `P3_CoT` (Chain-of-Thought)
* **Java (90 Files, PMD 7.30.0 + Lizard):**
  * `Gemini-3.1-Flash-Lite` (`P3_CoT`) achieved **98% valid Java** and reduced PMD smells by **-2.77/file** (`-6.40` CCN), whereas Human ground truth made narrow targeted edits (`+0.32` smells).
  * Local `StarCoder2-3B` produced only **17%–24%** valid Java.
* **Python (15 Timed Tasks — Human vs. LLMs):**
  * **Human:** **100%** valid syntax, **100%** AST refactoring pass rate, **648.0s (10.8 min)** avg/file.
  * **Cloud LLMs (`Gemini-3.5 P2` / `Gemini-3.1 P3`):** **100%** valid syntax, **73%–80%** pass rate in **~6.2s** (**>100× faster**).
  * **Full 50-Task Python Benchmark:** `Gemini-3.1-Flash-Lite` (`P3_CoT`) reached **88% (44/50)**.
