## 7. Limits of this review

What could not be checked, and what follows for the app. Nothing below was filled in by guessing.

| # | Limit | Consequence | How to close it |
|---:|---|---|---|
| 1 | **Card texts** (Spell, Artifact, Ability, Specialty, Statistic, Astrologers Proclaim, Event, War Machine, AI and Adventure cards) are shown in the content guides only as small pictures. We have names and counts (`data/components.json`), not the effects. | Rulings that depend on a card's wording (25 Astrologers Answer entries) are recorded as the booklet gives them. The app can list cards and cite rulings, but cannot show card effects. | Read the physical cards; the texts would then be summarised in our own words. |
| 2 | **Unit ability symbols** were not recorded when the unit cards were transcribed (`data/units.json` has a short ability summary where legible, no symbol). The **Pack side** of the double-sided faction Unit cards is not pictured in any official PDF (the guides show one side), so its values are missing for all 71 cards. | The scope of R-02 cannot be listed unit by unit; the unit reference shows the Few side only. | Check the physical unit cards for the Attack Action symbol; photograph or type in the Pack sides. |
| 3 | **Town-board building effects** are not legible in the guide pictures; names and costs are (`data/town-buildings.json`), some names only partly. | The town reference in the app shows costs, not effects. | Read the ten Town Boards. |
| 4 | **Player's Aid sheets** are shown only at about 150 x 210 pixels (D-22). | The printed reference behind "no income in round 1" (R-05) is unverified. | Photo of both sides of one sheet. |
| 5 | **Czech companion PDFs**: only the Czech Rulebook was opened (R-40). | No statement about translation differences in the other 14 files. | A later Czech/English comparison. |
| 6 | **Scenario map layouts** were recorded as tile lists, counts and notes, not as exact geometry. | The app describes a layout in words and links to the page; it cannot draw it. | Hand-made layout diagrams per scenario (own drawings). |
| 7 | **Publisher URLs** were checked by an automated HEAD request on 2026-12-30 (44 URLs, all answered 200). The downloads landing page refused the automated client (403) and was not read. | A file added or replaced on the landing page since the skill's registry date would not be noticed. | Open the landing page in a browser before release. |
| 8 | **Five files in the skill's local archive are not byte-identical to the registry hashes** (S-12). We reviewed the local files. | If the published files differ in content, a finding for those five guides could be out of date. | Re-download and compare. |
| 9 | **Community sources** (rules rewrite, wiki, forum threads) were not reviewed; they are not official. | None for this review. | - |
| 10 | **Physical components** were not seen at all; everything about Pavel's boxes comes from the skill's records and the inventory document. | Box locations carry a confidence label (`BOX-MAPPING.md`). | The photo list in `BOX-MAPPING.md` section 9. |

## 8. Questions only Pavel (or the boxes) can answer

Ordered by how much they help the app.

| # | Question | Finding | Why it matters |
|---:|---|---|---|
| 1 | Which dice are yellow and which are grey in the box - the ones with resource faces or the ones with treasure faces? | D-16, S-04 | the first game is taught from the booklet that draws them the other way round |
| 2 | Do the Inferno Far tiles carry F16-F18, the Conflux Starting tile S8, the Cove Near tile N22? Are the backs of #F11-#F13 Far backs? | D-01, D-02, D-04, D-05 | tile pulls in every setup that uses them |
| 3 | What is the top card of the Gold Neutral deck in Box 1 - is it really "Behemoths"? | S-05 | either a misreading or Box 2 neutral cards are already mixed in |
| 4 | Both sides of the two Conflux and two Cove Hero cards, and of the Stronghold Battle Mage card. | S-06 | the Hero list of Box 2 |
| 5 | Is Naval Battles owned? If yes: one neoprene Combat board or two? | R-32, D-10 | decides whether its three scenarios are shown as playable |
| 6 | A photo of both sides of a Player's Aid sheet. | D-22, R-05 | verifies the round-1 income reference |
| 7 | Inferno miniatures: 9 or 10? Additional Content miniatures: 67 or 69? | D-08, D-07 | inventory counts |
| 8 | Box 2: number of token sheets and tokens, the ten unit leaflets, the "20 Plastic Markers". | D-12 | inventory counts; 322 printed against 304 in the guides |
| 9 | Colour of the Paralyze/Defense plastic tokens (the audit says yellow, the guide says black). | D-15, S-11 | the app's token legend |
| 10 | Which units show "ignore Retaliation" with the Attack Action symbol? | R-02 | scope of the one FAQ answer that contradicts the tutorial |
| 11 | Table preferences for the open rules: R-03 (defeat by Neutral Units), R-18 (Population token and Secondary Hero), R-19 (card timing), R-24 (Conflux summons), R-34 (Battlefield Expert uses), R-36 (Tournament mulligan). | as listed | the app stores a "table ruling" per open point; defaults are proposed in each finding |
