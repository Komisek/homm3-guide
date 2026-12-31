#!/usr/bin/env python3
"""Builds the app's content files (app/src/main/assets/content) from analysis/data and content/.

Usage: tools/build_content.py [--out DIR] [--report]

analysis/data holds the facts, content/ holds our own texts in English and Czech. The result is deterministic: the
same input always gives the same files. Any broken page reference, link or name stops the build.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import re
import sys
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / "tools"))

from h3g.cites import Citations  # noqa: E402
from h3g.kits import Kits, signs, starting_units  # noqa: E402
from h3g.maps import back_name, drawing, read_layouts  # noqa: E402
from h3g.parts import PartNames  # noqa: E402
from h3g.pictures import FIGURE_PLACES, PLAY_PAGES, Pictures, Sides, caption_key, share  # noqa: E402
from h3g.scenario_parts import ScenarioParts  # noqa: E402
from h3g.text import ContentError, Record, localized, read_pairs, read_records, read_rows  # noqa: E402

DATA = ROOT / "analysis" / "data"
CONTENT = ROOT / "content"
SCREENS = {"symbols", "locations", "units", "towns", "tiles", "campaigns", "heroes", "tutorial", "glossary", "scenarios"}
SCHEMA_VERSION = 1
PICTURE_FORMAT = 1  # raise it when the app must cut all pictures again, although the documents are the same
# Field names and checking remarks inside the texts of analysis/data, and what the reader sees instead.
WORDING = [(re.compile(pattern), text) for pattern, text in [
    (r"see the conditional entries in timed_events|see the timed_events entries flagged as spoilers",
     "see the spoilers under the timed events"),
    (r"recorded as a spoiler item in additional_rules", "listed as a spoiler under the additional rules"),
    (r"the spoiler item in additional_rules", "the spoiler under the additional rules"),
    (r"recorded under starting_income", "listed with the starting income"),
    (r"round_limit_rule", "the round limit"),
    (r"\s*\(see (issues|'locations')\)", ""),
    (r"\b(under|see) (timed|additional)_(events|rules)", r"\1 the \2 \3"),
    (r"\s*(All t|The t|T)ile counts( in the picture| in both pictures)? match the (MAP SETUP )?lists?( \([^)]*\))?\.", ""),
]]

# The data describes the small icons of the cards. Next to a word that already says it, the description is only noise.
ICON_REMARK = re.compile(r" \((?:printed as a )?[A-Za-z-]+(?: [a-z-]+)? icon\)(?!\S*:)")

# So many pictures stand for a family of components that the rulebooks do not show.
FAMILY_FIGURES = 6

# Names of the statistic cards in the Czech Rulebook. Ability and Specialty cards are printed in English in every edition.
CARD_NAMES = {"Attack": "Útok", "Defense": "Obrana", "Power": "Moc", "Knowledge": "Vědomosti", "Magic Arrow": "Magický šíp"}


def card_name(name: str):
    """A card of a starting deck, with its Czech name where the Rulebook has one."""
    specialty = re.fullmatch(r"(.+) \(Specialty card with the numeral (\w+)\)", name)
    if specialty:
        return localized(f"{specialty[1]} (Specialty card {specialty[2]})", f"{specialty[1]} (karta zaměření {specialty[2]})")
    return localized(name, CARD_NAMES.get(name))


def load(name: str):
    return json.loads((DATA / name).read_text(encoding="utf-8"))


def squash(text: str) -> str:
    return re.sub(r"\s+", " ", text).strip()


class Phrasebook:
    """English to Czech pairs for texts that come from analysis/data. Unknown texts stay English."""

    def __init__(self, files: list[Path] | None = None) -> None:
        self.pairs: dict[str, tuple[str, str]] = {}
        self.used: set[str] = set()
        self.missing: dict[str, list[tuple[str, str]]] = {}
        self.seen: dict[str, dict[str, str]] = {}  # scope -> English text -> where it occurs first
        self.total: Counter[str] = Counter()
        self.fixes = self._read(CONTENT / "en-fixes.txt", {})
        self.fixes_used: set[str] = set()
        for path in sorted((CONTENT / "cs").rglob("*.txt")) if files is None else files:
            self._read(path, self.pairs)

    @staticmethod
    def _read(path: Path, target: dict[str, tuple[str, str]]) -> dict[str, tuple[str, str]]:
        english = None
        for number, raw in enumerate(path.read_text(encoding="utf-8").splitlines(), start=1):
            line = raw.strip()
            if not line or line.startswith("#"):
                continue
            where = f"{path}:{number}"
            if raw.startswith("~"):
                if english is None:
                    raise ContentError(f"{where}: '~' line without an English line before it")
                czech = line[1:].strip()
                if czech:
                    if english in target and target[english][0] != czech:
                        raise ContentError(f"{where}: two different translations of '{english[:60]}'")
                    target[english] = (czech, where)
                english = None
            else:
                english = squash(line)
        return target

    def text(self, scope: str, path: str, value: str | None):
        """The text for the app, or None when it is empty or was dropped on purpose."""
        if value is None or not squash(str(value)):
            return None
        english = squash(str(value))
        if english in self.fixes:
            self.fixes_used.add(english)
            english = self.fixes[english][0]
            if english == "-":
                return None
        for pattern, wording in WORDING:
            english = pattern.sub(wording, english)
        if scope == "abilities":
            english = ICON_REMARK.sub("", english).replace(" damage markers", " damage").replace(" damage marker", " damage")
        self.total[scope] += 1
        self.seen.setdefault(scope, {}).setdefault(english, path)
        if english in self.pairs:
            self.used.add(english)
            return localized(english, self.pairs[english][0])
        self.missing.setdefault(scope, []).append((path, english))
        return english


class Builder:
    def __init__(self, czech: list[Path] | None = None) -> None:
        self.files: dict[str, object] = {}
        self.notes: list[str] = []
        self.words = Phrasebook(czech)
        self._sources()
        self._products()
        self._picture_sides()

    # ------------------------------------------------------------------ helpers

    def tr(self, scope: str, path: str, value):
        return self.words.text(scope, path, value)

    def product_list(self, record: Record) -> list[str]:
        products = record.words("products")
        for product in products:
            if product not in self.products:
                raise ContentError(f"{record.file}:{record.line}: unknown product '{product}'")
        return products

    def cites(self, record: Record, key: str = "cites") -> list[str]:
        return self.citations.many(record.words(key), f"{record.file}:{record.line}")

    def blocks(self, record: Record, skip: tuple[str, ...] = ()) -> list[dict]:
        result = []
        for block in record.blocks:
            if block.kind in skip:
                continue
            where = f"{record.file}:{block.line}"
            item: dict = {"k": block.kind}
            if block.kind in ("t", "d"):
                item["id"] = block.key
            else:
                if block.cs is None:
                    raise ContentError(f"{where}: the Czech line is missing")
                item["t"] = localized(block.en, block.cs)
            if block.number is not None:
                item["n"] = block.number
            if block.icon:
                item["icon"] = block.icon
            if block.picture:
                item["pic"] = self.pictures.use(block.picture)
            if block.kind == "a":
                item["cost"], item["link"] = localized(block.cost, block.cost_cs), block.key
            if block.refs:
                item["c"] = self.citations.many(block.refs, where)
            result.append(item)
        return result

    # ------------------------------------------------------------------ sources and products

    def _sources(self) -> None:
        data = load("sources.json")
        labels = {row[0]: row[1:] for row in read_rows(CONTENT / "sources.txt", 5)}
        documents = []
        pages = {}
        codes = {}
        for doc in data["documents"]:
            code, chip, chip_cs, title_cs = labels.pop(doc["id"])
            pages[doc["id"]] = doc["pages"]
            codes[code] = doc["id"]
            documents.append({
                "id": doc["id"], "code": code, "kind": doc["kind"],
                "title": localized(doc["title"], title_cs), "chip": localized(chip, chip_cs),
                "product": doc["product"], "url": doc["url"],
                "urlCs": (doc.get("czech_companion") or {}).get("url"),
                "pages": doc["pages"], "version": doc["version_printed"],
            })
        if labels:
            raise ContentError(f"content/sources.txt: unknown documents {sorted(labels)}")
        self.citations = Citations(codes, pages)
        titles = {row[0]: row[1:] for row in read_rows(CONTENT / "links.txt", 3)}
        links = []
        for kind, group in (("official", "landing_pages"), ("official", "other_official_links"), ("community", "community_sources_unofficial")):
            links += [{"id": x["id"], "kind": kind, "title": localized(*titles.pop(x["id"])), "url": x["url"]} for x in data[group]]
        if titles:
            raise ContentError(f"content/links.txt: unknown links {sorted(titles)}")
        checked = max(d["http_check"]["date"] for d in data["documents"] if d.get("http_check"))
        self.files["sources"] = {"checked": checked, "documents": documents, "links": links}

    def _products(self) -> None:
        texts = {r.id: r for r in read_records(CONTENT / "products.txt")}
        self.products: dict[str, dict] = {}
        for product in load("components.json")["products"]:
            record = texts.pop(product["id"])
            self.products[product["id"]] = {
                "id": product["id"], "name": record.text("title"), "short": record.text("short"),
                "about": localized(record.blocks[0].en, record.blocks[0].cs),
                "wave": product["wave"], "factions": product["factions"],
                "book": record.head.get("book"), "guide": self._guide(product["id"]),
                "exampleBox": product["pavel_box"],
            }
        if texts:
            raise ContentError(f"content/products.txt: unknown products {sorted(texts)}")
        self.files["products"] = list(self.products.values())

    def _guide(self, product: str) -> str | None:
        for doc in self.files["sources"]["documents"]:
            if doc["product"] == product and doc["kind"] == "content_guide":
                return doc["id"]
        return None

    # ------------------------------------------------------------------ pictures

    def _picture_sides(self) -> None:
        """The pictures of all parts of the content guides: by section of the catalogue, and by page and caption."""
        self.pictures = Pictures(CONTENT / "pictures")
        self.part_pics: dict[str, list[list[str]]] = {}
        self.card_pics: dict[tuple[str, int, str], list[list[str]]] = {}
        # Pictures from another book for a section with one part, where the guide itself shows the wrong thing.
        better = {place.removeprefix("part/"): f"{document}/{page}/{name}"
                  for name, document, page, _, places, *_ in read_rows(CONTENT / "pictures" / "figures.txt", 7)
                  for place in places.split() if place.startswith("part/")}
        for product in load("components.json")["products"]:
            guide = self._guide(product["id"])
            if guide is None:
                continue
            sides = Sides(self.pictures, guide)
            for section in product["sections"]:
                found = sides.section(section["items"])
                if section["id"] in better:
                    if len(found) != 1:
                        raise ContentError(f"content/pictures/figures.txt: 'part/{section['id']}' has more than one part")
                    found = [[better.pop(section["id"])]]
                found = [[self.pictures.use(id_) for id_ in ids] for ids in found]
                self.part_pics[section["id"]] = found
                for item, pics in zip(section["items"], found):
                    if pics:
                        key = (guide, item["pdf_page"], caption_key(item.get("name") or item.get("caption")))
                        self.card_pics.setdefault(key, []).append(pics)
        if better:
            raise ContentError(f"content/pictures/figures.txt: unknown parts {sorted(better)}")

    def _card(self, source: dict, caption: str) -> list[str]:
        """Front and reverse of a part by page and caption. Equal captions of one page go by their order."""
        key = (source["doc"], source["page"], caption_key(caption))
        found = self.card_pics.get(key)
        if not found:
            raise ContentError(f"measured.json: no picture for '{caption}' on {source['doc']} page {source['page']}")
        return found.pop(0) if len(found) > 1 else found[0]

    def _family_figures(self, family: str) -> list[dict]:
        """The books show no picture of some component families. The first parts of every section of the catalogue say as much."""
        sections = [(section["title"], items) for product in self.files["components"]["products"] for section in product["sections"]
                    if (items := [i for i in section["items"] if i.get("family", section["family"]) == family and i.get("pics")])]
        rows = [[(title, items[n]) for title, items in sections if len(items) > n] for n in range(FAMILY_FIGURES)]
        chosen = [entry for row in rows for entry in row][:max(FAMILY_FIGURES, len(sections))]
        # One part for each of many sections stands for its section.
        by_section = len(chosen) == len(sections) > 1
        return [{"pic": item["pics"][0], "title": title if by_section else item["name"]} for title, item in chosen]

    def picture_files(self) -> None:
        """What the app needs to cut the pictures out of the official documents."""
        figures: dict[str, list[dict]] = {}
        known = {f"family/{f}" for f in self.family_ids} | {f"location/{i}" for i in self.location_ids} | self.article_ids \
            | {f"setup/{s['id']}" for s in self.files["setup"]} | {f"play/{p}" for p in PLAY_PAGES} \
            | {"tutorial/s0"} | {f"tutorial/{letter}{s['n']}" for letter, part in (("s", "setup"), ("r", "round")) for s in self.files["tutorial"][part]} \
            | {f"tutorial/l{n + 1}" for n in range(len(self.files["tutorial"]["later"]))}
        for name, document, page, _, places, en, cs in read_rows(CONTENT / "pictures" / "figures.txt", 7):
            pic = self.pictures.use(f"{document}/{page}/{name}")
            for where in (place for place in places.split() if not place.startswith("part/")):
                if where not in known or not FIGURE_PLACES.match(where):
                    raise ContentError(f"content/pictures/figures.txt: '{name}' belongs to the unknown place '{where}'")
                figures.setdefault(where, []).append({"pic": pic, "title": localized(en, cs)})
        for family in sorted(self.family_ids):
            if f"family/{family}" not in figures:
                figures[f"family/{family}"] = self._family_figures(family)
        self.files["figures"] = figures

        documents, places, pictures = [], {}, {}
        used = sorted(self.pictures.used, key=list(self.pictures.all).index)
        for id_ in used:
            picture = self.pictures.all[id_]
            document = self.pictures.documents[picture["doc"]]
            if picture["doc"] not in places:
                places[picture["doc"]] = len(documents)
                source = next(d for d in self.files["sources"]["documents"] if d["id"] == picture["doc"])
                own = [self.pictures.all[u] for u in used if u.startswith(picture["doc"] + "/")]
                documents.append({"id": source["id"], "product": source["product"], "url": source["url"], "bytes": document["bytes"],
                                  "sha256": document["sha256"], "pages": document["pages"], "size": document["size"],
                                  "count": len(own), "cached": sum(p["jpeg"] for p in own)})
            width, height = document["size"]
            left, top, right, bottom = picture["box"]
            pictures[id_] = compact({
                "doc": places[picture["doc"]], "page": picture["page"] - 1,
                "at": [share(left, width), share(top, height), share(right, width), share(bottom, height)],
                "shape": None if picture["shape"] == "rect" else picture["shape"], "scale": picture.get("scale"), "print": picture["print"],
            })
        sites, web = self._web_pictures()
        self.files["pictures"] = {"format": PICTURE_FORMAT, "documents": documents, "pictures": pictures, "sites": sites, "web": web}

    def _web_pictures(self) -> tuple[list[dict], dict[str, dict]]:
        """The Pack sides of the Unit cards, which no PDF shows well enough: addresses on a web site, nothing more. Without wiki.txt there are none."""
        folder = CONTENT / "pictures"
        if not (folder / "wiki.txt").exists():
            return [], {}
        measured = json.loads((folder / "wiki-measured.json").read_text(encoding="utf-8"))
        records = read_records(folder / "sites.txt")
        order = {r.id: n for n, r in enumerate(records)}
        units = {u["id"]: u for u in self.files["units"]}
        web = {}
        for unit, site, name in read_rows(folder / "wiki.txt", 3):
            if unit not in units or units[unit]["side"] != "few":
                raise ContentError(f"content/pictures/wiki.txt: '{unit}' is no unit with a Pack side")
            id_ = f"{site}/{name}"
            web[id_] = {"site": order[site], "file": name, "product": units[unit]["product"], **measured.pop(id_)}
            units[unit]["pack"] = id_
        if measured:
            raise ContentError(f"content/pictures/wiki-measured.json: not in wiki.txt: {sorted(measured)}")
        if missing := [u["id"] for u in units.values() if u["side"] == "few" and "pack" not in u]:
            raise ContentError(f"content/pictures/wiki.txt: no picture of the Pack side of {missing}")
        sites = [{"id": r.id, "name": r.text("name"), "home": r.head["home"], "files": r.head["files"], "checked": r.head["checked"],
                  "note": localized(r.blocks[0].en, r.blocks[0].cs)} for r in records]
        return sites, web

    # ------------------------------------------------------------------ glossary and aliases

    def glossary(self) -> None:
        terms = []
        for term in load("glossary.json")["terms"]:
            terms.append({"id": term["id"], "category": term["category"], "en": term["en"], "cs": term["cs"],
                          "page": term["en_first_page"], "pageCs": term["cs_first_page"]})
        for id_, category, english, link, product in read_rows(CONTENT / "glossary-extra.txt", 5):
            if id_ in {t["id"] for t in terms}:
                raise ContentError(f"content/glossary-extra.txt: '{id_}' exists twice")
            terms.append({"id": id_, "category": category, "en": english, "cs": None, "link": f"article:{link}",
                          "product": product})
        self.terms = {t["id"]: t for t in terms}
        aliases = read_rows(CONTENT / "aliases.txt", 0)
        self.files["glossary"] = {"terms": terms, "aliases": aliases}

    # ------------------------------------------------------------------ articles and rulings

    def articles(self) -> None:
        groups = [{"id": g, "title": localized(en, cs), "icon": icon}
                  for g, en, cs, icon in read_rows(CONTENT / "groups.txt", 4)]
        known = {g["id"] for g in groups}
        articles = []
        for path in sorted((CONTENT / "rules").glob("*.txt")):
            for record in read_records(path):
                where = f"{path}:{record.line}"
                if record.head.get("group") not in known:
                    raise ContentError(f"{where}: unknown group")
                cites = self.cites(record)
                if not cites:
                    raise ContentError(f"{where}: '{record.id}' has no citation")
                for term in record.words("terms"):
                    if term not in self.terms:
                        raise ContentError(f"{where}: unknown glossary term '{term}'")
                articles.append(compact({
                    "id": record.id, "group": record.head["group"], "title": record.text("title"),
                    "status": record.head.get("status", "official"), "cites": cites,
                    "rulings": record.words("findings"), "related": record.words("related"),
                    "terms": record.words("terms"), "aliases": record.commas("aliases"),
                    "products": self.product_list(record), "blocks": self.blocks(record),
                }))
        order = [g["id"] for g in groups]
        articles.sort(key=lambda a: order.index(a["group"]))
        self.article_ids = {a["id"] for a in articles}
        self.files["articles"] = {"groups": groups, "articles": articles}

    def rulings(self) -> None:
        result = []
        for record in read_records(CONTENT / "rulings.txt"):
            where = f"{record.file}:{record.line}"
            options, claims, notes, short = [], [], [], None
            for block in record.blocks:
                at = f"{record.file}:{block.line}"
                if block.cs is None:
                    raise ContentError(f"{at}: the Czech line is missing")
                text = localized(block.en, block.cs)
                if block.kind == "s":
                    short = text
                elif block.kind == "c":
                    claims.append({"c": self.citations.parse(block.key, at), "t": text})
                elif block.kind == "o":
                    options.append(compact({"id": block.key, "t": text, "c": self.citations.many(block.refs, at)}))
                elif block.kind == "n":
                    notes.append(text)
                else:
                    raise ContentError(f"{at}: block '{block.kind}' is not allowed in a ruling")
            default = record.head.get("default")
            if options and default is None:
                raise ContentError(f"{where}: '{record.id}' has options but no default (use 'none' if there is none)")
            if default == "none":
                default = None
            if default is not None and default not in {o["id"] for o in options}:
                raise ContentError(f"{where}: default '{default}' is not an option")
            result.append(compact({
                "id": record.id, "title": record.text("title"), "status": record.head["status"],
                "cites": self.cites(record), "products": self.product_list(record),
                "related": record.words("related"), "short": short, "claims": claims, "options": options,
                "default": default, "notes": notes,
            }))
        self.ruling_ids = {r["id"] for r in result}
        self.files["rulings"] = result

    # ------------------------------------------------------------------ questions

    def faq(self) -> None:
        relations = {"not-covered-in-rulebook": "new"}
        entries = []
        data = load("faq-astrologers-answer.json")
        for e in data["entries"]:
            core = e.get("core_rulebook_ref") or {}
            entries.append(compact({
                "id": e["id"], "source": "AA", "section": e["section_printed"].lower().replace(" ", "-"),
                "q": self.tr("faq", f"{e['id']} question", e["question_summary"]),
                "a": self.tr("faq", f"{e['id']} answer", e["answer_summary"]),
                "relation": relations.get(e["relation_to_core_rulebook"], e["relation_to_core_rulebook"]),
                "tags": [t for t in e["topic_tags"] if ":" not in t],
                "cites": self.citations.from_source(e["source"], e["id"]),
                "core": [f"rulebook:{core['page']}"] if core.get("page") else [],
            }))
        for e in load("rules-intro-scenario.json")["clarifications"]:
            core = e.get("core_rulebook_ref") or {}
            entries.append(compact({
                "id": e["id"], "source": "IS", "section": "introduction-scenario",
                "a": self.tr("clarifications", e["id"], e["statement"]),
                "relation": relations.get(e["relation_to_core_rulebook"], e["relation_to_core_rulebook"]),
                "tags": [t.replace(" ", "-") for t in e["topic_tags"] if ":" not in t],
                "cites": self.citations.from_source(e["source"], e["id"]),
                "core": [f"rulebook:{core['page']}"] if core.get("page") else [],
            }))
        self.faq_ids = {e["id"] for e in entries}
        self.files["faq"] = entries

    # ------------------------------------------------------------------ catalogues

    def units(self) -> None:
        names = {t["en"]: t["cs"] for t in self.terms.values() if t["category"] == "unit-name"}
        own = {}
        for record in read_records(CONTENT / "unit-abilities.txt"):
            own[record.id] = {"ability" if b.kind == "s" else "doubt": localized(b.en, b.cs) for b in record.blocks}
        data = load("units.json")["units"]
        if unknown := set(own) - {u["id"] for u in data}:
            raise ContentError(f"content/unit-abilities.txt: unknown units {sorted(unknown)}")
        result = []
        for u in data:
            ability = u.get("ability") or {}
            mine = own.get(u["id"], {})
            doubts = [field for field in u.get("uncertain_fields") or [] if u["id"] not in own and "cost" not in field]
            if doubts:
                raise ContentError(f"units.json {u['id']}: doubtful {doubts}, explain it in content/unit-abilities.txt")
            prices = u.get("other_values") or {}
            result.append(compact({
                "id": u["id"], "name": u["name"], "nameCs": names.get(u["name"]), "kind": u["kind"],
                "faction": u["faction"], "product": u["product"], "tier": u["tier"], "type": u["unit_type"],
                "side": "few" if u["side_shown"].startswith("few") else "single", "attack": u["attack"], "defense": u["defense"], "hp": u["hp"],
                "initiative": u["initiative"], "recruit": money(u.get("recruit_cost")),
                "reinforce": money(u.get("reinforce_cost")),
                "ability": mine.get("ability") or self.tr("abilities", u["id"], ability.get("summary_en")),
                "abilityState": None if ability.get("legible", True) else "illegible", "doubt": mine.get("doubt"),
                # The legend of the war machine card: left = War Machine Factory, right = Trading Post (Additional Content p. 7).
                "factoryPrice": prices.get("cost_gold_left_group_gate_icon") or (prices.get("cost_left_half") or {}).get("gold"),
                "tradingPostPrice": prices.get("cost_gold_right_group_house_icon") or (prices.get("cost_right_half") or {}).get("gold"),
                "copies": u["copies"], "cites": self.citations.from_source(u["source"], u["id"]),
                "pics": self._card(u["source"], u["caption_as_printed"]),
            }))
        self.files["units"] = result

    def heroes(self) -> None:
        data = load("heroes.json")
        other = {}
        for card in data["cards"]:
            faces = card["faces"]
            for face in faces:
                other[face] = [f for f in faces if f != face]
        cards = {c["card"]: c for c in data["cards"]}
        captions = {h["id"]: h for h in data["heroes"]}
        sides = {}
        for card in data["cards"]:
            front, reverse = card["faces"]
            sides[front], sides[reverse] = self._card(captions[front]["source"], captions[front]["caption_as_printed"]), None
            sides[reverse] = sides[front][::-1]
        result = []
        for h in data["heroes"]:
            result.append(compact({
                "id": h["id"], "name": h["name"], "class": h["class"], "affinity": h["affinity"],
                "faction": h["faction"], "product": h["product"], "attack": h["attack"], "defense": h["defense"],
                "power": h["power"], "knowledge": h["knowledge"], "ability": h["starting_ability"],
                "specialty": h["specialty"], "magicArrows": h["magic_arrow_copies_in_starting_deck"],
                "otherSide": (other.get(h["id"]) or [None])[0],
                "pairVerified": cards.get(h["card"], {}).get("pairing_verified_on_physical_card", False),
                "cites": self.citations.from_source(h["source"], h["id"]),
                "uncertain": h.get("uncertain_fields") or [], "pics": sides[h["id"]],
            }))
        self.files["heroes"] = result

    def towns(self) -> None:
        factions = {t["en"]: t["cs"] for t in self.terms.values() if t["category"] == "faction"}
        self.factions = {}
        result = []
        for t in load("town-buildings.json")["town_boards"]:
            pics = self._card(t["source"], t["caption_as_printed"])
            marks = signs(t)
            tiles = self._building_tiles(t, [front for _, _, front in marks])
            result.append(compact({
                "faction": t["faction"], "nameCs": factions.get(t["faction"]), "product": t["product"],
                "cites": self.citations.from_source(t["source"], t["faction"]),
                "buildings": [compact({
                    "name": b["name"], "slot": b["slot"], "cost": money(b["cost"]), "kind": kind, "double": double or None,
                    "uncertain": b.get("uncertain_fields") or [], "pics": pair,
                }) for b, (kind, double, _), pair in zip(t["building_tiles"], marks, tiles)],
                "pics": pics,
            }))
            self.factions[t["faction"]] = t["product"]
        self.files["towns"] = result
        self.faction_names = {t["faction"]: t.get("nameCs") or t["faction"] for t in result}

    def _building_tiles(self, town: dict, fronts: list[int]) -> list[list[str]]:
        """
        Front and reverse of the seven Building tiles. The reverses lie in the order of their places on the Town Board. Some guides
        show the fronts in another order; the signs on the tiles tell which of them belongs to a reverse.
        """
        guide, caption = town["source"]["doc"], caption_key(town["caption_as_printed"]) + " tiles"
        found = next(pics[0] for (doc, _, key), pics in self.card_pics.items() if doc == guide and key == caption)
        if len(found) != 14:
            raise ContentError(f"measured.json: {len(found)} pictures of the Building tiles of {town['faction']}, expected 14")
        return [[found[front - 1], found[n + 7]] for n, front in enumerate(fronts)]

    def tiles(self) -> None:
        result = []
        for t in load("map-tiles.json")["tiles"]:
            result.append(compact({
                "id": t["id"], "product": t["product"], "kind": t["kind"], "back": t["back"],
                "group": t["faction_or_group_as_captioned"], "element": t.get("element"),
                "note": self.tr("tiles", t["id"], t.get("caption_note")),
                "cites": self.citations.from_source(t["source"], t["id"]), "pics": self._card(t["source"], t["caption"]),
            }))
        self.tile_ids = {t["id"] for t in result}
        self.files["tiles"] = result

    def locations(self) -> None:
        result = []
        for record in read_records(CONTENT / "locations.txt"):
            term = record.head.get("term")
            title = record.text("title")
            if term:
                title = localized(record.head["title"], self.terms[term]["cs"])
            result.append(compact({
                "id": record.id, "name": title, "category": record.head["category"],
                "icon": record.head["icon"], "cites": self.cites(record), "products": self.product_list(record),
                "rulings": record.words("findings"), "related": record.words("related"),
                "blocks": self.blocks(record), "pics": self._location_pictures(record),
            }))
        self.location_ids = {r["id"] for r in result}
        self.files["locations"] = result

    def _location_pictures(self, record: Record) -> list[str]:
        """The pictures with the name of the location as their heading, from every book that the entry cites."""
        name = caption_key(record.head["title"].removesuffix(" (Creature Bank)"))
        found = []
        for cite in self.cites(record):
            document = cite.split(":")[0]
            for (doc, _, title), id_ in self.pictures.titled.items():
                if doc == document and title in (name, name + "s", "mine " + name) and id_ not in found:
                    found.append(id_)
        for figure, document, page, _, places, *_ in read_rows(CONTENT / "pictures" / "figures.txt", 7):
            if not found and f"location/{record.id}" in places.split():
                found.append(f"{document}/{page}/{figure}")
        if not found:
            raise ContentError(f"{record.file}:{record.line}: '{record.id}' has no picture with its name as the heading")
        return [self.pictures.use(id_) for id_ in found]

    def symbols(self) -> None:
        shown = {}
        for name, document, page, box in read_rows(CONTENT / "pictures" / "symbols.txt", 4):
            shown[name] = box if document == "=" else f"{document}/{page}/symbol-{name}"
        records = read_records(CONTENT / "symbols.txt")
        if differ := {r.id for r in records} ^ set(shown):
            raise ContentError(f"content/pictures/symbols.txt: symbols without a partner: {sorted(differ)}")
        self.files["symbols"] = [compact({
            "id": r.id, "group": r.head["group"], "name": r.text("title"), "icon": r.head["icon"],
            "text": localized(r.blocks[0].en, r.blocks[0].cs), "cites": self.cites(r),
            "products": self.product_list(r), "related": r.words("related"), "pics": [self.pictures.use(shown[r.id])],
        }) for r in records]

    def components(self) -> None:
        data = load("components.json")
        names = {cells[0]: cells[1:] for cells in read_rows(CONTENT / "component-names.txt", 4)}
        parts = PartNames(self.terms.values(), self.faction_names)
        used = set()

        def named(*keys: str) -> tuple[str, dict | str]:
            """The storage family and the name for the first key that has an entry."""
            for key in keys:
                if key in names:
                    used.add(key)
                    family, en, cs = names[key]
                    return family, localized(en, cs)
            raise ContentError(f"content/component-names.txt: '{keys[-1]}' is missing")

        def item(section: dict, i: dict, section_family: str, pics: list[str]) -> dict:
            printed = i.get("name") or i.get("caption")
            own = f"{section['id']} > {printed}"
            family, name = named(own) if own in names else \
                (None, localized(printed, parts.czech(printed, section["title_as_printed"].capitalize(), section_family)))
            return compact({"name": name, "count": i.get("count"), "page": i.get("pdf_page"),
                            "family": family if family != section_family else None, "pics": pics})

        result = []
        for product in data["products"]:
            guide = self._guide(product["id"])
            sections = []
            for s in product["sections"]:
                family, title = named(s["id"], s["title_as_printed"].capitalize())
                items = [item(s, i, family, pics) for i, pics in zip(s["items"], self.part_pics[s["id"]])
                         if i.get("kind") != "reverse_side" and (i.get("name") or i.get("caption"))]
                sections.append(compact({
                    "id": s["id"], "title": title, "category": s["category"], "family": family,
                    "total": s.get("printed_total"), "sum": s.get("sum_of_listed_counts"),
                    "agree": s.get("totals_agree"), "size": s.get("size_mm"), "items": items,
                    "cites": [f"{guide}:{pages(s['pdf_pages'])}"] if guide and s.get("pdf_pages") else [],
                }))
            result.append({"product": product["id"], "sections": sections})
        slips = {(product, int(page)): localized(en, cs)
                 for product, page, en, cs in read_rows(CONTENT / "component-slips.txt", 4)}
        issues = [compact({"product": i["product"], "page": i["pdf_page"],
                           "text": slips.pop((i["product"], i["pdf_page"]), None) or self.tr("components", i["id"], i["assessment"])})
                  for i in data["publisher_caption_issues"]]
        issues += [{"product": product, "page": page, "text": text} for (product, page), text in slips.items()]
        order = [p["id"] for p in data["products"]]
        issues.sort(key=lambda i: (order.index(i["product"]), i["page"]))
        if unknown := set(names) - used:
            raise ContentError(f"content/component-names.txt: not in the guides: {sorted(unknown)}")
        self.files["components"] = {"products": result, "issues": issues}
        # The leaflets of the Regular Stretch Goals show the Pack side of all seven units of a faction, only very small.
        for section in (s for p in result for s in p["sections"] if s["id"].startswith("sg-regular/unit-leaflet")):
            for item in section["items"]:
                name = item["name"] if isinstance(item["name"], str) else item["name"]["en"]
                for unit in self.files["units"]:
                    if unit["kind"] == "faction_unit" and name == f"{unit['faction']} Unit leaflet":
                        unit["leaflet"] = item["pics"][1]

    def trays(self) -> None:
        names = {key: localized(en, cs) for key, en, cs in read_rows(CONTENT / "tray-names.txt", 3)}
        used = set()

        def own(key: str) -> dict | str | None:
            if key in names:
                used.add(key)
            return names.get(key)

        def cavity(tray: str, c: dict) -> dict:
            unit = self._unit_of(c) if c["kind"] in ("unit", "war_machine") else None
            return compact({
                "code": c["code"], "name": own(c["code"]) or self._cavity_name(c, unit), "kind": c["kind"],
                "group": c.get("group"), "groupName": None if c.get("group") in self.factions else own(c.get("group")),
                "product": c.get("product"), "unit": unit and unit["id"], "note": self.tr("trays", f"{tray} {c['code']}", c.get("note")),
                "pics": self.kits.in_tray(c, unit) or None,
            })

        pictures = {row[0]: row[1:] for row in read_rows(CONTENT / "pictures" / "trays.txt", 5)}
        result = []
        for t in load("trays.json")["trays"]:
            document, page, _, places = pictures.pop(t["id"])
            id_ = f"{document}/{page}/tray-{t['id'].lower()}"
            left, top, right, bottom = self.pictures.all[id_]["box"]
            spots: dict[str, list[list[int]]] = {}
            for place in places.split():
                code, _, point = place.partition("=")
                x, y = map(float, point.split(","))
                spots.setdefault(code, []).append([share(x - left, right - left), share(y - top, bottom - top)])
            if differ := set(spots) ^ {c["code"] for c in t["cavities"]}:
                raise ContentError(f"content/pictures/trays.txt: {t['id']}: codes without a partner: {sorted(differ)}")
            result.append({"id": t["id"], "box": t["box"], "guide": t["guide"], "page": t["page"], "pic": self.pictures.use(id_),
                           "cavities": [{**cavity(t["id"], c), "at": spots[c["code"]]} for c in t["cavities"]]})
        if pictures:
            raise ContentError(f"content/pictures/trays.txt: unknown trays {sorted(pictures)}")
        self.files["trays"] = result
        if unknown := set(names) - used:
            raise ContentError(f"content/tray-names.txt: not in the trays: {sorted(unknown)}")

    def _unit_of(self, cavity: dict) -> dict:
        """The unit card that belongs to a model. The Trays Guide prints some names in the singular."""
        name = cavity["content"]
        found = [u for u in self.files["units"] if u["name"] in (name, name + "s")]
        found.sort(key=lambda u: (u.get("faction") != cavity.get("group"), u["kind"] not in ("neutral_unit", "war_machine", "faction_unit")))
        if not found:
            raise ContentError(f"trays.json: no unit card for '{name}' ({cavity['code']})")
        return found[0]

    def _cavity_name(self, cavity: dict, unit: dict | None):
        name = cavity["content"].replace(" (inferred)", "")
        if unit:
            return localized(name, unit.get("nameCs"))
        faction = self.faction_names.get(cavity.get("group"), cavity.get("group"))
        if cavity["kind"] == "hero":
            return localized(name, f"{faction}: hrdina {name.split()[-1]}")
        if cavity["kind"] == "town":
            return localized(name, f"{faction}: model města")
        raise ContentError(f"content/tray-names.txt: '{cavity['code']}' has no name")

    # ------------------------------------------------------------------ setup, tables, engine data

    def _takes(self, record: Record) -> list[dict]:
        """What to take from the boxes: storage family, number, name in both languages, and what the app shows for it (see h3g/kits.py)."""
        takes = []
        for take in record.lists.get("take", []):
            cells = [c.strip() for c in take.split("|")]
            where = f"{record.file}:{record.line}"
            if len(cells) != 5:
                raise ContentError(f"{where}: 'take' needs five parts")
            family, count, en, cs, shown = cells
            if family not in self.family_ids:
                raise ContentError(f"{where}: unknown storage family '{family}'")
            takes.append(compact({"family": family, "count": None if count == "?" else int(count),
                                  "label": localized(en, cs), **self.kits.words(shown, where)}))
        return takes

    def modules(self) -> None:
        """What an expansion adds to the table. The counts must be those of its content guide."""
        printed = {p["product"]: [s.get("total") for s in p["sections"]] for p in self.files["components"]["products"]}
        result = []
        for record in read_records(CONTENT / "modules.txt"):
            takes = self._takes(record)
            for take in takes:
                if take["count"] not in printed[record.id]:
                    raise ContentError(f"{record.file}:{record.line}: {record.id} has no component section with {take['count']} pieces")
            result.append({"id": record.id, "take": takes, "related": record.words("related")})
        self.files["modules"] = result

    def combat_parts(self) -> None:
        """What only some Combats need on the table."""
        parts = {record.id: self._takes(record) for record in read_records(CONTENT / "combat-parts.txt")}
        if set(parts) != {"siege", "battlefield", "battlefield-siege"}:
            raise ContentError(f"content/combat-parts.txt: the app does not ask for {sorted(parts)}")
        self.files["kits"]["combat"] = parts

    @staticmethod
    def _modes(record: Record) -> list[str] | None:
        """The games that have a setup step; None stands for standard games only."""
        modes = record.words("modes")
        unknown = set(modes) - {"standard", "adventure", "skirmish"}
        if unknown:
            raise ContentError(f"{record.file}:{record.line}: unknown modes {sorted(unknown)}")
        return modes or None

    def setup(self) -> None:
        steps = []
        for record in read_records(CONTENT / "setup.txt"):
            takes = [compact(take | {"more": self.kits.more(take)}) if take.get("parts") else take for take in self._takes(record)]
            steps.append(compact({
                "id": record.id, "n": int(record.head["n"]) if "n" in record.head else None,
                "title": record.text("title"), "slot": record.head.get("slot"),
                "perPlayer": record.head.get("perPlayer") == "yes" or None, "modes": self._modes(record),
                "cites": self.cites(record), "related": record.words("related"), "rulings": record.words("findings"),
                "take": takes, "draw": self.kits.drawings(record.head.get("draw", ""), f"{record.file}:{record.line}"),
                "blocks": self.blocks(record),
            }))
        self.files["setup"] = steps
        phrases = read_pairs(CONTENT / "phrases.txt")
        for key, (_, cs) in phrases.items():
            if cs is None:
                raise ContentError(f"content/phrases.txt: '{key}' has no Czech line")
        self.files["phrases"] = {k: localized(en, cs) for k, (en, cs) in phrases.items()}

    def tables(self) -> None:
        core = load("rules-core.json")
        titles = {r.id: r for r in read_records(CONTENT / "tables.txt")}
        L = localized
        tier = {"bronze": L("bronze", "bronz."), "silver": L("silver", "stříbr."), "gold": L("gold", "zlat."),
                "azure": L("azure", "azur.")}
        levels = core["level_effects"]["table"]
        gains = {
            "first Specialty card (in the starting deck)": L("1st Specialty card (starting deck)", "1. karta zaměření (startovní balíček)"),
            "Search (2) the Ability deck": L("Search (2) the Ability deck", "Nahlédněte (2) do balíčku dovedností"),
            "second Specialty card": L("2nd Specialty card", "2. karta zaměření"),
            "third Specialty card": L("3rd Specialty card", "3. karta zaměření"),
        }
        difficulty = core["difficulty"]["field_difficulty_table"]
        names = [d.lower() for d in difficulty["columns"]]
        trade = {r["sell"]: r for r in core["trade_table"]["rows"]}
        goods = [("Gold", L("Gold", "Zlato")), ("Building Materials", L("Building Materials", "Stavební materiály")),
                 ("Valuables", L("Valuables", "Cennosti"))]
        keys = {"Gold": "for_gold", "Building Materials": "for_building_materials", "Valuables": "for_valuables"}
        rates = []
        for sell, _ in goods:
            for buy, _ in goods:
                text = trade[sell][keys[buy]]
                if text:
                    give, gain = (int(n) for n in re.fullmatch(r"(\d+) .* -> (\d+) .*", text).groups())
                    rates.append({"sell": sell, "buy": buy, "give": give, "get": gain})
        rate = {(r["sell"], r["buy"]): r for r in rates}

        def cell(guards: dict) -> dict:
            en = " + ".join(f"{n} {tier[t]['en']}" for t, n in guards.items())
            cs = " + ".join(f"{n} {tier[t]['cs']}" for t, n in guards.items())
            return L(en, cs)

        battlefield = load("rules-battlefield.json")
        skirmish = next(t for t in battlefield["tables"] if t["id"] == "bf-table-skirmish-templates")["rows"]
        cards_cs = {"all Hero Specialty cards": "všechny karty zaměření", "level I and level IV": "úroveň I a IV",
                    "level I": "úroveň I", "all 7 Unit cards on the 'Pack' side": "všech 7 karet jako tlupy",
                    "Bronze and Silver Unit cards on the 'Pack' side": "bronzové a stříbrné jako tlupy",
                    "Bronze and Silver Unit cards on the 'Few' side": "bronzové a stříbrné jako hrstky"}
        labels = [L("Hero level", "Úroveň hrdiny"), L("Specialty cards added", "Přidané karty zaměření"),
                  L("Ability cards: draw / Remove / keep", "Dovednosti: vzít / vyřadit / nechat"),
                  L("Artifacts: draw / Remove / keep", "Artefakty: vzít / vyřadit / nechat"),
                  L("Spells for a Hero of Might", "Kouzla pro hrdinu síly"),
                  L("Spells for a Hero of Magic", "Kouzla pro hrdinu magie"), L("Unit cards", "Karty jednotek")]
        points = load("rules-tournament.json")["victory_points_table"]
        points_cs = {
            "Defeating the Enemy's Main Hero": ("Enemy Main Hero defeated (once per scenario)", "Poražený soupeřův hlavní hrdina (jednou za scénář)"),
            "Defeating the Enemy's Secondary Hero": ("Enemy Secondary Hero defeated", "Poražený soupeřův sekundární hrdina"),
            "Each Mine or Settlement the player controls": ("Each Mine or Settlement you control", "Každý důl nebo Osada, které ovládáte"),
            "Each Building in the player's Towns": ("Each building in your Towns", "Každá budova ve vašich městech"),
            "Every 2 Artifact cards in the player's deck of Might and Magic": ("Every 2 Artifacts in your deck", "Každé 2 artefakty ve vašem balíčku"),
            "Each Level of Experience of the Main Hero": ("Each level of your Main Hero", "Každá úroveň vašeho hlavního hrdiny"),
            "The Great Race: controlling the Dragon Utopia at the end of the game": ("The Great Race: you control the Dragon Utopia at the end", "The Great Race: na konci ovládáte Dračí utopii"),
            "Unexpected Inheritance: controlling the Dragon Utopia at the end of the scenario": ("Unexpected Inheritance: you control the Dragon Utopia at the end", "Unexpected Inheritance: na konci ovládáte Dračí utopii"),
            "Unexpected Inheritance: one of the player's Heroes has the Grail token at the end of the scenario": ("Unexpected Inheritance: one of your Heroes has the Grail at the end", "Unexpected Inheritance: na konci má některý váš hrdina Grál"),
        }
        victory = [(L(*points_cs[p["what"]]), p["vp"]) for p in points if p["vp"] is not None]
        yes, no = L("yes", "ano"), L("no", "ne")
        difficulty_names = [L("Easy", "Snadná"), L("Normal", "Normální"), L("Hard", "Obtížná"), L("Impossible", "Nemožná")]
        content = {
            "levels": ([L("Level", "Úroveň"), L("Hand limit", "Limit ruky"), L("Expert effects per round", "Pokročilé efekty za kolo"), L("You gain", "Získáte")],
                       [[str(r["level"]), str(r["hand_limit"]), str(r["expert_uses_per_round"]), gains[r["gain"]]] for r in levels]),
            "field-difficulty": ([L("Field", "Políčko"), *difficulty_names],
                                 [[k, *[cell(c) for c in row]] for k, row in difficulty["rows"].items()]),
            "trade": ([L("You give", "Dáte"), *[g[1] for g in goods]],
                      [[label] + [f"{rate[(sell, buy)]['give']} → {rate[(sell, buy)]['get']}" if (sell, buy) in rate else "–" for buy, _ in goods]
                       for sell, label in goods]),
            "when": ([L("What", "Co"), L("Your turn", "Váš tah"), L("Combat of your Main Hero", "Souboj vašeho hlavního hrdiny"), L("Another player's turn", "Tah jiného hráče")],
                     [[L("Cards", "Karty"), yes, yes, no], [L("Town actions", "Městské akce"), yes, no, yes], [L("Positive Morale", "Pozitivní morálka"), yes, yes, yes]]),
            "skirmish": ([L("Template", "Předloha"), "Large", "Medium", "Short"],
                         [[label] + [L(str(row[i + 1]), cards_cs.get(str(row[i + 1]), str(row[i + 1]))) if str(row[i + 1]) in cards_cs else str(row[i + 1]) for row in skirmish]
                          for i, label in enumerate(labels)]),
            "victory-points": ([L("What", "Co"), L("Points", "Body")], [[text, str(vp)] for text, vp in victory]),
        }
        if set(titles) != set(content):
            raise ContentError(f"content/tables.txt: titles {sorted(titles)} do not match the tables {sorted(content)}")
        self.table_ids = set(content)
        self.files["tables"] = [{"id": id_, "title": titles[id_].text("title"), "cites": self.cites(titles[id_]),
                                 "columns": head, "rows": rows} for id_, (head, rows) in content.items()]
        self.files["engine"] = {
            "levels": [{"level": r["level"], "hand": r["hand_limit"], "expert": r["expert_uses_per_round"],
                        "gain": gains[r["gain"]],
                        "kind": "specialty" if "Specialty" in r["gain"] else "ability"} for r in levels],
            "fieldDifficulty": {k: dict(zip(names, row)) for k, row in difficulty["rows"].items()},
            "trade": rates,
            "startingBonus": {b["level"].lower(): self.tr("tables", f"starting bonus {b['level']}", b["text"])
                              for b in core["difficulty"]["starting_bonus"]},
            # "per": so many are needed for the points; "once": counts at most one time.
            "victoryPoints": [compact({"text": text, "points": vp, "per": 2 if text["en"].startswith("Every 2") else None,
                                       "once": vp >= 3 or None}) for text, vp in victory],
        }

    def storage(self) -> None:
        mapping = load("box-mapping.json")
        records = read_records(CONTENT / "storage.txt")
        profile = next(r for r in records if r.id.startswith("profile "))
        boxes, kinds, families, packing, gaps = [], [], [], [], []
        locations = mapping["component_locations"]
        for r in records:
            kind, _, name = r.id.partition(" ")
            where = f"{r.file}:{r.line}"
            if kind == "box":
                boxes.append({"id": name, "title": r.text("title"), "products": self.product_list(r),
                              "blocks": self.blocks(r), "units": []})
            elif kind == "unit":
                box = next(b for b in boxes if name.startswith(b["id"] + "/"))
                box["units"].append(compact({
                    "id": name, "title": r.text("title"), "confidence": r.head["confidence"],
                    "layer": int(r.head["layer"]), "tray": r.head.get("tray"), "state": r.head.get("state"),
                    "blocks": self.blocks(r),
                }))
            elif kind == "component":
                kinds.append({"id": name, "name": r.text("title"), "recognise": r.text("recognise")})
        units = {u["id"] for b in boxes for u in b["units"]}
        for r in records:
            kind, _, name = r.id.partition(" ")
            where = f"{r.file}:{r.line}"
            if kind == "family":
                family, box = name.split()
                if "inferred" in r.head:
                    recorded = next(u for b in mapping["boxes"] for u in b["storage_units"] if u["id"] == r.head["inferred"])
                    if not any("inferred" in line for line in recorded["contents"]):
                        raise ContentError(f"{where}: the record of '{recorded['id']}' has no inferred contents")
                    confidence = "inferred"
                else:
                    confidence = locations[int(r.head["map"])]["confidence"]
                used = [] if r.head["units"] == "-" else r.words("units")
                for unit in used:
                    if unit not in units or not unit.startswith(box + "/"):
                        raise ContentError(f"{where}: unknown storage unit '{unit}'")
                families.append(compact({
                    "family": family, "box": None if box == "-" else box, "units": used, "title": r.text("title"),
                    "recognise": r.text("recognise"), "note": r.text("note"), "confidence": confidence,
                }))
            elif kind == "put-away":
                steps = []
                for block in r.blocks:
                    if block.kind != "st":
                        continue
                    for ref in block.refs:
                        if ref not in units:
                            raise ContentError(f"{where}: unknown storage unit '{ref}'")
                    steps.append({"t": localized(block.en, block.cs), "units": block.refs})
                packing.append({"box": name, "confidence": r.head["confidence"], "steps": steps,
                                "blocks": self.blocks(Record(r.id, r.file, r.line, blocks=[b for b in r.blocks if b.kind != "st"]))})
            elif kind == "gap":
                source = mapping["gaps"][int(name)]
                gaps.append(compact({"box": source.get("box"), "gap": r.text("gap"), "why": r.text("why"),
                                     "fix": r.text("fix")}))
        if len(gaps) != len(mapping["gaps"]):
            raise ContentError(f"content/storage.txt: {len(gaps)} gaps, the data has {len(mapping['gaps'])}")
        covered = {int(r.head["map"]) for r in records if r.id.startswith("family ") and "map" in r.head}
        if covered != set(range(len(locations))):
            raise ContentError(f"content/storage.txt: component locations {sorted(set(range(len(locations))) - covered)} are missing")
        self.family_ids = {f["family"] for f in families}
        if differ := self.family_ids ^ {k["id"] for k in kinds}:
            raise ContentError(f"content/storage.txt: 'component' and 'family' records do not belong together: {sorted(differ)}")
        sections = [s for p in self.files["components"]["products"] for s in p["sections"]]
        if unknown := {x["family"] for s in sections for x in [s, *s.get("items", [])] if "family" in x} - self.family_ids:
            raise ContentError(f"content/component-names.txt: unknown storage families {sorted(unknown)}")
        self.files["storage"] = {
            "id": profile.id.split()[1], "title": profile.text("title"), "note": localized(profile.blocks[0].en, profile.blocks[0].cs),
            "boxes": boxes, "kinds": kinds, "families": families, "packing": packing, "gaps": gaps,
        }

    # ------------------------------------------------------------------ scenarios

    def scenarios(self) -> None:
        index = load("scenario-index.json")["entries"]
        slips = {r.id: r for r in read_records(CONTENT / "slips.txt")}
        self.extras: dict[str, dict] = {}
        for id_, key, value in read_rows(CONTENT / "scenario-extras.txt", 3):
            if key not in ("startLevel", "maxLevel", "roundTypes", "rounds", "start"):
                raise ContentError(f"content/scenario-extras.txt: unknown key '{key}'")
            self.extras.setdefault(id_, {})[key] = int(value) if value.isdigit() else value
        self.parts = ScenarioParts(CONTENT / "scenario-parts.txt", self.kits, self.family_ids, self.faction_names)
        books: dict[str, list] = {}
        for path in sorted((DATA / "scenarios").glob("mb-*.json")):
            data = json.loads(path.read_text(encoding="utf-8"))
            books[data["book_id"]] = data["scenarios"]
        listing = []
        for entry in index:
            products = entry["products_required_derived"]
            for product in products + entry["products_optional"]:
                if product not in self.products:
                    raise ContentError(f"scenario-index.json: {entry['id']} needs unknown product '{product}'")
            campaign = None
            details = None
            if entry["kind"] == "mission-book-scenario":
                details = next(s for s in books[entry["book"]] if s["id"].split("/")[-1] == entry["id"].split("/")[-1])
                if details.get("campaign"):
                    c = details["campaign"]
                    campaign = {"id": f"{entry['book']}/{slug(c['name'])}", "name": c["name"], "faction": c.get("faction"),
                                "index": c["index"], "of": c["of"]}
            listing.append(compact({
                "id": entry["id"], "kind": entry["kind"], "book": entry["book"], "bookProduct": entry["book_product"],
                "number": entry["number_in_book"], "title": entry["title"], "mode": entry["mode"], "campaign": campaign,
                "players": {"min": entry["players"]["min"], "max": entry["players"]["max"]},
                "length": length(self._extra(entry["id"], "rounds") or entry["length_rounds"]), "pages": pages(entry["pages"]),
                "start": self._start(self._extra(entry["id"], "start")),
                "products": sorted(products, key=list(self.products).index), "optional": entry["products_optional"],
                "rulings": sorted({r["finding"] for r in entry["review_refs"]} & self.ruling_ids),
                "tiles": sum(n for n in [t.get("count") for t in entry["generic_tile_requirements"]] if isinstance(n, int)) or None,
            }))
        self.scenario_ids = {e["id"] for e in listing}
        unknown = set(slips) - self.scenario_ids
        if unknown:
            raise ContentError(f"content/slips.txt: unknown scenarios {sorted(unknown)}")
        self.files["scenario-index"] = listing
        needs = {e["id"]: e["products"] for e in listing}
        for book, scenarios in books.items():
            self.files[f"scenarios/{book}"] = [self._scenario(book, s, slips.get(s["id"]), needs[s["id"]]) for s in scenarios]
        if self.extras:
            raise ContentError(f"content/scenario-extras.txt: unknown scenarios {sorted(self.extras)}")
        self.parts.finish()

    def _extra(self, scenario: str, key: str):
        """Takes a value for the list of scenarios out of the extras; the remaining ones belong to the scenario itself."""
        values = self.extras.get(scenario, {})
        value = values.pop(key, None)
        if value is not None and not values:
            del self.extras[scenario]
        return value

    @staticmethod
    def _start(value) -> dict | None:
        """Starting values of a mode without a scenario page: "1 / 15-3-1 / 10-0-0" or only a level."""
        if value is None:
            return None
        level, *goods = str(value).split(" / ")
        start: dict = {"level": int(level)}
        for name, amounts in zip(("resources", "income"), goods):
            start[name] = dict(zip(("gold", "materials", "valuables"), map(int, amounts.split("-"))))
        return start

    def _scenario(self, book: str, s: dict, slip: Record | None, needed: list[str]) -> dict:
        def tr(path: str, value):
            return self.tr(book, f"{s['id']} {path}", value)

        def many(path: str, values) -> list:
            return [t for t in (tr(f"{path} {i + 1}", v) for i, v in enumerate(values or [])) if t is not None]

        tiles = []
        for i, t in enumerate(s["map"]["tiles"]):
            count = t["count"]
            by_players = {k.split("_")[0]: v for k, v in count.items() if k[0].isdigit()} if isinstance(count, dict) else None
            for id_ in t.get("ids") or []:
                if id_ not in self.tile_ids:
                    raise ContentError(f"{book}: {s['id']} names unknown tile '{id_}'")
            tiles.append(compact({
                "type": t["type"], "back": t.get("back"), "variant": t.get("variant"),
                "count": count if isinstance(count, int) else None, "byPlayers": by_players,
                "ids": t.get("ids") or [], "note": tr(f"tile note {i + 1}", t.get("note")),
            }))
        fixed = s["factions_and_heroes"]
        return compact({
            "id": s["id"], "title": s["title"], "mode": s["mode"], "book": book, "pages": pages(s["pdf_pages"]),
            "players": {"min": s["players"]["min"], "max": s["players"]["max"]},
            "teams": tr("teams", s.get("teams")), "length": length(s["length_rounds"]),
            "restriction": tr("factions", fixed.get("restriction")),
            "heroes": [h if isinstance(h, str) else h.get("hero") or h.get("name") for h in fixed.get("fixed_heroes") or []],
            "tiles": tiles, "pool": tr("tile pool", s["map"].get("per_player_tile_pool")),
            "layoutPage": s["map"].get("layout_pdf_page"), "layout": tr("map layout", s["map"].get("layout_description")),
            "resources": self._goods(book, s["id"], "resources", s.get("starting_resources")),
            "income": self._goods(book, s["id"], "income", s.get("starting_income")),
            "buildings": many("building", s.get("starting_buildings")), "units": many("unit", s.get("starting_units")),
            "buildingKinds": [self._building_kind(b, f"{book}: {s['id']}") for b in s.get("starting_buildings") or []],
            "unitCards": starting_units(s.get("starting_units") or [], self.files["units"], f"{book}: {s['id']}"),
            "bonus": tr("bonus", s.get("starting_bonus_or_difficulty")), "ai": tr("enemies", s.get("ai_setup")),
            "rules": [compact({"t": t, "when": r.get("timing"), "spoiler": bool(r.get("spoiler")) or None})
                      for i, r in enumerate(s["additional_rules"]) if (t := tr(f"rule {i + 1}", r["text"])) is not None],
            "win": many("win", s["victory_conditions"]), "loss": many("loss", s["loss_conditions"]),
            "limit": tr("round limit", s["round_limit_rule"]),
            "events": [compact({"when": tr(f"event {i + 1} trigger", e["trigger"]), "round": event_round(e["trigger"]),
                                "t": tr(f"event {i + 1}", e["effect"]), "spoiler": bool(e.get("spoiler")) or None})
                       for i, e in enumerate(s["timed_events"])],
            "special": many("component", s.get("special_components")),
            "take": self.parts.take(s["id"], needed, json.dumps(s, ensure_ascii=False)),
            "carry": tr("campaign", s.get("campaign_carry_over")),
            "slips": self.blocks(slip) if slip else [], **self.extras.pop(s["id"], {}),
            "open": [compact({"t": squash(i["description"]), "c": f"{book}:{i['pdf_page']}" if i.get("pdf_page") else None,
                              "spoiler": bool(i.get("spoiler")) or None})
                     for i in s.get("issues") or [] if i["kind"] not in ("typo", "other", "layout-mismatch")],
        })

    def _building_kind(self, name: str, where: str) -> str:
        """The kind of a starting building, or the name of a building that only one faction has."""
        kind = {"Bronze Dwelling": "bronze", "Silver Dwelling": "silver", "City Hall": "city-hall", "Citadel": "citadel", "Mage Guild": "mage-guild"}.get(name, name)
        if not any(kind in (b["kind"], b["name"]) for t in self.files["towns"] for b in t["buildings"]):
            raise ContentError(f"{where}: no Town has the starting building '{name}'")
        return kind

    def _goods(self, scope: str, id_: str, name: str, value: dict | None) -> dict | None:
        if not value:
            return None
        return compact({"gold": value.get("gold"), "materials": value.get("building_materials"),
                        "valuables": value.get("valuables"), "note": self.tr(scope, f"{id_} {name} note", value.get("note"))},
                       keep=("gold", "materials", "valuables"))

    def tutorial(self) -> None:
        data = load("rules-intro-scenario.json")["scenario"]

        def tr(path: str, value):
            return self.tr("tutorial", path, value)

        def cites(item: dict) -> list[str]:
            result = self.citations.from_source(item["source"], "tutorial")
            for page in item.get("also_pages") or []:
                cite = f"intro-scenario:{page}"
                if cite not in result:
                    result.append(cite)
            return result

        families = {kind["id"]: kind["name"] for kind in self.files["storage"]["kinds"]}
        takes: dict[int, list[dict]] = {}
        draws: dict[int, list[str]] = {}
        for n, family, shown in read_rows(CONTENT / "tutorial-takes.txt", 3):
            where = f"content/tutorial-takes.txt: step {n}"
            if int(n) not in {s["n"] for s in data["setup_steps"]} or family not in families and family != "draw":
                raise ContentError(f"{where}: unknown step or family '{family}'")
            if family == "draw":
                draws[int(n)] = self.kits.drawings(shown, where)
            else:
                takes.setdefault(int(n), []).append(compact({"family": family, "label": families[family], **self.kits.words(shown, where)}))

        self.files["tutorial"] = {
            "id": data["id"], "title": localized(data["title"], "Úvodní scénář"),
            "players": {"min": data["players"]["min"], "max": data["players"]["max"]},
            "sides": [{"player": tr(f"side {i + 1}", f["player"]), "faction": f["faction"], "hero": f["hero"],
                       "ability": f["starting_ability_card"], "specialty": f["specialty"], "cites": cites(f)}
                      for i, f in enumerate(data["factions_and_heroes"])],
            "choice": tr("choice of sides", data["faction_assignment"]["text"]),
            "components": [compact({"name": tr(f"component {i + 1}", c["name"]), "count": c.get("count")})
                           for i, c in enumerate(data["components_needed"])],
            "tiles": [{"id": t["id"], "t": tr(f"tile {t['id']}", t["placement"])} for t in data["map"]["tiles"]],
            "decks": [{"player": d["player"], "cards": [{"name": card_name(c["name"]), "count": c["count"]} for c in d["cards"]]}
                      for d in data["starting_decks"]],
            "resources": data["starting_resources"]["per_player"], "income": data["starting_income"]["per_player"],
            "setup": [compact({"n": s["n"], "take": takes.get(s["n"]), "draw": draws.get(s["n"]), "title": tr(f"setup {s['n']} title", re.sub(r"^[IVX]+\.\s*", "", s["label"])),
                               "t": tr(f"setup {s['n']}", s["text"]), "c": cites(s)}) for s in data["setup_steps"]],
            "round": [compact({"n": s["n"], "who": s["who"].split(" ")[0], "t": tr(f"first round {s['n']}", s["text"]),
                               "exception": s.get("tutorial_exception"), "c": cites(s)}) for s in data["scripted_round"]],
            "later": [{"t": tr(f"later rounds {i + 1}", r["text"]), "c": cites(r)} for i, r in enumerate(data["continuation_rules"])],
            "deviations": [{"t": tr(f"tutorial only {i + 1}", r["text"]), "c": cites(r)}
                           for i, r in enumerate(data["tutorial_only_deviations"])],
            "win": tr("victory", data["victory_conditions"]), "limit": tr("round limit", data["round_limit"]),
        }

    def tournament(self) -> None:
        data = load("rules-tournament.json")
        scenarios = []
        for s in data["scenarios"]:
            def tr(path: str, value):
                return self.tr("tournament", f"{s['id']} {path}", value)

            scenarios.append(compact({
                "id": s["id"], "title": s["title"], "mode": "tournament", "book": "tournament-book", "pages": pages(s["pages"]),
                "players": {"min": s["players"]["min"], "max": s["players"]["max"]}, "length": length(s["length_rounds"]),
                "tiles": [compact({"type": {"start": "starting"}.get(t["type"], t["type"]), "count": t["count"],
                                   "note": tr(f"tile note {i + 1}", t["note"])})
                          for i, t in enumerate(s["map"]["tiles"]) if t["count"]],
                "layoutPage": s["map"]["source"]["page"], "layout": tr("map layout", s["map"]["layout_description"]),
                "resources": self._goods("tournament", s["id"], "resources", s["starting_resources"]),
                "income": self._goods("tournament", s["id"], "income", s["starting_income"]),
                "buildings": [tr("building", b) for b in s["starting_buildings"]], "units": [tr("unit", s["starting_units"])],
                "rules": [{"t": tr(f"rule {i + 1}", r["text"]), "when": "during"} for i, r in enumerate(s["additional_rules"])],
                "win": [tr("end", s["victory_conditions"])], "loss": [], "limit": None, "events": [], "special": [],
                "open": [{"t": g} for g in s["gaps"] if not g.startswith("Pointer only")],
            }))
        self.files["scenarios/tournament-book"] = scenarios

    def maps(self) -> None:
        """The drawings of the scenario maps. Every tile that a scenario lists must be drawn, unless it is not placed at the start."""
        backs = {t["id"]: back_name(t["kind"], t["back"]) for t in self.files["tiles"]}
        zones, layouts = read_layouts(CONTENT / "pictures" / "maps.txt")
        lists = {s["id"]: s for name, scenarios in self.files.items() if name.startswith("scenarios/mb-") for s in scenarios}
        result: dict[str, list[dict]] = {}
        for layout in layouts:
            if layout.scenario not in self.scenario_ids:
                raise ContentError(f"{layout.where}: unknown scenario")
            drawn = drawing(layout, self.pictures.documents[layout.document], zones, backs)
            for players in layout.players if layout.scenario in lists else []:
                self._same_tiles(layout.where, lists[layout.scenario], players, drawn)
            drawn["pic"] = self.pictures.use(f"{layout.document}/{layout.page}/map")
            result.setdefault(layout.scenario, []).append(compact(drawn))
        for id_, scenario in lists.items():
            shown = {n for drawn in result.get(id_, []) for n in drawn["players"]}
            listed = {n for need in scenario["tiles"] for n in map(int, need.get("byPlayers", {}))} or \
                set(range(scenario["players"]["min"], scenario["players"]["max"] + 1))
            if shown != listed:
                raise ContentError(f"content/pictures/maps.txt: {id_} needs a map for {sorted(listed)} players, there is one for {sorted(shown)}")
        self.files["maps"] = result

    @staticmethod
    def _same_tiles(where: str, scenario: dict, players: int, drawn: dict) -> None:
        listed: Counter[str] = Counter()
        later: Counter[str] = Counter()  # the players keep these tiles, or an event adds them
        for need in scenario["tiles"]:
            if "back" not in need:
                continue
            count = need["byPlayers"].get(str(players), 0) if "byPlayers" in need else need.get("count", 0)
            back = f"{need['back']}/{need['variant']}" if need.get("variant") in ("sea", "subterranean") else need["back"]
            note = need.get("note") or ""
            note = note if isinstance(note, str) else note["en"]
            listed[back] += count
            if re.match(r"Not placed|Not part|.*Set aside", note):
                later[back] += count
        placed = Counter(tile["back"] for tile in drawn["tiles"] if not tile.get("pale"))
        if placed + later != listed:
            raise ContentError(f"{where}: {dict(placed)} tiles are drawn for {players} players, the scenario lists {dict(listed)}, of these later {dict(later)}")

    # ------------------------------------------------------------------ links

    def resolve_links(self) -> None:
        """Turns the short link names of the authored files into typed references and stops on a broken one."""
        def resolve(link: str, where: str) -> str:
            if link in self.article_ids:
                return f"article:{link}"
            if link.startswith("faq/") and link[4:] in self.faq_ids:
                return f"faq:{link[4:]}"
            if link in self.ruling_ids:
                return f"ruling:{link}"
            if link in self.location_ids:
                return f"location:{link}"
            if link in SCREENS:
                return f"screen:{link}"
            raise ContentError(f"{where}: broken link '{link}'")

        for name in ("articles", "rulings", "locations", "symbols", "setup", "modules"):
            items = self.files[name]["articles"] if name == "articles" else self.files[name]
            for item in items:
                if "related" in item:
                    item["related"] = [resolve(link, f"{name} '{item['id']}'") for link in item["related"]]
                if "rulings" in item:
                    known = [r for r in item["rulings"] if r in self.ruling_ids]
                    dropped = [r for r in item["rulings"] if r not in self.ruling_ids]
                    if dropped:
                        self.notes.append(f"{name} '{item['id']}': finding without a ruling entry: {' '.join(dropped)}")
                    if known:
                        item["rulings"] = known
                    else:
                        del item["rulings"]
                for block in item.get("blocks", []):
                    if block["k"] == "t" and block["id"] not in self.table_ids:
                        raise ContentError(f"{name} '{item['id']}': unknown table '{block['id']}'")
                    if "link" in block:
                        block["link"] = resolve(block["link"], f"{name} '{item['id']}'")
        for term in self.files["glossary"]["terms"]:
            if "link" in term and term["link"].split(":", 1)[1] not in self.article_ids:
                raise ContentError(f"glossary '{term['id']}': broken link '{term['link']}'")

    # ------------------------------------------------------------------ output

    def build(self) -> None:
        self.glossary()
        self.articles()
        self.rulings()
        self.faq()
        self.units()
        self.heroes()
        self.towns()
        self.tiles()
        self.locations()
        self.symbols()
        self.components()
        self.kits = Kits(self.files)
        self.files["kits"] = self.kits.build()
        self.trays()
        self.storage()
        self.setup()
        self.modules()
        self.combat_parts()
        self.tables()
        self.scenarios()
        self.tutorial()
        self.tournament()
        self.maps()
        self.resolve_links()
        self.picture_files()

    def write(self, out: Path) -> None:
        rendered = {f"{name}.json": json.dumps(value, ensure_ascii=False, separators=(",", ":")) + "\n"
                    for name, value in sorted(self.files.items())}
        digest = hashlib.sha256()
        for name, text in rendered.items():
            digest.update(name.encode() + b"\0" + text.encode())
        manifest = {
            "schema": SCHEMA_VERSION, "version": digest.hexdigest()[:12],
            "files": list(rendered),
            "counts": {
                "articles": len(self.files["articles"]["articles"]), "rulings": len(self.files["rulings"]),
                "faq": len(self.files["faq"]), "terms": len(self.files["glossary"]["terms"]),
                "units": len(self.files["units"]), "heroes": len(self.files["heroes"]), "towns": len(self.files["towns"]),
                "tiles": len(self.files["tiles"]), "locations": len(self.files["locations"]),
                "symbols": len(self.files["symbols"]), "scenarios": len(self.files["scenario-index"]),
            },
        }
        rendered["manifest.json"] = json.dumps(manifest, ensure_ascii=False, indent=1) + "\n"
        out.mkdir(parents=True, exist_ok=True)
        for old in out.rglob("*.json"):
            if old.relative_to(out).as_posix() not in rendered:
                old.unlink()
        for name, text in rendered.items():
            path = out / name
            path.parent.mkdir(parents=True, exist_ok=True)
            if not path.exists() or path.read_text(encoding="utf-8") != text:
                path.write_text(text, encoding="utf-8")


def compact(item: dict, keep: tuple[str, ...] = ()) -> dict:
    """Leaves out empty values, so that the files stay small."""
    return {k: v for k, v in item.items() if k in keep or not (v is None or v == [] or v == {})}


def money(cost: dict | None) -> dict | None:
    if cost is None:
        return None
    result = {"gold": cost.get("gold"), "materials": cost.get("building_materials"), "valuables": cost.get("valuables")}
    if all(v is None for v in result.values()):
        return None
    return {k: v for k, v in result.items() if v or k == "gold"}


def length(value) -> dict:
    if isinstance(value, int):
        return {"rounds": value}
    keys = {"min", "max", "easy", "normal", "hard", "impossible"}
    return {k: v for k, v in (value or {}).items() if k in keys and v is not None}


def pages(value) -> str:
    numbers = sorted(set(value))
    return str(numbers[0]) if len(numbers) == 1 else f"{numbers[0]}-{numbers[-1]}"


def slug(text: str) -> str:
    return re.sub(r"[^a-z0-9]+", "-", text.lower().replace("'", "")).strip("-")


ROUND = re.compile(r"\bround (\d+)\b", re.IGNORECASE)


def event_round(trigger: str) -> int | None:
    """The round of a timed event, when the trigger names exactly one."""
    numbers = {int(n) for n in ROUND.findall(trigger)} | {int(n) for n in re.findall(r"\b(\d+)(?:st|nd|rd|th) round\b", trigger, re.IGNORECASE)}
    return numbers.pop() if len(numbers) == 1 else None


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--out", type=Path, default=ROOT / "app" / "src" / "main" / "assets" / "content")
    parser.add_argument("--report", action="store_true", help="show the Czech coverage and remarks")
    args = parser.parse_args()
    builder = Builder()
    try:
        builder.build()
    except ContentError as error:
        print(f"ERROR: {error}", file=sys.stderr)
        return 1
    stale = sorted(set(builder.words.pairs) - builder.words.used)
    for english in stale:
        print(f"ERROR: {builder.words.pairs[english][1]}: no text in the data matches '{english[:70]}'", file=sys.stderr)
    unused = sorted(set(builder.words.fixes) - builder.words.fixes_used)
    for english in unused:
        print(f"ERROR: {builder.words.fixes[english][1]}: this correction matches nothing", file=sys.stderr)
    if stale or unused:
        return 1
    builder.write(args.out)
    if args.report:
        for note in builder.notes:
            print("note:", note)
        for scope, total in sorted(builder.words.total.items()):
            missing = len(builder.words.missing.get(scope, []))
            print(f"Czech {scope}: {total - missing} of {total}")
    print(f"content: {len(builder.files) + 1} files written")
    return 0


if __name__ == "__main__":
    sys.exit(main())
