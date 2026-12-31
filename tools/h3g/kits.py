"""What everybody takes from the boxes: the parts of every faction, Hero and step as pictures with names and numbers.

A part is {"pic": id of a picture, "name": in one or two languages, "count": how many of it, if known}. The names and numbers come
from the catalogue of the content guides, so they are never typed in twice. docs/pictures.md describes the words of a step.
"""
from __future__ import annotations

import re

from .text import ContentError, localized

# The round signs on the Building tiles, as analysis/data/town-buildings.json describes them. The bronze, silver and gold star are the
# Dwellings (Rulebook p17). The first pattern that fits counts.
SIGNS = [(kind, re.compile(pattern)) for kind, pattern in [
    ("mage-guild", r"ring of rays|rosette|ringed by small dots"), ("bronze", r"bronze"), ("silver", r"silver"), ("gold", r"gold.* star"),
    ("citadel", r"\bfort\b|castle"), ("city-hall", r"house|small white building|horn"), ("faction", r"tent"),
]]
PRINTED = {"City Hall": "city-hall", "Citadel": "citadel", "Mage Guild": "mage-guild"}
LEVELS = ("I", "IV", "VI")

# What depends on the faction, the Hero or the scenario of a game. The app looks it up in kits.json, or in the scenario.
FACTION = {"town-board", "buildings", "bronze", "units", "bronze-units", "unit-models", "cubes", "cube", "build", "population", "spell-book", "models"}
HERO = {"specialties", "specialty-1", "ability"}
GAME = {"book", "tiles", "hero-card", "statistics", "magic-arrow", "starting-units", "starting-buildings"}
DRAWINGS = {"map", "level", "buildings", "income", "rounds"}
SPOTS = {
    "table": {"map", "combat-board", "neutral-decks", "shared-decks", "round-tracker", "astrologers", "tokens"},
    "area": {"town-board", "buildings", "hero-card", "specialties", "deck", "resources", "units"},
    "arena": {"battlefield-board", "obstacles", "decks", "extra-decks", "tokens", "dice", "round-tracker"},
}


# The Content Guides name a model like one creature, the cards name many. These are not formed in the regular way, or slips in print.
SINGULAR = {"Cerberi": "Cerberus", "Pit Lords": "Pit Lor", "Efreet": "Efreeti", "Cyclopes": "Cyclop", "Wolf Raiders": "Wolf Rider", "Dwarves": "Dwarf",
            "Elves": "Elf", "Pegasi": "Pegasus", "Magi": "Mage", "Seamen": "Seaman", "Lizardmen": "Lizardman", "Phoenixes": "Phoenix", "Nixes": "Nix",
            "Sorceresses": "Sorceress", "Mummies": "Mummy", "Dragon Flies": "Dragon Fly", "Ballista": "Balista", "Satyrs": "Satyr"}

# The Content Guide shows the ruins of the Walls and the Gate as the front. They come on the board with their other side up, which stands.
STANDING = {"core/gates-walls-card-p18"}

# Models whose names in the Trays Guides and in the Content Guides differ. There is one yellow Hero, who is Tarnum.
TRAY_MODELS = {"Tarnum Hero": "Hero Miniature", "Random Town": "Random City Miniature",
               "Temple of Sea": "Temple of the Sea Miniature"}


def signs(town: dict) -> list[tuple[str, bool, int]]:
    """For every Building tile: its kind, whether it holds two buildings, and the place of its front in the row of the guide."""
    found = []
    for n, tile in enumerate(town["building_tiles"], start=1):
        text = tile["badge_description"]
        own = re.split(r"[;.]", re.sub(r"^reverse shows ONE badge: ", "", text))[0]
        kind = next((k for k, pattern in SIGNS if pattern.search(own)), None)
        if kind is None or PRINTED.get(tile["name"], kind) != kind:
            raise ContentError(f"town-buildings.json: {town['faction']} '{tile['name']}': the sign '{own}' does not say what it is")
        front = re.search(r"(\d)\w\w picture of the front row", text)
        found.append((kind, bool(re.search(r"two badges", text, re.I)), int(front[1]) if front else n))
    if len({f[0] for f in found}) != 7 or sorted(f[2] for f in found) != list(range(1, 8)) or sum(f[1] for f in found) != 1:
        raise ContentError(f"town-buildings.json: the seven signs of {town['faction']} are not all different: {found}")
    return found


class Kits:
    def __init__(self, files: dict) -> None:
        self.files = files
        self.sections = {s["id"]: s for p in files["components"]["products"] for s in p["sections"]}
        self.items = [(p["product"], s, i) for p in files["components"]["products"] for s in p["sections"] for i in s["items"]]
        self._link_models()

    def _link_models(self) -> None:
        """Gives every unit the picture of its model. The guide of the base game shows no single models of units, only the Trays Guide does."""
        models = {}
        for _, section, item in self.items:
            name = re.fullmatch(r"(.+) Miniature(?: \(A\))?", self._printed(item))
            if name and section["family"] == "models":
                models[name[1]] = item["pics"][0]
        used = set()
        for unit in self.files["units"]:
            name = SINGULAR.get(unit["name"], unit["name"].removesuffix("s"))
            if name in models:
                unit["model"] = models[name]
                used.add(name)
        rest = [name for name in models if name not in used and not re.search(r"Hero|Town|City|Ship|Utopia|Temple of the Sea", name)]
        if rest:
            raise ContentError(f"components.json: no unit card has the models {rest}")

    def in_tray(self, cavity: dict, unit: dict | None) -> list[str]:
        """
        The pictures of the model in a compartment of a tray. No guide says which of the two Heroes of a faction stands where, so there are both.
        The guides show no single models of the units of the base game.
        """
        if unit is not None:
            return [unit["model"]] if "model" in unit else []
        own = self.files["kits"]["factions"].get(cavity.get("group"))
        if cavity["kind"] == "hero" and own is not None:
            return [m["pic"] for m in own["models"]]
        name = cavity["content"].replace(" (inferred)", "")
        name = TRAY_MODELS.get(name, f"{name} Miniature")
        found = [i["pics"][0] for _, _, i in self.items if self._printed(i) == name]
        if len(found) != 1:
            raise ContentError(f"trays.json: {len(found)} parts of the catalogue are called '{name}'")
        return found

    # ------------------------------------------------------------------ parts

    @staticmethod
    def _part(pic: str, name: dict | str, count: int | None) -> dict:
        return {"pic": pic, "name": name} | ({} if count is None else {"count": count})

    def _item(self, item: dict) -> dict:
        return self._part(item["pics"][0], item["name"], item.get("count"))

    @staticmethod
    def _printed(item: dict) -> str:
        return item["name"] if isinstance(item["name"], str) else item["name"]["en"]

    def _find(self, product: str, *names: str) -> dict:
        found = [i for p, _, i in self.items if p == product and self._printed(i) in names]
        if len(found) != 1:
            raise ContentError(f"components.json: {len(found)} parts of {product} are called {' or '.join(names)}")
        return found[0]

    def _neutral_decks(self) -> list[dict]:
        """The four decks of the base game. They lie face down, so their backs are shown."""
        names = {"bronze": ("Bronze", "bronzový"), "silver": ("Silver", "stříbrný"), "gold": ("Gold", "zlatý"), "azure": ("Azure", "azurový")}
        parts = []
        for tier, (en, cs) in names.items():
            cards = [u for u in self.files["units"] if u["kind"] == "neutral_unit" and u["product"] == "core" and u["tier"] == tier]
            parts.append(self._part(cards[0]["pics"][1], localized(en, cs), sum(u["copies"] for u in cards)))
        if sum(p["count"] for p in parts) != self.sections["core/neutral-unit-p8"]["total"]:
            raise ContentError(f"units.json: the Neutral Unit decks have {parts} cards, the guide counts {self.sections['core/neutral-unit-p8']['total']}")
        return parts

    def _ai_kinds(self) -> list[dict]:
        """The three kinds of AI cards that a scenario counts. The sign at the bottom of a card tells them apart (Rulebook p33, "Card Type")."""
        kinds = [("Attack|Defense", "Might cards, helmet at the bottom", "karty síly, dole přilba"), ("Cast a spell", "Magic cards, hat at the bottom", "karty magie, dole klobouk"),
                 ("Use a skill", "Skill cards, square cap at the bottom", "karty dovednosti, dole čtvercová čepice")]
        cards = self.sections["core/ai-hero-card-p7"]["items"]
        groups = [(en, cs, [i for i in cards if re.match(names, self._printed(i))]) for names, en, cs in kinds]
        if sum(len(found) for _, _, found in groups) != len(cards):
            raise ContentError("components.json: an AI card belongs to no kind")
        return [self._part(found[0]["pics"][0], localized(en, cs), sum(i["count"] for i in found)) for en, cs, found in groups]

    def words(self, text: str, where: str) -> dict:
        """
        The last cell of a "take" line: section ids (all their parts), "=" and a section id (one deck), picture ids (with "*2" for another
        number than in the box), "ai-kinds", "neutral-decks", "black-cube", or words that depend on the game.
        """
        parts, kit = [], []
        for word in text.split():
            word, _, count = word.partition("*")
            if word in FACTION | HERO | GAME:
                kit.append(word)
            elif word == "neutral-decks":
                parts += self._neutral_decks()
            elif word == "ai-kinds":
                parts += self._ai_kinds()
            elif word == "black-cube":
                parts.append(self._part(self._find("core", "Neutral Acrylic Cubes")["pics"][0], localized("black cube", "černá kostička"), 1))
            elif word.startswith("=") and word[1:] in self.sections:
                section = self.sections[word[1:]]
                parts.append(self._part(section["items"][0]["pics"][0], section["title"], section["total"]))
            elif word in self.sections:
                side = 1 if word in STANDING else 0
                parts += [self._item(i) | {"pic": i["pics"][side]} for i in self.sections[word]["items"]]
            else:
                # The front of a part, or else its other side.
                found = next((i for side in (0, 1) for _, _, i in self.items if i.get("pics", [])[side:side + 1] == [word]), None)
                if found is None:
                    raise ContentError(f"{where}: nothing to show is called '{word}'")
                parts.append(self._item(found) | {"pic": word} | ({"count": int(count)} if count else {}))
        return {"parts": parts, "kit": kit}

    def more(self, take: dict) -> list[str]:
        """The expansions that add to these piles of the base game: parts of the same name, or cards for the same deck."""
        family = take["family"]
        names = {"Neutral Unit cards"} if family == "neutral-cards" else {self._printed(p) for p in take["parts"] if p.get("count", 0) > 1 and p["pic"].startswith("cg-core/")}
        return list(dict.fromkeys(p for p, s, i in self.items if p != "core" and family == i.get("family", s["family"]) and
                                  names & {self._printed(i), self._printed({"name": s["title"]})}))

    @staticmethod
    def drawings(text: str, where: str) -> list[str]:
        """The words of a "draw" line: map, level, buildings, income, rounds, or a table with the places that stand out, for example area/deck."""
        for word in text.split():
            table, _, spots = word.partition("/")
            if word not in DRAWINGS and not (table in SPOTS and set(filter(None, spots.split("+"))) <= SPOTS[table]):
                raise ContentError(f"{where}: unknown drawing '{word}'")
        return text.split()

    # ------------------------------------------------------------------ factions, Heroes, books

    def _reverse(self, item: dict) -> dict:
        """The other side of a token, which shows that it was used. There is one picture for tokens with the same reverse."""
        return self._part(item["pics"][1], item["name"], None)

    def _faction(self, town: dict) -> dict:
        name, product = town["faction"], town["product"]
        board = self._find(product, f"{name} Town Board")
        cubes = self._item(self._find(product, f"{name} Acrylic Cubes"))
        units = [u for u in self.files["units"] if u["kind"] == "faction_unit" and u["faction"] == name and u["product"] == product]
        cards = {u["id"]: self._part(u["pics"][0], localized(u["name"], u.get("nameCs")), 1) for u in units}
        if len(cards) != 7:
            raise ContentError(f"units.json: {name} has {len(cards)} Unit cards")
        build, population = (self._find(product, f"{word} {name}") for word in ("Build", "Population"))
        book = self._find(product, f"Spell Book {name}", f"Spells Book {name}")
        # With two buildings on a tile, the reverse shows the first one alone.
        bronze = next(b for b in town["buildings"] if b["kind"] == "bronze")
        return {
            "town-board": [self._item(board)],
            "buildings": [self._part(b["pics"][0], b["name"], 1) for b in town["buildings"]],
            "bronze": [self._part(bronze["pics"][1 if bronze.get("double") else 0], localized("Bronze Dwelling", "bronzový příbytek"), 1)],
            "units": list(cards.values()),
            "bronze-units": [cards[u["id"]] for u in units if u["tier"] == "bronze"],
            "unit-models": [cards[u["id"]] | {"pic": u["model"]} for u in units if "model" in u],
            "cubes": [cubes], "cube": [self._part(cubes["pic"], cubes["name"], None)],
            "build": [self._item(build)], "population": [self._item(population)], "spell-book": [self._item(book)],
            # Not for the setup: how the three tokens look after they were used, in the same order.
            "used": [self._reverse(token) for token in (build, population, book)],
            # One of the two, so there is no number.
            "models": [self._part(m["pics"][0], m["name"], None) for m in (self._find(product, f"{name} Hero Miniature ({letter})") for letter in "AB")],
        }

    def _hero(self, hero: dict) -> dict:
        def specialty(level: str) -> dict:
            title = f"{hero['name']} - {hero['specialty']}"
            found = [i for _, s, i in self.items if s["id"].split("/")[1].startswith("specialty-card") and
                     re.fullmatch(re.escape(title) + (r" I(ness)?" if level == "I" else f" {level}"), self._printed(i))]  # one slip in print
            if len(found) != 1:
                raise ContentError(f"components.json: {len(found)} Specialty cards '{title} {level}'")
            return self._part(found[0]["pics"][0], f"{hero['specialty']} {level}", 1)

        cards = {level: specialty(level) for level in LEVELS}
        abilities = [(p, i) for p, s, i in self.items if s["id"].split("/")[1].startswith("ability-card") and self._printed(i) == hero["ability"]]
        if not abilities:
            raise ContentError(f"components.json: no Ability card '{hero['ability']}' for {hero['name']}")
        abilities.sort(key=lambda found: (found[0] != hero["product"], found[0] != "core"))
        return {"specialties": list(cards.values()), "specialty-1": [cards["I"]], "ability": [self._part(abilities[0][1]["pics"][0], hero["ability"], 1)]}

    def _shared(self) -> dict:
        """Parts whose number depends on the Hero or on the scenario. Of the Monoliths, which have several colours, the first ones are shown."""
        found = {key: self._find("core", name) for key, name in [
            ("attack", "Attack"), ("defense", "Defense"), ("power", "Power"), ("knowledge", "Knowledge"), ("magic-arrow", "Magic Arrow"),
            ("round-tracker", "Round Tracker"), ("arrow-tower", "Arrow Tower")]}
        found["subterranean-gate-token"] = self.sections["stronghold/subterranean-gate-token-p17"]["items"][0]
        monoliths = self.sections["conflux/monolith-token-double-sided-p17"]["items"]
        for key, name in [("one-way-monolith", "One-way Monolith token (Entrance)"), ("two-way-monolith", "Two-way Monolith token")]:
            found[key] = next(i for i in monoliths if self._printed(i) == name)
        parts = {key: self._part(item["pics"][0], item["name"], None) for key, item in found.items()}
        parts["magic-arrow"]["name"] = localized("Magic Arrow", "Magický šíp")
        # Both sides of these two are used in the game.
        for key, name in [("movement", "Movement"), ("morale", "Morale")]:
            token = self._find("core", name)
            parts[key], parts[f"{key}-reverse"] = self._part(token["pics"][0], token["name"], None), self._reverse(token)
        return parts

    def _books(self) -> dict:
        """The books with scenarios by their ids in sources.json. The booklet of the Introduction Scenario is in no Content Guide."""
        found = {}
        for document in self.files["sources"]["documents"]:
            if document["kind"] == "mission_book":
                items = [i for p, _, i in self.items if p == document["product"] and self._printed(i).endswith("Mission Book")]
            else:
                name = {"battlefield-rulebook": "Rulebook", "tournament-book": "Tournament Book"}.get(document["id"])
                items = [self._find(document["product"], name)] if name else []
            if len(items) == 1:
                found[document["id"]] = self._part(items[0]["pics"][0], document["title"], 1)
            elif document["kind"] == "mission_book":
                raise ContentError(f"components.json: {len(items)} Mission Books of {document['product']}")
        intro = next(d for d in self.files["sources"]["documents"] if d["id"] == "intro-scenario")
        return found | {"intro-scenario": self._part("intro-scenario/1/intro-cover", intro["title"], 1)}

    def build(self) -> dict:
        return {"factions": {t["faction"]: self._faction(t) for t in self.files["towns"]}, "heroes": {h["id"]: self._hero(h) for h in self.files["heroes"]},
                "books": self._books(), "shared": self._shared()}


# ---------------------------------------------------------------------- starting units of the scenarios

NAMED = re.compile(r"(?:an? )?(few|pack)(?: of)? (?!bronze|silver|gold)(.+)", re.I)
TIERED = re.compile(r"(\d) [x×] (?:an? )?(few|pack)(?: of)?(?: the)? (bronze|silver|gold)\b(?: units?)?(?: with the (highest|lowest) recruitment cost)?(?: \(.*\))?", re.I)


def starting_units(texts: list[dict | str], units: list[dict], where: str) -> list[dict]:
    """What the scenario says about the starting units, in a form that can be shown: a card, or a number of cards of a tier."""
    result = []
    for text in texts:
        en = text if isinstance(text, str) else text["en"]
        if tiered := TIERED.fullmatch(en):
            count, side, tier, pick = tiered.groups()
            result.append({"side": side.lower(), "count": int(count), "tier": tier.lower()} | ({"pick": pick.lower()} if pick else {}))
            continue
        named = NAMED.fullmatch(en)
        name = named[2] if named else re.sub(r" \(.*\)$", "", en)
        kind = "faction_unit" if named else "neutral_unit"
        # The books call the Wolf Raiders of the Stronghold "Wolf Riders" once, and one Rogue is a card of the Rogues.
        name = {"Wolf Riders": "Wolf Raiders"}.get(name, name)
        found = [u for u in units if u["kind"] == kind and u["name"] in (name, name + "s")]
        if not found:
            raise ContentError(f"{where}: no unit card for the starting unit '{en}'")
        result.append({"side": named[1].lower() if named else "single", "count": 1, "unit": min(found, key=lambda u: u["product"] == "sg-regular")["id"]})
    return result
