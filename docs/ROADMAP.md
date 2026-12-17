# Tailings — Roadmap

Every phase below is **done**: phases 0 to 4, the realignment with Wildcatter (R), the open pit (P1 to P7), L1 to L8, Wave B and the copper smelter. Releases 0.1.0 (2026-11-19) to 0.3.1 (2026-12-10) are out. **CURRENT: backlog Wave 1** (2026-12-17, branch `backlog-wave1`, below). "Done" here means the behavior is in the code, `./gradlew build` passes, and `:neoforge:runGameTestServer` passes. The Fabric client scenes and films run with `:fabric:runClientGameTest`. There is no Field Manual yet.

## Phase 0 — Set up — done

Pull request [#1](https://github.com/timhunsaker-alt/Tailings/pull/1).

- Multi-loader project (`common`, `fabric`, `neoforge`), its own jars, hard dependency on Wildcatter 0.2.0+.
- Plain-Java `recovery` package: 25%, 50%, 75%, 95%, and tests that no route pays more than the block holds.
- CC0, and CI that runs `./gradlew build` and `:neoforge:runGameTestServer`.

## Phase 1 — Rock and the starter mill — done

Pull request [#2](https://github.com/timhunsaker-alt/Tailings/pull/2).

- Size items for every feed: crushed, gravel, sand, and fines. Feeds are cobblestone, stone, granite, diorite, andesite, deepslate, tuff, sandstone, vanilla iron, copper, and gold, and the 27 Wildcatter ores.
- Hand stamp mill and hand screen change size and pay nothing. The shaking table (gravity) and the magnetic separator (iron) pay the 50% route.
- Nuggets from processing. Nine nuggets craft into one mineral item. Iron and gold use `minecraft:iron_nugget` and `minecraft:gold_nugget`. Copper has a Tailings nugget.
- Separate spiral and jig blocks were not built. The shaking table is the gravity machine.

## Phase 2 — The concentrator — done

Pull request [#4](https://github.com/timhunsaker-alt/Tailings/pull/4).

- True-size crushing circuit: grizzly, jaw crusher, 6 m belt, double-deck screen, cone crusher, ball mill (4.16 kV), cyclone cluster. Spec: [multiblocks/crushing-circuit.md](multiblocks/crushing-circuit.md).
- The ball mill turns sand into fines. Fines are items. The bank treats them as 90% liberated and still pays the even 75% ladder.
- Flotation bank: conditioning tank, four roughers, two scavengers, two cleaners, air blower, concentrate thickener, pressure filter. Spec: [multiblocks/flotation-bank.md](multiblocks/flotation-bank.md).
- The bank pays 75% for galena, sphalerite, pentlandite, molybdenite, cobaltite, acanthite, platinum, and vanilla copper and gold.
- Reagents are Tailings items. Lime is calcite smelted to quicklime, because Wildcatter has no lime. Xanthate, MIBC, and copper sulfate are crafted. Copper sulfate is dosed only when the feed holds sphalerite.
- The powered-machine crafting recipes are placeholders (eight iron ingots around one copper ingot). They are not true-size recipes.

## Phase 3 — The mine — done

Spec: [multiblocks/tunnel-drill-haulage.md](multiblocks/tunnel-drill-haulage.md). Pull requests [#5](https://github.com/timhunsaker-alt/Tailings/pull/5) (first drill), [#6](https://github.com/timhunsaker-alt/Tailings/pull/6) (haulage), [#7](https://github.com/timhunsaker-alt/Tailings/pull/7) (Tim's revisions), [#8](https://github.com/timhunsaker-alt/Tailings/pull/8) (block and item textures), [#9](https://github.com/timhunsaker-alt/Tailings/pull/9) (entity models and the remaining sprites).

What the revisions in pull request 7 delivered, and what the later art pull requests added:

- **Moving drill and chunk loaders.** The drill is an entity-owned moving assembly, not a static multiblock. Ticket force-loading keeps the drill and the trains running when players are away. NeoForge uses a `TicketController` (`tailings:runner`). Fabric uses `ServerLevel.setChunkForced`. Tickets drop when the machine stops or is removed.
- **The drill stops when the buffer is full**, so a train can keep the heading loaded. The pause does not latch the drill off. The next tick tries again. One face of muck is up to 64 items, which is also how many items move into a waiting car in one tick.
- **Smooth ramps.** Slope and rail beds are eight cuboid slices (2 pixels of run each), and the collision matches. A 1-in-2 pair is a lower half then an upper half. Walkway stairs and a landing every other block stay as they were.
- **Floor and bed.** Mined rock becomes the floor pieces. Gravel ballast is only on the flat. Cobble fills caves under the floor. The flat-rail model now uses the ballast texture under the rail overlay. The switch bed uses ballast too (2026-11-09).
- **Lining.** The default ring is cobble or any stone the drill has just mined or is holding (stone, cobble, deepslate, granite, diorite, andesite, tuff, sandstone). Crafted segments (4 gray concrete + 1 iron ingot = 4) are optional. They are used only when a full ring of 18 is in the segment slot (28 before the round bore, heavy-iron-fixes).
- **Quench water.** The tank holds 256 m³. Pumped water fills it first. Excess is voided. A water bucket can still top the tank up. Lava is quenched from that tank, then cut as rock.
- **Trains.** Up to 10 cars. Each car holds 9 stacks (576 items), so one 64-item drill face fits in a car. The real Granby figure in the spec stays about 3 t. That number is not the inventory size. The dump pocket holds one 10-car train. The apron clears one stack (64 items) each second.
- **Power on the rail.** A fed conductor section is live along its whole length and is still safe to walk: no shock. Mine lights and signal lamps draw from a neighboring fed rail. The locomotive has a headlight. A thrown `mine_switch` sends a train clockwise, and the same signal check still applies.
- **Trains hurt players and mobs.** Default damage is 8. It is `config/tailings-train.properties` (`damage=true` or `damage=false`, and `amount=`), not a gamerule. Only the locomotive is an entity. Its hitbox covers the consist. Cars are data on the rail blocks, drawn by the locomotive's renderer.

Pull request 3, between the phases, is docs only: an unscheduled PLC idea. See Ideas below.

Ventilation (old 3c) was only a proposal then. It is built as L1 (below).

## Realignment with Wildcatter (R) — done

A review on 2026-11-05 found Tailings far from Wildcatter's patterns:
- **Machines:** footprint code of its own, not Wildcatter's big parts, and each machine a box of identical vanilla cubes.
- **The plant:** the process short-cuts the stages.
- **Art:** 16 px textures with no kept sources.
- **Safety:** bugs that leak chunk load or damage the world.

R brings it in line, one wave at a time.

**Decided with Tim on 2026-11-05:**
- **The drill:** moves like a Create contraption, or a real boring machine. While running, its parts lift into one moving entity that
  renders them, and they set back down as blocks when it stops.
- **Art:** keep the current art. Look at it in game and fix only what's needed.
- **Order:** safety fixes first, then the specs.
- **Git:** straight to `main` from `timhunsaker-alt`, as with Wildcatter.

**The waves:**
- **R1. Safety fixes — DONE (2026-11-05).**
  - chunk tickets that time out on their own;
  - no leaked drill entity;
  - the drill stops as "blocked" instead of overwriting;
  - no per-tick disk reads or light-block churn;
  - consists through turnouts, and the rectifier feeds switches;
  - the reagent jam;
  - contents drop however a machine is removed.
- **R2. Specs in Wildcatter's format — DONE (approved by Tim 2026-11-05).** The specs are listed in
  [multiblocks/README.md](multiblocks/README.md): crushing circuit, flotation bank, tunnel boring machine, haulage and dump station.
  The old drill-and-haulage spec is split into the last three. Decided with Tim on 2026-11-05:
  - **Plant flow:** belts between the dry stages; from the ball mill on, slurry on Wildcatter's steel pipe carrying its mineral
    assay. That needs a Wildcatter change, proposed in Wildcatter's ROADMAP Ideas ("Assayed slurry on the steel pipe").
  - **Rate:** the plant runs at the real 50 t/h.
  - **Flotation:** one `flotation_bank` part holds the eight cells, as Wildcatter's coke battery holds its ovens.
  - **The TBM:**
    - the full real machine as true-size big parts;
    - on the decline it stays a contraption, drawn pitched;
    - its back-up gear rides gantries on the twin track it lays.
  - **Trains:** they glide, and every car is an entity.
  - **The dump station:** real parts (ramp, pocket, apron feeder, sorter, bins).
  - **Belts:** laid like pipe, with a drive head.
- **R3. Big parts — DONE (2026-11-05).** every part in the specs on Wildcatter's big parts:
  - `BigParts` and the piece property;
  - shapes and the ghost outline;
  - terminal faces;
  - Python-generated piece models and ModelLint.

  It includes the new parts: belt and drive, flotation bank, dump ramp, pocket, feeder, sorter and bins.
- **R4. The real process — DONE (2026-11-05)**, per crushing-circuit.md, flotation-bank.md and dump-station.md: each stage hands off to the next, at
  the real rate; nothing runs unbuilt. Built on Wildcatter v0.3.0's assayed slurry. Decided with Tim on 2026-11-05: plant first,
  in three waves; a `tailings_pond_placeholder` takes the tails until 4d; a full pocket makes the train wait; belts draw their
  lumps.
  - **R4a. The crushing circuit — DONE (2026-11-05).** Belts with head drives, the grizzly, jaw, screen, cone, ball mill and
    cyclones each on their own motor at 50 t/h; mill discharge and fines slurry on steel pipe with their assay; the ore bin feeds
    its belt.
  - **R4b. Flotation to items — DONE (2026-11-05).** The conditioning tank, bank, blower, thickener and filter on pipe, at the
    75 % ladder; the filter pays nuggets packed into ingots; the tails to a `tailings_pond_placeholder`.
  - **R4c. The dump station — DONE (2026-11-05).** The pocket takes whole car loads up to one train; the apron feeder draws a
    stack a second to the sorter; the sorter sends each type out of the side set for it into the ore bin there; a loaded car over
    a full pocket holds the train.
- **R5. Haulage, per haulage.md — DONE (2026-11-05).** Decided with Tim on 2026-11-05: the rectifier is a Tailings DC source on Wildcatter's DC solver;
  two waves; couplings never break in R5; trains saved on rails become entities.
  - **R5a. Trains as entities — DONE (2026-11-05).** Every vehicle is an entity and trains glide along the rails, through switches
    and up and down the decline, at speeds from power over force; placing, coupling, run/hold/reverse, signals, the dump, the
    drill's loading point, derailing, harm, chunk tickets; the ratings in `haul.Haul`.
  - **R5b. The rectifier on Wildcatter's DC solver — DONE (2026-11-05).** A 250 V source behind 2 %, with its DC breaker (1.25 x
    for 1 s) and an AC draw that follows the trains; the rails as the conductor rail; locomotives as DC loads whose speed follows
    the track's volts.
- **R6. The TBM**, per tunnel-boring-machine.md. Decided with Tim on 2026-11-05: 1 in 2 only; broken lining does not leak; ballast on
  the decline too; three waves; riding is a seat in the cab.
  - **R6a. The real parts, as blocks — DONE (2026-11-06).** Cutterhead, segment erector, main beam with its cab, track layer and
    cable junction as true-size parts with models; the ring behind the erector, the floor and twin track on ballast behind the track
    layer; the cab's logic in `TbmCore`.
  - **R6b. The contraption — DONE (2026-11-06).** The parts lift into one gliding entity, pitched on the decline; they set down on
    the flat, or park on the decline; dismantling; the seat.
  - **R6c. The gantries — DONE (2026-11-06).** Pump, reel and conveyor on the twin track, coupled in order and towed along it; the conveyor's loading point, the cable end, a missing gantry stopping the machine.
- **R7. Testing and art — DONE (2026-11-06):** Fabric client game tests with screenshots and film for every spec:
  `TAILINGS_ONLY=parts,train,tbm,crushing,flotation,dump,haul,hand ./gradlew :fabric:runClientGameTest`, each scene filming the game
  window to `fabric/build/scene-videos`. `haul` runs the whole mine: the machine on a decline with a real train taking its muck to the
  dump. `hand` places, couples and breaks gantries and starts the machine with real input, then saves and quits in mid-drive and
  checks it goes on after reopening. The in-game look found one thing to fix, the cab's screen; the models stay as they are.

- **R8. Sound — DONE (2026-11-06, Tim's request):** a running loop for every powered plant part, the machine, the pump and conveyor gantries and the locomotive, and one-shots for tipping, loading, setting a ring and coupling ([sound.md](sound.md)). The client scenes fail if a machine's sound does not start.

- **R9. Vehicles at their real length — DONE (2026-11-06, Tim's decision):** a 3 m locomotive and 2 m cars on 0.5 m couplings, new models and skins from `tools/models/vehicles.py`, boxes along the track. The conveyor's chute reaches 13 rows, so a stopped train still loads its first four cars.

- **TBM gaps — DONE (2026-11-09, decided while Tim was away: [questions/tbm-gaps.md](questions/tbm-gaps.md)):** the gantries run on their own wheels on the twin track; every car of a train loads; the trailing cable is drawn and the reel turns; the reel gantry's transformer is on the circuit; the quench tank rides the pump gantry; the cab's screen stays open across the lift; real recipes for the machine and its gantries; track too long for the solver says so; busway straight onto the rectifier works on Wildcatter 0.5.1. Per-part boxes are left with a plan; the legacy parts are kept.

- **R10. The playthrough — DONE (2026-11-06, Tim's request):** `TAILINGS_ONLY=playthrough ./gradlew :fabric:runClientGameTest`, about 15 minutes, filmed. A generated survival world at a fixed seed; every part crafted through the game's own recipe matching and placed through the game's item use from a survival hand; six real generators, nothing force-run; the machine bores real rock; real ore by train to the dump, through crushing and flotation to ingots, at 11.5 game minutes. It writes the mine's bill of materials to `playthrough-bill.txt`. It found: the machine needs two gas sets and two substations (below); the old film layouts blocked three motor boxes; a live fault with busway straight onto the rectifier (Known gaps).
- **G. The gravity circuit — DONE (2026-11-06, as recommended, Tim):** a spiral bank on the cyclones' overflow pays the 2x route at plant scale, for what does not float, iron included ([gravity-circuit.md](multiblocks/gravity-circuit.md)). Jigs left out, with the reason.

**Open DECISIONs from the R2 specs (listed, not chosen):**
- Selective lead-then-zinc circuits: built in 4e (selective-flotation.md).

## Phase 4 — Full recovery — done

Spec: [full-recovery.md](multiblocks/full-recovery.md), decisions taken by Tim 2026-11-06. **All four waves are built** (2026-11-06). The playthrough now runs the top rung and the lined cell for real, on real rock, with nothing force-run; the heap and the by-product plant are proved by NeoForge scenes only, as copper is no by-product ore and the playthrough builds no heap. **4e, selective lead-zinc flotation, is built too** (Tim, 2026-11-06; spec: [selective-flotation.md](multiblocks/selective-flotation.md)): on a plain bank fed both, the zinc it floats is lost.

- **4a.** Scavenger and cleaner flotation beyond the fixed bank, and a regrind.
- **4b.** Leaching the flotation tails: tank leach with Wildcatter's sulfuric acid, and heap leach on a lined pad.
- **4c.** By-products, the 95% route: cadmium and indium from sphalerite, silver from galena, rhenium from molybdenite, cobalt from pentlandite, monazite rare earths from heavy mineral sand. The played multiple is 4x. The mass paid is 95% of what the block holds, not 100%. 95/25 is 3.8. The even 4x is the written exception in [VISION.md](VISION.md).
- **4d.** The lined tailings cell, shared with the Wildcatter uranium-mill idea. What the mill rejects has to go somewhere.

## Wildcatter 13i — PLC signals

Wildcatter's Phase 13 ends with Tailings: its plant motors, ore sorter gates, mine switches, block signals and the TBM's cable
junction are devices on Wildcatter's control cable (Wildcatter v0.5.1). See DESIGN.md, "PLC signals". NeoForge scenes
`plc_plant`, `plc_switch`, `plc_signal`, `plc_tbm_go`. The playthrough starts the mine from a PLC: a generated structured-text program
starts the machines downstream first, one a second, then sends GO to the TBM.

The last signals (2026-11-09, decided while Tim was away, [questions/plc-13i.md](questions/plc-13i.md)): the sorter's routing by a
rock code a side, the TBM's course (target Y and flat length) on its junction, and a slurry part's level, flow and density. NeoForge
scenes `plc_sorter_route`, `plc_tbm_course`, `plc_slurry`; `PlcScaleTest`. Accepted by Tim 2026-11-19.

## Open pit — P1: loose ground, the haul truck, the truck dump, the wheel loader (2026-11-09)

Spec [multiblocks/open-pit.md](multiblocks/open-pit.md), approved 2026-11-09, with Tim's P1 answers: soil goes to dumps, and the truck
dump is separate parts. Built: the settle rule (`mine.Settle`, 37 degrees), muck, real-tonne loads, the 100 t haul truck you drive,
the truck dump wall and 400 t pit hopper feeding the existing apron feeder, and the wheel loader on soft ground and muck. NeoForge
scenes `pit_settle`, `pit_truck_tip`, `pit_truck_body`, `pit_hopper`, `pit_truck_drive`, `pit_loader_soft`, `pit_loader_hard`,
`pit_loader_muck`; unit tests `SettleTest`, `PitDriveTest`; the filmed client scene `pit`.

## Open pit — P2a: survey, self-driving trucks, the self-running loader, fuel (2026-11-09)

Tim's P2 answers (2026-11-09): the loader can run itself as well as be driven; fuel burns by the engine's work; refuelling only at a
fuel bay; P2 in two waves. Built: survey stakes and the survey book, routes surveyed for grade, clearance and width, self-driving
haul trucks out and back with turning round and backing in, the self-running loader, diesel by work, and the fuel bay. NeoForge
scenes `pit_survey`, `pit_loader_auto`, `pit_fuel_burn`, `pit_fuel_bay`, `pit_out_of_fuel`, `pit_truck_obstacle`, `pit_truck_follow`,
`pit_one_way`, `pit_truck_haul`; unit tests `PitP2aTest`; the filmed client scene `pit_haul`. Its building decisions ([questions/p2a-open-pit.md](questions/p2a-open-pit.md)) were accepted by Tim 2026-11-19.

## Open pit — P2b: the haul dispatch office on the PLC (2026-11-09)

Built while Tim was away, on the best recommendation (decisions in [questions/p2b-dispatch.md](questions/p2b-dispatch.md)): the
`haul_dispatch` office, a 3 x 3 x 3 `ControlDevice` on the control cable and a small load on the low tier, reaching trucks within
2 km. Up to 8 routes, added with the survey book; per route RUN, RUNNING, TRUCKS, LOADS, TONNES; for the fleet FUEL LOW and BLOCKED.
PARK stakes now work: RUN off sends a route's trucks to its PARK stake (or its next stake) with their engines off. NeoForge scenes
`pit_dispatch`, `pit_dispatch_alarms`, `pit_dispatch_fallback`; unit tests `DispatchTest`. Accepted by Tim 2026-11-19.

## Open pit — P3: drilling and blasting (2026-11-09)

Built while Tim was away on the draft spec [multiblocks/open-pit-p3-blasting.md](multiblocks/open-pit-p3-blasting.md), decided on
recommendation (decisions in [questions/p3-blasting.md](questions/p3-blasting.md)); needs Wildcatter 0.6.0 (the ammonia plant's
emulsion matrix). P3b: the rotary blasthole drill (one real-size machine; a panel sets the pattern; GO walks it), the `blasthole`
block and its states, stemming from cuttings or gravel. P3c: `cast_booster` and `detonator` (from TNT), the `blast_logger`, the
`blasting_machine` and its `blasting_key` (a PLC device), the `matrix_fill_point` and the `emulsion_truck`, and the shot: muck at 4
for 3 off the free face, the floor left at grade, blowouts, flyrock, harm by distance, misfires and the 30 s wait, and the guard
against machines in the shot. NeoForge scenes `pit_drill_pattern`, `pit_drill_short`, `pit_charge`, `pit_prime_stem`, `pit_blast`,
`pit_blast_blowout`, `pit_blast_boxcut`, `pit_misfire`, `pit_blast_guard`, `pit_blast_plc`; unit tests `BlastingTest`; client film
`pit_blast` (written, to be filmed). Accepted by Tim 2026-11-19.

Next (after P4 and P5, below): P6
(the dragline), P7 (the pit-sized plant).

## Open pit — P4: dry stack, the truck load-out, waste dumps, berms, the track dozer (2026-11-09)

Built while Tim was away on the draft spec [multiblocks/open-pit-p4-dry-stack.md](multiblocks/open-pit-p4-dry-stack.md), decisions in
[questions/p4-dry-stack.md](questions/p4-dry-stack.md). P4a: the `tailings_thickener` (60 % underflow, overflow water back on a water
pipe), the `tailings_filter` (a 15-minute batch press dropping 15 t of `dry_tails`), the truck load-out (`loadout_bin` on
`loadout_frame`, 2 t/s through its gate), LOADOUT routes driven through and round a balloon loop. P4b: dump points with crests,
berms and paddock dumps; NO BERM; a truck backed over a crest is wrecked; the `track_dozer` (CARRY, CUT to grade, RAISED; berms; hard
rock). NeoForge scenes `pit_thickener`, `pit_filter_cycle`, `pit_loadout`, `pit_loadout_haul`, `pit_berm`, `pit_no_berm`,
`pit_over_crest`, `pit_dump_advance`, `pit_dozer_cut`, `pit_dozer_berm`, `pit_dozer_hard`, `pit_dozer_push`; unit tests
`DryStackTest`; the client scene `pit_dry_stack` (written, not yet filmed). Accepted by Tim 2026-11-19.

## Open pit — P5: the pit switch house, trailing cables, the ultra truck, the big shovels (2026-11-09)

Built while Tim was away on the draft spec [multiblocks/open-pit-p5-big-machines.md](multiblocks/open-pit-p5-big-machines.md), decided on
recommendation (decisions in [questions/p5-big-machines.md](questions/p5-big-machines.md), 35). P5a: the `pit_switch_house` on the
world's medium voltage (four breaker outlets, ground check, trips, a PLC device), the `trailing_cable` (400 m reels, paid out along the
path, CABLE END, its resistance on the solver, drawn on the ground), LOW VOLTAGE, and the drill's electric option. P5b: the
`ultra_haul_truck` (363 t; routes surveyed for its own box, 40 m to turn, 2-block berms; too high for the wheel loader). P5c: the
`hydraulic_shovel` (27 t, diesel or electric; double-side loading in AUTO; 13 passes to an ultra). P5d: the rope shovel as six big parts
(`shovel_crawlers`, `shovel_house`, `shovel_gantry`, `shovel_boom`, `shovel_handle`, `shovel_dipper`), lifted into one machine by RUN and
set down by STOP, on its cable at 3.5 MW hoisting; 4 passes to an ultra. NeoForge scenes `pit_switch_house`, `pit_switch_house_fed`,
`pit_cable_end`, `pit_low_voltage`, `pit_ultra_haul`, `pit_ultra_loader`, `pit_hyd_shovel`, `pit_hyd_electric`, `pit_rope_shovel_built`,
`pit_rope_shovel`, `pit_shovel_edge`; unit tests `PitPowerTest`; client film `pit_big`. The self-running loader and the shovels
now edge up to 5 m toward a face out of reach (p3-blasting.md 21's plan). Accepted by Tim 2026-11-19.

Next: P6 (the dragline, on the same switch house and cable), P7 (the pit-sized plant, below). Planned from P5 (Known gaps below): the rope
shovel's PLC points through its outlet. The drill as four parts was built in wave A (2026-11-19, C15).

## Open pit — P6: the walking dragline (2026-11-10)

Built while Tim was away on the approved spec [multiblocks/dragline.md](multiblocks/dragline.md); what it left open is decided in
[questions/p6-dragline.md](questions/p6-dragline.md) (20). Built as P5's rope shovel: eleven big parts (`dragline_tub`, `dragline_house`,
two `dragline_shoe`, `dragline_mast`, five `dragline_boom_section` of 15 m, `dragline_bucket`) checked by the tub (NOT BUILT names the
part, NO CABLE), lifted by RUN into one `dragline` machine on its trailing cable, set down by STOP. Its panel sets its strip (width,
length, the seam's depth, the cast side). Each 55 s cycle drags 25 bank blocks (up to 55 t) out of the strip in its 65 m reach, top down,
and casts them beyond the strip's far edge onto the lowest ground (the last strip's hole), where they settle; it stops at the seam and
any ore; standing rock reads BLOCKED, blast it first. With its reach dug out it walks 2 m a minute along the strip; at the end, DONE.
6 MW while the bucket fills, 1.2 MW the rest, 2.5 MW walking. Its PLC points (RUN, RUNNING, DONE, CYCLES, POWER) are on its switch
house outlet, for any machine there. A reel can now be clicked onto any pit machine (a P5 gap). NeoForge scenes `dragline_built`,
`dragline_cycle`, `dragline_strip`, `dragline_walk`, `dragline_hard`, `dragline_plc`; unit tests `DraglineTest`; client film `dragline`.
Tim (2026-11-10, answer 10): the house is a hollow shell (2,790 cells, 11,880 fewer block states), and every big part's empty cells
share one model (13,604 fewer files). Accepted by Tim 2026-11-19.

Next: P7 (the pit-sized plant). Left out from P6's spec (Later, below): cast blasting, hand control, highwall and spoil failures, rehandle,
bucket-wheel excavators and spreaders.


## Open pit — P7: the pit-sized plant line (2026-11-10)

Built while Tim was away on the draft specs, decided on recommendation (decisions in [questions/p7-pit-line.md](questions/p7-pit-line.md)),
branch `p7-pit-line`. The line runs at 1,000 t/h beside the 50 t/h plant, which is unchanged. Accepted by Tim 2026-11-19.

- **P7a — DONE (2026-11-10):** [multiblocks/primary-gyratory-stockpile.md](multiblocks/primary-gyratory-stockpile.md). The
  `gyratory_pocket` on the `gyratory_crusher` (450 kW, medium voltage, 2,400 t/h) on the `surge_pocket` over the `primary_apron_feeder`;
  trucks tip into the pocket; a boulder every 200 hard blocks bridges the bowl until the `rock_breaker` breaks it (30 s). The
  `heavy_belt_conveyor` and its `heavy_conveyor_drive`s (355 kW, 75 kW a 30 m plus the lift; 1 in 3 at most); the `stockpile_head`
  building a real pile of `stockpile_rock` by the settle rule; `reclaim_feeder`s under openings in a tunnel of any solid blocks, the
  pile draining as cones (one feeder 20 % live, three 33 %: the draw-down stands steeper than the pile, Tim 2026-11-10); the `belt_weigher` whose setpoint the feeders share. NeoForge scenes
  `p7_gyratory_tip`, `p7_gyratory_bridge`, `p7_stockpile_cone`, `p7_stockpile_live`, `p7_stockpile_one`, `p7_reclaim_rate`,
  `p7_heavy_belt`, `p7_primary_line`, `p7a_parts`; unit tests `PitLineTest`.
- **P7b — DONE (2026-11-10):** [multiblocks/sag-mill-line.md](multiblocks/sag-mill-line.md). The `sag_mill` (2 x 4.1 MW), the
  `pebble_crusher`, the `ball_mill_large` (2 x 5.25 MW), the `cyclone_feed_pump` and the `cyclone_cluster_large`, an SABC circuit at
  1,000 t/h to fines slurry at 150 µm with its assay. Twin-pinion motors at the medium-voltage tier; the SAG's charge, OVERLOAD and the
  weigher's 10 % fallback; pebbles round the pebble crusher (15 % slower bypassed); a 54 % cyclone feed closing the water balance.
  NeoForge scenes `p7_sag_grind`, `p7_sag_overload`, `p7_pebble_off`, `p7_cyclones`, `p7b_parts`; unit tests in `PitLineTest`. The
  client film `p7_line` (the truck tipping, the gyratory, the pile and its reclaim, the SAG line).
- **P7c — DONE (2026-11-10, branch `p7c-pit-flotation`):** [multiblocks/pit-flotation.md](multiblocks/pit-flotation.md); decisions
  p7-pit-line.md #33-#44 (#33, #36 and #40 answered by Tim 2026-11-10, #37 on 2026-11-19). The model tool first: a part may share one empty model among its empty cells
  (Tailings' driver, opt-in; every existing model regenerates byte-identical), so the 45 m thickener is 2,146 piece models, not 12,150.
  The `conditioning_tank_large` (8 x 9 x 8, 90 kW, reagents per tonne as the small tank), the `tank_cell` (7 x 7 x 7, 160 kW), the
  `column_cell` (4 x 14 x 4, 15 kW), the `flotation_blower_large` (4 x 4 x 6, 400 kW at the medium-voltage tier) and the
  `tailings_thickener_large` (45 x 6 x 45, 55 kW); stages `PitFlotationStages`, numbers `PitFlotation`. Each cell takes conditioned
  slurry or the cell before's tails at its north face, floats 35, 15, 8, 5, 4, 3, 3, 2 % of the block's floating mineral cell by cell
  (75 % in all, `RecoveryRoute.FLOTATION`) out of its east launder, the rest marked and on out of its south face; a short row pays what
  its cells float, a ninth nothing. Air off the large blower by Wildcatter's air tubing, ten cells a blower (NO AIR, NOT BUILT). The
  columns clean the rougher concentrate from 20 % to 30 % and send their water back; the existing `concentrate_thickener` and
  `pressure_filter` pay it unchanged. The last cell's tails to the large thickener (P4's stage at the line's rate): 60 % underflow to
  Wildcatter's lined cell, water back on a water pipe. PLC: AIR on each cell and column, TORQUE on the thickener, the motor points on
  all. NeoForge scenes `p7_tank_row`, `p7_row_short`, `p7_no_air`, `p7_tails`, `p7c_parts`; unit tests `PitFlotationTest`; the client
  film `p7_flotation`. With P7a-c the pit line runs from truck to concentrate.
  - **Left out (the spec's):** froth level control and a kinetic model per cell; regrind of the rougher concentrate; pit-scale leach,
    by-products and selective flotation; the tailings pipeline's pumping stations; a gravity stage; dry stacking at pit scale.

## Plant gaps (2026-11-09, closed while Tim was away)

Tim (2026-11-09): "close all known gaps". Closed on the ore plant and dump, each with a NeoForge scene; decisions in
[questions/plant-gaps.md](questions/plant-gaps.md): belts' transit time at 2 m/s (`belt_transit`); feed faces checked and the old layouts
moved to them (`feed_face`, `crushing_circuit`, `playthrough_crushing`); the screen's gravel face and belts into hoppers or chests
(`screen_gravel`); oversize on the pocket's grizzly (`pocket_oversize`); the train waits at the signal before the dump (`dump_signal`);
lead and zinc concentrate mixed make a bulk cake (`bulk_concentrate`); the ore sorter's screen (`sorter_screen`); metal counted in kg in
the assay. Kept as they are: concentrate as mineral only, and the old `fines_*` items. The waste bin's way out is written, not built
into the playthrough. Accepted by Tim 2026-11-19.

## Later — L2 and L3: battery locomotives and bottom-dump cars (2026-11-09)

Built while Tim was away on the draft specs [multiblocks/battery-locomotive.md](multiblocks/battery-locomotive.md) and
[multiblocks/bottom-dump-cars.md](multiblocks/bottom-dump-cars.md), decisions in [questions/l2-l3-trains.md](questions/l2-l3-trains.md).
**L2:** the `battery_locomotive` (8 t, 2 x 22 kW, 58 kWh lead-acid, 46 kWh usable) runs on any rail, fed or not, on its
`loco_battery`; the `battery_charger` (20 kW) plugs into the world's three-phase 30 A receptacle as a Wildcatter load and charges the
battery it holds or a locomotive standing beside it; batteries swap by hand; LOW BATTERY and FLAT; PLC points CHARGING, FULL, CHARGE.
**L3:** the `bottom_dump_car` drops its load through its doors on the move over a `track_grizzly` beside a `dump_cam_rail`, into the
pocket under the track; mixed trains dump each kind at its own station. NeoForge scenes `battery_loco_run`, `battery_loco_climb`,
`battery_loco_flat`, `battery_charge`, `bottom_dump_on_move`, `bottom_dump_full`, `bottom_dump_mixed`, `train_models_l2_l3`; unit
tests `BatteryTest`; the client film `battery_bottom_dump`. Accepted by Tim 2026-11-19.
- **Left out, planned (the specs' "Left out"):** lithium packs and fast charging; regeneration down the decline; hydrogen from charging
  and the bay's ventilation (with L1, ventilation); battery life and cycles; battery-electric pit trucks and loaders (open-pit.md);
  doors jamming on sticky muck and frozen loads; a rock breaker on the track grizzly; rotary car dumpers. The shaft's
  measuring pocket (L4) is the next user of the bottom-dump station.

## Later — L1: ventilation of the drive (2026-11-09)

Built while Tim was away on the draft spec [multiblocks/ventilation.md](multiblocks/ventilation.md), decisions in
[questions/l1-ventilation.md](questions/l1-ventilation.md). The `vent_fan` (75 kW) blows through `vent_duct` laid like pipe, with
`booster_fan`s (30 kW) for long drives; the TBM's reel gantry takes a `vent_duct_cassette` and pays duct out as it advances; the cab,
the junction's AIR AT BACK-UP and the `gas_detector` read the air (10.8 m³/s, 0.3 m/s, needed) and RADON in tuff and sandstone.
**The interlock (NO VENTILATION) and stale air's effects are world rules, on in new worlds and off in existing ones** (Tim,
2026-11-10; questions #1, #2), so existing drives run as before. NeoForge scenes `vent_fresh`, `vent_cassette`, `vent_stale_player`,
`vent_booster`, `vent_default_off`, `vent_parts`, `vent_new_world`; unit tests `AirflowTest`. Accepted by Tim 2026-11-19.
- **Left out, planned (the spec's "Left out"):** a network solver (Hardy Cross), return airways, regulators and doors; a shaft as the
  return airway (with L4, shaft-and-hoist.md, Later); heat from the rock at depth and refrigeration; real gases (methane, blasting
  fumes, diesel particulate) and the diesel rule (0.06 m³/s a kW) for when a diesel machine goes below; the battery bay's hydrogen
  (L2).
## Later — L4: the shaft and hoist (2026-11-09)

Built while Tim was away on the draft spec [multiblocks/shaft-and-hoist.md](multiblocks/shaft-and-hoist.md), decisions in
[questions/l4-shaft.md](questions/l4-shaft.md), branch `l4-shaft`. The `headframe` (9 x 30 x 9) stands over a 5 x 5 shaft; the
`hoist_house` (10 x 8 x 12, a 450 kW motor at the medium-voltage tier) stands behind it within 60 m and winds two 3 t `skip`s in
balance at up to 10 m/s between the `measuring_flask` at the shaft bottom and the dump in the headframe, into the 100 t `headframe_bin`
beside it, which feeds a belt. The L3 bottom-dump station's apron feeder feeds the flask. About 270-280 t/h from 150 m. Reads STOPPED,
WINDING, WAITING FOR ORE, BIN FULL, NOT BUILT; PLC FILL (the bin) and SKIP DUMPED. NeoForge scenes `shaft_hoist`, `shaft_not_built`,
`shaft_flask_feed`, `shaft_bin_full`, `shaft_power`; unit tests `HoistingTest`; the client film `shaft_hoist`. Accepted by Tim 2026-11-19.
- **Built since (2026-11-22 and 23):** L4b the raise borer and L4c the cage (questions/heavy-iron-fixes.md), the cage's own winder and its
  landings' call buttons ([multiblocks/cage-winder.md](multiblocks/cage-winder.md)).
- **Still to build:** the shaft as the drive's return airway (with L1 ventilation); then the spec's "Left out": Koepe hoists, rope stretch and inspection, overwind, sinking by drill and blast, several levels, lowering the TBM down
  the shaft.

## Later — L5: paste backfill (2026-11-10)

Built while Tim was away on the draft spec [multiblocks/paste-backfill.md](multiblocks/paste-backfill.md), decisions in
[questions/l5-paste.md](questions/l5-paste.md), branch `l5-paste`. The `paste_filter` (75 kW) takes thickened tails to an 80 % cake; the
`paste_mixer` (75 kW) trims it with thickened tails and binds it with 5 % `cement` (a 50 kg bag, a placeholder recipe) to 78 % paste; the
`paste_pump` (110 kW, 35 m³/h at 8 MPa) pushes it down a steel fill line to a `fill_outlet` in any closed underground void (up to 20,000
m³, its openings closed with `fill_bulkhead`s), where it lands as wet `paste_fill`, lowest first, and sets in a game day. A broken
bulkhead lets the wet paste run out. Reads NO FEED, NO CEMENT, NOT ENCLOSED, FULL, LINE PRESSURE; PLC FLOW and PRESSURE on the pump.
NeoForge scenes `paste_fill_void`, `paste_not_enclosed`, `paste_cure`, `paste_bulkhead_fail`, `paste_no_cement`, `paste_plant`,
`paste_line_pressure`, `paste_pace`; unit tests `PasteFillTest`, `FillVoidTest`; the client film `paste`. Since Tim's answers
(2026-11-10) a placed block stands for 10 m³ of paste: a 360 m³ branch fills in about an hour. Accepted by Tim 2026-11-19.
- **Left out, planned (the spec's "Left out"):** uncemented hydraulic and rock fill; fill strength and exposing a fill wall; boreholes
  and their wear; paste rheology; a real cement kiln (cement is a crafted placeholder).
## Later — L6: the dry mill (2026-11-10)

Built while Tim was away on the draft spec [multiblocks/dry-mill.md](multiblocks/dry-mill.md), decisions in
[questions/l6-dry-mill.md](questions/l6-dry-mill.md), branch `l6-dry-mill`. A `scavenger_spiral_bank` on the spirals' tails takes
another 45 % of ilmenite, rutile, zircon, monazite and cassiterite to heavy mineral concentrate; the filter keeps it apart and passes
it to a gas-fired `fluid_bed_dryer` touching it (or bags it, `heavy_mineral_concentrate`, 100 kg with its assay); the dryer feeds the
`rer_separator` (ilmenite), the `ht_roll_separator` (rutile, cassiterite) and the `irm_separator` (monazite, and zircon), each paying
its minerals at the top rung's rate: 50 + 45 = 95 %, the 4x, by the real route. The leach's exception stays for a plant without them.
Existing plants pay as before. Since Tim's answers (2026-11-10) the world rule `dry_mill_all_hmc` (on in new worlds) sends the spiral
bank's share through the dry mill too, where a dryer touches the filter. NeoForge scenes `dry_mill_split`, `dry_mill_ladder`,
`dry_mill_all_hmc`, `dry_mill_wet`, `dry_mill_no_dryer`, `dry_mill_no_gas`, `dry_mill_parts`; unit tests `DryMillTest`; the client
film `dry_mill`. Accepted by Tim 2026-11-19.
- **Done on Wildcatter 0.8.0 (2026-11-14):** its chlorinator takes Tailings' `zircon_concentrate` (Tim said yes, L6-3; questions #14),
  by `#wildcatter:zircon_feed` at 56.25 kg an item (questions/quests.md #2; scene `quest_zircon_feed`).
- **Left out, planned (the spec's "Left out"):** electrostatic plate separators, attritioning and acid washing; leucoxene and altered
  ilmenite, the TiO2 grade; a titanium pigment plant (Wildcatter Ideas); monazite's dust and radioactivity; misplacement and middlings.

## Later — L7: dense-medium separation (2026-11-10)

Built while Tim was away on the draft spec [multiblocks/dense-medium-separation.md](multiblocks/dense-medium-separation.md), decisions
in [questions/l7-dms.md](questions/l7-dms.md), branch `l7-dms`. On the belt off the double-deck screen's gravel face (already built),
a `deslime_screen` washes the fines off the gravel into a `dms_cyclone_module`, which splits it by each rock's density against a
ferrosilicon medium (default SG 2.75, 2.6-3.3): the floats leave through a `drain_rinse_screen` as vanilla gravel, a block for 1.9 t,
their minerals with them; the sinks go on through a second one to the cone. A `medium_recovery` makes up the ferrosilicon lost, 0.3 kg
a tonne; `ferrosilicon` is a 25 kg bag with a placeholder recipe. 2 % each way goes wrong. Existing plants run as before. NeoForge
scenes `dms_split`, `dms_density`, `dms_medium`, `dms_gravel_face`, `dms_parts`, `dms_floats_belt`; unit tests `DenseMediumTest`;
the client films `dms` and `dms_floats_belt`. Since Tim's answers (2026-11-10) the floats can ride a belt off the floats screen's north
end, back to the plant, so the light ores can be recovered. Accepted by Tim 2026-11-19.
- **Done (2026-11-19, wave A):** the medium is made from Wildcatter's ferrosilicon 75 bulk bag and iron: 64 bags of 15 % Si (Tim, #8;
  questions/wave-a.md 5; scene `dms_fesi_recipe`). The placeholder recipe is gone.
- **Left out, planned (the spec's "Left out"):** a DMS drum for coarser feed; real partition curves and near-gravity material; coal
  washing and diamond recovery (X-2); medium viscosity and contamination by slimes; a starting charge of medium; a screen for the
  setting and a PLC setpoint.
## Later — L8: the X-ray ore sorter (2026-11-10)

Built while Tim was away on the draft spec [multiblocks/xrt-ore-sorter.md](multiblocks/xrt-ore-sorter.md), decisions in
[questions/l8-xrt.md](questions/l8-xrt.md), branch `l8-xrt`. A 1.2 m `xrt_sorter` (4 x 5 x 8, 20 kW) reads each piece's effective
atomic number from the real formulas of the minerals its rock holds and splits crushed rock and gravel two ways: over the threshold
(five steps, set by a sneaking click or the PLC's 4-20 mA THRESHOLD) to product, under it to waste, with 3 % and 5 % misplaced; 250
t/h on crushed rock. Its own 160 kW `sorter_compressor` gives the ejectors air; without it, NO AIR, and it stops. PRODUCT and WASTE pulse
a tonne each. The dump sorter is unchanged. NeoForge scenes `xrt_split`, `xrt_threshold`, `xrt_no_air`, `xrt_plc`, `xrt_refuses`; unit
tests `XrtSortingTest`; the client film `xrt`. Since Tim's answers (2026-11-10) a reverse mode keeps what reads under the threshold
(the sneaking click, or the PLC's REVERSE); scene `xrt_reverse`. Accepted by Tim 2026-11-19.
- **Not built:** the spec's sizing screen (questions/l8-xrt.md, 8).
- **Left out, planned (the spec's "Left out"):** other sensors (optical, laser, NIR, X-ray fluorescence and luminescence for diamonds);
  a grade spread inside one rock; dust extraction.

## Tim's answers (2026-11-10)

Built on branch `answers` from [questions/answers-2026-11-10.md](questions/answers-2026-11-10.md), each entry marked there:
- **World rules (#5, #23):** `OptInRules`, saved with the world and set by `/tailings rule`, replace the two config files:
  `ventilation_interlock`, `stale_air`, `headframe_hopper`, `paste_unloaded_cure`, `dry_mill_all_hmc` on in new worlds,
  `paste_wall_breach` off; every rule off in a world saved before them. Scenes `rules_new_world`, `rules_existing_world`,
  `rules_command`, `vent_new_world`; the scenes of an older world run in their own batch with the rules off.
- **Paste pace (#6):** a placed block stands for 10 m³; scene `paste_pace`.
- **DMS floats on a belt (#7):** scene `dms_floats_belt`, client film `dms_floats_belt`. The ferrosilicon placeholder stays until
  Wildcatter 0.7.0.
- **XRT reverse (#8):** scene `xrt_reverse`.
- **All HMC through the dry mill (#9):** scene `dry_mill_all_hmc`. The chlorinator compat is built on Wildcatter 0.8.0 (questions/quests.md #2).
- **gaps2 #2, #3 (#14):** the press's CYCLE is a one-second bit; the paste mixer's gauges read its paste hopper. Scenes
  `gaps_press_cycle_bit`, `gaps_press_points`, `gaps_paste_gauges`.
- **Ore blocks only (#3):** raw iron, copper and gold and every Wildcatter ore's mined drop are no plant feed; scene `raw_ore_refused`.

## Flowing dumps (2026-11-18)

Tim's note from the trailer review (2026-11-17): a truck's dump should spread like a thick liquid and then set. Tim chose "flowing
muck, then sets". Spec: [multiblocks/open-pit.md](multiblocks/open-pit.md), Pouring; branch `flow-dump`. A haul truck's load (100 t
and ultra) pours out of its tail from 35 % to 65 % of the body's lift, drops off the lip, runs over the ground and the pile at
2.4 m/s as one thick wet sheet, and sets rim first, block by block, into the pile an instant tip would leave, let go far enough
behind the tail that none of it lies under the body (`Loose.next`, the cells on their
way held as taken): the same blocks, the same mass, 37°. Into a hopper or the gyratory's pocket the load is counted at the start
and drawn pouring in. Saved with the truck; removed mid-pour, it sets at once. Drawn on the client from times the server sends; the
body's load thins as it pours. NeoForge scenes `pit_pour_ground`, `pit_pour_pile`, `pit_pour_hopper`, `pit_pour_cut_short`; the client
film `pit_pour`. Since 2026-11-18 (branch `flow-all`) every earthmoving machine pours through one service, `pit.Pouring`: the
dozer's spills (but its CUT windrow), the dragline's cast, and a loader's or shovel's bucket drawn pouring into a truck's body. A
blast, a wrecked truck and the plant's chutes still place at once. Scenes `pit_pour_dozer`, `pit_pour_dragline`, `pit_pour_loader`.

## Wave B: the dragline by hand, highwall and spoil failures (2026-11-19)

Spec: [multiblocks/dragline-hand-control.md](multiblocks/dragline-hand-control.md) (approved by Tim 2026-11-19, every question on its
recommendation); decisions [questions/dragline-hand-control.md](questions/dragline-hand-control.md); branch `spec-dragline-hand`. A
player in the dragline's cab takes the levers by touching a key: swing with real inertia, drag and hoist on two ropes, dig, dump; the
job carries on from the bucket when handed back. With the world rule `slope_failures` (off in every world) the dragline's highwall
and spoil can crack and slide; slope prisms and a survey station warn. Unit tests `DraglineRopesTest`, `SlopeTest`, `SlopeClockTest`;
scenes `dragline_hand_dig`, `dragline_hand_limits`, `dragline_hand_give_back`, `dragline_hand_plc_stop`, `slope_rule_off`,
`dragline_batter`, `slope_highwall_creep`, `slope_highwall_slide`, `slope_water`, `slope_blast`, `slope_buttress`, `slope_spoil`,
`slope_dragline_wrecked`, `slope_dragline_ground_gone`, `slope_station_alarm`, `slope_saved`; client films `dragline_hand`,
`highwall_slide`, `spoil_slide`, `dragline_wrecked`.

## The copper smelter line (2026-11-22, branch `copper-smelter`)
Spec [copper-smelter.md](copper-smelter.md); decisions [questions/copper-smelter.md](questions/copper-smelter.md). **Built:** the
concentrate dryer, flash smelting furnace, Peirce-Smith converter, anode furnace, anode casting wheel and electrorefining tankhouse;
copper anodes and cathodes; a cathode melted to ingots in a blast furnace; off-gas to Wildcatter's acid plant; the `copper_shortcut`
rule (the filter's direct copper at 85 % in new worlds). **Later:** an electric slag-cleaning furnace; oxygen enrichment from
Wildcatter's VPSA; anode scrap back to the anode furnace and anode slimes to a precious-metals plant; the electrolyte's bleed and
heating; a cathode shaft furnace and casting machine; batch converting with ladles and a crane; granulated slag as an item; the electrowinning bank paying cathodes.

## Backlog Wave 1 (2026-12-17, branch `backlog-wave1`)
Approved by Tim on 2026-12-17. Small, finished pieces for the next release, which needs Wildcatter 0.11.1:
- **The dozer on the coarse-ore stockpile** (questions/dozer-stockpile.md; scene `p7_stockpile_doze`).
- **Cobalt on a sourced figure and a 1 kg rhenium item** (full-recovery.md, 4c; `ByProductsTest`).
- **Hoppers take whole items only** under the filter, the electrowinning bank and the separators, but for nuggets with nothing to pack
  into, as a heap's uraninite (flotation-bank.md; the five `hopper_` scenes of `DryMillGameTests`; `FilterCakeTest`).
- **Labels on the HAND / OFF / AUTO selectors** while the Selector Key is held (DESIGN.md, PLC signals; scene `hoa_labels`).
- **The rope shovel on its outlet's PLC points** (p5-big-machines.md, 32; scene `rope_shovel_plc`).
- **The `pit_switch_house` scene steadied** (films-hi02.md), and this refresh of the docs.
- **Waiting:** the lined cell counting thick slurry rightly waits for a Wildcatter release (Known gaps, "Thickened tails").

## Later, not scheduled
- **Time scale (Tim, 2026-11-10): built 2026-11-19 (wave A).** Tailings reads Wildcatter's `timeScale` (1:1 to 50:1, spec
  `wildcatter/docs/time-scale.md`): the paste cure scales with it, and Tailings' rules are on the same World Rules screen (scenes
  `paste_cure_time_scale`, `rules_on_world_rules_screen`; client shot `world_rules`).
- Ventilation of the drive: built as L1 (above).
- Magnetic separation for ilmenite, and electrostatic separation for rutile and zircon: built as L6, the dry mill (above). Magnetite for vanilla iron is already the phase 1 separator.
- Dense-medium separation: built as L7 (above). X-ray ore sorting as its own machine: built as L8 (above). The dump sorter is a stand-in, not that machine, and stays.
- A shaft and hoist (headframe, skip) instead of the decline: built as L4 (above), with the raise borer, the cage and its winder.
- Battery locomotives charged from Wildcatter receptacles, for unpowered track: built as L2 (above).
- Bottom-dump cars over a grizzly: built as L3 (above).
- Open-pit and strip mining: built, waves P1-P7 (above).
- From P6's spec, Left out: cast blasting (the blast throwing overburden into the spoil); rehandle (the dragline digging its own spoil
  again); bucket-wheel excavators and spreaders. Hand control and slope failures were built in Wave B (above).
- From P5's spec, Left out: electric-drive and trolley-assist ultra trucks; tyre heat and the ton-km-per-hour limit; cable damage,
  cable crossings and the cable reel truck; shovel tooth wear and the dipper's door trip as its own action.
- Paste backfill of old stopes with tailings: built as L5 (above).
- PLCs: moved to Wildcatter's Phase 13 (docs/multiblocks/plc.md there). Tailings' machines, belts, sorter, TBM and track take its signals as wave 13i.

### Ideas from Timbers (its request, filed 2026-12-17; not scheduled)
Timbers is the planned logging and lumber add-on. It proposed these in its `docs/VISION.md` ("Wildcatter needs", "Tailings and Farmings";
decided there 2026-12-02). Neither mod depends on the other, and nothing here is decided or sized for Tailings yet.
- **Arsenic for treated wood (Timbers T12).** CCA preservative needs arsenic. Timbers proposes making it here by roasting
  arsenopyrite, which drives the arsenic off as arsenic trioxide fume. Tailings would need an arsenopyrite feed, a roaster and
  a way to catch the fume *(proposed; no figures yet)*. Until it exists Timbers uses a placeholder CCA concentrate, and its creosote
  comes first, so nothing there waits on this.
- **Ties for the mine track.** Timber ties (sleepers) from Timbers under Tailings' mine rail.
- **Mine timber.** Sets, cribbing and lagging from Timbers as ground support in a drive.

## Known gaps and stand-ins

- **By-products pay ten times their real share (4c; kept for now, Tim 2026-12-17):** a game scaling, so the by-product plant pays more
  cadmium, indium, silver, rhenium and cobalt than the rock held. Revisit when those metals get a use; today nothing takes them but
  Wildcatter's silver. Cobalt is on a sourced figure (1.28 %) since 2026-12-17; the other shares are proposed (full-recovery.md, 4c).
- **Copper smelter stand-ins (copper-smelter.md):** the converter and anode furnace work continuously, not in batches; the parts hand
  on by touching (no ladles or crane); the slag is counted, not handled.
- **No reclaim tunnel part (P7a):** the tunnel is the player's own solid blocks with an opening over each feeder (p7-pit-line.md, 9).
- **The stockpile is not counted (P7a):** the head counts tonnes stacked and the feeders tonnes drawn; nothing reads the pile's live
  and dead tonnes (p7-pit-line.md, 13).
- **The rock breaker has no seat (P7a):** it breaks a boulder by itself while its motor runs (p7-pit-line.md, 5).
- **No mill start interlock (P7b):** a direct start draws six times the current and trips its breaker; nothing refuses it
  (p7-pit-line.md, 21). No scene starts a mill on a real 8 MW supply.
- **The pit line runs on the unrated steel pipe (P7b):** 1 m³/s through one pipe (p7-pit-line.md, 27). Wildcatter has had a rated 600 mm
  slurry pipe since 0.7.0; the pit line has not been moved to it or tested on it.
- **The pit line needs a lined cell of about 300 m² (P7c):** its underflow is about 1,670 t/h, 23 kg a tick. Wildcatter's decant tower
  takes 20 kg a tick (1,440 t/h) for each 256 m² of its cell's floor since its 0.7.0; a tower placed before that stays at 20 kg a tick.
  On a smaller cell the thickener backs up (p7-pit-line.md, 40).
- **The row's air line is instrument tubing (P7c):** Wildcatter's air tubing stands for a 600 mm air header (p7-pit-line.md, 36).
  Wildcatter has had that header since 0.7.0; the tank cells do not take it yet.
- **The column cleaners are optional (P7c; kept, Tim 2026-11-19):** the concentrate thickener takes the row's rougher concentrate too and pays the same
  (p7-pit-line.md, 37).
- **Empty piece models shared only for the 45 m thickener (P7c):** the older big parts still write a model for every empty cell
  (p7-pit-line.md, 33).
- **P7c parts have placeholder recipes:** the tank cells have their own loop (wave A); the large conditioning tank the agitator; the column cells, blower and 45 m thickener Wildcatter's motor hum.
- **The pebble crusher sounds the cone crusher (P7b):** it is one; the mills and the cyclone feed pump have their own (wave A).
- **P7a recipes are placeholders,** as the plant's.
- **No dust, liner wear or tramp metal (P7a, the spec's Left out):** and no stacker-reclaimer, no in-pit crushing.

- **The built drill does not keep a half-walked pattern through a set-down (C15, wave-a.md 16):** the next GO starts at its mast and
  passes over the holes already drilled.
- **P3's FUEL LOW point is left out (C15, wave-a.md 18):** the built drill burns no diesel; a diesel drill placed whole is not on a cable.
- **Two paints on the rope shovel and the drill (P5, C15):** the drill's four parts are drawn in Wildcatter's materials and the lifted
  drill's skin by `tools/models/pit_vehicles.py` in Ludo's, as the rope shovel's. The switch house and the rope shovel's six parts are
  drawn in Wildcatter's materials; the ultra's, the hydraulic shovel's and the lifted rope shovel's skins are painted by
  `tools/models/pit_vehicles.py` in Ludo's materials. So the rope shovel standing as its parts and running as one machine look alike in
  shape but not in paint.
- **The dragline's strip is square to the grid (P6):** set on its panel from where it was lifted. Hand control and slope failures were
  built in Wave B (below).
- **Dragline by hand, not built (Wave B, dragline-hand-control.md 10-17):** walking by hand; the bucket swinging out of the boom's
  plane or thrown past the point (a hand dump over a truck loads it since 0.2.1); boom and rope damage; the job's cycle driven through the rope model (it carries on
  from the bucket's pose instead).
- **Slope failures, not built (Wave B; 0.2.1 closed the buried bucket, the run-out catching machines, the 2 m taper and the slide
  running at 6 m/s, drawn block by block, decisions 18-25):** wedge and toppling failures; shovel benches and truck dumps (only the dragline's own highwall and spoil, Tim's answer); presplit blasting,
  drains, slope radar; the station's chart screen (it reads out in chat).
- **Two paints on the dragline (P6):** as the rope shovel's: its parts in Wildcatter's materials, the lifted machine in Ludo's.
- **The cable is not drawn along its path (P5a, decision 9):** it runs straight from the coupler to the machine, lying on the ground and
  hanging off a crest in a curve since 2026-11-23 (films-hi02.md), while the metres it counts are the path driven. It is drawn while the
  machine is near enough to be tracked (about 256 blocks for the rope shovel).
- **Cables are not damaged, bridged or carried (P5, spec Left out):** trucks and dozers drive over them; no cable crossings, no reel
  truck to move one, no damage.
- **A shovel moves as one box (P5c, P5d):** its house swings in the drawing only; the swing does not collide, and the rope shovel's box is
  its crawlers and house (15 x 14.4 m), not its boom.
- **A shovel loads trucks that stop beside it (P5c):** double-side loading works with two LOAD routes, one on each side; nothing spots the
  trucks for it (real practice has the operator's horn), and a route's LOAD stake marks where its truck stands.
- **The switch house is fed by an ideal supply in most scenes (P5a, decision 13):** `pit_switch_house_fed` feeds one from a real 500 kW
  set through a unit substation; a pit-sized supply for a rope shovel (a plant of gas turbines on the loop) has no scene.
- **Patterns run square to the grid (P3):** GO turns the drill to the nearest of the four ways.
- **Flyrock is drawn but not a block in the air (heavy-iron-fixes):** every firing hole's fragments and a bad hole's blocks of flyrock
  are drawn on their arcs (one `flyrock` entity a hole carries them), flown on the server and landed; a fragment lands as dust, not a
  block. One landing in an unloaded chunk is lost. Who is struck is decided as the hole fires (one fragment aimed at each person or
  mob in the open within reach: always, not by chance; kept, Tim 2026-12-17); someone who runs after the siren is missed. No camera shake for players near a blast.
- **The muck pile has no throw (heavy-iron-fixes):** the broken face slumps to its 37 degree angle of repose and the swell spills off
  the face; a real good shot also throws the pile forward one to two bench heights, which is not modelled. Every hole still makes the
  same muck (fragmentation not modelled).
- **Borrowed sounds (P3):** the emulsion truck's pump is Wildcatter's motor hum and the blast vanilla's explosion; the drill's rotary
  head and the siren have their own since wave A.
- **The emulsion truck is driven by hand only (P3):** no self-running charge crew (spec, Left out); no hose drawn to the hole.
- **Harm is checked on mobs (P3):** `pit_blast` measures 18 and 6 on iron golems at 20 and 40 m, and a fragment's 10 on each
  (heavy-iron-fixes); a player takes the same, less armour (a helmet against the fragment), but no scene checks a player.
- **The medium recipe makes 64 bags (L7, wave A):** Wildcatter's 1 t ferrosilicon 75 bag and about 1.3 t of iron make 1.6 t of 15 %
  Si; a real bag would make 5 t, which a crafting table cannot hand back (questions/wave-a.md 5).
- **The DMS needs no starting charge of medium (L7):** only the 0.3 kg a tonne lost is drawn (questions/l7-dms.md, 9).
- **The medium is set by clicks (L7):** no screen and no PLC setpoint; the PLC reads it (questions/l7-dms.md, 10).
- **Floats on a belt are rock again (L7):** with a belt off the floats screen they go back to the plant as gravel with their rock;
  a belt that runs them straight back to the DMS only floats them again; the player routes them past it, to the cone or the mill
  (questions/l7-dms.md, 11).
- **DMS sinks go round again (L7; kept, Tim 2026-11-19):** through the cone, the screen and the DMS, losing 2 % a pass
  (questions/l7-dms.md, 5).
- **A flat 2 % misplacement (L7):** no partition curve; a whole block floats or sinks as one (questions/l7-dms.md, 6).
- **No new L7 sounds:** the screens use the vibrating screen, the module the slurry rush, the recovery Wildcatter's motor hum.

- **Cement is a crafted placeholder (L5; kept for now, Tim 2026-11-19):** a 50 kg bag from one quicklime and a clay ball, until a cement kiln exists
  (questions/l5-paste.md, 8).
- **Paste is marked tails slurry (L5):** Wildcatter 0.5.1 has no product for paste; it carries `tailings:solids` and `tailings:binder`
  in its assay. A `PASTE` product is proposed for Wildcatter.
- **A paste spill happens in one tick (L5):** a broken bulkhead (or, with `paste_wall_breach` on, a breached wall) lets the wet paste out at once, not over several
  ticks (questions/l5-paste.md, 14).
- **Paste fills at a game pace (L5):** a placed block stands for 10 m³ of the line's paste, so a 360 m³ branch fills in about an hour
  of play, not the real 11; cement per block of void is a tenth of the real (questions/l5-paste.md, 19).
- **No new L5 sounds:** the filter and pump use Wildcatter's motor hum, the mixer the agitator; paste sounds as mud.
- **World rules (Tim, 2026-11-10):** `ventilation_interlock`, `stale_air`, `headframe_hopper`, `paste_unloaded_cure` and
  `dry_mill_all_hmc` are on in new worlds and off in worlds saved before them; `paste_wall_breach` is off in every world until set
  (`/tailings rule`). A world is new when its game time is 0 and it holds no Tailings data when its rules are made; a world created
  before this version and never ticked would count as new. The old `config/tailings-rules.properties` and
  `config/tailings-ventilation.properties` are read once, as a seed, when a world's rules are made, then never again.

- **The duct is drawn a metre round (L1):** the real 1.4 m does not fit a block; its friction is worked at 1.4 m.
- **A duct line is one line (L1):** at a branch the farther end gets the air; the rest is not counted.
- **No new L1 sounds:** the fans use Wildcatter's fan loop.

- **Charging takes 2.6 real hours (L2; kept, Tim 2026-11-19):** the real 18 kW into a 46 kWh battery; swap batteries
  (questions/l2-l3-trains.md, 12).
- **The track grizzly keeps the pocket's oversize (L3; kept, Tim 2026-11-19):** one rule for every pocket, though the spec said TBM
  muck has none (questions/l2-l3-trains.md, 16).
- **Bottom-dump doors snap (L3):** they are drawn open or shut, not swinging; the load drops in one tick rather than over the grizzly's
  4 m.
- **No new L2/L3 sounds:** the battery locomotive uses the trolley locomotive's loop, the doors `muck_tip`; the charger is silent.
- **The battery locomotive has no PLC points of its own (L2):** it has no control cable as it moves; the spec puts its points on the
  charger, which has them (CHARGING, FULL, CHARGE) (questions/gaps2.md, 8).
- **The raise borer's raise is unlined (L4b, heavy-iron-fixes; kept, Tim 2026-12-17),** and the collar slab under it is left for the
  player. Its drill string, pilot and reamer are drawn in the hole since films-hi07.
- **The cage serves one level (L4c):** the collar and the shaft bottom. A button beside the headframe or the flask calls it. The hoist only
  checks the skips' compartments are clear, not the cage's (questions/l4-shaft.md, 1, 2).
- **The hoist motor draws its full 450 kW while it runs (L4):** Wildcatter 0.5.1's motor has no part load, so the real lift (346 kW,
  less between winds) is not modelled (questions/l4-shaft.md, 8).
- **A 3 t skip against a 1,555 t car (L4; kept, Tim 2026-11-19):** the hoist is right in tonnes but takes over five hours to lift one
  car's 576 items (questions/l4-shaft.md, 20).
- **Only the scavengers' share goes through the dry mill (L6):** the filter still pays the spiral bank's 50 %; a real plant sends all
  its HMC through (questions/l6-dry-mill.md, 3).
- **The dry mill is 2 t/h (L6; kept, Tim 2026-11-19):** on heavy mineral sand ore the scavengers make about 7.5 t/h; the filter bags what the dryer cannot
  take (questions/l6-dry-mill.md, 9).
- **Dry HMC moves by touching (L6):** filter to dryer to each separator, no elevator or chute; the separators pay into their own
  stacks, with no product bins (questions/l6-dry-mill.md, 6, 7).
- **Each separator takes all of its mineral (L6):** no misplacement or middlings.
- **No new L6 sounds:** the dryer uses Wildcatter's fan, the separators its motor hum.
- **Every piece of one rock reads the same (L8):** the X-ray sorter's 3 % and 5 % errors stand in for the real spread inside a rock
  (questions/l8-xrt.md, 4).
- **Light ores need the X-ray sorter in reverse (L8):** graphite, magnesite, borax, bauxite, spodumene and bentonite read under quartz,
  so at a normal step they go to waste; LOW in reverse keeps them. The platinum reef's platinum cannot be seen (questions/l8-xrt.md, 5).
- **The X-ray sorter's air is a running compressor, not a pressure (L8; kept, Tim 2026-11-19, until Wildcatter has plant air with flow):** its own 160 kW compressor touching it, not Wildcatter's
  instrument air, which has no flow model (questions/l8-xrt.md, 6).
- **No sizing screen (L8):** the sorter takes the game's crushed and gravel classes as they come (questions/l8-xrt.md, 8).
- **The X-ray sorter's compressor hums (L8):** the sorter has its own loop since wave A; its compressor is Wildcatter's motor hum.
- **The skip dumps silently (L4):** the hoist house has its own loop since wave A.

- **Dry tails do not ride belts (P4):** belts carry rock by kind and size, and dry tails are not a rock kind. The filter drops its
  cake into a load-out bin under it, a container under its chute, or onto open ground (questions/p4-dry-stack.md, 4).
- **Thickened tails are marked tails slurry (P4):** Wildcatter 0.5.1 has no product for them, so the underflow is tails slurry whose
  assay carries its solids. Wildcatter's lined cell counts it as plain tails. A `THICKENED_TAILS` product is proposed for Wildcatter.
- **Old P4 sounds:** the press and thickener reuse existing sounds; the hydraulic whine and the cake's thud are still for an art
  wave. The dozer has its own loop while it moves (wave A).
- **`pit_dozer_cut` fixed (films-hi04):** cutting on a grade, the dozer read its own cut, two blocks under its tracks before its
  box came down into the last step, as a crest; the crest is now looked for under its own cut's floor (questions/films-hi04.md, Fixed).
- **The dozer's tracks (heavy-iron-fixes):** its track shoes' grousers slide along both runs as it rolls and it is drawn pitched and
  rolled on the ground under its tracks; turning on the spot, its tracks do not counter-rotate, and its box (as every pit machine's) is
  still level; each shoe's end is drawn on the track's side, so it is seen running from beside the machine (films-hi04). No compaction: spreading lays 1 m lifts, but nothing counts passes or firms the stack (questions/heavy-iron-fixes.md, 7).
- **A load-out needs room to loop (P4):** a truck leaves a load-out round a balloon loop needing about 40 m beyond the gate and 25 m
  to its right; it halts and says so if it cannot loop within 3 minutes.
- **Loads are tipped where the truck stops (P4):** a DUMP POINT stake is moved by the player as the crest advances; nothing moves it.
- **Art (2026-11-09 art wave):** no `*_placeholder` texture is left. The pit machines', locomotive's and car's skins are painted by
  their generators in Ludo materials (`art/source/vehicle/`, `tools/models/skin.py`); muck, the survey stakes, the hand-line machines,
  the reagents, the by-products, the survey book and the vehicle icons are Ludo art (`art/source/PROMPTS.md`). Still vanilla:
  the rock-size items (crushed, gravel, sand, fines), nuggets, minerals and concentrates share one vanilla icon per kind (cobblestone,
  gravel, sand, clay, iron nugget, raw iron, gold nugget) across every rock; they were never on this list and are a wave of their own
  (`docs/questions/art-wave.md`, 5). P3's and P4's art followed in the same way (`docs/questions/art-p3.md`): the blasting items,
  blocks and collars, `dry_tails` and the dozer's icon are Ludo art, and the drill's and emulsion truck's skins are painted in the
  swatches (white paint added for the truck). The matrix fill point and P4's four parts use Wildcatter's materials. P5's three
  icons (the trailing cable, the ultra truck, the hydraulic shovel) are Ludo art too (`docs/questions/p5-big-machines.md`, 36).
- **A pit machine is drawn level (P1).** It climbs a step a block at a time and is not pitched on a ramp; only the track dozer is drawn
  on the ground under it (heavy-iron-fixes).
- **A pit machine's box is a box (P1):** its real length and width turned with it, so at a diagonal it stands wider than it is.
- **The loader works where it stands (P1):** it digs the face in front of its bucket and dumps into a truck within 4 m of the bucket,
  without driving between; the driver moves it. A self-running loader edges up to 5 m toward a face out of reach (P5), no further.
- **A truck's route is only as good as its stakes (P2a):** it drives straight between stakes and turns round in the open at the
  stake before an end (about 25 m). It does not find its own way round anything the survey missed between samples.
- **The dispatch office's model is a first pass (P2b):** a site office drawn in Wildcatter's materials (no new textures); its radio
  mast is short, kept inside its 3 x 3 x 3 cells.
- **A parked truck waits on the road (P2b):** it parks in its lane at the PARK stake, not off to the side in a parking bay, so park
  a route's trucks on a stake clear of the road or on a spur.
- **One office per route (P2b):** a route on two offices answers to the first whose radio reaches the truck. Trucks are not moved
  between routes by dispatch: a truck's route is still set with the survey book.
- **TONNES is the last hour of game time (P2b):** 72,000 ticks; it needs an hour's running to settle, and its loads are kept only
  while the office is loaded (it keeps its own chunk while it has routes).
- **Turning round on a straight road leaves a truck off the line (P2a, found in P2b):** after turning on full lock at the stake
  before an end it is some 15 m to one side and backs in at an angle. A truck whose tail passes the end within 4 m of the line now
  stops there (before, it circled behind the end for ever); it may tip up to a few metres past a DUMP POINT stake.

- **The old `dewatering_pump` is a legacy block (R6c):** no recipe, out of the creative tab, doing nothing. It was to go in the release after 0.1.0 (Tim, 2026-11-19, C26; docs/questions/tbm-gaps.md 8); it is still in 0.3.1. Its removal is planned for the next backlog wave, once Tim confirms it.
- **The running machine collides as one box (R6b),** not the parts' exact shapes, and it does not turn on the grade: the box is its outline, raised at the rear when pitched. Left with a plan (docs/questions/tbm-gaps.md 7): the game collides an entity by one box, and the bore is the machine's own 8 x 8 section, so it differs from the parts only beside the main beam and in the corners on the grade.
- **The loading point reaches a train's length behind the conveyor (TBM gaps),** 29 rows, so every car loads; nothing is drawn over it (a real back-up is longer than the train, or has a shuttle belt).
- **The reel gantry's transformer is built at the cable junction (TBM gaps),** a real part of the circuit, but at the cable's fixed end: the trailing cable's own impedance is not modelled.
- **The machine's body follows the course's smooth floor, the gantries their rails (TBM gaps).** On the grade the two can differ by up to half a block at the joint behind the track layer; to be checked in the films.
- **Standing on the moving machine waits (decided with Tim, R6).** Riding is a seat in the cab.
- **The headlight's light is a vanilla light block.** The model lamp is full bright. The entity also places `minecraft:light` at level 15 on the block above the rail, and removes it when the train leaves. That block is what actually lights the tunnel.
- **The hand-line machines are plain cubes (2026-11-09 art wave).** Stamp mill, hand screen, shaking table and magnetic separator have their own Ludo textures now, but are still one textured cube each, not models; the crushing, flotation and dump parts are real models since R3.
- **The old `tailings_pond_placeholder` is a legacy part (4d):** no recipe, out of the creative tab; an old plant's pond goes on working. Wildcatter's lined cell takes tails now. A few scenes still end their line in it, as it can read the tails' assay and the tower does not keep one. To go with the other legacy parts (above); still in 0.3.1.
- **Still staged in the playthrough (R10, 4d, 13i):** the PLC's control deck, its 24 V steam set and the control cable to each machine, placed rather than crafted (not in the bill), digging the pit, the gas and diesel in the generators, the acid in its tank, the hole and the bucket of water under the pump, the raw materials, the forced chunks, and peaceful difficulty (a creeper in the pit killed the player during the placing in one run). The plant's water is real now, from the process pump and the cell's decant.
- **The scavengers' concentrate has its own thickener and filter in the playthrough (4d),** only as that was the shorter layout; a pipe to the main thickener works too.
- **Concentrate is mineral only (R4b; kept, plant-gaps decision 10).** The bank's concentrate carries the recovered mineral at 30 % solids; the gangue in a real concentrate, and the thickener's overflow water, are left out. Since the assay is in kg (plant-gaps) its mass is the real mineral's.
- **Fines items have no use now (R4b; kept, plant-gaps decision 11).** The plant makes fines slurry; the `fines_*` items stay registered for old worlds.
- **A train waits over the pocket where no signal guards the dump (plant-gaps).** With a block signal whose section holds the dump it waits at the signal.
- **The rock breaker is a pickaxe (plant-gaps).** Oversize on the pocket's grizzly is broken by a click with a pickaxe, or lifted off by hand; no powered breaker yet. The share, one item in a hundred, is proposed.
- **A blocked belt stops at once (plant-gaps).** A run whose head end cannot deliver stops where its rock is; there is no spill or chute switch to reset.
- **The sorter screen is drawn by code (plant-gaps):** flat panels, no texture, a "W" button a side.
- **Holds (R4a, proposed):** a dry part holds one 2.7 t block; a slurry part about 10 s of its flow; a belt can carry three times the plant rate; the grizzly passes 30 %, the screen 15 % of crushed and 40 % of gravel; the screen's gravel face takes 35 % of crushed (plant-gaps); an ingot counts 100 kg of metal in the assay (plant-gaps).
- **Old items (R3).** `flotation_cell` and `dump_station` are kept as items that craft back into iron, to go with the other legacy parts (above); still in 0.3.1.
- **One node a metre of track (R5b).** Each rail is a node on Wildcatter's circuit, and Wildcatter solves at most 12,000 nodes in one circuit (grid included; 4,000 before 0.11.0): a very long drive needs its own rectifier further in, on track not joined to the first. Past the limit the track is dead and says so: the rectifier's readout, a stopped train's status and a chat line to players near it ("TRACK TOO LONG"). A line split by unloaded chunks loses its far end until they load.
- **The client scenes run with the world rules on (answers):** they make a new world. A scene whose TBM runs over a minute with no fan
  stops, NO VENTILATION.
- **Train damage is a config file, not a gamerule.** `config/tailings-train.properties`. Missing file means damage is on and the amount is 8.
- **Couplings never break (R5a).** Decided with Tim: a loaded 10-car train would need about 215 kN on the 1-in-2 decline. Breaking couplings and cut cars rolling back wait.
- **Sound levels are not tuned by ear (R8).** The volumes in `sound.md` were set from the files' levels. The tests prove each sound starts, not how it sounds together. The films have no audio: `screencapture` can only record a microphone.
- **Silent for now (R8).** The traction rectifier, the small phase 1 machines, the reel gantry, and the wheels of an unpowered car. A plant part's sound does not follow its load.
- **What the playthrough still stages:** digging the pit, the gas and diesel in the generators, the mill's and cyclones' water, and handing over raw materials and reagents; the gensets and unit substations are set by helper, not by hand. Its chunks are force-loaded: the plant stops if its chunks unload (no ticket on plant parts). The individual film scenes still force-run their parts.
- **The playthrough's waste bin backs up in about 90 minutes of driving (R10).** 992 items in 11 game minutes against 8,192. The ways out are built (DESIGN.md, "Dump and signals"): a belt under the bin to a `heap_pad` (100 blocks, leached at a tenth of the plant's rate) or to hoppers and chests at its head end, which take the rock as items. The playthrough runs 11.5 minutes and builds neither; a real waste dump waits for open pit P4.
- **Selective flotation (4e) is not in the playthrough:** proved by unit tests, NeoForge scenes and a force-run film only. Its figures, 300 g/t of zinc sulfate above all, are proposed, and its recipes are placeholders.
- **Phase 4 parts' recipes are placeholders (4a-4c),** as the rest of the plant's: eight iron around a copper ingot.

Other stand-ins worth knowing:

- Powered-machine recipes are eight iron and one copper, for every plant part. The ramp, pocket and bin are iron around a hopper. The belt is leather over iron.
- Slope, stair, landing, and mine floor are not crafted. The drill cuts them from mined stone.
- The eight-slice ramp is a cuboid stand-in for a smooth mesh. Vanilla JSON models cannot be an arbitrary wedge.
- The dump's "sensor sorter" is a slot map, not an X-ray sorter.

## Decisions already made

1. Plain mining is 25% of the block. Tailings does not change Wildcatter's drop. Decided 2026-11-02.
2. The played steps are even 2x / 3x / 4x. 4x pays 95%, a written exception. Decided 2026-11-02.
3. Vanilla iron, copper, and gold are on the same ladder. One plain smelt is 1 ingot. Decided 2026-11-02.
4. The drill program is a GUI, with rail, gravel, cobble, segments, and a water bucket slot. Decided 2026-11-02.
5. Haulage is Tailings mine rail and mine cars, not vanilla minecarts. Decided 2026-11-02.
6. Chunk loading is a ticket on the drill and on each train. Decided 2026-11-03; since R1 (2026-11-05) it is one `tailings:runner` ticket that times out on its own.
7. Packaging is its own jar that requires Wildcatter. Decided 2026-11-02.
8. Only ore blocks feed the plant (Silk Touch, the TBM, blasting); raw ore items and mined drops get no plant value. Fortune and Silk
   Touch stay as vanilla has them. Diamonds stay vanilla. Decided 2026-11-10 (answers #3, #4).
9. A rule that changes how an existing world plays is a per-world rule, on in new worlds and off in existing ones, changeable by
   command. Decided 2026-11-10 (answers #23).

10. No extra vanilla ore joins the ladder: redstone and lapis get no new source (specs-tailings.md, X-2). Decided 2026-12-17.
11. The copper smelter line stands as built. Flyrock always strikes whoever stands in the open, a tunnel ring is 18 pieces, and a raise
   is left unlined. Decided 2026-12-17.
12. By-products stay paid at ten times their real share, as a game scaling, until they have a use. Decided 2026-12-17.
13. A hopper under a part that pays nuggets takes whole items only. Decided 2026-12-17.
