#!/usr/bin/env python3
"""Parse the official Archon "Content Guide" PDFs into a structured component catalogue.

Analysis tooling only (not app code). Reads the PDFs read-only and writes JSON.

Each content-guide page shows component pictures with a caption under each picture, e.g.
"Offense (x2)"; a section starts with a big title ("ABILITY CARD") followed by
"IN TOTAL: 30   SIZE: 63x88 mm". The text layer is reliable for names and counts, so we
extract words with coordinates (PyMuPDF), rebuild the captions column by column and group
them into sections. Section totals are re-added and compared with the printed "IN TOTAL".

Usage:  .venv/bin/python analysis/tools/parse_content_guides.py <official-pdf-dir> <out.json>
"""
import json
import re
import sys
from pathlib import Path

import pymupdf

GUIDES = [
    # product id, file name, printed title
    ("core", "HoMM-Core-Game-Content-Guide_EN.pdf"),
    ("tower-sg", "HoMM-Tower+SG-Content-Guide_EN.pdf"),
    ("rampart", "HoMM-Rampart-Content-Guide_EN.pdf"),
    ("fortress", "HoMM-Fortress-Content-Guide_EN.pdf"),
    ("inferno", "HoMM-Inferno-Content-Guide_EN.pdf"),
    ("battlefield", "HoMM-Battlefield-Content-Guide_EN.pdf"),
    ("stronghold", "HoMM-Stronghold-Content-Guide_EN.pdf"),
    ("conflux", "HoMM-Conflux-Content-Guide_EN.pdf"),
    ("cove", "HoMM-Cove-Content-Guide_EN.pdf"),
    ("naval-battles", "HoMM-Naval-Battles-Content-Guide_EN.pdf"),
    ("sg-regular", "HoMM-SG-Regular-Content-Guide_EN.pdf"),
    ("sg-crystal", "HoMM-SG-Crystal-Content-Guide_EN.pdf"),
]

COUNT_RE = re.compile(r"\(\s*[×xX]\s*(\d+)\s*\)")
TOTAL_RE = re.compile(r"IN\s+TOTAL\s*:\s*(\d+)", re.I)
SIZE_RE = re.compile(r"SIZE\s*:\s*(.+?)\s*mm", re.I)


def spans(page):
    out = []
    d = page.get_text("dict")
    for b in d["blocks"]:
        if b.get("type") != 0:
            continue
        for l in b["lines"]:
            for s in l["spans"]:
                t = s["text"]
                if not t.strip():
                    continue
                x0, y0, x1, y1 = s["bbox"]
                out.append({"t": t.strip(), "x0": x0, "y0": y0, "x1": x1, "y1": y1, "size": round(s["size"], 1)})
    return out


def cluster_captions(sp):
    """Group small-font spans into captions: same column (x overlap) and close vertically."""
    sp = sorted(sp, key=lambda s: (round(s["y0"]), s["x0"]))
    caps = []
    for s in sp:
        placed = False
        for c in caps:
            x_overlap = min(c["x1"], s["x1"]) - max(c["x0"], s["x0"])
            v_gap = s["y0"] - c["y1"]
            same_line = abs(s["y0"] - c["last_y0"]) < 3
            if same_line and 0 <= s["x0"] - c["line_x1"] < 6:
                c["parts"][-1] += " " + s["t"]
                c["x1"] = max(c["x1"], s["x1"]); c["line_x1"] = s["x1"]; c["y1"] = max(c["y1"], s["y1"])
                placed = True
                break
            if (not same_line) and -4 <= v_gap < 9 and x_overlap > -25 and abs(((c["x0"] + c["x1"]) / 2) - ((s["x0"] + s["x1"]) / 2)) < 60:
                c["parts"].append(s["t"])
                c["x0"] = min(c["x0"], s["x0"]); c["x1"] = max(c["x1"], s["x1"])
                c["y1"] = max(c["y1"], s["y1"]); c["last_y0"] = s["y0"]; c["line_x1"] = s["x1"]
                placed = True
                break
        if not placed:
            caps.append({"parts": [s["t"]], "x0": s["x0"], "x1": s["x1"], "y0": s["y0"], "y1": s["y1"],
                         "last_y0": s["y0"], "line_x1": s["x1"]})
    return caps


def parse_guide(pdf_path):
    doc = pymupdf.open(pdf_path)
    sections = []
    cur = None
    loose = []
    version = None
    for pno in range(len(doc)):
        page = doc[pno]
        sp = spans(page)
        if not sp:
            continue
        for s in sp:
            m = re.search(r"Version\s*:?\s*([0-9.]+\s*\w*)", s["t"])
            if m:
                version = m.group(1).strip()
        # font sizes in these guides: section title 30 pt, "IN TOTAL / SIZE" line 12 pt,
        # captions 9.6 pt, page number 14 pt (ignored)
        big = [s for s in sp if s["size"] >= 20]
        mid = [s for s in sp if 11 <= s["size"] < 13]
        small = [s for s in sp if s["size"] < 11]
        # events on this page in vertical order
        events = []
        # titles: merge big spans on the same line, dedupe shadow copies
        tl = {}
        for s in big:
            tl.setdefault(round(s["y0"] / 6), []).append(s)
        for k, ss in tl.items():
            ss = sorted(ss, key=lambda s: s["x0"])
            words = []
            for s in ss:
                if s["t"] not in words:
                    words.append(s["t"])
            title = " ".join(words)
            title = re.sub(r"\s+", " ", title).strip()
            events.append((min(s["y0"] for s in ss), "title", title))
        ml = {}
        for s in mid:
            ml.setdefault(round(s["y0"] / 6), []).append(s)
        for k, ss in ml.items():
            txt = " ".join(dict.fromkeys(s["t"] for s in sorted(ss, key=lambda s: s["x0"])))
            events.append((min(s["y0"] for s in ss), "meta", txt))
        for c in cluster_captions(small):
            txt = re.sub(r"\s+", " ", " ".join(c["parts"])).strip()
            events.append((c["y0"], "cap", (txt, round(c["x0"]), round(c["y0"]))))
        # order: by row (y), captions within the same row by x
        def key(e):
            y = e[0]
            x = e[2][1] if e[1] == "cap" else 0
            return (round(y / 12), x)
        events.sort(key=key)
        pending_title = None
        for y, kind, val in events:
            if kind == "title":
                if re.fullmatch(r"\d+", val):
                    continue
                pending_title = val if pending_title is None else pending_title + " " + val
            elif kind == "meta":
                m = TOTAL_RE.search(val)
                if m and pending_title:
                    cur = {"title": pending_title, "printed_total": int(m.group(1)), "size_mm": None,
                           "pdf_page_start": pno + 1, "items": []}
                    sm = SIZE_RE.search(val)
                    if sm:
                        cur["size_mm"] = sm.group(1).strip()
                    sections.append(cur)
                    pending_title = None
                elif cur is not None and SIZE_RE.search(val) and not cur["size_mm"]:
                    cur["size_mm"] = SIZE_RE.search(val).group(1).strip()
            else:
                txt, x, yy = val
                if re.fullmatch(r"\d+", txt):
                    continue  # page number
                item = {"caption": txt, "pdf_page": pno + 1}
                m = COUNT_RE.search(txt)
                if m:
                    item["count"] = int(m.group(1))
                    item["name"] = COUNT_RE.sub("", txt).strip(" -")
                    item["name"] = re.sub(r"\s+", " ", item["name"]).strip()
                if cur is None:
                    loose.append(item)
                else:
                    cur["items"].append(item)
    return {"version_printed": version, "pdf_pages": len(doc), "sections": sections, "loose_text": loose}


def postprocess(guide):
    """Attach attribute captions (Base:/Color:/REVERSE) and compute totals."""
    for sec in guide["sections"]:
        items = []
        group = None
        for it in sec["items"]:
            cap = it["caption"]
            if "count" not in it:
                if cap.upper().startswith("REVERSE"):
                    g = cap.split("-", 1)[1].strip() if "-" in cap else None
                    if g:
                        group = g
                    items.append({"kind": "reverse", "caption": cap, "pdf_page": it["pdf_page"]})
                elif re.match(r"(Base|Color|Colour)\s*:", cap) and items and items[-1].get("kind") == "item":
                    items[-1].setdefault("attributes", []).append(cap)
                else:
                    items.append({"kind": "note", "caption": cap, "pdf_page": it["pdf_page"]})
                continue
            rec = {"kind": "item", "name": it["name"], "count": it["count"], "pdf_page": it["pdf_page"]}
            # attributes embedded in the caption (e.g. "... Base: 25 mm Color: blue")
            am = re.search(r"\s(Base\s*:.*|Color\s*:.*)$", rec["name"])
            if am:
                rec["attributes"] = [am.group(1).strip()]
                rec["name"] = rec["name"][: am.start()].strip()
            if group:
                rec["after_reverse"] = group
            items.append(rec)
        sec["items"] = items
        sec["sum_of_item_counts"] = sum(i["count"] for i in items if i["kind"] == "item")
        sec["total_matches"] = sec["sum_of_item_counts"] == sec["printed_total"]
        sec["pdf_page_end"] = max([sec["pdf_page_start"]] + [i["pdf_page"] for i in items])
    return guide


def main():
    src = Path(sys.argv[1])
    out = Path(sys.argv[2])
    result = {"_about": "Parsed from the official Archon Content Guide PDFs (text layer + coordinates). "
                        "Names and counts are official facts; 'kind', 'after_reverse' and totals checks are ours.",
              "guides": []}
    for pid, fn in GUIDES:
        g = postprocess(parse_guide(src / fn))
        g = {"product_id": pid, "source_file": fn, **g}
        result["guides"].append(g)
        bad = [s for s in g["sections"] if not s["total_matches"]]
        print(f"{pid:14s} sections={len(g['sections']):3d} mismatched_totals={len(bad)} loose={len(g['loose_text'])}")
        for s in bad:
            print(f"     ! {s['title']!r} p{s['pdf_page_start']}: printed {s['printed_total']} vs summed {s['sum_of_item_counts']}")
    out.write_text(json.dumps(result, ensure_ascii=False, indent=1), encoding="utf-8")


if __name__ == "__main__":
    main()
