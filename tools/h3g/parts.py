"""Czech names for the parts that the Content Guides list. Only official terms are used; other names stay English."""

import re

TILES = {"Starting": "startovní", "Near": "blízký", "Far": "daleký", "Center": "středový"}
FAMILIES = {
    "unit-name": ("neutral-cards", "unit-cards", "naval"),
    "location": ("models", "map-models", "naval"),
    "faction": ("ai-cards",),
}

# Pattern of the printed name, then the Czech name. {1:f} is the first group as a faction, {1:t} as a kind of tile.
PATTERNS = [(re.compile(pattern + r"\Z"), czech) for pattern, czech in [
    (r"(\w+) Hero Miniature \(([AB])\)", "{1:f}: figurka hrdiny {2}"),
    (r"(\w+) Town Miniature", "{1:f}: model města"),
    (r"(\w+) Town Board Tiles", "{1:f}: dílky budov"),
    (r"(\w+) Town Board", "{1:f}: deska města"),
    (r"(.+) (Starting|Near|Far|Center) Tile \((.+)\)", "{1:f}: {2:t} dílek {3}"),
    (r"(Sea|Subterranean|Subterrain) (Near|Center) \((.+)\)", "{1:f}: {2:t} dílek {3}"),
    (r"Elemental Near (\w+) \((.+)\)", "Elemental ({1}): blízký dílek {2}"),
    (r"Center Tile \((.+)\)", "Středový dílek {1}"),
    (r"Neutral Acrylic Cubes", "Neutrální kostičky"),
    (r"(\w+) Acrylic Cubes", "{1:f}: kostičky"),
    (r"Build (\w+)", "Výstavba: {1:f}"),
    (r"Population (\w+)", "Populace: {1:f}"),
    (r"Spells? Book (\w+)", "Kniha kouzel: {1:f}"),
    (r"Gold (\d+)", "Zlato {1}"),
    (r"Building Material (\d+)", "Stavební materiály {1}"),
    (r"Valuable (\d+)", "Cennosti {1}"),
    (r"Damage (\d/\d)", "Poškození {1}"),
    (r"Movement", "Pohyb"),
    (r"Morale", "Morálka"),
    (r"Morale Miniature", "Morálka"),
    (r"Defense / Paralysis", "Obrana / ochromení"),
    (r"Grail(?: Miniature)?", "Grál"),
    (r"Campfire Miniature", "Ohniště"),
    (r"Treasure Chest Miniature", "Truhla"),
    (r"Hourglass Miniature", "Přesýpací hodiny"),
    (r"Attack Dice \(D6\)", "Kostky útoku (D6)"),
    (r"Resource Dice \(D6\)", "Kostky surovin (D6)"),
    (r"Treasure Dice \(D6\)", "Kostky pokladu (D6)"),
    (r"Wall (\d)", "Hradba {1}"),
    (r"Gate", "Brána"),
    (r"Arrow Tower", "Střílna"),
    (r"SG (\w+) Hero", "{1:f}: karta hrdiny (Stretch Goals)"),
    (r"(\w+) Hero(?: \(([AB])\))?", "{1:f}: karta hrdiny {2}"),
    (r"(\w+) Unit leaflet", "{1:f}: leták s jednotkami"),
    (r"Location leaflet", "List s lokacemi"),
    (r"(\d)-hex obstacle(?: (\([AB]\)))?", "Překážka, počet polí: {1} {2}"),
    (r"Initiative", "Iniciativa"),
    (r"Rulebook", "Pravidla"),
    (r"Tournament Book", "Kniha turnajů"),
    (r"Mission Book", "Kniha misí"),
    (r"(\w+) Mission Book", "Kniha misí: {1}"),
    (r"Round Tracker", "Počítadlo kol"),
    (r"Combat Boards?", "Deska bojiště"),
    (r"Player’s Aid", "Přehledová karta"),
    (r"(\w+) - (.+)", "{1:f}: {2:u}"),
]]
STATISTICS = {"Attack": "Útok", "Defense": "Obrana", "Power": "Moc", "Knowledge": "Vědomosti"}
# Names on these cards are titles, not terms: "Rulebook" is also an Astrologers Proclaim card.
TITLES = ("might-magic-cards", "astrologers", "ai-cards", "battlefield-cards")


class PartNames:
    def __init__(self, terms, factions: dict[str, str]):
        """[terms] are the entries of the glossary, [factions] the Czech names of the factions that have one."""
        self.factions = factions
        self.terms = {(t["category"], t["en"].lower()): t["cs"] for t in terms if t.get("cs")}

    def czech(self, name: str, heading: str, family: str) -> str | None:
        """The Czech name, or None when there is no official one."""
        if heading in ("Statistics card", "Empowered statistics"):
            return STATISTICS.get(name)
        for category, families in FAMILIES.items():
            if family in families and (term := self._term(category, name.removesuffix(" Miniature"))):
                return term
        if family in TITLES:
            return None
        for pattern, czech in PATTERNS:
            if match := pattern.match(name):
                return self._fill(czech, match)
        return None

    def _term(self, category: str, name: str) -> str | None:
        """Some unit cards are listed in the singular."""
        return self.terms.get((category, name.lower())) or self.terms.get((category, name.lower() + "s"))

    def _fill(self, czech: str, match: re.Match) -> str:
        def group(place: re.Match) -> str:
            text = match.group(int(place[1])) or ""
            if place[2] == "f":
                return self.factions.get(text, {"Sea": "Moře", "Subterranean": "Podzemí", "Subterrain": "Podzemí"}.get(text, text))
            if place[2] == "t":
                return TILES[text]
            if place[2] == "u":
                return self._term("unit-name", text) or text
            return text
        return re.sub(r"\{(\d)(?::(\w))?\}", group, czech).strip()
