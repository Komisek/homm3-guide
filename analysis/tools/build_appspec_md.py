#!/usr/bin/env python3
"""Assemble APP-SPEC.md from tools/parts/appspec-*.md and generate the scenario tables / appendices from data.

Usage: build_appspec_md.py <data-dir> <parts-dir> <out-file>
"""
import json, os, re, sys, collections, glob

data_dir, parts_dir, out_file = sys.argv[1:4]
load = lambda n: json.load(open(os.path.join(data_dir, n), encoding='utf-8'))
idx = load('scenario-index.json')['entries']
src = {d['id']: d for d in load('sources.json')['documents']}

BOOKS = ['mb-core', 'mb-sg', 'mb-rampart', 'mb-fortress', 'mb-inferno', 'mb-stronghold', 'mb-conflux', 'mb-cove', 'mb-sg2', 'mb-naval']
SHORT = {'mb-core': 'Core Mission Book', 'mb-sg': 'Stretch Goals Mission Book', 'mb-rampart': 'Rampart Mission Book',
         'mb-fortress': 'Fortress Mission Book', 'mb-inferno': 'Inferno Mission Book', 'mb-stronghold': 'Stronghold Mission Book',
         'mb-conflux': 'Conflux Mission Book', 'mb-cove': 'Cove Mission Book', 'mb-sg2': 'Additional Content Mission Book (SG2)',
         'mb-naval': 'Naval Battles Mission Book'}
BOX = {'core': 'Box 1', 'tower-sg': 'Box 1', 'rampart': 'Box 1', 'fortress': 'Box 1', 'inferno': 'Box 1', 'battlefield': 'Box 1',
       'stronghold': 'Box 2', 'conflux': 'Box 2', 'cove': 'Box 2', 'sg-regular': 'Box 2', 'sg-crystal': 'Box 2', 'naval-battles': 'not confirmed'}

def rounds(v):
    if v is None:
        return 'not printed'
    if isinstance(v, (int, float)):
        return str(v)
    if isinstance(v, dict):
        if 'min' in v and 'max' in v and v['min'] is not None:
            return '%s-%s' % (v['min'], v['max'])
        keys = [k for k in ('easy', 'normal', 'hard', 'impossible') if k in v and v[k] is not None]
        if keys:
            return ' / '.join('%s %s' % (k, v[k]) for k in keys)
        return 'see page'
    return str(v)

def rng(vals):
    nums = []
    for v in vals:
        if isinstance(v, (int, float)):
            nums.append(v)
        elif isinstance(v, dict):
            for k in ('min', 'max', 'easy', 'normal', 'hard', 'impossible'):
                if isinstance(v.get(k), (int, float)):
                    nums.append(v[k])
    return ('%d-%d' % (min(nums), max(nums))) if nums and min(nums) != max(nums) else (str(nums[0]) if nums else '-')

def players(p):
    if p['min'] is None:
        return 'as scenario'
    return str(p['min']) if p['min'] == p['max'] else '%s-%s' % (p['min'], p['max'])

def book_table():
    L = ['| Book (doc id) | Product | Pavel\'s box | Scenarios | Modes | Players | Rounds | Pages of the book |',
         '|---|---|---|---:|---|---|---|---:|']
    tot = 0
    for b in BOOKS:
        es = [e for e in idx if e['book'] == b]
        modes = collections.Counter(e['mode'] for e in es)
        order = ['clash', 'cooperative', 'alliance', 'campaign', 'solo']
        mtxt = ', '.join('%d %s' % (modes[m], m) for m in order if modes.get(m))
        pl = sorted({x for e in es for x in (e['players']['min'], e['players']['max'])})
        prod = es[0]['book_product']
        L.append('| %s (`%s`) | `%s` | %s | %d | %s | %s | %s | %s |' % (
            SHORT[b], b, prod, BOX[prod], len(es), mtxt, '%s-%s' % (pl[0], pl[-1]) if len(pl) > 1 else pl[0],
            rng([e['length_rounds'] for e in es]), src[b]['pages']))
        tot += len(es)
    L.append('| **Total** | | | **%d** | | | | |' % tot)
    L.append('')
    L.append('Also: Introduction Scenario (`intro-scenario`, 2 players, tutorial, Core components only; booklet kept in Box 2), Tournament Book (`tournament-book`, 3 scenarios for 2 players: 8, 11 and 14 rounds), Battlefield Rulebook (`battlefield-rulebook`, 7 modes for 2 players).')
    return '\n'.join(L)

def campaign_table():
    camp = collections.OrderedDict()
    for e in idx:
        if e.get('campaign'):
            camp.setdefault((e['book'], e['campaign']['name'], e['campaign']['faction']), []).append(e)
    L = ['| Campaign (as printed) | Faction | Book | Scenarios, in order | Other products the scenarios name |', '|---|---|---|---|---|']
    for (b, name, fac), es in camp.items():
        es = sorted(es, key=lambda e: (e['campaign'].get('index') or 0))
        extra = sorted({p for e in es for p in e['products_required_derived'] if p not in ('core', e['book_product'])})
        pools = sorted({p for e in es for p in e['products_of_tile_pools']} - set(extra))
        opt = sorted({p for e in es for p in e['products_optional']} - set(extra) - set(pools))
        t = []
        if extra: t.append('required: ' + ', '.join('`%s`' % x for x in extra))
        if pools: t.append('tile pools: ' + ', '.join('`%s`' % x for x in pools))
        if opt: t.append('optional: ' + ', '.join('`%s`' % x for x in opt))
        L.append('| %s | %s | `%s` | %s | %s |' % (name.replace('–', '-'), fac, b, '; '.join('%d. %s' % (i + 1, e['title']) for i, e in enumerate(es)), '; '.join(t) or '-'))
    return '\n'.join(L)

def appendix_a():
    L = ['## Appendix A - Scenario list', '',
         'Generated from `data/scenario-index.json`. "Rounds" as printed (ranges and per-difficulty values where the book gives them). "Needs (derived)" is our inference: Core + the book\'s own product + the products of tile IDs named in the setup + products the text requires; it is a lower bound (section 9.2). "Pools / optional" lists products that only widen a random tile pool or are named as optional. "Logged points" = entries in the scenario\'s issue list; "R-38" marks a scenario with a known slip in its own text.', '']
    for b in BOOKS:
        es = [e for e in idx if e['book'] == b]
        L.append('### %s (`%s`)' % (SHORT[b], b))
        L.append('')
        L.append('| # | Scenario | Mode | Players | Rounds | Pages | Needs (derived) | Pools / optional | Stated in the book | Logged points |')
        L.append('|---:|---|---|---|---|---|---|---|---|---:|')
        for e in es:
            mode = e['mode'] + (' (%s %s/%s)' % (e['campaign']['faction'], e['campaign']['index'], len([x for x in es if x.get('campaign') and x['campaign']['name'] == e['campaign']['name']])) if e.get('campaign') and e['campaign'].get('index') else '')
            needs = ', '.join('`%s`' % p for p in e['products_required_derived'])
            po = []
            if e['products_of_tile_pools']: po.append('pools: ' + ', '.join('`%s`' % p for p in e['products_of_tile_pools']))
            if e['products_optional']: po.append('optional: ' + ', '.join('`%s`' % p for p in e['products_optional']))
            stated = '; '.join(sorted({'%s %s (p%s)' % (x['product'], x['strength'], x['page']) for x in e['products_stated_in_text']})) or '-'
            pts = str(e['issues_logged']) + (' + R-38' if e['review_refs'] else '')
            L.append('| %d | %s | %s | %s | %s | p%s-%s | %s | %s | %s | %s |' % (
                e['number_in_book'], e['title'], mode, players(e['players']), rounds(e['length_rounds']),
                e['pages'][0], e['pages'][1], needs, '; '.join(po) or '-', stated, pts))
        L.append('')
    L.append('### Other entries of the scenario browser')
    L.append('')
    L.append('| Entry | Kind | Players | Length | Source | Needs | REVIEW |')
    L.append('|---|---|---|---|---|---|---|')
    for e in idx:
        if e['kind'] == 'mission-book-scenario':
            continue
        ln = e['length_rounds']
        ln = (str(ln) + ' rounds') if isinstance(ln, (int, float)) else (ln.get('note') if isinstance(ln, dict) else '-')
        L.append('| %s | %s | %s | %s | `%s` p%s%s | %s | %s |' % (
            e['title'], e['kind'], players(e['players']), ln, e['book'], e['pages'][0],
            ('-%s' % e['pages'][1]) if e['pages'][1] != e['pages'][0] else '',
            ', '.join('`%s`' % p for p in e['products_required_derived']),
            ', '.join(r['finding'] for r in e['review_refs']) or '-'))
    return '\n'.join(L)

def appendix_b():
    def n(path, fn):
        try:
            return fn(load(path))
        except Exception as ex:
            return '?'
    rows = [
        ('sources.json', n('sources.json', lambda d: '%d documents, %d Czech companions' % (len(d['documents']), sum(1 for x in d['documents'] if x.get('czech_companion')))), 'Sources screen, citation chips, deep links', 'complete for English documents; Czech files not opened'),
        ('rules-core.json', n('rules-core.json', lambda d: '%d setup steps, %d locations, %d optional rules, tables' % (len(d['setup_steps']), len(d['locations']), len(d['optional_rules']))), 'reference groups A-K, wizard backbone, round and turn guide, combat guide, trackers', 'paraphrased overview of the Rulebook; texts to be re-authored in CZ and EN'),
        ('rules-intro-scenario.json', n('rules-intro-scenario.json', lambda d: '%d clarifications, %d setup steps, %d scripted steps' % (len(d['clarifications']), len(d['scenario']['setup_steps']), len(d['scenario']['scripted_round']))), 'tutorial, combat reference, FAQ', 'complete for the booklet'),
        ('faq-astrologers-answer.json', n('faq-astrologers-answer.json', lambda d: '%d entries' % len(d['entries'])), 'FAQ', 'complete; card-dependent rulings not checked against cards'),
        ('rules-battlefield.json', n('rules-battlefield.json', lambda d: '%d modes, %d sections, %d tables' % (len(d['modes']), len(d['sections']), len(d['tables']))), 'Battlefield pages, combat variant', 'complete for the rulebook; board size not printed'),
        ('rules-tournament.json', n('rules-tournament.json', lambda d: '%d scenarios, %d VP rows' % (len(d['scenarios']), len(d['victory_points_table']))), 'Tournament pages, score tracker', 'complete'),
        ('scenarios/*.json', '10 books, 61 scenarios', 'scenario browser, wizard values, campaign progress, module rules (group M), locations', 'complete as text; layouts as descriptions only'),
        ('scenario-index.json', n('scenario-index.json', lambda d: '%d entries' % len(d['entries'])), 'browser list and filters', 'derived; requirements are a lower bound'),
        ('units.json', n('units.json', lambda d: '%d cards' % len(d['units'])), 'unit browser, combat guide, army tracker', 'one side per faction unit; no ability symbols; no Czech'),
        ('heroes.json', n('heroes.json', lambda d: '%d faces on %d cards' % (len(d['heroes']), len(d['cards']))), 'hero browser, wizard', 'complete as pictured; physical pairing unverified'),
        ('town-buildings.json', n('town-buildings.json', lambda d: '%d boards, %d tiles' % (len(d['town_boards']), sum(len(b['building_tiles']) for b in d['town_boards']))), 'towns list, buildings tracker', 'names and costs; income tracks certain for 3 boards, best reading for 4, unreadable for 3; no building effects'),
        ('map-tiles.json', n('map-tiles.json', lambda d: '%d tiles' % len(d['tiles'])), 'wizard tile pulls, tile lookup', 'ids, kinds, products; not the tile contents'),
        ('components.json', n('components.json', lambda d: '%d products, %d sections' % (len(d['products']), sum(len(p['sections']) for p in d['products']))), 'component catalogue, find a component', 'complete for the 12 content guides'),
        ('trays.json', n('trays.json', lambda d: '%d trays, %d cavities' % (len(d['trays']), d['_meta']['cavity_count'])), 'tray diagrams', 'complete for both Trays Guides'),
        ('box-mapping.json', n('box-mapping.json', lambda d: '%d storage units, %d families, %d gaps' % (sum(len(b['storage_units']) for b in d['boxes']), len(d['component_locations']), len(d['gaps']))), 'storage helper, wizard locations, put-away', 'owner records; 16 gaps open'),
        ('glossary.json', n('glossary.json', lambda d: '%d term pairs' % len(d['terms'])), 'glossary, search synonyms, Czech terminology', 'Rulebook terms only'),
    ]
    L = ['## Appendix B - Data files and the features that use them', '',
         'Details, schemas and completeness per file: `data/README.md`.', '',
         '| File in `analysis/data/` | Size | Used by | Completeness |', '|---|---|---|---|']
    for r in rows:
        L.append('| `%s` | %s | %s | %s |' % r)
    return '\n'.join(L)

APPENDIX_C = """## Appendix C - Where each required topic is specified

| Required topic | Section |
|---|---|
| Goals, audience, scope (products), non-goals | 1 |
| Product decisions (public, licences, own wording, no official art, CZ/EN, offline, Android, local builds) | 2, 13, 19 |
| Content structure and navigation (screens) | 3 |
| Step-by-step setup wizard per scenario and expansion, with owned content and box locations | 4; BOX-MAPPING.md sections 6-7 |
| Turn and round flow (guided) | 5 |
| Combat: setup, rounds, resolution; guided flow and reference | 6 |
| Rules reference with full-text search (CZ + EN) and source citations | 7 |
| FAQ and edge cases (edge cases, learned notes, designers' commentary) | 8 |
| Mission and scenario browser (per book: scenarios, players, length, requirements, expansions) | 9; Appendix A |
| Trackers useful at the table - only what the rules support | 10 |
| Box and storage helper, put-away checklist | 11 |
| Settings (language, owned-expansions filter) | 12 |
| About / credits screen and licensing split (LICENSE, NOTICE) | 13 |
| Data model (JSON) with example schemas, localisation, citation fields, extracted vs rewritten | 14 |
| Tech proposal (Kotlin, Jetpack Compose, offline storage) | 15 |
| Content pipeline | 16 |
| Testing | 17 |
| Phased implementation plan | 18 |
| Copyright and attribution | 19 |
| Open decisions | 20 |
| Visuals: own icons and diagrams for board, tiles, cards, combat board, symbols, dice, tracks | COMPONENTS.md section 9 (V1-V19) |
| Official URLs, Czech companions | `data/sources.json`; section 7.5 |
"""

parts = sorted(glob.glob(os.path.join(parts_dir, 'appspec-*.md')))
doc = '\n'.join(open(p, encoding='utf-8').read().rstrip() + '\n' for p in parts)
doc = doc.replace('{{BOOK_TABLE}}', book_table()).replace('{{CAMPAIGN_TABLE}}', campaign_table())
doc = doc.rstrip() + '\n\n' + appendix_a() + '\n\n' + appendix_b() + '\n\n' + APPENDIX_C
left = re.findall(r'\{\{[A-Z_]+\}\}', doc)
if left:
    raise SystemExit('unreplaced placeholders: %s' % left)
open(out_file, 'w', encoding='utf-8').write(doc)
print('APP-SPEC.md %d chars, %d lines; parts: %s' % (len(doc), doc.count('\n'), [os.path.basename(p) for p in parts]))
