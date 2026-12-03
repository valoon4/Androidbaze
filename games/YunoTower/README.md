# YUNO TOWER

Design backlog: [ASSET_MASTERLIST.md](ASSET_MASTERLIST.md) — one asset at a time; no gameplay changes.

Version 0.0.19 — World 3, ten original layouts and multi-entry routing.

- App launcher icon: simple green alien vector.
- Main menu → Spielen → four worlds → ten levels each (40 total).
- All world menus are visible; only World 1 Level 1 is unlocked at first; Levels 2–7 are implemented and unlock sequentially.
- World 1 Level 1 starts a simple real-time simulation: ten green cyclops polygons follow a perimeter route toward ten blue capsule rectangles in the center. Each arrival removes one capsule; losing all ten causes GAME OVER. The player can construct bullet towers and defend the capsules; surviving at least one capsule after all ten enemies are resolved wins and unlocks Level 2. Levels 8–40 remain placeholders.
- Sequential unlocks: victory unlocks the next level, including the first level of the next world after level 10. Completed levels remain replayable. Progress is stored locally across restarts.
- The temporary debug victory button from 0.0.3 is removed so defeat cannot unlock a level. Real victory now unlocks the next level. Exiting a level does not unlock anything.
- Original 0.0.1 was a blank screen; 0.0.2 added main menu and four-world selection.

User decisions (30.11.2026): keep UI simple; four worlds, ten levels each; first level startable and remaining levels unlockable; simple alien app logo; use debug APKs for future device testing.
Implementation defaults: sequential progression across worlds, placeholder German labels, visible locked world menus, local save. Actual game mechanics and engine remain to be decided.

## Lore and prototype direction (30.11.2026)

Confirmed by the user:
- Humanity has only ten surviving humans left, preserved in ten cryocapsules (Kryokapseln).
- The player has a security system that can construct defensive towers to protect the last humans.
- The enemy concept is cyclops aliens trying to steal the cryocapsules.
- Gameplay and logic come first: use deliberately simple, ugly polygon placeholder shapes for moving entities; polish visuals only after the mechanics work.

Level 1 user decision: exactly ten human capsules and exactly ten aliens walk through until game over. Prototype defaults (not final design): one spawn per second, sixteen seconds travel, constant speed along the perimeter route, immediate capsule loss on arrival, manual wave start, retry resets all ten, leaving/re-entering or activity recreation restarts the simulation. No carry-back mechanic yet. Still open: further maps/pathfinding, theft/recovery details, final victory rules, further towers/economy, alien motive and campaign capsule persistence.

## Confirmed map assignments (30.11.2026)

The user selected the following designs from the four-map concept board (The Creeps!-inspired layouts):
- World 1, Level 1 = D (Randloop): rectangular perimeter route, entrance upper left, central cryocapsule station. Purpose: tutorial explaining the controls. Implemented as an open clockwise route with a final inward leg from the left to reach the station; a closed loop would never reach the goal. Basic tutorial controls are implemented in 0.0.6.
- World 1, Level 2 = B (Spiralweg): clockwise inward spiral, entrance upper left, central station, buildable areas between path segments. Implemented in 0.0.7 with three waves.
- World 1, Level 3 = B (Spiralweg), same as Level 2 with an additional boss wave.
- World 1, Level 4 = C (Doppelkurve): upper-left entrance, winding double bend across the board, station on the right, buildable space inside and around curves. Originally implemented as Level 3 in 0.0.9; Level 5 now reuses the same map.
- A (S-Kurve) is not assigned to a level.

Visuals must remain deliberately simple and low-fidelity (flat colors, polygons and rectangles) until the mechanics work; generate polished game assets later. Concept board tower placements, prices and wave counts were not approved; the subsequent explicit user decisions below supersede its example tower types and prices. Landscape orientation and the exact coordinates/travel time of the first prototype are implementation defaults.

## Tutorial construction and combat (30.11.2026)

Confirmed user decisions: tap a plus build spot, then choose the tower; initially exactly one tower type, normal bullet shooter; cost $100; Level 1 starts with $1000. Still exactly ten aliens and ten capsules.
Temporary implementation defaults: twelve fixed build pads (maximum ten purchased), manual wave start to permit building, building also allowed during waves with the picker pausing simulation; tower range 95 logical units, 0.45 seconds shot interval, one damage per moving projectile, alien HP 3, bullet speed 340 units/s, targets the furthest advanced alien in range, no kill rewards/upgrades/selling. Retry resets budget and towers. Win if at least one capsule remains after all ten aliens are killed or reach the station. These values and mechanics are test defaults, not user-approved final balance.

## Accepted gameplay baseline — 01.12.2026

The user successfully installed the signing-fixed v0.0.6 debug APK and personally tested Level 1 on Android. Their verdict: gameplay 10/10, logical, working and ADHD-friendly; explicitly designated this version as the basis for future development.

Preserve the accepted interaction flow and existing mechanics when expanding the game. Change balance, controls or presentation deliberately rather than rewriting the working foundation; keep the simple polygon style until the gameplay is ready for polished assets. Individual temporary balance values are not separately confirmed as final for all levels.

Baseline source: commit 0c2c5b3b77581804c88720d9968b702ff2ca68f1 (gameplay); signing-fixed build commit de58b998798e9fe349df3df16b75c0733931ae68, Actions run 46533865670, artifact 15431389033. CI APK signature verification and initial cache save succeeded. User device installation and Level 1 play confirmed; specific victory/defeat outcomes, cross-build update installation and other levels are not separately verified.

## Expansion 0.0.7 — 01.12.2026

Confirmed: each defeated alien awards $10 (no reward for arrivals); Level 2 follows the same gameplay as Level 1 but has three waves, using the previously selected B spiral map. Level 3 remains assigned to C. Tower upgrades were subsequently accepted and implemented in 0.0.8.
Implementation defaults: 10 standard aliens per wave, $1000 and ten capsules at the start of Level 2, same basic tower stats and 16-second travel time, manual next-wave start after all enemies resolve, towers/money/remaining capsules persist between waves, win only after wave 3 with at least one capsule remaining. Level 1 gameplay stays the same except for the kill reward. No automatic enemy scaling. The original 0.0.6 baseline remains preserved in Git history.

## Expansion 0.0.8 — 01.12.2026

Confirmed: gun upgrade proposal accepted (tier 1 $100, damage 1, interval .45s, range 95; tier 2 upgrade $150, damage 2, interval .40s, range 110; tier 3 upgrade $250, damage 3, interval .35s, range 125). Tap a built tower to upgrade or sell. User requested sale for half the build cost; implemented as half the total invested (including upgrades), provisional interpretation: $50/$125/$250. No sale while level is finished.
Second tower: Slow-Turm, shoots projectiles that slow enemies without damage; unlock only after clearing Level 2, persisted via existing campaign progress. Available on replays after unlock; Level 3 is implemented in 0.0.9. Temporary balance defaults: $100 build price, range 95, shot interval .8s, 50% movement reduction for 2 seconds, refresh duration on repeated hits without stacking intensity, prefers less-slowed targets, no upgrades yet. All these slow-tower balance values and replay availability are implementation assumptions. Blue polygons/projectiles mark slow effects, minimal UI remains intact.

## Expansion 0.0.9 — 01.12.2026

Confirmed: implement Level 3 using C (double bend) to introduce the Slow-Turm; Level 4 uses exactly the same map and adds a weaker but faster alien type. Existing Level 1/2 layouts, tower stats and controls are unchanged.
Prototype defaults: three waves of ten aliens in each new level, $1000 and ten capsules at the start; Level 3 has only standard aliens; Level 4 has five standard and five fast aliens alternating each wave. Fast alien: 2 HP vs 3, 1.5x speed, $10 kill reward, orange diamond with one eye (blue when slowed), health bar relative to its own maximum HP. Slow effect also works on fast aliens. Map coordinates and twelve build pads, wave compositions and new alien numerical stats are temporary implementation decisions. All levels continue using the same simulation and sequential unlocks. Level 5 remains a placeholder.

## Shop expansion — 01.12.2026

Confirmed by user: add a shop accessible from the world selection, initially with three items. A simple shop screen with three disabled placeholders and back navigation is implemented. No item definitions, prices, shop currency, purchase effects or persistence have been chosen; do not assume them. Keep the existing gameplay unchanged.

CI build 0.0.9 (run 46536069436) succeeded; debug signing key cache was restored and certificate SHA-256 matches the user-tested signing-fixed 0.0.6 APK. Actual update installation has not yet been confirmed.

## Expansion 0.0.11 — 01.12.2026

Confirmed: playback speed button cycles 1x, 2x, 4x in every implemented level. Insert new Level 3 on the same spiral map as Level 2, with three normal waves and an additional wave of larger standard aliens with ten times the HP. Former Levels 3 and 4 become Levels 4 and 5; campaign still totals 40 levels. Slow tower still unlocks after beating Level 2 as previously specified.
Prototype defaults: three bosses with 30 HP each, same movement speed, reward ($10), capsule loss (one per arrival), spawn interval and slow susceptibility as normal aliens; drawn 1.7x larger. Each level starts at 1x; speed persists between its waves and accelerates the entire combat simulation using repeated bounded substeps (movement, spawning, fire, projectile travel, slow duration). Menus continue pausing simulation; speed cannot skip manual wave starts. Existing player saves with completed former Levels 3/4 temporarily return to Level 3, preserving the shifted prior wins and restoring them after the new boss stage is cleared; no prior completion is falsely assigned to the new boss stage. Shop still contains three placeholder slots.

## Expansion 0.0.12 — 01.12.2026

User requested Slow-Turm upgrades and a weak, map-wide electric tower that chains to the next alien, unlocked after Level 6 boss. Implemented tiers 1–3 for both towers, using existing tap/upgrade/sell controls. Slow: $100 build, $150/$250 upgrades, 50/65/80% slow, 2/2.5/3 s duration, range 95/110/125, .8 s interval, zero damage at every tier. Stronger slow replaces weaker; weaker hits do not refresh stronger effects. Electric: $150 build, $150/$250 upgrades, 1 damage per alien at all tiers, 3/4/5 distinct targets including initial strike, 1.8/1.5/1.2 s interval. Global initial target, then nearest unhit active alien without distance restriction; purple lines show the chain. Prices, stats, number of chain targets and visual choices are provisional defaults. Unlock persists after Level 6, including replays.
Level 6 reuses Level 5 map and mixed waves, plus a fourth wave of three normal 30 HP bosses. Level 7 uses the same map with three mixed waves to test the unlocked tower. Level 7 layout and wave defaults are provisional; other gameplay, original tower stats, speed toggle and shop placeholders are unchanged.

## Art pass 0.0.13

User chose style C (Kinderzeichnung / Crayon) and requested broad first-pass integration without individually approving each asset. Art is implemented as transparent, cached procedural bitmap sprites and a paper board, not extracted from the concept infographic. All three alien types (boss scales standard), nine tower variants, build pads, cryocapsules, portal, projectiles, existing chain effect, map path/background, HUD, menu buttons, outcome panels and app icon are styled. Map coordinates and LevelOne.java gameplay are untouched. No new audio, individual animation frames, unknown shop item graphics, future worlds or optional effects implemented. First-pass look and performance require device verification.

## Launcher icon 0.0.14

User approved the generated crayon illustration showing the YUNO TOWER title, green cyclops, orange speed alien, turret and cryostation. Integrated an actual resized 96 × 96 WebP of that image as the launcher drawable (not the earlier procedural vector). Temporary raster size/compression for first device test; high-resolution/adaptive icon export remains open. No gameplay or other visual changes.

## Display test 0.0.15 — 01.12.2026

User tested 0.0.14 and reported the new art felt worse and much too small, with the play area perceived as only a quarter of the screen. Requested trying larger visuals before replacing the style. Keep Crayon assets and the approved icon for this comparison. Changes: immersive play screen, remove redundant title row, compact bottom controls, board fills available space in both axes with matching inverse touch transform, larger aliens (22 to 36 logical units), towers (36 to 44), pads, capsules, shots and HUD. These sizes and non-uniform board scaling are test defaults, not user-approved final proportions; wide screens may stretch art. Simulation, routes, pad locations, logical hitboxes, campaign and prices unchanged. Dedicated debug CI run 46559115853 succeeded. User installed and tested 0.0.15 on 01.12.2026: screenshot confirms Level 1 fills the screen much better, with two built towers and readable HUD; user reports size is finally sufficient and only a slight stretched feeling remains. Preserve this size/full-screen baseline for the next visual iteration; User requested correcting the slight distortion in the next build without returning to small graphics, and prioritizing a redesign of the human cryocapsule sprite: present four concepts on one board, then integrate only the user-selected concept. Capsule concept selection pending; no new gameplay or capsule count changes requested. Full gameplay regression and all other levels are not verified by this screenshot.

## Next tower — Flamethrower (user decision, 01.12.2026)

Confirmed: the next tower is a flamethrower that ignites aliens, causing damage over the following few seconds. Not implemented yet. Range, price, damage per tick, duration, attack pattern, stacking/refresh behavior, upgrade tiers and unlock level remain undecided. Current gun and slow tower targeting radii are 95/110/125 logical units (tiers 1–3); electric tower is map-wide. A visible range indicator remains an optional UI task.

## Tower range language and tower roadmap (user decisions, 01.12.2026)

Range is discussed in human-readable percentages of half the logical board height: the board is 640 × 360; 100% radius = 180 logical units (diameter 360), 25% = 45 units. Conversion: radius units = percentage × 1.8; percentage = units / 180 × 100. This is a reference scale, not a guarantee of reaching all points of the rectangular map; the existing electric tower remains truly global and is not capped at 100%. Existing gun and slow radii remain exactly 95/110/125 units = approximately 52.8%/61.1%/69.4% (tiers 1–3). Display rounding must not alter existing combat balance.

Confirmed tower concepts (three already implemented, six planned):
- Gun: existing direct projectile damage.
- Slow: existing projectile-based temporary slowing.
- Electric: existing global chain damage.
- Flamethrower: next tower; aliens burn for a few seconds and take damage over time.
- Rocket launcher: cannot hit close targets, reaches far targets; minimum range/dead zone required, maximum outer radius at tier 3 = 100% (180 units). Lower-tier radii and minimum ranges not decided.
- Ice tower: like the flamethrower, with damage over time plus slowing.
- Poison tower: like gun, but weaker initial hit; a hit permanently poisons that alien (ongoing poison for its remaining lifetime, not a fixed-duration burn).
- Time tower: creates a radius bubble around itself in which aliens move slower.
- Amplifier tower: radius-based reinforcement of nearby towers.

The six planned towers are concepts only, not implemented. Except the confirmed rocket tier-3 outer radius, numerical radii, damage, tick rates, prices, upgrade curves, status stacking, boost target/stat, and unlock levels remain open. No automatic changes to current tower stats or progression. Next build also has the requested screen distortion fix pending.

## Expansion 0.0.16 — six tower prototypes

User requested implementing all six planned tower types. Prototype defaults (not final user balance): all six unlock together with the existing electric tower after Level 6; available on replay, Level 7 is the existing test stage. No additional campaign levels or waves. All use existing tier upgrades ($150/$250), selling and controls. Radius tiers in percent: Fire 30/40/50, Rocket 75/90/100 with minimum 25 at all tiers, Ice 30/40/50, Poison 50/60/70, Time 30/40/50, Amplifier 30/40/50. Build prices respectively $150/$200/$175/$125/$175/$150.
Fire applies 1 HP/s to all aliens currently in range, duration 3/4/5 s; ice applies 0.5 HP/s and 30/40/50% slow for 3/4/5 s, both pulse once per second and refresh without stacking or resetting tick progress. Rocket homing shot 2/4/6 damage, 1.5 s interval, initial target must be outside dead zone; no splash. Poison initial 0.5/0.75/1 HP, same damage every 2 s for remaining lifetime, 0.65 s shot interval; strongest poison wins, no stacking. Time aura slows 25/40/55%, strongest slow wins across all sources. Amplifier boosts neighboring attacking towers' fire rate 20/30/40%, strongest boost wins, does not alter status durations or affect other support towers. Existing gun, slow and electric balance unchanged absent support. All tick effects and cooldowns use simulated time.
Tower dialog displays human-readable radius percentages, new prototype sprites and status indicators, aura areas visible. Individual bitmap sprites counteract nonuniform scaling using smaller axis, while full board and input geometry remain unchanged; text and map geometry may still stretch. Capsule redesign not yet chosen; current capsule art retained. Build and phone tests pending.

## Additional tower and shop concepts — user decisions 01.12.2026

Four additional tower concepts accepted (planned, not implemented):
- Money tower (Geldturm): generates extra money during a wave. Amount, interval, upgrades and price undecided.
- Mystery tower (Mysteryturm): its first ability is teleporting randomly selected aliens back to the start of their route. Tiers 1/2/3 teleport 1/2/3 aliens respectively. Activation interval, radius, price, boss eligibility and any further mystery abilities are undecided; do not assume random existing tower attacks.
- Boomerang tower (Bumerangturm): projectile deals damage on outward and return travel, concept accepted. Damage, range, trajectory, hit rules and upgrades undecided.
- Mutation tower (Mutationsturm): deals damage and has a percentage chance to weaken strong aliens, e.g. removing armor or other bonuses. Probability, affected enemy attributes, eligibility and upgrades undecided; armor/bonus enemy mechanics are not yet implemented.

Two shop item concepts accepted (not permanent tower types):
- Magnet: apply to any chosen tower; grants a temporary magnet effect pulling aliens backward along their route for a few seconds. Duration, range, strength, price and inventory rules undecided.
- Mines: shop weapon placing mines on the alien route. Placement, count, damage, duration, price and purchase rules undecided.

This defines two of the three existing placeholder shop slots conceptually; third item and shop currency remain undecided. No implementation or campaign unlock changes authorized by this brainstorming decision alone. Other brainstormed towers remain unselected proposals. Total roster: nine tower prototypes in 0.0.16 plus four planned towers = thirteen distinct types.

## Expansion 0.0.17 — alien roster and campaign prototype

User approved introducing alien types and variations into Worlds 1 and possibly 2. Existing W1 L1–7 wave compositions are preserved. W1 L8 introduces armored tanks, L9 mini/splitter/heat resistance, L10 mixed shields/cold and titan boss. W2 L1–10 reuse the three existing map layouts with rotating traits; boss waves in L5 and L10. These are playable prototype stages, not approved final map designs or wave balance. Worlds 3/4 remain placeholders. All seven types: Standard 3 HP/100%, Speed 2/150%, Boss 30/100%, Tank 10/50%, Mini 1/200%, Splitter 6/80%, Titan 60/40%. Splitter killed (not escaped) spawns two active minis at its current route position, tracked as additional enemies before wave completion; each escaping costs one capsule.
Twelve combinable traits, provisional defaults: armor halves physical projectile impact (gun, rocket, poison initial); heat/cold/electric/poison resistances halve their respective damage; time resistance halves all slowing strength; regeneration +1 HP every 2 s; shield absorbs 3 HP of damage; phantom 20% evade direct attacks (not ongoing damage or area effects); berserker +50% speed at half HP or below; healer restores 1 HP to other nearby active aliens every 2 s within 30% radius; golden gives $30 rather than $10. Shields do not regenerate. Each trait is independently stored as a flag; no mutation removal implemented yet. Traits visible via short badges, shield ring and wave preview. Art uses existing sprites with size/color markers, no new generated asset files. Four additional towers and shop items remain planned only.
No new campaign currency or save migration. New waves use existing 10 capsules, $1000, 10 scheduled aliens (three for boss wave), normal rules and tower unlocks. Build and device balance testing pending.

## Device feedback 0.0.17 — 01.12.2026

Dedicated APK build and pure Java smoke tests succeeded (run 46562609234). User installed and played 0.0.17, reports very enjoyable gameplay and strongly approves the initial game foundation, with improvements still to come. Main criticism: levels are too easy; possible causes identified by user are too much starting money, too weak aliens, or both. Exact levels tested and preferred new balance values are not specified. Preserve the enjoyable mechanics; next priority is difficulty/economy tuning rather than expanding Worlds 3/4. Current starting budget $1000, gun $100, ordinary kill reward $10. Proposed first isolated test (assistant suggestion, not approved): keep W1 L1 tutorial at $1000, reduce later levels to $600, then assess whether alien HP/wave composition also needs adjustment. No balance code changes made.

## Campaign design pass 0.0.18 — 01.12.2026

User requested refining existing levels rather than adding more, citing too many towers unlocked too early (useful for testing) and poor pad placement, particularly amplifier towers unable to reach neighbors. Implementation first pass: all 20 stages have explicit names, lesson, layout, pad groups, starting budget, spawn interval and wave sizes in CampaignDesign.java. Preserve approved early route assignments (L1 perimeter, L2/3 spiral, L4 double bend; L5/6 reuse double bend). Add a fourth switchback route for later stages. Layouts are reused deliberately; not 20 unique routes. Pad clusters of three with 48-unit links allow a tier-1 amplifier (54-unit radius) to reach neighbors without changing its stats. UI shows potential/active amplifier neighbors and links to buffed towers. Each stage has 9–12 pads.
Normal unlocks: after W1 L2 slow, L3 fire, L4 rocket, L5 ice, L6 electric, L7 poison, L8 time, L9 amplifier. Previously earned campaign completion remains intact; some towers temporarily unavailable on normal mode until new thresholds are met. Explicit persistent test-mode toggle in world menu makes all nine implemented towers available on any already-unlocked stage, default off, without unlocking levels or changing progression. Replays use current unlocked roster. No shop/new tower implementation.
Tutorial retains $1000 and ten enemies. Other budgets $600–750; later waves have more enemies and shorter spawn intervals, with W2 stages focused on a named trait. HP, tower damage, radius, costs and kill rewards unchanged. New layout, unlock thresholds, group placements and wave counts are implementation proposals for device testing, not final balance approval. CI tests geometry, support links, unlocks and finite simulations; do not treat these as proof every level is balanced or winnable. Device tests pending.

## World 3 design pass 0.0.19 — 01.12.2026

User requested all ten World 3 levels and research into original TowerMadness bonus maps, specifically Micro. Sources consulted: https://ameblo.jp/tower-madness/entry-10987764194.html (Micro small map, strong enemies, limited money, careful placement); https://blog-madness-capture.ldblog.jp/?p=7 (Micro strategy); https://blog-madness-capture.ldblog.jp/?p=5 (Pinball multiple entrances and central positions; Pitchfork convergent paths; Enigma concentrated fire); https://blog-madness-capture.ldblog.jp/ (map index including Micro variants and bonus-pack names); https://apps.apple.com/ge/app/towermadness/id316491616 (official update history, bonus maps in Lava, Moon and Marsh expansions). No copied coordinates or assets; original fixed-route adaptations, not reconstructions of the source maps. Actual bonus-map screenshots were not verified exhaustively. 
Ten distinct layouts are defined in WorldThree.java: Runway straight, Micro short and six pads, Gabelung three converging paths, Diagonal, Pinball-inspired dual route, Wellenbrecher zigzag, Zange separated fronts, Inseln spaced fire positions, Kreuzfeuer crossing routes, Endpunkt three approaches and elite finale. Multi-entry paths selected deterministically per scheduled alien; split children inherit their parent's path; targeting prioritizes remaining path distance. Each route ends at the existing right-hand station. Wave sizes, intervals, travel times, traits and budgets individually defined as provisional design. Clusters validated against all routes for clearance and amplifier reach; no new art, flight enemies or dynamic player-built maze routing. World 1/2 stage definitions and unlocks preserved. World 3 becomes playable after W2; World 4 remains placeholder. Nine implemented towers used; money/mystery/boomerang/mutation and shop still planned, deferred to keep this pass focused on map design. CI extended to geometry and multi-route smoke tests, not proof of device balance. 

## Enemy expansion — user decisions 01.12.2026

Rename the existing Tank enemy display name to Krieger (warrior); stats unchanged. Existing Splitter divides into two minis on death. Existing Phantom, Berserker, Healer, Regeneration, Golden and Shield are combinable traits, not separate enemy types; their implemented rules remain unchanged pending further user feedback.

Six new enemy concepts accepted for future implementation:
- Flieger: flies off the normal route / uses shortcuts. Exact routes, targetability and stats open.
- Buddler: periodically burrows and becomes temporarily untargetable. Timing and effect interactions open.
- Mutterschiff: boss that spawns mini aliens while moving. Spawn interval, count and stats open.
- Saboteur: temporarily disables nearby towers. Radius, timing and eligibility open.
- Zombie: revives once, five seconds after death; resurrection HP, reward timing and wave-completion handling open.
- Kloner: duplicates itself after a certain time; interval, clone limits, trait inheritance and stats open.

13 total base types including the seven existing types. These six are approved concepts only; no gameplay code or display rename implemented yet. Other brainstormed types (chameleon, absorber, summoner, parasite) not selected. User prefers enemy variety over investing in a level editor or excessive route variation.

## Enemy implementation 0.0.20 — 01.12.2026

User requested implementing the six accepted enemy concepts. Tank display name now Krieger; original stats preserved. New prototype stats HP/speed: Flieger 4/90%, Buddler 6/90%, Mutterschiff 45/55%, Saboteur 8/80%, Zombie 5/80%, Kloner 6/85%. Flyer travels straight from assigned portal to its station at map movement speed, all towers may hit it subject to range. Digger moves underground during the final 2 seconds of each 5-second cycle; new attacks miss, previously applied damage over time continues, time aura does not affect it underground. Mothership boss spawns up to three minis at 4-second intervals on its own route. Saboteur disables the nearest built tower within 40% radius for 2 seconds, at most once per 3 seconds; disabled towers do not attack or supply auras. Zombie revives once after 5 simulated seconds at the death location with half HP, retains permanent poison, clears temporary slow/burn/ice, reward only on final kill and wave waits for revival. Cloner creates one copy after 5 seconds with current HP, shield and traits; neither can clone again. Children count as additional enemies and retain route. New types introduced in World 3 (L1 flyer, L3 digger, L4 zombie, L5 mothership boss, L6 saboteur, L7 cloner; later mixes, mothership also in L10 final). Worlds 1/2 unchanged except name. No new sprites generated; markers/overlays are temporary. Numbers, counterplay and wave balance are provisional. Tests added for special mechanics; CI and device tests pending.

## Cryopod art integration 0.0.21 — 03.12.2026

User-selected concept 3 (blue coolant pipes) and concept 4 (pink heart special human) are cropped from the actual generated sheet and bundled as transparent WebP resources, 43x48 and 42x48 respectively (first small-size render test). Standard nine slots plus special slot ten; normal pods disappear before the special pod, which remains in slot ten until the final loss. Rendering only, no HP, collision, economy, route or wave changes. Fit sprites proportionally inside existing stations, with procedural fallback. Station and gun concepts have no final selected variant and are not integrated; gun concept selection workflow is four distinct designs before creating upgrade tiers. Build/device verification pending.

## Device screenshot 0.0.21 — 03.12.2026

User supplied a screenshot after installing 0.0.21: W1 L1 completed, 10/10 aliens, 10/10 capsules, $100 remaining; nine blue pods and one pink special pod visibly render in their intended slots. Initial on-device rendering of both assets verified. Loss order, other layouts, final visual approval and balance are not established by this screenshot. Pods look relatively small compared with the station; enlarging them and replacing the gray station frame is an assistant suggestion, not a user decision. No gameplay or asset changes made in this documentation update.

## Visual feedback and tutorial simplification — 03.12.2026

User likes the tower artwork in the latest full-level concept (image generated after the four map-theme concepts) for a first version. This is approval of the depicted visual direction, not evidence of exported individual sprites or final upgrades. User rejects the current UI look and says the human cryopods are still far too small to recognize. User proposes simplifying W1 L1 to one direct road from entrance A to the humans at B, allowing much larger readable cryopods and a redesigned HUD. Preserve nine blue and one pink last-survivor pod. Next step: full-screen gameplay concept with this simple road, new UI and larger pods, using the approved tower look. No level geometry, balance or rendering code changed by this note; exact layout and UI still to be selected/tested. Other levels unaffected.

## Full-screen tutorial concept selection — 03.12.2026

From the four A–D tutorial mockups (straight-road concepts generated after the tower-art feedback), user selected A's straight A-to-B road alignment, C's larger human cryopod size, and B's HUD/UI visual direction. Explicit rejection: towers must NOT sit on the road as depicted in the mockups; build pads and towers belong beside the road. Road itself is still too narrow, and the cryopod container/station appearance remains unsatisfactory. Preserve nine standard blue pods plus one pink final survivor; generated mockups incorrectly show twelve slots and are not literal gameplay specifications. User raises the possibility of a larger scrollable map instead of requiring everything to fit on one screen; camera/pan/zoom is under discussion, not yet an approved implementation. Proposed design: fixed HUD and controls, camera moving independently of world geometry, keep tutorial fully visible if readable, allow larger maps later. No gameplay or rendering code changed in this decision record.

## Straight-road tutorial 0.0.22 — 03.12.2026

User approved the final single straight-road gameplay mockup (portal left, wide horizontal route, four pads above and four below, large right-hand cryostation, exactly nine blue and one pink human pod, compact dark-blue icon HUD). Implemented as a new first stage, not a replacement of the old one. Global stage IDs shift by one within the existing ten levels per world: old W1 L1 is now W1 L2 (renamed Randloop), old W1 L10 is W2 L1, old W2 L10 is W3 L1, old W3 L10 is W4 L1. Total 31 implemented of 40. Original stage geometry, enemies, waves and tower balance preserved through source-world/source-level mapping; unlock thresholds shift by one, gun remains available from the beginning. Save revision 2 increments prior cleared progress by one for returning players (new tutorial counted complete for those who already won at least one old stage, replayable; fresh installs start at zero); pending legacy boss migration shifts as well. Stage 4 is the shifted boss gate.

New tutorial uses a single straight path (38,180) to (386,180), road width 50, eight pads on two rows with adjacent 48-unit pairs, one wave of ten standard aliens, $300 starter budget and 12 s base travel time (provisional design choices). Generated approved frame/portal/pad artwork cropped into an alpha WebP atlas; baked pods removed from frame and original approved cryopod sprites drawn independently and about twice the visible linear size in the prior first-level screenshot. Road/terrain/border scenery and HUD are programmatically recreated, not a baked screenshot. Fixed icon/numeric HUD and dark-blue game controls apply to all playable stages; menus and tower sprites are not yet replaced. Settings icon omitted rather than adding a nonfunctional control; camera/scrolling deferred. Automated tests expanded for all 31 levels, pad clearance, special pod last, new tutorial victory and stage/progress mapping. Final build and device visual/balance checks pending.

## Reference-player balancing — 03.12.2026

User wants automatic playthroughs and adjustable parameters: excellent play should win comfortably/feel overpowered, small mistakes still permit wins, imperfect play creates meaningful challenge and comeback opportunities. Exact desired win rates and difficulty curve are not yet approved. First benchmark is W1 L1. `tests/TutorialBalance.java` uses the real LevelOne simulation with ordinary progression (gun only), enumerates every affordable opening tier layout and evaluates four deterministic follow-up policies (none, early build-first, upgrade-first, late build-first) with spending checks every 0.5 simulated seconds. Selects reference by win, surviving pods, deepest and mean enemy route progress, then cash. This is the best strategy within the tested policy family, not a proven global optimum over all timed actions. 100/90/80/70/60/50/25 are per-decision probabilities of following the reference recommendation; errors omit an action or substitute a different legal action, 80 seeded runs per non-100 profile. They are experimental execution profiles, not validated human skill percentages. Report win rate, full rescue rate, mean pods and deepest progress; do not infer player skill or dopamine from simulation alone. The fixed 50 ms simulation step approximates the Android frame loop. No in-game testing mode added; no live balance values changed. Per-run optional isolated parameters: start budget, standard HP, alien count, reward, travel time, spawn interval. Run with six arguments in that order or without for baseline plus five trial configurations. CI logs include the benchmark and a baseline/runtime consistency check. APK version remains 0.0.22. Device tests needed, particularly the actual tutorial and UI.

## Tutorial hard-mode balance 0.0.23 — 03.12.2026

User requested a Dark Souls-like fair challenge: excellent play should dominate, near-excellent play comfortably win, and weaker decisions create pressure. The previous actual Java CI report (run 47214944088) showed 80/80 wins and full rescues even at 25% decision adherence; best reference stopped every alien within 5.4% of the route. Six preliminary combinations did not produce enough challenge. An additional approximate gun-only JavaScript parameter scan (144 configurations, 40 sampled executions per profile for eligible candidates, different PRNG than Java) identified a promising candidate: $250 budget, 5 HP, 24 standard aliens, 9s travel, 0.75s spawn interval, unchanged $10 reward. Approximate scan estimated full rescue for best plan, 97.5% wins at 90% adherence and 75% wins at 25%; this is NOT the actual engine result, and does not yet meet a steep loss-rate target. Implemented this candidate for W1 L1 only as first hard-mode tuning pass, not an optional separate mode. Other aliens/levels, turret stats, economy reward, art and progression unchanged. No real-player difficulty or dopamine conclusions. The actual engine benchmark now compares previous 0.0.22, the new default, and four neighboring variants. Smoke tests require full rescue with a documented opening and reinvestment, plus defeat without defense. Real Java CI and device tests pending; further adjustments based on actual results and player feedback. Version 0.0.23.

## Blind random difficulty target — 03.12.2026

User wants blind random play to rescue at most one human. Since random decisions can coincidentally reproduce an optimal plan, the proposed measurable acceptance gate is mean surviving pods <=1 and at least 90% of random runs with 0–1 pods; maximum and full-rescue rate also reported, not hidden. Strong random benchmark spends all affordable starting money on uniformly random legal build/upgrade actions, then chooses a random legal investment every 0.5s, without strategic knowledge, deliberate waiting, selling or reference-plan hints. It is distinct from the 25% reference-adherence profile. Added 512 seeded blind runs for each named setup, and exact-engine screening of 120 parameter combinations (budget, HP, count, spawn, reward; travel fixed 9s), with full-rescue reference requirement, route-depth filter, 90% adherence tests and independent 512-run blind validation for up to eight finalists. Proposed additional gates: >=95% wins and >=9 mean pods at 90% adherence. No new tuning values committed by this benchmark change; 0.0.23 candidate remains. Results and whether targets can coexist are pending, not guaranteed. If target cannot be reached with ordinary gun-only parameters, investigate placement asymmetry, investment trade-offs or additional mechanics rather than intentionally crippling the random policy.

## Extreme sensitivity benchmark — 03.12.2026

User requested independent 0.1x/10x parameter stress tests in a table. New test-only gun damage multiplier (normal runtime remains 1). Dedicated pure Java workflow runs `TutorialBalance extremes`: baseline and 14 one-variable extremes (HP, gun damage, starting cash, kill reward, enemy count, speed, spawn rate). HP floor 1, count rounded to 2, speed/spawn rate inversely change the corresponding times. For $2500, reference uses 257 sampled/maximal starting layouts and four policies rather than exhaustive search; other rows use existing enumeration. Report reference survivors, 80 seeded runs at each of 90/80/70/50%, 512 blind runs. No live tuning or APK version changes. Previous 120-combination search had no passing finalist; the pure Java tests succeeded but subsequent APK build hit Maven HTTP 429. Keep sensitivity tests independent of Android dependencies.

## Scarce-economy experiment — 03.12.2026

User proposes meaningful purchase consequences through smaller kill rewards plus stronger aliens. Test, not final balance approval. New `TutorialBalance economics` screens 180 exact-engine combinations: budgets 200/225/250/275/300, HP 5/6/7, rewards 2/4/6/8, spawn intervals 0.65/0.75/0.85, fixed 24 aliens, 9s travel and original gun prices. Full-rescue reference required; shortlist by random survivors, 90% adherence success and distance reached. Top ten validated on independent seeds (512 blind, 160 per error profile), plus direct reward-only comparisons against v0.0.23. Proposed goal: full rescue before 55% route depth, >=95% 90%-profile wins and >=9 mean pods, <=1 mean blind pods and >=90% blind runs with 0–1 pods. No live parameters changed; if no candidate qualifies, consider making purchase decisions more distinct rather than increasing difficulty indiscriminately. Existing benchmark has limitations: only four follow-up policies, no selling, error profile not calibrated to humans.

## Scarce-economy tutorial release 0.0.24 — 03.12.2026

User approved applying the best tested economy candidate to W1 L1. Starting budget $300, standard HP 6, kill reward $6 (previously $250, 5 HP, $10); 24 aliens, 0.75 s spawn interval, 9 s travel unchanged. Only the tutorial changes; other levels keep their original HP/rewards, prices and geometry. Actual engine economics CI 47217994963 candidate 1: best 10/10, deepest 51.7%, independent 160-run profiles mean pods 90% 9.29 (150/160 wins), 80% 8.73, 70% 7.38, 50% 4.96; 512 blind runs mean 1.729 pods, 357/512 with <=1 pod. User approved despite strict blind target not yet met. Runtime smoke test now checks the new parameters, full rescue with best found strategy, actual $6 kill reward and unchanged W1 L2 standard HP/reward. Baseline benchmark reads live reward; named historical comparisons remain fixed. APK CI/device verification pending.

## Campaign-wide difficulty calibration — 03.12.2026

User corrected scope: all 31 playable stages should have approximately the same challenge as the approved W1 L1, not only the tutorial. Existing paths, enemy identities, wave count, tower unlock progression and prices retained. Added independent per-stage tuning (starting budget, normal/golden reward, proportional alien HP including children, traversal time, nonboss wave-size factor) plus a separate test runner `CampaignBalance` using real engine and normal unlocks, multiwave play, twelve tower preference/upgrade strategies, actual route coverage, blind legal purchases and imperfect decisions. Searches 24 configurations per level plus fallback, compares baseline, independently validates shortlisted candidates with 80 seeds per good/blind profile. The 10-enemy former first level may need a larger regular wave (24) so that one lucky kill does not guarantee victory. No runtime values changed in this setup commit; calibration results must be reviewed before activation. Reference is a limited heuristic, not a proof of global optimality or human difficulty. No selling or actual touch timing simulation. Selection target approximates W1 L1 (10 optimal, >=9 at 90%, blind about 1.73 or less). 

First calibration run 47219603424 completed: 29/30 non-tutorial stages had a full-rescue reference; Micro (ID 23) had none. IDs 2/3/4/5/7/8/10 require further search because blind survival remained high; ID 6 included in refinement due to high deepest route fraction. Second pass adjusts travel and regular wave size, explores smaller/larger budgets and HP, preserves boss counts. No live tuning yet.

## Campaign-wide release 0.0.25 — 03.12.2026

Activated independently tested parameters for all 30 non-tutorial stages. W1 L1 retains approved 0.0.24 balance. Source: successful calibration runs 47219603424 and 47219889415. Every selected configuration rescued 10/10 in actual-engine reference play. The chosen values preserve map and enemy variety. Tuning is fixed per level, not dynamic difficulty adjustment. Below are calibration sample means (not guaranteed human outcomes). Blind >2 remains at global IDs 2 (6.65), 3 (2.41), 4 (5.8), 7 (2.77), 23 (6.4). Strict blind target <=1 is not universally reached; early stages and Micro especially need more work. Release validation runs on independent seeds. Boss HP hint now uses scaled actual HP. Tests of isolated special abilities explicitly use unmodified parameters. Version 0.0.25; no artwork changes.

| Global ID | Budget | HP multiplier | Kill reward | Travel multiplier | Regular wave multiplier | 90% pods | 50% pods | Blind pods | Deepest |
|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| 2 | 350 | 2.5 | 4 | 1 | 3.2 | 9.68 | 7.4 | 6.65 | 0.941 |
| 3 | 275 | 2.5 | 4 | 0.8 | 1 | 9.48 | 6.75 | 2.41 | 0.973 |
| 4 | 550 | 1 | 6 | 0.6 | 1.5 | 9.63 | 8.5 | 5.8 | 0.813 |
| 5 | 550 | 2.5 | 6 | 0.6 | 1.5 | 9.89 | 6.73 | 1.58 | 0.312 |
| 6 | 550 | 2.5 | 4 | 0.6 | 1.5 | 9.55 | 7.73 | 0.79 | 0.625 |
| 7 | 275 | 1 | 6 | 1 | 1.5 | 9.79 | 8.58 | 2.77 | 0.959 |
| 8 | 450 | 2 | 4 | 0.6 | 1.5 | 9.88 | 7.5 | 1.2 | 0.398 |
| 9 | 550 | 2 | 6 | 1 | 1 | 9.96 | 8.58 | 1.76 | 0.664 |
| 10 | 450 | 1 | 4 | 0.6 | 1.5 | 9.92 | 9.08 | 1.37 | 0.512 |
| 11 | 700 | 1.5 | 6 | 1 | 1 | 10 | 9 | 1.68 | 0.819 |
| 12 | 650 | 1.5 | 4 | 1 | 1 | 10 | 8.93 | 1.38 | 0.562 |
| 13 | 650 | 2 | 6 | 1 | 1 | 10 | 8 | 1.56 | 0.531 |
| 14 | 550 | 1.5 | 4 | 1 | 1 | 9.95 | 9.1 | 1.15 | 0.43 |
| 15 | 550 | 1.5 | 6 | 1 | 1 | 9.85 | 7.8 | 1.8 | 0.568 |
| 16 | 325 | 1 | 6 | 1 | 1 | 9.86 | 8.15 | 1.59 | 0.691 |
| 17 | 650 | 2 | 4 | 1 | 1 | 9.95 | 8.3 | 1.46 | 0.484 |
| 18 | 600 | 1.5 | 6 | 1 | 1 | 10 | 8.25 | 1 | 0.513 |
| 19 | 700 | 1.5 | 6 | 1 | 1 | 10 | 9.45 | 1.69 | 0.731 |
| 20 | 600 | 1.5 | 6 | 1 | 1 | 10 | 8.18 | 1.78 | 0.495 |
| 21 | 475 | 1.5 | 6 | 1 | 1 | 9.64 | 7 | 1.53 | 0.779 |
| 22 | 350 | 1 | 4 | 1 | 1 | 9.71 | 6.9 | 1.2 | 0.336 |
| 23 | 550 | 1 | 6 | 2.1 | 1 | 9.86 | 9.2 | 6.4 | 0.801 |
| 24 | 650 | 1.5 | 6 | 1 | 1 | 10 | 8.1 | 0.74 | 0.761 |
| 25 | 500 | 1.5 | 6 | 1 | 1 | 9.65 | 5.68 | 0.18 | 0.682 |
| 26 | 650 | 1 | 6 | 1 | 1 | 10 | 9.55 | 1.61 | 0.827 |
| 27 | 650 | 1.5 | 6 | 1 | 1 | 9.21 | 4.1 | 0.44 | 0.585 |
| 28 | 550 | 1 | 4 | 1 | 1 | 10 | 8.98 | 1.69 | 0.258 |
| 29 | 425 | 1 | 4 | 1 | 1 | 9.69 | 6.43 | 0.71 | 0.348 |
| 30 | 600 | 1 | 4 | 1 | 1 | 10 | 8.23 | 1.11 | 0.419 |
| 31 | 750 | 1 | 6 | 1 | 1 | 10 | 9.53 | 1.48 | 0.728 |

Standalone project; does not replace the Androidbaze root build target.
Build from the repository root with installed Android SDK 35 and JDK 17:

```sh
bash gradlew -p games/YunoTower assembleDebug
```

APK output directory: `games/YunoTower/build/outputs/apk/debug/`.
Dedicated debug APK workflow: `.github/workflows/yuno-tower-debug.yml`. Build and device test of signing-fixed 0.0.6 confirmed; 0.0.9 build succeeded; 0.0.14 build and device tests pending.

CI signing note: v0.0.5 and v0.0.6 artifacts were independently signed because the original cache path was never saved. Both APK v2 signatures and content digests were verified, but their certificates differ. Android cannot install one as an update to the other. The CI now explicitly generates/caches a debug-only key and verifies each APK; a one-time clean install may be necessary when migrating to the new key. Cache retention is not guaranteed; no release signing key is stored in this repository. Device install confirmed on signing-fixed 0.0.6; cache save succeeded, reuse in a later build confirmed for 0.0.9; in-place update remains unverified.
