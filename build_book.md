#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
build_book.py — Gộp toàn bộ file Markdown của một bộ sách -> DOCX -> PDF -> EPUB.

Tái sử dụng cho mọi bộ sách trong repo (Java, DevOps/Docker/Jenkins, ...).
Pipeline: (1) merge *.md  ->  (2) pandoc md->docx  ->  (3) LibreOffice docx->pdf
          (4) pandoc md->epub (chuẩn Kindle)

Thiết kế:
  - Bước MERGE chạy bằng Python thuần (luôn được, không cần cài gì).
  - Bước DOCX cần `pandoc`; bước PDF cần `soffice` (LibreOffice) hoặc fallback pandoc+xelatex.
  - Bước EPUB cần `pandoc` (epub3, tối ưu Kindle).
  - Tự dò công cụ; thiếu thì in hướng dẫn cài (winget) và bỏ qua bước đó (không crash).

Cách dùng:
  python build_book.py Java
  python build_book.py Java --title "Java: Từ Zero đến Staff Engineer" --author "..."
  python build_book.py DevOps --title "DevOps Thực Chiến"        # bộ sách tương lai
  python build_book.py Java --merge-only                          # chỉ gộp .md
  python build_book.py Java --keep-nav                            # giữ dòng điều hướng "Chương trước/sau"
  python build_book.py Java --recursive                           # gộp từng folder -> chapter rồi merge tổng
  python build_book.py Java --epub                                # thêm output .epub (chuẩn Kindle)
  python build_book.py Java --epub-only                           # chỉ tạo epub (bỏ docx/pdf)
  python build_book.py Java --epub --epub-cover cover.png         # epub kèm ảnh bìa
  python build_book.py Java --epub --kindle                       # epub tối ưu cho Kindle

Tham số chính:
  book_dir            Thư mục bộ sách (tương đối repo hoặc tuyệt đối). Vd: Java
  --title / --author  Metadata trang bìa.
  --out-name          Tên file output (mặc định = tên thư mục sách).
  --merge-only        Dừng sau khi gộp .md.
  --no-pdf            Tạo docx, bỏ pdf.
  --keep-nav          Không cắt các dòng điều hướng blockquote giữa các chương.
  --no-mermaid        Không render mermaid thành ảnh (giữ code block).
  --recursive         Gộp từng subfolder thành chapter riêng (_build/chapters/),
                      rồi merge tất cả chapter thành sách tổng. Heading chapter tự sinh từ tên folder.
  --exclude           Thêm pattern loại trừ (lặp lại được). Vd: --exclude TIEN-DO --exclude README
  --reference-doc     File .docx mẫu định dạng cho pandoc (docx output).

  EPUB:
  --epub              Tạo thêm file .epub (ngoài docx/pdf).
  --epub-only         Chỉ tạo .epub (bỏ docx/pdf).
  --epub-cover FILE   Ảnh bìa cho epub (PNG hoặc JPG, khuyến nghị 1600x2560px).
  --epub-css FILE     File CSS tuỳ chỉnh cho epub (mặc định dùng CSS tối ưu Kindle).
  --epub-lang LANG    Ngôn ngữ sách (mặc định: vi). Dùng mã BCP-47.
  --kindle            Bật tối ưu dành riêng cho Kindle (--epub-chapter-level=1,
                      CSS tối ưu, metadata publisher=KDP).
  --mermaid-only      Chỉ xuất sơ đồ mermaid ra ảnh rời (không dựng sách).
  --mermaid-format FMT  Định dạng ảnh mermaid: png (mặc định), svg, pdf.
  --mermaid-out DIR   Thư mục lưu ảnh mermaid rời.

Output: nằm trong  <book_dir>/_build/  ->  <out-name>.md, .docx, .pdf, .epub
        Nếu --recursive:  _build/chapters/<folder-name>.md  (từng chapter)
"""

import argparse
import os
import re
import shutil
import subprocess
import sys
import textwrap
from pathlib import Path

# Bảo đảm in được tiếng Việt trên console Windows (cp1252) — Python 3.7+.
for _stream in (sys.stdout, sys.stderr):
    try:
        _stream.reconfigure(encoding="utf-8")
    except (AttributeError, ValueError):
        pass

# ---------------------------------------------------------------------------
# Cấu hình mặc định
# ---------------------------------------------------------------------------

# File/thư mục luôn bỏ qua khi gộp (so khớp KHÔNG phân biệt hoa thường, theo "chứa chuỗi").
DEFAULT_EXCLUDES = [
    "tien-do",          # file theo dõi tiến độ — không phải nội dung sách
    "readme",           # readme repo
    "_build",           # thư mục output của chính script
]

BUILD_DIRNAME = "_build"
CHAPTERS_DIRNAME = "chapters"

# ---------------------------------------------------------------------------
# CSS tối ưu cho EPUB / Kindle
# ---------------------------------------------------------------------------

EPUB_CSS_DEFAULT = textwrap.dedent("""\
    /* ===== EPUB CSS — tối ưu cho Kindle & các ebook reader ===== */

    /* --- Reset & Body --- */
    body {
        font-family: serif;
        font-size: 1em;
        line-height: 1.6;
        margin: 0;
        padding: 0;
        text-align: justify;
        orphans: 2;
        widows: 2;
        -webkit-hyphens: auto;
        hyphens: auto;
    }

    /* --- Headings --- */
    h1, h2, h3, h4, h5, h6 {
        font-family: sans-serif;
        text-align: left;
        -webkit-hyphens: none;
        hyphens: none;
        page-break-after: avoid;
        page-break-inside: avoid;
    }

    h1 {
        font-size: 1.8em;
        margin-top: 2em;
        margin-bottom: 0.5em;
        page-break-before: always;
    }

    h2 {
        font-size: 1.4em;
        margin-top: 1.5em;
        margin-bottom: 0.4em;
    }

    h3 {
        font-size: 1.2em;
        margin-top: 1.2em;
        margin-bottom: 0.3em;
    }

    h4, h5, h6 {
        font-size: 1.05em;
        margin-top: 1em;
        margin-bottom: 0.2em;
    }

    /* --- Paragraphs --- */
    p {
        margin-top: 0;
        margin-bottom: 0.8em;
        text-indent: 0;
    }

    /* --- Links --- */
    a {
        color: #0066cc;
        text-decoration: underline;
    }

    /* --- Lists --- */
    ul, ol {
        margin-top: 0.5em;
        margin-bottom: 0.5em;
        padding-left: 1.5em;
    }

    li {
        margin-bottom: 0.3em;
    }

    /* --- Blockquotes --- */
    blockquote {
        margin: 1em 0;
        padding: 0.5em 1em;
        border-left: 3px solid #cccccc;
        font-style: italic;
        color: #555555;
    }

    blockquote p {
        margin-bottom: 0.4em;
    }

    /* --- Code (quan trọng cho sách kỹ thuật) --- */
    code {
        font-family: "Courier New", Courier, monospace;
        font-size: 0.85em;
        background-color: #f4f4f4;
        padding: 0.1em 0.3em;
        border-radius: 2px;
    }

    pre {
        font-family: "Courier New", Courier, monospace;
        font-size: 0.8em;
        line-height: 1.4;
        background-color: #f4f4f4;
        padding: 0.8em;
        margin: 1em 0;
        border: 1px solid #dddddd;
        border-radius: 4px;
        white-space: pre-wrap;
        word-wrap: break-word;
        overflow-x: auto;
        page-break-inside: avoid;
    }

    pre code {
        background-color: transparent;
        padding: 0;
        font-size: 1em;
    }

    /* --- Tables --- */
    table {
        border-collapse: collapse;
        width: 100%;
        margin: 1em 0;
        font-size: 0.9em;
        page-break-inside: avoid;
    }

    th, td {
        border: 1px solid #cccccc;
        padding: 0.4em 0.6em;
        text-align: left;
        vertical-align: top;
    }

    th {
        background-color: #f0f0f0;
        font-weight: bold;
    }

    tr:nth-child(even) {
        background-color: #fafafa;
    }

    /* --- Images --- */
    img {
        max-width: 100%;
        height: auto;
        display: block;
        margin: 1em auto;
    }

    figure {
        margin: 1em 0;
        text-align: center;
        page-break-inside: avoid;
    }

    figcaption {
        font-size: 0.85em;
        color: #666666;
        margin-top: 0.4em;
        font-style: italic;
    }

    /* --- Horizontal Rule --- */
    hr {
        border: none;
        border-top: 1px solid #cccccc;
        margin: 2em 0;
    }

    /* --- Strong & Em --- */
    strong {
        font-weight: bold;
    }

    em {
        font-style: italic;
    }

    /* --- Definition Lists --- */
    dl {
        margin: 1em 0;
    }

    dt {
        font-weight: bold;
        margin-top: 0.5em;
    }

    dd {
        margin-left: 1.5em;
        margin-bottom: 0.3em;
    }

    /* --- Kindle-specific: tránh page-break giữa heading và đoạn đầu --- */
    h1 + p, h2 + p, h3 + p {
        page-break-before: avoid;
    }
""")

EPUB_CSS_KINDLE = textwrap.dedent("""\
    /* ===== EPUB CSS — TỐI ƯU KINDLE ===== */
    /*
     * Kindle rendering engine (KF8/AZW3) có quirks riêng:
     *   - Không hỗ trợ font-face tốt (dùng font mặc định của thiết bị)
     *   - CSS specificity hạn chế
     *   - Người đọc thường chỉnh font-size → dùng em/% thay px
     *   - Background-color trên code block: Kindle đôi khi bỏ qua → dùng border thay
     */

    body {
        font-family: serif;
        font-size: 1em;
        line-height: 1.5;
        margin: 0;
        padding: 0;
        text-align: justify;
        orphans: 2;
        widows: 2;
    }

    h1, h2, h3, h4, h5, h6 {
        font-family: sans-serif;
        text-align: left;
        page-break-after: avoid;
        page-break-inside: avoid;
    }

    h1 {
        font-size: 1.6em;
        margin-top: 1em;
        margin-bottom: 0.5em;
        page-break-before: always;
    }

    h2 {
        font-size: 1.3em;
        margin-top: 1.2em;
        margin-bottom: 0.4em;
    }

    h3 {
        font-size: 1.15em;
        margin-top: 1em;
        margin-bottom: 0.3em;
    }

    p {
        margin-top: 0;
        margin-bottom: 0.6em;
        text-indent: 0;
    }

    a {
        color: inherit;
        text-decoration: underline;
    }

    ul, ol {
        margin: 0.5em 0;
        padding-left: 1.2em;
    }

    li {
        margin-bottom: 0.2em;
    }

    blockquote {
        margin: 0.8em 0;
        padding: 0 0.8em;
        border-left: 2px solid #999999;
        font-style: italic;
    }

    /* Code — Kindle không render background-color đáng tin cậy */
    code {
        font-family: monospace;
        font-size: 0.85em;
    }

    pre {
        font-family: monospace;
        font-size: 0.75em;
        line-height: 1.3;
        margin: 0.8em 0;
        padding: 0.5em;
        border: 1px solid #cccccc;
        white-space: pre-wrap;
        word-wrap: break-word;
        page-break-inside: avoid;
    }

    pre code {
        font-size: 1em;
    }

    table {
        border-collapse: collapse;
        width: 100%;
        margin: 0.8em 0;
        font-size: 0.85em;
        page-break-inside: avoid;
    }

    th, td {
        border: 1px solid #cccccc;
        padding: 0.3em 0.5em;
        text-align: left;
    }

    th {
        font-weight: bold;
    }

    img {
        max-width: 100%;
        height: auto;
    }

    hr {
        border: none;
        border-top: 1px solid #cccccc;
        margin: 1.5em 0;
    }

    h1 + p, h2 + p, h3 + p {
        page-break-before: avoid;
    }
""")

# ---------------------------------------------------------------------------
# Tiện ích: dò công cụ
# ---------------------------------------------------------------------------

def find_tool(names, extra_paths=()):
    """Tìm executable theo PATH, rồi tới các đường dẫn cài đặt phổ biến."""
    for n in names:
        p = shutil.which(n)
        if p:
            return p
    for p in extra_paths:
        if p and Path(p).exists():
            return str(p)
    return None

def find_pandoc():
    la = os.environ.get("LOCALAPPDATA", "")
    pf = os.environ.get("ProgramFiles", "")
    candidates = [
        os.path.join(la, "Pandoc", "pandoc.exe") if la else "",
        os.path.join(pf, "Pandoc", "pandoc.exe") if pf else "",
        "/usr/bin/pandoc", "/usr/local/bin/pandoc", "/opt/homebrew/bin/pandoc",
    ]
    return find_tool(["pandoc"], candidates)

def find_soffice():
    candidates = [
        r"C:\Program Files\LibreOffice\program\soffice.exe",
        r"C:\Program Files (x86)\LibreOffice\program\soffice.exe",
        "/usr/bin/soffice", "/usr/local/bin/soffice",
        "/Applications/LibreOffice.app/Contents/MacOS/soffice",
    ]
    return find_tool(["soffice", "libreoffice"], candidates)

def find_node():
    pf = os.environ.get("ProgramFiles", "")
    candidates = [
        os.path.join(pf, "nodejs", "node.exe") if pf else "",
        "/usr/bin/node", "/usr/local/bin/node", "/opt/homebrew/bin/node",
    ]
    return find_tool(["node"], candidates)

def find_mmdc_cmd():
    """Trả về command-prefix để gọi mermaid-cli. Ưu tiên `node cli.js` (tránh rắc
    rối chạy .cmd/.bat qua subprocess trên Windows); fallback về launcher `mmdc`."""
    node = find_node()
    appdata = os.environ.get("APPDATA", "")
    cli_candidates = [
        os.path.join(appdata, "npm", "node_modules", "@mermaid-js",
                     "mermaid-cli", "src", "cli.js") if appdata else "",
        "/usr/local/lib/node_modules/@mermaid-js/mermaid-cli/src/cli.js",
        "/usr/lib/node_modules/@mermaid-js/mermaid-cli/src/cli.js",
        "/opt/homebrew/lib/node_modules/@mermaid-js/mermaid-cli/src/cli.js",
    ]
    if node:
        for c in cli_candidates:
            if c and Path(c).exists():
                return [node, c]
    m = find_tool(["mmdc"])
    return [m] if m else None

def find_kindlepreviewer():
    """Dò Kindle Previewer (tuỳ chọn — dùng để validate epub cho Kindle)."""
    candidates = [
        r"C:\Users\Public\Kindle Previewer 3\KindlePreviewer3.exe",
        r"C:\Program Files\Kindle Previewer 3\KindlePreviewer3.exe",
        "/Applications/Kindle Previewer 3.app/Contents/MacOS/Kindle Previewer 3",
    ]
    return find_tool(["kindlepreviewer3", "KindlePreviewer3"], candidates)

# ---------------------------------------------------------------------------
# Sắp xếp tự nhiên (natural sort): Phan-2 < Phan-10, Chuong-01 < Chuong-40
# ---------------------------------------------------------------------------

def natural_key(text):
    """Khoá sắp xếp tự nhiên: tách số ra so theo giá trị, chữ so theo bảng chữ.
    Số xếp TRƯỚC chữ (khớp ASCII '0'<'P') để '00 - MUC LUC' đứng đầu, trước 'Phan-1'."""
    parts = re.split(r"(\d+)", text)
    key = []
    for part in parts:
        if part.isdigit():
            key.append((0, int(part), ""))          # số: nhãn 0 (trước), so theo giá trị
        elif part:
            key.append((1, 0, part.lower()))         # chữ: nhãn 1 (sau), so thường
    return key

def path_sort_key(rel_path: Path):
    """Khoá theo từng thành phần đường dẫn -> Phan-1/Chuong-01 đúng thứ tự."""
    return [natural_key(part) for part in rel_path.parts]

# ---------------------------------------------------------------------------
# Chuyển tên folder thành heading đẹp
# ---------------------------------------------------------------------------

def folder_name_to_heading(name: str) -> str:
    """Chuyển tên folder kiểu '02-java-core' -> 'Chương 2: Java Core'.
    Nếu folder bắt đầu bằng số, tách số ra làm chỉ mục chương.
    Phần chữ: thay dấu gạch ngang bằng space, title-case."""
    m = re.match(r"^(\d+)[_-]?(.*)", name)
    if m:
        num = int(m.group(1))
        rest = m.group(2).replace("-", " ").replace("_", " ").strip()
        rest = rest.title() if rest else ""
        if rest:
            return f"Chương {num}: {rest}"
        return f"Chương {num}"
    # Không có số đầu -> Title Case
    return name.replace("-", " ").replace("_", " ").strip().title()

# ---------------------------------------------------------------------------
# Bước 1: thu thập + gộp markdown
# ---------------------------------------------------------------------------

def is_excluded(rel_path: Path, excludes):
    s = str(rel_path).lower().replace("\\", "/")
    name = rel_path.name.lower()
    for ex in excludes:
        if ex in s or ex in name:
            return True
    return False

def collect_md_files(book_dir: Path, excludes):
    files = []
    for p in book_dir.rglob("*.md"):
        rel = p.relative_to(book_dir)
        if BUILD_DIRNAME in rel.parts:
            continue
        if is_excluded(rel, excludes):
            continue
        files.append(p)
    files.sort(key=lambda p: path_sort_key(p.relative_to(book_dir)))
    return files

def collect_md_in_folder(folder: Path, excludes):
    """Thu thập .md chỉ trong 1 folder (không đệ quy sâu thêm)."""
    files = []
    for p in sorted(folder.iterdir(), key=lambda x: natural_key(x.name)):
        if p.is_file() and p.suffix.lower() == ".md":
            if not is_excluded(Path(p.name), excludes):
                files.append(p)
    return files

def collect_subfolders(book_dir: Path, excludes):
    """Lấy danh sách subfolder trực tiếp (level 1), bỏ qua _build và excludes.
    Trả về sorted theo natural_key."""
    folders = []
    for d in book_dir.iterdir():
        if not d.is_dir():
            continue
        if d.name.startswith(".") or d.name == BUILD_DIRNAME:
            continue
        if is_excluded(Path(d.name), excludes):
            continue
        folders.append(d)
    folders.sort(key=lambda d: natural_key(d.name))
    return folders

# Regex dùng khi xử lý nội dung
RE_INTERNAL_LINK = re.compile(r"\[([^\]]+)\]\((?!https?://|mailto:)[^)]*\)")
RE_NAV_LINE = re.compile(
    r"^\s*>\s.*(Chương trước|Chương sau|chưa viết|Phần [IVX]+ —|Phan-\d)", re.IGNORECASE
)

def flatten_internal_links(text):
    """Đổi link nội bộ [nhãn](file.md#x) -> nhãn (tránh link gãy trong sách gộp).
    Giữ nguyên link http/https/mailto."""
    return RE_INTERNAL_LINK.sub(r"\1", text)

def strip_nav_lines(text):
    """Bỏ các dòng điều hướng blockquote ('> ... Chương trước/sau ...')."""
    return "\n".join(
        line for line in text.splitlines() if not RE_NAV_LINE.match(line)
    )

# Bắt khối ```mermaid ... ``` (non-greedy, DOTALL). Không đụng ```{=openxml} pagebreak.
RE_MERMAID = re.compile(r"```mermaid[ \t]*\r?\n(.*?)\r?\n```", re.DOTALL)

def render_mermaid_blocks(md_text, img_dir: Path, mmdc_cmd, scale=2, max_width_in=6.3):
    """Đổi mỗi khối ```mermaid thành ảnh PNG đã render (mermaid-cli).
    Khối nào render lỗi → giữ nguyên code block (không crash). Trả về (text, stats)."""
    img_dir.mkdir(parents=True, exist_ok=True)
    stats = {"total": 0, "ok": 0, "fail": 0}

    def repl(match):
        stats["total"] += 1
        idx = stats["total"]
        code = match.group(1)
        mmd = img_dir / f"diagram-{idx}.mmd"
        png = img_dir / f"diagram-{idx}.png"
        mmd.write_text(code + "\n", encoding="utf-8")
        cmd = list(mmdc_cmd) + [
            "-i", str(mmd), "-o", str(png),
            "-b", "white", "-s", str(scale),
            "--puppeteerConfigFile", "/dev/null",  # --no-sandbox cho container/WSL
        ]
        try:
            res = subprocess.run(cmd, capture_output=True, text=True)
            ok = res.returncode == 0 and png.exists()
        except Exception:
            ok = False
        if not ok:
            stats["fail"] += 1
            print(f"      [mermaid] diagram-{idx}: render lỗi, giữ nguyên code block")
            return match.group(0)
        stats["ok"] += 1
        try:
            data = png.read_bytes()
            w_px = int.from_bytes(data[16:20], "big")
            w_in = min(w_px / (96.0 * scale), max_width_in)
        except Exception:
            w_in = max_width_in
        rel = f"{img_dir.name}/{png.name}".replace("\\", "/")
        return f"![]({rel}){{width={w_in:.2f}in}}"

    return RE_MERMAID.sub(repl, md_text), stats

def export_mermaid_only(book_dir, build_dir, excludes, mmdc_cmd, fmt="png", out_dir=None):
    """Chế độ --mermaid-only: quét .md, trích mermaid, render ra ảnh rời."""
    if out_dir:
        img_dir = Path(out_dir)
    else:
        img_dir = build_dir / "mermaid-img"
    img_dir.mkdir(parents=True, exist_ok=True)

    files = collect_md_files(book_dir, excludes)
    total = ok = fail = 0
    for f in files:
        raw = f.read_text(encoding="utf-8")
        blocks = list(RE_MERMAID.finditer(raw))
        if not blocks:
            continue
        rel_name = f.relative_to(book_dir).with_suffix("").as_posix().replace("/", "_")
        for idx, m in enumerate(blocks, 1):
            total += 1
            code = m.group(1)
            # Tìm heading gần nhất phía trước block
            before = raw[:m.start()]
            heading_m = re.findall(r"^#{1,6}\s+(.+)", before, re.MULTILINE)
            slug = ""
            if heading_m:
                slug = "-" + re.sub(r"[^\w]+", "-", heading_m[-1]).strip("-")[:40]
            base = f"{rel_name}-{idx:02d}{slug}"
            mmd = img_dir / f"{base}.mmd"
            out = img_dir / f"{base}.{fmt}"
            mmd.write_text(code + "\n", encoding="utf-8")
            cmd = list(mmdc_cmd) + ["-i", str(mmd), "-o", str(out), "-b", "white", "-s", "2"]
            try:
                res = subprocess.run(cmd, capture_output=True, text=True)
                if res.returncode == 0 and out.exists():
                    ok += 1
                    mmd.unlink(missing_ok=True)
                    print(f"  OK  {out.name}")
                else:
                    fail += 1
                    print(f"  FAIL {base} (giữ .mmd để debug)")
            except Exception:
                fail += 1
                print(f"  FAIL {base} (exception)")

    print(f"\n  Tổng: {total} sơ đồ | {ok} OK | {fail} lỗi")
    print(f"  Ảnh: {img_dir}/")


PAGEBREAK = (
    "\n\n`\\newpage`{=latex}\n\n"
    "```{=openxml}\n"
    '<w:p><w:r><w:br w:type="page"/></w:r></w:p>\n'
    "```\n\n"
)

def merge_markdown(files, book_dir: Path, keep_nav: bool):
    chunks = []
    for i, f in enumerate(files):
        raw = f.read_text(encoding="utf-8")
        raw = flatten_internal_links(raw)
        if not keep_nav:
            raw = strip_nav_lines(raw)
        rel = f.relative_to(book_dir)
        header_comment = f"<!-- ===== Nguồn: {rel} ===== -->\n"
        if i > 0:
            chunks.append(PAGEBREAK)
        chunks.append(header_comment + raw.rstrip() + "\n")
    return "\n".join(chunks)

# ---------------------------------------------------------------------------
# Recursive merge: từng subfolder -> chapter -> merge tổng
# ---------------------------------------------------------------------------

def merge_recursive(book_dir: Path, build_dir: Path, excludes, keep_nav: bool):
    """Gộp theo cấu trúc folder:
      - Mỗi subfolder trực tiếp → 1 file chapter: _build/chapters/<folder-name>.md
      - File .md nằm trực tiếp trong book_dir (root-level) → gộp đầu tiên (nếu có)
      - Merge tất cả chapter → 1 file tổng

    Trả về (merged_text, chapter_info_list)
    """
    chapters_dir = build_dir / CHAPTERS_DIRNAME
    chapters_dir.mkdir(parents=True, exist_ok=True)

    chapters = []  # list of (sort_key, heading, chapter_md_path, file_count)

    # --- Root-level .md ---
    root_files = collect_md_in_folder(book_dir, excludes)
    if root_files:
        chap_path = chapters_dir / "_root.md"
        merged = merge_markdown(root_files, book_dir, keep_nav)
        chap_path.write_text(merged, encoding="utf-8")
        chapters.append(([], None, chap_path, len(root_files)))
        print(f"      [root]  {len(root_files)} file -> {chap_path.name}")

    # --- Mỗi subfolder → 1 chapter ---
    subfolders = collect_subfolders(book_dir, excludes)
    for folder in subfolders:
        md_files = []
        for p in folder.rglob("*.md"):
            rel = p.relative_to(folder)
            if not is_excluded(rel, excludes):
                md_files.append(p)
        md_files.sort(key=lambda p: path_sort_key(p.relative_to(folder)))

        if not md_files:
            print(f"      [skip]  {folder.name}/  (không có .md)")
            continue

        chapter_text = merge_markdown(md_files, book_dir, keep_nav)
        heading = folder_name_to_heading(folder.name)

        chap_path = chapters_dir / f"{folder.name}.md"
        full_chapter = f"# {heading}\n\n{chapter_text}"
        chap_path.write_text(full_chapter, encoding="utf-8")

        sort_key = natural_key(folder.name)
        chapters.append((sort_key, heading, chap_path, len(md_files)))
        print(f"      [{folder.name}]  {len(md_files)} file -> {chap_path.name}")

    if not chapters:
        return None, []

    # --- Merge tất cả chapter thành sách tổng ---
    total_chunks = []
    for i, (_, heading, chap_path, _) in enumerate(chapters):
        content = chap_path.read_text(encoding="utf-8")
        if i > 0:
            total_chunks.append(PAGEBREAK)
        total_chunks.append(content.rstrip() + "\n")

    merged_total = "\n".join(total_chunks)

    chapter_info = [
        {"heading": h or "(root)", "path": str(p), "files": n}
        for _, h, p, n in chapters
    ]
    return merged_total, chapter_info

# ---------------------------------------------------------------------------
# Chuẩn bị markdown riêng cho EPUB (loại bỏ pagebreak docx/latex)
# ---------------------------------------------------------------------------

RE_PAGEBREAK_OPENXML = re.compile(
    r"```\{=openxml\}\s*<w:p>.*?</w:p>\s*```", re.DOTALL
)
RE_PAGEBREAK_LATEX = re.compile(r"`\\newpage`\{=latex\}")

def prepare_md_for_epub(md_text: str) -> str:
    """Chuyển md đã merge (có pagebreak docx/latex) sang dạng sạch cho epub.
    - Bỏ ```{=openxml}``` pagebreak (không có nghĩa trong epub)
    - Bỏ `\\newpage`{=latex}
    - Giữ heading H1 (pandoc dùng H1 để chia chapter trong epub)
    """
    text = RE_PAGEBREAK_OPENXML.sub("", md_text)
    text = RE_PAGEBREAK_LATEX.sub("", text)
    # Dọn dòng trống thừa (do xoá pagebreak)
    text = re.sub(r"\n{4,}", "\n\n\n", text)
    return text

# ---------------------------------------------------------------------------
# Bước 2 & 3 & 4: docx, pdf, epub
# ---------------------------------------------------------------------------

def run(cmd, **kw):
    print("  $ " + " ".join(f'"{c}"' if " " in str(c) else str(c) for c in cmd))
    return subprocess.run(cmd, **kw)

def build_docx(pandoc, md_path: Path, docx_path: Path, title, author, reference_doc):
    cmd = [
        pandoc, str(md_path),
        "-f", "gfm+raw_attribute-tex_math_dollars-tex_math_gfm",
        "-o", str(docx_path),
        "--resource-path", str(md_path.parent),
        "--toc", "--toc-depth=2",
        "--metadata", f"title={title}",
        "--highlight-style=tango",
    ]
    if author:
        cmd += ["--metadata", f"author={author}"]
    if reference_doc and Path(reference_doc).exists():
        cmd += ["--reference-doc", str(reference_doc)]
    res = run(cmd)
    return res.returncode == 0

def build_pdf_from_docx(soffice, docx_path: Path, out_dir: Path):
    cmd = [
        soffice, "--headless", "--norestore", "--convert-to", "pdf",
        "--outdir", str(out_dir), str(docx_path),
    ]
    res = run(cmd)
    pdf = out_dir / (docx_path.stem + ".pdf")
    return res.returncode == 0 and pdf.exists()

def build_pdf_via_pandoc(pandoc, md_path: Path, pdf_path: Path, title, author):
    cmd = [
        pandoc, str(md_path), "-o", str(pdf_path),
        "-f", "gfm+raw_attribute-tex_math_dollars-tex_math_gfm",
        "--resource-path", str(md_path.parent),
        "--toc", "--toc-depth=2",
        "--pdf-engine=xelatex",
        "-V", "mainfont=Arial",
        "--metadata", f"title={title}",
    ]
    if author:
        cmd += ["--metadata", f"author={author}"]
    res = run(cmd)
    return res.returncode == 0 and pdf_path.exists()

def build_epub(pandoc, md_path: Path, epub_path: Path, title, author,
               cover_image=None, css_file=None, lang="vi",
               kindle_mode=False, build_dir=None):
    """Tạo EPUB3 từ markdown đã merge (đã chuẩn bị cho epub).

    Kindle-optimized:
      - epub3 format (KDP chấp nhận)
      - chapter-level=1 (mỗi H1 = 1 chapter riêng → Kindle navigation)
      - CSS tối ưu cho Kindle rendering engine
      - Metadata đầy đủ
    """
    # Chuẩn bị CSS
    if css_file and Path(css_file).exists():
        css_path = Path(css_file)
    else:
        # Ghi CSS mặc định ra file tạm trong build_dir
        if build_dir is None:
            build_dir = md_path.parent
        css_path = build_dir / "epub-style.css"
        css_content = EPUB_CSS_KINDLE if kindle_mode else EPUB_CSS_DEFAULT
        css_path.write_text(css_content, encoding="utf-8")

    # Chuẩn bị file md sạch cho epub (loại bỏ pagebreak docx/latex)
    epub_md = md_path.parent / (md_path.stem + "_epub.md")
    original = md_path.read_text(encoding="utf-8")
    cleaned = prepare_md_for_epub(original)
    epub_md.write_text(cleaned, encoding="utf-8")

    cmd = [
        pandoc, str(epub_md),
        "-f", "gfm+raw_attribute-tex_math_dollars-tex_math_gfm",
        "-t", "epub3",
        "-o", str(epub_path),
        "--resource-path", str(md_path.parent),
        "--toc", "--toc-depth=2",
        "--css", str(css_path),
        "--epub-chapter-level=1",          # mỗi H1 = 1 chapter (Kindle nav tốt nhất)
        "--metadata", f"title={title}",
        "--metadata", f"lang={lang}",
        "--highlight-style=tango",
        "--wrap=none",                     # tránh line-wrap làm hỏng code block
    ]

    if author:
        cmd += ["--metadata", f"author={author}"]

    if kindle_mode:
        cmd += ["--metadata", "publisher=Kindle Direct Publishing"]

    if cover_image:
        cover_path = Path(cover_image)
        if cover_path.exists():
            cmd += ["--epub-cover-image", str(cover_path)]
        else:
            print(f"      [CẢNH BÁO] Không tìm thấy ảnh bìa: {cover_image}")

    res = run(cmd)
    ok = res.returncode == 0 and epub_path.exists()

    # Dọn file tạm
    try:
        epub_md.unlink(missing_ok=True)
    except Exception:
        pass

    return ok

# ---------------------------------------------------------------------------
# Hướng dẫn cài đặt khi thiếu công cụ
# ---------------------------------------------------------------------------

INSTALL_HINTS = {
    "pandoc": (
        "Thiếu 'pandoc' (cần cho bước MD -> DOCX/EPUB).\n"
        "  Windows : winget install --id JohnMacFarlane.Pandoc -e\n"
        "  macOS   : brew install pandoc\n"
        "  RHEL    : sudo dnf install pandoc   (hoặc tải từ github.com/jgm/pandoc/releases)\n"
        "  Debian  : sudo apt install pandoc"
    ),
    "soffice": (
        "Thiếu 'LibreOffice' (soffice — cần cho bước DOCX -> PDF).\n"
        "  Windows : winget install --id TheDocumentFoundation.LibreOffice -e\n"
        "  macOS   : brew install --cask libreoffice\n"
        "  RHEL    : sudo dnf install libreoffice-core libreoffice-writer\n"
        "  Debian  : sudo apt install libreoffice"
    ),
    "kindlepreviewer": (
        "Khuyến nghị cài Kindle Previewer để kiểm tra epub trước khi upload KDP.\n"
        "  Tải: https://www.amazon.com/Kindle-Previewer/b?node=21381691011\n"
        "  Mở epub bằng Kindle Previewer để xem giống thật trên Kindle."
    ),
}

# ---------------------------------------------------------------------------
# main
# ---------------------------------------------------------------------------

def main():
    ap = argparse.ArgumentParser(
        description="Gộp Markdown của một bộ sách -> DOCX -> PDF -> EPUB (tái dùng cho Java, DevOps, ...).",
        formatter_class=argparse.RawDescriptionHelpFormatter,
    )
    ap.add_argument("book_dir", help="Thư mục bộ sách, vd: Java")
    ap.add_argument("--title", default=None, help="Tiêu đề sách (trang bìa)")
    ap.add_argument("--author", default=None, help="Tác giả")
    ap.add_argument("--out-name", default=None, help="Tên file output (mặc định = tên thư mục)")
    ap.add_argument("--reference-doc", default=None, help="File .docx mẫu định dạng cho pandoc")
    ap.add_argument("--merge-only", action="store_true", help="Chỉ gộp .md rồi dừng")
    ap.add_argument("--no-pdf", action="store_true", help="Tạo docx, bỏ qua pdf")
    ap.add_argument("--keep-nav", action="store_true", help="Giữ dòng điều hướng Chương trước/sau")
    ap.add_argument("--no-mermaid", action="store_true", help="Không render mermaid thành ảnh (giữ code block)")
    ap.add_argument("--recursive", action="store_true",
                    help="Gộp từng subfolder thành chapter riêng (_build/chapters/), "
                         "rồi merge tất cả vào sách tổng.")
    ap.add_argument("--exclude", action="append", default=[], help="Thêm pattern loại trừ (lặp lại được)")

    # EPUB arguments
    epub_group = ap.add_argument_group("EPUB / Kindle")
    epub_group.add_argument("--epub", action="store_true",
                            help="Tạo thêm file .epub (ngoài docx/pdf)")
    epub_group.add_argument("--epub-only", action="store_true",
                            help="Chỉ tạo .epub (bỏ docx/pdf)")
    epub_group.add_argument("--epub-cover", default=None,
                            help="Ảnh bìa cho epub (PNG/JPG, khuyến nghị 1600x2560px cho Kindle)")
    epub_group.add_argument("--epub-css", default=None,
                            help="File CSS tuỳ chỉnh cho epub (mặc định: CSS tối ưu ebook)")
    epub_group.add_argument("--epub-lang", default="vi",
                            help="Ngôn ngữ sách, mã BCP-47 (mặc định: vi)")
    epub_group.add_argument("--kindle", action="store_true",
                            help="Tối ưu epub dành riêng cho Kindle "
                                 "(CSS đơn giản hơn, metadata publisher=KDP)")

    # Mermaid arguments
    mermaid_group = ap.add_argument_group("Mermaid")
    mermaid_group.add_argument("--mermaid-only", action="store_true",
                               help="Chỉ xuất sơ đồ mermaid ra ảnh rời (không dựng sách)")
    mermaid_group.add_argument("--mermaid-format", default="png", choices=["png", "svg", "pdf"],
                               help="Định dạng ảnh mermaid rời (mặc định: png)")
    mermaid_group.add_argument("--mermaid-out", default=None,
                               help="Thư mục lưu ảnh mermaid rời")

    args = ap.parse_args()

    # --epub-only ngầm bật --epub
    if args.epub_only:
        args.epub = True

    # --kindle ngầm bật --epub
    if args.kindle:
        args.epub = True

    repo_root = Path(__file__).resolve().parent
    book_dir = Path(args.book_dir)
    if not book_dir.is_absolute():
        book_dir = (repo_root / book_dir).resolve()
    if not book_dir.is_dir():
        sys.exit(f"[LỖI] Không thấy thư mục sách: {book_dir}")

    out_name = args.out_name or book_dir.name
    title = args.title or book_dir.name
    excludes = [e.lower() for e in DEFAULT_EXCLUDES + args.exclude]

    build_dir = book_dir / BUILD_DIRNAME
    build_dir.mkdir(exist_ok=True)
    md_out = build_dir / f"{out_name}.md"
    docx_out = build_dir / f"{out_name}.docx"
    pdf_out = build_dir / f"{out_name}.pdf"
    epub_out = build_dir / f"{out_name}.epub"

    # --- Chế độ mermaid-only ---
    if args.mermaid_only:
        mmdc = find_mmdc_cmd()
        if not mmdc:
            sys.exit("[LỖI] Cần 'mmdc' (mermaid-cli) cho --mermaid-only.\n"
                     "  Cài: npm install -g @mermaid-js/mermaid-cli")
        print(f"[mermaid-only] Xuất sơ đồ từ: {book_dir}")
        export_mermaid_only(book_dir, build_dir, excludes, mmdc,
                           fmt=args.mermaid_format, out_dir=args.mermaid_out)
        return

    # Tính số bước
    if args.merge_only:
        total_steps = 1
    elif args.epub_only:
        total_steps = 2  # merge + epub
    else:
        total_steps = 3
        if args.epub:
            total_steps = 4  # merge + docx + pdf + epub

    # =====================================================================
    # Bước 1: gộp (luôn chạy, Python thuần)
    # =====================================================================

    if args.recursive:
        print(f"[1/{total_steps}] Gộp Markdown (recursive) từ: {book_dir}")
        merged, chapter_info = merge_recursive(book_dir, build_dir, excludes, args.keep_nav)
        if not merged:
            sys.exit("[LỖI] Không tìm thấy file .md nào (sau khi loại trừ).")

        total_files = sum(c["files"] for c in chapter_info)
        print(f"\n      Tổng kết: {len(chapter_info)} chapter, {total_files} file")
        for ci in chapter_info:
            print(f"        • {ci['heading']}  ({ci['files']} file)")
        print()

    else:
        print(f"[1/{total_steps}] Gộp Markdown từ: {book_dir}")
        files = collect_md_files(book_dir, excludes)
        if not files:
            sys.exit("[LỖI] Không tìm thấy file .md nào (sau khi loại trừ).")
        for f in files:
            print(f"      + {f.relative_to(book_dir)}")
        merged = merge_markdown(files, book_dir, args.keep_nav)

    # --- Bước 1b: render mermaid -> PNG ---
    if not args.no_mermaid and not args.merge_only and RE_MERMAID.search(merged):
        mmdc = find_mmdc_cmd()
        if mmdc:
            print("[1b] Render sơ đồ mermaid -> PNG (mermaid-cli)")
            merged, mstats = render_mermaid_blocks(merged, build_dir / "mermaid-img", mmdc)
            print(f"      => {mstats['ok']} sơ đồ render OK"
                  + (f", {mstats['fail']} lỗi (giữ code block)" if mstats['fail'] else ""))
        else:
            print("[1b] [BỎ QUA mermaid] Không thấy 'mmdc' — sơ đồ giữ nguyên dạng code block.")
            print("      Cài: npm install -g @mermaid-js/mermaid-cli")

    md_out.write_text(merged, encoding="utf-8")
    print(f"      => {md_out}  ({len(merged):,} ký tự)")

    if args.merge_only:
        print("[xong] --merge-only: dừng sau khi gộp.")
        if args.recursive:
            chapters_dir = build_dir / CHAPTERS_DIRNAME
            print(f"       Chapter riêng lẻ: {chapters_dir}/")
        return

    # Kiểm tra pandoc (dùng chung cho docx và epub)
    pandoc = find_pandoc()
    if not pandoc:
        print("[BỎ QUA] " + INSTALL_HINTS["pandoc"])
        print(f"\n[xong một phần] Đã có file gộp: {md_out}")
        print("Cài pandoc rồi chạy lại để ra .docx/.pdf/.epub.")
        return

    # =====================================================================
    # Bước 2: docx (bỏ qua nếu --epub-only)
    # =====================================================================
    step = 2
    docx_ok = False

    if not args.epub_only:
        print(f"[{step}/{total_steps}] Chuyển MD -> DOCX (pandoc)")
        docx_ok = build_docx(pandoc, md_out, docx_out, title, args.author, args.reference_doc)
        if docx_ok:
            print(f"      => {docx_out}")
        else:
            sys.exit("[LỖI] pandoc tạo DOCX thất bại (xem log lệnh ở trên).")
        step += 1

        # =================================================================
        # Bước 3: pdf
        # =================================================================
        if not args.no_pdf:
            print(f"[{step}/{total_steps}] Chuyển DOCX -> PDF")
            soffice = find_soffice()
            if soffice:
                if build_pdf_from_docx(soffice, docx_out, build_dir):
                    print(f"      => {pdf_out}  (qua LibreOffice)")
                else:
                    print("[CẢNH BÁO] LibreOffice convert thất bại, thử fallback pandoc+xelatex...")
                    xelatex = find_tool(["xelatex"])
                    if xelatex and build_pdf_via_pandoc(pandoc, md_out, pdf_out, title, args.author):
                        print(f"      => {pdf_out}  (qua pandoc+xelatex)")
                    else:
                        print(f"[CẢNH BÁO] Không tạo được PDF. Đã có .md và .docx.")
            else:
                print("[INFO] " + INSTALL_HINTS["soffice"])
                print("[INFO] Thử fallback pandoc + xelatex...")
                xelatex = find_tool(["xelatex"])
                if xelatex and build_pdf_via_pandoc(pandoc, md_out, pdf_out, title, args.author):
                    print(f"      => {pdf_out}  (qua pandoc+xelatex)")
                else:
                    print(f"[CẢNH BÁO] Không tạo được PDF.")
            step += 1

    # =====================================================================
    # Bước EPUB (nếu --epub hoặc --epub-only)
    # =====================================================================
    if args.epub:
        label = f"[{step}/{total_steps}]"
        mode_label = "Kindle-optimized " if args.kindle else ""
        print(f"{label} Chuyển MD -> EPUB3 ({mode_label}chuẩn ebook)")

        epub_ok = build_epub(
            pandoc, md_out, epub_out,
            title=title,
            author=args.author,
            cover_image=args.epub_cover,
            css_file=args.epub_css,
            lang=args.epub_lang,
            kindle_mode=args.kindle,
            build_dir=build_dir,
        )

        if epub_ok:
            size_kb = epub_out.stat().st_size / 1024
            print(f"      => {epub_out}  ({size_kb:.0f} KB)")

            # Gợi ý Kindle Previewer
            kp = find_kindlepreviewer()
            if kp:
                print(f"      [TIP] Mở bằng Kindle Previewer để xem trước:")
                print(f"            \"{kp}\" \"{epub_out}\"")
            else:
                print(f"      [TIP] {INSTALL_HINTS['kindlepreviewer']}")

            # Gợi ý upload KDP
            print(f"      [TIP] Upload lên KDP: https://kdp.amazon.com -> Tạo eBook -> Upload .epub")
        else:
            print("[LỖI] pandoc tạo EPUB thất bại (xem log lệnh ở trên).")

    # =====================================================================
    # Tóm tắt
    # =====================================================================
    print()
    outputs = [f".md ({md_out.name})"]
    if not args.epub_only:
        if docx_ok:
            outputs.append(f".docx ({docx_out.name})")
        if not args.no_pdf and pdf_out.exists():
            outputs.append(f".pdf ({pdf_out.name})")
    if args.epub and epub_out.exists():
        outputs.append(f".epub ({epub_out.name})")
    print(f"[xong] Output: {', '.join(outputs)}")
    print(f"       Thư mục: {build_dir}/")


if __name__ == "__main__":
    main()
