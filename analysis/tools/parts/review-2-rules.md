## 3. Part A - Rules: contradictions, errata and clarifications between official sources

Reading aid. "RB" = Core Rulebook, "AA" = Astrologers Answer (the designers' commentary booklet), "IS" = Introduction Scenario (file name "Rulebook Supplement"), "MB" = Mission Book. A page number is always the PDF page, which equals the printed page in every book. Printed copyright years: RB, Core MB, Stretch Goals MB, Battlefield Rulebook, Tournament Book 2022; AA 2023; IS and all second-wave books 2024.

"Skill today" quotes the skill where it says something on the point. Where the skill is silent, the proposed text is a new entry for `skill/references/edge-cases.md` (section "Resolved Cases" when the resolution is clear, "Open Cases" otherwise), written in that file's own record format; only the ruling sentence is given here.

### 3.1 Core rules: Rulebook (2022) against Astrologers Answer (2023) and Introduction Scenario (2024)

#### R-01 Paralysis: when the token comes off and when the unit strikes back

* **Severity:** High. **Kind:** contradiction between official sources. **Basis:** [X] all three texts read and compared.
* **Sources**
  * `rulebook` p30: a paralysed unit skips its next activation and then loses the token. Before that, the token is removed as soon as the unit "is attacked or takes any damage", and the unit then retaliates if it has not yet done so in this Combat round. No damage is required.
  * `astrologers-answer` p7 (also p6): the token is removed only when the unit really takes 1 or more damage (from an attack, a spell, even from its owner). It retaliates only if the damage came from an attack, the attacker is adjacent and the unit still has its retaliation. Damage from a Ranged attack or a spell only removes the token. A unit freed before its activation then activates normally (p7).
  * `intro-scenario` p25: the token is removed when the unit receives at least 1 damage from any source; if an attack caused it, the unit retaliates normally provided it is adjacent to the attacker.
* **Resolution:** use the AA / IS version (1 or more damage needed). Two later official texts agree, and AA answers exactly this question. The Rulebook differs only when an attack deals 0 damage: by RB the token falls and the unit retaliates, by the later texts nothing happens.
* **Skill today:** silent. **Proposed entry:** "Paralysis: remove the token early only when the unit takes 1+ damage from any source. The unit retaliates only if that damage came from an adjacent attacker and it has not retaliated this Combat round. Sources: Astrologers Answer v1.0 p. 7 and p. 6; Introduction Scenario v1.0 p. 25. This narrows Core Rulebook v1.0 p. 30 ('is attacked or takes any damage'). Status: resolved, confidence: clear."

#### R-02 "Ignore Retaliation": first attack only, or every attack

* **Severity:** Medium. **Kind:** contradiction. **Basis:** [X] texts; [I] scope of the conflict.
* **Sources**
  * `rulebook` p27 (repeated on the Player's Aid page p40): an Attack Action ability is resolved when the unit attacks; if the unit attacks more than once, only on the first attack.
  * `intro-scenario` p25: same rule again - Attack Action abilities do not work on a retaliation, and with additional attacks they apply only to the first one. On p13 the neutral Harpies' ignore-retaliation ability is presented as such an ability.
  * `astrologers-answer` p6: asked whether ignoring the Retaliation Attack covers all attacks or only the first one in a round, the designers answer: all attacks.
* **Resolution:** for abilities worded "ignore Retaliation Attack(s)" follow AA - it is the only text that addresses this ability by name. Keep the general first-attack rule for every other Attack Action ability. Show the entry as "official sources disagree", because the newer IS repeats the general rule without mentioning the exception.
* **Limit:** the conflict exists only for abilities printed with the Attack Action symbol. Our transcription of the unit cards (`data/units.json`) did not record the ability symbols, so we cannot list the affected units (gap).
* **Skill today:** silent. **Proposed entry:** "Ignore Retaliation Attack applies to every attack of the unit (Astrologers Answer v1.0 p. 6). Core Rulebook p. 27 and Introduction Scenario p. 25 limit Attack Action abilities to the first attack in general; treat this ability as the stated exception. Status: resolved by FAQ, confidence: interpretation."

#### R-03 All units lost against Neutral Units: where the Hero goes

* **Severity:** High. **Kind:** contradiction between the two later booklets; the Rulebook is silent. **Basis:** [X] texts; [I] recommended reading.
* **Sources**
  * `rulebook` p26: whenever you lose all your units, in Combat or by retreating, replace them with the scenario's starting units. p32: only a Main Hero beaten by another player is moved to a Town or Settlement (and pays 5 gold, gains Negative Morale). Nothing says where the Hero goes after neutrals wipe out the army.
  * `astrologers-answer` p6: beaten by Neutral Units with every unit lost - the Hero is moved to a Town or Settlement the player controls and the player takes the starting units.
  * `intro-scenario` p24: a player who runs out of units while fighting Neutral Units must retreat (a retreat puts the Hero back on the field it came from); if the unit deck ever runs out completely, it is reset to the starting units.
* **Resolution:** no official tie-breaker exists. Recommended default, using both texts as far as they go: (1) all your units on the board are beaten but you still own others - forced retreat to the previous field (IS p24); (2) you own no unit at all any more - Hero to your Town or Settlement, take the starting units (AA p6). Case 2 is where the booklets really differ (IS would also send the Hero only one field back). Inside the Introduction Scenario follow its own text.
* **Skill today:** silent. **Proposed entry (Open Cases):** "Defeat by Neutral Units. AA v1.0 p. 6: all units lost - Hero to own Town/Settlement, take starting units. Introduction Scenario v1.0 p. 24: out of units in the fight - forced retreat; unit deck empty - reset to starting units. Core Rulebook p. 26/p. 32 give no Hero position. Competing interpretations: `faq-literal` (Town/Settlement) and `tutorial-literal` (previous field). Status: open; temporary ruling suggested: faq-literal when no unit is left at all."

#### R-04 Specialty cards gained at levels IV and VI: deck or hand

* **Severity:** Medium. **Kind:** inconsistent wording. **Basis:** [X]; [I] reading of "deck".
* **Sources**
  * `rulebook` p12: level 4 "Add a second Specialty card to your deck", level 6 a third. p13: every gained card goes straight into the hand unless stated otherwise.
  * `astrologers-answer` p3: a gained card goes into the hand; p4: the level IV and VI Specialty cards are added "to your deck".
  * `intro-scenario` p22: the Specialty card gained on a level-up is added to the hand.
* **Resolution:** into the hand. The newest text says so plainly and it agrees with the general rule of RB p13; "deck" on RB p12 and AA p4 is best read as "your deck of Might and Magic" in the wide sense of all your cards.
* **Skill today:** silent. **Proposed entry:** "Level IV/VI Specialty cards go to the hand (Introduction Scenario v1.0 p. 22; general rule Core Rulebook p. 13). The words 'to your deck' on Core Rulebook p. 12 and Astrologers Answer p. 4 do not mean the draw pile. Status: resolved, confidence: interpretation."

#### R-05 Round 1 gives no income; which round is which

* **Severity:** High (every game). **Kind:** rule missing from the Rulebook, added later. **Basis:** [X].
* **Sources**
  * `rulebook` p9: Resource rounds and Astrologers' rounds alternate; at the start of a Resource round everyone gains income, at the start of an Astrologers' round a card is drawn. It does not say what round 1 is and gives no exception.
  * `astrologers-answer` p3: no income in the first round, only the scenario's starting resources. The reference printed under the answer is "Player's Aid".
  * `intro-scenario` p19: round 2 (bottom row of the Round tracker) is an Astrologers' round, round 3 (top row) a Resource round, and so on alternately. On the tracker odd rounds are in the top row, even rounds in the bottom row. The booklet never names the type of round 1; its scripted first round simply has no income step.
* **Resolution:** round 1 sits in the Resource row but pays no income; even rounds are Astrologers' rounds (first card in round 2); income is paid from round 3 on in every odd round. AA wins over the Rulebook's unqualified sentence because it answers the exact question.
* **Unverified:** the separate Player's Aid sheet that AA cites is shown in the Core Content Guide (p34) only as a picture 145 pixels wide - unreadable. The Player's Aid page of the Rulebook (p40) says nothing about round 1.
* **Skill today:** silent on the rule (the tutorial manifest only says "Put a black cube on round 1"). **Proposed entry:** "No income in round 1 (Astrologers Answer v1.0 p. 3). Even rounds are Astrologers' rounds, odd rounds from 3 on are Resource rounds with income (Introduction Scenario v1.0 p. 19; Core Rulebook p. 9). Status: resolved, confidence: clear."

#### R-06 Fire Wall and other "Effect Obstacles" can be entered

* **Severity:** Low. **Kind:** change to a Rulebook rule, stated openly. **Basis:** [X].
* **Sources:** `rulebook` p30 - every card on the Combat board is a combat obstacle that blocks non-flying movement. `astrologers-answer` p6 - the obstacle created by the Fire Wall spell (an "Effect Obstacle") does not stop a unit from entering its space; reason given: card text beats the Rulebook. The term comes from the Battlefield expansion (`battlefield-rulebook` p8, p11), which itself does not say whether Effect tokens can be entered.
* **Resolution:** AA. The card's own text was not available to us (card texts are a gap), so the app should cite AA and tell players to read the card.
* **Skill today:** silent. **Proposed entry:** "Fire Wall's Effect Obstacle may be entered by any unit (Astrologers Answer v1.0 p. 6); it is not a blocking Combat obstacle in the sense of Core Rulebook p. 30. Status: resolved."

#### R-07 Experience for beating an AI Hero

* **Severity:** Medium (solo, cooperative). **Kind:** change. **Basis:** [X].
* **Sources:** `rulebook` p32 (also p11) - defeating an Enemy Hero gives Experience by comparing levels; p33 and `mb-core` p18 call AI opponents Enemy Heroes but give them no level. `astrologers-answer` p10 - everything gained from beating an AI Hero, Experience included, is what the scenario states; if it states nothing, nothing is gained.
* **Resolution:** AA. The Rulebook table cannot even be applied, because AI Heroes have no level.
* **Skill today:** silent. **Proposed entry:** "AI Heroes give Experience and rewards only as printed in the scenario (Astrologers Answer v1.0 p. 10); the level table of Core Rulebook p. 32 is for player Heroes and Neutral Units. Status: resolved."

#### R-08 Solo campaign: no surrender, and a retreat counts as a lost fight

* **Severity:** Medium (campaigns). **Kind:** change limited to the solo campaign. **Basis:** [X].
* **Sources:** `rulebook` p32 - "Retreating from Combat does not count as a defeat"; surrender is possible only against another player. `astrologers-answer` p10 - in the solo campaign there is no surrender (an AI Hero is not an enemy player); retreating from non-Azure Neutral Units stays possible, but for scenario conditions it is a lost fight with an Enemy Army, so a scenario that forbids such a loss also forbids retreating. `mb-stronghold` p14 (campaign rules) states the same: no surrender to AI Heroes.
* **Resolution:** AA for solo campaigns; the Rulebook sentence stays valid elsewhere.
* **Skill today:** silent. **Proposed entry:** "Solo campaign: surrender does not exist; a retreat from Neutral Units counts as a lost fight for scenario win/lose conditions (Astrologers Answer v1.0 p. 10). Outside the solo campaign Core Rulebook p. 32 applies. Status: resolved."

#### R-09 The Combat board: five rows, a centerline, orthogonal movement

* **Severity:** Medium (teaching). **Kind:** clarification; the Rulebook is thin. **Basis:** [X]; board picture [V].
* **Sources**
  * `rulebook` p29 calls the board "4 x 5" and names a Backline and a Frontline for each side; p30 defines "adjacent" as one space away in a cardinal direction, never diagonally. The English text does not say in words that units move orthogonally.
  * `intro-scenario` p12: units are placed on your backline or frontline, never on the centerline; p13: units move only orthogonally.
  * `astrologers-answer` p6: on the Combat board only the four orthogonal neighbours are adjacent; on the Battlefield hex board every space sharing a border is adjacent.
  * Czech Rulebook (`HoMM-Rulebook_CZ.pdf`, movement paragraph): adds the word "ortogonálně" where the English text has none - a clarification, not a different rule.
* **Resolution:** the board has 4 columns and 5 rows: backline, frontline, centerline, frontline, backline. Deployment only on the two own rows; movement and adjacency are orthogonal. No conflict between the texts.
* **Skill today:** the tutorial manifest says units go "in the front or back row, never the middle row" (`setup-manifests.md`, deviations table, p. 12 row) - correct. **Proposed addition to `learned-notes.md`:** "Combat board = 4 columns x 5 rows (backline, frontline, centerline, frontline, backline). Movement and adjacency are orthogonal only (Introduction Scenario p. 12-13; Astrologers Answer p. 6; Core Rulebook p. 29-30)."

#### R-10 Playing cards outside your own turn

* **Severity:** Medium. **Kind:** clarification. **Basis:** [X].
* **Sources:** `rulebook` p10 lets Town actions be used in other players' turns and a Positive Morale token "at any point", but has no general sentence on cards. `astrologers-answer` p3: cards may be played in another player's turn only during a Combat in which your Main Hero takes part (or your Secondary Hero, if a scenario allows cards there). `intro-scenario` p23: cards only on your own turn or in a Combat started against your Hero. `astrologers-answer` p9: Instant cards may also be played on the map, in your turn.
* **Resolution:** as AA / IS; no conflict.
* **Skill today:** silent. **Proposed entry:** "Cards are played on your own turn, or during a Combat involving your Main Hero in another player's turn (Astrologers Answer p. 3; Introduction Scenario p. 23). Town actions may still be taken in other players' turns, not during Combat (Core Rulebook p. 10)."

#### R-11 Entering a field means resolving it; using the same field again costs 1 MP

* **Severity:** Low to Medium. **Kind:** addition. **Basis:** [X].
* **Sources:** `astrologers-answer` p3 - a field you enter must be resolved (Combat first); using the field you already stand on a second time (a renewed field, a Trading Post) costs 1 Movement Point. `intro-scenario` p27 - a Revisitable field is used again by moving back onto it or by paying 1 MP while standing on it; a Visitable field gets its Black cube even when the player declines the effect. `rulebook` p19-25 word many location effects as "you may".
* **Resolution:** you must stop and deal with the field (fight first); optional effects stay optional, but the field still counts as visited. Re-use costs 1 MP.
* **Skill today:** silent. **Proposed entry:** "Re-using the field your Hero stands on costs 1 MP (Astrologers Answer p. 3; Introduction Scenario p. 27). A Visitable field is marked with a Black cube even if its optional effect is declined (Introduction Scenario p. 27)."

#### R-12 Neutral Units: must attack, never defend, cannot be Reinforced

* **Severity:** Low. **Kind:** clarification. **Basis:** [X].
* **Sources:** `rulebook` p30 - an activated Neutral Unit must attack, otherwise it moves as close as it can. `astrologers-answer` p6 - the controlling player may not make it defend or wander; with several targets the controller chooses target and route. `intro-scenario` p23, p25 - the opposing player controls Neutral Units, Ranged ones go to the backline, they must attack and can never defend. `astrologers-answer` p9 and `intro-scenario` p23 - Neutral Unit cards gained through effects (Diplomacy, events) are single-sided and cannot be Reinforced.
* **Who controls them:** `rulebook` p29 - in Clash and Alliance the player who has just ended their turn controls the Neutral Units and must put Ranged ones in the backline "if it is possible"; in solo and co-operative play a fixed placement order by Initiative replaces the choice. `intro-scenario` p12, p23 says "the opposing player" and drops the "if it is possible". With two players both wordings name the same person; with three or more only the Rulebook gives an answer, so the Rulebook wording is the general rule.
* **Resolution:** consistent apart from the wording of the controller; state it once in the combat reference, with the Rulebook's "player who has just ended their turn".
* **Skill today:** silent. **Proposed addition to `learned-notes.md`:** "Neutral Units never take the Defend action and cannot be Reinforced when recruited (Introduction Scenario p. 23, 25; Astrologers Answer p. 6, 9)."

#### R-13 Siege: where Walls, Gate and Arrow Tower go and how they fall

* **Severity:** Medium. **Kind:** rules missing from the Rulebook, supplied later; one difference in the Ranged penalty. **Basis:** [X].
* **Sources**
  * `rulebook` p17: a Citadel adds walls, a gate and an arrow tower to a besieged Town; a defender who is elsewhere may pay 8 gold to defend with the army but without the Hero, so without cards. p30: Walls and Gate are obstacles; an adjacent Ground or Flying unit can destroy them; the defender's units pass through their own Gate. p27: a Ranged unit has an extra -1 Attack against a unit "behind enemy walls or gates". No placement rule, nothing on how the Arrow Tower is beaten.
  * `astrologers-answer` p5: Walls and Gate go on the four shadowed spaces of the centerline; the defender decides which space gets the Gate.
  * `intro-scenario` p25-26: Walls and Gate on the centerline in any order; the Arrow Tower lies outside the board, acts as a Ranged unit, cannot retaliate, can be damaged only by spells or Ranged attacks, is destroyed automatically when all Walls and the Gate are gone and need not be beaten to win. An attack on a Wall or Gate by an adjacent Ground or Flying unit always succeeds, without die, cards or Attack Action abilities. Defenders standing in the same column behind a remaining Wall or Gate take 1 damage less from Ranged attacks, unless either unit has moved to or past the centerline.
* **Resolution:** use the IS description - it is the only complete one. The Ranged modifier is worded as -1 Attack in RB p27 and as -1 damage in IS p26; the result is the same number, and the IS adds the two conditions (same column, nobody at or past the centerline).
* **Skill today:** the pull list names "Arrow Tower ×1; Gate ×1; Walls ×3" (correct, `rulebook` p4) but gives no placement. **Proposed addition to `learned-notes.md`:** "Siege: Walls and Gate on the centerline, defender chooses the Gate space (Astrologers Answer p. 5); Arrow Tower outside the board, hit only by spells or Ranged attacks, falls with the last Wall/Gate (Introduction Scenario p. 25-26)."

#### R-14 Ranged units: pinned units and the combat penalty

* **Severity:** Medium. **Kind:** clarification with one loose wording. **Basis:** [X].
* **Sources:** `rulebook` p27, p31 - a Ranged unit may attack and then move up to 1 space, never attack after moving; with no enemy adjacent it may shoot anything; penalty (roll 2 Attack dice, use the lower) against an adjacent unit or from backline to backline. `intro-scenario` p24 - a Ranged unit that starts next to an enemy and wants to attack must attack an adjacent enemy; the penalty also applies when a Ranged unit retaliates. `astrologers-answer` p7, p11 - a pinned Ranged unit may "either attack an adjacent unit or move"; it stays a Ranged unit for all effects.
* **Resolution:** pinned Ranged unit: attack an adjacent enemy (with penalty) and then, as usual, move up to 1 space - or just move. AA's "either ... or" is read as listing the two possible starts of the activation, not as forbidding the 1-space move after the attack; the stricter "move or attack" rule belongs to the Battlefield board (R-35). Penalty also on retaliation (IS p24).
* **Skill today:** silent. **Proposed entry:** "Ranged unit with an adjacent enemy: it may only target adjacent enemies; combat penalty applies, also when it retaliates (Introduction Scenario p. 24; Core Rulebook p. 27; Astrologers Answer p. 7, 11). Confidence: interpretation for 'attack then move 1'."

#### R-15 Defense and Morale tokens: small refinements

* **Severity:** Low. **Kind:** clarification. **Basis:** [X].
* **Sources:** Defense - `rulebook` p30 (token discarded at the start of the unit's next activation; it cannot defend again in that activation), `intro-scenario` p25 (same, phrased as "cannot take the defense action two turns in a row"; Neutral Units never defend). Morale - `rulebook` p10 (one Positive token at a time; Necropolis ignores Morale effects), `intro-scenario` p21 (a second Positive Morale may be taken after spending the first on the spot; a second Negative Morale makes you discard your hand at the end of your turn; Necropolis can neither gain nor lose Morale).
* **One narrower wording:** the Positive Morale action "Reroll 1 die" (`rulebook` p10, p40) reads "Reroll a die you've just thrown" in `intro-scenario` p21. Neither book says whether a die rolled by an opponent may be rerolled; the app shows the IS wording and marks the opponent's die as not defined.
* **Resolution:** consistent; use the IS wording as the plainer one.
* **Skill today:** silent. No skill change needed beyond the app's reference text.

#### R-16 Quick Combat gives no Experience; Secondary Hero uses the Main Hero's level

* **Severity:** Low. **Kind:** clarification. **Basis:** [X].
* **Sources:** `rulebook` p32 - Quick Combat when the Hero's level is at least 1 above the Field Difficulty; the Experience table gives nothing for a difficulty below your level. `intro-scenario` p15 - says outright that a Quick Combat gives no Experience. `astrologers-answer` p5 - a Secondary Hero uses the Main Hero's level for Quick Combat; p4 - a Secondary Hero's Treasure-die Experience result is ignored.
* **Resolution:** consistent.
* **Skill today:** silent. No skill change needed.

#### R-17 Trading Post: one of two services per visit

* **Severity:** Low. **Kind:** clarification. **Basis:** [X].
* **Sources:** `rulebook` p23, p36 - exchange resources by the Trade Table "or" remove 1 card from hand for 1 gold; Specialty, Statistic, starting Ability and Magic Arrow cards cannot be removed. `intro-scenario` p29 - not both in a single visit. `mb-rampart` p3 (War Machines) - buying a War Machine at a Trading Post also uses up the visit. The Trade Table is printed in `rulebook` p36 and on the back cover of `mb-core` (p32).
* **Resolution:** one service per visit; a further visit while standing there costs 1 MP (R-11).
* **Skill today:** "the Core Mission Book supplies the difficulty/Trade tables used later" (`setup-manifests.md`) - correct. No change needed.

#### R-18 Hiring a Secondary Hero with the Population token

* **Severity:** Low. **Kind:** inconsistent wording. **Basis:** [X].
* **Sources:** `rulebook` p11 - pay 10 gold "while expanding your army using the Population token". `intro-scenario` p21 - hiring is done "instead of" Recruiting or Reinforcing. `astrologers-answer` p5 - lists hiring "or" recruiting.
* **Resolution:** unresolved in strict terms. The two later texts both read as either/or; the app should present "one Population action per round: units or a Secondary Hero" and mark it as the newer wording.
* **Skill today:** silent. **Proposed entry (Open Cases):** "Population token: units and a Secondary Hero in the same use? Core Rulebook p. 11 'while expanding your army'; Introduction Scenario p. 21 'instead of'; Astrologers Answer p. 5 'or'. Status: open; default: either/or."

#### R-19 Card timing in Combat: Activation and Ongoing cards, Instant cards, and how long Ongoing effects last

* **Severity:** Medium. **Kind:** (a) contradiction between the Rulebook and the Introduction Scenario; (b) loose wording in AA; (c) two statements inside the Rulebook. **Basis:** [X]; [I] for the defaults.
* **Sources**
  * (a) `rulebook` p30 - cards with the Activation or Ongoing symbol may be used only during the activation of one of your units, "but before an attack is made"; p31 puts that decision at step 3 of an activation, after the movement step. `intro-scenario` p23 (general rule) and p17 (Magic Arrow in the walkthrough) - such a card "must be played at the start of your unit's activation". By the Rulebook a unit may move first and then get the card; by the booklet it may not. AA does not address the point.
  * (b) `rulebook` p30 - Instant cards at any time except between an attack roll and its resolution. `astrologers-answer` p6 - "must be played before the attack roll"; but p5 allows Instant cards between an attack and the retaliation, and has Resurrection played when a unit's HP reaches zero.
  * (c) `rulebook` p13 and p40 - an Ongoing effect lasts until it is used up or until the player who played it starts their next turn; p30 - until the end of the Combat or until used up. `intro-scenario` p23 repeats the p13 wording. The two differ when a Combat ends before the owner's next turn begins (for example a second Combat in the same turn).
* **Resolution:** (a) open - no official text settles it. Default for the app: teach the booklet's order (card first, then move, then attack), because that order is legal under both texts, and show a note that the Rulebook also allows the card after the move. (b) Rulebook wording; the AA sentence is about cards meant to change that attack. (c) open; default [I]: an Ongoing card played in a Combat ends with that Combat (p30 is the Combat-specific rule), an Ongoing card played on the map follows p13.
* **Skill today:** silent. **Proposed entry (Open Cases):** "Activation/Ongoing cards: Core Rulebook v1.0 p. 30-31 allows them any time in the unit's activation before the attack (also after moving); Introduction Scenario v1.0 p. 23 requires the start of the activation. Interpretations: `rulebook-window` and `start-of-activation`. Status: open; temporary ruling suggested: start-of-activation (legal under both)."

#### R-20 Small slips inside Astrologers Answer

* **Severity:** Low. **Kind:** internal inconsistencies of one booklet. **Basis:** [X].
* **Points:** (a) p8 says a Knowledge card can always return a discarded Ongoing card, p10 says Knowledge works only for Spell cards - use p10. (b) p3 summarises Search (X) more loosely than `rulebook` p13 (only the top card of the discard pile may be taken; look at X cards, keep one) - use the Rulebook. (c) p3 says a bonus "has to" be chosen when re-flagging a Settlement, `rulebook` p24-25 says "may"; the printed reference (p19) is not where the Settlement rule stands. (d) p9 limits Permanent cards to one per player while the cited `mb-rampart` p3 says one per Hero - same in practice, only the Main Hero uses cards. (e) p2: the designers' letter calls the booklet optional and the rulebooks accurate, yet five answers change Rulebook rules (R-01, R-02, R-06, R-07, R-08); the priority list on p3 does not say where the booklet itself stands.
* **Resolution:** as noted per point. For (e): treat an explicit AA answer as ruling for its exact question - this is also what the skill's authority order does.
* **Skill today:** "1. A current official erratum, FAQ, or Designers' Commentary entry that explicitly addresses the exact issue." - adequate. No change needed.

#### R-21 Who starts: four different methods in four books

* **Severity:** Info. **Kind:** different procedures, not a conflict. **Basis:** [X].
* **Sources:** `rulebook` p9 step 22 - fastest to name 5 neutral units, or highest Attack die; p8 step 2 - a Resource die decides the choice of faction if players disagree. `mb-core` p3 step 7 - "choose the starting player", no method. `intro-scenario` p9 - each rolls 2 Resource dice, the higher chooses the faction; Necropolis always starts. `tournament-book` p3 - 2 Resource dice, the "highest raw amount of resources" starts and the other player gets a Morale token; no tie rule. `battlefield-rulebook` p4 - "highest result" on 2 Resource dice.
* **Resolution:** scenario or mode text first; otherwise the Rulebook method. The app's setup wizard shows the method of the chosen book.
* **Skill today:** "Necropolis is always the starting player after faction assignment." (tutorial manifest) - correct for that scenario. No change needed.

#### R-42 Elimination countdown: "without a Town or Settlement" or "without your Town"

* **Severity:** Low. **Kind:** different wording, tutorial against Rulebook. **Basis:** [X].
* **Sources:** `rulebook` p35 - unless a scenario says otherwise, a player who stays without a Town or Settlement for 3 full rounds loses and is eliminated; the same happens when the Main Hero is defeated defending a besieged Town and no Town or Settlement is left. `intro-scenario` p26 counts three full rounds played "without your Town"; p29 (Town entry) gives three rounds "to capture a Town". The word "Settlement" does not occur anywhere in the booklet, and it leaves open whether taking the enemy's Town instead of one's own stops the count.
* **Resolution:** general rule = Rulebook p35 (Town or Settlement, any that the player controls). Inside the Introduction Scenario its own victory text applies.
* **Skill today:** the tutorial manifest does not restate the loss condition. No change needed; if a line is added, cite both pages.

### 3.2 Expansion and module rules

#### R-22 Alliance: what allies may hand to each other

* **Severity:** Medium. **Kind:** different wording in the Rulebook and in six expansion books. **Basis:** [X].
* **Sources:** `rulebook` p36 - allied players may exchange Artifact or Spell cards, one card for another, from hand, with Heroes on adjacent fields. `mb-rampart` p4, `mb-fortress` p5, `mb-inferno` p5, `mb-stronghold` p6, `mb-conflux` p7, `mb-cove` p6 (the same text in all six) - allies exchange artifacts between adjacent Heroes and resources freely during either ally's turn; spells are not mentioned, nor "one for one" or "from hand". `mb-naval` p11 (Barbarian Breakout, cooperative) repeats the artifact sentence as a scenario rule. `mb-cove` p7 (Strait of Storms) narrows the resource rule to the sender's own turn - a scenario override.
* **Resolution:** in an Alliance scenario follow the Mission Book (Mission Books rank above the Rulebook, AA p3): artifacts between adjacent Heroes, resources freely. Whether Spell cards may still be swapped under RB p36 is not settled anywhere; default: not, because every Alliance chapter lists artifacts only.
* **Skill today:** `modes.md` describes Alliance turn order only. **Proposed addition to `modes.md`:** "Alliance exchange: artifacts between adjacent allied Heroes, resources freely in either ally's turn (expansion Mission Books, e.g. Rampart p. 4). Core Rulebook p. 36 also names Spell cards, one-for-one from hand - the Mission Books do not repeat this; treat spell exchange as unconfirmed."

#### R-23 Alliance: turn order

* **Severity:** Low. **Kind:** rule exists only in AA. **Basis:** [X].
* **Sources:** `astrologers-answer` p3 - teams alternate until everyone has acted; a team decides which member acts when its slot comes up, so the inner order can change every round. The Alliance chapters of the expansion books give no turn order, seating or starting team.
* **Resolution:** AA.
* **Skill today:** "Teams alternate activations until all four players have acted. When a team activates for the first time in a round, it may choose which teammate acts first" (`modes.md`) - correct. No change needed.

#### R-24 Conflux: what happens to a summoned unit after Combat

* **Severity:** Medium (Conflux). **Kind:** three statements in one book that do not agree. **Basis:** [X] via the extraction of `mb-conflux`.
* **Sources:** `mb-conflux` p5 - the general Summon rule keeps the unit (it joins the owner's unit deck unless stated otherwise); the Summon Spells rule on the same page says a unit summoned by a spell is not added to the unit deck; p6 has a third wording for units summoned by other effects (see `data/scenarios/mb-conflux.json`, `book_issues[0]`).
* **Resolution:** card text first (cards rank highest); for spells use the specific Summon Spells rule (not kept); otherwise the general rule. Mark as "not clearly defined by the publisher".
* **Skill today:** `modes.md` lists "Summon rules, the separate Summoned Units deck, Summon tokens" without detail. **Proposed entry (Open Cases):** "Conflux Summon: are summoned units kept after Combat? Conflux Mission Book p. 5-6 gives a general rule (kept) and a spell rule (not kept). Status: open; default: spell-summoned units leave after Combat."

#### R-25 War Machines: Trading Post price and the Permanent-card limit

* **Severity:** Low. **Kind:** different wording between books. **Basis:** [X] texts; card prices read from guide pictures [V, helper reading].
* **Sources:** `mb-rampart` p3 - at a Trading Post a War Machine costs 3 gold more than at the War Machine Factory and uses up the visit. `mb-cove` p5 and `mb-sg2` p7 - "3 or 4 Gold" more. Each War Machine card prints both prices (read from the content-guide pictures: Catapult 8 / 12, Ballista 7 / 10, First Aid Tent 3 / 6, Ammo Cart 5 / 8, Cannon 10 / 14). Rampart p3 and Cove p5 limit a Hero to one Permanent card; the Cannon carries the Permanent symbol; no book says whether a War Machine blocks other Permanent cards or how many machines a Hero may own.
* **Resolution:** pay the price printed on the card for the place where you buy it (cards outrank books). The ownership question stays open.
* **Skill today:** "Rampart: War Machines and book-specific campaign/scenario rules." **Proposed entry (Open Cases):** "War Machines and the one-Permanent-card limit (Rampart Mission Book p. 3; Cove p. 5): not defined whether a Permanent War Machine blocks other Permanent cards. Prices: use the two prices printed on each card."

#### R-26 Random Town: two ways to choose the defending faction

* **Severity:** Low. **Kind:** rule replaced in a later book. **Basis:** [X].
* **Sources:** `mb-inferno` p3 (2022) - every player rolls 2 Resource dice; the highest "raw sum of resources" chooses a faction not in the game. `mb-sg2` p7 (2024) - draw one Town card from the Town deck after removing the factions in play. Both give the same garrison (1 Pack Bronze, 2 Packs Silver, 2 Few Gold) and both forbid the Arrow Tower card.
* **Resolution:** with the Town cards of the Additional Content set (Pavel owns them, `sg-regular`) draw a card; without them use the dice. Either is official.
* **Skill today:** `modes.md` lists "Town cards and Random Town" under Additional Content. No change needed beyond naming both methods.

#### R-27 Monoliths, Subterranean Gates and Time tokens: rules with holes

* **Severity:** Medium (Stronghold, Conflux, Additional Content). **Kind:** incomplete or inconsistent rules. **Basis:** [X] via the book extractions.
* **Points**
  * Monoliths: `mb-conflux` p3-4 gives 12 tokens without a breakdown and two placement sentences that pull apart (as the layout indicates / as the player wishes); layouts draw the markers in gaps between tiles (p14-15, p34). `mb-sg2` p5 speaks of Monolith models, its scenarios ask for tokens (p20, p37), and it does not say whether travel costs Movement Points, ends the move or is optional.
  * Subterranean Gate: `mb-stronghold` p4 covers only the case where the surface tile is found first; it never says whether Dungeon tiles count as Subterranean, although scenarios put the Gate between such tiles (p24, p29). `mb-sg2` p3-4 lists "4 x Subterranean Gate model" but describes a two-part token.
  * Time tokens: `mb-stronghold` p4, `mb-conflux` p4, `mb-cove` p4, `mb-sg2` p6 all count down a "total value" without ever giving the value of a token.
* **Resolution:** follow the scenario layout where one exists; otherwise the table decides and the app says so. For Time tokens the app offers its own round countdown instead (the rule itself calls the tokens an optional aid).
* **Skill today:** modules are listed by name only. **Proposed addition to `modes.md`:** "Monolith travel cost, Subterranean status of Dungeon tiles and the value of a Time token are not defined in the official books (Conflux MB p. 3-4, Additional Content MB p. 5, Stronghold MB p. 4). Record a procedural table choice before play."

#### R-28 Campaigns and the difficulty level

* **Severity:** Medium (all solo campaigns). **Kind:** missing rule. **Basis:** [X].
* **Sources:** `rulebook` p9 step 16 and p35 - players choose a difficulty; it sets the Starting Bonus and the column of the Field Difficulty Level Table. `mb-core` p18-20 (campaign chapter) never mentions difficulty, prints its own bonus choice per scenario, and p19 names the three AI card types without giving a deck recipe per difficulty. `mb-sg` sends the reader eight times to the Rulebook table (p9, 12, 13, 16, 20, 32, 36, 39) without naming a column. `mb-rampart` and `mb-fortress` have no campaign rules chapter at all; `mb-fortress` p20 mentions a "Difficulty Setting" once. `mb-stronghold` p12 and p31 use difficulty without a rule for choosing it; `mb-naval` p6 ties the number of Stack tokens to an undefined "game difficulty level". `intro-scenario` p23 states Normal for the tutorial.
* **Resolution:** the general setup rule applies: the player picks a difficulty and uses that column; the scenario's own bonus list replaces the Starting Bonus of the table. The app asks for the difficulty in every campaign setup and notes that the books leave it to the player.
* **Skill today:** "Difficulty: **Normal / normální** when the tutorial proceeds to random Neutral Units." - correct for the tutorial; nothing on campaigns. **Proposed addition to `guided-play.md` (session pin table):** a row "Difficulty | chosen by the players unless the scenario fixes it; campaign books do not prescribe one".

#### R-29 Campaign hero change: "step 3" should read "step 2"

* **Severity:** Low. **Kind:** wrong internal reference, repeated in three books. **Basis:** [X].
* **Sources:** `mb-stronghold` p14, `mb-cove` p13, `mb-sg2` p22 - the paragraph on changing Hero between scenarios swaps the Statistic cards and the level 1 Specialty card "in step 3", but those cards are set aside in step 2 of the numbered list. The same paragraph mentions "Empowered Statistic(s) cards", which only the Inferno box contains.
* **Resolution:** read as step 2.
* **Skill today:** silent. No change needed.

#### R-30 Two different locations called "Cyclops Stockpile"

* **Severity:** Low. **Basis:** [X].
* **Sources:** `mb-stronghold` p32 - a field with a Neutral Army reinforced by 2 Gold-tier Cyclopes, reward 4 Resource dice. `mb-naval` p9 - a Creature Bank guarded by 4 Cyclopes paying 8 Building Materials and 2 Valuables.
* **Resolution:** use the definition of the book whose component (tile field or Creature Bank token) is in play. The app keys locations by product.
* **Skill today:** silent. No change needed.

#### R-31 Cove: Whirlpools with two tokens

* **Severity:** Low. **Basis:** [X].
* **Sources:** `mb-cove` p3 defines travel only for three Whirlpool tokens; Strait of Storms (p7) uses two and prints no travel rule; campaign scenario 2 (p29) uses two and adds its own sentence. p4 sends the reader to p34 for the new locations; the chapter is on p35-37.
* **Resolution:** with two tokens a Hero entering one moves to the other [I]; say so as our reading.
* **Skill today:** silent. No change needed.

#### R-32 Naval Battles: open points

* **Severity:** Medium if the set is owned (ownership is unresolved, see BOX-MAPPING). **Basis:** [X].
* **Points:** `mb-naval` p3 introduces Naval Combat as optional for scenarios with Sea tiles, but none of its three scenarios uses Sea tiles (p14 imposes it by a timed event on edge fields). p6: Stack-token count depends on an undefined difficulty; p5 against p6: a reward unit gets one Stack token when gained / a random one before every Combat. p5: Creature Bank placement has no rule for a tile without a blocked field. p2: 50 Creature Bank Unit cards listed, 12 banks x 4 guards = 48 needed. Components: Mission Book p2 lists 2 neoprene Combat boards, the Content Guide p7 lists 1 (finding D-10).
* **Resolution:** none official; the app marks Naval Battles content as "not confirmed as owned" and shows these points as open.
* **Skill today:** "Use only when ownership of the separate Naval Battles set is confirmed." - appropriate. No change needed.

#### R-33 Schools of Magic: "every spell has one School" and Magic Arrow

* **Severity:** Low. **Basis:** [X].
* **Sources:** `mb-fortress` p4, `mb-inferno` p4, `mb-sg2` p8 - every Spell card belongs to one of four Schools; a note directly below says Magic Arrow belongs to all four (`mb-sg2`: it counts for one School at a time). `astrologers-answer` p10 - a Basic spell shows one School symbol, an Expert spell four; Magic Arrow shows four different ones.
* **Resolution:** Magic Arrow is the stated exception.
* **Skill today:** silent. No change needed. (The School per spell is printed on the cards and was not transcribed - gap G-6 in COMPONENTS.md.)

### 3.3 Battlefield expansion

#### R-34 Battlefield: Expert uses during the big Combat

* **Severity:** Medium (Adventure and Skirmish modes). **Kind:** contradiction inside one page. **Basis:** [X].
* **Sources:** `battlefield-rulebook` p9 - sentence 1: the Expert limit counts per Combat round, not per whole Combat; sentence 3: at the end of each Combat round a player recovers 1 Expert use up to the Hero's limit. A Hero with limit 3 who spends 3 in round 1 has 3 again by the first sentence and 1 by the third. p6 calls Expert uses "single-use" during the Adventure and "renewed" when the Combat starts. p12 (regular games) has no such block.
* **Resolution:** unresolved. The spend-and-recover reading (start with the full limit, regain 1 per Combat round) is the only one that gives sentence 3 a meaning [I]. In regular games on the Battlefield board the Core limit per game round stays (`rulebook` p12).
* **Skill today:** `modes.md` describes the three Battlefield routes, no combat detail. **Proposed entry (Open Cases):** "Battlefield Rulebook v1.0 p. 9: Expert limit 'per Combat round' versus 'recover 1 Expert at the end of each Combat round'. Interpretations: `full-refresh` and `recover-one`. Status: open; choose before the battle."

#### R-35 Battlefield: deliberate differences from the Core Game, and what is left unsaid

* **Severity:** Medium. **Kind:** module rules that replace Core rules; several gaps. **Basis:** [X]; board size counted on pictures [V, helper reading].
* **Differences (intended):** hex board instead of the 4 x 5 board; a Ranged unit may "either move or attack" (p9, p12) instead of attack-then-move-1 (`rulebook` p27); Ranged penalty against an adjacent unit or a unit 8 or more hexes away (p9) instead of backline-to-backline; up to 7 units in Adventure and in Skirmish LARGE (p6, p10) instead of 5; no round limit and no MP payment against Neutral Units on the board (p11); Siege uses 4 Wall and 1 Gate pieces and no Arrow Tower (p12-13); Positive Morale cards, up to 2 (p5); an Initiative token breaks ties (p9, p12).
* **Gaps:** board size is never printed (counted: 9 rows of 13 hexes, deployment zones of 18 hexes - unverified against the board); how many Obstacle tokens each player places (p8, p11); adjacency on hexes (answered only in AA p6); "highest result" on 2 Resource dice for the first player with no tie rule (p4); the unit limit in regular games on the board; which Gold units fight in Skirmish SHORT and MEDIUM (p10); who controls Neutral Units on the hex board (p11); whether the -1 Attack against units behind walls still applies.
* **Resolution:** play the printed differences; for the gaps record a procedural table choice. The app lists both groups on the Battlefield screen.
* **Skill today:** "Players develop for 9, 13, or 16 rounds ... then resolve one Battlefield Combat" and the Short / Medium / Large templates - correct (p6, p10). **Proposed addition to `modes.md`:** "Battlefield changes Core combat: Ranged units move or attack, penalty at 8+ hexes, up to 7 units in Adventure/Skirmish LARGE, no Arrow Tower. Board size and number of obstacles are not printed (Battlefield Rulebook p. 8-12)."

### 3.4 Tournament Book

#### R-36 Tournament: the first-round mulligan (the skill's EC-2026-001)

* **Severity:** Medium (tournament play). **Kind:** rule that cannot be applied as printed. **Basis:** [X].
* **Sources:** `tournament-book` p4, Additional Rule 3 - at the start of the first round each player may once shuffle the hand back into the deck and draw a new starting hand. `rulebook` p9 (setup steps 11-14) deals no hand; p10 - cards are first drawn at the start of a player's own turn, up to the hand limit (4 at level 1, p12).
* **What follows:** at the literal moment "start of the first round" no player holds a hand, least of all the second player. The rule can only work once a hand exists, i.e. at the start of each player's first turn after the normal draw. The Tournament Book does not say this, and no other official text does.
* **Resolution:** keep as unresolved, as the skill does. Our reading: the option is used once per player right after the first draw of that player's first turn. The community rewrite v2.0.1 words it the same way but adds the discard pile to the reshuffle - that addition is not in the official text.
* **Skill today:** "`official-literal`: resolve once at the start of Round 1 using only the starting hand, as printed in Tournament Book v1.0." **Proposed change to EC-2026-001:** add under "Official clarification status": "Core Rulebook v1.0 p. 9-10 deals no hand before a player's first turn, so no 'starting hand' exists at the start of Round 1. Interpretation 1 can therefore only be applied at each player's first draw; it then differs from interpretation 2 only in whether the discard pile is included." Keep status open.

#### R-37 Tournament: other open points

* **Severity:** Low to Medium. **Basis:** [X].
* **Points:** p3 demands three times that tiles be placed by the Core "Map Tile Placement" rules, which need a Hero next to the tile and two neighbouring tiles (`rulebook` p19) - impossible while the map is being built. p3: no tie-breaker for Victory Points; 4 VP for the enemy Main Hero once per scenario, 2 VP for a Secondary Hero without limit. p3-4: the second player's compensation and Additional Rule 5 rely on a Morale token, which the Necropolis faction cannot use (`rulebook` p10). p5-8: no difficulty or Starting Bonus is named for the three scenarios. p5-7: pictured centre tiles and the tile lists overlap unclearly; p9: in the Scenario Creator the first to meet a Victory Condition wins, in the tournament pages it only ends the game.
* **Resolution:** none official; an organiser must announce rulings. The app shows the three scenarios with these notes.
* **Skill today:** "Tournament is the official 1v1 format with map construction, VP scoring, optional rules, and scenario-specific constraints" - correct. **Proposed entries (Open Cases):** one stub each for "VP tie", "Morale-token compensation for Necropolis" and "difficulty in Tournament scenarios".

### 3.5 Scenario texts

#### R-38 Scenario pages whose own numbers or lists do not agree

* **Severity:** Medium for the scenario concerned. **Kind:** slips inside a scenario. **Basis:** [X] via the scenario extractions; each line is also in the scenario's `issues` list in `data/scenarios/*.json`.

| Book, scenario | Page | What does not fit | What we suggest |
|---|---|---|---|
| `mb-conflux` Troubled Walking on Clouds | p19, p20 | length 13 rounds, but the timed events make the player lose at the end of round 12 | play to the end of round 12 (the event is the more specific text); flag it |
| `mb-conflux` Troubled Walking on Clouds / Master of the Elements | p19, p38 | the Tower Far-tile pool is "#F1-#F3" in one and "#F1-#F3, #F7" in the other, otherwise identical lists | use the list of the scenario being played |
| `mb-conflux` Too Many Monsters | p13 | "3 sectors, one per player" but both layouts put every Starting tile in sector 1 | follow the layout picture |
| `mb-sg2` Crimson and Clover | p20 | a winner is named at the end of round 14, and "all players lose" if the condition is not met by then | unresolved; decide before play |
| `mb-sg2` Strike the Iron While It's Cold | p32-33 | the Lose paragraph is garbled (the Town clause hangs on the retreat sentence) and clashes with rules that let Towns fall | read: lose when the countdown started by 2 fallen Towns runs out |
| `mb-sg2` Keepers of Sorrows | p36 | starting Building Materials not printed; Phoenixes listed twice | unknown - gap |
| `mb-sg2` Loss of Innocence | p18 | the intro speaks of "you and your ally" in a 3-player scenario without an alliance rule | ignore the intro sentence |
| `mb-sg` Master | p20-21 | starting Gold not printed; a lost Combat is not a loss condition, unlike the scenario before | unknown - gap |
| `mb-sg` Duke Alarice | p24, p26 | three Near tiles in all, yet after the second one the story asks to discover "the remaining two" | discover the remaining one |
| `mb-sg` Blood Thirsty | p12-15 | 10 rounds but no round-10 event; "Dungeon Enemy Hero" where Castle and Necropolis models are used | play to the end of round 10 |
| `mb-sg` Rust Dragons / Faerie Dragons | p30, p33 | playable only with Fortress / Rampart; the book does not say how the campaign continues without them | Pavel owns both |
| `mb-rampart` Final Peace | p16 | win needs all Enemy Armies beaten; the round-13 event names only Lord Fayette | the Win/Lose box governs |
| `mb-fortress` March of the Undead | p16-17 | win by Flagging all Settlements and Mines; the round-12 event makes defeat depend on the Enemy Army | both conditions apply |
| `mb-fortress` Burning of Tatalia | p21 | three Enemy Heroes listed, "both" placed with two models | Lord Haart has no model |
| `mb-fortress` Arrogance / Search for the Grail | p6, p8 | a rule for "two tiles with the Grail" where the setup allows only one | the rule cannot trigger |
| `mb-core` Homecoming | p20-21 | start tile "already discovered" in the text, face down in the layout | the text governs |
| `mb-core` Unholy Quest / Gelea's Champions | p16, p12 | Obelisk condition for the Dragon Utopia worded per Hero in one, per faction in the other | use each scenario's own wording |
| `mb-stronghold` Gathering the Legion | p23 | needs 3 Legion cards "if you have them"; Core + Stronghold contain exactly 3, the other two are in Rampart and Fortress | Pavel owns all five |
| `mb-stronghold` Dwarven Tunnels | p12 | round limits for Normal / Hard / Impossible, none for Easy | Easy is not offered |
| `mb-naval` Island of Fire | p16, p18 | "first resolve" the story effect against "the field is not resolved" | unresolved |

* **Resolution:** per line. The scenario browser shows each note on the scenario's page under "Known slips in the official text".
* **Skill today:** silent (only the Introduction Scenario has a manifest). **Proposed addition to `setup-manifests.md`:** when a manifest is written for one of these scenarios, copy its line into the manifest's "scenario exceptions" field with the page number.

#### R-39 Scenario rules that override Core rules on purpose

* **Severity:** Info. **Basis:** [X].
* **Examples:** `mb-cove` p9 and p11 (With Sword and Fire, Blazing Archipelago) allow the Might and Magic deck to be used when a player pays Gold for the defence of their own Faction Town - the Rulebook (p17) forbids cards there. Many scenarios forbid Secondary Heroes (`intro-scenario` p21; `mb-cove` p9, p11). `mb-core` campaign scenarios place Enemy Heroes on Obelisk or blocked fields (p24, p27) although the solo rules put them in their Town (`rulebook` p33). `mb-stronghold` p14-16: AI Heroes move after the player and share reshuffled AI decks.
* **Resolution:** scenario text wins inside its scenario (AA p3; the skill's rule 2). The wizard lists such overrides in the last setup step.
* **Skill today:** "Treat explicit scenario text as controlling only within that scenario." - correct. No change needed.

### 3.6 Language versions

#### R-40 Czech companions were only sampled

* **Severity:** Info (coverage limit). **Basis:** [X] for the one point checked.
* **What was done:** the Czech Rulebook text was extracted and used for the glossary and for spot checks. One difference of substance was seen: the Czech text adds "ortogonálně" to the unit-movement rule (see R-09) - it agrees with the later English booklets. The other 14 Czech companions were not opened; only their URLs were verified (`data/sources.json`).
* **Resolution:** the app's Czech texts are our own; Czech official terms come from the Czech Rulebook (`data/glossary.json`). A full Czech/English comparison is future work.
* **Skill today:** "Use current Czech companions for Pavel's table-facing terminology, then compare the English text when translation or a card name is ambiguous." - sound. No change needed.

### 3.7 Open points inside single books

The extraction of each book also logged every place where one book is unclear by itself (no second source to compare with). They are findings of one kind and share the same answer:

#### R-41 Points a single official book leaves undefined

* **Severity:** Low to Medium, by point. **Kind:** unclear or missing rule, no conflicting source. **Basis:** [X]; the full text of every point, with a short quote where useful, is in the `issues` / `book_issues` lists of the data files named in the tables below.
* **Resolution (same for all):** play the printed text; where it is silent the players agree on a procedure before it matters. The app shows the point on the relevant screen as "not defined by the publisher" and never invents a ruling.
* **Skill today:** "Create an open stub as soon as Pavel reports a concrete ambiguous interaction." (`edge-cases.md`) - adequate; no advance entries needed. **Suggested fix:** none beyond linking this list from `edge-cases.md` as a research aid.

{{RAW_ISSUES}}
