# -*- coding: utf-8 -*-
"""按附件2/附件3模板格式，将 reports/ 下5份 Markdown 报告生成为 Word 文档，输出到 报告/ 文件夹。"""
import re
from pathlib import Path

from docx import Document
from docx.shared import Pt, Mm, Cm, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_LINE_SPACING
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml.ns import qn
from docx.oxml import OxmlElement

ROOT = Path(__file__).resolve().parent
REPORTS = ROOT / "reports"
OUT = ROOT / "报告"
OUT.mkdir(exist_ok=True)

SONG = "宋体"
HEI = "黑体"
CODE_FONT = "Consolas"


# ---------------- 基础样式工具 ----------------

def set_ea_font(obj_font_element_parent, ascii_font, ea_font):
    """在 style 或 run 的 rPr 上设置中英文字体。"""
    rPr = obj_font_element_parent.get_or_add_rPr()
    rFonts = rPr.find(qn("w:rFonts"))
    if rFonts is None:
        rFonts = OxmlElement("w:rFonts")
        rPr.append(rFonts)
    rFonts.set(qn("w:ascii"), ascii_font)
    rFonts.set(qn("w:hAnsi"), ascii_font)
    rFonts.set(qn("w:eastAsia"), ea_font)


def style_font(style, ascii_font, ea_font, size, bold=False, color=(0, 0, 0)):
    style.font.name = ascii_font
    style.font.size = Pt(size)
    style.font.bold = bold
    style.font.color.rgb = RGBColor(*color)
    set_ea_font(style.element, ascii_font, ea_font)


def run_font(run, ascii_font=SONG, ea_font=SONG, size=12, bold=False):
    run.font.name = ascii_font
    run.font.size = Pt(size)
    run.font.bold = bold
    run.font.color.rgb = RGBColor(0, 0, 0)
    set_ea_font(run._element, ascii_font, ea_font)


def shade_cell(cell, fill):
    tcPr = cell._tc.get_or_add_tcPr()
    shd = OxmlElement("w:shd")
    shd.set(qn("w:val"), "clear")
    shd.set(qn("w:fill"), fill)
    tcPr.append(shd)


def cell_text(cell, text, size=10.5, bold=False, align=None, font=SONG):
    cell.text = ""
    p = cell.paragraphs[0]
    p.paragraph_format.line_spacing = 1.15
    p.paragraph_format.space_after = Pt(2)
    p.paragraph_format.space_before = Pt(2)
    if align:
        p.alignment = align
    add_runs(p, text, size=size, bold_all=bold, base_font=font)


def add_runs(p, text, size=12, bold_all=False, base_font=SONG):
    """解析 **加粗** 与 `代码` 行内标记并写入 run。"""
    tokens = re.split(r"(\*\*[^*]+\*\*|`[^`]+`)", text)
    for tok in tokens:
        if not tok:
            continue
        if tok.startswith("**") and tok.endswith("**"):
            r = p.add_run(tok[2:-2])
            run_font(r, base_font, base_font, size, True)
        elif tok.startswith("`") and tok.endswith("`") and len(tok) > 2:
            r = p.add_run(tok[1:-1])
            run_font(r, CODE_FONT, SONG, max(size - 1.5, 8), bold_all)
        else:
            r = p.add_run(tok)
            run_font(r, base_font, base_font, size, bold_all)


def new_doc():
    doc = Document()
    sec = doc.sections[0]
    sec.page_width = Mm(210)
    sec.page_height = Mm(297)
    sec.top_margin = Cm(2.54)
    sec.bottom_margin = Cm(2.54)
    sec.left_margin = Cm(2.8)
    sec.right_margin = Cm(2.6)

    normal = doc.styles["Normal"]
    style_font(normal, SONG, SONG, 12)
    normal.paragraph_format.line_spacing = 1.5
    normal.paragraph_format.space_after = Pt(0)

    style_font(doc.styles["Heading 1"], HEI, HEI, 16, True)   # 三号
    style_font(doc.styles["Heading 2"], HEI, HEI, 14, True)   # 四号
    style_font(doc.styles["Heading 3"], HEI, HEI, 13, True)   # 小三
    style_font(doc.styles["Heading 4"], HEI, HEI, 12, True)   # 小四
    return doc


def add_page_number_footer(doc):
    footer = doc.sections[0].footer
    p = footer.paragraphs[0]
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    fld_begin = OxmlElement("w:fldChar"); fld_begin.set(qn("w:fldCharType"), "begin")
    instr = OxmlElement("w:instrText"); instr.set(qn("xml:space"), "preserve"); instr.text = "PAGE"
    fld_end = OxmlElement("w:fldChar"); fld_end.set(qn("w:fldCharType"), "end")
    r1 = OxmlElement("w:r"); r1.append(fld_begin)
    r2 = OxmlElement("w:r"); r2.append(instr)
    r3 = OxmlElement("w:r"); r3.append(fld_end)
    for r in (r1, r2, r3):
        p._p.append(r)
    for r in p.runs:
        run_font(r, SONG, SONG, 9)


def center_line(doc, text, size, bold=False, font=HEI, space_before=0, space_after=6):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_before = Pt(space_before)
    p.paragraph_format.space_after = Pt(space_after)
    p.paragraph_format.line_spacing = 1.5
    r = p.add_run(text)
    run_font(r, font, font, size, bold)
    return p


def cover_table(doc, rows):
    tbl = doc.add_table(rows=len(rows), cols=2)
    tbl.style = "Table Grid"
    tbl.alignment = WD_TABLE_ALIGNMENT.CENTER
    tbl.columns[0].width = Cm(3.2)
    tbl.columns[1].width = Cm(10.5)
    for i, (k, v) in enumerate(rows):
        tbl.rows[i].height = Cm(1.0)
        c0, c1 = tbl.rows[i].cells
        c0.width = Cm(3.2)
        c1.width = Cm(10.5)
        cell_text(c0, k, size=12, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER)
        cell_text(c1, v, size=12)
    return tbl


def add_toc(doc):
    center_line(doc, "目　　录", 16, True, HEI, space_after=12)
    p = doc.add_paragraph()
    fld_begin = OxmlElement("w:fldChar"); fld_begin.set(qn("w:fldCharType"), "begin")
    instr = OxmlElement("w:instrText"); instr.set(qn("xml:space"), "preserve")
    instr.text = r'TOC \o "1-3" \h \z \u'
    fld_sep = OxmlElement("w:fldChar"); fld_sep.set(qn("w:fldCharType"), "separate")
    r1 = OxmlElement("w:r"); r1.append(fld_begin)
    r2 = OxmlElement("w:r"); r2.append(instr)
    r3 = OxmlElement("w:r"); r3.append(fld_sep)
    for r in (r1, r2, r3):
        p._p.append(r)
    hint = p.add_run("（目录内容：在 Word 中右键此处选择“更新域”后自动生成）")
    run_font(hint, SONG, SONG, 10.5)
    r4 = OxmlElement("w:r")
    fld_end = OxmlElement("w:fldChar"); fld_end.set(qn("w:fldCharType"), "end")
    r4.append(fld_end)
    p._p.append(r4)


# ---------------- 评分表 ----------------

TEAM_COLLAB_STD = [
    "A、在整个项目实施过程中，积极参与团队讨论，服从团队的整体安排，能充分发表自己的意见，能很好地接受团队其它成员的想法和意见。",
    "B、在整个项目实施过程中，主动参与团队讨论，服从团队的整体安排，能充分发表自己的意见，能接受团队其它成员的想法和意见。",
    "C、在整个项目实施过程中，能参与团队讨论，服从团队的整体安排，能发表自己的意见，能接受团队其它成员的想法和意见。",
    "D、在整个项目实施过程中，基本能参与团队讨论，能服从团队的整体安排并发表自己的意见，基本能接受团队其它成员的想法和意见。",
    "E、不参与团队讨论，不能按照团队整体安排进行分析和设计。",
]
TEAM_ENG_STD = [
    "A、团队报告规范，分工明确，时间进度安排合理，成本效益分析合理，版本控制合理，整个系统分析清楚，架构设计完善，严格按照软件工程规范书写，阐述清楚。",
    "B、团队报告规范，分工明确，时间进度安排较合理，成本效益分析较合理，版本控制合理，整个系统分析清楚，架构设计较好，按照软件工程规范书写，阐述较清楚。",
    "C、团队报告较规范，分工较为明确，时间进度安排基本合理，能完成成本效益分析，能实现整个系统分析，有架构设计，基本能按照软件工程规范书写。",
    "D、团队报告较规范，有分工，有时间进度安排，有成本效益分析，有整个系统分析，有架构设计，基本能按照软件工程规范书写。",
    "E、报告不规范或存在30%以上条目书写不完全符合要求，或抄袭、复制别人文档。",
]
PERSONAL_DEFENSE = [
    ("方案设计及实现60%", [
        "A、需求分析充分，系统逻辑模型合理，架构设计合理，数据模型设计合理，实现功能完善，系统运行正确，人机接口界面友好。",
        "B、需求分析充分，系统逻辑模型合理，架构设计合理，数据模型设计合理，实现功能较为完善，系统运行较正确，人机接口界面友好。",
        "C、能实现需求分析，能构建系统逻辑模型和设计架构，数据模型设计较合理，能实现分工的功能，系统运行基本正确，有基本的人机接口界面。",
        "D、有需求分析，能构建基本的系统逻辑模型，能设计架构，数据模型设计基本合理，能完成基本数据的增、删、改、查功能；系统能运行。",
        "E、未完成需求分析，未建立系统逻辑模型，未进行架构设计，数据模型设计不合理，没有实现分工的功能。整个设计抄袭。",
    ]),
    ("团队协作（20%）", [
        "A、独立完成了分工任务的需求分析、架构设计和实现，分析设计完善，并能有机的集成到整个系统；个人工作量饱满，个人设计能很好地与其它功能协作工作。",
        "B、独立完成了分工任务的需求分析、架构设计和实现，分析设计合理，并能有机的集成到整个系统；个人工作量较饱满，个人设计能很好地与其它功能协作工作。",
        "C、独立完成了分工任务的需求分析、架构设计和实现，分析设计完善，并能有机的集成到整个系统；个人工作量适中，个人设计能与其它功能协作工作。",
        "D、能独立完成分工任务的需求分析、架构设计和实现，在协助下能集成到整个系统；个人工作量偏少，个人设计基本能与其它功能协作工作。",
        "E、未完成分工任务的需求分析、架构设计和实现或抄袭。",
    ]),
    ("领域知识理解及新技术应用20%", [
        "A、对公路桥梁养护信息内容理解透彻，自主学习能力强，能使用GIS及相关新技术实现系统。",
        "B、对公路桥梁养护信息内容理解较好，自主学习能力较强，能使用GIS及相关新技术实现系统。",
        "C、对公路桥梁养护信息内容理解较好，有自主学习能力，能使用GIS及相关新技术完成个人任务。",
        "D、能理解公路桥梁养护信息内容，能较为熟练地使用相关技术完成个人任务。",
        "E、基本不理解个人设计内容，对相关开发技术不熟悉，无法完成个人任务。",
    ]),
]
PERSONAL_REPORT_STD = [
    "A、个人设计文档内容详细、功能模块设计合理，测试详细，格式规范。",
    "B、个人设计文档内容较为详细、功能模块设计较为合理，测试较为详细，格式规范。",
    "C、个人设计文档内容较为详细、功能模块设计基本合理，能实现个人功能模块的测试，格式较规范。",
    "D、个人设计文档内容较为详细、功能模块设计基本合理，但存在30%以内条目书写不完全符合要求。有个人功能模块的测试，格式基本规范。",
    "E、报告不规范或存在30%以上条目书写不完全符合要求，或抄袭、复制别人程序与文档。",
]

MEMBERS = ["张子健", "郑晟", "曹城钧", "谭容昊"]


def vmerge(cells):
    top = cells[0]
    for c in cells[1:]:
        top = top.merge(c)
    return top


def team_score_tables(doc, members):
    center_line(doc, "团队报告评分标准", 14, True, HEI, space_before=6, space_after=6)
    p = doc.add_paragraph()
    add_runs(p, "注：评阅报告时在相应等级画“√”，分数换算为A\\B\\C\\D\\E等级分别计为95、85、75、65、30分", size=10.5)

    # 表1：团队协作（40%）——成员互评
    n = 5 + 2
    tbl = doc.add_table(rows=n, cols=3 + len(members))
    tbl.style = "Table Grid"
    tbl.alignment = WD_TABLE_ALIGNMENT.CENTER
    widths = [Cm(1.6), Cm(3.4), Cm(7.2)] + [Cm(1.15)] * len(members)
    for row in tbl.rows:
        for j, c in enumerate(row.cells):
            c.width = widths[j]
    c_proj = vmerge([tbl.rows[i].cells[0] for i in range(n)])
    cell_text(c_proj, "团队\n报告", size=10.5, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER)
    c_sub = vmerge([tbl.rows[i].cells[1] for i in range(n)])
    cell_text(c_sub, "团队协作（40%）\n【本部分由团队评分】", size=10.5, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER)
    for i, std in enumerate(TEAM_COLLAB_STD):
        cell_text(tbl.rows[i].cells[2], std, size=9)
    cell_text(tbl.rows[5].cells[2], "姓名", size=10.5, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER)
    cell_text(tbl.rows[6].cells[2], "等级", size=10.5, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER)
    for j, m in enumerate(members):
        cell_text(tbl.rows[5].cells[3 + j], m, size=10.5, align=WD_ALIGN_PARAGRAPH.CENTER)
        cell_text(tbl.rows[0].cells[3 + j], "", size=10.5)
    doc.add_paragraph()

    # 表2：工程意识和效益意识（60%）——教师评分
    tbl2 = doc.add_table(rows=5 + 1, cols=5)
    tbl2.style = "Table Grid"
    tbl2.alignment = WD_TABLE_ALIGNMENT.CENTER
    w2 = [Cm(1.6), Cm(3.6), Cm(8.6), Cm(1.2), Cm(1.2)]
    for row in tbl2.rows:
        for j, c in enumerate(row.cells):
            c.width = w2[j]
    c_proj2 = vmerge([tbl2.rows[i].cells[0] for i in range(6)])
    cell_text(c_proj2, "团队\n报告", size=10.5, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER)
    c_sub2 = vmerge([tbl2.rows[i].cells[1] for i in range(5)])
    cell_text(c_sub2, "工程意识和效益意识（60%）\n【本部分由教师评分】", size=10.5, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER)
    for i, std in enumerate(TEAM_ENG_STD):
        cell_text(tbl2.rows[i].cells[2], std, size=9)
        cell_text(tbl2.rows[i].cells[3], "", size=10.5)
        cell_text(tbl2.rows[i].cells[4], "", size=10.5)
    last = tbl2.rows[5]
    m = last.cells[1].merge(last.cells[2])
    cell_text(m, "教师签字：", size=10.5, bold=True)
    cell_text(last.cells[3], "得分", size=10.5, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER)
    cell_text(last.cells[4], "", size=10.5)


def personal_score_tables(doc):
    center_line(doc, "《程序设计综合实践II》答辩评分标准", 14, True, HEI, space_before=6, space_after=6)
    center_line(doc, "成员设计报告评分标准", 12, True, HEI, space_after=4)
    p = doc.add_paragraph()
    add_runs(p, "注：1）答辩和成员设计报告质量分别按百分制打分；2）综合成绩=团队设计报告*0.2 + 成员设计报告*0.3+项目答辩*0.5；3）评阅报告时在相应等级画“√”，分数换算为A\\B\\C\\D\\E等级分别计为95、85、75、65、30分", size=10.5)

    # 答辩评分表
    total_rows = 1 + sum(len(stds) for _, stds in PERSONAL_DEFENSE) + 1
    tbl = doc.add_table(rows=total_rows, cols=5)
    tbl.style = "Table Grid"
    tbl.alignment = WD_TABLE_ALIGNMENT.CENTER
    w = [Cm(1.4), Cm(3.6), Cm(8.8), Cm(1.2), Cm(1.2)]
    for row in tbl.rows:
        for j, c in enumerate(row.cells):
            c.width = w[j]
    hdr = tbl.rows[0]
    cell_text(hdr.cells[0], "项目", size=10.5, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER)
    cell_text(hdr.cells[1], "子项目", size=10.5, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER)
    cell_text(hdr.cells[2], "评分标准与等级", size=10.5, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER)
    cell_text(hdr.cells[3], "等级", size=10.5, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER)
    cell_text(hdr.cells[4], "得分", size=10.5, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER)
    ri = 1
    defense_cells = []
    for sub, stds in PERSONAL_DEFENSE:
        start = ri
        for std in stds:
            cell_text(tbl.rows[ri].cells[2], std, size=9)
            ri += 1
        c = vmerge([tbl.rows[k].cells[1] for k in range(start, ri)])
        cell_text(c, sub, size=10.5, align=WD_ALIGN_PARAGRAPH.CENTER)
        defense_cells.extend(range(start, ri))
    c_proj = vmerge([tbl.rows[k].cells[0] for k in defense_cells])
    cell_text(c_proj, "答\n辩", size=10.5, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER)
    s_col = vmerge([tbl.rows[k].cells[4] for k in defense_cells])
    cell_text(s_col, "", size=10.5)
    last = tbl.rows[total_rows - 1]
    m = last.cells[0].merge(last.cells[1]).merge(last.cells[2])
    cell_text(m, "教师签字：", size=10.5, bold=True)
    cell_text(last.cells[3], "得分", size=10.5, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER)
    cell_text(last.cells[4], "", size=10.5)
    doc.add_paragraph()

    # 成员设计报告评分表
    tbl2 = doc.add_table(rows=5 + 1, cols=5)
    tbl2.style = "Table Grid"
    tbl2.alignment = WD_TABLE_ALIGNMENT.CENTER
    w2 = [Cm(2.2), Cm(1.4), Cm(9.2), Cm(1.2), Cm(1.2)]
    for row in tbl2.rows:
        for j, c in enumerate(row.cells):
            c.width = w2[j]
    c_proj2 = vmerge([tbl2.rows[i].cells[0] for i in range(5)])
    cell_text(c_proj2, "个人\n设计\n报告", size=10.5, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER)
    c_score = vmerge([tbl2.rows[i].cells[1] for i in range(5)])
    cell_text(c_score, "100", size=10.5, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER)
    for i, std in enumerate(PERSONAL_REPORT_STD):
        cell_text(tbl2.rows[i].cells[2], std, size=9)
        cell_text(tbl2.rows[i].cells[3], "", size=10.5)
        cell_text(tbl2.rows[i].cells[4], "", size=10.5)
    last2 = tbl2.rows[5]
    m2 = last2.cells[0].merge(last2.cells[1]).merge(last2.cells[2])
    cell_text(m2, "教师签字：", size=10.5, bold=True)
    cell_text(last2.cells[3], "得分", size=10.5, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER)
    cell_text(last2.cells[4], "", size=10.5)


# ---------------- Markdown 解析 ----------------

def md_content_lines(path, start_pattern):
    lines = path.read_text(encoding="utf-8").splitlines()
    rx = re.compile(r"^#{1,6}\s*" + start_pattern)
    for idx, line in enumerate(lines):
        if rx.match(line.strip()):
            return lines[idx:]
    return lines


def emit_code_block(doc, code_lines):
    for cl in code_lines:
        p = doc.add_paragraph()
        p.paragraph_format.line_spacing = 1.0
        p.paragraph_format.space_after = Pt(0)
        p.paragraph_format.space_before = Pt(0)
        p.paragraph_format.left_indent = Cm(0.6)
        r = p.add_run(cl if cl else " ")
        run_font(r, CODE_FONT, SONG, 9)
    # 代码块后留一点间距
    sp = doc.add_paragraph()
    sp.paragraph_format.space_after = Pt(2)
    sp.paragraph_format.line_spacing = 1.0
    r = sp.add_run(" ")
    run_font(r, SONG, SONG, 6)


def emit_table(doc, rows):
    # 首行单元格全空的 Markdown 表按"无表头表"处理（用于测试章四行两列表格）
    has_header = any(str(c).strip() for c in rows[0])
    if not has_header:
        rows = rows[1:]
    ncol = max(len(r) for r in rows)
    tbl = doc.add_table(rows=len(rows), cols=ncol)
    tbl.style = "Table Grid"
    tbl.alignment = WD_TABLE_ALIGNMENT.CENTER
    for i, row in enumerate(rows):
        for j in range(ncol):
            text = row[j] if j < len(row) else ""
            cell = tbl.rows[i].cells[j]
            cell_text(cell, text.strip(), size=10.5, bold=(i == 0 and has_header))
            if i == 0 and has_header:
                shade_cell(cell, "E7E6E6")
    sp = doc.add_paragraph()
    sp.paragraph_format.space_after = Pt(4)
    r = sp.add_run(" ")
    run_font(r, SONG, SONG, 6)


def md_to_docx(doc, md_lines, level_offset=0):
    i = 0
    n = len(md_lines)
    while i < n:
        line = md_lines[i]
        stripped = line.strip()

        if stripped.startswith("```"):
            code = []
            i += 1
            while i < n and not md_lines[i].strip().startswith("```"):
                code.append(md_lines[i])
                i += 1
            i += 1
            emit_code_block(doc, code)
            continue

        if stripped.startswith("|") and i + 1 < n and re.match(r"^\|[\s:\-|]+\|?\s*$", md_lines[i + 1].strip()):
            rows = []
            while i < n and md_lines[i].strip().startswith("|"):
                if not re.match(r"^\|[\s:\-|]+\|?\s*$", md_lines[i].strip()):
                    cells = [c for c in md_lines[i].strip().strip("|").split("|")]
                    rows.append(cells)
                i += 1
            emit_table(doc, rows)
            continue

        m = re.match(r"^(#{1,6})\s+(.*)$", stripped)
        if m:
            level = len(m.group(1)) + level_offset
            level = max(1, min(level, 4))
            text = m.group(2).strip()
            if level == 1 and (text.startswith("第二部分") or text.startswith("附：")):
                doc.add_page_break()
            h = doc.add_heading("", level=level)
            add_runs(h, text, size={1: 16, 2: 14, 3: 13, 4: 12}[level], bold_all=True, base_font=HEI)
            i += 1
            continue

        if stripped in ("---", "***", "___"):
            i += 1
            continue

        if re.match(r"^[-*]\s+", stripped):
            text = re.sub(r"^[-*]\s+", "", stripped)
            p = doc.add_paragraph()
            p.paragraph_format.left_indent = Cm(0.75)
            p.paragraph_format.first_line_indent = Cm(-0.35)
            r = p.add_run("• ")
            run_font(r, SONG, SONG, 12)
            add_runs(p, text, size=12)
            i += 1
            continue

        if stripped == "":
            i += 1
            continue

        p = doc.add_paragraph()
        add_runs(p, stripped, size=12)
        i += 1


# ---------------- 组装文档 ----------------

def build_team():
    doc = new_doc()
    add_page_number_footer(doc)
    # 封面
    center_line(doc, "重庆交通大学信息科学与工程学院", 22, True, HEI, space_before=60, space_after=18)
    center_line(doc, "课程设计报告", 26, True, HEI, space_after=12)
    center_line(doc, "（团队设计报告）", 16, True, HEI, space_after=36)
    cover_table(doc, [
        ("题　　目", "公路桥梁初始检查信息系统设计与实现"),
        ("课程名称", "程序设计综合实践II"),
        ("专业班级", "计算机科学与技术24级　　班"),
        ("团队名称", "桥梁管理系统开发组"),
        ("组　　长", "张子健"),
        ("团队成员", "郑晟、曹城钧、谭容昊"),
        ("指导教师", "（待填写）"),
    ])
    center_line(doc, "2026 年 7 月", 14, False, SONG, space_before=48)
    doc.add_page_break()
    # 评分表
    team_score_tables(doc, MEMBERS)
    doc.add_page_break()
    # 目录
    add_toc(doc)
    doc.add_page_break()
    # 正文（跳过 md 自带封面与目录，从“第一部分 系统分析”开始）
    lines = md_content_lines(REPORTS / "团队报告.md", "第一部分 系统分析")
    md_to_docx(doc, lines, level_offset=0)
    doc.save(OUT / "团队报告.docx")


def build_person(md_name, out_name, member):
    doc = new_doc()
    add_page_number_footer(doc)
    center_line(doc, "重庆交通大学信息科学与工程学院", 22, True, HEI, space_before=60, space_after=18)
    center_line(doc, "课程设计报告", 26, True, HEI, space_after=12)
    center_line(doc, "（成员设计报告）", 16, True, HEI, space_after=36)
    cover_table(doc, [
        ("题　　目", "公路桥梁初始检查信息系统设计与实现"),
        ("课程名称", "程序设计综合实践II"),
        ("专业班级", "计算机科学与技术24级　　班"),
        ("团队名称", "桥梁管理系统开发组"),
        ("学　　号", "（待填写）"),
        ("姓　　名", member),
        ("指导教师", "（待填写）"),
    ])
    center_line(doc, "2026 年 7 月", 14, False, SONG, space_before=48)
    doc.add_page_break()
    personal_score_tables(doc)
    doc.add_page_break()
    add_toc(doc)
    doc.add_page_break()
    lines = md_content_lines(REPORTS / md_name, "第一章 功能设计列表")
    # 张子健报告章节用一级标题（#），其余三份用二级标题（##），统一提升为章=H1
    top_is_h2 = lines[0].strip().startswith("##")
    md_to_docx(doc, lines, level_offset=-1 if top_is_h2 else 0)
    doc.save(OUT / out_name)


if __name__ == "__main__":
    build_team()
    build_person("个人报告_张子健.md", "个人报告_张子健.docx", "张子健")
    build_person("个人报告_曹城钧.md", "个人报告_曹城钧.docx", "曹城钧")
    build_person("个人报告_谭容昊.md", "个人报告_谭容昊.docx", "谭容昊")
    build_person("个人报告_郑晟.md", "个人报告_郑晟.docx", "郑晟")
    print("done")
    for f in sorted(OUT.glob("*.docx")):
        print(f.name, f.stat().st_size)
