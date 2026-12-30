#!/usr/bin/env python3
"""Derive two convenience data files from the extracted data (no new reading of sources):

  data/map-tiles.json       one record per large map tile (107), from components.json
  data/scenario-index.json  one flat record per playable scenario / mode, with product requirements

Usage: build_indexes.py <data-dir> [<review-rules-part.md>]
"""
import json, os, re, sys, collections

data_dir = sys.argv[1]
rules_part = sys.argv[2] if len(sys.argv) > 2 else None

def load(name):
    return json.load(open(os.path.join(data_dir, name), encoding='utf-8'))

def dump(name, obj):
    with open(os.path.join(data_dir, name), 'w', encoding='utf-8') as f:
        json.dump(obj, f, ensure_ascii=False, indent=1)
        f.write('\n')

comp = load('components.json')
CG = {'naval-battles': 'cg-naval'}
KIND = [
    (r'Starting', 'starting', 'I'), (r'Sea Center', 'sea-center', 'sea'), (r'Sea Near', 'sea-near', 'sea'),
    (r'Subterr\w+ Center', 'subterranean-center', 'subterranean'), (r'Subterr\w+ Near', 'subterranean-near', 'subterranean'),
    (r'Far', 'far', 'II-III'), (r'Near', 'near', 'IV-V'), (r'Center', 'center', 'VI-VII'),
]
tiles = []
for p in comp['products']:
    for s in p['sections']:
        if s['category'] != 'map_tile':
            continue
        for it in s['items']:
            if it.get('kind') != 'item' or not it.get('tile_id'):
                continue
            kind, back = None, None
            for rx, k, b in KIND:
                if re.search(rx, it['back_group']):
                    kind, back = k, b
                    break
            label = re.sub(r'\s*\(.*$', '', it['name']).strip()
            group = re.sub(r'\s+Tile$', '', label)
            group = re.sub(r'\s+(Starting|Near|Far|Center)$', '', group)
            notes = []
            if it.get('tile_id_as_printed') and it['tile_id_as_printed'] != it['tile_id']:
                notes.append("caption prints %s; the tile picture shows %s" % (it['tile_id_as_printed'], it['tile_id']))
            if p['id'] == 'cove' and label.startswith('Elemental Near'):
                notes.append("captioned 'Elemental Near Fire'; the picture shows an ordinary Cove Near tile")
                group = 'Cove'
            if re.search(r'Near', it['name']) and kind == 'far':
                notes.append("captioned 'Near'; back picture and ID say Far")
            if 'Subterrain' in it['name']:
                notes.append("captioned 'Subterrain'")
                group = group.replace('Subterrain', 'Subterranean')
            element = None
            m = re.match(r'Elemental Near (Fire|Water|Air|Earth)', label)
            if m and p['id'] == 'conflux':
                element = m.group(1).lower()
                group = 'Conflux (Elemental)'
            if group in ('Sea', 'Subterranean', 'Center', 'Sea Near', 'Sea Center', 'Subterranean Near', 'Subterranean Center', ''):
                group = None
            tiles.append({
                'id': it['tile_id'],
                'product': p['id'],
                'pavel_box': p.get('pavel_box'),
                'kind': kind,
                'back': back,
                'faction_or_group_as_captioned': group,
                'element': element,
                'caption': it['name'],
                'id_as_captioned': it.get('tile_id_as_printed'),
                'caption_note': '; '.join(notes) or None,
                'source': {'doc': CG.get(p['id'], 'cg-' + p['id']), 'page': it['pdf_page']},
            })
ids = [t['id'] for t in tiles]
assert len(ids) == len(set(ids)), 'duplicate tile ids'
dump('map-tiles.json', {
    '_about': {
        'what': 'Registry of the large map tiles by the ID printed on the tile face. Scenario setups refer to these IDs.',
        'status': "directly extracted from the content-guide captions (via components.json); 'kind', 'back', 'faction_or_group_as_captioned' and 'element' are normalised by us from the caption text and the REVERSE pictures; where a caption and the tile picture disagree the picture wins and 'caption_note' says so (REVIEW.md D-01, D-02, D-04, D-05).",
        'back_values': {'I': 'Starting', 'II-III': 'Far', 'IV-V': 'Near', 'VI-VII': 'Center', 'sea': 'own Sea back', 'subterranean': 'own Subterranean back'},
        'hash_prefix': "IDs beginning with '#' belong to the two Stretch Goals sets and are a separate series ('#F11' is not 'F11').",
        'not_included': 'what is printed on each tile (locations per field): not legible / not transcribed - gap. Naval Battles Creature Bank location tiles are small tiles without IDs and are listed in components.json only.',
        'count': len(tiles),
        'generated_by': 'tools/build_indexes.py',
    },
    'tiles': tiles,
})
reg = {t['id']: t['product'] for t in tiles}

# ---------------------------------------------------------------- scenario index
BOOKS = [('mb-core', 'core'), ('mb-sg', 'tower-sg'), ('mb-rampart', 'rampart'), ('mb-fortress', 'fortress'),
         ('mb-inferno', 'inferno'), ('mb-stronghold', 'stronghold'), ('mb-conflux', 'conflux'), ('mb-cove', 'cove'),
         ('mb-sg2', 'sg-regular'), ('mb-naval', 'naval-battles')]
PAVEL_OWNED = ['core', 'tower-sg', 'rampart', 'fortress', 'inferno', 'battlefield', 'stronghold', 'conflux', 'cove', 'sg-regular', 'sg-crystal']
# Requirements that a book states in words (REVIEW.md S-13). Hand-entered; each line has its page.
STATED = {
    'mb-sg/rust-dragons': [{'product': 'fortress', 'strength': 'required', 'page': 30, 'note': 'the scenario says it is playable with the Fortress expansion and is to be skipped without it'}],
    'mb-sg/faerie-dragons': [{'product': 'rampart', 'strength': 'required', 'page': 33, 'note': 'the scenario says it is playable with the Rampart expansion and is to be skipped without it'}],
    'mb-sg2/a-devilish-plan': [{'product': 'rampart', 'strength': 'required', 'page': 25, 'note': 'printed: playable with the Rampart and Inferno Expansions'},
                               {'product': 'inferno', 'strength': 'required', 'page': 25, 'note': 'printed: playable with the Rampart and Inferno Expansions'}],
    'mb-sg2/strike-the-iron-while-its-cold': [{'product': 'rampart', 'strength': 'required', 'page': 31, 'note': 'printed: playable with the Rampart and Inferno Expansions'},
                                              {'product': 'inferno', 'strength': 'required', 'page': 31, 'note': 'printed: playable with the Rampart and Inferno Expansions'}],
    'mb-sg2/keepers-of-sorrows': [{'product': 'conflux', 'strength': 'required', 'page': 36, 'note': 'printed: playable with the Conflux and Inferno Expansions'},
                                  {'product': 'inferno', 'strength': 'required', 'page': 36, 'note': 'printed: playable with the Conflux and Inferno Expansions'}],
    'mb-conflux/master-of-the-elements': [{'product': 'tower-sg', 'strength': 'optional', 'page': 42, 'note': 'one option of a timed event requires the Tower Expansion'}],
    'mb-stronghold/gathering-the-legion': [{'product': 'rampart', 'strength': 'optional', 'page': 23, 'note': 'Legion artifact cards "if you have them"; two of the five are in the Rampart and Fortress boxes'},
                                           {'product': 'fortress', 'strength': 'optional', 'page': 23, 'note': 'Legion artifact cards "if you have them"; two of the five are in the Rampart and Fortress boxes'}],
    'mb-naval/barbarian-breakout': [{'product': 'stronghold', 'strength': 'optional', 'page': 11, 'note': 'Stronghold is recommended for the Enemy Town; any unused faction may be used instead'}],
}
# R-38 lines of REVIEW.md -> scenario ids (parsed from the review part so that the two stay in step)
r38 = collections.defaultdict(list)
if rules_part and os.path.exists(rules_part):
    txt = open(rules_part, encoding='utf-8').read()
    m = re.search(r'#### R-38 .*?\n(.*?)\n#### R-39', txt, flags=re.S)
    rows = re.findall(r'^\| `(mb-[a-z0-9]+)` ([^|]+) \| ([^|]+) \| ([^|]+) \| ([^|]+) \|$', m.group(1), flags=re.M) if m else []
    for book, titles, pages, what, sugg in rows:
        for t in [x.strip() for x in titles.split(' / ')]:
            r38[(book, t.lower())].append({'finding': 'R-38', 'pages': pages.strip(), 'what': what.strip(), 'suggestion': sugg.strip()})

def norm_len(v):
    if isinstance(v, (int, float)) or v is None:
        return v
    return v

entries = []
unmatched = set(r38.keys())
for bid, own in BOOKS:
    b = load(os.path.join('scenarios', bid + '.json'))
    for n, s in enumerate(b['scenarios'], 1):
        tiles_named = []
        generic = []
        for t in ((s.get('map') or {}).get('tiles') or []):
            if t.get('ids'):
                tiles_named.extend(t['ids'])
            else:
                generic.append({'type': t.get('type'), 'count': t.get('count')})
        tiles_named = list(collections.OrderedDict.fromkeys(tiles_named))
        from_tiles = sorted({reg[i] for i in tiles_named if i in reg})
        # tile IDs that appear only in the notes of the tile list (random pools: 'chosen from F1-F9')
        blob = json.dumps([t.get('note') for t in ((s.get('map') or {}).get('tiles') or [])], ensure_ascii=False)
        pool = set(re.findall(r'(?<![A-Za-z0-9#])(#?[SFNCUW]\d{1,2})(?![0-9])', blob))
        for h, l, a_, z_ in re.findall(r'(#?)([SFNCUW])(\d{1,2})\s*[-–]\s*#?(?:[SFNCUW])?(\d{1,2})', blob):
            for k in range(int(a_), int(z_) + 1):
                pool.add('%s%s%d' % (h, l, k))
        pool = sorted((x for x in pool if x in reg and x not in tiles_named), key=lambda x: (x.startswith('#'), x[x.startswith('#'):][0], int(re.sub(r'\D', '', x))))
        from_pool = sorted({reg[i] for i in pool})
        stated = STATED.get(s['id'], [])
        required = set(['core', own]) | set(from_tiles) | {x['product'] for x in stated if x['strength'] == 'required'}
        optional = {x['product'] for x in stated if x['strength'] == 'optional'} - required
        missing = sorted(p for p in required if p not in PAVEL_OWNED)
        key = (bid, s['title'].lower().replace('’', "'"))
        slips = []
        for k in list(r38.keys()):
            if k[0] == bid and k[1].replace('’', "'") == key[1]:
                slips.extend(r38[k]); unmatched.discard(k)
        pg = s.get('pdf_pages') or []
        camp = s.get('campaign')
        entries.append({
            'id': s['id'],
            'kind': 'mission-book-scenario',
            'book': bid,
            'book_product': own,
            'number_in_book': n,
            'title': s['title'],
            'mode': s.get('mode'),
            'campaign': ({'name': camp.get('name'), 'faction': camp.get('faction'), 'index': camp.get('index')} if isinstance(camp, dict) else None),
            'players': {'min': (s.get('players') or {}).get('min'), 'max': (s.get('players') or {}).get('max')},
            'length_rounds': norm_len(s.get('length_rounds')),
            'pages': [pg[0], pg[-1]] if pg else None,
            'products_stated_in_text': stated,
            'requirements_note_from_book': s.get('required_products_as_stated'),
            'tile_ids_named': tiles_named,
            'generic_tile_requirements': generic,
            'products_of_named_tiles': from_tiles,
            'tile_ids_in_pool_notes': pool,
            'products_of_tile_pools': [x for x in from_pool if x not in required],
            'products_required_derived': sorted(required),
            'products_optional': sorted(optional),
            'all_required_products_in_pavels_boxes': (not missing),
            'missing_or_unconfirmed_products': missing,
            'issues_logged': len(s.get('issues') or []),
            'review_refs': slips,
        })

intro = load('rules-intro-scenario.json')['scenario']
entries.append({
    'id': intro['id'], 'kind': 'tutorial', 'book': 'intro-scenario', 'book_product': 'core', 'number_in_book': 1,
    'title': intro['title'], 'mode': 'clash', 'campaign': None,
    'players': {'min': intro['players']['min'], 'max': intro['players']['max']},
    'length_rounds': {'note': 'no last round printed; the deciding Combat is forced at the end of round 8 at the latest (p20)'},
    'pages': [3, 30], 'products_stated_in_text': [{'product': 'core', 'strength': 'required', 'page': 3, 'note': 'Core Game components only'}],
    'requirements_note_from_book': intro['recommended_content']['text'],
    'tile_ids_named': [t for t in ['S1', 'S2', 'F4', 'F5', 'F7', 'F8', 'N1', 'N2']], 'generic_tile_requirements': [],
    'products_of_named_tiles': ['core'], 'tile_ids_in_pool_notes': [], 'products_of_tile_pools': [], 'products_required_derived': ['core'], 'products_optional': [],
    'all_required_products_in_pavels_boxes': True, 'missing_or_unconfirmed_products': [],
    'issues_logged': len(load('rules-intro-scenario.json').get('issues') or []), 'review_refs': [],
})
tb = load('rules-tournament.json')
for n, s in enumerate(tb['scenarios'], 1):
    entries.append({
        'id': s['id'], 'kind': 'tournament-scenario', 'book': 'tournament-book', 'book_product': 'core', 'number_in_book': n,
        'title': s['title'], 'mode': 'tournament (1 vs 1)', 'campaign': None,
        'players': {'min': s['players']['min'], 'max': s['players']['max']},
        'length_rounds': s.get('length_rounds'), 'pages': s.get('pages'),
        'products_stated_in_text': [], 'requirements_note_from_book': None, 'tile_ids_named': [], 'generic_tile_requirements': [],
        'products_of_named_tiles': [], 'tile_ids_in_pool_notes': [], 'products_of_tile_pools': [], 'products_required_derived': ['core'], 'products_optional': [],
        'all_required_products_in_pavels_boxes': True, 'missing_or_unconfirmed_products': [],
        'issues_logged': None, 'review_refs': [{'finding': 'R-36'}, {'finding': 'R-37'}],
    })
bf = load('rules-battlefield.json')
for n, m in enumerate(bf['modes'], 1):
    entries.append({
        'id': 'battlefield/' + m['id'], 'kind': 'battlefield-mode', 'book': 'battlefield-rulebook', 'book_product': 'battlefield', 'number_in_book': n,
        'title': m['name_printed'], 'mode': 'battlefield', 'campaign': None,
        'players': {'min': 2, 'max': 2} if m['id'] != 'bf-regular-games' else {'min': None, 'max': None},
        'length_rounds': {'note': m.get('length')}, 'pages': [m['source']['page'], m['source']['page']],
        'products_stated_in_text': [], 'requirements_note_from_book': None, 'tile_ids_named': [], 'generic_tile_requirements': [],
        'products_of_named_tiles': [], 'tile_ids_in_pool_notes': [], 'products_of_tile_pools': [], 'products_required_derived': ['battlefield', 'core'], 'products_optional': [],
        'all_required_products_in_pavels_boxes': True, 'missing_or_unconfirmed_products': [],
        'issues_logged': None, 'review_refs': [{'finding': 'R-34'}, {'finding': 'R-35'}],
    })

# verify the hand-entered intro tile list against the extracted scenario
imap = json.dumps(intro.get('map'), ensure_ascii=False)
for t in ['S1', 'S2', 'F4', 'F5', 'F7', 'F8', 'N1', 'N2']:
    assert re.search(r'\b%s\b' % t, imap), 'intro tile %s not in extracted map' % t
assert all(k in [e['id'] for e in entries] for k in STATED), 'STATED key without scenario'
dump('scenario-index.json', {
    '_about': {
        'what': 'Flat index of everything that can be chosen in the scenario browser: 61 Mission Book scenarios, the Introduction Scenario, 3 Tournament scenarios and the 7 Battlefield modes. Details live in scenarios/<book>.json, rules-intro-scenario.json, rules-tournament.json and rules-battlefield.json.',
        'status': {
            'title, mode, players, length_rounds, pages': 'directly extracted (copied from the per-book files)',
            'products_stated_in_text': 'directly extracted - hand-entered from the cited page (REVIEW.md S-13)',
            'requirements_note_from_book': "our paraphrase of what the book says about required products (copied from the per-book file); null = the book says nothing",
            'tile_ids_named / products_of_named_tiles': 'tile IDs are extracted; the product of each tile is looked up in map-tiles.json',
            'tile_ids_in_pool_notes / products_of_tile_pools': "tile IDs that the setup names only as a pool for random draws ('2 random Far tiles from ...'); products_of_tile_pools lists the products of such pools that are not already required. A player without one of these products has a smaller pool; no book says what to do then.",
            'products_required_derived': "INFERRED by us: Core Game + the book's own product + products of the named tiles + products the text requires. It is a lower bound: a scenario that only asks for 'a Far tile' or 'another faction' may need more, and no book prints a full requirements line.",
            'all_required_products_in_pavels_boxes': 'inferred from the owner records (Naval Battles is not confirmed as owned)',
            'review_refs': 'links to REVIEW.md findings (R-38 lines are parsed from the review text)',
        },
        'pavel_owned_products': PAVEL_OWNED,
        'count': len(entries),
        'generated_by': 'tools/build_indexes.py',
    },
    'entries': entries,
})
kinds = collections.Counter(e['kind'] for e in entries)
print('map-tiles:', len(tiles), '| scenario-index:', len(entries), dict(kinds))
print('R-38 lines not matched to a scenario:', sorted(unmatched))
print('not fully in boxes:', [e['id'] for e in entries if not e['all_required_products_in_pavels_boxes']])
c = collections.Counter(tuple(e['products_required_derived']) for e in entries if e['kind'] == 'mission-book-scenario')
for k, v in sorted(c.items(), key=lambda x: -x[1]):
    print('  %2d  %s' % (v, ', '.join(k)))
