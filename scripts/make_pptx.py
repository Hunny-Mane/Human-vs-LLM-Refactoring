import html
import zipfile
from pathlib import Path

OUT_PPTX = Path("pro/Presentation.pptx")

# 16:9 EMU dimensions (13.333" x 7.5")
SW = 12192000
SH = 6858000
EMU = 914400  # 1 inch

NAVY = "0F172A"
TEXT = "0F172A"
MUTED = "475569"
SLATE = "64748B"
BLUE = "2563EB"
BLUE_BG = "EFF6FF"
GREEN = "059669"
GREEN_BG = "ECFDF5"
RED = "DC2626"
SURFACE = "F8FAFC"
BORDER = "E2E8F0"
WHITE = "FFFFFF"
EMERALD = "34D399"


def e(val_in):
    return int(round(val_in * EMU))


def esc(s):
    return html.escape(str(s), quote=True)


class SlideBuilder:
    def __init__(self, bg_hex=WHITE):
        self.bg_hex = bg_hex
        self.shapes = []
        self.sid = 2

    def next_id(self):
        self.sid += 1
        return self.sid

    def rect(self, x, y, w, h, fill=None, border=None, border_pt=1.0, rounded=False):
        sid = self.next_id()
        prst = "roundRect" if rounded else "rect"
        fill_xml = f'<a:solidFill><a:srgbClr val="{fill}"/></a:solidFill>' if fill else "<a:noFill/>"
        if border:
            ln_xml = f'<a:ln w="{int(border_pt*12700)}"><a:solidFill><a:srgbClr val="{border}"/></a:solidFill></a:ln>'
        else:
            ln_xml = "<a:ln><a:noFill/></a:ln>"
        self.shapes.append(f"""
        <p:sp>
          <p:nvSpPr><p:cNvPr id="{sid}" name="Shape{sid}"/><p:cNvSpPr/><p:nvPr/></p:nvSpPr>
          <p:spPr>
            <a:xfrm><a:off x="{e(x)}" y="{e(y)}"/><a:ext cx="{e(w)}" cy="{e(h)}"/></a:xfrm>
            <a:prstGeom prst="{prst}"><a:avLst/></a:prstGeom>
            {fill_xml}
            {ln_xml}
          </p:spPr>
          <p:txBody><a:bodyPr/><a:lstStyle/><a:p/></p:txBody>
        </p:sp>""")

    def textbox(self, x, y, w, h, paras, valign="t"):
        """paras: list of (text, size_pt, bold, color_hex, align, space_before_pt)"""
        sid = self.next_id()
        p_xml = []
        for text, sz, bold, col, align, sb in paras:
            b_attr = ' b="1"' if bold else ""
            algn = {"l": "l", "c": "ctr", "r": "r"}.get(align, "l")
            sb_xml = f'<a:spcBef><a:spcPts val="{int(sb*100)}"/></a:spcBef>' if sb else ""
            p_xml.append(f"""
            <a:p>
              <a:pPr algn="{algn}">{sb_xml}</a:pPr>
              <a:r><a:rPr lang="en-US" sz="{int(sz*100)}"{b_attr} dirty="0"><a:solidFill><a:srgbClr val="{col}"/></a:solidFill></a:rPr><a:t>{esc(text)}</a:t></a:r>
            </a:p>""")
        self.shapes.append(f"""
        <p:sp>
          <p:nvSpPr><p:cNvPr id="{sid}" name="Text{sid}"/><p:cNvSpPr txBox="1"/><p:nvPr/></p:nvSpPr>
          <p:spPr>
            <a:xfrm><a:off x="{e(x)}" y="{e(y)}"/><a:ext cx="{e(w)}" cy="{e(h)}"/></a:xfrm>
            <a:prstGeom prst="rect"><a:avLst/></a:prstGeom>
            <a:noFill/><a:ln><a:noFill/></a:ln>
          </p:spPr>
          <p:txBody>
            <a:bodyPr wrap="square" anchor="{valign}" lIns="45720" tIns="22860" rIns="45720" bIns="22860"/>
            <a:lstStyle/>
            {''.join(p_xml)}
          </p:txBody>
        </p:sp>""")

    def table(self, x, y, w, h, headers, rows, col_widths=None, hl_row=None, font_sz=11):
        sid = self.next_id()
        ncols = len(headers)
        nrows = len(rows) + 1
        if not col_widths:
            col_widths = [w / ncols] * ncols
        row_h = int(e(h) / nrows)
        grid_cols = "".join(f'<a:gridCol w="{e(cw)}"/>' for cw in col_widths)

        def cell_xml(txt, bg, fg, bold=False):
            b_attr = ' b="1"' if bold else ""
            return f"""
            <a:tc>
              <a:txBody>
                <a:bodyPr anchor="ctr"/>
                <a:lstStyle/>
                <a:p><a:pPr algn="l"/><a:r><a:rPr lang="en-US" sz="{int(font_sz*100)}"{b_attr}><a:solidFill><a:srgbClr val="{fg}"/></a:solidFill></a:rPr><a:t>{esc(txt)}</a:t></a:r></a:p>
              </a:txBody>
              <a:tcPr anchor="ctr">
                <a:lnL w="6350"><a:solidFill><a:srgbClr val="{BORDER}"/></a:solidFill></a:lnL>
                <a:lnR w="6350"><a:solidFill><a:srgbClr val="{BORDER}"/></a:solidFill></a:lnR>
                <a:lnT w="6350"><a:solidFill><a:srgbClr val="{BORDER}"/></a:solidFill></a:lnT>
                <a:lnB w="6350"><a:solidFill><a:srgbClr val="{BORDER}"/></a:solidFill></a:lnB>
                <a:solidFill><a:srgbClr val="{bg}"/></a:solidFill>
              </a:tcPr>
            </a:tc>"""

        tr_list = []
        tr_list.append(f'<a:tr h="{row_h}">' + "".join(cell_xml(hd, NAVY, WHITE, True) for hd in headers) + "</a:tr>")
        for idx, row in enumerate(rows):
            is_hl = (hl_row is not None and idx == hl_row)
            bg = GREEN_BG if is_hl else (SURFACE if idx % 2 == 1 else WHITE)
            tr_list.append(
                f'<a:tr h="{row_h}">'
                + "".join(cell_xml(val, bg, TEXT, bold=(is_hl or c == 0)) for c, val in enumerate(row))
                + "</a:tr>"
            )

        self.shapes.append(f"""
        <p:graphicFrame>
          <p:nvGraphicFramePr><p:cNvPr id="{sid}" name="Table{sid}"/><p:cNvGraphicFramePr><a:graphicFrameLocks noGrp="1"/></p:cNvGraphicFramePr><p:nvPr/></p:nvGraphicFramePr>
          <p:xfrm><a:off x="{e(x)}" y="{e(y)}"/><a:ext cx="{e(w)}" cy="{e(h)}"/></p:xfrm>
          <a:graphic><a:graphicData uri="http://schemas.openxmlformats.org/drawingml/2006/table">
            <a:tbl>
              <a:tblPr firstRow="1" bandRow="1"/>
              <a:tblGrid>{grid_cols}</a:tblGrid>
              {''.join(tr_list)}
            </a:tbl>
          </a:graphicData></a:graphic>
        </p:graphicFrame>""")

    def header(self, num, title, subtitle):
        self.textbox(12.1, 0.25, 0.85, 0.35, [(str(num), 13, True, SLATE, "r", 0)])
        self.textbox(0.65, 0.32, 11.4, 0.95, [
            (title, 26, True, TEXT, "l", 0),
            (subtitle, 13.5, False, MUTED, "l", 3),
        ])

    def card(self, x, y, w, h, title, bullets, accent=BLUE):
        self.rect(x, y, w, h, fill=SURFACE, border=BORDER, border_pt=1.2, rounded=True)
        self.rect(x, y, w, 0.06, fill=accent, border=None, rounded=False)
        paras = [(title, 15.5, True, TEXT, "l", 0)]
        for b in bullets:
            paras.append((f"•  {b}", 12.5, False, MUTED, "l", 7))
        self.textbox(x + 0.16, y + 0.14, w - 0.32, h - 0.24, paras)

    def banner(self, y, text, bg=BLUE_BG, accent=BLUE, fg=NAVY):
        self.rect(0.65, y, 12.03, 0.56, fill=bg, border=accent, border_pt=1.5, rounded=True)
        self.textbox(0.82, y + 0.04, 11.7, 0.48, [(text, 13, True, fg, "l", 0)], valign="ctr")

    def kpis(self, items):
        w, gap = 2.85, 0.21
        for i, (val, lbl, col) in enumerate(items):
            x = 0.65 + i * (w + gap)
            self.rect(x, 5.85, w, 1.08, fill=SURFACE, border=BORDER, border_pt=1.2, rounded=True)
            self.textbox(x + 0.1, 5.9, w - 0.2, 0.98, [
                (val, 22, True, col, "c", 0),
                (lbl, 11.5, True, MUTED, "c", 3),
            ], valign="ctr")

    def bar_chart(self, x, y, w, h, title, items, max_val, suffix="%", zero_mid=False):
        """Draw crisp vector bar chart inside a card."""
        self.rect(x, y, w, h, fill=SURFACE, border=BORDER, border_pt=1.2, rounded=True)
        self.textbox(x + 0.15, y + 0.1, w - 0.3, 0.4, [(title, 14.5, True, TEXT, "c", 0)])
        plot_x, plot_y = x + 0.45, y + 0.65
        plot_w, plot_h = w - 0.75, h - 1.35
        n = len(items)
        bar_w = (plot_w / n) * 0.52
        slot_w = plot_w / n

        if not zero_mid:
            # baseline at bottom
            self.rect(plot_x, plot_y + plot_h, plot_w, 0.02, fill="CBD5E1")
            for i, (lbl, val, col) in enumerate(items):
                bh = max(0.05, (val / max_val) * plot_h)
                bx = plot_x + i * slot_w + (slot_w - bar_w) / 2
                by = plot_y + plot_h - bh
                self.rect(bx, by, bar_w, bh, fill=col, rounded=False)
                self.textbox(bx - 0.2, by - 0.32, bar_w + 0.4, 0.3, [(f"{val}{suffix}", 11.5, True, col, "c", 0)])
                self.textbox(bx - 0.25, plot_y + plot_h + 0.05, bar_w + 0.5, 0.5, [(lbl, 10.5, True, TEXT, "c", 0)])
        else:
            # zero line near top (range +1.0 to -3.2)
            zero_y = plot_y + plot_h * 0.28
            self.rect(plot_x, zero_y, plot_w, 0.02, fill=SLATE)
            scale = (plot_h * 0.65) / 3.0
            for i, (lbl, val, col) in enumerate(items):
                bx = plot_x + i * slot_w + (slot_w - bar_w) / 2
                bh = max(0.06, abs(val) * scale)
                if val >= 0:
                    by = zero_y - bh
                    lbl_y = by - 0.30
                else:
                    by = zero_y
                    lbl_y = by + bh + 0.02
                self.rect(bx, by, bar_w, bh, fill=col, rounded=False)
                self.textbox(bx - 0.2, lbl_y, bar_w + 0.4, 0.28, [(f"{val:+.2f}", 11.5, True, col, "c", 0)])
                self.textbox(bx - 0.25, plot_y + plot_h + 0.05, bar_w + 0.5, 0.5, [(lbl, 10.5, True, TEXT, "c", 0)])

    def to_xml(self):
        return f"""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<p:sld xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main"
       xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"
       xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
  <p:cSld>
    <p:bg><p:bgPr><a:solidFill><a:srgbClr val="{self.bg_hex}"/></a:solidFill><a:effectLst/></p:bgPr></p:bg>
    <p:spTree>
      <p:nvGrpSpPr><p:cNvPr id="1" name=""/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr>
      <p:grpSpPr><a:xfrm><a:off x="0" y="0"/><a:ext cx="0" cy="0"/><a:chOff x="0" y="0"/><a:chExt cx="0" cy="0"/></a:xfrm></p:grpSpPr>
      {''.join(self.shapes)}
    </p:spTree>
  </p:cSld>
  <p:clrMapOvr><a:masterClrMapping/></p:clrMapOvr>
</p:sld>"""


def build_slides():
    slides = []

    # 1. Title
    s1 = SlideBuilder(WHITE)
    s1.rect(0.9, 1.45, 3.7, 0.42, fill=BLUE_BG, rounded=True)
    s1.textbox(0.9, 1.47, 3.7, 0.38, [("SENG 5020  ·  Software Refactoring", 13, True, BLUE, "c", 0)], valign="ctr")
    s1.textbox(0.9, 2.15, 11.5, 3.6, [
        ("Comparing Human vs. LLM-Assisted", 40, True, TEXT, "l", 0),
        ("Code Refactoring", 40, True, TEXT, "l", 2),
        ("An Empirical Study Across Java and Python Codebases", 20, False, MUTED, "l", 14),
        ("Hunny Mane   |   Final Project Presentation   |   December 2026", 15, True, NAVY, "l", 34),
    ])
    slides.append(s1)

    # 2. Background & Motivation
    s2 = SlideBuilder(WHITE)
    s2.header(2, "Why Compare Human vs. LLM Refactoring?", "Refactoring improves internal code quality without changing external behavior")
    s2.card(0.65, 1.5, 3.85, 4.5, "Human Refactoring", [
        "Applies Fowler catalog techniques with deep design context",
        "High reliability & exact adherence to refactoring instructions",
        "Resource-intensive and slow (~10.8 minutes per Python file)"
    ], accent=GREEN)
    s2.card(4.74, 1.5, 3.85, 4.5, "LLM-Assisted Refactoring", [
        "Generates refactored code in seconds (~6–27s per file)",
        "Highly sensitive to prompt specificity and model scale",
        "Risks syntax truncation, incomplete edits, or semantic drift"
    ], accent=BLUE)
    s2.card(8.83, 1.5, 3.85, 4.5, "Motivation & Literature Gaps", [
        "Prior studies focus on Java-only (Liu et al., 2024; Cordeiro et al., 2024)",
        "Lack head-to-head comparison of cloud vs. small local models",
        "Rarely benchmark timed human effort under identical metrics"
    ], accent=RED)
    s2.banner(6.25, "Core Question: To what extent can LLMs match or surpass human developers across code smells, complexity, validity, and effort?")
    slides.append(s2)

    # 3. Research Questions & Dual Pipeline
    s3 = SlideBuilder(WHITE)
    s3.header(3, "Research Questions & Dual Execution Pipeline", "Four structured RQs evaluated under identical static-analysis & AST checks")
    s3.card(0.65, 1.5, 5.85, 5.2, "Four Research Questions (RQ1–RQ4)", [
        "RQ1 (Code Smells): How do LLMs compare to humans in eliminating static code smells across categories?",
        "RQ2 (Structural Quality): What changes occur in Cyclomatic Complexity (CCN) and size (NLOC)?",
        "RQ3 (Validity & Correctness): What share of outputs pass syntax parsing and AST refactoring verification?",
        "RQ4 (Prompts & Effort): How do prompt strategies (P1–P3) and runtime compare against human effort?"
    ], accent=BLUE)
    s3.card(6.83, 1.5, 5.85, 5.2, "Dual Track Execution Protocol", [
        "Datasets: 90 Java files (LLM4Refactoring) + 50 Python tasks (refactor-benchmark)",
        "Java Human Track: 90 developer ground-truth commits (after.java)",
        "Python Human Track: 15 manually refactored tasks with stopwatch timing",
        "LLM Track: 3 models × 3 prompts = 1,260 automated runs (810 Java + 450 Python)",
        "Deterministic Tools: PMD 7.30.0, Lizard, Pylint, ast.parse, Aider verify_refactor"
    ], accent=GREEN)
    slides.append(s3)

    # 4. Benchmarks & Code Smell Classification
    s4 = SlideBuilder(WHITE)
    s4.header(4, "Benchmarks & Code Smell Classification", "90 Java files (LLM4Refactoring) and 50 Python files (refactor-benchmark)")
    s4.table(0.65, 1.45, 7.8, 4.9,
             ["Java Refactoring Category", "Target Code Smell / Issue", "Count"],
             [
                 ["Extract Class", "God Class / Large Class / Low Cohesion", "10"],
                 ["Extract Method", "Long Method / Code Duplication", "10"],
                 ["Extract Variable", "Complex / Duplicated Expression", "10"],
                 ["Inline Method / Variable", "Over-fragmented / Redundant Temp", "20"],
                 ["Rename (Attr/Method/Param/Var)", "Unclear / Inconsistent Identifiers", "40"],
             ], col_widths=[2.9, 3.9, 1.0], font_sz=12)
    s4.card(8.7, 1.45, 3.98, 4.9, "Python: 50 Tasks (<= 50 KB)", [
        "9 open-source repos: Django, Pandas, PyTorch, Scikit-Learn, Home Assistant",
        "Filtered <= 50 KB (excluded 1.12 MB outliers)",
        "Task: Extract non-self method to top-level function",
        "15-task subset manually refactored by author with stopwatch"
    ], accent=GREEN)
    slides.append(s4)

    # 5. Section 1 Divider
    s5 = SlideBuilder(NAVY)
    s5.textbox(12.1, 0.25, 0.85, 0.35, [("5", 13, True, SLATE, "r", 0)])
    s5.textbox(0.9, 2.2, 11.5, 3.2, [
        ("#1  ·  JAVA BENCHMARK (90 FILES)", 16, True, EMERALD, "l", 0),
        ("Java Refactoring Track", 42, True, WHITE, "l", 10),
        ("Evaluating 3 Models × 3 Prompts (810 LLM Runs) vs. 90 Developer Ground-Truth Commits", 18, False, BORDER, "l", 12),
    ])
    slides.append(s5)

    # 6. Java Setup & Prompts
    s6 = SlideBuilder(WHITE)
    s6.header(6, "Java Setup, Models & Exact Prompt Templates", "Grounded in Liu et al. (2024) progressive prompts + Chain-of-Thought")
    s6.card(0.65, 1.5, 5.85, 5.2, "Models & Evaluation Tools", [
        "Gemini-3.1-Flash-Lite (Cloud REST API, temp 0.2)",
        "Gemini-3.5-Flash-Lite (Cloud REST API, temp 0.2)",
        "StarCoder2-3B (Local Ollama, 1.7 GB; replaced 15B which timed out on 72/90 Java files)",
        "PMD 7.30.0: design.xml + bestpractices.xml smells & AST parse check",
        "Lizard: Cyclomatic Complexity (CCN) & NLOC"
    ], accent=BLUE)
    s6.card(6.83, 1.5, 5.85, 5.2, "Exact Prompt Templates (P1–P3)", [
        "P1_General (No Hint): 'Review the following Java code to identify any potential refactoring opportunities... return ONLY the complete refactored Java code.'",
        "P2_Guided (Category Hint): 'Refactor the following Java code using the {category} refactoring technique while keeping exact behavior.'",
        "P3_CoT (Chain-of-Thought): 'First, briefly list step-by-step the code smells you see. Then, return the complete refactored Java code.'"
    ], accent=GREEN)
    slides.append(s6)

    # 7. Java Charts
    s7 = SlideBuilder(WHITE)
    s7.header(7, "Java Results: Validity & Smell Reduction", "PMD 7.30.0 evaluation across 90 Java files (smell averages on valid Java only)")
    s7.bar_chart(0.65, 1.45, 5.85, 4.15, "Valid Parseable Java Rate (%)", [
        ("Human\n(Ground Truth)", 90, GREEN),
        ("Gem-3.1\nP3_CoT", 98, BLUE),
        ("Gem-3.5\nP3_CoT", 88, "3B82F6"),
        ("SC2-3B\n(Best: P2)", 24, RED),
    ], max_val=105, suffix="%")
    s7.bar_chart(6.83, 1.45, 5.85, 4.15, "Avg PMD Smells Change (Negative = Better)", [
        ("Human", 0.32, SLATE),
        ("Gem-3.1\nP1", -0.82, "3B82F6"),
        ("Gem-3.1\nP3_CoT", -2.77, GREEN),
        ("Gem-3.5\nP3_CoT", 0.75, RED),
    ], max_val=3.2, suffix="", zero_mid=True)
    s7.kpis([
        ("98%", "Gemini-3.1 Valid Java", GREEN),
        ("-2.77", "Smells/File (P3_CoT)", GREEN),
        ("6.72s", "Fastest Avg (P2_Guided)", BLUE),
        ("17–24%", "StarCoder2-3B Valid Java", RED),
    ])
    slides.append(s7)

    # 8. Java Full Table
    s8 = SlideBuilder(WHITE)
    s8.header(8, "Java Full Results Table (Human vs. LLMs)", "Smells & Cyclomatic Complexity (CCN) measured strictly on valid parseable Java outputs")
    s8.table(0.65, 1.4, 12.03, 4.5,
             ["Model", "Prompt", "Completed", "Valid Java (PMD)", "Avg Smells (B -> A)", "Avg dCCN", "Avg Time"],
             [
                 ["Human (Ground Truth)", "Original Dev.", "90/90", "81/90 (90%)", "13.0 -> 13.4 (+0.32)", "—", "—"],
                 ["Gemini-3.1-Flash-Lite", "P1_General", "90/90", "88/90 (98%)", "14.1 -> 13.2 (-0.82)", "-1.20", "18.92s"],
                 ["Gemini-3.1-Flash-Lite", "P2_Guided", "90/90", "87/90 (97%)", "13.3 -> 13.8 (+0.55)", "+0.14", "6.72s"],
                 ["Gemini-3.1-Flash-Lite", "P3_CoT", "86/90", "84/86 (98%)", "14.2 -> 11.5 (-2.77)", "-6.40", "26.66s"],
                 ["Gemini-3.5-Flash-Lite", "P1_General", "89/90", "73/89 (82%)", "13.0 -> 12.9 (-0.04)", "-0.08", "17.63s"],
                 ["Gemini-3.5-Flash-Lite", "P2_Guided", "90/90", "77/90 (86%)", "12.5 -> 13.4 (+0.91)", "+0.52", "8.15s"],
                 ["Gemini-3.5-Flash-Lite", "P3_CoT", "90/90", "79/90 (88%)", "13.0 -> 13.7 (+0.75)", "+0.35", "14.18s"],
                 ["StarCoder2-3B (Local)", "P1 / P2 / P3", "85–88/90", "17%–24%", "~0.00 change", "-0.19 to -0.70", "~91.5s"],
             ], col_widths=[2.5, 1.45, 1.25, 1.9, 2.33, 1.35, 1.25], hl_row=3, font_sz=11)
    s8.banner(6.2, "Category Insight: Rename Method (-1.22 smells, -3.13 CCN) & Rename Variable (-1.32 smells) improved most; Extract Method added +2.16 PMD rules.", GREEN_BG, GREEN, NAVY)
    slides.append(s8)

    # 9. Section 2 Divider
    s9 = SlideBuilder(NAVY)
    s9.textbox(12.1, 0.25, 0.85, 0.35, [("9", 13, True, SLATE, "r", 0)])
    s9.textbox(0.9, 2.2, 11.5, 3.2, [
        ("#2  ·  PYTHON BENCHMARK (50 TASKS + 15 HUMAN)", 16, True, EMERALD, "l", 0),
        ("Python Refactoring Track", 42, True, WHITE, "l", 10),
        ("Apples-to-Apples Timed Human Comparison (N=15) & Full LLM Benchmark (N=50)", 18, False, BORDER, "l", 12),
    ])
    slides.append(s9)

    # 10. Python Setup
    s10 = SlideBuilder(WHITE)
    s10.header(10, "Python Setup & AST Regression Verification", "Testing real-world repositories with strict AST structural & code-preservation checks")
    s10.card(0.65, 1.5, 5.85, 5.2, "Human Track (15 Timed Tasks)", [
        "Tasks 01_BaseConverter_convert through 15_NWSWeather_forecast",
        "Refactored manually by author without viewing LLM outputs",
        "Stopwatch recorded exact time: 360s to 1,200s (avg 648.0s / 10.8 mins)",
        "Evaluated against the exact same AST verification test suite"
    ], accent=GREEN)
    s10.card(6.83, 1.5, 5.85, 5.2, "Automated Python Verification", [
        "ast.parse(): Verifies 100% valid Python syntax",
        "Aider verify_refactor: Confirms target method moved to top-level, removed from class, and retains >= 70% AST nodes",
        "Pylint: Counts Python code smells (import-error disabled for standalone files)",
        "Lizard: Cyclomatic Complexity (CCN) & NLOC"
    ], accent=BLUE)
    slides.append(s10)

    # 11. Python 15-Task Charts
    s11 = SlideBuilder(WHITE)
    s11.header(11, "Python Results: Same 15 Tasks (Human vs. LLMs)", "Direct comparison on accuracy and execution time across identical tasks")
    s11.bar_chart(0.65, 1.45, 5.85, 4.15, "AST Refactoring Pass Rate (%)", [
        ("Human\n(Manual)", 100, GREEN),
        ("Gem-3.5\nP2_Guided", 80, BLUE),
        ("Gem-3.1\nP3_CoT", 73, "3B82F6"),
        ("SC2-3B\nP3_CoT", 7, RED),
    ], max_val=105, suffix="%")
    s11.bar_chart(6.83, 1.45, 5.85, 4.15, "Average Time per File (Seconds)", [
        ("Human\n(Manual)", 648.0, SLATE),
        ("Gem-3.1\nP3_CoT", 6.17, GREEN),
        ("Gem-3.5\nP2_Guided", 6.33, BLUE),
        ("SC2-3B\nP3_CoT", 51.17, RED),
    ], max_val=700, suffix="s")
    s11.kpis([
        ("100%", "Human Refactor Accuracy", GREEN),
        (">100x", "Cloud LLM Speedup", BLUE),
        ("0%", "P1_General Target Pass", RED),
        ("88%", "Best 50-Task (Gem-3.1 P3)", GREEN),
    ])
    slides.append(s11)

    # 12. Python Full 50-Task Table
    s12 = SlideBuilder(WHITE)
    s12.header(12, "Full 50-Task Python Benchmark (450 Runs)", "Prompt specificity drives target refactoring accuracy from 0% to 88%")
    s12.table(0.65, 1.4, 12.03, 4.4,
              ["Model", "Prompt", "Completed", "Valid Python (ast)", "Passed Refactor Test", "Avg Pylint (B -> A)", "Avg Time"],
              [
                  ["Gemini-3.1-Flash-Lite", "P1_General", "50/50", "50/50 (100%)", "0/50 (0%)", "48.0 -> 45.4 (-2.54)", "8.50s"],
                  ["Gemini-3.1-Flash-Lite", "P2_Guided", "50/50", "50/50 (100%)", "41/50 (82%)", "48.0 -> 48.9 (+0.90)", "10.77s"],
                  ["Gemini-3.1-Flash-Lite", "P3_CoT", "50/50", "50/50 (100%)", "44/50 (88%)", "48.0 -> 48.2 (+0.20)", "9.93s"],
                  ["Gemini-3.5-Flash-Lite", "P1_General", "50/50", "48/50 (96%)", "0/50 (0%)", "49.1 -> 46.9 (-2.15)", "14.44s"],
                  ["Gemini-3.5-Flash-Lite", "P2_Guided", "50/50", "50/50 (100%)", "42/50 (84%)", "48.0 -> 48.9 (+0.90)", "10.76s"],
                  ["Gemini-3.5-Flash-Lite", "P3_CoT", "50/50", "48/50 (96%)", "39/50 (78%)", "49.1 -> 48.6 (-0.50)", "11.77s"],
                  ["StarCoder2-3B (Local)", "P1 / P2 / P3", "49–50/50", "20%–34%", "0%–2%", "+14.0 to +300.7", "~57.2s"],
              ], col_widths=[2.45, 1.4, 1.25, 1.85, 1.9, 2.08, 1.1], hl_row=2, font_sz=11)
    s12.banner(6.15, "Key Finding: P1_General cleaned generic Pylint smells (-2.54), but scored 0% on the target refactoring without explicit task guidance.")
    slides.append(s12)

    # 13. Summary Answering RQs
    s13 = SlideBuilder(WHITE)
    s13.header(13, "Summary: Answering Research Questions (RQ1–RQ4)", "Direct Human vs. LLM verdict across all 1,260 LLM runs and 105 Human files")
    s13.table(0.65, 1.55, 12.03, 4.1,
              ["Research Question", "Java Finding (90 Files)", "Python Finding (50 / 15 Tasks)", "Winner"],
              [
                  ["RQ1: Code Smells", "Gem-3.1 P3_CoT: -2.77 vs. Human +0.32", "P1_General: -2.54 Pylint; SC2-3B broke lint", "CoT Cloud LLM"],
                  ["RQ2: Complexity (CCN)", "Gem-3.1 P3_CoT: -6.40 CCN (Rename -3.13)", "Neutral on valid target extractions (+0.06)", "CoT Cloud LLM"],
                  ["RQ3: Validity & Accuracy", "Gem-3.1: 98% valid vs. Human 90%, SC2 17–24%", "Human: 100% (15/15) vs. Gem 73–80%, SC2 7%", "Human (Accuracy)"],
                  ["RQ4: Prompts & Effort", "P3_CoT best; Gem 6.7–26.7s vs. SC2 ~91s", "P3_CoT 88% (P1 0%); Gem ~6.2s vs. Human 648s", "Cloud LLM (Speed)"],
              ], col_widths=[2.45, 3.85, 3.88, 1.85], font_sz=11.5)
    s13.banner(6.05, "Overall Comparative Verdict: Neither strictly wins everything — Humans lead in correctness & exact task adherence, while CoT Cloud LLMs lead in speed (>100x) and broad static smell cleanup.", GREEN_BG, GREEN, NAVY)
    slides.append(s13)

    # 14. Threats to Validity & Conclusion
    s14 = SlideBuilder(WHITE)
    s14.header(14, "Threats to Validity, Conclusion & Future Work", "Honest scope boundaries and practical takeaways")
    s14.card(0.65, 1.5, 5.85, 5.2, "Threats to Validity", [
        "Construct: Static analyzers (PMD, Pylint, Lizard) and AST checks do not execute full host-repo unit test suites (standalone Java files lack Maven jars).",
        "Internal: 15 manual Python timings reflect a single developer; Pylint import-error disabled for uninstalled repo dependencies.",
        "External: Evaluated 90/180 Java and 50/89 Python tasks (<= 50 KB); StarCoder2-3B reflects small local hardware limits."
    ], accent=RED)
    s14.card(6.83, 1.5, 5.85, 5.2, "Conclusion & Future Work", [
        "Human Wins Accuracy: 100% Python correctness vs. 73–80% for top LLMs on identical tasks.",
        "Cloud LLMs Win Speed & Smells: >100x faster and -2.77 Java smells/file under P3_CoT.",
        "Small Local 3B Lags Both: 17%–34% valid syntax; 0%–2% Python pass rate.",
        "Future Work: Full Maven/JUnit test execution and larger 15B–34B instruction-tuned local models."
    ], accent=GREEN)
    slides.append(s14)

    # 15. References & Thank You
    s15 = SlideBuilder(WHITE)
    s15.header(15, "References", "Key literature and deterministic static-analysis tools")
    s15.textbox(0.65, 1.45, 12.03, 3.8, [
        ("[1] W. F. Opdyke, 'Refactoring Object-Oriented Frameworks,' Ph.D. dissertation, UIUC, 1992.", 12.5, False, MUTED, "l", 0),
        ("[2] M. Fowler, Refactoring: Improving the Design of Existing Code, Addison-Wesley, 2018.", 12.5, False, MUTED, "l", 4),
        ("[3] B. Liu et al., 'An Empirical Study on the Potential of LLMs in Automated Software Refactoring,' ASE, 2024.", 12.5, False, MUTED, "l", 4),
        ("[4] R. Cordeiro, S. Noei, and Y. Zou, 'An Empirical Study on the Code Refactoring Capability of LLMs,' arXiv:2411.02320, 2024.", 12.5, False, MUTED, "l", 4),
        ("[5] P. Gauthier, 'Aider Refactoring Benchmark,' GitHub, 2024.", 12.5, False, MUTED, "l", 4),
        ("[6] J. Wei et al., 'Chain-of-Thought Prompting Elicits Reasoning in Large Language Models,' NeurIPS, 2022.", 12.5, False, MUTED, "l", 4),
        ("[7] PMD Static Code Analyzer v7.30.0 (pmd.github.io); Lizard Complexity Analyzer; Pylint.", 12.5, False, MUTED, "l", 4),
    ])
    s15.rect(0.65, 5.45, 12.03, 1.45, fill=SURFACE, border=BORDER, border_pt=1.2, rounded=True)
    s15.textbox(0.65, 5.5, 12.03, 1.35, [
        ("Thank You", 28, True, TEXT, "c", 0),
        ("Questions?", 18, True, BLUE, "c", 4),
    ], valign="ctr")
    slides.append(s15)

    return slides


def write_pptx(slides):
    n = len(slides)
    content_types = [
        '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>',
        '<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">',
        '<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>',
        '<Default Extension="xml" ContentType="application/xml"/>',
        '<Override PartName="/ppt/presentation.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.presentation.main+xml"/>',
        '<Override PartName="/ppt/slideMasters/slideMaster1.xml" ContentType="application/vnd.openxmlformats-officedocument.slideMaster+xml"/>',
        '<Override PartName="/ppt/slideLayouts/slideLayout1.xml" ContentType="application/vnd.openxmlformats-officedocument.slideLayout+xml"/>',
        '<Override PartName="/ppt/theme/theme1.xml" ContentType="application/vnd.openxmlformats-officedocument.theme+xml"/>',
    ]
    for i in range(1, n + 1):
        content_types.append(f'<Override PartName="/ppt/slides/slide{i}.xml" ContentType="application/vnd.openxmlformats-officedocument.slide+xml"/>')
    content_types.append("</Types>")

    root_rels = '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="ppt/presentation.xml"/>
</Relationships>'''

    sld_ids = "".join(f'<p:sldId id="{255+i}" r:id="rId{i+1}"/>' for i in range(1, n + 1))
    pres_xml = f'''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<p:presentation xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main"
                xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"
                xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
  <p:sldMasterIdLst><p:sldMasterId id="2147483648" r:id="rId1"/></p:sldMasterIdLst>
  <p:sldIdLst>{sld_ids}</p:sldIdLst>
  <p:sldSz cx="{SW}" cy="{SH}"/>
  <p:notesSz cx="{SH}" cy="{SW}"/>
</p:presentation>'''

    pres_rels = [
        '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>',
        '<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">',
        '<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideMaster" Target="slideMasters/slideMaster1.xml"/>',
    ]
    for i in range(1, n + 1):
        pres_rels.append(f'<Relationship Id="rId{i+1}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slide" Target="slides/slide{i}.xml"/>')
    pres_rels.append("</Relationships>")

    master_xml = '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<p:sldMaster xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main"
             xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"
             xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
  <p:cSld><p:spTree><p:nvGrpSpPr><p:cNvPr id="1" name=""/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr><p:grpSpPr/></p:spTree></p:cSld>
  <p:clrMap bg1="lt1" tx1="dk1" bg2="lt2" tx2="dk2" accent1="accent1" accent2="accent2" accent3="accent3" accent4="accent4" accent5="accent5" accent6="accent6" hlink="hlink" folHlink="folHlink"/>
  <p:sldLayoutIdLst><p:sldLayoutId id="2147483649" r:id="rId1"/></p:sldLayoutIdLst>
</p:sldMaster>'''

    master_rels = '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideLayout" Target="../slideLayouts/slideLayout1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/theme" Target="../theme/theme1.xml"/>
</Relationships>'''

    layout_xml = '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<p:sldLayout xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main"
             xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"
             xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main" type="blank">
  <p:cSld name="Blank"><p:spTree><p:nvGrpSpPr><p:cNvPr id="1" name=""/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr><p:grpSpPr/></p:spTree></p:cSld>
</p:sldLayout>'''

    layout_rels = '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideMaster" Target="../slideMasters/slideMaster1.xml"/>
</Relationships>'''

    theme_xml = '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<a:theme xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" name="Modern">
  <a:themeElements>
    <a:clrScheme name="Modern">
      <a:dk1><a:srgbClr val="0F172A"/></a:dk1><a:lt1><a:srgbClr val="FFFFFF"/></a:lt1>
      <a:dk2><a:srgbClr val="1E293B"/></a:dk2><a:lt2><a:srgbClr val="F8FAFC"/></a:lt2>
      <a:accent1><a:srgbClr val="2563EB"/></a:accent1><a:accent2><a:srgbClr val="059669"/></a:accent2>
      <a:accent3><a:srgbClr val="DC2626"/></a:accent3><a:accent4><a:srgbClr val="64748B"/></a:accent4>
      <a:accent5><a:srgbClr val="3B82F6"/></a:accent5><a:accent6><a:srgbClr val="34D399"/></a:accent6>
      <a:hlink><a:srgbClr val="2563EB"/></a:hlink><a:folHlink><a:srgbClr val="475569"/></a:folHlink>
    </a:clrScheme>
    <a:fontScheme name="Modern">
      <a:majorFont><a:latin typeface="Calibri"/><a:ea typeface=""/><a:cs typeface=""/></a:majorFont>
      <a:minorFont><a:latin typeface="Calibri"/><a:ea typeface=""/><a:cs typeface=""/></a:minorFont>
    </a:fontScheme>
    <a:fmtScheme name="Modern"><a:fillStyleLst><a:solidFill><a:schemeClr val="phClr"/></a:solidFill></a:fillStyleLst><a:lnStyleLst><a:ln w="9525"><a:solidFill><a:schemeClr val="phClr"/></a:solidFill></a:ln></a:lnStyleLst><a:effectStyleLst><a:effectStyle><a:effectLst/></a:effectStyle></a:effectStyleLst><a:bgFillStyleLst><a:solidFill><a:schemeClr val="phClr"/></a:solidFill></a:bgFillStyleLst></a:fmtScheme>
  </a:themeElements>
</a:theme>'''

    slide_rels = '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideLayout" Target="../slideLayouts/slideLayout1.xml"/>
</Relationships>'''

    with zipfile.ZipFile(OUT_PPTX, "w", zipfile.ZIP_DEFLATED) as z:
        z.writestr("[Content_Types].xml", "\n".join(content_types))
        z.writestr("_rels/.rels", root_rels)
        z.writestr("ppt/presentation.xml", pres_xml)
        z.writestr("ppt/_rels/presentation.xml.rels", "\n".join(pres_rels))
        z.writestr("ppt/slideMasters/slideMaster1.xml", master_xml)
        z.writestr("ppt/slideMasters/_rels/slideMaster1.xml.rels", master_rels)
        z.writestr("ppt/slideLayouts/slideLayout1.xml", layout_xml)
        z.writestr("ppt/slideLayouts/_rels/slideLayout1.xml.rels", layout_rels)
        z.writestr("ppt/theme/theme1.xml", theme_xml)
        for i, sl in enumerate(slides, 1):
            z.writestr(f"ppt/slides/slide{i}.xml", sl.to_xml())
            z.writestr(f"ppt/slides/_rels/slide{i}.xml.rels", slide_rels)

    print("Successfully built:", OUT_PPTX, "| Size:", OUT_PPTX.stat().st_size, "bytes")


if __name__ == "__main__":
    write_pptx(build_slides())
