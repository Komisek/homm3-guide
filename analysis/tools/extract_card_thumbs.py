#!/usr/bin/env python3
"""Cut the embedded card thumbnails out of the official Content Guide PDFs (work files only).

Purpose: the Content Guides print card faces only as small pictures. To read unit
statistics we need each thumbnail at its native resolution together with the caption
printed under it. This tool writes

    <out_dir>/<product>/pNN-kk.png          native-resolution thumbnail (WORK FILE)
    <out_dir>/<product>/index.json          caption, page, section and pixel size per thumbnail
    <out_dir>/<product>/montage-XX.jpg      labelled, upscaled contact sheets for reading

The output is an intermediate work product for data extraction only. It must never be
copied into the analysis output or bundled with the app (official artwork).

Two steps, because the project venv has PyMuPDF (no Pillow) and the system Python has Pillow (no PyMuPDF):
    .venv/bin/python analysis/tools/extract_card_thumbs.py extract <official_pdf_dir> <components-raw.json> <out_dir>
    python3          analysis/tools/extract_card_thumbs.py montage <out_dir>
"""
import json
import os
import re
import sys

GUIDES = {
    "core": "HoMM-Core-Game-Content-Guide_EN.pdf",
    "tower-sg": "HoMM-Tower+SG-Content-Guide_EN.pdf",
    "rampart": "HoMM-Rampart-Content-Guide_EN.pdf",
    "fortress": "HoMM-Fortress-Content-Guide_EN.pdf",
    "inferno": "HoMM-Inferno-Content-Guide_EN.pdf",
    "battlefield": "HoMM-Battlefield-Content-Guide_EN.pdf",
    "stronghold": "HoMM-Stronghold-Content-Guide_EN.pdf",
    "conflux": "HoMM-Conflux-Content-Guide_EN.pdf",
    "cove": "HoMM-Cove-Content-Guide_EN.pdf",
    "naval-battles": "HoMM-Naval-Battles-Content-Guide_EN.pdf",
    "sg-regular": "HoMM-SG-Regular-Content-Guide_EN.pdf",
    "sg-crystal": "HoMM-SG-Crystal-Content-Guide_EN.pdf",
}


def page_captions(page):
    """Return caption lines (small font) as dicts with bbox and text."""
    out = []
    d = page.get_text("dict")
    for b in d.get("blocks", []):
        if b.get("type") != 0:
            continue
        for l in b.get("lines", []):
            spans = [s for s in l.get("spans", []) if s.get("text", "").strip()]
            if not spans:
                continue
            size = max(s["size"] for s in spans)
            if size >= 11:
                continue
            text = " ".join(s["text"].strip() for s in spans)
            x0 = min(s["bbox"][0] for s in spans)
            y0 = min(s["bbox"][1] for s in spans)
            x1 = max(s["bbox"][2] for s in spans)
            y1 = max(s["bbox"][3] for s in spans)
            out.append({"text": text, "bbox": (x0, y0, x1, y1)})
    return out


def caption_for(img_bbox, caps):
    """Join the caption lines printed directly below an image (same column)."""
    x0, y0, x1, y1 = img_bbox
    cx = (x0 + x1) / 2
    lines = []
    for c in caps:
        bx0, by0, bx1, by1 = c["bbox"]
        ccx = (bx0 + bx1) / 2
        if abs(ccx - cx) <= (x1 - x0) * 0.45 and -4 <= by0 - y1 <= 48:
            lines.append((by0, c["text"]))
    lines.sort()
    return " ".join(t for _, t in lines)


def section_for(sections, page_no, y):
    """Pick the section whose page range contains the page (last one starting before)."""
    best = None
    for s in sections:
        if s["pdf_page_start"] <= page_no <= s["pdf_page_end"]:
            best = s if best is None else best
            # when two sections share a page prefer the later one only if the page is its start page
            if s["pdf_page_start"] == page_no and best is not s:
                best = best  # resolved by caller with captions; keep first
    return best["title"] if best else None


def extract(pdf_dir, raw_json, out_dir):
    import numpy as np
    import pymupdf
    raw = json.load(open(raw_json))
    by_pid = {g["product_id"]: g for g in raw["guides"]}
    for pid, fn in GUIDES.items():
        doc = pymupdf.open(os.path.join(pdf_dir, fn))
        pdir = os.path.join(out_dir, pid)
        os.makedirs(pdir, exist_ok=True)
        sections = by_pid[pid]["sections"]
        name_to_sec = {}
        for s in sections:
            for it in s["items"]:
                if it.get("name"):
                    name_to_sec.setdefault((it["pdf_page"], it["name"]), s["title"])
        index = []
        for pno in range(len(doc)):
            page = doc[pno]
            caps = page_captions(page)
            infos = page.get_image_info(xrefs=True)
            seen = set()
            k = 0
            for inf in sorted(infos, key=lambda i: (round(i["bbox"][1] / 20), i["bbox"][0])):
                w, h = inf["width"], inf["height"]
                if min(w, h) < 120 or max(w, h) > 700:
                    continue  # skip frames, backgrounds, masks
                bbox = tuple(inf["bbox"])
                key = (inf["xref"], tuple(round(v) for v in bbox))
                if key in seen or inf["xref"] == 0:
                    continue
                seen.add(key)
                try:
                    pix = pymupdf.Pixmap(doc, inf["xref"])
                    if pix.colorspace is None:
                        continue  # stencil mask
                    if pix.colorspace.n != 3 or pix.alpha:
                        pix = pymupdf.Pixmap(pymupdf.csRGB, pix)
                    if pix.n < 3:
                        continue
                    arr = np.frombuffer(pix.samples, dtype=np.uint8)
                    if int(arr.max()) - int(arr.min()) < 40:
                        continue  # nearly uniform picture (shadow / mask stored as RGB)
                except Exception as e:  # pragma: no cover
                    print("  !", pid, pno + 1, inf["xref"], e)
                    continue
                cap = caption_for(bbox, caps)
                k += 1
                fname = f"p{pno + 1:02d}-{k:02d}.png"
                pix.save(os.path.join(pdir, fname))
                m = re.match(r"^(.*?)\s*\(×\s*(\d+)\)", cap)
                name = m.group(1).strip() if m else None
                sec = name_to_sec.get((pno + 1, name)) if name else None
                if sec is None:
                    sec = section_for(sections, pno + 1, bbox[1])
                index.append({
                    "file": fname, "pdf_page": pno + 1, "section": sec, "caption": cap,
                    "name": name, "count": int(m.group(2)) if m else None,
                    "native_px": [w, h], "bbox_pt": [round(v, 1) for v in bbox],
                })
        json.dump(index, open(os.path.join(pdir, "index.json"), "w"), ensure_ascii=False, indent=1)
        print(f"{pid:14s} thumbnails={len(index):4d}")


def montage(out_dir):
    from PIL import Image, ImageDraw, ImageFont
    font = ImageFont.load_default(size=22)
    small = ImageFont.load_default(size=18)
    for pid in GUIDES:
        pdir = os.path.join(out_dir, pid)
        index = json.load(open(os.path.join(pdir, "index.json")))
        for old in [f for f in os.listdir(pdir) if f.startswith("montage-")]:
            os.remove(os.path.join(pdir, old))
        per, cols, sheets = 8, 4, 0
        sheet_index = []
        for s0 in range(0, len(index), per):
            chunk = index[s0:s0 + per]
            cells = []
            for e in chunk:
                im = Image.open(os.path.join(pdir, e["file"])).convert("RGB")
                sc = 640 / max(im.size)
                im = im.resize((round(im.width * sc), round(im.height * sc)), Image.LANCZOS)
                cells.append((e, im))
            cw, ch = 660, 640 + 78
            rows = (len(cells) + cols - 1) // cols
            M = Image.new("RGB", (cw * cols, ch * rows), "white")
            dr = ImageDraw.Draw(M)
            for i, (e, im) in enumerate(cells):
                x = (i % cols) * cw
                y = (i // cols) * ch
                M.paste(im, (x + (cw - im.width) // 2, y + 74 + (640 - im.height) // 2))
                dr.text((x + 6, y + 4), f"{e['file'][:-4]}  [{(e['section'] or '?')[:34]}]", fill="black", font=small)
                dr.text((x + 6, y + 30), (e["caption"] or "(no caption)")[:48], fill=(160, 0, 0), font=font)
            sheets += 1
            name = f"montage-{sheets:02d}.jpg"
            M.save(os.path.join(pdir, name), quality=90)
            sheet_index.append({"montage": name, "files": [e["file"] for e in chunk]})
        json.dump(sheet_index, open(os.path.join(pdir, "montages.json"), "w"), indent=1)
        print(f"{pid:14s} thumbnails={len(index):4d} montages={sheets}")


if __name__ == "__main__":
    if sys.argv[1] == "extract":
        extract(*sys.argv[2:5])
    elif sys.argv[1] == "montage":
        montage(sys.argv[2])
    else:
        sys.exit(__doc__)
