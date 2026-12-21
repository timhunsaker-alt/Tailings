# Progress

Newest first. Releases: 0.1.0 (2026-11-19, the first), 0.2.0, 0.2.1, 0.3.0 and 0.3.1 (2026-12-10); what each holds is in [CHANGELOG.md](CHANGELOG.md). Backlog Wave 1 below is on its branch, not yet released. The full status, including stand-ins, is [docs/ROADMAP.md](docs/ROADMAP.md). How the systems work is [docs/DESIGN.md](docs/DESIGN.md).

## Every Minecraft 26 line, groundwork (2026-12-20, branch `multiversion`; plan `MULTIVERSION-PLAN.md` in the workspace root)
Tim's choices (popups 2026-12-20): every 26 line (26.1.x, 26.2, 26.3, 26.4.x) from this one codebase through a small compatibility layer,
26.4.x first, then 26.2 and 26.1.x; full suites on all four lines at each release. The same switch as Wildcatter's (its master,
`e9b80ceb`); no line but 26.3 builds yet.
- **`versions/<line>.properties`** holds each line's Minecraft, NeoForm, Fabric API and NeoForge versions; gradle.properties holds none of
  them now. A line is compiled against its newest patch (26.1.2, 26.2, 26.3, 26.4.1) and declares the whole line: NeoForge
  `[26.4, 26.5)`, Fabric `~26.4`.
- **`-Pmc=26.4`** (settings.gradle) picks a line; with no `-Pmc` the build is 26.3 and names its jars as before. With it, the jars are
  `tailings-<loader>-<version>+<line>.jar`. An unknown line stops the build with the list of lines.
- **`common/src/mc26_x/java` and `/resources`** are compiled beside `common/src/main` for that line only, and the loaders get them with
  the rest of common's sources. For now each holds only `McLine` (the line's name); code that differs between lines will go beside it.
- **Wildcatter:** `wildcatter_version` stays one number in gradle.properties, and the jar comes from Wildcatter's GitHub release.
  Each line will need Wildcatter's jar for that line (`0.x+26.4`), and the release layout for those is not settled yet.
- **Checked:** the plain build passes with 276 unit tests (main's 275 and `McLineTest`), and both loaders' jars hold exactly main's files,
  byte for byte, plus `McLine.class`. `-Pmc=26.3` gives the same files under the new names (only the manifest differs). 26.4, 26.2 and
  26.1 compile common against their own Minecraft and stop on the errors the plan lists.
- **Full suites on 26.3 (2026-12-20, `53aca3de`, against Wildcatter 0.11.1):** NeoForge, all 327 game tests pass. Fabric, the whole client
  suite passes (45 min), and so does the `visual` scene, which runs only when named.
- **Still to do for the other lines:** the changes themselves, the test code, the Fabric and NeoForge parts. NeoForge declares
  `[<the build's NeoForge>,)`, so a 26.1.x jar built on 26.1.2's NeoForge would not load on 26.1 or 26.1.1's NeoForge (beta only): to be
  settled in the 26.1.x step.

## Backlog Wave 1 (2026-12-17, branch `backlog-wave1`)

Approved by Tim on 2026-12-17; builds against Wildcatter 0.11.1.
- **The dozer on the coarse-ore stockpile** merged from `dozer-stockpile` (its film scene left out); its three choices are accepted.
- **By-products** (full-recovery.md, 4c): cobalt is 1.28 % of pentlandite, the Handbook of Mineralogy's analysis from Sudbury, not an
  unsourced 3 %; a rhenium item is 1 kg *(proposed)*, about ten molybdenite concentrates. Real shares times ten stays, named as a game
  scaling (`ByProducts.GRADE_SCALE`).
- **Hoppers take whole items only** under the filter, the electrowinning bank and the dry mill's separators. Loose nuggets wait in the
  part; another mineral's go back into the cake when a whole item needs their stack, so the output cannot jam; FULL means a whole item
  waits (flotation-bank.md). Fifteen minerals have no item to pack into (uraninite from a heap on tuff, `Mineral.packs`): a hopper
  still takes their nuggets, and the loose ones give way to them. A review found that the first build kept those in for good.
- **Selector labels:** the six kinds of device with a HAND / OFF / AUTO selector answer Wildcatter's overlay while the Selector Key is
  held. A plant part with nothing to command has no selector now; it stepped one that did nothing.
- **The rope shovel on its outlet's PLC points** (p5-big-machines.md, 32): RUN is its AUTO; RUNNING, a pulse a pass, POWER and HAND back.
- **`pit_switch_house` steadied:** it times the trip from the relay's own measurements. The relay itself still counts the time since the
  solve before its first reading over the pickup, so it can trip up to one solve (about 0.15 s) early: a question for Tim.
- **Docs:** README, VISION, ROADMAP and the closed questions brought up to date; Timbers' request filed in ROADMAP's Ideas.
- **Not done here:** the lined cell counting thick slurry rightly; it waits for a Wildcatter release.
- **Tests (2026-12-17):** `build` passes for both loaders with all 274 unit tests (new: `ByProductsTest`, `FilterCakeTest`). Targeted
  NeoForge scenes, three runs, all passed: 44 on what changed and 24 on the plant round it, then 40 of them again at once with the
  server 419 ticks behind. `pit_switch_house` passed in all three; in the busy one the relay tripped 19 ticks after the overload, the
  early trip above. Not run: the full NeoForge suite and any Fabric client scene, so the new labels have not been looked at in a client.
- **Tests after the review (2026-12-17):** `build` passes with all 275 unit tests, and 28 targeted NeoForge scenes on hoppers, the filter,
  the dry mill, the leach, the by-products and the smelter. The new scenes `hopper_every_nugget`, `hopper_heap_tuff` and
  `hopper_heap_sandstone` fail on the code before the fix.
- **Full suites (2026-12-17, at `fb51dd5e`, on Wildcatter 0.11.1):** NeoForge 327 of 327 (326 of Tailings' own and vanilla's `always_pass`),
  `pit_switch_house` among them; the Fabric client's plain run passed in 47 min, then `visual` with all 15 of its checks. Not run: the
  named-only `hifix` (the dozer's stills) and `crusher_perf`, and a run against Wildcatter's own Wave 1. Merged into main 2026-12-20 (Tim,
  popup: "Merge all three"), local only.

## 0.3.2: Wildcatter's 12,000-node limit, on Wildcatter 0.11.1 (2026-12-17, branch `release-0.3.2`)

- **The fault:** `RailBlockEntity.tooBig` and `RectifierBlockEntity.tooBig` compare with Wildcatter's `Tuning.MAX_CIRCUIT_NODES`, a constant
  javac copies into Tailings' own classes. 0.3.1 was built against Wildcatter 0.10.2, so it carried 4,000 whatever Wildcatter it ran with.
  Built against 0.11.1 it carries 12,000. Wildcatter 0.11.1 is the minimum in `fabric.mod.json` and `neoforge.mods.toml`, so the number
  cannot be higher than the Wildcatter it runs with. If Wildcatter moves the limit again, Tailings has to be built again.
- The other Wildcatter constants copied in (`CONTACT_OHMS`, `TRANSFORMER_X_OVER_R`, `GAS_JOULES_PER_M3`) are the same in 0.10.2 and 0.11.1.
- **Keys:** Minecraft 26.3's new key numbers need no change here. The ore sorter's, the pit panel's and the cab's screens read no key
  themselves; Minecraft's own Tab, Enter, Space, inventory key and Escape work them.
- **Tests:** NeoForge `track_long_fed` (5,031 rails in one line on one rectifier, a locomotive's 74 kW at the far end); Fabric client
  `keys` (the three screens by key presses alone).

## The gyratory and the haul truck on camera (2026-12-10, branch `visual-crusher-truck`)

Visual and sound only (Tim, 2026-12-10, for Shorts): throughput, recipes, power and inventories are unchanged.
- **Gyratory:** the bowl is open (tools/models/pitline.py `ring`), and the mantle is drawn as a cone leaning 2.5 degrees about a pivot
  low in the shell. The lean goes round at the eccentric's 150 rpm (2.5 a second) without the mantle turning, about 20 times the real
  lean, so the head swings about 20 cm. While fed, fragments of the rock it crushes drop into the throat and shrink. The server sends
  the feed's share of rated throughput (in tenths) and its rock's block, on change, at most every 2 s.
- **Crusher particles** (`CrusherEffects`, client): the rock's block particles at the pinch, a dust plume over the bowl and fines
  under the discharge, from the synced state. They follow the feed, fade from 16 to 64 m, halve at Decreased and stop at Minimal, with
  40 a tick for all crushers together.
- **Crusher sound:** its loop also plays while powered and empty, at 40 % volume and 0.82 pitch.
- **Camera shake:** within 6 m of a running crusher's body; off with `cameraShake=false` in `config/tailings-client.properties`. It
  uses NeoForge's ViewportEvent and, on Fabric, Tailings' first mixin (`CameraShakeMixin`).
- **Haul truck:** the drawn body eases in and out of its 13 s tip, while the server's timing stays the same. Two telescopic hoist
  cylinders are drawn by the renderer (`PitVehicleRenderer.hoist`), and the load draws back toward the tail as it thins.
- **Truck effects** (`TruckEffects`, client): the carried rock's particles off the lip while load falls; chunks tumbling off the tail
  in their own block's texture; and a dust puff where the first of it lands. There is a new loop, `truck_hoist` (Ludo), while the body
  rises or lowers.
- **Tests:** Fabric client scene `visual` checks and films each state (crusher off, powered and empty, powered and fed; truck idle,
  dumping, lowering). `crusher_perf` times frames with eight fed gyratories.

## The dozer on the coarse-ore stockpile (2026-11-28, branch `dozer-stockpile`)

A bug found while planning the dozer short: the track dozer could not work the stockpile (stockpile rock stopped its blade, and it
laid muck the feeders do not draw). It now takes stockpile rock with its crushed rock and lays it back as stockpile rock while its
blade holds nothing else (`PitLoad.crushed`, saved as `blade_crushed`); cutting the pile's toe, the slope rolls into the cut. Scene
`p7_stockpile_doze`: 34-35 % live after the draw-down, 41-49 % after twelve pushes. Decisions in docs/questions/dozer-stockpile.md.

## Tim's answers on the smelter: the tankhouse on Wildcatter's rectifier, concentrate feed tags (2026-11-22, branch `tankhouse-rectifier`)

The tankhouse is a Wildcatter DC cell load (72 cells, 20.5 kA, 21.6 V) driven by a Wildcatter 4.16 kV rectifier set against it; its own
motor is the 45 kW electrolyte pumps. `smelter_tankhouse` and `smelter_line` run it on a rectifier on a gas set stepped up to medium
voltage. Tailings' molybdenite and scheelite concentrates are in Wildcatter's `#wildcatter:molybdenite_feed` and `scheelite_feed` (the
moly roaster's new hopper, Wildcatter branch `scheelite-hopper`). Decisions 18-19 in docs/questions/copper-smelter.md.

## The copper smelter line, and the by-product plant's feed (2026-11-22, branch `copper-smelter`)

Spec [docs/copper-smelter.md](docs/copper-smelter.md); decisions [docs/questions/copper-smelter.md](docs/questions/copper-smelter.md).
- **The by-product plant's feed (bug):** the filter packed pentlandite, molybdenite, cobaltite and platinum into concentrates that
  were never registered, so the by-product plant never got pentlandite or molybdenite. The four are now registered, and every
  concentrate of a Wildcatter mineral crafts one for one into it. Scenes `byproduct_pentlandite`, `byproduct_molybdenite`,
  `filter_scheelite`.
- **Concentrate to metal:** a concentrate dryer against the pressure filter, a small flash smelting furnace (silica sand, pipeline
  gas, its off-gas as burner gas to Wildcatter's acid plant), a Peirce-Smith converter (its slag back to the furnace), an anode
  furnace, an anode casting wheel (400 kg anodes) and an electrorefining tankhouse (72 cells, 20.5 kA; 57.1 kg cathodes). A blast
  furnace melts a cathode to two copper ingots. 1.68 t/h of copper; the line pays 97.5 % of it.
- **The shortcut:** in a new world (rule `copper_shortcut`) the filter pays its copper straight out at 85 %, a sold concentrate's
  share; existing worlds are unchanged.
- **Tests:** unit `SmelterTest`; NeoForge `smelter_shortcut`, `smelter_dryer`, `smelter_furnace`, `smelter_furnace_stops`,
  `smelter_converter`, `smelter_anodes`, `smelter_tankhouse`, `smelter_acid`, and `smelter_line` (thickened concentrate to cathodes
  and an ingot, every motor on three gas generator sets, two stepped up to medium voltage; the copper balances to the gram).
- **Quest:** "Concentrate to metal", milestones `smelter_running` and `cathode_pulled`.
- **Known gaps:** no slag cleaning, oxygen, anode scrap or slimes;
  continuous (not batch) converting; no client screenshot yet (the client was in use).

## Shorts batch 4: the TBM, rock to concentrate, the hoist (2026-11-21, branch `films-batch4`)

Drawing fixes so the machines read on camera (decisions in [docs/questions/films-batch4.md](docs/questions/films-batch4.md)): the
TBM's cutter wheel turns while it cuts and muck rides its conveyor gantry; the SAG and large ball mills' shells turn; tank and column
cells draw froth; the X-ray sorter's pieces ride its belt and leave it to product or waste; a skip pours into the headframe bin.
NeoForge scenes `sag_mill_moves`, `ball_mill_large_moves`, `tank_cell_froth_moves`, `column_cell_froth_moves`, `xrt_sorter_moves`;
client films `TAILINGS_ONLY=batch4` with `BATCH4_SET=tbm|ore|hoist` (real time, 2880 x 1620, a readout card in the middle 9:16).
- **Known gaps:** the TBM has no thrust figure; its bore is square; the skip's load still counts into the bin at the rest's end.

## Finishing Wave B for the trailer (0.2.1, 2026-11-20, branch `finish-0.2`)

The Wave B slope gaps closed (decisions 18-27 in [docs/questions/dragline-hand-control.md](docs/questions/dragline-hand-control.md)):
slides run block by block at 6 m/s, drawn by never-saved slide entities while the pour service sets every block; a failing bench
creeps three metre steps with its prisms, cracks keeping pace with the clock; the 2 m taper; a wrecked dragline tips into the cut over
3 s; a buried bucket; machines caught in the run-out (wrecked if buried over half their height, else pushed and BLOCKED); hand dumps
load trucks. New scenes `slope_slide_flow`, `slope_runout_trucks`, `slope_bucket_buried`, `slope_creep_steps`, `dragline_hand_truck`;
unit test `SlideMotionTest`. The four client films re-shot for the trailer (real time, 1920 x 1080, clean view, 3 s caption room).
- **Known gaps:** the survey station's chart screen (it reads out in chat); the run-out's catches and a vehicle's BLOCKED are not
  saved; wedge and toppling failures; walking by hand.

## Wave B: the dragline by hand, highwall and spoil failures (2026-11-19, branch `spec-dragline-hand`)

Spec approved by Tim 2026-11-19 (every question on its recommendation). Built: hand control of swing, drag and hoist with real
inertia and rope geometry, the job handing over and back; the world rule `slope_failures` (off in every world) with highwall and spoil
failures by Culmann's wedge and spoil limits, cracks, prisms, a survey station on the PLC, slides poured into the cut, the dragline
wrecked or GROUND GONE; Ludo art and sound. 19 unit tests, 16 NeoForge scenes, 4 client films. Not built: see ROADMAP, Known gaps
(Wave B lines) and questions/dragline-hand-control.md 10-17.

## Wave A: Tim's answers of 2026-11-19 (2026-11-19, branch `wave-a`)
Tim's answers (B4-B6 and the C items, recorded under each entry in `docs/questions/`); decisions taken building them in
[docs/questions/wave-a.md](docs/questions/wave-a.md). Every decision file is now accepted or answered: nothing waits on Tim.
- **C4, copper:** a copper ore block counts 14 ingots (3.5 / 7 / 10.5 / 14 through copper nuggets); a copper ingot counts 400 / 14 kg,
  so the block's 400 kg of copper, its density and its X-ray reading are unchanged; a copper nugget is a ninth of an ingot.
- **C6, the charger:** 80 % of its receptacle's rating from Wildcatter's plug type (19.95 kW on L22-30, 17.7 kW on IEC red 32 A).
- **C13:** the TBM cab's course buttons do nothing (and grey out) while it drives, and standing follow the PLC's rule; a sorter side
  takes every variant of its ore (deepslate too).
- **The DMS medium** from Wildcatter's ferrosilicon 75 bag and iron: 64 bags; the placeholder recipe is gone.
- **C15, the blasthole drill as four parts (2026-11-19):** four big parts in Wildcatter's materials (`tools/models/drill.py`):
  `drill_crawlers` 7 x 2 x 10 (its block entity `BlastholeDrillBlockEntity`: reel, pattern panel, PLC answers), `drill_deck` 7 x 4 x 15,
  `drill_mast` 3 x 20 x 3 and `drill_dust_collector` 2 x 3 x 3, placed by `pit.BlastholeDrillLayout` (`BlastholeDrillLayoutTest`). Built
  and checked as the rope shovel (NOT BUILT naming the part, NO CABLE); GO lifts them into the existing `BlastholeDrillEntity`, electric
  only, carrying its pattern, hole count and DONE; STOP finishes a hole SHORT and sets the parts down where it stands. Every drill on a
  cable answers its outlet's machine points as the dragline (RUN as GO on its rising edge, RUN off at the end of the hole, RUNNING, DONE,
  CYCLES a pulse a hole, POWER). The drill item still places the whole drill. Spec: open-pit-p3-blasting.md, "As built: four parts".
  NeoForge scenes `pit_drill_built`, `pit_drill_parts_run`, `pit_drill_plc` pass, with all of PitBlastGameTests and PitBigGameTests
  (25 required tests passed); `build` passes. Client scene `pit_drill_parts` (TAILINGS_ONLY=pit_drill_parts): the four parts standing,
  lifted, drilling a 1 x 3 pattern on its cable, set down. Run in the Fabric client: DONE, 3 holes at 438 kW on its cable, set down as its parts; film
  fabric/build/scene-videos/pit_drill_parts.mov, screenshots tailings-pit-drill-parts-{standing,lifted,drilling,done,set-down}.
- **C23, C25, art and sound:** art and sound pass (C23, C25, 2026-11-19). The last script-drawn texture, the stockpile block's, is now Ludo art, cropped to
its middle so its stones stay a pixel or two across at 16 px. Eleven new Ludo sounds replace the borrowed ones: the gyratory, rock
breaker, SAG mill, large ball mill, cyclone feed pump, tank cells, X-ray sorter, hoist, the drill's rotary head, the dozer moving,
and a wailing blast siren in place of the raid horn. The pebble crusher keeps the cone crusher's loop, since it is one. NeoForge
scenes now check each part sounds its own loop while it works. The client scenes p7_line, xrt, pit_blast, p7_flotation and
pit_dry_stack listen for them. 25 Ludo credits.
- **Time scale:** the paste cure follows Wildcatter's world time scale; Tailings' rules are on the World Rules screen and a new world
  takes what was chosen there.
- **Milestones** `stamp_mill_running`, `dry_mill_running`, `dms_running`: the stamp mill, zircon and ferrosilicon quests now have one.
- **The two dragline scenes** that failed together (`dragline_cycle`, `pit_pour_dragline`): a block of the cast now and then rolled
  off the 90 m bench (the settle rule's rolls share the level's random source with the other scene); the bench is 96 m. 8 of 8
  paired runs pass.
- **Scenes:** NeoForge `tbm_cab_course_held`, `sorter_any_variant`, `dms_fesi_recipe`, `rules_on_world_rules_screen`,
  `paste_cure_time_scale`, `quest_stamp_mill_milestone`; `battery_charge`, `dms_split`, `dry_mill_split` and `quests_valid` check
  more. Unit tests in `MillingTest`, `FlotationTest`, `BatteryTest`, `HaulTest`, `PasteFillTest`. Client shot `world_rules`.
- **Release:** 0.1.0, the first public release (C26); the legacy blocks ship in it and go in the next.

## The crushers and apron feeders move (2026-11-19, branch `plant-motion`)
For the PLC belts short: the jaw crusher's flywheels and swing jaw, the gyratory's mantle head and drive coupling, and the pans of
the primary apron feeder, the reclaim feeder and the dump's apron feeder move while the part's motor runs, and stop where they are
when it stops (`client.PlantRenderer`, speeds in `plant.PlantMotion`; the parts left out of the still models). The server sends
`moving` to clients. Decisions in [docs/questions/plant-motion.md](docs/questions/plant-motion.md). NeoForge scenes `jaw_moves`,
`gyratory_moves`, `apron_feeder_moves`, `primary_apron_moves`, `reclaim_feeder_moves`; the belts short's world takes re-filmed.

## Every machine pours (2026-11-18)
Tim: all earthmoving equipment uses the truck's pour. One service, `pit.Pouring`, hosted by every pit machine (`PitVehicleEntity`:
synced, saved, finished at once if removed for good); the truck now uses it too. The dozer's reverse spill, crest push and CARRY
overflow pour in short, small pours (its CUT windrow stays instant); the dragline's bucket pours from 4 m over the spoil in 1 s;
the wheel loader and shovels, which only dump into trucks, draw each bucket pouring into the body. A wrecked truck, blasts and the
plant's chutes stay instant. Scenes `pit_pour_dozer`, `pit_pour_dragline`, `pit_pour_loader`; `dragline_cycle` and
`pit_dozer_push` wait for the pour to set. Client shots `dozer`, `dragline`, `loader` in `pit_pour` (POUR_SHOTS picks shots).
  **The full server suite passes, 243 required tests** (3 new), in one run; `build` passes.

## Flowing dumps (2026-11-18)
Tim's trailer-review note (2026-11-17), his choice "flowing muck, then sets"; spec open-pit.md, Pouring; branch `flow-dump`.
- **The pour:** a haul truck's load (100 t and ultra) leaves the tail from 35 % to 65 % of the body's lift (about 4 s and 6 s), drops
  off the lip, runs at 2.4 m/s over the ground and the pile as one wet sheet, and sets rim first; the pile is let go far
  enough behind the tail that none of it lies under the body. The cells are the settle rule's, found
  when the pour starts with the cells on their way held (`Loose.next`, `Loose.rest`), so the pile is the instant tip's: same blocks,
  same mass, 37°. Blocks set in the rule's order, so none sets on liquid. Into a hopper or the gyratory's pocket the load is counted
  at the start (refused, none leaves the body) and drawn pouring in. Dispatch counts the whole load.
- **Drawn on the client** (`client.PourRenderer`): one smooth glossy sheet in the load's texture, slumping at its rim, and a ribbon off the lip; the body's load thins.
  Dust off the lip and at the landing, `muck_tip` every 2.5 s of the pour.
- **Robust:** the pour is saved with the truck (unloaded, it carries on; past its time, it sets on its first tick back); removed
  for good, it sets at once. The dozer, dragline, blasts and a wrecked truck still place at once.
- **Scenes:** NeoForge `pit_pour_ground`, `pit_pour_pile`, `pit_pour_hopper`, `pit_pour_cut_short` (new); `pit_berm` and
  `pit_loadout_haul` now wait for the pour to set. Client film `pit_pour` (TAILINGS_ONLY=pit_pour).
  **The full server suite passes, 237 required tests** (233 before, 4 new), in one run; `build` passes.

## Milestones for the rest of the pit (2026-11-14)
Tim's answers on the quest book (plan `/Users/timhunsaker/.claude/plans/elegant-swinging-starfish.md`, section 4); decisions in
`docs/questions/quests.md` (1-8 marked with his answers, 9-11 new, decided on recommendation). Requires Wildcatter 0.8.1; the dist jars are
rebuilt on it.
- **Four new milestones** (`quest.Milestones`): `tailings:gyratory_running` (the gyratory crushing into its surge pocket),
  `tailings:shovel_running` (the rope shovel hoisting its dipper through the face on power), `tailings:leach_running` (the leach tank
  leaching tails with acid), `tailings:pit_energised` (a pit switch house outlet live on a trailing cable).
- **The chapter:** the gyratory, leach, cabled pit and rope shovel quests ask for their milestone alone, as the dragline quest does.
- **Scenes:** NeoForge `quest_gyratory_milestone`, `quest_shovel_milestone`, `quest_leach_milestone`,
  `quest_pit_energised_milestone`; `quests_valid` checks the chapter's eight keys.
  **The full server suite passes, 233 required tests** (229 before, 4 new), in one run; `build` passes.
- **Known gaps:** the stamp mill, zircon and ferrosilicon quests are item tasks only (no milestone; they have one since wave A,
  2026-11-19); the book's text is English only.

## The quest chapter, on Wildcatter 0.8.0 (2026-11-14)
Wildcatter 0.8.0's quest book takes a chapter from each mod (Wildcatter `docs/quests.md`). Plan:
`/Users/timhunsaker/.claude/plans/elegant-swinging-starfish.md`, "Tailings chapter"; decisions in `docs/questions/quests.md` (8,
decided on recommendation).
- **Requires Wildcatter 0.8.1 (was 0.8.0).**
- **The chapter** `data/tailings/wildcatter_quests/open_pit.json`, "Mine and mill" (order 110, after Getting started), 11 quests:
  stamp mill and hand screen; the crusher line; grind and float; leach the tails; zircon for the chlorinator; ferrosilicon and dense
  media; the gyratory; the cabled pit; drill and blast; the rope shovel; the walking dragline. Each needs the Wildcatter quests whose
  products it is built from (Iron, Start a motor, MV switchgear, Sulfuric acid, Chlor-alkali, Coke ovens, Cables, Ammonia). Five small
  hand-made rewards; none past the plastic gate.
- **Milestones** (`quest.Milestones`, through Wildcatter's `QuestEvents.milestone`): `tailings:crusher_running` (a jaw or cone
  crushing), `tailings:flotation_running` (the flotation bank or a pit tank cell floating), `tailings:blast_fired` (a shot done, at the
  blasting machine), `tailings:dragline_running` (the dragline working a cycle or walking on power).
- **The zircon compat:** `tailings:zircon_concentrate` is in `#wildcatter:zircon_feed` at 56.25 kg of zircon an item, so Wildcatter's
  chlorinator takes it by hopper (Tim's answer 9; it waited on Wildcatter, which 0.8.0 has).
- **Scenes:** NeoForge `quests_valid` (every chapter passes Wildcatter's `QuestRules.problems` with Tailings loaded: 10 chapters, 68
  quests), `quest_crusher_milestone`, `quest_flotation_milestone`, `quest_blast_milestone`, `quest_dragline_milestone`,
  `quest_zircon_feed`.
  **The full server suite passes, 229 required tests** (223 before, 6 new), in one run; `build` passes.
- **Known gaps:** the gyratory, ferrosilicon, leach, zircon, cabled pit and rope shovel quests are item tasks only (no milestone; the
  gyratory, leach, cabled pit and rope shovel have one since, above); the book's text is English only, as Wildcatter's chapters are.

## Tim's answers 10 and 13 on P5-P7, and main merged in (2026-11-10, branch `p5-big-machines`)
Main merged in (gaps2, Tim's answers, the per-world rules); answers 10 and 13 built. Decisions in `docs/questions/p6-dragline.md` #3
and `p7-pit-line.md` #11 and #33.
- **The merge:** conflicts kept both sides (the XRT sorter's REVERSE point stays in its branch ahead of the pit line's points; the
  scene registration takes main's rule batches with P5-P7's lists, ticks and padding). P5-P7's scenes run in the new world with main's
  rules on and pass there; none needed a rules batch.
- **A hollow dragline house (answer 10):** `Machine.hollow()` leaves the machinery house's closed inside (2,970 cells that drew
  nothing) out of its footprint: 2,790 pieces, 11,880 fewer block states. The model tool leaves out the same cells.
- **One empty model for every big part (answer 10):** `build.py` now shares `<part>/empty.json` among the empty pieces of every part
  of more than one cell: 13,604 piece models deleted, 67 empty models added; 31,644 model and blockstate files to 18,107, 96.2 to
  63.7 MB. All 67 parts draw the same boxes before and after in every facing; the 103 previews are byte for byte the same.
- **Reclaim (answer 13):** the draw-down stands steeper than the pile (`Settle.DRAW_DOWN_RISE`, 45 degrees over a run): three close
  feeders draw 33 % of the pile (41 % before), one 20 % (26 %). Muck and the pile's own slopes are unchanged.
- **Tests:** `DraglineTest` (the hollow footprint), `PitLineTest` (the draw-down rule); `p7_stockpile_live` asks 25-35 %.
  Full server suite: **all 223 scenes pass** in one run (205 of P5-P7 and 18 from main), with `build`; this run measured 34.2 % and
  21.0 %.

## P7c: pit flotation and the tails (2026-11-10, branch `p7c-pit-flotation`)
Built while Tim was away on the draft spec `docs/multiblocks/pit-flotation.md` and ROADMAP's plan; decisions in
`docs/questions/p7-pit-line.md` (#33-#44; #33, #36, #37 and #40 most need Tim). Five new parts; the small plant and existing worlds
behave as before (the P4 thickener's stage now takes its rate as an argument, with the same numbers). With P7a-c the pit line runs
from truck to concentrate.
- **The model tool:** Tailings' `build.py` exports a part marked `share_empty` with one empty model for all its empty cells; the 45 m
  thickener is 2,146 piece models (3.8 MB) instead of 12,150. All 20 existing modules regenerated byte-identical before and after.
- **Built:** the `conditioning_tank_large` (90 kW), eight-cell rows of `tank_cell` (160 kW each; 35/15/8/5/4/3/3/2 % of the block's
  floating mineral cell by cell, 75 % in all), the `column_cell` cleaners (rougher concentrate 20 % to 30 %, their water back), the
  `flotation_blower_large` (400 kW at the medium-voltage tier, ten cells by Wildcatter's air tubing) and the `tailings_thickener_large`
  (45 m, 55 kW; 60 % underflow to the lined cell, water back). The existing concentrate thickener and filter pay the row unchanged. AIR
  and TORQUE on the PLC.
- **Art:** five models in Wildcatter's materials (`tools/models/pitflotation.py`). No textures drawn, no Ludo credits.
- **Scenes:** NeoForge `p7_tank_row`, `p7_row_short`, `p7_no_air`, `p7_tails`, `p7c_parts`; unit tests `PitFlotationTest` (7) and
  `MachineTest`. The Fabric client film `p7_flotation` (`TAILINGS_ONLY=p7_flotation`), filmed and passing: the row's eight cells all
  floating, two columns, the concentrate thickener and filter paying 23 nuggets, the 45 m thickener sending 15 t into a lined cell, all
  force-run.
- **Full server suite:** all 205 scenes pass (200 before P7c), in one run; `build` passes with 215 unit tests. The model lint now reads a shared empty piece's one variant.

## P7b: the SAG mill line (2026-11-10, branch `p7-pit-line`)
Built while Tim was away on the draft spec `docs/multiblocks/sag-mill-line.md`; decisions in `docs/questions/p7-pit-line.md` (#20-#31;
#21 and #27 most need Tim). Five new parts; a part may now have two motors. Nothing in an existing world changes. P7c (pit flotation)
is not built: its plan is in ROADMAP (#32).
- **Built:** the `sag_mill` (two 4.1 MW pinion motors; grinds 1,000 t/h at its 83 t normal charge; OVERLOAD over 120 t, the weigher
  10 % back), the `pebble_crusher` (pebbles to gravel; bypassed, the SAG 15 % slower), the `ball_mill_large` (two 5.25 MW pinions; the
  underflow), the `cyclone_feed_pump` (a 54 % cyclone feed) and the `cyclone_cluster_large` (150 µm; fines slurry at 35 % with its
  assay; PRESSURE on the PLC). WEIGHT on the mills.
- **Art:** five models in Wildcatter's materials (`tools/models/sagline.py`). No Ludo credits.
- **Scenes:** NeoForge `p7_sag_grind`, `p7_sag_overload`, `p7_pebble_off`, `p7_cyclones`, `p7b_parts`; unit tests in `PitLineTest` (10
  in all) and `MachineTest`. The Fabric client film `p7_line` (`TAILINGS_ONLY=p7_line`), filmed and passing: an ultra
  tips 363 t of copper ore into the gyratory's pocket, the gyratory crushes it up a 60 m heavy belt onto a 1,500-block pile, three
  reclaim feeders draw it at the weigher's 1,000 t/h up to the SAG, and the SAG line classifies 71 t in the 90 s, all force-run.
- **Full server suite:** all 194 scenes pass (180 before P7; one run lost `pit_dozer_cut` to a timeout under load, a flake seen in
  the P4 branches too, and it passed alone and in the rerun).

## P7a: the primary gyratory, the coarse-ore stockpile and its reclaim (2026-11-10, branch `p7-pit-line`)
Built while Tim was away on the draft spec `docs/multiblocks/primary-gyratory-stockpile.md`; decisions in
`docs/questions/p7-pit-line.md` (#1-#19; #11 and #14 most need Tim). Nothing in an existing world changes: new parts, a heavy belt and
the stockpile block.
- **Built:** the `gyratory_pocket` (400 t, trucks tip in) on the `gyratory_crusher` (450 kW, 2,400 t/h to crushed) on the `surge_pocket`
  (500 t) over the `primary_apron_feeder` (3,000 t/h); boulders every 200 hard blocks and the `rock_breaker` (30 s); the
  `heavy_belt_conveyor` and `heavy_conveyor_drive` (355 kW; drives by length and lift; 1 in 3); the `stockpile_head` and
  `stockpile_rock` (a real pile by the settle rule, its slopes rolling in over a feeder); the `reclaim_feeder` (500 t/h) and the
  `belt_weigher` (RATE, SETPOINT, TOTAL; the feeders share its setpoint; 10 % back on OVERLOAD). Medium-voltage motors on the world's tier.
- **Art:** nine part models and the heavy belt in Wildcatter's materials (`tools/models/pitline.py`); `stockpile_rock_placeholder` is
  drawn by script. No Ludo credits.
- **Scenes:** NeoForge `p7_gyratory_tip`, `p7_gyratory_bridge`, `p7_stockpile_cone`, `p7_stockpile_live`, `p7_stockpile_one`,
  `p7_reclaim_rate`, `p7_heavy_belt`, `p7_primary_line`, `p7a_parts`. Unit tests `PitLineTest` (7) and `MachineTest`.

## Phase 0

Multi-loader skeleton, CC0, CI, and the plain-Java recovery ladder (25/50/75/95%). Merged in pull request 1.

## Phase 1

Hand-cranked stamp mill, hand screen, shaking table, and magnetic separator. Country rock, the 27 Wildcatter ores, and vanilla iron, copper, and gold have size items and mineral lists. Gravity and magnetic concentration pay 50%. Nine Tailings nuggets craft into one mineral item. Iron and gold use the vanilla nuggets. Merged in pull request 2.

## Phase 2

True-size crushing circuit and flotation bank on Wildcatter motors. Fines are the mill product. A full bank pays the 75% route for sulfides and for vanilla copper and gold. Lime is calcined calcite. Merged in pull request 4.

## Phase 3

Moving tunnel drill with chunk tickets, stone-default lining, quench tank, smooth 1-in-2 ramps, and a pause when the muck buffer is full. Haulage is a rectifier, a locomotive entity, cars stored on the rail, a dump, lights, and block signals. Textures and the locomotive and car models are in. Merged across pull requests 5 through 9. There is still no Field Manual.

## R1: safety fixes (2026-11-05)

The first wave of realigning Tailings with Wildcatter, after a review found it far from Wildcatter's patterns. R1 fixes only what damages worlds or leaks load:
- **Chunk tickets.** One `tailings:runner` ticket, refreshed by running machines and timing out on its own, replaces the global force-load.
- **The drill** no longer leaks an entity, and it no longer overwrites blocks when it moves: it stops as "blocked".
- **Trains** no longer do disk reads or block updates every tick, and keep their cars through a turnout. A turnout is now fed at all: the rectifier skipped switches.
- **Reagents** no longer jam the tank.
- **Plant machines and the drill** drop their contents however they are removed.

`./gradlew build` and `:neoforge:runGameTestServer` (15 scenes) pass.

## R2: specs in Wildcatter's format (approved by Tim 2026-11-05)

The three draft specs are rewritten in Wildcatter's format, and the drill-and-haulage spec is split in three, giving five specs:
- `crushing-circuit.md`;
- `flotation-bank.md`;
- `tunnel-boring-machine.md`;
- `haulage.md`;
- `dump-station.md`.

`docs/multiblocks/README.md` indexes them. The design choices made with Tim are in ROADMAP (R2).

The slurry the plant puts on Wildcatter's steel pipe needs a Wildcatter change, proposed in Wildcatter's ROADMAP Ideas. No code
changed.

## Live client scenes, and what they found (2026-11-06)

A Fabric client game test now builds scenes in a real game and films the game window (Tim's request; part of R7 brought forward):
`parts`, `train` and `tbm`. The first run found four bugs the server scenes had missed, all fixed:
- `flotation_cell` and `dump_station` were still in the pickaxe and stone-tool tags, so since R3 those tags failed to load, taking vanilla's
  mining rules with them; R3's newer parts were not in them at all. `registers` now checks the tags load and every part is in them.
- on the flat the floor kept dropping past the target Y, a staircase of flat pieces (an old bug: the tests drove only a block or two).
- unfed track could not be solved (its joints are too stiff for the solver's tiny leak): each rail now has its insulators' 1 Mohm leak to
  earth. `traction_unfed` covers it.

## R8: sound (2026-11-06)

Tim asked for machine sounds. Sixteen new sounds from Ludo, two reused from Wildcatter ([docs/sound.md](docs/sound.md)). 49 game test scenes pass and the client scenes check each sound starts, with one steady loop per machine. Nobody has listened to them together yet, so the levels are a first guess.

## R7: testing and art (2026-11-06)

Every spec now has a filmed client scene. Three things turned up that the server scenes could not show, all fixed: a full train never left a moving gantry; the cab's screen had no slot outlines and ran off its panel; and the name of a missing part never reached the player. 48 game test scenes pass, and all the client scenes. The models stay as they are. R is done; what is left before phase 4 is a survival playthrough.

## R6c: the gantries (2026-11-06)

Pump, reel and conveyor gantries ride the twin track behind the machine, coupled in order. The conveyor loads the cars behind its tail, trains stop short of it, and a missing gantry or the cable's end stops the machine. 47 game test scenes pass; both drives are filmed with the gantries. R6 is complete; R7 is next.

## R6b: the contraption (2026-11-06)

The TBM's parts lift into one entity when it starts, glide into each cut, and line behind themselves, pitched on the decline. It sets down on the flat or parks on the decline; it can be dismantled and ridden. 40 game test scenes pass; the flat and decline drives are filmed.

## R6a: the TBM's real parts, as blocks (2026-11-06)

The one-block cab is gone; the machine is what tunnel-boring-machine.md draws:
- cutterhead, segment erector, main beam with the cab at its tail, track layer and cable junction, true-size parts with real models;
- the cab checks they stand in order and names what is missing, and draws 1 MW at 4.16 kV through the junction;
- each advance cuts the face, moves every part one block on, then places the ring behind the erector and the floor and twin track
  behind the track layer, with gravel ballast under all track;
- 1 in 2 only, and broken lining does not leak (Tim's answers);
- until R6b it drives flat only.

**Tests:** `TunnelDrillTest` rewritten (the two-phase advance, the decline coming down behind the machine, a waiting ring across a
save); game tests `drill`, `drill_pause`, `drill_blocked` rewritten for the whole machine; new `tbm_built`, `drill_retired`.

## R5b: the traction rectifier on Wildcatter's DC solver (2026-11-05); R5 done

The track carries real DC power, as haulage.md says (Tim's choice: a Tailings source on Wildcatter's solver):
- the traction rectifier is a 250 V source behind its 2 % internal resistance, with a DC breaker that trips at 1.25 times its
  rating for a second; its 480 V draw follows the trains;
- every rail and switch is a length of conductor rail on Wildcatter's circuit, so the volts fall along a long line;
- each locomotive is a DC load drawing what it uses through the rail under it, and its power, so its speed, follows the volts;
- lights and signals follow whether their rail is fed.

**Tests:** `TractionTest` (the rectifier's sizing); game tests `traction_dc` (a 14 t train climbs the decline at about 1.2 m/s while
the rectifier's amps rise), `traction_trip`, `traction_far`; `haul` reads the track's volts.

## R5a: trains as entities (2026-11-05)

Every locomotive and car is an entity, and trains glide along the rails as haulage.md says:
- the track is read from the rails themselves, so trains run the flat, through thrown switches, and down and up the 1-in-2 decline;
- speed follows power over force (2.06 m/s for a locomotive alone up the decline, 0.34 m/s loaded), 1 m/s down the rack, 3 m/s on
  the flat, 0.3 m/s² either way;
- place vehicles on the rail; cars couple within reach; run, hold and reverse the locomotive by hand; at the end of the track a
  train waits and reverses;
- signals, the dump station and the drill's loading point hold it; track broken under it derails it;
- old worlds' trains, stored on the rails, become entities;
- every rating is in `haul.Haul`.

**Tests:** `TrackTest`, `TractionTest`; game tests `haul`, `train_runs`, `train_turnout`, `train_decline`, `train_derail`,
`train_harm`, `train_migrate`, and `dump_station`, `dump_waits`, `train_tickets` rewritten for entities.

## R4c: the dump station (2026-11-05); R4 done

The dump station runs as dump-station.md says:
- the pocket takes each tipping car's whole load, up to one 10-car train; a car it cannot take holds the train (Tim's decision);
- the apron feeder draws a stack a second to the sorter;
- the sorter's sides are set by clicking them with a rock item, and one side as waste; each type goes into the ore bin on its side;
- each ore bin feeds the belt under it, into the crushing circuit.

From train to ingots the plant now runs as the three specs say.

**Tests:** `HaulTest` (the sorter's sides); game tests `dump_station` (both cars tip on the move; copper to its bin, cobble to
waste; a full copper bin reads FULL) and `dump_waits`; `haul` updated for the pocket.

## R4b: flotation to items (2026-11-05)

The flotation circuit runs as flotation-bank.md says, on steel pipe:
- the conditioning tank doses the reagents per tonne of feed (copper sulfate only for sphalerite);
- the bank, with its blower, floats 75 % of each floating mineral to concentrate and sends the rest to tails;
- the thickener and pressure filter turn the concentrate into items: nuggets, nine packed into the ladder's item, so a block of
  copper ore still pays 3 ingots;
- the tails go to a new `tailings_pond_placeholder` (Tim's decision) until Phase 4d.

R3's flotation shortcut, `Concentrator` and `PlantPlan` are gone.

**Tests:** `FlotationTest` (the split, the cake, reagents by the tonne); game tests `flotation` (3 ingots, the rest of the copper in
the pond) and `flotation_stops` (NO AIR, NO REAGENT, a full pond, tails with nowhere to go).

## R4a: the crushing circuit (2026-11-05)

The crushing circuit runs as crushing-circuit.md says, on Wildcatter v0.3.0's assayed slurry:
- every part runs on its own motor at its share of 50 t/h; no controller and no shortcut;
- dry rock moves in kg on belt runs, each driven from its head end (7.5 kW each 30 m), with lumps drawn on the belt;
- grizzly, jaw, screen and cone in closed circuit; sand onto the ball mill;
- the ball mill and cyclones at a 250 % circulating load, with water from Wildcatter pumps; mill discharge and fines slurry on
  steel pipe, each carrying the rock's mineral assay;
- the ore bin feeds the belt under it.

**Tests:**
- `CrushingRatesTest` (rates, Bond's law, drives, slurry water, rock loads, assays);
- game tests `crushing_circuit`, `bin_feeds`, `belt_drive` and a new `not_built`; every scene now has padding and its chunks
  loaded, as the true-size parts reach past the test's own chunk.

## R3: big parts and real models (2026-11-05)

Every static machine in the R2 specs is now a Wildcatter big part with a real model:
- crushing: grizzly, jaw, screen, cone, conveyor drive and belt runs, ball mill, cyclones;
- flotation: conditioning tank, flotation bank, blower, thickener, filter;
- dump station: ramp, pocket, apron feeder, ore sorter, ore bins;
- the traction rectifier.

Each part has:
- one item that fills its real size, with the ghost outline;
- pieces that break together;
- real collision;
- its motor box on the west face of its main cell.

The models come from `tools/models/`, using Wildcatter's tool and materials.

The plant keeps running on the old shortcut until R4 (Tim's choice). A line forms from parts joined by touching or driven belt runs.

**Tests:**
- `ModelLintTest` and `MachineTest`;
- game tests `part_break`, `not_built` and `terminal`;
- the crushing, flotation and haul scenes rebuilt on whole parts.

`./gradlew build` and 18 NeoForge scenes pass.

## R9: real vehicle length (2026-11-06)

Tim chose real length. `Haul.carOffset` and `tailOffset` replace the one spacing; `tools/models/vehicles.py` makes the boxes and skins. The longer locomotive left the first car outside the old five-row chute, which only the filmed `haul` showed, so the chute is 13 rows and `tbm_train_loads` covers it on the server. 50 NeoForge scenes pass; `train`, `dump`, `haul` and `hand` were filmed.

## R10: the playthrough, and G: the spiral bank (2026-11-06)

`Playthrough.java` plays the mine in a real world; `spirals` films the new part. Tim saw the first attempts die: the scene dug the pit under the player, who fell in, and the locked test window sat on the death screen. The player now goes to spectator first, and the scene fails if they die. The mean tick was 12 ms with six generators and the whole plant running. Bill of materials in `playthrough-bill.txt`: about 3,700 copper ingots, 2,100 iron, 1,000 steel and 1,300 plastic sheet, mostly cable and busway. 51 NeoForge scenes pass.

## Phase 4a to 4c (2026-11-06)

Spec: docs/multiblocks/full-recovery.md. `FullRecoveryRates` holds the shares and is unit-tested to 95 % and 4 items for both routes. NeoForge scenes `full_recovery`, `leach_no_acid`, `byproducts`, `heap_leach`: 55 pass. The filmed `recovery` scene and 4d follow Wildcatter v0.4.0.

## Phase 4d (2026-11-06)

Tails to Wildcatter's lined cell on v0.4.0, the pond retired as a legacy part, scenes `tails_to_cell` and `cell_breached`. The playthrough now covers the top rung, the cell and real pumped water.

It passed on 2026-11-06 in 15 minutes on Wildcatter v0.4.1, the release with the solver fix: 0 unsolved circuits, 0 trips, mean tick about 18 ms late in the run, 3 ingots at the main filter, 3 nuggets at the scavengers' filter, 5 at the cells, 3.3 t in the cell. On v0.4.0 the same run stalls, as two generators never close their breakers. One run on v0.4.1 died early when a creeper killed the player placing parts in the pit, so the playthrough now runs on peaceful; it says so in its staged list.

Three things it found that scenes did not: that solver failure (probably also the old "busway onto the rectifier" gap, which has the same symptom; not re-tested); the blower refusing a scavenger bank, hidden by force-running; and the water pump leaving the flotation set no margin to start the bank.

## Phase 4e: selective lead-zinc flotation (2026-11-07)

Spec: docs/multiblocks/selective-flotation.md. Tim said yes on 2026-11-06, and chose that a plain bank fed both loses the zinc it floats. `plant.Selective` holds the logic and is unit-tested; a slurry's assay carries the held-down sphalerite as its own entry, so no Wildcatter release was needed. New: `activation_tank`, `zinc_sulfate`, a BULK or SELECTIVE setting on the conditioning tank. NeoForge scenes `selective_float`, `selective_no_reagent`, `no_activation_tank`, `bulk_loses_zinc`, `bulk_one_mineral`; a force-run film `selective`.

The playthrough does not build this circuit. It was rerun on the change and pays the same on its copper feed.

## Wildcatter 13i: PLC signals (2026-11-07)

Wildcatter's Phase 13 ends here. Plant motors, the sorter's gates, mine switches, block signals and the TBM's cable junction are devices on Wildcatter's control cable (DESIGN.md, "PLC signals"). NeoForge scenes `plc_plant`, `plc_switch`, `plc_signal`, `plc_tbm_go`: 66 pass.

The playthrough now runs the mine from a PLC. A large CPU on a staged deck, with 2,076 cells of control cable to 37 devices, runs a generated structured-text program: it starts the eight generators, then each machine downstream first, one a second, then sends GO to the TBM. Nothing is started by hand. It passed on 2026-11-07 in 16 minutes on Wildcatter 0.5.1: 0 unsolved circuits, mean tick about 9 ms, 3 ingots at the main filter, 3 nuggets at the scavengers' filter, 5 at the cells, 3.2 t in the cell, the TBM 35 blocks down the decline.

Two things it found: a GO through the junction skipped the cab's own start (heading and origin), so the machine read NOT BUILT (fixed, `plc_tbm_go`); and Wildcatter 0.5.0's cable walk stopped after about 1,600 cables, reaching 26 of the 37 devices (fixed in Wildcatter 0.5.1).

## Open pit P1: loose ground, the haul truck, the truck dump, the wheel loader (2026-11-09)

Spec `docs/multiblocks/open-pit.md`, approved 2026-11-09; Tim's P1 answers: soil goes to dumps, and the truck dump is separate parts.
DESIGN.md, "The open pit (P1)".

- **The settle rule** (`mine.Settle`). The first way written, a 1-in-3 chance for a block to creep past a single step, measured 43
  degrees, and 1 in 2 the same; creeping every time flattened piles to 12. It is now a look-ahead: a block rolls on where resting
  would leave a step of 2, or 4 up in a run of 4 columns. 2,000 blocks tipped at one point stand at 36 degrees (`SettleTest`).
- **The truck** drives on the server from the rider's keys, by `pit.PitDrive`: loaded up a 10 % road it settles at 3.24 m/s (11.7
  km/h), as the spec's formula gives; the retarder holds it to 15 km/h down one (`PitDriveTest`). It steps up a block, and stops
  at a 2-block wall (`pit_truck_drive`).
- **The truck dump.** The bumper first stood 1 m: the model tool clips a collision box to the part's cells, and a truck steps up a
  block, so it drove over it into the hopper (found by `pit_hopper`). The wall is now 12 x 5 x 2 so the bumper's 1.5 m collides.
  `pit_hopper`: backed up with the movement keys, the truck stops at the bumper with its tail over the hopper; 54 t of cobble goes
  in as 20 bank blocks, sand is refused, a full hopper reads FULL, and the apron feeder draws it to the sorter's bin.
- **The loader** fills a 91 t truck from a sand face in 5 passes of 12 blocks (19.2 t a pass, the 13th block would pass its 20.4 t)
  (`pit_loader_soft`); reads "hard rock: blast it first" at stone (`pit_loader_hard`); digs ten blocks of muck to exactly 20.25 t
  (`pit_loader_muck`).
- NeoForge scenes: **74 pass** (66 before, 8 new).

- **The filmed scene** (`pit`, Fabric client, 2026-11-09). A player rides the loader and fills the truck with the jump key in five
  passes (0, 20.3, 40.5, 60.8, 81.0, 91 t), backs it to the bumper with the movement keys (it reaches 3 m/s in reverse and stops at
  z 16, its tail over the hopper), and tips it in: the feeder and sorter put 12 copper ore and 20 cobble in the bin. The second
  truck tips 40 t of sand on the ground, 25 blocks in a heap behind its tail. The screenshots found two things:
  - **The cabs were blind:** the window pixels were opaque, so from the seat the driver saw only the cab's inside. They are now clear
    (the cutout drops them), and from the loader's seat the plant and the truck show through.
  - **What a hopper leaves:** the hopper takes whole bank blocks of each ore, so after a 91 t tip 4.6 t stays in the body (2.0 t of
    copper ore, 2.6 t of cobble), and the body is drawn full. Tim chose (2026-11-09) that the hopper keeps it: what is under a block of
    each ore stays in the hopper and the next load makes it up, and the truck comes away empty (`pit_hopper` checks 55 t in, 1 t
    kept, then 1.7 t more makes the 21st block).
  - The scene itself first failed for its own reasons: it was built below a flat world's floor, it held entities that their chunks had
    reloaded as new ones, and its key presses were shorter than the server's tick. All three are fixed in the scene.

## Open pit P2a: survey, self-driving trucks, the self-running loader, diesel and the fuel bay (2026-11-09)

Spec `docs/multiblocks/open-pit.md` ("P2 decided with Tim", "P2a as planned"), numbers approved 2026-11-09. DESIGN.md, "The open
pit (P2a)".

- **What building it changed in the plan** (each in the spec, marked proposed where it adds a number):
  - **Turning round:** a truck reaching the stake before an end mostly faces the end, so it cannot back straight in. It now turns
    round in the open at that stake (about 25 m) until its nose points away from the end, then backs in, as on a dump's turning
    area. Laying the road out as a Y is no longer needed.
  - **Steering on a look-ahead point** 15 m on along its lane: steering for the far stake's lane point left trucks off their lane
    for most of a leg, and two trucks going opposite ways stopped for each other (found writing `pit_one_way`).
  - **One-way legs:** a truck waits 40 m short of the leg (not at the stake, where it blocked the truck coming off the leg); only a
    truck going its way is kept 50 m behind (an oncoming truck counted too, and both stopped); obstacles are looked for along the
    path it is steering for, as far as the next stake.
  - **Backing in** follows the line from the turn stake to the end (the first try came off the turn 2.4 m wide and caught the
    loader's side, and stopping there counted as arriving); stuck 5 m or more short of the stake for 30 s it stops and says so.
  - **At a DUMP POCKET** it backs on up to 3 m past the stake until the bumper stops it: with the stake 2.5 m short of the bumper
    the hopper was out of reach of its tail, and it tipped on the pad.
- **Diesel:** flat out the truck burns 201 L/h (`PitP2aTest`); 5 s of driving burns under 0.28 L, and parked with nobody in it
  nothing (`pit_fuel_burn`). A whole filmed haul cycle used 3 L of the truck's 1,100 and 6 L of the loader's 1,500.
- **The haul** (`pit_truck_haul`, server, about 2 minutes of game time): backs 40 m to the self-running loader, is loaded in five
  passes, climbs the 9 % ramp loaded at 5-6 m/s, turns round at the turn stake, backs to the bumper, tips 33 blocks into the hopper,
  and drives back.
- **The filmed scene** (`pit_haul`, Fabric client): the same cycle with the camera on the truck. Its stills show it backing beside
  the loader and loaded, on the ramp full, tipping over the bumper into the hopper, and going back empty past the stakes. The film's
  first run ended before the truck came back: the scene's own loop was too short (fixed).
- NeoForge scenes: **83 pass** (74 before, 9 new).

## Round wheels and the films again (2026-11-09)

Tim: "make the wheels round as possible and redo the videos, the screen was asleep". Each pit wheel is now its own group on its axle,
built of 1/16 m slices following the circle (`tools/models/pit_vehicles.py`), with hub and nuts, turned by the distance rolled
(`PitVehicleEntity.rolled`, from the synced speed on the client). The first film showed see-through gaps in the loader's wheel: the
slices share one texture rectangle and use different corners of it, and the unpainted corners were transparent; the rectangles are
now painted solid. Rail wheels: eight-sided at 4 px (`tools/models/vehicles.py`). Both pit scenes were filmed again with the display
kept awake (`caffeinate -dimsu`).

## Open pit P2b: the haul dispatch office on the PLC (2026-11-09)

Spec `docs/multiblocks/open-pit.md` ("Haul roads, surveying and dispatch", "P2b as built"). Built while Tim was away; the open
questions were decided on the best recommendation and logged in `docs/questions/p2b-dispatch.md`. DESIGN.md, "The open pit (P2b)".

- **The office** (`haul_dispatch`, 3 x 3 x 3): a `ControlDevice` with 43 points (5 a route for 8 routes, then FUEL LOW, BLOCKED,
  AUTO) and a 5 kW load on the low tier. The survey book adds a route to it; trucks on that route report once a second and read RUN.
- **PARK stakes work:** RUN off sends a route's trucks on to its PARK stake (or the next stake), where they stand with their engines
  off; RUN on sends them back to work. A stopped PLC parks the route; HAND runs it; with no power the trucks stop at their next stake.
- **What building it found in P2a:** on a straight road a truck turning round at the stake before an end comes out about 15 m to the
  side and backs in at an angle; it missed the end stake by more than 1.5 m and circled behind it for ever. A truck whose tail
  passes the end within 4 m of the line now stops there (`TruckRoute.PAST_END_ACROSS`). `pit_truck_haul` (a bent road) is unchanged.
- **Scenes:** `pit_dispatch` (spec: RUN on, the truck hauls and tips, LOADS pulses once, TRUCKS 5 mA, TONNES up; RUN off, it drives
  back to the PARK stake and stands with its engine off burning nothing, RUNNING off; RUN on, it goes back to work),
  `pit_dispatch_alarms` (FUEL LOW at 10 % and not at 50 %; BLOCKED after 30 s at an armour stand, clearing when it goes),
  `pit_dispatch_fallback` (the PLC stops writing RUN and the truck parks at its next stake; HAND runs it again; the office's power off
  stops it at its next stake with its loops at 0 mA; power back, it goes on). Unit tests `DispatchTest`.
- NeoForge scenes: **86 pass** (83 before, 3 new).

## Open pit P3: drilling and blasting (2026-11-09)

Spec `docs/multiblocks/open-pit-p3-blasting.md` (a draft decided on recommendation; "As built" at its end). Built while Tim was away;
what building it raised was decided on the best recommendation and logged in `docs/questions/p3-blasting.md` (19 decisions). DESIGN.md,
"The open pit (P3)". Compiles against **Wildcatter 0.6.0** (its emulsion matrix), from the local release folder until it is published.

- **P3b, the drill and the hole:** `blasthole_drill`, one real-size machine (decision 1: not four parts yet). Its panel sets the
  pattern; GO squares it to the grid and walks it, a serpentine, turning on the spot, tramming at 1.5 km/h, 20 s on its jacks, 1 m
  every 10 s. A drilled hole is a column of `blasthole` blocks remembering their rock (`pit_drill_pattern`: 9 holes 16 m deep through
  a granite layer); a cave stops it SHORT (`pit_drill_short`). Each collar carries the hole and shows its state by colour.
- **P3c, charging and firing:** boosters and detonators from TNT; the matrix fill point on Wildcatter pipe and the emulsion truck
  (`pit_charge`: a stock tank of matrix fills the truck at 1 t/min; it charges 3 primed holes to 828 kg at 20 kg/s and skips the
  unprimed one); stemming from cuttings or gravel, washing out, the logger's delays (`pit_prime_stem`); the blasting machine with its
  key, ARM, FIRE, siren, WAIT and PLC points (`pit_blast_plc`, `pit_blast_guard`: TOO CLOSE at 40 m, a truck on the shot stops it).
- **The shot** (`pit_blast`): a 3 x 3 pattern breaks 7,056 bank blocks to 9,408 muck blocks, 4 for 3, every quarter kept; the swell
  spills off the face; the floor under the shot is solid at grade; iron golems 20 m and 40 m off take 18 and 6. A blowout breaks the
  lower half of its box and throws 6 flyrock (`pit_blast_blowout`); a box cut heaves its swell up over the shot (`pit_blast_boxcut`);
  a hole with no booster misfires, stands in the muck, holds the next shot 30 s, stops a loader's bucket and washes out
  (`pit_misfire`).
- **What building it found:** the second hole in the front row broke sideways into its neighbour, fired 25 ms before it, instead of
  to the face, and left rock standing; a hole now breaks to its pattern's face whenever that face is in reach (decision 8). A truck
  added to the world in a tick is not in the world's entity lists until the next, so the guard's scene waits a few ticks. The spec's
  cuttings figure (3.4 m) did not follow from its own basis (12 m; decision 4).
- **The client film** `pit_blast` is written in `TailingsClientGameTest` (`TAILINGS_ONLY=pit_blast`): drill a 3 x 4 pattern, prime,
  charge from two truck stands, stem, log, fire from 60 m with the siren, then a loader digs the muck. Compiled, not yet filmed.
- NeoForge scenes: **96 pass** (86 before, 10 new). Unit tests: 100 pass (`BlastingTest` new).
## The dispatch office filmed; ground tips come away clean (2026-11-09)

- **`pit_dispatch` (Fabric client, filmed):** the office in HAND runs the route; the truck hauls to the dump point and tips (LOADS 1,
  30 t in the hour); switched OFF it drives back and parks at the PARK stake (z 71, engine off); back in HAND it goes to work.
- **Found by the film:** after a ground tip the truck was drawn full, holding the 1.2 t under a whole block of sand. A ground tip now
  goes out to the nearest whole block or quarter and the rest spills, so the truck comes away empty (`pit_truck_tip`: 30 t of sand
  is 19 blocks). Logged in `docs/questions/lead-decisions.md`.

## TBM gaps: the gantries, the trains and the machine's loose ends (2026-11-09)

Tim was away and asked for all known gaps closed on the best recommendation; the choices are in
[docs/questions/tbm-gaps.md](docs/questions/tbm-gaps.md).
- **Gantries on wheels:** each runs on a `TrainPath` along each of its two rails; a rail gone under one stops the machine, and it goes
  back on by itself when the rail is back. On the grade they now stand on their rails, half a block lower than the course's line.
- **Every car loads:** the loading point reaches a whole 10-car train, so a train indexes forward through it.
- **The trailing cable** is drawn from the reel back to the junction, and bars on the reel turn as it pays out.
- **The transformer** (4.16 kV to 480 V, 150 kVA) is a real part of the junction's circuit; the pump and conveyor draw through it.
- **The quench tank** rides the pump gantry and is lost with it.
- **The cab's screen** stays open across the lift and set-down.
- **Recipes:** steel and Wildcatter's parts for the machine and its gantries.
- **Track too long** for Wildcatter's solver (over 4,000 nodes) is dead and says so; it used to keep its last volts silently.
- **Busway straight onto the rectifier** works on Wildcatter 0.5.1 (`rectifier_busway`): the R10 gap is closed.
- **Left:** per-part boxes for the running machine (a plan in the questions file); the legacy parts are kept, as no release has
  shipped yet.

**Tests:** `GantryWheelsTest`; NeoForge scenes `tbm_gantry_derail`, `tbm_train_fills`, `tbm_quench_gantry`, `tbm_screen_follows`,
`tbm_transformer`, `tbm_recipes`, `track_too_long`, `rectifier_busway`; `tbm_gantries_decline` now checks the pump gantry on its
rails. 91 NeoForge scenes pass. `TAILINGS_SCENES=a,b` runs only those scenes. The client films were not re-shot: `tbm`, `haul` and
`hand` show the changes.

## Plant gaps: the ore plant's and dump's known gaps closed (2026-11-09)

Tim (2026-11-09): "close all known gaps", decided on the best recommendation while he was away
([docs/questions/plant-gaps.md](docs/questions/plant-gaps.md)). Each closed gap has a NeoForge scene.
- **Belts have a transit time:** rock rides at the spec's 2 m/s from where it dropped on (`plant.BeltTravel`): a 20 m run delivers in
  10 s (`belt_transit`), and the lumps are drawn on the metres the rock is riding. A run whose head end is blocked stops.
- **Feed faces are checked:** the grizzly, cone and heap pad take rock over their top, the screen and mill over their north (feed) end;
  the jaw only from its grizzly; a part beside an output face is no chute (`feed_face`). The old layouts broke the spec in three
  places, all moved to belts: the screen's oversize went straight into a cone touching it (the R3 sketch, the crushing scenes), and the
  playthrough fed the screen through its west face and from under it. The playthrough's crushing layout is rebuilt (the undersize and
  the jaw's product onto a feed belt over the screen's north end; the oversize by belt over the cone, now on the floor; the cone's
  product round onto the jaw's belt), and a server scene builds it block for block (`playthrough_crushing`) so it is proved before the
  15-minute film. Its power drops were re-planned with it and checked cell by cell for clashes; the playthrough itself was not run.
- **The screen's gravel face:** a belt on the west face of its south end takes the 6-40 mm out as aggregate, and a hopper or chest at a
  belt's head end takes rock as items, so gravel ends as `gravel_*` items (`screen_gravel`).
- **Oversize on the pocket's grizzly:** one item in a hundred tipped stays on the bars; 32 choke it; a pickaxe breaks a piece through,
  a sneaking empty-hand click lifts them off (`pocket_oversize`; `dump_station` breaks its one piece through).
- **The train waits at the signal before the dump** while the pocket cannot take its load (`dump_signal`).
- **Bulk concentrate:** lead and zinc concentrate piped into one filter pay the lead and lose the bank's zinc (`bulk_concentrate`,
  `SelectiveTest`).
- **The ore sorter has a screen** on both loaders (`SorterMenu`, `SorterScreen`; `sorter_screen`); the playthrough sets its sorter
  through it.
- **Metal in kg:** the assay counts the vanilla metals in kg, an ingot 100 kg (`CrushingRatesTest`, `BeltTravelTest`); the flotation
  and recovery scenes feed real masses.
- Kept: concentrate as mineral only, and the `fines_*` items. The waste bin's way out is written in DESIGN.md.
- NeoForge scenes: **91 pass** (83 before, 8 new). Unit tests pass. The Fabric client scenes were not run (the lead films them).

## PLC 13i: the last signals (2026-11-09)

Tim (2026-11-09): "close all known gaps", decided on the best recommendation while he was away
([docs/questions/plc-13i.md](docs/questions/plc-13i.md), with two questions for him). The three 13i lines are gone from Known gaps.
Wildcatter 0.5.1's API only (its AO4 module's `commandMa`). DESIGN.md, "PLC signals".
- **The sorter's routing:** NORTH/EAST/SOUTH/WEST TAKES, a rock code a side on 4-20 mA (code *n* at 4 + *n*/4 mA; 0 nothing, 1-38
  `Rock`'s list, copper ore 10). In AUTO on a fresh loop it overrides the screen, which comes back when the PLC stops. Found on the
  way: a gate the PLC shut stayed shut when the PLC went quiet; gates are now refreshed every tick (`plc_sorter_route`).
- **The TBM's course:** TARGET Y (-64 to 320) and FLAT LENGTH (0-400 m) on the cable junction, with read-backs. It takes while the
  machine stands, before a GO in the same scan; a target that would move floor already cut is held (`plc_tbm_course`: a flat 3 m
  drive set by the PLC over the screen's 32, holding while it drives though the PLC asks for 400).
- **Slurry readings:** LEVEL (feed tank over its hold), FLOW (out by pipe, 0-60 L/s) and DENSITY (1.0-2.0 kg/L from the product's
  solids) on every slurry part with a motor; Wildcatter's transmitters read them too (`plc_slurry`: the cyclone's flow at the tank's
  31 L/s draw, 1.28 kg/L fines, the tank backing up to full).
- Plain Java in `plant.PlcScale` and `block.stage.SlurryGauge`; `PlcScaleTest` pins the rock codes.
- NeoForge scenes: **105 pass** (102 before, 3 new). Unit tests pass. The Fabric client scenes were not run (the lead films them).

## Open pit P4: dry stack, the truck load-out, waste dumps, berms, the track dozer (2026-11-09)

Built while Tim was away on the draft spec `docs/multiblocks/open-pit-p4-dry-stack.md`, on Wildcatter 0.5.1; the choices made
building it are in [docs/questions/p4-dry-stack.md](docs/questions/p4-dry-stack.md). DESIGN.md, "The open pit (P4)".

- **P4a:** the `tailings_thickener` (15 x 5 x 15, 11 kW: tails to 60 % underflow, about 1.2 L of overflow water a kg back on a water
  pipe), the `tailings_filter` (6 x 6 x 24, 150 kW: a 15-minute batch press dropping 15 t of `dry_tails`), and the truck load-out
  (`loadout_bin`, 400 t, on `loadout_frame` over a 10 m lane; 2 t/s through its gate: a 91 t truck in 45.5 s). A truck on a LOADOUT
  route drives through the lane, is filled under the gate, leaves out of the far side round a balloon loop, and hauls to its dump.
- **P4b:** DUMP POINTs look for a crest and a berm (`pit.Crest`): a paddock on the flat, back to the berm and tip over it, or NO BERM
  (BLOCKED in dispatch after 30 s). A berm stops a truck backed by hand; one backed over a crest with no berm falls and is wrecked into
  its item and load. Ten 91 t loads at one crest advance it and the face stands between 28 and 46 degrees. The `track_dozer` (70 t,
  447 kW, on tracks): CARRY, CUT to level/5/8/10 %, RAISED; it pushes loads over a crest, pushes up berms, and stops at hard rock.
- **What building it found:** Wildcatter 0.5.1 has no thickened-tails product, so the underflow is tails slurry marked with its solids
  in its assay; the frame's cells fill the lane, so the LOADOUT stake stands at its mouth; a U-turn left a truck 25 m off a 10 m lane,
  so it loops; a 1-block berm did not stop a truck that climbs 1-block steps. The first crest scenes stood their benches on a 3-block
  slab, and tipped loads rolled under it to the world's floor: benches are now solid down to the dump's floor.
- **Scenes:** NeoForge `pit_thickener`, `pit_filter_cycle`, `pit_loadout`, `pit_loadout_haul`, `pit_berm`, `pit_no_berm`,
  `pit_over_crest`, `pit_dump_advance`, `pit_dozer_cut`, `pit_dozer_berm`, `pit_dozer_hard`, `pit_dozer_push`: **114 pass** (102
  before, 12 new). Unit tests `DryStackTest` (110 unit tests pass). The Fabric client scene `pit_dry_stack` (`TAILINGS_ONLY=pit_dry_stack`) is written and
  compiles; it has not been run or filmed.

## The playthrough runs again; pit_dry_stack filmed (2026-11-09)
- **Motors run on for 60 s** (`PlantRates.MOTOR_RUN_ON_SECONDS`, proposed) after their part's work runs out. Since belts carry rock
  in small pieces, the cone and the ball mill restarted direct on line on every few kilograms: the cone's cable burnt out and the
  mill's set tripped on overcurrent, so the filmed playthrough stalled with nothing paid. Decisions in `docs/questions/playthrough.md`.
- **The playthrough fails fast:** it checks every 30 game seconds that its cables stand, no set has tripped, and nothing reads NO
  POWER or STALLED for a minute, and it follows the TBM when it sets itself down at the end of its course. It paid on every rung in
  12 game minutes (filmed).
- **pit_dry_stack** filmed for the first time: the dozer's berm now runs past the stake across the truck's whole tail.
- **pit_dozer_cut** waits for the dozer to stop before it reads the ramp (it failed under a loaded server).
- **The haul dispatch office** registers for trucks when it is loaded, not only when it first ticks (from the P3 branch).
- 117 NeoForge scenes pass.

## Open pit P3 and P4 art (2026-11-09)

Tim was away and asked for all known gaps closed; the choices are in [docs/questions/art-p3.md](docs/questions/art-p3.md).
- Every P3 and P4 `*_placeholder` texture is Ludo art made as the art wave's (`art/source/PROMPTS.md`, `tools/process_art.py`):
  seven item icons, the blasting machine, the blasthole column and its six collars (one cuttings picture ringed in each state's
  colour), and dry tails. The drill's and emulsion truck's skins are painted by `pit_blast_vehicles.py` from the swatches, with a
  new white paint; their UVs and models are unchanged. 12 Ludo jobs, 12 credits.
- `tools/models/blast_assets.py` now writes only the block states and models; it no longer draws textures.
- Build passes; no texture a model or renderer names is missing.

## Open pit P5: the pit switch house, trailing cables, the ultra truck, the big shovels (2026-11-09)

Spec `docs/multiblocks/open-pit-p5-big-machines.md` (a draft decided on recommendation; "As built" at its end). Built while Tim was
away on branch `p5-big-machines` (from `p3-blasting`, with `main` merged in; needs Wildcatter 0.6.0 as P3 does); what building it raised
was decided on the best recommendation and logged in `docs/questions/p5-big-machines.md` (35 decisions). DESIGN.md, "The open pit (P5)".

- **P5a, power:** `pit_switch_house` (3 x 3 x 6) on the world's medium voltage, four breaker outlets with ground check, definite-time
  trips at 1.25 x the machine's peak for 1 s, an incoming breaker, a panel and PLC points (CLOSE, CLOSED, TRIPPED, AMPS per outlet). The
  `trailing_cable` (400 m reels) puts each machine on the solver behind its cable's resistance as a constant-power load: `pit_switch_house`
  reads the electric drill's 438 kW and 64 A on its outlet at 4,155 V, no diesel burnt; a load at 1.3 x its peak trips in 20 ticks, at
  1.2 x it holds; an outlet with no cable will not close. `pit_switch_house_fed` feeds a house from a real 500 kW set through a unit
  substation. `pit_cable_end`: a drill stops at CABLE END at 400 m of path, its outlet still closed. `pit_low_voltage`: on a weak feed
  a drilling drill pulls its end to 3,609 V of 4,160 and stops, LOW VOLTAGE. The drill's panel has **Electric**.
- **P5b, the ultra truck:** `ultra_haul_truck` (363 t, 2,828 kW net), the 100 t's class with its figures. `pit_ultra_haul`: up a 10 %
  ramp loaded at 11.0 km/h (9.5 to 12.2), turned round at the top, backed to the bumper, 363 t into the pit hopper (134 bank blocks).
  `pit_ultra_loader`: the wheel loader refuses it, "too high to load". Routes are surveyed for each truck's own box.
- **P5c, the hydraulic shovel:** `hydraulic_shovel` (27 t bucket; 1,119 kW diesel or 860 kW on a cable). `pit_hyd_shovel`: in AUTO it
  loads the ultra on its right in 13 passes of 27 t (351 t), then turns to the one on its left. `pit_hyd_electric`: NO CABLE until
  coupled, then it digs on 542 kW from its outlet and burns no diesel.
- **P5d, the rope shovel:** six big parts (`shovel_crawlers`, `shovel_house`, `shovel_gantry`, `shovel_boom`, `shovel_handle`,
  `shovel_dipper`); RUN on the crawlers' panel lifts them into one machine on its cable, STOP sets them down. `pit_rope_shovel_built`:
  NOT BUILT names the missing boom; NO CABLE without a cable. `pit_rope_shovel`: it fills an ultra in 4 passes (362.5 t, the last a
  part dipper), its outlet reading 3,500 kW hoisting and 600 kW the rest of the cycle, and sets down again with its cable on.
- **What building it found:** whole muck blocks (2.0 t) fill a 27 t bucket to 26.3 t, which made 14 passes: shovels now take muck by
  the quarter. A stepped 10 % ramp between stakes surveyed as blocked when the stakes' straight line ran under a step: the scene's stakes
  stand at the ramp's foot and top. With its drives stopped a machine's volts come straight back, so LOW VOLTAGE holds 10 s rather than
  hunting. Setting the rope shovel down needs the ground ahead clear for its boom.
- **Edging to the face (p3-blasting.md 21's plan):** in AUTO the loader and the shovels edge up to 5 m past their LOAD stake toward a
  face out of reach (`pit_shovel_edge`: 2 m, then a full bucket).
- **Models:** the switch house and the six parts in Wildcatter's materials (`tools/models/pit.py`); the ultra, the hydraulic shovel and
  the lifted rope shovel by `tools/models/pit_vehicles.py` in Ludo's materials (the generator now hangs groups from groups, each on its
  own hinge); the trailing cable drawn along the ground; the rope shovel's hoist and suspension ropes drawn as lines.
- **Scenes:** NeoForge `pit_switch_house`, `pit_switch_house_fed`, `pit_cable_end`, `pit_low_voltage`, `pit_ultra_haul`,
  `pit_ultra_loader`, `pit_hyd_shovel`, `pit_hyd_electric`, `pit_rope_shovel_built`, `pit_rope_shovel`, `pit_shovel_edge`: **138 pass**
  (127 with P3 and main merged, 11 new). Unit tests: 132 pass (`PitPowerTest` new). The Fabric client film `pit_big`
  (`TAILINGS_ONLY=pit_big`) was filmed once (`fabric/build/scene-videos/pit_big.mov`): the parts, the lift, 4 passes into the
  ultra (362.5 t), the ultra driving off. That run failed only its sound check (the dig sounds at the face, out of the camera's hearing:
  it now checks the dump's `muck_tip`), and it found a freshly closed outlet read 0 V as LOW VOLTAGE and held 10 s (fixed: only a real
  sag latches). Re-filmed after the fixes (below).
- **Closing the gaps (decisions 36-38):** `p3-blasting` merged again (its P3/P4 Ludo art and `main`). The three P5 icons are Ludo art
  (3 jobs, 3 credits; `p5_assets.py` no longer draws textures, no `*_placeholder` texture is left). Both haul trucks' bodies had their
  rear tyres' tops standing up through the floor, dark holes in an empty body from above: the floors now sit above the tyres on two
  rails. On faces 3 m and more each way the hazard stripes are 1 m wide and the louvres a coarse bank, so the rope shovel's house no
  longer shimmers at range. Suite after the merge and the fixes: **138 pass**, unit tests 132 pass. The client film `pit_big` was
  re-filmed after them and passed (`fabric/build/scene-videos/pit_big.mov`): the lift, 4 passes into the ultra (362.5 t), its sound
  check (`muck_tip` 4 times); the screenshots show the empty ultra's floor whole, the house's stripes and louvres steady at range.
- **Known gaps (P5):** the rope shovel's PLC points are planned, not built; the drill is still one
  machine (its parts planned); the cable is drawn straight; the rest are in ROADMAP's Known gaps.
## L2 and L3: battery locomotives and bottom-dump cars (2026-11-09, branch `l2-l3-trains`)
Built while Tim was away on the draft specs `docs/multiblocks/battery-locomotive.md` and `bottom-dump-cars.md`; decisions in
`docs/questions/l2-l3-trains.md` (20 entries; #7, #12 and #16 most need Tim's eye).
- **L2:** the `battery_locomotive` (the trolley locomotive's entity with a 58 kWh lead-acid battery, 46 kWh usable, and 2 x 22 kW: 0.20
  m/s loaded up the decline, 3 m/s on the flat) runs on any rail, fed or not, and takes nothing from a fed one. It reads LOW BATTERY
  under 20 % and stops FLAT, braked, at its floor. The `loco_battery` keeps its charge as item data; batteries swap by a click. The
  `battery_charger` (2 x 2 x 1) plugs into a NEMA L22-30 or IEC 60309 red 32 A receptacle as a 20 kW, PF 0.95 Wildcatter `DriveLoad`
  and puts 18 kW into the battery it holds, or a battery locomotive standing within 3 m; PLC points CHARGING, FULL, CHARGE.
- **L3:** the `bottom_dump_car` (the Granby car's size) drops its load through drop-bottom doors on the move over a `track_grizzly`
  under the rails beside a `dump_cam_rail`, into the dump pocket under the grizzly. A full pocket holds the train with the car over
  the grizzly, doors shut. Mixed trains dump each kind at its own station; the signal before a dump counts only that station's kind.
- **Art:** the two skins painted by `tools/models/vehicles.py` in the Ludo swatches; three Ludo item icons (3 credits); the three parts
  in Wildcatter's materials (`tools/models/trains.py`). No placeholders.
- **What building it found:** the scenes' extra forced chunks load a tick late, so their vehicles go on the track after 20 ticks (a
  10-car train placed at once coupled none of its cars); a bottom-dump train near the end of its track was braking over the grizzly.
- **Scenes:** NeoForge `battery_loco_run`, `battery_loco_climb` (7.86 kWh per 50 m measured), `battery_loco_flat`, `battery_charge` (a
  real diesel set through Wildcatter cable; 18.0 kW into the battery), `bottom_dump_on_move`, `bottom_dump_full`, `bottom_dump_mixed`,
  `train_models_l2_l3`: **125 NeoForge scenes pass** (117 before, 8 new). Unit tests `BatteryTest`, `MachineTest` (the three parts): 120 pass. The Fabric client film `battery_bottom_dump` (`TAILINGS_ONLY=battery_bottom_dump`) passes and is filmed: four cars of
  copper ore and cobble dropped on the move at up to 3 m/s, doors open over the grizzly and shut past it, 1,268 items in the pocket.
- **The film found:** its first layout set the charger across the track and ended before the last car reached the grizzly.

## L1: ventilation of the drive (2026-11-09, branch `l1-ventilation`)
Built while Tim was away on the draft spec `docs/multiblocks/ventilation.md`; decisions in `docs/questions/l1-ventilation.md` (19
entries; #1 and #2 need Tim).
- **The fan and duct:** the `vent_fan` (3 x 3 x 5, 75 kW on the industrial tier, a Wildcatter motor with the plant's PLC points and
  FLOW) reads its `vent_duct` line once a second, through any `booster_fan` (2 x 2 x 3, 30 kW): fan curves against Darcy friction
  and 1 % leakage a 100 m (`mine.Airflow`). One fan carries 10.8 m³/s about 3.2 km; a booster carries 3.5 km.
- **The TBM:** reads the air at its back-up (screen, readout, junction AIR AT BACK-UP); its reel gantry takes a 100 m
  `vent_duct_cassette` and pays duct out a metre a block. With `interlock=true` in `config/tailings-ventilation.properties` it holds
  NO VENTILATION after 60 s of poor air.
- **Players:** the `gas_detector` reads fresh or STALE AIR and RADON; with `stale_air=true`, Mining Fatigue after 30 s and Weakness
  after 2 minutes of stale air. **Both rules are off by default: existing worlds run as before.**
- **Art:** three Ludo pictures (3 credits: the duct fabric, the cassette and detector icons); the fans in Wildcatter's materials
  (`tools/models/vent.py`). No placeholders.
- **Tests:** NeoForge `vent_fresh`, `vent_cassette`, `vent_stale_player`, `vent_booster`, `vent_default_off`, `vent_parts`;
  `AirflowTest` (with the rules' parsing); the client film `vent` (the fan blowing 24.7 m³/s through the duct to the back-up as the
  cassette pays duct out at the crown).

## L4: the shaft and hoist (2026-11-09, branch `l4-shaft`)
Built while Tim was away on the draft spec `docs/multiblocks/shaft-and-hoist.md`; decisions in `docs/questions/l4-shaft.md` (21 entries;
#1, #5 and #20 most need Tim's eye). Nothing in an existing world changes.
- **Built:** the `headframe` (9 x 30 x 9 over a 5 x 5 shaft), the `hoist_house` (10 x 8 x 12, a 450 kW Wildcatter motor at the
  medium-voltage tier), two 3 t `skip`s in balance (entities hung by clicking the headframe, drawn from their own model with their
  ropes), the `measuring_flask` at the shaft bottom fed by the L3 bottom-dump station's apron feeder, and the 100 t `headframe_bin`
  feeding a belt. 10 m/s at 0.75 m/s², a 10 s rest at the ends: about 270 t/h from 150 m. STOPPED (brakes hold), WINDING, WAITING FOR
  ORE, BIN FULL, NOT BUILT; PLC FILL (the bin) and SKIP DUMPED.
- **Planned, not built:** the raise borer (L4b) and the cage (L4c), written out in the spec's "Still to build"; the shaft as a return
  airway with L1.
- **Art:** five models in Wildcatter's materials (`tools/models/shaft.py`); no Ludo credits, no placeholders.
- **Scenes:** NeoForge `shaft_hoist` (150 m: a measured cycle of 39.75 s against 40.1 s, 272 t/h), `shaft_not_built`, `shaft_flask_feed`,
  `shaft_bin_full`, `shaft_power`: **130 NeoForge scenes pass** (125 before, 5 new). Unit tests `HoistingTest` (7) and `MachineTest`:
  127 pass. The Fabric client film `shaft_hoist` (`TAILINGS_ONLY=shaft_hoist`).

## L5: paste backfill (2026-11-10, branch `l5-paste`)
Built while Tim was away on the draft spec `docs/multiblocks/paste-backfill.md`; decisions in `docs/questions/l5-paste.md` (22 entries;
#8, #14 and #19 most need Tim's eye). Nothing in an existing world changes.
- **Built:** the `paste_filter` (5 x 5 x 8, 75 kW vacuum disc filter: thickened tails to an 80 % cake), the `paste_mixer` (3 x 3 x 5,
  75 kW: the cake, a trim of thickened tails and 5 % `cement` to paste at 78 % solids), the `paste_pump` (3 x 3 x 6, 110 kW, 35 m³/h at
  8 MPa), the `fill_outlet` (reads its void: up to 20,000 m³, NOT ENCLOSED if open to the sky, FULL to its level), the
  `fill_bulkhead` (shotcrete; broken with wet paste behind it, the paste runs out by the settle rule) and `paste_fill` (wet, then set
  in a game day). LINE PRESSURE past 8 MPa (1 km of line on the flat, less where it falls). PLC: the pump's FLOW and PRESSURE.
- **Art:** three models in Wildcatter's materials and the outlet (`tools/models/paste.py`); four Ludo pictures (4 credits: cement, the
  shotcrete, wet and set paste). No placeholders.
- **Scenes:** NeoForge `paste_fill_void`, `paste_not_enclosed`, `paste_cure`, `paste_bulkhead_fail`, `paste_no_cement`, `paste_plant`,
  `paste_line_pressure`: **143 NeoForge scenes pass** (136 before, 7 new). Unit tests `PasteFillTest` (7), `FillVoidTest` (9) and
  `MachineTest`: 152 pass. The Fabric client film `paste` (`TAILINGS_ONLY=paste`).
## L6: the dry mill (2026-11-10, branch `l6-dry-mill`)
Built while Tim was away on the draft spec `docs/multiblocks/dry-mill.md`; decisions in `docs/questions/l6-dry-mill.md` (16 entries;
#3, #9 and #14 most need Tim's eye). Nothing in an existing world changes: a plant without scavenger spirals carries no HMC.
- **Built:** the `scavenger_spiral_bank` (another 45 % of the heavy minerals off the spirals' tails), the filter keeping that share as
  heavy mineral concentrate, the gas-fired `fluid_bed_dryer`, the `rer_separator` (ilmenite), `ht_roll_separator` (rutile,
  cassiterite) and `irm_separator` (monazite, zircon), and the `heavy_mineral_concentrate` bag. 50 + 45 = 95 %, the 4x. NO FEED, WET,
  NO GAS, FULL, nowhere to go; the plant motor's PLC points on each.
- **Proposed, not built:** the zircon compat to Wildcatter's chlorinator (L6-3).
- **Art:** five models in Wildcatter's materials (`tools/models/drymill.py`); the HMC bag's icon from Ludo (1 credit); no placeholders.
- **Scenes:** NeoForge `dry_mill_split`, `dry_mill_ladder`, `dry_mill_wet`, `dry_mill_no_dryer`, `dry_mill_no_gas`, `dry_mill_parts`:
  **142 NeoForge scenes pass** (136 before, 6 new). Unit tests `DryMillTest` (6) and `MachineTest`: 142 pass. The Fabric client film `dry_mill` (`TAILINGS_ONLY=dry_mill`).

## L7: dense-medium separation (2026-11-10, branch `l7-dms`)
Built while Tim was away on the draft spec `docs/multiblocks/dense-medium-separation.md`; decisions in `docs/questions/l7-dms.md`
(16 entries; #4, #5 and #8 most need Tim's eye). Nothing in an existing world changes: four new parts and an item; the screen's gravel
face was already built (plant-gaps) and is used as it is.
- **Built:** the `deslime_screen`, the `dms_cyclone_module` (each rock floats or sinks by its density, by the mixing rule over its
  minerals, against a ferrosilicon medium at SG 2.6-3.3, default 2.75, set by a sneaking click), two `drain_rinse_screen`s (floats out
  as vanilla gravel, 1.9 t a block; sinks onto a belt to the cone), the `medium_recovery` (0.3 kg of ferrosilicon lost a tonne), and
  the `ferrosilicon` bag (placeholder recipe). 2 % each way. NO FEED, NO WATER, NO MEDIUM, NOT BUILT, FULL, nowhere to go; DENSITY and
  FLOATS on the PLC.
- **Art:** four models in Wildcatter's materials (`tools/models/dms.py`); the ferrosilicon icon from Ludo (1 credit); no placeholders.
- **Scenes:** NeoForge `dms_split`, `dms_density`, `dms_medium`, `dms_gravel_face`, `dms_parts`. Unit tests `DenseMediumTest` (6) and
  `MachineTest`. The Fabric client film `dms` (`TAILINGS_ONLY=dms`).
## L8: the X-ray ore sorter (2026-11-10, branch `l8-xrt`)
Built while Tim was away on the draft spec `docs/multiblocks/xrt-ore-sorter.md`; decisions in `docs/questions/l8-xrt.md` (16 entries;
#3, #5 and #6 most need Tim's eye). Nothing in an existing world changes, and the dump sorter is untouched.
- **Built:** the `xrt_sorter` (reads each piece's effective atomic number from its minerals' real formulas; five threshold steps; 97/3
  and 95/5 splits; 250 t/h on crushed rock, half on gravel) and its `sorter_compressor` (160 kW). NO FEED, NO AIR, FULL, nowhere to go;
  PLC THRESHOLD (4-20 mA), PRODUCT and WASTE (a pulse a tonne).
- **Not built:** the spec's sizing screen (#8); a reverse mode for light ores (#5, a question).
- **Art:** two models in Wildcatter's materials (`tools/models/xrt.py`); no placeholders, no Ludo credits.
- **Scenes:** NeoForge `xrt_split`, `xrt_threshold`, `xrt_no_air`, `xrt_plc`, `xrt_refuses`: **the full suite passes, 154 required
  tests** (5 new). Unit tests `XrtSortingTest` (7) and `MachineTest`: 165 pass. The Fabric client film `xrt` (`TAILINGS_ONLY=xrt`).

## Open pit P6: the walking dragline (2026-11-10, branch `p6-dragline`)

Spec `docs/multiblocks/dragline.md` (approved by Tim; "As built" at its end). Built while Tim was away on branch `p6-dragline` (from
`p5-big-machines`, needs Wildcatter 0.6.0); what the spec left open was decided on the best recommendation and logged in
`docs/questions/p6-dragline.md` (20 decisions). DESIGN.md, "The open pit (P6)".

- **The parts:** `dragline_tub`, `dragline_house` (24 x 12 x 20), two `dragline_shoe`, `dragline_mast`, five `dragline_boom_section`
  (15 m each: the 75 m boom) and `dragline_bucket`, laid out as the rope shovel's (`pit.DraglineLayout`) and drawn in Wildcatter's
  materials (`tools/models/dragline.py`). The tub's panel sets the strip (width, length, seam depth, cast side); RUN checks the parts
  and the cable and lifts them into one `dragline` machine; STOP finishes its cycle and sets it down.
- **The machine** (`entity.DraglineEntity`, figures in `pit.Dragline`): a 55 s cycle drags 25 bank blocks or 55 t out of its strip
  within 65 m, top down, and casts them beyond the strip's far edge onto the lowest ground, where they settle; it stops at the seam's
  depth and at any ore; rock reads BLOCKED, blast it first. With its reach dug out it walks 2 m a minute; at the end, DONE. 6 MW while
  the bucket fills, 1.2 MW the rest, 2.5 MW walking. Drawn by `DraglineModel` (`pit_vehicles.py`, Ludo's materials, shared skin
  patches for the lattice boom), its house swinging with its shoes on their cams, the bucket placed by its job, its hoist, drag and
  suspension ropes as lines.
- **The switch house** carries each outlet's machine's PLC points (MACHINE RUN, RUNNING, DONE, CYCLES, POWER) after its own; the
  dragline answers them. **A reel clicked on a pit machine** now couples it or adds 400 m (P5's `onMachine` was never called).
- **What building it found:** with 4 m of clearance and no lean, 3 m³ of a strip's spoil rolled back into the cut and was dug twice:
  spoil now lands 6 m beyond the strip's edge, leaned away from it. Facing north, sin 180 degrees (1.2e-16) put the strip's first row a
  hair behind its start and DONE left it standing (found by the film's strip check): the strip's frame is rounded to whole axes. The
  model generator's skin did not fit a 75 m boom: boxes of one size can share a patch (opt-in; other skins unchanged).
- **Scenes:** NeoForge `dragline_built`, `dragline_cycle` (25 blocks dug and cast, none floating; 6,000 and 1,200 kW), `dragline_strip`
  (1,500 m³ in 60 cycles, the 600-block seam untouched), `dragline_walk` (the near end, five 2 m steps, the far end: 540 m³, nothing
  left), `dragline_hard`, `dragline_plc`: the full suite, **186 pass** (180 before, 6 new). Unit tests: **198 pass** (`DraglineTest`
  new, `MachineTest` sizes). Client film `dragline` (`TAILINGS_ONLY=dragline`, `fabric/build/scene-videos/dragline.mov`, about
  3 minutes): the parts, the lift, 25 cycles cast into the last strip's hole, five steps, DONE with the strip uncovered.

## gaps2: known gaps closed by adding behaviour (2026-11-10, branch `gaps2`)
Closed while Tim was away, from ROADMAP's Known gaps; decisions in `docs/questions/gaps2.md` (8 entries). #4, #5 and #6 would change
what an existing world does, so they are off by default behind `config/tailings-rules.properties` (`OptInRules`).
- **Built:** the tailings filter's CYCLE and FULL and the load-out frame's LEVEL, FULL and LOADING PLC points (P4); LEVEL, FLOW and
  DENSITY on the paste filter and mixer, DENSITY from a slurry's marked solids (L5); the headframe bin into a hopper or chest under it
  (L4, `headframe_hopper`); wet paste spilling from a breached stone wall as from a bulkhead (L5, `paste_wall_breach`); paste making up
  the time its chunk was unloaded (`paste.PasteClock`, L5, `paste_unloaded_cure`). The last three are off by default; their scenes turn
  them on and hand them back.
- **Checked, no code:** the fuel bay fills by pipe (P2a); muck tipped onto wet paste already rests on it (the Known gap was wrong).
- **Left:** DMS floats on a belt (balance: the light ores would be recovered, l7-dms.md #4); battery locomotive PLC points (a moving
  entity; the spec puts them on the charger, which has them).
- **Scenes:** NeoForge `gaps_fuel_bay_pipe`, `gaps_press_points`, `gaps_loadout_points`, `gaps_paste_gauges`,
  `gaps_headframe_hopper`, `gaps_paste_wall_breach`, `gaps_paste_catch_up`, `gaps_muck_on_paste`: **the full suite passes, 167
  required tests** (159 before, 8 new); `build` passes.

## Tim's answers built (2026-11-10, branch `answers`)
Built from `docs/questions/answers-2026-11-10.md` (each answer marked there, and each matching entry in the wave question files).
- **World rules (#5, #23):** `OptInRules` is now saved with the world (`data/tailings/rules.dat`) and set by `/tailings rule <name>
  <true|false>` (operators; `/tailings rule` lists them). `ventilation_interlock`, `stale_air`, `headframe_hopper`,
  `paste_unloaded_cure` and `dry_mill_all_hmc` are on in a new world (game time 0 and no Tailings data when its rules are made);
  `paste_wall_breach` is off; a world saved before them has every rule off. The two old config files are read once, as a seed.
  `mine.VentRules` is gone.
- **Paste pace (#6):** a placed block stands for 10 m³ of the line's paste; a 360 m³ branch fills in about an hour.
- **DMS floats on a belt (#7):** off the floats screen's north end, back to the plant as gravel with their rock. The ferrosilicon
  placeholder stays until Wildcatter 0.7.0.
- **XRT reverse (#8):** the sneaking click's second round of five steps, and PLC point 9 REVERSE.
- **All HMC through the dry mill (#9):** the world rule `dry_mill_all_hmc`; each heap and bag of HMC carries what it pays. The
  chlorinator compat needs a Wildcatter change, written in the answers file under "Wildcatter needs".
- **gaps2 #2, #3 (#14):** the press's CYCLE is a one-second bit; the paste mixer's LEVEL and DENSITY read its paste hopper.
- **Ore blocks only (#3):** raw iron, copper and gold and the Wildcatter ores' mined drops were plant feed (a whole block each); now
  they are refused.
- **Scenes:** NeoForge `rules_new_world`, `rules_existing_world`, `rules_command`, `raw_ore_refused`, `vent_new_world`, `paste_pace`,
  `dry_mill_all_hmc`, `dms_floats_belt`, `xrt_reverse`, `gaps_press_cycle_bit`; `gaps_press_points` and `gaps_paste_gauges` changed;
  the gaps2 rule scenes set the world rule and put it back. The test world is new, so scenes run with the rules on; an older world's
  scenes (`vent_default_off`, `dry_mill_ladder`, `rules_existing_world`) run in a batch with every rule off (`RulesEnvironment`), and
  the scenes that turn rules on and off in a batch of their own. **The full suite passes, 177 required tests** (167 before, 10 new);
  `build` passes. Unit tests added to `DryMillTest`, `XrtSortingTest`, `PasteFillTest`, `AirflowTest`. The Fabric client film
  `dms_floats_belt` (`TAILINGS_ONLY=dms_floats_belt`).
