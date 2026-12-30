#!/usr/bin/env python3
"""Build labelled reading sheets (work files) from the thumbnails cut by extract_card_thumbs.py.

The sheets are only an aid for transcribing game data (unit statistics, hero statistics,
building names/costs) into JSON. They contain official artwork and therefore stay under
work/ - never copy them into analysis/ or into the app.

Usage (system Python with Pillow):
    python3 analysis/tools/make_read_sheets.py work/cards work/sheets
"""
import json
import os
import re
import sys

from PIL import Image, ImageDraw, ImageFont

JOBS = {
    # job id: (products, section predicate, cards per sheet, columns, long side px)
    "units-A": (["core"], lambda t: "UNIT" in t and "AI" not in t, 8, 4, 640),
    "units-B": (["tower-sg", "rampart", "fortress", "inferno"],
                lambda t: ("UNIT" in t and "AI" not in t) or "WAR MACHINE" in t, 8, 4, 640),
    "units-C": (["stronghold", "conflux", "cove"],
                lambda t: ("UNIT" in t and "LEAFLET" not in t) or "WAR MACHINE" in t, 8, 4, 640),
    "units-D": (["sg-regular", "naval-battles"],
                lambda t: ("UNIT" in t and "LEAFLET" not in t) or "WAR MACHINE" in t or "CREATURE BANK" in t, 8, 4, 640),
    "heroes-1": (["core", "tower-sg", "rampart", "fortress", "inferno"],
                 lambda t: "HERO CARD" in t and "AI" not in t, 4, 2, 1200),
    "heroes-2": (["stronghold", "conflux", "cove", "sg-regular"],
                 lambda t: "HERO CARD" in t and "AI" not in t, 4, 2, 1200),
}


def overlap(a, b):
    ax0, ay0, ax1, ay1 = a
    bx0, by0, bx1, by1 = b
    w = min(ax1, bx1) - max(ax0, bx0)
    h = min(ay1, by1) - max(ay0, by0)
    if w <= 0 or h <= 0:
        return 0.0
    return (w * h) / min((ax1 - ax0) * (ay1 - ay0), (bx1 - bx0) * (by1 - by0))


def dedupe(entries):
    """Drop stacked duplicate pictures (shadow layers); keep the largest of each stack."""
    kept = []
    for e in entries:
        dup = None
        for k in kept:
            if k["pdf_page"] == e["pdf_page"] and overlap(k["bbox_pt"], e["bbox_pt"]) > 0.6:
                dup = k
                break
        if dup is None:
            kept.append(e)
        elif e["native_px"][0] * e["native_px"][1] > dup["native_px"][0] * dup["native_px"][1]:
            kept[kept.index(dup)] = e
    return kept


def fix_sections(idx):
    """Pictures without an own "(xN)" caption (reverse sides) inherit the section of the nearest named picture."""
    named = [e for e in idx if e.get("name")]
    for e in idx:
        if e.get("name"):
            continue
        cands = [n for n in named if n["pdf_page"] == e["pdf_page"]]
        if not cands:
            continue
        ey = (e["bbox_pt"][1] + e["bbox_pt"][3]) / 2
        ex = (e["bbox_pt"][0] + e["bbox_pt"][2]) / 2
        best = min(cands, key=lambda n: (abs((n["bbox_pt"][1] + n["bbox_pt"][3]) / 2 - ey) * 3
                                         + abs((n["bbox_pt"][0] + n["bbox_pt"][2]) / 2 - ex)))
        e["section"] = best["section"]
    return idx


def main():
    cards_dir, out_dir = sys.argv[1:3]
    font = ImageFont.load_default(size=22)
    small = ImageFont.load_default(size=18)
    for job, (pids, pred, per, cols, side) in JOBS.items():
        jdir = os.path.join(out_dir, job)
        os.makedirs(jdir, exist_ok=True)
        for old in os.listdir(jdir):
            os.remove(os.path.join(jdir, old))
        entries = []
        for pid in pids:
            idx = fix_sections(json.load(open(os.path.join(cards_dir, pid, "index.json"))))
            sel = [e for e in idx if e["section"] and pred(e["section"].upper())]
            if job.startswith("heroes"):
                # hero cards are landscape; drop the decorative strip pictures
                sel = [e for e in sel if e["native_px"][0] > e["native_px"][1] and 1.2 < e["native_px"][0] / e["native_px"][1] < 1.6
                       and e["caption"]]
            else:
                sel = [e for e in sel if e["native_px"][1] > e["native_px"][0] and e["caption"]]
            sel = dedupe(sel)
            group = None
            for e in sel:
                m = re.match(r"REVERSE\s*-\s*(.*)", e["caption"])
                if m and not job.startswith("heroes"):
                    group = m.group(1).strip()
                e2 = dict(e)
                e2["product"] = pid
                e2["card_id"] = f"{pid}/{e['file'][:-4]}"
                e2["back_group"] = None if job.startswith("heroes") else group
                e2["is_reverse"] = bool(m)
                entries.append(e2)
        sheets = []
        for n, s0 in enumerate(range(0, len(entries), per), 1):
            chunk = entries[s0:s0 + per]
            ims = []
            for e in chunk:
                im = Image.open(os.path.join(cards_dir, e["product"], e["file"])).convert("RGB")
                sc = side / max(im.size)
                ims.append(im.resize((round(im.width * sc), round(im.height * sc)), Image.LANCZOS))
            cw = max(i.width for i in ims) + 40
            chh = max(i.height for i in ims) + 78
            rows = (len(ims) + cols - 1) // cols
            M = Image.new("RGB", (cw * cols, chh * rows), "white")
            dr = ImageDraw.Draw(M)
            for i, (e, im) in enumerate(zip(chunk, ims)):
                x = (i % cols) * cw
                y = (i // cols) * chh
                M.paste(im, (x + (cw - im.width) // 2, y + 74))
                dr.text((x + 6, y + 4), f"{e['card_id']}  [{e['section'][:30]}]", fill="black", font=small)
                dr.text((x + 6, y + 30), e["caption"][:52], fill=(160, 0, 0), font=font)
            name = f"sheet-{n:02d}.jpg"
            M.save(os.path.join(jdir, name), quality=90)
            sheets.append({"sheet": name, "cards": [
                {k: e[k] for k in ("card_id", "product", "pdf_page", "section", "caption", "name", "count",
                                   "back_group", "is_reverse", "native_px")} for e in chunk]})
        json.dump({"job": job, "sheets": sheets}, open(os.path.join(jdir, "index.json"), "w"),
                  ensure_ascii=False, indent=1)
        print(f"{job:9s} cards={len(entries):4d} sheets={len(sheets)}")


if __name__ == "__main__":
    main()
