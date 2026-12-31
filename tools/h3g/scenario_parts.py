"""The extra parts of the scenarios (content/scenario-parts.txt): what to take, with pictures, numbers and the products that hold it.

The names are looked up in the catalogue, and every one has to stand in the text of its scenario, so a slip in the list is found here.
"""
from __future__ import annotations

import re
from pathlib import Path

from .kits import Kits
from .text import ContentError, localized

CARDS = {"spells", "skill", "cards", "bonus"}
# The kinds that come from one section of the catalogue, by the end of its id.
SECTIONS = {
    "summoned": "conflux/summoned-units", "towns": "sg-regular/random-town-card", "banks": "naval-battles/location-tile",
    "bank-cards": "naval-battles/creature-bank-card", "naval-tokens": "naval-battles/tokens", "empowered": "naval-battles/empowered-abilities-card",
    "naval-board": "naval-battles/combat-boards", "dice": "core/dice",
}
# How the Content Guides print a name that the scenarios spell in another way.
PRINTED = {"Whirlpool": "Whirpool"}


def compact(record: dict) -> dict:
    return {k: v for k, v in record.items() if v is not None}


class ScenarioParts:
    def __init__(self, path: Path, kits: Kits, families: set[str], faction_names: dict) -> None:
        self.path, self.kits, self.faction_names = path, kits, faction_names
        self.kinds: dict[str, tuple[str, str, str]] = {}
        self.rows: dict[str, list[tuple[str, str, str]]] = {}
        for number, raw in enumerate(path.read_text(encoding="utf-8").splitlines(), start=1):
            cells = [cell.strip() for cell in raw.split("|")]
            where = f"content/{path.name}:{number}"
            if not raw.strip() or raw.startswith("#"):
                continue
            if len(cells) == 4 and cells[1] in families:
                self.kinds[cells[0]] = (cells[1], cells[2], cells[3])
            elif len(cells) == 3 and cells[1] in self.kinds:
                self.rows.setdefault(cells[0], []).append((cells[1], cells[2], where))
            else:
                raise ContentError(f"{where}: neither a kind of parts nor the parts of a scenario")

    def take(self, scenario: str, products: list[str], text: str) -> list[dict]:
        """The parts of a scenario. Of parts that are in several boxes, those of the base game and then of the needed [products] come first."""
        order = ["core", *(p for p in products if p != "core")]
        return [self._take(kind, value, order, text.lower(), where) for kind, value, where in self.rows.pop(scenario, [])]

    def finish(self) -> None:
        if self.rows:
            raise ContentError(f"content/{self.path.name}: unknown scenarios {sorted(self.rows)}")

    def _take(self, kind: str, value: str, order: list[str], text: str, where: str) -> dict:
        family, *labels = self.kinds[kind]
        parts: list[dict] = []
        sources: list[str] = []
        faction = None
        if ":" in value:
            faction, value = (v.strip() for v in value.split(":", 1))
            if faction.startswith("~"):
                faction = faction[1:]
            else:
                self._check(kind, faction, text, where)
        wanted = [re.fullmatch(r"(?:(\d+) )?(~?)(.+?)(?: \((bronze|silver|gold|azure)\))?", name.strip()) for name in value.split(",")]
        numbers = [int(m[1]) if m[1] else None for m in wanted]
        for match, count in zip(wanted, numbers):
            name, tier = match[3], match[4]
            if not match[2] and name not in ("all", "deck"):
                self._check(kind, name, text, where)
            if kind in ("heroes", "cubes"):
                faction = name
            for product, part in self._find(kind, name, tier, faction, count, order, where):
                parts.append(part)
                if product not in sources:
                    sources.append(product)
        # The number stands with the parts. Where several could be meant, or where there is just one, the label has it.
        count = numbers[0] if len(numbers) == 1 and (numbers[0] == 1 or all("count" not in p for p in parts)) else None
        if count is not None:
            parts = [{k: v for k, v in part.items() if k != "count"} for part in parts]
        # "token / tokens": the first form stands after a number.
        en, cs = (label.split(" / ")[0 if count is not None else -1] for label in labels)
        if faction:
            if faction not in self.faction_names:
                raise ContentError(f"{where}: unknown faction '{faction}'")
            en, cs = f"{en}: {faction}", f"{cs}: {self.faction_names[faction]}"
        return compact({"family": family, "count": count, "label": localized(en, cs), "parts": parts, "from": sources})

    @staticmethod
    def _check(kind: str, name: str, text: str, where: str) -> None:
        """The scenario must name the part itself. A "~" in the list says that it uses other words."""
        word = name.split(" ", 1)[1] if kind in CARDS and name.split(" ", 1)[0] in ("spell", "ability", "artifact", "specialty") else name
        word = re.sub(r" (I|IV|VI|\(Entrance\)|\(Exit\))$", "", word).removesuffix(" token").removesuffix("s")
        if word.lower().replace("’", "'") not in text.replace("’", "'"):
            raise ContentError(f"{where}: the scenario does not name '{word}'")

    def _find(self, kind: str, name: str, tier: str | None, faction: str | None, count: int | None, order: list[str], where: str) -> list[tuple[str, dict]]:
        kits = self.kits
        if kind == "heroes":
            models = kits.files["kits"]["factions"][name]["models"]
            # Both models when the scenario needs two, otherwise a choice.
            return [(self._home(name), m | {"count": 1} if count == len(models) else {k: v for k, v in m.items() if k != "count"}) for m in models]
        if kind == "cubes":
            cubes = kits.files["kits"]["factions"][name]["cube"][0]
            return [(self._home(name), compact(cubes | {"count": count}))]
        if kind == "building":
            building = next((b for b in kits.files["kits"]["factions"][faction]["buildings"] if b["name"] == name), None)
            if building is None:
                raise ContentError(f"{where}: {faction} has no building '{name}'")
            return [(self._home(faction), building)]
        if kind in ("army", "bonus-units", "neutral", "unit-models"):
            return [self._unit(kind, name, tier, faction, count, order, where)]
        if kind == "spells":
            return [self._card(f"spell {name}", count, order, where)]
        if kind in CARDS:
            return [self._card(name, count, order, where)]
        if kind == "war-machines":
            return [self._card(f"war-machines {name}", count, order, where)]
        if kind == "tokens":
            items = [(p, i) for p, s, i in kits.items if s["family"] == "tokens" and kits._printed(i).startswith(PRINTED.get(name, name))]
        else:
            section = next(s for id_, s in kits.sections.items() if id_.startswith(SECTIONS[kind]))
            product = section["id"].split("/")[0]
            if name == "deck":
                return [(product, kits._part(section["items"][0]["pics"][0], section["title"], section["total"]))]
            items = [(product, i) for i in section["items"] if name == "all" or kits._printed(i) == name or kind == "dice" and kits._printed(i).startswith(name)]
        return self._variants(items, name, count, where)

    def _variants(self, items: list[tuple[str, dict]], name: str, count: int | None, where: str) -> list[tuple[str, dict]]:
        """Parts with several pictures. Whoever needs fewer than there are has a choice, so there are no numbers then."""
        if not items:
            raise ContentError(f"{where}: nothing in the catalogue is called '{name}'")
        if name == "all" or len(items) > 1 and count is not None and count >= sum(i.get("count", 1) for _, i in items):
            return [(p, self.kits._item(i)) for p, i in items]
        names: dict[str, tuple[str, dict]] = {}
        for product, item in items:
            names.setdefault(self.kits._printed(item), (product, self.kits._part(item["pics"][0], item["name"], count if len(items) == 1 else None)))
        return list(names.values())

    def _unit(self, kind: str, name: str, tier: str | None, faction: str | None, count: int | None, order: list[str], where: str) -> tuple[str, dict]:
        wanted = "neutral_unit" if kind == "neutral" else "faction_unit"
        found = [u for u in self.kits.files["units"] if u["kind"] == wanted and u["name"] == name and (faction is None or u["faction"] == faction)]
        found.sort(key=lambda u: order.index(u["product"]) if u["product"] in order else len(order))
        if not found or tier not in (None, found[0]["tier"]):
            raise ContentError(f"{where}: no unit card '{name}' {tier or ''}")
        unit = found[0]
        if count is not None and count > sum(u["copies"] or 1 for u in found):
            raise ContentError(f"{where}: there are not {count} cards of '{name}'")
        return unit["product"], self.kits._part(unit["model"] if kind == "unit-models" else unit["pics"][0], localized(name, unit.get("nameCs")), count)

    def _card(self, name: str, count: int | None, order: list[str], where: str) -> tuple[str, dict]:
        kind, name = name.split(" ", 1)
        items = [(p, i) for p, s, i in self.kits.items if s["id"].split("/")[1].startswith(kind)]
        if kind == "specialty":
            hero, level = name.rsplit(" ", 1)
            items = [(p, i) for p, i in items if re.fullmatch(rf"{re.escape(hero)} - .+ {level}", self.kits._printed(i))]
        else:
            items = [(p, i) for p, i in items if self.kits._printed(i) == name]
        items.sort(key=lambda found: order.index(found[0]) if found[0] in order else len(order))
        if not items or count is not None and count > sum(i["count"] for _, i in items):
            raise ContentError(f"{where}: the boxes do not hold {count or 1} x '{name}'")
        product, item = items[0]
        title = self.kits.files["kits"]["shared"]["magic-arrow"]["name"] if name == "Magic Arrow" else item["name"]
        return product, self.kits._part(item["pics"][0], title, count)

    def _home(self, faction: str) -> str:
        return next(t["product"] for t in self.kits.files["towns"] if t["faction"] == faction)
