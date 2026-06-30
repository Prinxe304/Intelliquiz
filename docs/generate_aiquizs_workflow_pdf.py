from __future__ import annotations

import re
from dataclasses import dataclass
from pathlib import Path
from xml.sax.saxutils import escape as xml_escape

from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import cm
from reportlab.platypus import (
    ListFlowable,
    ListItem,
    Paragraph,
    Preformatted,
    SimpleDocTemplate,
    Spacer,
)


ROOT = Path(__file__).resolve().parents[1]
MD_SOURCE = ROOT / "docs" / "AIQuizs_Backend_Workflow.md"
OUT_PDF = ROOT / "docs" / "AIQuizs_Backend_Workflow.pdf"


INLINE_CODE_RE = re.compile(r"`([^`]+)`")
BOLD_RE = re.compile(r"\*\*([^*]+)\*\*")


def format_inline(text: str) -> str:
    """
    Convert a tiny subset of Markdown inline formatting into ReportLab Paragraph markup.

    - `code` -> <font face="Courier">code</font>
    - **bold** -> <b>bold</b>

    Everything else is XML-escaped to avoid breaking Paragraph markup.
    """
    parts: list[str] = []
    last = 0
    for match in INLINE_CODE_RE.finditer(text):
        if match.start() > last:
            parts.append(xml_escape(text[last : match.start()]))
        parts.append(f"<font face='Courier'>{xml_escape(match.group(1))}</font>")
        last = match.end()
    if last < len(text):
        parts.append(xml_escape(text[last:]))
    joined = "".join(parts)

    # Bold conversion (safe because we've already XML-escaped outside tags).
    def bold_repl(m: re.Match[str]) -> str:
        return f"<b>{xml_escape(m.group(1))}</b>"

    return BOLD_RE.sub(bold_repl, joined)


@dataclass
class Block:
    kind: str
    text: str


def parse_markdown(md: str) -> list[Block]:
    """
    Minimal block-level Markdown parser for this repo's docs.

    Supported:
    - Headings: #, ##, ###, ####
    - Unordered lists: "- item"
    - Ordered lists: "1. item"
    - Fenced code blocks: ``` ... ```
    - Horizontal rule: ---
    - Paragraphs (merged lines)
    """
    blocks: list[Block] = []

    in_code = False
    code_lines: list[str] = []

    paragraph_lines: list[str] = []

    list_kind: str | None = None  # "ul" or "ol"
    list_items: list[str] = []

    def flush_paragraph() -> None:
        nonlocal paragraph_lines
        if not paragraph_lines:
            return
        text = " ".join(line.strip() for line in paragraph_lines if line.strip())
        if text:
            blocks.append(Block("p", text))
        paragraph_lines = []

    def flush_list() -> None:
        nonlocal list_kind, list_items
        if list_kind and list_items:
            blocks.append(Block(list_kind, "\n".join(list_items)))
        list_kind = None
        list_items = []

    def flush_code() -> None:
        nonlocal code_lines
        if code_lines:
            blocks.append(Block("code", "\n".join(code_lines).rstrip("\n")))
        code_lines = []

    for raw_line in md.splitlines():
        line = raw_line.rstrip("\n")

        if line.strip().startswith("```"):
            if in_code:
                in_code = False
                flush_code()
            else:
                flush_paragraph()
                flush_list()
                in_code = True
            continue

        if in_code:
            code_lines.append(line)
            continue

        if line.strip() == "---":
            flush_paragraph()
            flush_list()
            blocks.append(Block("hr", ""))
            continue

        if not line.strip():
            flush_paragraph()
            flush_list()
            continue

        if line.startswith("#"):
            flush_paragraph()
            flush_list()
            level = len(line) - len(line.lstrip("#"))
            title = line[level:].strip()
            blocks.append(Block(f"h{level}", title))
            continue

        if re.match(r"^\s*-\s+", line):
            flush_paragraph()
            if list_kind not in (None, "ul"):
                flush_list()
            list_kind = "ul"
            item = re.sub(r"^\s*-\s+", "", line).strip()
            list_items.append(item)
            continue

        if re.match(r"^\s*\d+\.\s+", line):
            flush_paragraph()
            if list_kind not in (None, "ol"):
                flush_list()
            list_kind = "ol"
            item = re.sub(r"^\s*\d+\.\s+", "", line).strip()
            list_items.append(item)
            continue

        paragraph_lines.append(line)

    flush_paragraph()
    flush_list()
    if in_code:
        flush_code()

    return blocks


def list_flowable(items: list[str], style: ParagraphStyle, ordered: bool) -> ListFlowable:
    return ListFlowable(
        [ListItem(Paragraph(format_inline(item), style)) for item in items],
        bulletType=("1" if ordered else "bullet"),
        leftIndent=16,
    )


def main() -> None:
    styles = getSampleStyleSheet()
    title_style = ParagraphStyle(
        "DocTitle",
        parent=styles["Title"],
        fontName="Helvetica-Bold",
        fontSize=20,
        leading=24,
        spaceAfter=10,
    )
    h1_style = ParagraphStyle(
        "H1",
        parent=styles["Heading1"],
        fontName="Helvetica-Bold",
        spaceBefore=10,
        spaceAfter=6,
    )
    h2_style = ParagraphStyle(
        "H2",
        parent=styles["Heading2"],
        fontName="Helvetica-Bold",
        spaceBefore=8,
        spaceAfter=4,
    )
    h3_style = ParagraphStyle(
        "H3",
        parent=styles["Heading3"],
        fontName="Helvetica-Bold",
        spaceBefore=6,
        spaceAfter=3,
    )
    body_style = ParagraphStyle(
        "Body",
        parent=styles["BodyText"],
        leading=14,
        spaceAfter=6,
    )
    code_style = ParagraphStyle(
        "Code",
        parent=styles["BodyText"],
        fontName="Courier",
        fontSize=9.25,
        leading=11,
        spaceAfter=8,
    )

    OUT_PDF.parent.mkdir(parents=True, exist_ok=True)

    doc = SimpleDocTemplate(
        str(OUT_PDF),
        pagesize=A4,
        leftMargin=2 * cm,
        rightMargin=2 * cm,
        topMargin=2 * cm,
        bottomMargin=2 * cm,
        title="AIQuizs Backend — Workflow & Architecture",
    )

    md_text = MD_SOURCE.read_text(encoding="utf-8")
    blocks = parse_markdown(md_text)

    story: list[object] = []

    # Render blocks
    for block in blocks:
        if block.kind == "h1":
            story.append(Paragraph(format_inline(block.text), title_style))
        elif block.kind == "h2":
            story.append(Paragraph(format_inline(block.text), h1_style))
        elif block.kind == "h3":
            story.append(Paragraph(format_inline(block.text), h2_style))
        elif block.kind == "h4":
            story.append(Paragraph(format_inline(block.text), h3_style))
        elif block.kind == "p":
            story.append(Paragraph(format_inline(block.text), body_style))
        elif block.kind == "ul":
            items = [line.strip() for line in block.text.splitlines() if line.strip()]
            story.append(list_flowable(items, body_style, ordered=False))
            story.append(Spacer(1, 4))
        elif block.kind == "ol":
            items = [line.strip() for line in block.text.splitlines() if line.strip()]
            story.append(list_flowable(items, body_style, ordered=True))
            story.append(Spacer(1, 4))
        elif block.kind == "code":
            story.append(Preformatted(block.text, code_style))
        elif block.kind == "hr":
            story.append(Spacer(1, 10))

    doc.build(story)


if __name__ == "__main__":
    main()
