"""Generate poster-ready PNG charts and an Excel workbook from results CSV."""

import csv
import math
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
import openpyxl
from openpyxl.chart import Reference, ScatterChart, Series
from openpyxl.styles import Alignment, Font as XLFont, PatternFill

ROOT = Path(__file__).resolve().parents[2]
CSV_PATH = ROOT / "results" / "results-2026-11-29.csv"
OUT_DIR = Path(__file__).resolve().parent

SIZES = [10000, 50000, 100000, 300000, 500000]
TYPES = ["Integer", "String"]
STRUCTURES = ["MyArrayList", "ArrayList", "MyLinkedList", "LinkedList"]
DISPLAY_NAMES = {
    "MyArrayList": "MyArrayList",
    "ArrayList": "ArrayList (Java)",
    "MyLinkedList": "MyLinkedList",
    "LinkedList": "LinkedList (Java)",
}

# (key, title, subtitle_detail, unit_label, divisor_from_nanos)
OPERATIONS = [
    ("insertBegin", "Insert at Beginning", "1,000 inserts at index 0", "ms", 1e6),
    ("insertMiddle", "Insert in Middle", "1,000 inserts at size / 2", "ms", 1e6),
    ("insertEnd", "Insert at End", "1,000 appends at tail", "µs", 1e3),
    ("deleteBegin", "Delete at Beginning", "1,000 removals at index 0", "ms", 1e6),
    ("deleteMiddle", "Delete in Middle", "1,000 removals at size / 2", "ms", 1e6),
    ("deleteEnd", "Delete at End", "1,000 removals at tail", "ms", 1e6),
    ("traverse", "Full Traversal", "1 full pass (for-each)", "ms", 1e6),
    ("randomAccess", "Random Access", "100 random get(i) lookups", "ms", 1e6),
]

STYLES = {
    "MyArrayList":  {"color": "#1D4ED8", "dashed": False, "marker": "circle"},
    "ArrayList":    {"color": "#0284C7", "dashed": True,  "marker": "square"},
    "MyLinkedList": {"color": "#DC2626", "dashed": False, "marker": "diamond"},
    "LinkedList":   {"color": "#D97706", "dashed": True,  "marker": "triangle"},
}

FONT_REG = Path(r"C:\Windows\Fonts\segoeui.ttf")
FONT_BOLD = Path(r"C:\Windows\Fonts\segoeuib.ttf")


def load_font(size: int, bold: bool = False) -> ImageFont.FreeTypeFont:
    path = FONT_BOLD if bold else FONT_REG
    return ImageFont.truetype(str(path), size)


def load_data(csv_path: Path):
    rows = []
    lookup = {}
    with csv_path.open("r", newline="", encoding="utf-8") as f:
        for r in csv.DictReader(f):
            size = int(r["size"])
            op = r["operation"]
            struct = r["structure"]
            dtype = r["type"]
            nanos = float(r["avgNanos"])
            rows.append((size, op, struct, dtype, nanos))
            lookup[(op, dtype, struct, size)] = nanos
    return rows, lookup


def nice_ceil(max_val: float) -> tuple[float, float]:
    """Return (y_max, y_step) with 4–6 clean tick intervals."""
    if max_val <= 0:
        return 1.0, 0.25
    raw_step = max_val / 5.0
    mag = 10 ** math.floor(math.log10(raw_step))
    norm = raw_step / mag
    for nice in (1.0, 2.0, 2.5, 5.0, 10.0):
        if norm <= nice:
            step = nice * mag
            break
    y_max = math.ceil((max_val * 1.08) / step) * step
    return y_max, step


def fmt_tick(val: float) -> str:
    if abs(val) < 1e-9:
        return "0"
    if val >= 1000:
        return f"{val:,.0f}"
    if abs(val - round(val)) < 1e-6:
        return f"{int(round(val))}"
    if val >= 10:
        return f"{val:.1f}"
    return f"{val:.2f}".rstrip("0").rstrip(".")


def draw_dashed_segment(draw, p1, p2, color, width, dash=18, gap=10):
    x1, y1 = p1
    x2, y2 = p2
    dist = math.hypot(x2 - x1, y2 - y1)
    if dist < 1e-6:
        return
    dx, dy = (x2 - x1) / dist, (y2 - y1) / dist
    pos = 0.0
    while pos < dist:
        end = min(pos + dash, dist)
        draw.line(
            [(x1 + dx * pos, y1 + dy * pos), (x1 + dx * end, y1 + dy * end)],
            fill=color,
            width=width,
        )
        pos += dash + gap


def draw_marker(draw, cx, cy, kind, color, r):
    outline = "#FFFFFF"
    w = max(2, r // 4)
    if kind == "circle":
        draw.ellipse([cx - r, cy - r, cx + r, cy + r], fill=color, outline=outline, width=w)
    elif kind == "square":
        s = int(r * 0.9)
        draw.rectangle([cx - s, cy - s, cx + s, cy + s], fill=outline, outline=color, width=max(3, r // 3))
    elif kind == "diamond":
        d = int(r * 1.15)
        pts = [(cx, cy - d), (cx + d, cy), (cx, cy + d), (cx - d, cy)]
        draw.polygon(pts, fill=color, outline=outline)
    elif kind == "triangle":
        h = int(r * 1.15)
        pts = [(cx, cy - h), (cx + h, cy + int(h * 0.85)), (cx - h, cy + int(h * 0.85))]
        draw.polygon(pts, fill=color, outline=outline)


def draw_rotated_label(img: Image.Image, text: str, font, color, center_xy):
    tmp = Image.new("RGBA", (1, 1))
    bbox = ImageDraw.Draw(tmp).textbbox((0, 0), text, font=font)
    tw, th = bbox[2] - bbox[0] + 12, bbox[3] - bbox[1] + 12
    txt_img = Image.new("RGBA", (tw, th), (255, 255, 255, 0))
    ImageDraw.Draw(txt_img).text((-bbox[0] + 6, -bbox[1] + 6), text, font=font, fill=color)
    rot = txt_img.rotate(90, expand=True)
    cx, cy = center_xy
    img.paste(rot, (int(cx - rot.width / 2), int(cy - rot.height / 2)), rot)


def draw_legend(draw, cx, y, font, scale=2):
    items = []
    line_w = 38 * scale
    gap_icon_text = 8 * scale
    gap_items = 26 * scale
    total_w = 0
    for s in STRUCTURES:
        label = DISPLAY_NAMES[s]
        bbox = draw.textbbox((0, 0), label, font=font)
        tw = bbox[2] - bbox[0]
        items.append((s, label, tw))
        total_w += line_w + gap_icon_text + tw + gap_items
    total_w -= gap_items

    x = cx - total_w / 2
    for s, label, tw in items:
        st = STYLES[s]
        cy = y
        if st["dashed"]:
            draw_dashed_segment(draw, (x, cy), (x + line_w, cy), st["color"], 3 * scale, dash=8 * scale, gap=4 * scale)
        else:
            draw.line([(x, cy), (x + line_w, cy)], fill=st["color"], width=3 * scale)
        draw_marker(draw, x + line_w / 2, cy, st["marker"], st["color"], 5 * scale)
        draw.text((x + line_w + gap_icon_text, cy), label, font=font, fill="#1F2937", anchor="lm")
        x += line_w + gap_icon_text + tw + gap_items


def draw_panel(img, draw, box, title, unit, series_map, y_max, y_step, scale=2, compact=False):
    """Draw one XY line-chart panel inside box=(left, top, right, bottom)."""
    left, top, right, bottom = box
    f_title = load_font((15 if compact else 18) * scale, bold=True)
    f_axis = load_font((11 if compact else 13) * scale, bold=True)
    f_tick = load_font((10 if compact else 12) * scale, bold=False)

    pad_l = (66 if compact else 76) * scale
    pad_r = (18 if compact else 24) * scale
    pad_t = (34 if compact else 42) * scale
    pad_b = (42 if compact else 54) * scale

    px0, py0 = left + pad_l, top + pad_t
    px1, py1 = right - pad_r, bottom - pad_b
    pw, ph = px1 - px0, py1 - py0

    # Panel title
    draw.text(((px0 + px1) / 2, top + (14 if compact else 18) * scale), title, font=f_title, fill="#111827", anchor="mm")

    # Subtle panel background
    draw.rectangle([px0, py0, px1, py1], fill="#FAFAFA")

    # Horizontal grid + Y ticks
    n_ticks = int(round(y_max / y_step))
    for i in range(n_ticks + 1):
        val = i * y_step
        y = py1 - (val / y_max) * ph
        grid_col = "#CBD5E1" if i == 0 else "#E5E7EB"
        draw.line([(px0, y), (px1, y)], fill=grid_col, width=max(1, scale))
        draw.text((px0 - 8 * scale, y), fmt_tick(val), font=f_tick, fill="#374151", anchor="rm")

    # Vertical grid + X ticks (0 .. 500k)
    x_max = 500000.0
    x_ticks = [0, 100000, 200000, 300000, 400000, 500000]
    for xv in x_ticks:
        x = px0 + (xv / x_max) * pw
        if xv > 0:
            draw.line([(x, py0), (x, py1)], fill="#F1F5F9", width=max(1, scale))
        draw.line([(x, py1), (x, py1 + 4 * scale)], fill="#475569", width=max(1, scale))
        lbl = "0" if xv == 0 else f"{xv // 1000}k"
        draw.text((x, py1 + 8 * scale), lbl, font=f_tick, fill="#374151", anchor="mt")

    # Spines (left & bottom)
    draw.line([(px0, py0), (px0, py1)], fill="#475569", width=max(2, scale))
    draw.line([(px0, py1), (px1, py1)], fill="#475569", width=max(2, scale))

    # Axis labels
    draw.text(((px0 + px1) / 2, bottom - (8 if compact else 12) * scale), "List Size (n)", font=f_axis, fill="#374151", anchor="mb")
    draw_rotated_label(img, f"Avg Time ({unit})", f_axis, "#374151", (left + (14 if compact else 18) * scale, (py0 + py1) / 2))

    # Plot series (solid first, dashed on top so overlapping pairs stay visible)
    line_w = (2 if compact else 3) * scale
    mr = (4 if compact else 6) * scale
    for s in STRUCTURES:
        st = STYLES[s]
        pts = []
        for sz in SIZES:
            val = series_map[s][sz]
            x = px0 + (sz / x_max) * pw
            y = py1 - (val / y_max) * ph
            pts.append((x, y))
        for p1, p2 in zip(pts, pts[1:]):
            if st["dashed"]:
                draw_dashed_segment(draw, p1, p2, st["color"], line_w, dash=10 * scale, gap=6 * scale)
            else:
                draw.line([p1, p2], fill=st["color"], width=line_w)
        for x, y in pts:
            draw_marker(draw, x, y, st["marker"], st["color"], mr)


def make_operation_png(lookup, op, title, detail, unit, divisor):
    scale = 2
    W, H = 1600 * scale, 700 * scale
    img = Image.new("RGB", (W, H), "#FFFFFF")
    draw = ImageDraw.Draw(img)

    # Header
    draw.text((W / 2, 34 * scale), f"{title} ({detail})", font=load_font(24 * scale, bold=True), fill="#0F172A", anchor="mm")
    draw.text((W / 2, 66 * scale), "Average of 10 runs after 1 warm-up · Lower is faster", font=load_font(13 * scale), fill="#64748B", anchor="mm")
    draw_legend(draw, W / 2, 102 * scale, load_font(14 * scale, bold=True), scale=scale)

    # Shared Y scale across Integer & String panels
    max_val = 0.0
    data_by_type = {}
    for dtype in TYPES:
        smap = {}
        for s in STRUCTURES:
            smap[s] = {}
            for sz in SIZES:
                v = lookup[(op, dtype, s, sz)] / divisor
                smap[s][sz] = v
                if v > max_val:
                    max_val = v
        data_by_type[dtype] = smap
    y_max, y_step = nice_ceil(max_val)

    margin_x = 28 * scale
    gap = 24 * scale
    panel_w = (W - 2 * margin_x - gap) // 2
    panel_top = 128 * scale
    panel_bot = H - 18 * scale

    for idx, dtype in enumerate(TYPES):
        x0 = margin_x + idx * (panel_w + gap)
        draw_panel(img, draw, (x0, panel_top, x0 + panel_w, panel_bot), f"{dtype} Elements", unit, data_by_type[dtype], y_max, y_step, scale=scale)

    out = img.resize((W // scale, H // scale), Image.Resampling.LANCZOS)
    out_path = OUT_DIR / f"{op}.png"
    out.save(out_path, optimize=True)
    return out_path


def make_overview_png(lookup, dtype):
    scale = 2
    W, H = 2200 * scale, 1180 * scale
    img = Image.new("RGB", (W, H), "#FFFFFF")
    draw = ImageDraw.Draw(img)

    draw.text((W / 2, 36 * scale), f"ArrayList vs LinkedList — All 8 Operations ({dtype})", font=load_font(28 * scale, bold=True), fill="#0F172A", anchor="mm")
    draw.text((W / 2, 72 * scale), "1,000 inserts/deletes · 100 random lookups · 1 full traversal · Average of 10 runs (lower is faster)", font=load_font(14 * scale), fill="#64748B", anchor="mm")
    draw_legend(draw, W / 2, 108 * scale, load_font(15 * scale, bold=True), scale=scale)

    cols, rows = 4, 2
    mx, gap_x, gap_y = 24 * scale, 16 * scale, 22 * scale
    top_y = 136 * scale
    bot_y = H - 20 * scale
    pw = (W - 2 * mx - (cols - 1) * gap_x) // cols
    ph = (bot_y - top_y - (rows - 1) * gap_y) // rows

    for idx, (op, title, detail, unit, divisor) in enumerate(OPERATIONS):
        r, c = divmod(idx, cols)
        x0 = mx + c * (pw + gap_x)
        y0 = top_y + r * (ph + gap_y)
        smap = {s: {sz: lookup[(op, dtype, s, sz)] / divisor for sz in SIZES} for s in STRUCTURES}
        max_val = max(v for d in smap.values() for v in d.values())
        y_max, y_step = nice_ceil(max_val)
        draw_panel(img, draw, (x0, y0, x0 + pw, y0 + ph), f"{title} ({unit})", unit, smap, y_max, y_step, scale=scale, compact=True)

    out = img.resize((W // scale, H // scale), Image.Resampling.LANCZOS)
    out_path = OUT_DIR / f"overview_{dtype}.png"
    out.save(out_path, optimize=True)
    return out_path


def make_excel(rows):
    wb = openpyxl.Workbook()
    ws_raw = wb.active
    ws_raw.title = "RawData"

    headers = ["size", "operation", "structure", "type", "avgNanos", "avgUs", "avgMs"]
    ws_raw.append(headers)
    hdr_fill = PatternFill("solid", fgColor="1E293B")
    hdr_font = XLFont(bold=True, color="FFFFFF")
    for col in range(1, len(headers) + 1):
        cell = ws_raw.cell(1, col)
        cell.fill = hdr_fill
        cell.font = hdr_font
        cell.alignment = Alignment(horizontal="center")

    for i, (size, op, struct, dtype, nanos) in enumerate(rows, start=2):
        ws_raw.append([size, op, struct, dtype, int(nanos), f"=E{i}/1000", f"=E{i}/1000000"])
        ws_raw.cell(i, 1).number_format = "#,##0"
        ws_raw.cell(i, 5).number_format = "#,##0"
        ws_raw.cell(i, 6).number_format = "#,##0.00"
        ws_raw.cell(i, 7).number_format = "#,##0.000"

    ws_raw.freeze_panes = "A2"
    ws_raw.auto_filter.ref = f"A1:G{len(rows) + 1}"
    for col_letter, width in [("A", 11), ("B", 16), ("C", 15), ("D", 10), ("E", 16), ("F", 14), ("G", 14)]:
        ws_raw.column_dimensions[col_letter].width = width

    last_raw = len(rows) + 1
    sub_fill = PatternFill("solid", fgColor="E2E8F0")
    sub_font = XLFont(bold=True, color="0F172A")

    for op, title, detail, unit, divisor in OPERATIONS:
        ws = wb.create_sheet(title=op)
        ws["A1"] = f"{title} — {detail} (values in {unit})"
        ws["A1"].font = XLFont(bold=True, size=13, color="0F172A")

        val_col = "F" if unit == "µs" else "G"
        num_fmt = "#,##0.00" if unit == "µs" else "#,##0.000"

        for block_idx, dtype in enumerate(TYPES):
            start_row = 3 + block_idx * 9
            ws.cell(start_row, 1, f"{dtype} ({unit})").font = XLFont(bold=True, size=11)
            hdr_row = start_row + 1
            ws.cell(hdr_row, 1, "size")
            for ci, s in enumerate(STRUCTURES, start=2):
                ws.cell(hdr_row, ci, s)
            for ci in range(1, 6):
                c = ws.cell(hdr_row, ci)
                c.fill = sub_fill
                c.font = sub_font
                c.alignment = Alignment(horizontal="center")

            for ri, sz in enumerate(SIZES, start=hdr_row + 1):
                ws.cell(ri, 1, sz).number_format = "#,##0"
                for ci, s in enumerate(STRUCTURES, start=2):
                    formula = (
                        f'=SUMIFS(RawData!${val_col}$2:${val_col}${last_raw},'
                        f'RawData!$A$2:$A${last_raw},$A{ri},'
                        f'RawData!$B$2:$B${last_raw},"{op}",'
                        f'RawData!$C$2:$C${last_raw},{openpyxl.utils.get_column_letter(ci)}${hdr_row},'
                        f'RawData!$D$2:$D${last_raw},"{dtype}")'
                    )
                    cell = ws.cell(ri, ci, formula)
                    cell.number_format = num_fmt

            # Native Excel XY ScatterChart with straight lines + markers
            chart = ScatterChart()
            chart.scatterStyle = "lineMarker"
            chart.title = f"{title} — {dtype}"
            chart.x_axis.title = "List Size (n)"
            chart.y_axis.title = f"Average Time ({unit})"
            chart.x_axis.axPos = "b"
            chart.y_axis.axPos = "l"
            chart.x_axis.delete = False
            chart.y_axis.delete = False
            chart.x_axis.tickLblPos = "nextTo"
            chart.y_axis.tickLblPos = "nextTo"
            chart.x_axis.number_format = "#,##0"
            chart.x_axis.scaling.min = 0
            chart.x_axis.scaling.max = 500000
            chart.y_axis.scaling.min = 0
            chart.legend.position = "b"
            chart.width = 16
            chart.height = 10

            xvalues = Reference(ws, min_col=1, min_row=hdr_row + 1, max_row=hdr_row + len(SIZES))
            for ci, s in enumerate(STRUCTURES, start=2):
                yvalues = Reference(ws, min_col=ci, min_row=hdr_row, max_row=hdr_row + len(SIZES))
                ser = Series(yvalues, xvalues, title_from_data=True)
                st = STYLES[s]
                hex_col = st["color"].lstrip("#")
                ser.graphicalProperties.line.solidFill = hex_col
                ser.graphicalProperties.line.width = 24000
                if st["dashed"]:
                    ser.graphicalProperties.line.prstDash = "dash"
                ser.marker.symbol = st["marker"]
                ser.marker.size = 6
                ser.marker.graphicalProperties.solidFill = hex_col
                ser.marker.graphicalProperties.line.solidFill = hex_col
                chart.series.append(ser)

            anchor = "G3" if block_idx == 0 else "G21"
            ws.add_chart(chart, anchor)

        for col_letter, width in [("A", 13), ("B", 15), ("C", 15), ("D", 15), ("E", 15)]:
            ws.column_dimensions[col_letter].width = width

    out_path = OUT_DIR / "charts-2026-11-29.xlsx"
    wb.save(out_path)
    return out_path


def main():
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    rows, lookup = load_data(CSV_PATH)
    created = []
    for op, title, detail, unit, divisor in OPERATIONS:
        created.append(make_operation_png(lookup, op, title, detail, unit, divisor))
    for dtype in TYPES:
        created.append(make_overview_png(lookup, dtype))
    created.append(make_excel(rows))
    for p in created:
        print(f"OK: {p.relative_to(ROOT)}")


if __name__ == "__main__":
    main()
