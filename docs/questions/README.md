# Questions for Tim (decided while he was away, 2026-11-09)

Tim (2026-11-09): "make decisions best recommendation and complete the rest of these two mods leaving questions for when I get back".
Each file here is one wave. Each entry is a decision taken on the best recommendation, with what was chosen, why, and the
alternatives, so it can be changed when Tim goes through them. Nothing here is final until he has.

Format of an entry:

### N. The question
- **Chosen:** what was built.
- **Why:** the reason, with the real-world counterpart.
- **Alternatives:** the other options and what they would change.

## Start here: three entries wait on Tim

Since 2026-12-17 three entries wait on Tim, all in [backlog-wave1.md](backlog-wave1.md): the rhenium item's size (1), a relay that
trips up to 0.15 s early (2), and the nuggets a hopper still takes because nothing packs them (6). The old "Start here" list (20 items across both mods) was all answered on 2026-11-10: see
[answers-2026-11-10.md](answers-2026-11-10.md), which the builds follow. Every decision file left after that was accepted as built or
answered on 2026-11-19, from the lead's review page of everything still open. Tim's answers of 2026-11-19 are recorded under each
entry: a file accepted whole says so under its title, and an entry with its own answer has a "**Tim (2026-11-19):**" line. Where an
answer still has to be built, that line ends "built in" and the commit. Decisions taken while building the 11-19 answers are in
[wave-a.md](wave-a.md).

## Every file, by wave

| Mod | File | Entries | What |
|---|---|---|---|
| Tailings | `lead-decisions.md` | 4 | the lead's own calls (ground tips, the dispatch film, the release, raw ores) |
| Tailings | `p2a-open-pit.md` | 5 | self-driving trucks: turning round, look-ahead, one-way holds, the dump pocket, a dry fuel bay |
| Tailings | `p2b-dispatch.md` | 12 | the haul dispatch office |
| Tailings | `p4-dry-stack.md` | 20 | the tailings filter, the load-out, dumps, berms, the track dozer |
| Tailings | `p3-blasting.md` (branch `p3-blasting`) | 19 | the blasthole drill, charging, the blasting machine, the shot |
| Tailings | `tbm-gaps.md` | 12 | the TBM, its gantries and the mine trains |
| Tailings | `plant-gaps.md` | 12 | belts, feed faces, the grizzly, the playthrough's plant |
| Tailings | `plc-13i.md` | 7 | the last PLC signals (sorter, TBM course, slurry) |
| Tailings | `art-wave.md` | 5 | the Ludo art and the vehicle skins |
| Tailings | `art-p3.md` (branch `p3-blasting`) | 7 | the blasting and dry-stack art |
| Tailings | `playthrough.md` | 4 | the playthrough fix: motors run on 60 s, failing fast |
| Tailings | `l2-l3-trains.md` | 20 | battery locomotives and their charger, bottom-dump cars over a track grizzly (merged) |
| Tailings | `l1-ventilation.md` (merged) | 19 | the drive's fan, duct, booster, the TBM's duct cassette, stale air |
| Tailings | `l4-shaft.md` (merged) | 21 | the shaft and hoist: headframe, hoist house, skips in balance, the measuring flask, the headframe bin |
| Tailings | `heavy-iron-fixes.md` | 19 | the Heavy Iron fixes: flyrock and the muck pile, the dozer's tracks and spreading, the round bore, the cage |
| Tailings | `l5-paste.md` (merged) | 22 | paste backfill: the paste filter, mixer and pump, fill bulkheads and outlet, curing, cement |
| Tailings | `l6-dry-mill.md` (merged) | 16 | the dry mill: scavenger spirals, the fluid-bed dryer, the three separators, the HMC bag |
| Tailings | `l7-dms.md` (merged) | 16 | dense-medium separation: deslime screen, DMS cyclone module, drain-and-rinse screens, medium recovery, ferrosilicon |
| Tailings | `l8-xrt.md` (merged) | 16 | the X-ray ore sorter: reading a piece's atomic number, the threshold steps, its own compressor, light ores |
| Tailings | `gaps2.md` (branch `gaps2`) | 8 | known gaps closed by adding: fuel bay pipe scene, press and load-out PLC points, paste filter and mixer gauges, the headframe bin into a hopper, a wall breached beside wet paste, paste curing while unloaded, muck on paste |
| Tailings | `p5-big-machines.md` (branch `p5-big-machines`) | 38 | the pit switch house, trailing cables, the ultra truck, the hydraulic and rope shovels |
| Tailings | `p6-dragline.md` (branch `p5-big-machines`) | 20 | the walking dragline: its parts, strip, cast, walk, power, PLC points on its outlet |
| Tailings | `p7-pit-line.md` (branch `p5-big-machines`) | 44 | the gyratory and stockpile (P7a), the SAG line (P7b), pit flotation and the 45 m thickener (P7c) |
| Tailings | `quests.md` | 8 | the quest book chapter on Wildcatter 0.8.0: its order, tasks, milestones, rewards, the zircon compat |
| Tailings | `specs-tailings.md` | 56 | the specs written for every remaining idea (P5 to P7, mills, shaft and hoist, ventilation, sorting) |
| Tailings | `plant-motion.md` | 3 | the crushers and apron feeders move (2026-11-19) |
| Tailings | `wave-a.md` | - | Wave A (2026-11-19): decisions taken building Tim's 11-19 answers |
| Tailings | `dragline-hand-control.md` (branch `spec-dragline-hand`) | 8 | Wave B (answered 2026-11-19): the dragline by hand, highwall and spoil failures (world rule `slope_failures`) |
| Tailings | `copper-smelter.md` (accepted 2026-12-17) | 19 | the by-product plant's missing concentrates (bug fixed), the copper smelter line from concentrate to ingot |
| Tailings | `dozer-stockpile.md` (accepted 2026-12-17) | 3 | the dozer on the coarse-ore stockpile (bug fixed): it takes stockpile rock and lays it back crushed |
| Tailings | `backlog-wave1.md` (branch `backlog-wave1`) | 6 | Backlog Wave 1 (2026-12-17): the rhenium item, the relay's early trip, the rope shovel's PLC answers, selectors, loose nuggets, nuggets that never pack |
| Wildcatter | `ammonia-plant.md` | 14 | the ammonia plant (0.6.0) |
| Wildcatter | `phase14-gas-power.md` | 19 | Phase 14b-e: gas and power quick wins (and the solver's closing angle) |
| Wildcatter | `protection-gaps.md` | 28 | relays, switchgear, poles, service drops |
| Wildcatter | `plant-crane-gaps.md` | 16 | plants and cranes |
| Wildcatter | `art-wave.md` | 7 | the Ludo art |
| Wildcatter | `plc-gaps.md` | 12 | PLC gaps: cable cores, the 24 V supply, rack owners, ladder jumps, FBD wire routing, every signal run in the world |
| Wildcatter | `misc-gaps.md` | 9 | steam plant lines, the 1 MW alternator, land rig cables, coke oven gas derating, spool icons |
| Wildcatter | `phase15-oilfield.md` (branch `phase15`) | 25 | salt domes, drilling mud, the BOP and blowouts |
| Wildcatter | `phase16-uranium.md` (branch `phase16`) | 30 | ADU and the calciner, cathode H2, ash bed, KOH, product assay, spin-up, cooling, ISR CO2, bleed, satellites |
| Wildcatter | `phase17-ferroalloys.md` (branch `phase17`) | 19 | the furnace transformer, the SAF at PF 0.80, the capacitor bank, the moly roaster, the aluminothermic vessel |
| Wildcatter | `phase18-phosphate.md` (branch `phase18`) | 22 | phosphoric acid, gypsum, TSP and DAP, potash, uranium from phosphoric acid (first cycle) |
| Wildcatter | `phase19-reactor.md` (branch `phase19`) | 21 | containment, PARs and igniters, the relief tank, LTOP, heat-up, delta-T trips, dry casks, contamination, inspection |
| Wildcatter | `specs-wildcatter.md` | 103 | the specs written for every unscheduled idea (see `docs/ideas-plan.md`) |

Films of the waves were sent to you in the session as they were made.
