#!/usr/bin/env python3
"""Re-word a few extracted strings that followed the official sentence too closely.

Found with a copied-text scan (shared word runs against the official texts). Each patch names the file, the JSON
path, a fragment that must be present (safety check) and the replacement. 'sub' patches replace only the fragment.
Idempotent: a patch whose fragment is no longer present is skipped. Usage: patch_paraphrases.py <data-dir>
"""
import json, os, sys

data_dir = sys.argv[1]
P = [
 ('faq-astrologers-answer.json', 'entries/49/core_rulebook_ref/note', 'full', "Paralysis: 'If it is attacked or takes any damage before that time, remove",
  "Paralysis (p30): the Rulebook takes the token off as soon as the unit 'is attacked or takes any damage' before its next activation, and lets the unit retaliate if it has not yet done so in this Combat round. So in the Rulebook being attacked is enough to remove the token - no damage is needed - and the retaliation carries no damage condition. The booklet requires at least 1 damage both for removing the token and for retaliating, so an attack that deals 0 damage is treated differently. The adjacency condition matches the general Retaliation rule (p30, p31 step 6)."),
 ('faq-astrologers-answer.json', 'entries/68/core_rulebook_ref/note', 'full', "General Card Rules 4d and 5: Ongoing effects last until they are used up or until the player",
  "General Card Rules 4d and 5: an Ongoing effect lasts until it is used up or its owner's next turn begins, and the card is discarded once the effect is used or has expired (p30: in Combat the effect ends with the Combat or when used up). Where to keep the card meanwhile is not stated."),
 ('faq-astrologers-answer.json', 'entries/53/core_rulebook_ref/note', 'sub', "It can attack and move up to 1 space but may not attack after moving (also p31 step 2).",
  "It moves at most 1 space, and if it attacks it must do so before moving (also p31 step 2)."),
 ('scenarios/mb-sg.json', 'map_locations/6/effect', 'full', "You may pay 3 Gold to Remove 1 Statistic card from your hand or discard pile and replace",
  "For 3 Gold you may swap one Statistic card for any other Statistic card: Remove the old one from your hand or your discard pile and take the new one. Up to two swaps per visit."),
 ('scenarios/mb-sg.json', 'rules_sections/7/key_points/6', 'full', "Library of Enlightenment (Revisitable): you may pay 3 Gold to Remove 1 Statistic card",
  "Library of Enlightenment (Revisitable): for 3 Gold, Remove one Statistic card (from hand or discard pile) and take any other Statistic card in its place; up to twice per visit."),
 ('scenarios/mb-sg.json', 'map_locations/7/effect', 'full', "You may immediately Reinforce one of your Bronze or Silver units; the Reinforcement cost is reduced by 3 Gold",
  "You may immediately Reinforce one Bronze or Silver unit of yours, paying 3 Gold less than its Reinforcement cost (never less than 0)."),
 ('scenarios/mb-sg.json', 'map_locations/5/effect', 'full', "You may pay 7 Gold on this field to gain a Secondary Hero and to choose one enemy player",
  "For 7 Gold paid on this field you gain a Secondary Hero; you also pick one enemy player, who must discard 1 card at random from hand."),
 ('scenarios/mb-sg.json', 'scenarios/8/victory_conditions/0', 'full', "Capture all Settlements on the map and then win the fight at the Pandora's Box.",
  "Take every Settlement on the map, then win the fight at the Pandora's Box."),
 ('scenarios/mb-sg.json', 'scenarios/9/victory_conditions/0', 'full', "Visit all 3 Obelisks and then defeat the army in the Dragon Utopia.",
  "Visit the three Obelisks, then beat the army in the Dragon Utopia."),
 ('scenarios/mb-sg.json', 'scenarios/5/victory_conditions/0', 'full', "Defeat all Enemy Heroes and win the Combat in the Dragon Utopia.",
  "Beat every Enemy Hero, and win the Combat in the Dragon Utopia."),
 ('scenarios/mb-sg.json', 'scenarios/8/timed_events/7/effect', 'sub', "After this combat the difficulty level of every Combat encounter on the map rises by one until the end of the scenario",
  "Once this combat is over, every Combat encounter on the map is one difficulty level higher for the rest of the scenario"),
 ('scenarios/mb-sg.json', 'scenarios/7/timed_events/4/effect', 'sub', "After this combat the difficulty level of every Combat encounter on the map rises by one",
  "After it, every Combat encounter on the map is one difficulty level higher"),
 ('scenarios/mb-sg2.json', 'scenarios/6/additional_rules/3/text', 'full', "An Astrologers' Proclaim card that changes the number of available Movement Points or removes Black cubes",
  "Ignore any Astrologers Proclaim card that would change how many Movement Points are available or take Black cubes off the map, and draw a replacement."),
 ('scenarios/mb-sg2.json', 'scenarios/5/timed_events/1/effect', 'sub', "Place a Rampart Scouts model on the Town field of the Castle Starting Map tile.",
  "A Rampart Scouts model goes onto the Town field of the Castle Starting tile."),
 ('scenarios/mb-sg2.json', 'scenarios/5/timed_events/2/effect', 'sub', "Place a Rampart Scouts model on the Town field of the Rampart Starting Map tile.",
  "A Rampart Scouts model goes onto the Town field of the Rampart Starting tile."),
 ('scenarios/mb-sg2.json', 'scenarios/5/timed_events/3/effect', 'sub', "Place a Rampart Scouts model on the Town field of the Castle Starting Map tile.",
  "A Rampart Scouts model goes onto the Town field of the Castle Starting tile."),
 ('scenarios/mb-sg2.json', 'scenarios/6/timed_events/1/effect', 'sub', "Place an Ironfist Vanguard model on the field with 2 Castle faction cubes.",
  "An Ironfist Vanguard model goes onto the field that holds 2 Castle faction cubes."),
 ('scenarios/mb-sg2.json', 'scenarios/6/timed_events/2/effect', 'sub', "Place an Ironfist Vanguard model on the field with 3 Castle faction cubes.",
  "An Ironfist Vanguard model goes onto the field that holds 3 Castle faction cubes."),
 ('scenarios/mb-sg2.json', 'scenarios/6/timed_events/3/effect', 'sub', "Place an Ironfist Vanguard model on the field with 2 Castle faction cubes.",
  "An Ironfist Vanguard model goes onto the field that holds 2 Castle faction cubes."),
 ('scenarios/mb-sg2.json', 'scenarios/6/timed_events/4/effect', 'sub', "Place an Ironfist Vanguard model on the field with 3 Castle faction cubes.",
  "An Ironfist Vanguard model goes onto the field that holds 3 Castle faction cubes."),
 ('scenarios/mb-sg2.json', 'scenarios/6/starting_bonus_or_difficulty', 'sub', "(c) add a Few Evil Eyes, a Few Medusas and a Few Minotaurs to your army",
  "(c) your army gains a Few Evil Eyes, a Few Medusas and a Few Minotaurs"),
 ('scenarios/mb-sg2.json', 'tables/4/data/1/bonus_choose_one/2', 'full', "add a Few Evil Eyes, a Few Medusas and a Few Minotaurs to the army",
  "the army gains a Few Evil Eyes, a Few Medusas and a Few Minotaurs"),
 ('scenarios/mb-sg2.json', 'scenarios/6/victory_conditions/0', 'sub', "Flag every Obelisk on the map and then capture the Castle Town",
  "Flag all Obelisks on the map, then take the Castle Town"),
 ('scenarios/mb-sg2.json', 'scenarios/6/additional_rules/5/text', 'sub', "Enemy Heroes ignore the AI Movement rules but still have 3 MP; they go straight",
  "The AI Movement rules do not apply to Enemy Heroes, who keep their 3 MP and go straight"),
 ('scenarios/mb-sg2.json', 'rules_sections/22/key_points/5', 'full', "You may Recruit and Reinforce as many units as you can afford.",
  "Recruiting and Reinforcing are limited only by what you can pay."),
 ('scenarios/mb-sg2.json', 'rules_sections/23/key_points/3', 'sub', "Shuffle the Artifact, Ability and Spell decks separately. Each player draws the top 2 cards of each of the three decks (6 cards)",
  "Shuffle each of the three decks (Artifact, Ability, Spell) on its own. Every player takes the top 2 cards from each deck (6 cards)"),
 ('scenarios/mb-inferno.json', 'rules_sections/2/key_points/2', 'full', "Empowered cards can also come from other sources, such as new Artifact, Ability and Astrologers Proclaim cards.",
  "Other sources can supply Empowered cards as well - for example new Artifact, Ability and Astrologers Proclaim cards."),
 ('scenarios/mb-core.json', 'scenarios/2/additional_rules/7/text', 'full', "The Grail field may be visited only by a player who has already visited at least 2 different Obelisks, or by anyone once",
  "Only a player who has visited at least 2 different Obelisks may enter the Grail field - until some Hero has taken the Grail token for the first time; from then on anyone may."),
 ('scenarios/mb-cove.json', 'scenarios/1/round_limit_rule', 'full', "If neither player has met the victory condition by the end of the 11th round, the game ends in a draw.",
  "The game is a draw if no player has fulfilled the victory condition when round 11 ends."),
 ('faq-astrologers-answer.json', 'entries/49/see_also/0/note', 'sub', "and if that damage came from an attack the unit can retaliate normally, provided it is adjacent to the attacker.",
  "and when the damage was dealt by an attack, the unit may retaliate as usual if it stands next to the attacker."),
 ('rules-core.json', 'locations/9/text', 'full', "Either Remove an Ability card from your hand, or look at the top Ability card and take it or discard it.",
  "Choose one: Remove an Ability card from your hand, or check the Ability deck's top card and either take it into your hand or discard it."),
]
cache = {}
indent = {}
done = skipped = 0


def load(f):
    raw = open(f, encoding='utf-8').read()
    d = json.loads(raw)
    # keep each file's own formatting: find the indent that reproduces the file exactly
    for ind in (1, 2, 4, None):
        out = json.dumps(d, ensure_ascii=False, indent=ind)
        if out == raw or out + '\n' == raw:
            indent[f] = (ind, raw.endswith('\n'))
            break
    else:
        raise SystemExit('cannot reproduce formatting of ' + f)
    return d


for fname, path, mode, frag, new in P:
    f = os.path.join(data_dir, fname)
    if f not in cache:
        cache[f] = load(f)
    d = cache[f]
    keys = path.split('/')
    o = d
    for k in keys[:-1]:
        o = o[int(k)] if isinstance(o, list) else o[k]
    last = int(keys[-1]) if isinstance(o, list) else keys[-1]
    cur = o[last]
    if frag not in cur:
        skipped += 1
        continue
    o[last] = new if mode == 'full' else cur.replace(frag, new)
    done += 1
for f, d in cache.items():
    ind, nl = indent[f]
    with open(f, 'w', encoding='utf-8') as fh:
        fh.write(json.dumps(d, ensure_ascii=False, indent=ind))
        if nl:
            fh.write('\n')
print('patched %d strings, skipped %d (already patched or changed)' % (done, skipped))
