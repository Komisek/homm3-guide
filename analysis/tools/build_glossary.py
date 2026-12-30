#!/usr/bin/env python3
"""Build analysis/data/glossary.json.

English terms come from the official English Core Rulebook (homm-rulebook_EN.pdf),
Czech terms from the official Czech companion rulebook (HoMM-Rulebook_CZ.pdf).
Each pair is checked against the two text layers: the tool records the first page
on which each term (regex stem, to tolerate Czech inflection) occurs. A pair whose
Czech stem is not found is written with cz_page = null and verified = false.

usage: python3 build_glossary.py <en_rulebook.txt> <cz_rulebook.txt> <out.json>
The Czech text is produced by streaming the official PDF through pdftotext
(nothing from the PDF is stored in the output folder).
"""
import json
import re
import sys

# (category, english term, czech term, en regex, cz regex)
T = [
    # --- printed components -------------------------------------------------
    ("component", "Rulebook", "pravidla", r"Rulebook", r"\bpravidla"),
    ("component", "Mission Book", "Kniha misí", r"Mission Book", r"Knih\w+ mis"),
    ("component", "Tournament Book", "Kniha turnajů", r"Tournament", r"Knih\w+ turnaj"),
    ("component", "Map tile", "dílek mapy", r"Map Tiles?", r"díl\w+ mapy"),
    ("component", "Starting tile", "startovní dílek", r"Starting( Map)? Tiles?", r"startovní"),
    ("component", "Far tile", "daleký dílek", r"\bFar\b", r"dalek"),
    ("component", "Near tile", "blízký dílek", r"\bNear\b", r"blízk"),
    ("component", "Center tile", "středový dílek", r"Center", r"středov"),
    ("component", "Player's Aid", "přehledová karta", r"Player.s Aid", r"přehledov\w+ kart"),
    ("component", "Combat Board", "deska bojiště", r"Combat Board", r"desk\w+ bojiště"),
    ("component", "Town Board", "deska města", r"Town Board", r"desk\w+ města"),
    ("component", "Building tile", "dílek (městské) budovy", r"Building Tiles?", r"díl\w+ (městské )?budov"),
    ("component", "Hero model", "figurka hrdiny", r"Hero Models?", r"figurk\w+ hrdin"),
    ("component", "Attack die", "kostka útoku", r"Attack (Dice|Die)", r"kostk\w+ útoku"),
    ("component", "Resource die", "kostka surovin", r"Resource (Dice|Die)", r"kostk\w+ surovin"),
    ("component", "Treasure die", "kostka pokladu", r"Treasure (Dice|Die)", r"kostk\w+ pokladu"),
    ("component", "Round tracker", "počítadlo kol", r"Round Tracker", r"počítadl\w+ kol"),
    ("component", "Hero card", "karta hrdiny", r"Hero Cards?", r"kart\w+ hrdin"),
    ("component", "Unit card", "karta jednotky", r"Unit Cards?", r"kart\w+ jednot"),
    ("component", "Neutral Unit card", "karta neutrální jednotky", r"Neutral Unit Cards?", r"kart\w+ neutrální"),
    ("component", "Ability card", "karta dovednosti", r"Ability Cards?", r"kart\w+ dovednost"),
    ("component", "Artifact card", "karta artefaktu", r"Artifact Cards?", r"kart\w+ artefakt"),
    ("component", "Spell card", "karta kouzla", r"Spell Cards?", r"kart\w+ kouz"),
    ("component", "Specialty card", "karta zaměření", r"Specialty Cards?", r"kart\w+ zaměření"),
    ("component", "Statistics card", "základní karta", r"Statistics? Cards?", r"základní\w* kart"),
    ("component", "AI card", "karta AI", r"AI Cards?", r"kart\w+ AI|AI karet"),
    ("component", "Wall card", "karta hradeb", r"Wall Cards?", r"kart\w+ hradeb"),
    ("component", "Gate card", "karta brány", r"Gate Cards?", r"kart\w+ brány"),
    ("component", "Arrow Tower card", "karta střílny", r"Arrow Tower", r"kart\w+ střílny"),
    ("component", "Astrologers Proclaim card", "hvězdářská vyhláška", r"Astrologers Proclaim", r"hvězdářsk\w+ vyhlášk"),
    ("component", "Gold token", "žeton zlaťáků", r"Gold Tokens?", r"žeton\w* zlaťák"),
    ("component", "Build token", "žeton výstavby", r"Build Tokens?", r"žeton\w* výstavby"),
    ("component", "Population token", "žeton populace", r"Population Tokens?", r"žeton\w* populace"),
    ("component", "Spell Book token", "žeton knihy kouzel", r"Spell ?Book Tokens?", r"žeton\w* knihy kouzel"),
    ("component", "Damage token", "žeton poškození", r"Damage Tokens?", r"žeton\w* poškození"),
    ("component", "Paralysis/Defense token", "žeton ochromení/obrany", r"Paralysis/", r"žeton\w* ochromení"),
    ("component", "Movement token", "žeton pohybu", r"Movement Tokens?", r"žeton\w* pohybu"),
    ("component", "Morale token", "žeton morálky", r"Morale Tokens?", r"žeton\w* morálky"),
    ("component", "Grail token", "žeton Grálu", r"Grail Tokens?", r"žeton\w* Grálu"),
    ("component", "Faction cube", "akrylová kostička", r"Faction Cubes?", r"akrylov\w+ kostič"),
    # --- modes and structure of play ----------------------------------------
    ("mode", "Clash", "Střet", r"\bClash\b", r"\bStřet"),
    ("mode", "Campaign", "Kampaň", r"\bCampaign\b", r"\bKampa[ňn]"),
    ("mode", "Alliance", "Aliance", r"\bAlliance\b", r"\bAlianc"),
    ("mode", "Cooperative", "Kooperativní mód", r"Cooperative", r"Kooperativní"),
    ("flow", "Game setup", "Příprava hry", r"Game Setup|GAME SETUP", r"Příprav\w+ hry|PŘÍPRAVA HRY"),
    ("flow", "Round order", "Pořadí kol", r"Round Order|ROUND ORDER", r"Pořadí kol|POŘADÍ KOL"),
    ("flow", "Resource round", "Výrobní kolo", r"Resource Rounds?", r"[Vv]ýrobní\w* kol"),
    ("flow", "Astrologers' Round", "Hvězdářské kolo", r"Astrologers.? Round", r"[Hh]vězdářsk\w+ kol"),
    ("flow", "Player turn", "Tah hráče", r"Player.?s? Turn|PLAYER TURN", r"[Tt]ah\w* hráč|TAH HRÁČE"),
    ("flow", "Movement actions", "Pohybové akce", r"Movement Actions?", r"[Pp]ohybov\w+ akc"),
    ("flow", "Town actions", "Městské akce", r"Town Actions?", r"[Mm]ěstsk\w+ akc"),
    ("flow", "Morale actions", "Akce morálky", r"Morale Actions?", r"[Aa]kc\w+ morálky|AKCE MORÁLKY"),
    ("flow", "Movement Points (MP)", "body pohybu (BP)", r"Movement Points?", r"bod\w* pohybu"),
    ("flow", "Customising the game (optional rules, difficulty)", "Přizpůsobení hry", r"OPTIONAL RULES|Optional Rules", r"PŘIZPŮSOBENÍ HRY|[Pp]řizpůsobení hry"),
    ("flow", "Victory conditions", "Podmínky vítězství", r"Victory Conditions?", r"[Pp]odmínk\w+ vítězství"),
    ("flow", "Starting bonuses", "Počáteční bonusy", r"Starting Bonus", r"[Pp]očátečn\w+ bonus"),
    ("flow", "Difficulty: Easy", "Snadná", r"\bEasy\b", r"[Ss]nadn"),
    ("flow", "Difficulty: Normal", "Normální", r"\bNormal\b", r"[Nn]ormáln"),
    ("flow", "Difficulty: Hard", "Obtížná", r"\bHard\b", r"[Oo]btížn"),
    ("flow", "Difficulty: Impossible", "Nemožná", r"\bImpossible\b", r"[Nn]emožn"),
    ("flow", "Trade table", "Tabulka tržiště", r"Trade Table|TRADE", r"[Tt]abulk\w+ tržiště|TABULKA TRŽIŠTĚ"),
    ("flow", "Symbols overview", "Přehled symbolů", r"SYMBOLS|Symbols", r"PŘEHLED SYMBOLŮ|[Pp]řehled symbolů"),
    # --- heroes and cards ----------------------------------------------------
    ("hero", "Main Hero", "hlavní hrdina", r"Main Hero", r"[Hh]lavní\w* hrdin"),
    ("hero", "Secondary Hero", "sekundární hrdina", r"Secondary Hero", r"[Ss]ekundární\w* hrdin"),
    ("hero", "Hero of Might", "hrdina síly", r"Heroes of Might", r"hrdin\w+ síly"),
    ("hero", "Hero of Magic", "hrdina magie", r"Heroes of Magic", r"hrdin\w+\s+magie|hrdinové\s+magie"),
    ("hero", "Level effects", "Efekty úrovní", r"Level Effects?|LEVEL EFFECTS", r"[Ee]fekt\w+ úrovn|EFEKTY ÚROVNÍ"),
    ("hero", "Experience", "zkušenost", r"Experience", r"zkušenost"),
    ("hero", "Hand limit", "limit počtu karet v ruce", r"[Hh]and [Ll]imit", r"limit\w* počtu karet"),
    ("card", "Expert effect", "pokročilý efekt", r"Expert", r"[Pp]okročil\w+ efekt"),
    ("card", "Search (X)", "Nahlédni (X)", r"Search \(", r"Nahlédn"),
    ("card", "Deckbuilding", "Stavba balíčku", r"Deck ?building|DECKBUILDING", r"[Ss]tavb\w+ balíčku|STAVBA BALÍČKU"),
    ("card", "Instant effect", "okamžitý efekt", r"Instant", r"[Oo]kamžit\w+ efekt"),
    ("card", "Activation effect", "aktivační efekt", r"Activation", r"[Aa]ktivační\w* efekt"),
    ("card", "Map effect", "mapový efekt", r"Map effect|Map Effect", r"[Mm]apov\w+ efekt"),
    ("card", "Ongoing effect", "dlouhodobý efekt", r"Ongoing", r"[Dd]louhodob\w+ efekt"),
    ("card", "Discard pile", "odhazovací hromádka", r"[Dd]iscard [Pp]ile", r"odhazovací\w* hromádk"),
    ("card", "Draw deck", "dobírací balíček", r"[Dd]eck", r"dobírací\w* balíč"),
    ("card", "Minor Artifact", "malý artefakt", r"Minor", r"[Mm]al\w+ artefakt"),
    ("card", "Major Artifact", "velký artefakt", r"Major", r"velk\w+ artefakt"),
    ("card", "Relic", "relikvie", r"Relic", r"[Rr]elikvi"),
    ("card", "Positive Morale", "pozitivní morálka", r"Positive Morale", r"[Pp]ozitivní\w* morálk"),
    ("card", "Negative Morale", "negativní morálka", r"Negative Morale", r"[Nn]egativní\w* morálk"),
    # --- resources and town ---------------------------------------------------
    ("resource", "Resources", "suroviny", r"Resources", r"[Ss]urovin"),
    ("resource", "Gold", "zlato / zlaťáky", r"\bGold\b", r"[Zz]lat"),
    ("resource", "Building Materials", "stavební materiály", r"Building Materials?", r"[Ss]tavební\w* materiál"),
    ("resource", "Valuables", "cennosti", r"Valuables?", r"[Cc]ennost"),
    ("town", "Town", "město", r"\bTown\b", r"[Mm]ěst"),
    ("town", "City Hall", "Radnice", r"City Hall", r"Radnic"),
    ("town", "Citadel", "Citadela", r"Citadel", r"Citadel"),
    ("town", "Dwellings", "Příbytky jednotek", r"Dwellings?", r"[Pp]říbyt"),
    ("town", "Mage Guild", "Cech mágů", r"Mage Guild", r"Cech\w* mágů"),
    ("town", "Faction buildings", "Frakční budovy", r"Faction Buildings?", r"[Ff]rakční\w* budov"),
    ("faction", "Castle", "Hrad", r"\bCastle\b", r"\bHrad\b"),
    ("faction", "Dungeon", "Kobky", r"\bDungeon\b", r"\bKobky\b"),
    ("faction", "Necropolis", "Nekropole", r"Necropolis", r"Nekropol"),
    # --- map and locations ----------------------------------------------------
    ("location-category", "Visitable", "k objevení", r"Visitable", r"[Kk] objevení|K OBJEVENÍ"),
    ("location-category", "Flaggable", "k vlastnění", r"Flaggable", r"[Kk] vlastnění|K VLASTNĚNÍ"),
    ("location-category", "Revisitable", "k navštěvování", r"Revisitable", r"[Kk] navštěvování|K NAVŠTĚVOVÁNÍ"),
    ("location", "Water Wheel", "Vodní mlýn", r"Water Wheel", r"[Vv]odní\w* mlýn"),
    ("location", "Windmill", "Větrný mlýn", r"Windmill", r"[Vv]ětrn\w+ mlýn"),
    ("location", "Mystical Garden", "Mystická zahrada", r"Mystical Garden", r"[Mm]ystick\w+ zahrad"),
    ("location", "Shrine of Magic Gesture", "Svatyně magických gest", r"Shrine of Magic Gesture", r"[Ss]vatyn\w+ magických gest"),
    ("location", "Shrine of Magic Incantation", "Svatyně zaříkávání", r"Shrine of Magic Incantation", r"[Ss]vatyn\w+ zaříkávání"),
    ("location", "Learning Stone", "Kámen prozření", r"Learning Stone", r"[Kk]ámen\w* prozření|[Kk]amen\w* prozření"),
    ("location", "Tree of Knowledge", "Strom poznání", r"Tree of Knowledge", r"[Ss]trom\w* poznání"),
    ("location", "Redwood Observatory", "Sekvojová rozhledna", r"Redwood Observatory", r"[Ss]ekvojov\w+ rozhledn"),
    ("location", "Witch Hut", "Chýše čarodějnice", r"Witch Hut", r"[Cc]hýš\w+ čarodějnic"),
    ("location", "Temple", "Chrám", r"\bTemple\b", r"\bChrám"),
    ("location", "Stables", "Stáj", r"\bStables\b", r"\bStáj"),
    ("location", "Warrior's Tomb", "Hrobka", r"Warrior.s Tomb", r"\bHrobk"),
    ("location", "Dragon Utopia", "Dračí utopie", r"Dragon Utopia", r"[Dd]račí\w* utopi"),
    ("location", "Fountain of Youth", "Fontána mládí", r"Fountain of Youth", r"[Ff]ontán\w+ mládí"),
    ("location", "Magic Spring", "Magický pramen", r"Magic Spring", r"[Mm]agick\w+ pramen"),
    ("location", "Trading Post", "Tržiště", r"Trading Post", r"\bTržiště|\btržiště"),
    ("location", "Grail", "Grál", r"\bGrail\b", r"\bGrál"),
    ("location", "Sanctuary", "Kostel", r"\bSanctuary\b", r"\bKostel"),
    ("location", "Obelisk", "Obelisk", r"\bObelisk", r"\bObelisk"),
    ("location", "Settlement", "Osada", r"\bSettlement", r"\bOsad"),
    ("location", "Mine", "Důl", r"\bMines?\b", r"\b[Dd]ůl\b|\b[Dd]oly\b"),
    ("location", "Gold Mine", "Zlatý důl", r"Gold Mine", r"[Zz]lat\w+ důl"),
    ("location", "Ore Mine", "Rudný důl", r"Ore Mine", r"[Rr]udn\w+ důl"),
    ("location", "Alchemist's Lab", "Alchymistická laboratoř", r"Alchemist", r"[Aa]lchymistick\w+ laboratoř"),
    ("location", "Crystal Mine", "Křišťálový důl", r"Crystal Mine", r"[Kk]řišťálov\w+ důl"),
    ("location", "Gem Pond", "Diamantové jezírko", r"Gem Pond", r"[Dd]iamantov\w+"),
    ("location", "Blocked field", "blokované políčko", r"Blocked", r"[Bb]lokovan\w+ políčk"),
    # --- units ----------------------------------------------------------------
    ("unit", "Few (side of a Unit card)", "hrstka", r"\bFew\b", r"hrstk"),
    ("unit", "Pack (side of a Unit card)", "tlupa", r"\bPack\b", r"tlup"),
    ("unit", "Recruit", "verbovat", r"\bRecruit", r"verbov"),
    ("unit", "Reinforce", "posílit", r"\bReinforce", r"posíl"),
    ("unit", "Ground unit", "pozemní jednotka", r"\bGround\b", r"[Pp]ozemní"),
    ("unit", "Flying unit", "létající jednotka", r"\bFlying\b", r"[Ll]étající"),
    ("unit", "Ranged unit", "střílející jednotka", r"\bRanged\b", r"[Ss]třílející"),
    ("unit", "Combat penalty", "bojový postih", r"[Cc]ombat [Pp]enalty", r"bojov\w+ postih"),
    ("unit", "Bronze unit", "bronzová jednotka", r"\bBronze\b", r"[Bb]ronzov"),
    ("unit", "Silver unit", "stříbrná jednotka", r"\bSilver\b", r"[Ss]tříbrn"),
    ("unit", "Gold unit", "zlatá jednotka", r"Gold units?", r"[Zz]lat\w+ jednot"),
    ("unit", "Azure unit", "azurová jednotka", r"\bAzure\b", r"[Aa]zurov"),
    ("unit", "Neutral unit", "neutrální jednotka", r"Neutral Units?", r"neutrální\w* jednot"),
    # --- combat ----------------------------------------------------------------
    ("combat", "Combat", "souboj", r"\bCombat\b", r"[Ss]ouboj"),
    ("combat", "Combat round", "klání", r"Combat Rounds?", r"\bklání"),
    ("combat", "Backline", "zadní linie", r"[Bb]ackline", r"[Zz]adní\w* lini"),
    ("combat", "Frontline", "přední linie", r"[Ff]rontline", r"[Pp]řední\w* lini"),
    ("combat", "Activation", "aktivace", r"\bActivation", r"[Aa]ktivac"),
    ("combat", "Obstacles", "bojové překážky", r"\bObstacles?\b", r"překážk"),
    ("combat", "Retaliation", "odvetný útok", r"\bRetaliat", r"[Oo]dvetn\w+ útok"),
    ("combat", "Adjacent unit", "sousedící jednotka", r"Adjacent", r"[Ss]ousedící\w* jednot"),
    ("combat", "Paralysis", "ochromení", r"Paralysis|Paralyz", r"[Oo]chromení"),
    ("combat", "Defense", "obrana", r"\bDefense\b", r"\b[Oo]bran"),
    ("combat", "Quick Combat", "Rychlý souboj", r"Quick Combat", r"[Rr]ychl\w+ souboj"),
    ("combat", "End of combat", "Konec souboje", r"End of Combat|END OF COMBAT", r"[Kk]on\w+ souboje|KONEC SOUBOJE"),
    ("combat", "Surrender", "vzdát se", r"\b[Ss]urrender", r"vzdát|vzdá"),
    ("combat", "Retreat", "ústup", r"\b[Rr]etreat", r"ústup"),
    ("combat", "Besiege (a Town or Settlement)", "obléhat", r"besiege", r"obléh"),
    ("combat", "Initiative", "iniciativa", r"\bInitiative\b", r"[Ii]niciativ"),
    # --- core faction unit names (tier table, p28 in both books) -----------------
    ("unit-name", "Halberdiers", "halapartníci", r"Halberdiers", r"halapartní"),
    ("unit-name", "Marksmen", "elitní střelci", r"Marksmen", r"elitní střel"),
    ("unit-name", "Griffins", "gryfové", r"Griffins", r"gryf"),
    ("unit-name", "Crusaders", "křižáci", r"Crusaders", r"křižá"),
    ("unit-name", "Zealots", "fanatici", r"Zealots", r"fanati"),
    ("unit-name", "Champions", "šampióni", r"Champions", r"šampión"),
    ("unit-name", "Archangels", "archandělé", r"Archangels", r"archanděl"),
    ("unit-name", "Troglodytes", "troglodyti", r"Troglodytes", r"troglodyt"),
    ("unit-name", "Harpies", "harpyje", r"Harpies", r"harpyj"),
    ("unit-name", "Evil Eyes", "zlohledi", r"Evil Eyes", r"zlohled"),
    ("unit-name", "Medusas", "medúzy", r"Medusas", r"medúz"),
    ("unit-name", "Minotaurs", "minotauři", r"Minotaurs", r"minotau"),
    ("unit-name", "Manticores", "mantikory", r"Manticores", r"mantikor"),
    ("unit-name", "Black Dragons", "černí draci", r"Black Dragons", r"čern\w+ dra"),
    ("unit-name", "Skeletons", "kostlivci", r"Skeletons", r"kostliv"),
    ("unit-name", "Zombies", "zombie", r"Zombies", r"zombie"),
    ("unit-name", "Wraiths", "přízraky", r"Wraiths", r"přízrak"),
    ("unit-name", "Vampires", "upíři", r"Vampires", r"upíř"),
    ("unit-name", "Liches", "lichové", r"Liches", r"lichov"),
    ("unit-name", "Dread Knights", "děsiví rytíři", r"Dread Knights", r"děsiv\w+ rytíř"),
    ("unit-name", "Ghost Dragons", "přízrační draci", r"Ghost Dragons", r"přízračn\w+ dra"),
]


def first_page(pages, rx):
    r = re.compile(rx, re.I)
    for i, p in enumerate(pages, 1):
        if r.search(p):
            return i
    return None


def main(en_path, cz_path, out_path):
    en = open(en_path, encoding="utf-8").read().split("\f")
    cz = open(cz_path, encoding="utf-8").read().split("\f")
    terms, missing = [], []
    for cat, e, c, erx, crx in T:
        ep = first_page(en, erx)
        cp = first_page(cz, crx)
        ok = ep is not None and cp is not None
        if not ok:
            missing.append((e, c, ep, cp))
        terms.append({
            "id": re.sub(r"[^a-z0-9]+", "-", e.lower()).strip("-"),
            "category": cat,
            "en": e,
            "cs": c,
            "en_first_page": ep,
            "cs_first_page": cp,
            "verified_in_both_texts": ok,
        })
    doc = {
        "_meta": {
            "title": "Czech-English glossary of game terms",
            "status": "directly extracted (terms as printed by the publisher); pairing of the Czech and English term done by us",
            "en_source": {"doc_id": "rulebook", "file": "homm-rulebook_EN.pdf"},
            "cs_source": {"doc_id": "rulebook-cz", "file": "HoMM-Rulebook_CZ.pdf",
                          "url": "https://archon-studio.com/files/manuals/homm/HoMM-Rulebook_CZ.pdf"},
            "method": "Each English term was located in the English rulebook text layer and each Czech term in the Czech rulebook text layer (regex stems tolerate inflection). The page is the first page on which the term occurs; the two books share pagination (40 pages each).",
            "limits": [
                "Only the Czech RULEBOOK was read. The other 14 Czech companion PDFs (mission books, Battlefield rulebook, Tournament book, designer's commentary) were not read, so expansion terms (Tower, Rampart, Fortress, Inferno, Stronghold, Conflux, Cove, war machines, ships, elemental fields, ...) have NO verified Czech form here - gap.",
                "Czech forms are given in the nominative as far as the rulebook prints them; a few are normalised from an inflected occurrence (e.g. 'k objevení').",
                "Card names (spells, artifacts, abilities) are not covered.",
            ],
            "count": len(terms),
            "not_verified": [m[0] for m in missing],
        },
        "terms": terms,
    }
    json.dump(doc, open(out_path, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
    print(len(terms), "terms;", len(missing), "not verified")
    for m in missing:
        print("  MISSING", m)


if __name__ == "__main__":
    main(*sys.argv[1:4])
