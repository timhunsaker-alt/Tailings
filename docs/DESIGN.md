# Tailings — Design

This is what the code on `main` does. The reasons for the recovery numbers are in [VISION.md](VISION.md). Machine specs that were written before the code are in [multiblocks/](multiblocks/). Where a spec and the code disagree, the code wins, and the gap is listed in [ROADMAP.md](ROADMAP.md).

Package root: `dev.wildcatter.tailings`. Mod id: `tailings`. Recovery, rock lists, milling, the plant math, and haulage rules are plain Java. World behavior is in `block`, `entity`, and `client`.

## Recovery ladder

`recovery.RecoveryRoute`. A later route replaces an earlier one. The fractions are not added. No route may pay more mineral than the block holds. `Recovery` enforces that, and the unit tests check it.

| Route | Percent of the block | Played multiple | Where it is paid |
|---|---|---|---|
| Plain mining and smelting | 25% | 1x | Vanilla or Wildcatter. Tailings does not change the drop. One drop is read as 25% |
| Gravity or magnetic concentration | 50% | 2x | Shaking table and magnetic separator, on sand |
| Flotation | 75% | 3x | A full flotation bank, on fines |
| Full recovery | 95% | 4x | Scavenger cells, regrind and cleaners, then leach, CCD and electrowinning on the tails (multiblocks/full-recovery.md, Phase 4). 95/25 is 3.8. The even 4x is the written exception, paid at the cells. The mass paid is still 95%, not 100% |

Vanilla iron and gold hold four ingots in the rock list, so plain smelting is one ingot and the 50% route is two. Vanilla copper holds fourteen (Tim, 2026-11-19; specs-tailings.md X-3): plain mining drops 2-5 raw copper, 3.5 on average, so its ladder is 3.5 / 7 / 10.5 / 14, paid through copper nuggets. The flotation bank pays three quarters of the block for copper and gold. Iron does not float. It is the magnetic mineral.

## Rock and the size ladder

`rock.Rock` is every feed. Only ore blocks feed the plant (Silk Touch, the TBM, a blast): raw iron, copper and gold, and every
Wildcatter ore's mined drop (`wildcatter:galena` and the rest, what Fortune multiplies), are no plant feed (`block.Feeds`; Tim,
2026-11-10, questions/specs-tailings.md X-1). `rock.SizeClass` is `crushed`, `gravel`, `sand`, `fines`. The item id is `tailings:<size>_<rock>`, for example `tailings:sand_granite`. Fines are made only by the ball mill. The stamp mill and the jaw make crushed rock from a whole block. The hand screen, the double-deck screen, and the cone move crushed rock to gravel and gravel to sand. Sand does not become fines on a screen.

Country-rock traces are fixed kilograms, crustal abundance times the same tenfold game factor Wildcatter uses. Granite's zircon is 8 kg, matching the crushing-circuit spec. Ore blocks hold `Mineral.blockAmount()` (density in t/m³ × 1000 × the game grade). Vanilla iron and gold hold 4 ingots, copper 14.

What each country rock holds (`Rock`'s static list):

| Rock | Minerals (kilograms unless noted) |
|---|---|
| Cobblestone, stone | Iron 0.02, sphalerite 0.4, galena 0.3 |
| Granite | Zircon 8, monazite 0.6, cassiterite 0.675, molybdenite 0.068 |
| Diorite | Iron 0.05, ilmenite 5 |
| Andesite | Copper 0.04, gold 0.004 |
| Deepslate | Iron 0.02, sphalerite 0.4, galena 0.3, pentlandite 5, chromite 30 |
| Tuff | Uraninite 0.5 |
| Sandstone | Zircon 5.75, ilmenite 12.65, rutile 1.15, monazite 0.69, uraninite 0.2 |

Cobble and granite therefore do not make the same sand. Granite sand is a zircon feed. Cobble sand is a trace sulfide and iron feed. The crushing circuit keeps those rocks as separate items the whole way down the ladder, so the dump must not mix them if you want the right concentrate.

`rock.Separator` is only `GRAVITY` or `MAGNETIC`. Phase 1 pays a mineral only when the rock contains it and the machine matches:

- Magnetic separator: iron (vanilla iron ore, and the iron trace in country rock).
- Shaking table: copper, gold, zircon, ilmenite, rutile, monazite, cassiterite, chromite, acanthite, scheelite.

A concentrate that smelts is paid as the ingot (`phaseOneProductId`). Otherwise the machine pays `tailings:<mineral>_concentrate`. Those concentrate items are zircon, ilmenite, rutile, monazite, chromite, and scheelite, and (copper-smelter #1) pentlandite, molybdenite, cobaltite and platinum, the floating minerals with no ingot, which the pressure filter packs nine nuggets to one; the by-product plant takes pentlandite and molybdenite concentrate. A concentrate of a Wildcatter mineral crafts one for one into that Wildcatter mineral (the same mass). Cassiterite pays tin ingots, acanthite pays silver ingots, copper and gold pay their ingots.

Country rock does not emit a whole ingot from a trace. The kilograms go into `NuggetBank`. A nugget is one ninth of a mineral item, and a mineral item is one quarter of the block (the 25% yield). Nine nuggets, shapeless, craft the mineral item. Iron and gold nuggets are vanilla. Every other nugget is `tailings:<mineral>_nugget`.

`Mineral.floats()` is the 75% set: galena, sphalerite, pentlandite, molybdenite, cobaltite, acanthite, platinum, copper, gold. The bank pays three products for an ore or a vanilla metal, and nuggets for country rock.

## The concentrator

`plant.Machine` is one true-size part. 1 block is 1 metre. Watts are the motor. `INDUSTRIAL` is Wildcatter 480 V. `MEDIUM` is 4.16 kV. The ball mill is the only medium-voltage motor. The grizzly is unpowered steel.

Since R3 every part is a Wildcatter big part (`block.TailingsPartBlock` extends Wildcatter's `BigPartBlock`):
- **Placing and breaking:**
  - one item fills its real size, with Wildcatter's ghost outline and "needs W x D x H m of clear space";
  - breaking any piece breaks the whole part and drops the one item, and its contents (R1);
  - a click on any piece is the main cell's.
- **Collision:** read from `assets/tailings/shapes/<id>.json`, which the model tool writes.
- **Motor box:** on the west face of the main cell, turned with the part (`TailingsPartBlock.boxFace`); no other face takes a cable.

**How the crushing circuit runs (R4a, docs/multiblocks/crushing-circuit.md):**
- **No controller.** Each part's block entity runs its own `block.stage.Stage` (`Crushing`, `Grinding`, `Belts`): it runs its motor while it has feed, and works at its share of 50 t/h (`plant.PlantRates`) times its motor's output, only as fast as its product has somewhere to go.
- **Dry rock is kg, not items** (`plant.RockLoad`: kg of each rock and size class). One rock item is one 2.7 t block. Items exist only where the player hands rock in (a bin, the grizzly, any dry part by hand or hopper) or takes a product out (the screen's sand, as items, when no belt is on its sand face).
- **Belts:** a run is the belts of one axis end to end, level or a block up or down. The `conveyor_drive` touching an end is its head; it holds the run's load (30 s of flow) and puts it into what the head end touches: ahead, under, ahead and under, beside, then over. It moves only with a running 7.5 kW drive for each 30 m of run (NO DRIVE).
  - **Transit time (plant-gaps):** rock rides at the belt's 2 m/s (`PlantRates.BELT_METRES_PER_SECOND`) from where it dropped on to the head end (`plant.BeltTravel`), so a 20 m run takes 10 s; the drive delivers only what has arrived ("carrying ... s from its head end"). A run whose head end is blocked stops, as a real belt trips on a full chute.
  - **Drawing:** each belt block draws lumps of the run's main rock for the kg riding on that metre, sliding at 2 m/s while the run moves (`client.BeltRenderer`); a stopped run's lumps stand still. On a grade the run is drawn as one straight belt between its steps, 1 in 1 to 1 in 4 (`plant.BeltGrade`; crushing-circuit.md, "A belt on a grade"), and the lumps ride up or down it.
  - **Into a hopper or chest:** a vanilla container at the head end (under it, ahead, or ahead and under) takes the run's rock as whole items, one item for each 2.7 t of one rock and size: sized items (`tailings:gravel_granite`), or the rock's block for unbroken rock.
- **Feed faces (plant-gaps):** a part takes rock only through its feed face, from a belt's head end or a part's output face (`Stage.feeds`): the grizzly, cone and heap pad over their top; the screen and ball mill over the top of their north (feed) end, the first third of their length. The jaw takes rock only from its grizzly, and an ore bin only from its sorter; any dry part still takes rock by hand or hopper.
- **Where product goes:** out of a part's output face onto a belt, or into a part whose feed face that is (an ore bin over a grizzly's top). A part beside an output face is no chute.
- **The parts:**
  - grizzly: unbroken rock; 30 % passes the bars to a belt (or part) on its east face as crushed rock, the rest drops into the jaw under it (NOT BUILT without one);
  - jaw: unbroken to crushed, out of its south face;
  - screen (3 x the plant rate, for the circulating load): 15 % of crushed and 40 % of gravel pass 6 mm as sand, out of its east face; the oversize out of its south face to the cone. **Gravel face:** with a belt on the west face of its south (discharge) end, the 6-40 mm between the decks goes out there as aggregate instead of round to the cone: 35 % of crushed rock (proposed) and all of the cone's gravel that is not sand. What that belt has no room for goes round to the cone;
  - cone (2.5 x): crushed or gravel to gravel, out of its south face back to the screen;
  - ball mill: sand and the cyclone underflow (first), water from a Wildcatter pump; mill discharge at 70 % solids on steel pipe at the south face of its back bottom cells;
  - cyclone cluster: mill discharge in at its north face, water from a pump; at a 250 % circulating load a 3.5th of the solids leave as fines slurry at 35 % solids on its south face, the rest goes back into the mill it touches (NOT BUILT without one);
  - ore bin: 8,192 rock items, fed by hand or hopper, out onto the belt under it.
- **Assays:** the slurry carries Wildcatter's assay (v0.3.0), keyed by each mineral's item id: the kg of the whole mineral the rock holds per kg (`plant.Assays`). Crushing liberates and recovers nothing. The vanilla metals are counted in kg too (plant-gaps): an ingot is 100 kg of metal (`Mineral.INGOT_KG`, as Wildcatter counts an iron ingot), so copper ore holds 400 kg of copper in its 2.7 t, paid as fourteen ingots (a copper ingot counts 400 / 14 kg); the filter and the cells divide by it to pay ingots and nuggets (`FilterCake.addKg`).
- **Readouts:** NO FEED, NO WATER, NO DRIVE, NOT BUILT (names the part), FULL, "its output has nowhere to go".

**How flotation runs (R4b, docs/multiblocks/flotation-bank.md):** each part draws its feed off steel pipe at the north face of its front cells into a few seconds' buffer, and puts its product on pipe at the south face of its back cells (`block.stage.Flotation`).
- conditioning tank: fines slurry to conditioned slurry, dosing the reagents per tonne of solids; copper sulfate only when the assay holds sphalerite, or zinc sulfate in its place when set SELECTIVE (NO REAGENT names what is short);
- activation tank: a selective bank's tails to conditioned slurry, freeing the held-down sphalerite for a second bank (`plant.Selective`, selective-flotation.md);
- flotation bank: needs an air blower touching it, running (NO AIR); each floating mineral's 75 % (`RecoveryRoute.FLOTATION`) to concentrate slurry at 30 % solids out of its back cell at x 6, the rest of the feed to tails slurry at x 0;
- concentrate thickener: to thickened concentrate at 60 % solids;
- pressure filter (copper-smelter.md): with a `concentrate_dryer` touching it its copper goes to the dryer, not to nuggets; with none, in a world with the `copper_shortcut` rule, its copper is paid at 85 % (the shortcut). Otherwise its cake (`plant.FilterCake`) pays a nugget for each nugget's worth, and nine of a mineral's nuggets are packed into the ladder's item (`Mineral.phaseOneProductId`) in its two output stacks, for a hopper under it or a hand (FULL: take the concentrate). A hopper takes whole items only and leaves loose nuggets, which go back into the cake when a whole item needs their stack (`Flotation.pay`, `PlantBlockEntity.canTakeItemThroughFace`; the electrowinning bank and the separators too). The nugget of a mineral with no item to pack into (`Mineral.packs` false: uraninite and 14 more, from the heap pad) is a product itself, so a hopper takes it and loose nuggets give way to it. **Bulk cake (plant-gaps):** the sphalerite a bank floats travels as `tailings:floated_sphalerite`; a filter whose feed holds it and galena together (lead and zinc concentrate piped into one thickener or filter) makes a bulk cake that pays the lead and loses that zinc to slag, as a bank fed both does, and reads "filtering a BULK cake". The scavengers' sphalerite is not a bank's and pays as before;
- tailings pond (placeholder): takes tails slurry off a pipe on any side, up to 3,400 t (FULL).

**Parts (`plant.Machine`):**
- **Crushing:** grizzly (3×2×4), jaw (3×4×4, 110 kW), screen (3×3×6, 22 kW), cone (3×4×3, 132 kW), conveyor drive (1×1×2, 7.5 kW), ball mill (4×4×6, 600 kW), cyclones (2×4×2, 45 kW).
- **Flotation:** conditioner (3×4×3, 15 kW), flotation bank (7×4×13, eight 20 m³ cells, 360 kW), blower (2×2×3, 75 kW), thickener (8×3×8, 5.5 kW), filter (3×3×5, 15 kW), tailings pond placeholder (6×2×6).
- **Dump station:** ramp (1×1×4), pocket (4×3×3), apron feeder (2×1×4, 11 kW), ore sorter (3×3×3, 40 kW), ore bin (3×6×3).
- **Belts:** `belt_conveyor` is one block a metre, laid along the way the player faces.

`plant.Reagent` doses are grams per tonne of a 2.7 t block, and one item is one kilogram. The tank keeps one item for each kilogram, or part of one, still to dose (`ReagentStock.items`) and takes the rest out as they are spent. Every reagent is required for every feed except copper sulfate, which is required only when the rock holds sphalerite.

| Reagent | Dose | Recipe |
|---|---|---|
| `lime` (quicklime) | 500 g/t | Smelt `minecraft:calcite`, 200 ticks |
| `xanthate` | 50 g/t | Shapeless: lime, `wildcatter:sulfur`, sugar → 4 |
| `mibc` | 20 g/t | Shapeless: two sugar → 4 |
| `copper_sulfate` | 300 g/t | Shapeless: copper ingot, `wildcatter:sulfur` → 4 |

**Recipes (placeholders):**
- every powered part: a shaped 3×3 of iron ingots with a copper ingot in the middle;
- the ramp, pocket and bin: iron around a hopper;
- the belt: three leather over two iron, giving 6.

**Old items:** `flotation_cell` and `dump_station` are kept for one release as plain items that craft back into 8 iron ingots.

## The tunnel boring machine

The machine is true-size big parts since R6a (`mine.TbmPart`, `block.TbmPartBlock`; docs/multiblocks/tunnel-boring-machine.md), laid out in the bore from the face back: `cutterhead` (8×8×1), `segment_erector` (8×8×2), `main_beam` (2×2×8, down the middle of the bore, the cab at its tail), and `track_layer` (6×1×3, under the beam's rear). The old 2×2×2 `dewatering_pump` stands against the beam's tail until the pump gantry (R6c). A one-block `cable_junction` takes 4.16 kV cable on any face.

`block.TbmCore` is the cab: its slots, program, stock, muck buffer, progress and advance cycle, apart from where the machine stands. `DrillBlockEntity`, at the main beam's main cell, carries it and is the machine's body as blocks: it checks every part stands where it should (NOT BUILT names what is missing), finds the junction within 16 blocks when it starts, and draws its 1 MW through it. The cable is the reel's 300 m plus a metre for each `cable_mv` item in the cable slot.

The junction is also the reel gantry's transformer: three windings from the medium-voltage side to the industrial-voltage side, wye to wye with both neutrals grounded, the ratio from the world's standard, 150 kVA at 4 % impedance (proposed), and the pump's and conveyor's 82.5 kW a constant-power star at power factor 0.85 on its secondary. It is built at the junction because a circuit part is a block and the gantry moves. The conveyor moves no muck while the secondary is under 80 % of its volts.

Started, the machine lifts (R6b): `entity.TbmEntity` takes the `TbmCore` (saved and loaded across), the parts' cells (`block.TbmMachine`, the one layout the check, the lift and the renderer share) become air, quietly, and `client.TbmRenderer` draws each cell's own model, pitched about the cutterhead, the way Wildcatter's cranes draw a part in flight. The entity's position is a function of the core: the cutterhead's cell from the origin, along the bore by the glide's progress, on `TunnelDrill.floorExact`. Stopped on the flat with its cells free it sets them back down and hands the core to the new cab; on the decline it stays and its cab still works. `block.TbmCab` is the screen's view of either. Tests and films set `TbmCore.testTicks` rather than wait 20 s a block.

The back-up (R6c) is `entity.GantryEntity`, one class for three types, drawn from the states of `block.GantryPartBlock`, which has no item and is never placed; `client.PitchedCellsRenderer` draws gantries and machine alike. `block.TbmBackup` holds where each gantry belongs (`mine.TbmGantry` rows behind the cutterhead), what is wrong behind the machine, and tows them there each tick. Each gantry runs on its own wheels (`entity.GantryWheels`, a `haul.TrainPath` along each of its two rails, saved with it): the machine says how far along the bore its front is to stand, and the rails set where it stands, its height (a block under the rail's surface at its front edge, as on the flat) and its pitch. A rail gone or changed under it, or missing ahead or behind, takes it off the track: the machine reads "NOT BUILT: needs the track under the ..." and does not cut, and the gantry goes back on by itself when the rail is back. The pump gantry carries the quench tank's water (`water`, saved on it): the cab takes it each tick (`TbmBackup.loadTank`) and hands it back (`storeTank`); no pump gantry, no tank; a pump gantry broken takes its water with it. The reel gantry is told the junction and the metres paid out, and `client.GantryRenderer` draws the trailing cable a metre at a time along the floor back to the junction and turns bars on the reel's flanges. The cab's screen follows the machine across the lift and set-down (`DrillMenu.rebind`). The core keeps their UUIDs. Standing gantries mark the track columns they cover, and a train treats the nearest as the end of the way.

An advance has two phases (`TunnelDrill`): `step` probes and cuts the face; then, once the machine has glided one block on, `line` places the ring just behind the segment erector (`RING_BEHIND`) and the floor and twin track just behind the track layer (`FLOOR_BEHIND`). If something solid is in the way nothing moves and it stops as blocked; started again, it catches up first. Until the contraption (R6b) it drives flat only: a rigid machine of blocks cannot sit on a 1-in-2 grade.

The bore starts at the cutterhead: slice 0 is the rock ahead of it, and its floor is a block above the cutterhead's bottom. An old one-block `tunnel_drill` cab drops its stock and a main beam item, and goes. Broken lining does not leak.

Geometry (`mine.DriveCourse`): an 8×8 face cut, a round 8 m bore (its 12 corner cells put back behind the ring), 18 lining segments per ring (the circle's edge, with the six floor cells left open), two rails per advance, six floor pieces, three blocks of probe ahead. Stone advances in 400 ticks (20 seconds). Deepslate is 600 ticks.

Heading is the way the machine was built. It drives a 1-in-2 decline (even slices are the upper half, odd slices are the lower half, and a pair drops one block), then flat once it reaches the target Y. The 1-in-1 option is gone (decided with Tim, R6); steep rails already laid still run, and an old program reads as 1 in 2. Floor columns, across the heading: slope, rail, stair or landing, stair or landing, rail, slope. On the flat the walkway is landings. Every track block, decline and flat, sits on gravel ballast (one gravel a block; the rail's `ballast` look). Caves under the floor are filled with cobble.

`SlopeRamp` builds eight boxes, 2 pixels of run each, low at the downhill end. Lower half rises 0 to 8 pixels, upper half 8 to 16, steep rises 2 pixels a slice up to 16. Collision uses the same boxes. The JSON models repeat that shape. They are cuboids, not a smooth mesh.

Lining: if the segment slot holds 28 crafted `lining` items, the ring uses those. Otherwise each cell is the mined stone, or cobble when the rock is not one of the floor stones. The drill holds back enough floor rock for the pieces plus a ring when it is not using segments.

Water: `DrillStock.TANK_MAX` is 256. `acceptWater` fills the tank and returns how much was voided. Lava is checked against the water already in the tank plus the water just pumped, then quench spends water. A water bucket in the bucket slot still adds one to the tank (on the pump gantry since the TBM gaps) and leaves an empty bucket; with no pump gantry it stays in the slot.

Buffer: when the muck slots cannot take the face, the drill reports that it is paused because the buffer is full. It does not set the stopped latch and it does not clear `running`. The next tick tries again. A car on the track just behind the track layer, columns 2 and 5, takes up to 64 items a tick (`Haul.TRANSFER`), and a train waits there while the machine has muck for it, until the conveyor gantry (R6c) takes over.

Inventory, in order: mine rail, gravel, cobble, lining segments, water bucket, cable, then the muck slots. The screen is `client.DrillScreen`, opened by a click on the main beam. Buttons send menu ids for target Y, flat length, stop conditions and go.

Chunk tickets (`block.ChunkRunner`): while running, the drill refreshes a `tailings:runner` ticket every 20 ticks on three chunks: the cab, the face cell, and the cell `PROBE_BLOCKS` (3) ahead. The ticket type is persistent and times out 200 ticks after its last refresh, so nothing removes it by hand. While a locomotive ticks it refreshes the same ticket on the rail chunk and the chunk one block ahead. 

The parts' recipes are placeholders: eight iron ingots around a copper ingot; the junction is seven. The pump recipe is eight iron ingots around a water bucket.

## Ventilation of the drive (L1)

Spec: [multiblocks/ventilation.md](multiblocks/ventilation.md) (draft, decided on recommendation); decisions in
[questions/l1-ventilation.md](questions/l1-ventilation.md). The figures are in `mine.Airflow` (unit-tested in `AirflowTest`).
- **World rules, on in new worlds** (`OptInRules`, see "World rules"): `ventilation_interlock` stops a TBM after 60 s with no duct
  air at its back-up, NO VENTILATION (it holds, and drives on when the air is back); `stale_air` gives a player in a drive's stale air
  Mining Fatigue I after 30 s and Weakness I after 2 minutes, cleared after 5 s of fresh air. Off (a world saved before them), both
  are readings only.
- **The air:** the bore needs 0.3 m/s over its 36 m², 10.8 m³/s. The `vent_fan` (3 x 3 x 5, 75 kW, a plant part on the industrial
  tier, `block.stage.Vent`) runs whenever its motor may and once a second reads its duct out of its south face (`VentNetwork.read`):
  `vent_duct` blocks, joined like pipe, and any `booster_fan` (2 x 2 x 3, 30 kW) the duct enters at its north face. The fans' curves
  (3 kPa and 1.5 kPa shut off, 25 m³/s free, scaled by the fan laws for the motor's output) against the duct's Darcy friction (1.4 m,
  f 0.02) and 1 % leakage a 100 m give the air at the line's farthest end. The line (`block.VentState`) is saved with the fan; a cell in
  a chunk not loaded is taken as last read, and a fan with duct keeps its chunk with the `tailings:runner` ticket.
- **Fresh** (`VentNetwork.airAt`): within 30 m of a line's end or 5 m of its duct, with 10.8 m³/s. A **drive** is out of sight of the
  sky over the TBM's floor, walkway, slope, rail or switch. Stale air near tuff or sandstone reads RADON (a reading only).
- **The TBM** reads the air at its back-up's tail once a second (`TbmCore.setAir`): its screen (`air 0.33/0.30 m/s, duct 64 m`), its
  readout and its junction's AIR AT BACK-UP (4-20 mA over 0-15 m³/s, the junction's eleventh point). Its reel gantry takes a
  `vent_duct_cassette` (100 m, by a click, when under 10 m is left); each block advanced it pays a metre of duct out at the crown of
  the bore's left side just behind the conveyor gantry (`TbmCore.payDuct`), with a second metre where the decline drops.
- **The fan's PLC points:** the motor's, and FLOW (4-20 mA over 0-15 m³/s) as its seventh.
- **The gas detector** (`gas_detector`): held in a drive it reads the air each second on the action bar; a click reads it once.

## Haulage

`haul.Haul` is the numbers. A real Granby car is about 3 t (`REAL_CAR_KG`). That constant is documentation. The game car holds `CAR_STACKS` 9 times `STACK` 64 = 576 items of any mix. `MAX_CARS` is 10. The dump pocket holds one such train (`POCKET_ITEMS`). Each product bin and the waste bin hold 8192. The rectifier is 300 kW (`RECTIFIER_WATTS`), 480 V AC in. The DC side stays inside the block. There is no DC tier in the solver.

Speed: one block every 7 ticks on the flat, every 14 ticks on a grade (`Motion`). About 3 m/s on the flat, half of that on the decline.

### Rail

`mine_rail` is one block, with facing, grade (`flat`, `lower`, `upper`, `steep`), look (the mined stone), and rack. Rack is set on declines. The conductor is part of the block. `Conductor.live` is true for the whole section a rectifier is feeding, not only under the locomotive. Walking it does not shock. `MineLightBlock` and `BlockSignalBlock` refresh from a neighboring fed rail. A lit mine light is level 15. A lit signal is level 12.

`mine_switch` is its own block, not a subclass of the rail (a subclass could not add `thrown` in time for the default state). Thrown, travel leaves clockwise: north turns east, matching `Heading.turn()`. A train claims a block signal's section when it runs into it and leaves it when its last car is out. There is no crafting recipe for the switch or the light.

Rail recipe: shaped, iron and one copper ingot, two rails.

```
I I
ICI
I I
```

`I` iron ingot, `C` copper ingot.

### Locomotive and cars

Since R5a every vehicle is an entity (`entity.MineVehicleEntity`, types `mine_locomotive` and `mine_car`), and trains glide (docs/multiblocks/haulage.md). Nothing of a train is stored on the rails.
- **Placing:** a locomotive or car item on a mine rail or switch puts it there, facing along the rail the way the player looks. A car couples to the train whose next car place is within 3 m of it (`Haul.COUPLE_REACH`); sneak-right-click a car with an empty hand to couple it later. A train has up to 10 cars.
- **The track:** `haul.Track` reads the rails (through `block.RailView`): from a cell, the next is the rail beside it, level or a block up or down, whose surface meets it, so trains run the flat, the 1-in-2 decline and the joins both ways; a thrown switch sends a train from its toe out of its clockwise side, and back out of its toe from the branch. Each cell's centreline runs entry edge, centre, exit edge at the `RailSurface` heights.
- **The train:** the locomotive keeps the train's `haul.TrainPath` (the steps it covers, laid ahead and behind as it runs), its speed, direction and cars by UUID. Each tick it moves along the path and sets every car `Haul.SPACING` (the models' 20 px) behind the one ahead; positions, yaw and pitch sync as entity motion, so the client glides them.
- **Speed** (`haul.Traction`): power over F = m g (sin θ + 0.01), capped at 3 m/s; held to 1 m/s down the rack, slowing for the decline before it reaches it; 0.3 m/s² either way. It stops for: an unfed rail (NO POWER), a grade without rack, a signal section held by another train, a cell another train is on, a car over a full dump pocket, a car with room at the drill's loading point while the drill has muck. The loading point reaches 29 rows behind the conveyor's tail, a whole 10-car train, so a train coming up stops with its first car in reach, fills it, moves up, and so on: every car loads. At the end of the track it stops, waits 5 s and reverses.
- **Hands:** right-click the locomotive to run or hold it; sneak-right-click to reverse it. Sneak-attack a vehicle with an empty hand to break it into its item and load.
- **Derail:** track broken under the train, or ahead closer than it can stop, derails it: it stops, reads DERAILED, and the cars at the gap drop their loads. It runs again once the track under it is whole.
- **Dump and drill:** a car over a dump pocket beside a ramp tips on the move (`DumpBlockEntity.under`); the drill loads the car standing on the rail behind its cab (`DrillBlockEntity.loadingAt`).
- **Drawing:** `client.MineVehicleRenderer` draws one vehicle per entity, turned and pitched as the track runs; a car's `load` cube shows while it is loaded (synced). The headlight part is submitted again with `RenderTypes.eyes` at full brightness, and the locomotive places a vanilla light block (level 15) in the air above it, moving it when it moves a block.
- **Harm:** a moving vehicle hurts what it hits. `TrainHarm` reads `config/tailings-train.properties` once, when the server starts: `damage=false` turns hits off, `amount=` sets the damage, 8 by default. There is no gamerule.
- **Chunks:** the locomotive refreshes `tailings:runner` on every chunk its train covers and the one ahead, about once a second; they time out on their own once it stops.
- **Old worlds:** a rail saved holding an old train turns it into its entities on its first tick (`RailBlockEntity.migrate`); an old `mine_train` entity discards itself.
- **Tuning:** every rating and proposed figure is in `haul.Haul`.

Locomotive recipe:

```
III
IFI
IRI
```

`F` furnace, `R` mine rail, `I` iron ingot. One locomotive.

Car recipe:

```
I I
ICI
IRI
```

`C` chest, `R` mine rail, `I` iron ingot. One car.

### Battery locomotives and bottom-dump cars (L2, L3)

Specs: [multiblocks/battery-locomotive.md](multiblocks/battery-locomotive.md), [multiblocks/bottom-dump-cars.md](multiblocks/bottom-dump-cars.md);
decisions in [questions/l2-l3-trains.md](questions/l2-l3-trains.md). The figures are in `haul.Battery` (unit-tested).
- **The battery locomotive** (`battery_locomotive`, the same `MineVehicleEntity` class): 2 x 22 kW on a 132 V, 440 Ah lead-acid battery,
  46,464 Wh usable (80 %). It runs on any rail, fed or not, and draws nothing from a fed one. Speed is `Traction.limit` at 44 kW. The
  battery gives the motors' output over 85 % (nothing down the decline). Under 20 % of usable it reads LOW BATTERY; at 0 it stops,
  braked, FLAT. Placed, it has no battery (NO BATTERY). Right-click with a `loco_battery` swaps batteries; sneak-click with an empty
  hand on a held, standing one takes its battery out; otherwise sneak-click reverses as the trolley locomotive. Broken, it drops its
  battery too.
- **The traction battery** (`loco_battery`, `item.LocoBatteryItem`): usable Wh as custom data (`charge_wh`); one with none holds 10 %.
- **The charger** (`battery_charger`, 2 x 2 x 1, `block.BatteryChargerBlockEntity`): its plug is wired where any of its cells touches a
  NEMA L22-30 or IEC 60309 red 32 A receptacle (WRONG RECEPTACLE, NOT PLUGGED IN otherwise). On the circuit it is Wildcatter's
  `DriveLoad` on the industrial tier at PF 0.95, 20 kW while it has a battery to charge; 90 % of what it draws goes in. It charges the
  battery it holds (right-click with one; sneak-click takes it out), or else a battery locomotive standing within 3 m. PLC inputs
  CHARGING, FULL, CHARGE (4-20 mA, empty to full).
- **The bottom-dump car** (`bottom_dump_car`): over a rail on a `track_grizzly` (1 x 1 x 4) with a `dump_pocket` under the grizzly and a
  `dump_cam_rail` (1 x 1 x 4) beside the rail or the grizzly (`DumpBlockEntity.grizzlyUnder`), it drops its whole load on the move,
  and its doors (synced, drawn swung down) are open while it is there empty. A pocket that cannot take the load holds the train with
  the car over the grizzly. Granby cars dump only at a ramp and bottom-dump cars only over a grizzly; the signal before a dump counts
  only that kind's cars (`SignalBlockEntity.dumpPocket(bottomDump)`). The pocket's oversize rule applies to both.
- **Recipes (placeholders):** listed in questions/l2-l3-trains.md, 13.

### Dump and signals

The dump station (R4c, docs/multiblocks/dump-station.md):
- **Tipping:** a loaded car passing over a pocket, with a dump ramp beside its rail, tips its whole load into the pocket on the move. The pocket holds one 10-car train (`Haul.POCKET_ITEMS`); a car it cannot take does not tip.
- **Where the train waits (plant-gaps):** a loaded train waits at the block signal whose section holds the dump (`SignalBlockEntity.dumpPocket`, found by following the section's rails) while the pocket cannot take the whole train's load or its grizzly is choked: "waiting at the signal before the dump". With no signal before the dump it waits with the car over the pocket, as before.
- **Oversize on the grizzly (plant-gaps):** one item in a hundred a car tips (`Haul.OVERSIZE_SHARE`, proposed) is over the pocket's 300 mm bars and stays on them, from the load's commonest rock. 32 pieces (`Haul.GRIZZLY_CHOKE`) choke the grizzly: no car tips until it is cleared. A click with a pickaxe breaks one piece through into the pocket (a rock breaker's work, a point of the pickaxe's wear); a sneaking empty-hand click lifts them all off to the player. The Power Meter or a click reads how many are on the bars.
- **Apron feeder:** touching the pocket, with the sorter at its tail end (NOT BUILT otherwise); one stack a second while its 11 kW motor runs.
- **Ore sorter:** its screen (`block.SorterMenu`, `client.SorterScreen`, plant-gaps), opened with an empty hand: a slot for each world side, north to west, round the sorter; a rock or ore item put on a slot sets that side to it (the item stays in hand), an empty hand clears it, a side's W button makes it the waste side, and a shift-click on a rock in the inventory sets the first free side. A click on a side with a rock item still sets it straight away. Each type goes out of its side, anything unset to waste, into the ore bin touching that side; a full bin stops that type (FULL names it).
- **The waste bin backs up (R10):** a bin holds 8,192 items. Its way out is a belt under it: to a heap pad (over its top; the heap holds 100 blocks and leaches at a tenth of the plant's rate), or to hoppers and chests at the belt's head end, which take the rock as items, or, in a later wave, to a waste dump (open pit P4). The playthrough runs 11.5 game minutes and fills about an eighth of it, so it builds none of these.
- **Ore bin:** 8,192 items, out of its bottom onto the belt under it (R4a).
- An old pocket's sorted slots come back into the pocket when its world loads. The recipes are iron around a hopper.

`block_signal` claims the next 16 rails in the direction it faces as one section. A train enters only when the signal allows it. The recipe is a redstone torch over an iron ingot. The facing face uses `signal_lamp_off` or `signal_lamp_on`. The other faces use `block_signal.png`.

`traction_rectifier` is a 2×3×2 big part, on Wildcatter's DC solver since R5b (docs/multiblocks/haulage.md): a 250 V source behind 4.2 mΩ (2 % at 300 kW), its minus on earth (the running rails), its plus on every rail or switch touching any of its cells. Each rail and switch is a node of conductor rail at 0.02 Ω/km (`RailBlockEntity` is a Wildcatter `CircuitPart`); rails a block up or down the grade are joined by a span. A locomotive draws through the rail under it, a constant-power load sized from the last solve's volts, and its motors give 74 kW times the square of the volts over 250. A rail over half the rating is fed: lights and block signals beside it light, or go dark. The AC side is a Wildcatter `DriveLoad` at 480 V on the west face of its main cell, drawing the DC watts over 97 %. Its DC breaker trips at 1,500 A held for 1 s; a click resets it. A circuit of more than Wildcatter's 12,000 nodes (`Tuning.MAX_CIRCUIT_NODES`; a node a metre of track; javac copies the number in, so it is the one of the Wildcatter built against) is not solved: rails and the rectifier in it read `tooBig()`, the track is dead, the rectifier's readout and a stopped train say "TRACK TOO LONG", and players within 64 m are told once. `forceRunning` (tests) runs it without a grid. The recipe is iron, redstone, and a copper block in the middle.

```
III
RCR
III
```

## PLC signals (Wildcatter 13i)

Wildcatter's PLCs (its `docs/multiblocks/plc.md`) reach Tailings by its multi-core control cable. Every device below has a keyed
HAND / OFF / AUTO selector (a click with Wildcatter's Selector Key): HAND works as it always has, OFF holds it, and AUTO does what the
PLC says while the PLC keeps saying it. A command not refreshed for Wildcatter's stale time counts as off, so a cut cable holds the
device. A PLC never overrides protection: a stalled motor, a tripped breaker and a full bin are what they were.
While the Selector Key is held, each selector within 16 blocks is labelled HAND, OFF or AUTO over its device, as Wildcatter's are
(`ControlDevice.hoaPositions`, `HoaView`; NeoForge `hoa_labels`): the block signal, the mine switch, the TBM's cable junction, a plant
part with a point to command, the haul dispatch office and the pit switch house. A plain rail and a part with no motor have none, and
the key says so.
- **A plant part with a motor** (`PlantBlockEntity`): RUN in; RUNNING, STALLED and AUTO out; AMPS (4-20 mA over 150 % of full load)
  and FILL (4-20 mA over a belt's hold) as analog inputs. A conveyor drive's FILL is a belt scale. **The ore sorter** adds SHUT NORTH,
  EAST, SOUTH and WEST GATE: a shut gate sends that side's rock to waste. Parts with no motor have no signals; the belts themselves
  run on their drive.
- **The sorter's routing** (`plant.PlcScale`, `haul.Sorter.choose`): NORTH, EAST, SOUTH and WEST TAKES, one analog output a side
  carrying a rock code, code *n* at 4 + *n*/4 mA. 0 takes nothing of its own; 1 to 38 are `Rock`'s list in order: cobblestone,
  stone, granite, diorite, andesite, deepslate, tuff, sandstone (1-8), iron, copper and gold ore (9-11), then Wildcatter's ores:
  uraninite 12, pitchblende 13, sulfur 14, halite 15, sylvite 16, fluorite 17, heavy mineral sand 18, bauxite 19, galena 20,
  sphalerite 21, cassiterite 22, pentlandite 23, chromite 24, platinum 25, molybdenite 26, magnesite 27, dolomite 28, graphite 29,
  borax 30, spodumene 31, barite 32, bentonite 33, silver (acanthite) 34, scheelite 35, cobaltite 36, pyrolusite 37, phosphate 38.
  New rocks join at the end. In AUTO on a fresh loop a side takes its code's rock (its block item) over the screen's setting, which
  is kept and comes back when the PLC stops, in HAND or OFF, or on a code with no rock. The waste side stays the waste side; two sides
  on one rock, the first takes it. Gates and codes are refreshed every tick, so a quiet PLC opens its gates too.
- **A slurry part** (`block.stage.SlurryGauge`; the mill, cyclones, spiral bank, the tanks, banks, thickeners, filter, leach tank,
  electrowinning bank, heap pad, and since gaps2 the paste filter and paste mixer) adds LEVEL, FLOW and DENSITY, 4-20 mA inputs. LEVEL is its feed tank (the inlet buffer it draws
  into off the pipe; the mill, cyclones and heap pad read their discharge sump) over the hold it works to, so a part backed up by a
  full outlet reads full. FLOW is what leaves it by pipe over the last second, 0-60 L/s. DENSITY is its feed tank's, 1.0-2.0 kg/L,
  from each product's solids at 2.7 t/m3: mill discharge 70 % (1.79), fines, conditioned, tails and leach slurry 35 % (1.28),
  concentrate 30 % (1.23), thickened concentrate 60 % (1.61), pregnant liquor as water; a tails slurry marked with its solids
  (`tailings:solids`: thickened tails 60 %, 1.61; paste 78 %, 1.97) at those (gaps2). A transmitter clamped to it reads the same.
- **`mine_switch`:** THROW in; THROWN and AUTO out. In HAND a switch is thrown by hand (a click with an empty hand). A train's path
  through a switch that is thrown under it is broken, so it stops.
- **`block_signal`:** HOLD in, keeping the section closed even when it is clear; OCCUPIED and AUTO out.
- **`cable_junction`:** the TBM's fixed point, as the machine moves. GO in (a rising edge starts the machine as its Go button does);
  RUNNING and AUTO out; ADVANCE PULSES (one a block advanced) on a counter; CABLE LEFT (4-20 mA over 400 m) and QUENCH TANK as analog
  inputs. The machine reports to the junction its cable reaches. **Its course:** TARGET Y (-64 at 4 mA to 320 at 20) and FLAT LENGTH
  (0-400 m) as analog outputs, TARGET Y SET and FLAT LENGTH SET read back. The course takes only while the machine stands (a course
  and a GO in one scan: the course first); while it drives, the course it started on holds. A target that would move floor already
  cut is held (`PlcScale.allowedTarget`): any before the first advance, no higher than its floor while it declines, unchanged once
  it has levelled out. Heading and grade are not signals: it bores the way it was built, at 1 in 2.
- **Pull cords** are Wildcatter's `pull_cord`, wired to a PLC input like any button.

## The open pit (P1)

Spec: [multiblocks/open-pit.md](multiblocks/open-pit.md).

- **Loose ground:** `mine.Settle` is the settle rule in plain Java (unit-tested in `SettleTest`): a let-go block falls, then rolls
  toward a side where resting would leave a step of 2 or more, or 4 up in a run of 4 columns. Piles stand at 37 degrees (36 in the
  test). `pit.Loose` places muck, soil and tipped loads in the world by it, with no falling entities: at once for a blast, a dozer and
  a dragline, block by block as it pours for a haul truck (below).
- **Masses** (`pit.PitMass`): rock and ore 2.7 t a block; dirt and sand 1.6 t, gravel 1.9, clay 2.0, mud 1.8. A grass block digs as
  dirt. Soil is dirt, coarse and rooted dirt, sand, red sand, gravel, clay and mud: it goes to dumps, never to the plant.
- **Muck** (`block.MuckBlock`, `MuckBlockEntity`): holds quarters of a bank block of each item it was; a full block holds 3. It
  settles again when its ground goes. Broken by hand it drops a quarter at a time by chance; it has no loot table.
- **Driving** (`entity.PitVehicleEntity`, `pit.PitDrive`): the rider's keys come from the server's copy of their input
  (`ServerPlayer.getLastClientInput`), so the vehicle moves on the server and the client follows it. Forward and back drive or brake
  by the engine's power, left and right turn on its radius while it moves, jump works its body or bucket, sneak gets out. It steps
  up 1 block. Its box is its real length and width, turned with it; it will not turn into a wall.
- **The truck** (`HaulTruckEntity`): standing, jump raises the body over 13 s. From 35 % to 65 % of the lift its load pours out of
  the tail (`pit.Pour`; open-pit.md, Pouring): into a pit hopper under its tail (`DumpBlockEntity.tip` when the pour starts: whole
  bank blocks, all or none; soil refused; FULL), or onto the ground 1.5 m behind it, block by block by `Loose.next` (soil as its own
  blocks, rock as muck at 4 quarters a bank block), each block's resting cell found by the settle rule when the pour starts with the
  cells still on their way held. The pile is let go far enough behind the tail to stay clear of the body. Each block drops off
  the lip and runs to its cell at 2.4 m/s; the pile sets rim first, a layer at a time from the bottom; the client draws the load as one wet sheet from times in the truck's synced data (`client.PourRenderer`), and the body's load thins. The pour
  is saved with the truck; a truck removed mid-pour sets what is on its way at once. `tip(level)` tips all at once (tests). On the ground a load goes out to the nearest whole block (soil) or quarter (rock) and the rest spills; the
  hopper keeps what is under a whole block of each ore and makes it up with the next load, so the truck comes away empty.
- **The loader** (`WheelLoaderEntity`): jump with the bucket empty digs up to 20.4 t from the face in front of the bucket (5 wide,
  6 high from its own floor, 3 deep, top down), soft ground or muck; a pass is 25 s. Jump with the bucket full dumps it into the
  nearest truck within 4 m of the bucket's lip; 15 s. Standing rock reads "hard rock: blast it first".
- **The pit hopper** is a `DumpBlockEntity` (as the rail dump pocket) with its own capacity, so the apron feeder, sorter and ore
  bins downstream work unchanged.
- **Sound:** the vehicles use Wildcatter's `diesel_idle` and `diesel_load` loops while their engines run; tipping and loading use
  `tailings:muck_tip` and `muck_load`.

## The open pit (P2a): survey, self-driving trucks, fuel

Spec: [multiblocks/open-pit.md](multiblocks/open-pit.md), "P2a as planned".

- **Survey** (`pit.Survey`, plain Java, unit-tested in `PitP2aTest`): a leg between two stakes is steep over 10 %, blocked where a
  solid block is in a 6.2 x 5.2 m truck's box along it, and one-way where 3 widths (18.6 m) are not clear. `block.SurveyStakeBlock`
  holds its stop kind (`pit.StopKind`) and facing in its block state and has no collision. `item.SurveyBookItem` keeps the route as
  block positions and the legs' problems in its custom data.
- **The autopilot** (`pit.Autopilot`, plain Java; `entity.TruckRoute` in the world): a truck with a route drives itself when nobody
  sits in it, through the same `PitDrive` physics a player's keys use (`PitVehicleEntity.autopilot` returns throttle, steer and
  jump). It steers for a point 15 m ahead on its lane (4 m right of the stake line on two-way legs), slows to 15 km/h for turns over
  30 degrees, stops for any player, mob or machine within its stopping distance plus 5 m along its path (as far as the next stake),
  keeps 50 m from a truck ahead going its way, and waits 40 m short of a one-way leg with a truck coming along it. At the stake
  before an end it turns round until its nose points away from the end, then backs in along the line, at a DUMP POCKET on to the
  bumper. Out and back between the ends; a FUEL stake when it is under 15 %.
- **The self-running loader** (`WheelLoaderEntity.setAuto`): at a LOAD stake within 16 m it digs whenever its bucket is empty and
  dumps into a stopped truck in reach.
- **Diesel** (`pit.PitFuel`): litres = work / (36 MJ/L x 0.38). Driving, the engine's output is the power at the wheels over 0.8,
  between 3 % idle and rated; the truck's hoist adds 30 %, a loader's pass 60 %. The engine is off with nobody in it, no route and no
  work. Tanks 1,100 L and 1,500 L; a new machine comes with 10 %. Dry, it will not drive, tip or dig.
- **The fuel bay** (`block.FuelBayBlockEntity`): a 2,000 L day tank filled by Wildcatter pipe (`Lines.pull`, diesel) on any face;
  it fills the nearest stopped machine within 8 m at 10 L/s.

## The open pit (P2b): the haul dispatch office

Spec: [multiblocks/open-pit.md](multiblocks/open-pit.md), "Haul roads, surveying and dispatch"; decisions taken while Tim was away are
in [questions/p2b-dispatch.md](questions/p2b-dispatch.md).

- **The office** (`haul_dispatch`, 3 x 3 x 3, `block.HaulDispatchBlockEntity`): a Wildcatter `ControlDevice` on the control cable, and
  a 5 kW single-phase load on Wildcatter's low tier (whatever the world's standard makes it), landed on its electrical box on the
  west face of its main cell. Under 85 % of the tier's nominal its radio is dead.
- **Routes:** the survey book clicked on the office adds the book's route as the next free route of 8; sneak-clicked, it takes that
  route off. A truck is on a route when its stakes are the same, either way along them. Once a second each truck on a route finds the
  office (`HaulDispatchBlockEntity.find`), reports whether it works, is under 15 % fuel or BLOCKED, and reads whether to run. A
  route no office has runs as in P2a.
- **Points** (`pit.Dispatch`, 43): for each route RUN (out), RUNNING, TRUCKS (4-20 mA over 0-16 trucks, 1 mA a truck), LOADS (a pulse
  counter, one a tipped load) and TONNES (4-20 mA over 0-2,000 t tipped in the last hour, 72,000 ticks); then FUEL LOW, BLOCKED and
  AUTO. With no power the loops read 0 mA, a failed loop.
- **The selector:** HAND runs every route, as with no office; OFF parks them all; AUTO runs a route while the PLC keeps writing its
  RUN, and parks it when RUN goes off or stops coming (Wildcatter's stale time: a stopped PLC or a cut cable).
- **Parking** (`entity.TruckRoute`): told to stop, a truck drives on to its route's PARK stake and stops there with its engine off
  (no diesel burnt); a route with no PARK stake stops at the next stake. A truck filling at LOAD leaves at once; one turning, backing
  or tipping at an end finishes first. A truck out of the office's radio (over 2 km, or the office unpowered) stops at its next stake
  and reads "no word from dispatch" until the radio comes back. RUN on, it goes on from the stake it parked at.
- **Chunks:** an office with routes keeps its own chunk working with the `tailings:runner` ticket; a parked truck keeps its chunks as
  a truck on a route does, so RUN reaches it.
- **Readouts:** right-click the office with an empty hand for its selector, power and each route's RUN or PARK, trucks, loads and
  tonnes in the last hour, and the fleet's alarms.

## The open pit (P3): drilling and blasting

Spec: [multiblocks/open-pit-p3-blasting.md](multiblocks/open-pit-p3-blasting.md) (a draft decided on recommendation); decisions taken
while building are in [questions/p3-blasting.md](questions/p3-blasting.md). The numbers are in `pit.Blasting` (unit-tested in
`BlastingTest`), the pattern in `pit.DrillPattern`, the shot in `pit.Shot`.

- **The bench and the hole:** a 14 m bench, 2 m subdrill, 16 m hole (one 16.8 m pass), 7 x 8 m staggered, 4 m stemming over a 12 m
  column: 69 kg a metre at 1.2 g/cm³, 828 kg, 0.39 kg/t of its 2,117 t box. Every one is a panel setting within the spec's limits.
- **The drill** (`entity.BlastholeDrillEntity`, `BlastholeDrillModel`): one machine at its real size (7 x 15 m, mast to 26 m), its
  hole under the mast 1.5 m in from its back end. Its panel (sneak-right-click) sets rows x columns, burden, spacing, bench, subdrill
  and staggered; GO squares it to the grid and walks the pattern in a serpentine: turn on the spot toward the next hole's stand, tram
  at 1.5 km/h, turn back square, 20 s on its jacks, drill 1 m every 10 s (15 s in deepslate). It stops and says why: DONE, OUT OF
  FUEL, BLOCKED, NOT LEVEL (over 1 block out under the crawlers), "not on broken ground" (muck at the collar). Driven by hand, jump
  drills one hole where it stands. Diesel by work: 70 % of 600 kW drilling, 40 % tramming, 1,500 L tank; it fuels at a fuel bay.
- **A hole** (`block.BlastholeBlock`, `BlastholeBlockEntity`): a column of `blasthole` blocks from the collar down, each remembering
  the block it replaced; the collar holds the hole: depth (SHORT where it met a cave, fluid, bedrock or a block entity), its row and
  place in the pattern, the pattern's free face, its cuttings (0.75 of its depth), booster, detonator ID, charge and when it was
  charged, stemming, delay, and a misfire. Its state (DRILLED, PRIMED, CHARGED, STEMMED, LOGGED, MISFIRED) is a block state, drawn as
  a coloured ring on the collar. On the collar: a booster or detonator primes it (before charging); an empty hand stems it with its
  cuttings, gravel 13 m a block; a water bucket washes it out (not once stemmed, unless it misfired), giving back the booster and
  detonator; sneak reads it. Mined by hand it drops the rock it replaced.
- **The emulsion truck** (`entity.EmulsionTruckEntity`, `EmulsionTruckModel`): 12 t of matrix, 8.5 x 2.5 x 3.8 m, 300 kW, 400 L. The
  matrix fill point (`matrix_fill_point`, 1 x 2 x 1, `block.MatrixFillPointBlockEntity`) draws Wildcatter's `EMULSION_MATRIX` by pipe on
  any face (a stock tank or IBC) and fills a stopped truck within 6 m at 1 t/min. Jump (or Charge on its panel), standing, charges every
  primed, uncharged hole within 12 m of its hose reel, nearest first, at 20 kg/s, to the hole's depth less the stemming set on its panel;
  unprimed holes are skipped and counted (NOT PRIMED). The pump runs the engine at 10 %; it reads EMPTY, NO HOLES IN REACH.
- **Boosters and detonators:** `cast_booster` (1 TNT makes 4) and `detonator` (TNT, copper, redstone make 8): items that do nothing
  on their own. **The logger** (`item.BlastLoggerItem`) logs a primed or charged hole: delay = row x row ms + hole x hole ms (65 and
  25, set on its panel), up to 200 holes, kept on the item.
- **The blasting machine** (`blasting_machine`, a block, `block.BlastingMachineBlockEntity`): the logger loads the shot (every hole
  50-500 m off, else TOO CLOSE or TOO FAR); the `blasting_key` goes in; an empty hand ARMs (it tests the shot: holes that answer, kg,
  tonnes, powder factor, what will not fire and what will blow out; armed for 30 s), then FIREs: a player in the danger zone asks a
  second FIRE; a 10 s siren at the shot; then the shot. With misfires it reads WAIT for 30 s. A machine, block entity or Tailings or
  Wildcatter vehicle in a hole's box stops ARM and FIRE. A `ControlDevice`: ARM and FIRE (rising edges, key in), ARMED, FIRED (pulses),
  HOLES (4-20 mA over 200), MISFIRES (pulses). It keeps the shot's chunks working while it fires.
- **The shot** (`pit.Shot`): its holes fire in delay order, a tick each 50 ms. A hole with no detonator, no booster, or under
  0.15 kg/t (its charge counting half until it has gassed 60 s) misfires, keeping its charge and standing. A hole breaks its box:
  burden deep toward its free face (its pattern's face if open ground stands half the bench high within burden + 2 m; else the nearest
  other side; else a box cut centred on it), spacing wide, collar to bench floor. Rock (a block a pickaxe digs, with a collision box,
  no block entity, not soft ground, not unbreakable) becomes muck holding 3 quarters; the 4th quarter of each goes to the swell, let go
  3 quarters a block by the settle rule from the face side's top (or over the shot in a box cut); at the end what is left goes as a part
  block, so every quarter is kept. The hole's own column below the floor is rock again. Stemming under 2 m blows out: the lower half of
  its box, and 6 flyrock; a front-row burden under half throws 3 forward, an overcharge (over 1.0 kg/t) 3. Flyrock is a quarter of
  muck landing 40-100 m off after its flight on a 45° arc, breaking glass and leaves, 10 damage where it lands. Players and mobs
  within 50 m of the nearest firing hole take 30 x (1 - r/50) explosion damage. No vanilla explosion, no drops. Dust (campfire smoke)
  over the shot for 20 s; one explosion sound.
- **The loader** stops before a pass that would take a misfired hole's block: "misfire in the muck: stop".
- **Sounds:** the drill's rotary head is `tailings:tbm_cutter`; the truck's pump Wildcatter's `motor_hum`; the siren vanilla's raid
  horn; the blast vanilla's explosion (decisions 15).
## The open pit (P4): dry stack, the load-out, dumps, berms and the dozer

Spec: [multiblocks/open-pit-p4-dry-stack.md](multiblocks/open-pit-p4-dry-stack.md) (draft, decided on recommendation); the choices made
building it are in [questions/p4-dry-stack.md](questions/p4-dry-stack.md). The figures are in `pit.DryStack` (unit-tested).

- **The tailings thickener** (`tailings_thickener`, 15 x 5 x 15, 11 kW, `block.stage.DryStackStages.THICKENER`): tails slurry in at
  the north face of its front cells; thickened tails out at the south face of its back cells at 60 % solids, on the pipe as tails
  slurry whose assay carries its solids (`tailings:solids`, Wildcatter 0.5.1 has no product for them); about 1.2 L of overflow water a
  kg of solids, sent once a second to the water users on a water pipe at its east face (lost with none, as built mills do). It holds
  20 t of underflow for the press.
- **The tailings filter** (`tailings_filter`, 6 x 6 x 24, 150 kW): a batch press on thickened tails (plain tails read NOT THICKENED).
  Each 15-minute cycle it fills its chambers to 15 t of solids over the first 7.5 minutes (filling, squeezing, blowing), then opens
  and drops the cake (a thud): into a `loadout_bin` under it, else as `dry_tails` items into a container under its chute, else as
  blocks onto open ground under the chute; with nowhere, it holds the cake and reads FULL. The filtrate, about 0.49 L a kg, goes back
  on the water pipe as the thickener's overflow does.
- **Dry tails** (`dry_tails`): a block that falls like sand, 1.8 t; carried in a truck by kg; tipped as itself; dug and pushed as soft
  ground; refused by the pit hopper.
- **The truck load-out**: `loadout_bin` (10 x 7 x 10, 400 t) on `loadout_frame` (12 x 10 x 12; legs over a 10 m wide, 9 m clear
  lane; the clamshell gate and chute under its deck; the gate's 7.5 kW hydraulics are its motor). The bin takes dry tails from a press
  over it, by hand and by hopper, and refuses anything else ("dry tails only"). The gate fills a haul truck stopped with its body's
  centre within 2 m of the lane's centre at 2 t/s, until the truck is full by mass or the bin is empty.
- **LOADOUT routes** (`entity.TruckRoute`): the LOADOUT stake stands at the mouth of the lane; a truck drives on through to the frame's
  gate (found within 16 m along the line) and stops there; filled, it drives out of the far side 15 m, round a balloon loop and back
  through the lane (give it about 40 m beyond and 25 m to its right). The leg next to a load-out is single file. It leaves after
  60 s with nothing more loaded once it holds some. Its loads count on its dispatch office as any tipped load does.
- **DUMP POINT, crest and berm** (`pit.Crest`): at the stake before a DUMP POINT a truck looks up to 10 m behind the stake for a crest
  (a drop of 3 m or more). None: a paddock dump, it tips at the stake on the flat. A crest with a berm (mid-axle high, 1 block for the
  100 t truck, spanning its tail within 3 m): it backs until its tail is 1 m short of the berm and tips over it; the load runs down the
  face by the settle rule, so a dump's crest advances as loads are tipped. A crest with no berm: it stops at that stake reading NO
  BERM (BLOCKED in dispatch after 30 s), and goes on once a berm is up.
- **Berms and going over the crest** (`entity.HaulTruckEntity`): reversing, a truck does not step up onto a ridge with a drop behind
  it, so a berm stops a truck driven by hand. A truck not on a route that backs its rear axle over a drop of 3 m or more tips back over
  the edge, falls, and is wrecked where it lands: its item and its load are left there, and its driver takes the fall.
- **The track dozer** (`track_dozer`, `entity.TrackDozerEntity`): 70 t, 447 kW, 8.8 x 4.9 x 4.6 m, a 1,200 L tank, driven by a player.
  Jump steps the blade CARRY, CUT, RAISED; sprint steps the setting for the blade's position (the grade in CUT, the berm's height in
  CARRY). CARRY takes the loose ground and muck in the blade's 5 x 2 front (and loose above it) into its 18-block load and spills the
  rest beside its ends; CUT also cuts the layer under its front, a block below its tracks, stepping down a block each 20, 12 or 10 m
  for 5, 8 or 10 % (level never steps); RAISED takes nothing. Pushing or cutting it goes 3.5 km/h and burns at 80 % power.
  Reversing with a load leaves it in front. At a crest it stops and pushes its load over. Along a crest (2 to 5 m to its side) with a
  load it drops a berm 1 or 2 high at a block a metre. Hard rock in its blade's rows stops it: "hard rock: blast it first".
- **PLC (gaps2):** the tailings filter adds to the motor's six CYCLE (on for a second at each cake drop, as the hoist's SKIP DUMPED;
  Tim, 2026-11-10) and FULL (holding cake
  with nowhere to drop it); the load-out frame adds LEVEL (4-20 mA over the bin's 400 t), FULL (the bin's FULL) and LOADING (the gate
  filling a truck).
- **Models:** the four parts are drawn in Wildcatter's materials (`tools/models/pit.py`); the dozer's model and skin come from
  `tools/models/pit_vehicles.py` in Ludo's materials, on tracks: treads over a round idler and sprocket a side, its blade group raised
  and lowered by the blade's position.

## The open pit (P5): the pit switch house, trailing cables, the ultra truck and the big shovels

Spec: [multiblocks/open-pit-p5-big-machines.md](multiblocks/open-pit-p5-big-machines.md) (a draft decided on recommendation); the choices
made building it are in [questions/p5-big-machines.md](questions/p5-big-machines.md). The power figures are in `pit.PitPower` (unit-tested
in `PitPowerTest`), the rope shovel's parts in `pit.RopeShovelLayout`.

- **The pit switch house** (`pit_switch_house`, 3 x 3 x 6, `block.PitSwitchHouseBlockEntity`): a Wildcatter circuit part. The world's
  medium voltage lands on any cell of its north face (its incoming breaker trips at 2,500 A held 1 s); four outlets on its south face.
  A closed outlet puts its trailing cable on the solver as a resistance a phase (0.1 ohm a km of the whole cable, proposed) to the
  machine's end, and the machine as a constant-power star there at power factor 0.95 (its drives), sized from the volts it saw last:
  the drop, amps and kW are the solver's. Each outlet trips at 1.25 x its machine's peak current held 1 s (never over 1,200 A). Ground
  check: an outlet closes only while its machine answers on the cable (within 2 s); a closed outlet whose machine stops answering trips
  on a ground fault. Trips hold until **Reset trips**. Its panel (right-click): each outlet open or closed, the reset, and a line of
  every outlet's machine, amps, kW and cable; sneak-right-click for the full readout. A PLC device: per outlet CLOSE in, CLOSED,
  TRIPPED, AMPS (4-20 mA over 1,200 A) out, then AUTO; HAND works from the panel, OFF holds every outlet open, AUTO follows CLOSE.
  Since P6, after those, each outlet's machine on its cable's control pair: MACHINE RUN in, MACHINE RUNNING, DONE, CYCLES (a pulse a
  cycle) and POWER (4-20 mA over its peak) out, answered by the machine each tick: the dragline,
  the blasthole drill and the rope shovel.
- **Trailing cables** (`trailing_cable`, a 400 m reel; `entity.CableLink`): a reel clicked on a switch house takes its first free
  outlet, then clicked on a machine with a reel (the drill, the hydraulic shovel, the rope shovel's crawlers, the dragline's tub, or any
  lifted machine: clicking a pit machine with a reel works since P6) couples it; another reel
  adds 400 m; sneak-click with a reel takes it off and gives the reels back. What is paid out is the path driven (reeled in coming back,
  never under the straight line); past its length the move is refused, CABLE END. A jump of over 8 m tears it out (a ground fault).
  Each tick the machine answers its outlet with what it draws and its peak, and has power while its outlet is closed and its end is at
  90 % of the nominal or more; under that it reads LOW VOLTAGE and its drives stay stopped 10 s. Drawn as a black cable from the
  coupler toward the machine's back along the straight line, lying on the ground under each metre and hanging in a curve off a crest
  (`pit.CableDrape`), not along the path it was paid out on.
- **Electric machines** (`PitVehicleEntity.electric`): on its cable a machine burns no diesel; the work its engine would have made is
  what it draws. It reads NO CABLE, OUTLET OPEN, TRIPPED, GROUND FAULT, CABLE END or LOW VOLTAGE when it has no power. The drill's panel
  has **Electric** (600 kW, as its diesel).
- **The ultra truck** (`ultra_haul_truck`, `entity.UltraHaulTruckEntity`): the 100 t truck's class with the 360 t figures (15.08 x
  9.76 x 7.71 m, 261 t empty, 363 t, 2,828 kW net, 67.6 km/h, 3,785 L, its body up in 20 s, 4 m tyres, 7.0 m loading height). A truck
  surveys its route for its own box; its lane is right of the line in proportion to its width; it turns round in twice its turning
  radius (40 m); its berms are 2 blocks. Up 10 % loaded it climbs at 11 km/h (`pit_ultra_haul`). The wheel loader will not load it:
  "too high to load" (its 6 m reach under a 7.0 m body).
- **Shovels** (`entity.PitShovelEntity`): a pass digs the face in front (soft ground or muck, top down; muck a quarter of a bank block at
  a time, so a bucket fills to its rating; standing rock is "hard rock: blast it first"; a misfire stops it), swings up to 90 degrees to
  a stopped truck whose body is within 6 m of its dump arc, either side, and dumps. A truck with under half a bucket of room is loaded:
  it is told so and leaves its LOAD stake; with more, the last pass is a part bucket. AUTO (a survey book's route with a LOAD stake near
  it, or from its panel) loads the trucks that come, one side then the other.
- **The hydraulic shovel** (`hydraulic_shovel`, `entity.HydraulicShovelEntity`): 27 t bucket, 1,119 kW diesel or its electric variant's
  860 kW on a cable (panel: Electric), 15 x 8.04 x 7.25 m; a face 8 wide, 12 high, 3 deep; 15 s digging and 15 s swinging and dumping;
  13 passes load an ultra (`pit_hyd_shovel`).
- **The rope shovel** (`shovel_crawlers`, `shovel_house`, `shovel_gantry`, `shovel_boom`, `shovel_handle`, `shovel_dipper`;
  `block.RopeShovelBlockEntity` at the crawlers' main cell, `entity.RopeShovelEntity`): built as six big parts, the boom, handle and dipper
  laid on the ground ahead. Its panel (on the crawlers): RUN checks the parts (NOT BUILT names the missing one) and the cable (NO CABLE),
  then lifts it into one machine, its cells going to air; STOP sets the parts down where it stands if their cells are free. Lifted: a
  100 t dipper; a face 10 wide, 15 high, 4 deep; 12 s hoisting at 3.5 MW and 23 s swinging and dumping at 0.6 MW; dumps 18 m out; 4
  passes load an ultra, the last a part dipper (`pit_rope_shovel`). It is drawn with its own model: the house swinging, the boom at 45
  degrees, the dipper hoisted; its hoist and suspension ropes drawn as lines.
  **PLC** (2026-12-17): on its outlet's machine points, RUN is its AUTO: on sets it working by itself at the stake it was stopped at, or
  where it stands; off lets it finish the pass in hand, then it stands, "STOPPED by the PLC", its dipper full if it had dug. It answers
  RUNNING until that pass is done, a pulse on CYCLES for each pass into a truck, and POWER over its 3.5 MW. DONE stays off: it has no
  job to finish. Somebody in its cab has it, whatever the PLC says, and HAND reads on. RUN does not lift it off its parts. With no
  word from a PLC (the house in HAND, a cut cable) it is left as it was, as the dragline is. Scene `rope_shovel_plc`.
- **Models:** the switch house and the rope shovel's parts in Wildcatter's materials (`tools/models/pit.py`); the ultra, the hydraulic
  shovel and the lifted rope shovel by `tools/models/pit_vehicles.py` in Ludo's materials (its groups may now hang from other groups,
  each on its own hinge; a truck's body floor sits above its rear tyres, on two rails; on a face 3 m and more each way the
  hazard stripes are 1 m wide and the louvres a coarse bank across its top third, so they do not shimmer at range); the item icons
  for the reel, the ultra and the hydraulic shovel are Ludo art (`art/source/PROMPTS.md`, `tools/process_art.py`). Electric machines sound Wildcatter's `motor_hum` instead of their diesel.
## The open pit (P6): the walking dragline

Spec: [multiblocks/dragline.md](multiblocks/dragline.md) (approved); the choices made building it are in
[questions/p6-dragline.md](questions/p6-dragline.md). Its figures are in `pit.Dragline` (unit-tested in `DraglineTest`), its parts in
`pit.DraglineLayout`.

- **The parts** (`dragline_tub` 15 x 2 x 15, `dragline_house` 24 x 12 x 20, two `dragline_shoe` 3 x 3 x 14, `dragline_mast` 6 x 20 x 4,
  five `dragline_boom_section` 4 x 4 x 15, `dragline_bucket` 5 x 4 x 6; `block.DraglineBlockEntity` at the tub's main cell): the tub on the
  ground, a shoe each side of it, the house on the tub a metre up, overhanging the shoes, the mast on its roof at the front, and laid on
  the ground ahead from the house's front the five boom sections and the bucket. The tub holds its reel, its panel and its job.
- **Its panel** (on the tub, or sneak-click the lifted machine with an empty hand): **Strip width m** (10-40 by 5, default 30), **Strip
  length m** (10-400 by 10, default 100), **Seam depth m** (under its tub's floor, 1-35, default 10), **Cast right** (1 right, 0 left);
  RUN and STOP. RUN on the tub checks the parts (NOT BUILT names the missing one, a shoe by its side, a boom section by its place), the
  cable (NO CABLE) and that the strip leaves room to cast, then lifts it into one `dragline` machine (`entity.DraglineEntity`), its
  cells going to air. STOP finishes its cycle or step, then sets the parts down where it stands if every cell is free and its bucket is
  empty; else it stands STOPPED and says why. RUN starts it again.
- **Its strip:** from where it was lifted, ahead along its walk, on its cast side from 12.5 m (its tub's radius plus 5 m) out across the
  width. **A cycle** (55 s): the bucket drags in 15 s, filling with 25 bank blocks or 55 t from the strip within 65 m of its centre, top
  down (the topmost layer first, nearest the strip's start and its walk line); it hoists and swings out 17 s, casts 3 s and swings back
  20 s. It digs soil and soft ground whole, muck by the quarter, and strips grass and flowers; down each column it stops at standing
  rock, at any ore block (the seam) and at another machine's block. With only rock left in reach: BLOCKED, "hard overburden: blast it
  first". **The spoil** lands by the settle rule on the lowest ground beyond the strip's far edge plus 6 m, within 64 m of its centre (a
  column 4 m farther out counts as a metre lower, so the pile leans away from the cut); none on a machine's block, none more than 34 m
  over its tub. **Walking:** with nothing left in reach, it walks if the strip runs on past its reach along the far edge: a 2 m step a
  minute (the shoes out and down, the tub moved, the shoes lifted), the boom swung to point along its walk; a step needs its box clear
  and ground ahead. At the strip's end: DONE. At its cable's end it stands, CABLE END, until another reel is clicked onto it.
- **Its power:** 6 MW while the bucket fills, 1.2 MW the rest of the cycle (2.51 MW on average), 2.5 MW walking, 0.3 MW standing in its
  job, none stopped or DONE; its outlet trips at 1.25 x 6 MW for 1 s.
- **PLC:** its points are on its switch house outlet (above): in AUTO, a fresh MACHINE RUN off stops it at the end of its cycle and on
  starts it; it answers RUNNING, DONE, a pulse a cycle and its draw.
- **Drawn** with its own model (`DraglineModel`, `tools/models/pit_vehicles.py`, Ludo's materials; boxes of one size share a patch of its
  2048 skin): the tub, the house swinging with its shoes on their cams, the mast, the 75 m lattice boom at 32 degrees, and the bucket
  placed out and up by its job; its hoist, drag and suspension ropes drawn as lines. Its parts in Wildcatter's materials
  (`tools/models/dragline.py`). Its box is the house over the tub, 24 x 20 x 15 m.

## The dragline by hand, and highwall and spoil failures (Wave B)

Spec: [multiblocks/dragline-hand-control.md](multiblocks/dragline-hand-control.md); decisions in
[questions/dragline-hand-control.md](questions/dragline-hand-control.md).

- **The levers** (`DraglineEntity.levers`, `pit.DraglineRopes`, plain Java, `DraglineRopesTest`): a player in the cab takes HAND by
  touching a key (forward, back, left, right, jump, sprint, read from the server's copy of the rider's input). A/D swing at up to 9
  degrees a second, speeding up and braking at 1 degree a second squared (it coasts 40 degrees from full speed; the other key brakes
  twice as hard); W/S wind the drag in and out (2.5 m/s free, a third of a metre a second through the bank); jump and sprint the hoist
  (2.5 m/s empty, 1.5 loaded). The bucket hangs where its hoist rope from the boom point (72 m out, 44 up) and its drag rope from the
  fairlead (8.5 m out, 1 up) meet, or lies on the ground; it stops 4 m under the point, 15 m from the centre, 65 m out and 35 m down.
  Dragged along the ground it cuts the layer it bit into, 5 wide and up to 4 high, a metre at a time: 25 bank blocks or 55 t, as the
  job; rock skids it, ore and machines are left. Drag paid out with the bucket hoisted and loaded dumps it where it hangs (`Pouring`).
  The motions share 6 MW (drag through the bank 4.8 MW, hoist loaded 4.8, any other 1.2, swing speeding up 1.2), so the breaker never
  trips by the levers. Getting out, or jump and sprint held 2 s, hands it back: the job casts a loaded bucket from where it hangs, or
  swings back to dig. The PLC's MACHINE RUN off sets the brakes in HAND; MACHINE HAND (one an outlet, after every other point) reads on.
  Walking stays the job's.
- **The strip panel** gains **Highwall** (auto, vertical, 2 in 1, 1 in 1, 1 in 2; auto is 2 in 1 with `slope_failures` on, vertical
  off; a job saved before reads vertical: `Dragline.batterOffset`) and **Stop on cracks** (on). The width is at the crest; the face leans
  into the strip.
- **The slope record** (`pit.Slopes`, saved data `tailings:slopes`): each dragline's strip from its lift, in 10 m sections, kept until 7
  game days after DONE. With the world rule `slope_failures` on, each loaded section is checked every 10 s (`mine.Slope`, plain Java,
  `SlopeTest`, `SlopeClockTest`):
  - **highwall:** its crest 3 m back on the bench, its toe where the face stops falling, its height and angle from the section's middle
    line; the ground in its wedge on three lines (sand, gravel, dirt, clay, spoil, rock: Culmann's critical height from c, phi and
    gamma); wet with water in the wedge or 8 m behind it, or after 10 min of rain for a game day (phi as atan(0.7 tan phi)); a blast hole
    within 15 m of the crest halves c for good (`Shot` tells it), within 100 m takes 0.05 off for a game hour. FS is its critical height
    over its height.
  - **spoil** (sections the dragline cast into): over clay or mud at its toe or with water at it, it stands to 24 m, both 12 m.
  - **stages:** 1.3 STABLE; CREEP (prisms 0-2 mm/h; under 1.15 a `tension_crack` a minute where the plane meets the bench, creaks and
    ravelling dust); FAILING under 1 on a clock of a game day at 0.95 to 2 min at 0.7 (10 s under 0.7), at Wildcatter's time scale,
    only ever shortening; prisms accelerate (1/velocity to zero at the slide). Then the wedge (the face to a plane at (beta + phi)/2
    through the toe; for spoil, above 1 in 2 from its toe) is taken line by line and poured into the cut by the settle rule (spoil by
    `Settle.WET_RISE`, about 1 in 2); what finds no room drops as items. Players and mobs caught take 8; a dragline with a third of its
    tub's ground gone is wrecked into all its parts, cable and load; with less, GROUND GONE until made up.
- **Survey:** `slope_prism` (read by the survey book or a click; never the FS) and `survey_station` (reads prisms in sight within 500 m
  each minute; ALARM, WORST SPEED and PRISMS 4-20 mA, ALARM SET as an analog output, 10 mm/h). `/tailings slope` (operators) prints each
  section's FS.

## The shaft and hoist (L4)

Spec: [multiblocks/shaft-and-hoist.md](multiblocks/shaft-and-hoist.md) (draft, decided on recommendation); the choices made building it
are in [questions/l4-shaft.md](questions/l4-shaft.md). The figures are in `shaft.Hoisting` and the skips' state in `shaft.Winder`
(unit-tested); where the pieces stand is `block.ShaftLayout`; the stages are `block.stage.Shaft`.

- **The parts:** `headframe` (9 x 30 x 9, unpowered; the shaft its middle 5 x 5, x and z 2 to 6 in its own frame, empty of collision,
  with gate rails round the collar), `hoist_house` (10 x 8 x 12, a 450 kW Wildcatter `Motor` at the medium-voltage tier, its box on the
  west face of its main cell), `headframe_bin` (4 x 5 x 4, 100 t), `measuring_flask` (2 x 3 x 2, 3 t).
- **Built:** the hoist house reads NOT BUILT until it finds, looking out of each side along its centre line within 60 m, a headframe
  that it stands behind (the headframe's own south, the ropes' side); a headframe bin touching the headframe; a measuring flask with a
  cell in the ring round the shaft, down to 200 m; both compartments (x 2-3 and 5-6, z 3-4) clear of anything with collision from the
  flask's bottom to the collar; and a skip on each rope.
- **Skips** (`entity.ShaftSkipEntity`, the `skip` item clicked on the headframe; a sneaking empty-hand hit takes one off): the hoist sets
  each in its compartment every tick at the loading stop (the flask's bottom) plus its height, skip 1 at the travel less skip 0's. The
  travel is the depth to the flask's bottom plus 18 m to the dump. Their loads ride in the winder, saved on the hoist house; a skip
  taken off loses its load. `client.SkipRenderer` draws its block model, its load, and its rope to the sheave top and back to the drum.
- **Winding:** 0.75 m/s² up to 10 m/s times the motor's output, braked on the stopping curve, the last metres at 0.5 m/s. Then 10 s at
  rest; then the top skip dumps into the bin (if it has room: else BIN FULL) and the bottom skip takes the flask's 3 t (if it has them:
  else WAITING FOR ORE), and it winds when the bottom skip is loaded and the top one empty. The motor is wanted while it winds and runs on
  60 s as every plant motor; without it the brakes hold the skips where they are (STOPPED). A 150 m shaft lifts about 270 t/h.
- **The flask:** the apron feeder whose tail end touches it (and no ore sorter) drops a rock item's 2.7 t into its surge when the surge is
  empty, once a second; it fills from the surge at 300 kg/s to exactly 3 t. It takes nothing by hand or hopper.
- **The bin:** kg by rock and size, out of its bottom onto a belt under it at the belt's rate. With no belt, and the world rule `headframe_hopper` on
  (on in new worlds), a hopper or chest under its bottom takes it as items (gaps2): each whole block's worth (2.7 t) of one rock and size as its item, one each 65 s (the belt's
  rate); less than a block stays in the bin.
- **PLC:** the hoist house has the plant motor's points; its FILL is the bin's level, and SKIP DUMPED is on for a second after each dump.
- **Models:** `tools/models/shaft.py`, in Wildcatter's materials; the hoist house hums with Wildcatter's motor hum.

## Paste backfill (L5)

Spec: [multiblocks/paste-backfill.md](multiblocks/paste-backfill.md) (draft, decided on recommendation); the choices made building it are
in [questions/l5-paste.md](questions/l5-paste.md). The figures are in `paste.PasteFill`, the void scan in `paste.FillVoid` (unit-tested);
the stages are `block.stage.Paste`.

- **The paste filter** (`paste_filter`, 5 x 5 x 8, 75 kW): a vacuum disc filter. Thickened tails (60 %, a tailings thickener's
  underflow) in at the north face of its front cells, at up to 50 t/h of solids; plain tails or paste read NOT THICKENED. It holds up to
  5 t of 80 % cake for the paste mixer touching it (FULL when none takes it); its filtrate, about 0.42 L a kg of solids, goes back on a
  water pipe at its east face, as the thickener's overflow does.
- **The paste mixer** (`paste_mixer`, 3 x 3 x 5, 75 kW): takes the touching filter's cake, trims it with thickened tails from the pipe
  at its north face (0.21 kg a kg of cake solids) and binds it with cement at 5 % of the tails' solids from its hopper (`cement`, a 50
  kg bag, by a click or a hopper above it; it holds 40 bags), to paste at 78 % solids. The paste goes on the pipe at its south face as
  tails slurry marked with its solids and binder (`tailings:solids` 0.78, `tailings:binder` 0.05). NOT BUILT without a filter touching
  it, NO FEED without cake or trim, NO CEMENT.
- **The paste pump** (`paste_pump`, 3 x 3 x 6, 110 kW): a piston pump, 35 m³/h at up to 8 MPa. It draws paste at its north face
  (anything else reads NOT PASTE) and, once a second, follows the steel pipe from its south face (up to 1,500 m) to the first
  `fill_outlet` on it, then pushes paste straight into the outlet while the outlet's void is closed and not full. The line's pressure
  is 8 kPa a metre of pipe less 19.6 kPa a metre the outlet is below the pump; past 8 MPa it reads LINE PRESSURE. NO OUTLET without
  one. PLC: the motor's six points, FLOW (4-20 mA over 0-40 m³/h) and PRESSURE (4-20 mA over 0-10 MPa). The filter and mixer have the
  slurry parts' LEVEL, FLOW and DENSITY: the filter's on its feed tank of thickened tails, the mixer's on its 2 t paste hopper (gaps2;
  Tim, 2026-11-10).
- **The fill outlet** (`fill_outlet`): reads its void every 5 s and when clicked: every cell it reaches through air, water and paste,
  any other block a wall. NOT ENCLOSED if a cell is open to the sky (at or above its column's surface height), the void runs into
  unloaded ground, or it is over 20,000 cells. It holds 4 t of paste; each 200 kg becomes a block of wet `paste_fill` in the void's
  lowest open cell no higher than the outlet (on one level the nearest first), displacing water; FULL when none is left. **The pace**
  (Tim, 2026-11-10): a placed block stands for 10 m³ of the line's paste (`PasteFill.FILL_SCALE`), so the pump's 35 m³/h fills a 360 m³
  drive branch in about an hour; everything up the line runs at its real rate. Its readout:
  the void's m³, open, wet and set, and the m³ it has placed.
- **Paste fill** (`paste_fill`, no item): wet when placed (`cure` 0-7): no collision, it slows what wades in it (half speed across, 40 %
  down), does not suffocate. A scheduled step every 3,000 ticks; the eighth (one game day) sets it (`cure` 8): a solid block, mined by
  pickaxe or shovel. It drops nothing either way. With the world rule `paste_unloaded_cure` on (on in new worlds), time its chunk spends unloaded is
  made up (gaps2, `paste.PasteClock`): each chunk's
  last step is kept per dimension, and a gap longer than a step gives each wet block in the chunk the missed whole steps on its first
  step back. A chunk with no record yet (paste from before the rule was on) makes up nothing until it has one.
- **The fill bulkhead** (`fill_bulkhead`): a metre of shotcrete barricade, a wall to the void like any block. Removed by any means with
  wet paste touching the gap, the wet paste joined to it at or above the gap's floor (all of it, for a gap under it) runs out at once,
  highest first, and settles outside by the settle rule (on paste, not into it); set paste stays. **A breached wall** (gaps2, with the
  world rule `paste_wall_breach` on; off by default, even in new worlds): any solid block beside wet paste removed, with open ground in its place, spills it the same way (found from the paste's own block
  updates, so open cells inside the void are not mistaken for a gap); a wall changed for another solid block lets nothing out. Muck and
  dry tails tipped onto wet paste rest on it.
- **Models:** `tools/models/paste.py`, in Wildcatter's materials; the bulkhead, the paste and the cement icon are Ludo art. The filter
  and pump hum with Wildcatter's motor hum, the mixer with the agitator.
## The dry mill (L6)

Spec: [multiblocks/dry-mill.md](multiblocks/dry-mill.md) (draft, decided on recommendation); the choices made building it are in
[questions/l6-dry-mill.md](questions/l6-dry-mill.md). The rules are `plant.DryMill` (unit-tested), the stages `block.stage.DryMillStages`.

- **The parts:** `scavenger_spiral_bank` (4 x 5 x 6, a 37 kW pump; faces as the spiral bank's: the spirals' fines in at the north face
  of its front cells, HMC concentrate out at the east back cell, the rest at the west), `fluid_bed_dryer` (3 x 4 x 6, a 30 kW blower,
  gas at its east side), `rer_separator` (2 x 3 x 3, 5.5 kW), `ht_roll_separator` (2 x 3 x 4, 7.5 kW), `irm_separator` (2 x 3 x 3,
  11 kW). Every motor on the world's industrial tier, its box on the west face of the main cell, with the plant motor's PLC points.
- **The ladder:** the spiral bank's 50 % is paid at the filter as before, unless the world rule `dry_mill_all_hmc` is on (on in new
  worlds; Tim, 2026-11-10) and a dryer touches the filter: then it is HMC too, and the separators pay it at 1.0 a kg (each heap and bag
  of HMC carries what it pays, `HeavyMinerals.pay`), so all HMC goes through the dry mill and the line still makes 4x. The scavenger spirals take 45/50 of what is left of
  ilmenite, rutile, zircon, monazite and cassiterite to concentrate slurry, under the assay names `tailings:hmc_<mineral>`; what they
  leave goes on as `tailings:scavenged_<mineral>`, which nothing takes again (the leach's exception stays for a plant without them).
  The filter keeps the HMC apart (`PlantBlockEntity.hmc()`): into a dryer touching it while its 1 t bin has room, else as
  `heavy_mineral_concentrate` bags of 100 kg, whole kg of each mineral as item data.
- **Drying:** 2 t/h at 0.3 GJ a tonne of any natural gas on its east pipe, at Wildcatter's heating value (7.9 m³ a tonne); NO GAS
  under half. It passes the dry HMC to a roll magnet touching it; bags go in by hopper on top or by hand.
- **Separating:** each separator treats 2 t/h from its 1 t hopper: the rare-earth roll takes ilmenite, the high-tension roll rutile and
  cassiterite, the induced roll monazite and (what it leaves) zircon. Its own minerals are paid at `FullRecoveryRates.topRungPay`
  (1.11 a kg won, so 45 % pays as 50 %) by the nuggets rule into four output stacks; the rest goes to the next separator touching it,
  or it stops, "nowhere to go". Moist HMC offered to a separator: WET. Full outputs: FULL. A hopper takes whole items only.
- **Models:** `tools/models/drymill.py`, in Wildcatter's materials; the dryer sounds Wildcatter's fan, the separators its motor hum,
  the scavenger spirals the slurry rush.

## Dense-medium separation (L7)

Spec: [multiblocks/dense-medium-separation.md](multiblocks/dense-medium-separation.md) (draft, decided on recommendation); the choices
made building it are in [questions/l7-dms.md](questions/l7-dms.md). The rules are `plant.DenseMedium` (unit-tested), the stages
`block.stage.DenseMediumStages`, the module's setting and counts `plant.DmsState`.

- **Where it sits:** on the belt off the double-deck screen's gravel face (built in the plant-gaps wave, unchanged). Sand bypasses it;
  the crushed class goes to the cone as before. Without a DMS nothing changes.
- **The parts:** `deslime_screen` (2 x 2 x 4, 11 kW; gravel in by a belt over its north end, 3 % washed off as sand to a belt on its
  east face, the rest into the module it touches), `dms_cyclone_module` (3 x 6 x 4, a 55 kW medium pump; water off a water pipe, 0.15 L
  a kg, 25 L held), two `drain_rinse_screen`s (2 x 2 x 5, 7.5 kW; the one on the module's north side takes the floats, the one on its
  south side the sinks), `medium_recovery` (2 x 3 x 3, 5.5 kW; ferrosilicon by hopper on top or by hand, 1 t held). Every motor on the
  world's industrial tier, its box on the west face of the main cell, with the plant motor's PLC points. 60 t/h each.
- **The split:** each rock's piece density is the mixing rule over the minerals its block holds (2.7 t) at textbook densities, the
  rest its host rock (`DenseMedium.pieceSg`). A rock lighter than the medium floats: 98 % to the floats screen, 2 % to the sinks; a
  heavier rock the other way round. At the default 2.75 the country rocks float except diorite (2.85) and deepslate (2.80); the metal
  ores sink; the light industrial ores float at any setting.
- **The products:** with a belt off its north end, the floats screen puts the floats on it as gravel with their rock, to go back to
  the plant, so the light ores that float at any setting can be recovered (Tim, 2026-11-10); with none it pays a vanilla gravel block
  for each 1.9 t into its product slot (a hopper under it), and the floats' minerals are gone (L7-1). The sinks screen puts the sinks out of its south end onto a belt, as gravel with their rock, to the
  cone; they come round the screen and back to the DMS like any gravel.
- **The medium:** a sneaking click on the module steps its density 0.05, 2.60 to 3.30 and round. 0.3 kg of ferrosilicon is lost a
  tonne of feed, from the medium recovery's hopper; empty, the module reads NO MEDIUM. It waits for the medium recovery's motor.
- **Reads:** NO FEED, NO WATER, NO MEDIUM, NOT BUILT (a missing screen or recovery), FULL, nowhere to go; the module's status names the
  rock, its density and whether it floats. **PLC:** the module adds DENSITY (4-20 mA over SG 2.6-3.3) and FLOATS (a second's pulse
  each tonne floated).
- **Models:** `tools/models/dms.py`, in Wildcatter's materials; the screens sound the vibrating screen, the module the slurry rush,
  the medium recovery Wildcatter's motor hum.
## The X-ray ore sorter (L8)

Spec: [multiblocks/xrt-ore-sorter.md](multiblocks/xrt-ore-sorter.md) (draft, decided on recommendation); the choices made building it
are in [questions/l8-xrt.md](questions/l8-xrt.md). The rules are `plant.XrtSorting` (unit-tested), the stages `block.stage.Xrt`. The
dump station's `ore_sorter` is a different machine and is unchanged.

- **The parts:** `xrt_sorter` (4 x 5 x 8, 20 kW, *unverified*) and `sorter_compressor` (2 x 2 x 3, 160 kW, touching it). Both motors on
  the world's industrial tier, their boxes on the west face of the main cell.
- **Faces:** crushed rock or gravel in by a belt over its north (feed) end's top, a hopper on top or a hand; product out of its south
  face, waste out of its east face, onto a belt or a part's feed face. Sand, fines and unbroken rock are refused.
- **Reading a piece:** its effective atomic number, Zeff = (Σ fᵢ Zᵢ^2.94)^(1/2.94) over the electrons, each mineral's from its real
  formula (`XrtSorting.formula`), the rock's minerals at their game grade, the rest of its 2.7 t quartz (11.6). Country rock reads
  11.6-12.0; galena ore 45; light ores (graphite, magnesite, borax, bauxite) under quartz.
- **Splitting:** five steps, Zeff 11.5 (LOW), 12.0 (the default), 13.0, 15.0, 20.0 (HIGH). Over the step, 97 % of the rock's kg to
  product and 3 % to waste; under it, 5 % to product and 95 % to waste. Each keeps its size. **Reverse** (Tim, 2026-11-10): the
  ejectors blow what reads under the step, 97 % of it to product and 5 % of what reads over; LOW in reverse keeps graphite, magnesite,
  borax and bauxite and drops the country rock. A new sorter sorts as built.
- **Rate:** 250 t/h on crushed rock, half on gravel, times its motor's output, and only as fast as both belts take.
- **Air:** it needs its compressor touching and running, else NO AIR, and it keeps its rock. The compressor runs while the sorter has
  rock or is sorting.
- **Setting it:** a sneaking click with an empty hand steps the threshold, LOW to HIGH, then LOW to HIGH in reverse, and round. Saved
  with the part (`xrt`), with the tonnes sent each way and the reverse.
- **PLC:** the plant motor's six points, then 6 THRESHOLD (analog out, 4-20 mA, 4 mA a step; in AUTO while fresh, over the screen's
  step), 7 PRODUCT and 8 WASTE (pulse inputs, a pulse a tonne), 9 REVERSE (a digital output; in AUTO while it keeps coming, over the
  screen's).
- **Reads:** NO FEED, NO AIR, FULL, "its output has nowhere to go"; its inspection gives the step, who set it and the tonnes each way.
- **Models:** `tools/models/xrt.py`, in Wildcatter's materials; the sorter plays the `ore_sorter` loop, the compressor Wildcatter's
  motor hum.

## The pit line (P7a): the primary gyratory, the coarse-ore stockpile and its reclaim

Spec: [multiblocks/primary-gyratory-stockpile.md](multiblocks/primary-gyratory-stockpile.md) (draft, decided on recommendation); the
choices made building it are in [questions/p7-pit-line.md](questions/p7-pit-line.md). The rules are `plant.PitLine` (unit-tested), the
parts' state `plant.PitState`, the stages `block.stage.PitLineStages` and `Belts.HEAVY_DRIVE`.

- **The line's rate:** 1,000 t/h, a bank block every 9.7 s, a 363 t ultra load every 22 minutes. It is new parts beside the 50 t/h
  plant, which is unchanged.
- **The primary, a stack 26 m deep:** the `gyratory_pocket` (14 x 8 x 10, 400 t, the pit hopper's kind: whole loads, soil refused, FULL
  makes a truck wait) stands on the `gyratory_crusher` (6 x 10 x 6, 450 kW at the medium-voltage tier), over its bowl; the crusher on the
  `surge_pocket` (8 x 6 x 8, 500 t); the `primary_apron_feeder` (3 x 2 x 12, 150 kW, up to 3,000 t/h) under the surge pocket, touching it.
  A truck backed to the pocket's rim tips into it. The gyratory takes a bank block at a time and crushes it to the crushed class at
  about 2,400 t/h into the surge pocket; the feeder puts it onto a heavy belt beyond its south face or under its south end.
- **Boulders:** every 200th bank block of hard rock (all but tuff, sandstone and the soft ores) bridges the bowl: BRIDGED until the
  `rock_breaker` (2 x 3 x 6, 75 kW) on the pocket's rim, touching it, has worked 30 s on it, by itself while its motor runs.
- **The heavy belt:** `heavy_belt_conveyor`, 1,400 mm at 4 m/s, up to 3,000 t/h, laid as the 600 mm belt; a run is one kind of belt.
  Its `heavy_conveyor_drive`s (2 x 2 x 3, 355 kW, medium voltage) must give 75 kW a 30 m plus the lift (m g h / 0.9) at 3,000 t/h, else
  NO DRIVE; more than one step up or down in any 3 m is TOO STEEP. A run holds 208 kg a metre, at least 30 s of the line.
- **The stockpile:** the `stockpile_head` (3 x 4 x 4) takes a heavy belt over its top and drops `stockpile_rock` through its chute under
  its south end, by the settle rule: 2,025 kg of crushed rock a block (three quarters of a bank block), one rock a block where it can.
  It reads the depth under its chute and the tonnes stacked; FULL when the pile reaches it.
- **Reclaim:** a `reclaim_feeder` (2 x 2 x 6, 55 kW, up to 500 t/h) in a tunnel of any solid blocks draws the stockpile block over the
  opening in the roof over its north end (up to 4 m up) and feeds it onto a heavy belt at its south end. The column falls into the gap
  and the slopes round it roll in: a stockpile block on the pile's top rolls when it stands steeper than the rule, and an emptied cell
  makes the tops round it look again. One feeder under a cone draws about a quarter of it; what stays is the dead stockpile.
- **The belt weigher:** `belt_weigher` (2 x 1 x 2) beside or under a heavy belt. It reads the t/h the feeders put on its run and its
  total; its setpoint (1,000 t/h; a sneaking click steps 50 to 1,500; the PLC's SETPOINT in AUTO) is shared evenly among the feeders
  drawing for it, each up to 500 t/h; 10 % less while the mill its run feeds reads OVERLOAD.
- **Reads:** NO FEED, NOT BUILT, FULL, BRIDGED, NO DRIVE, TOO STEEP, nowhere to go. **PLC:** each motor's plant points; the gyratory's
  FILL is its pocket, plus BRIDGED and POCKET FULL; a reclaim feeder's SPEED; the weigher's RATE, SETPOINT and TOTAL (a pulse each 100 t).
- **Models and sound:** `tools/models/pitline.py`, in Wildcatter's materials. The gyratory sounds the cone crusher, the breaker the jaw,
  the feeders the apron feeder, the heavy drive the belt.

## The pit line (P7b): the SAG mill line

Spec: [multiblocks/sag-mill-line.md](multiblocks/sag-mill-line.md) (draft, decided on recommendation); decisions in
[questions/p7-pit-line.md](questions/p7-pit-line.md) #20-#31. The stages are `block.stage.SagLineStages`; the numbers `plant.PitLine`.

- **An SABC circuit at 1,000 t/h:** the `sag_mill` (11 x 11 x 14, a 9.75 m x 4.6 m mill on two 4.1 MW pinions), the `pebble_crusher`
  (4 x 5 x 4, 300 kW), the `ball_mill_large` (9 x 9 x 16, 7.3 m x 11 m on two 5.25 MW pinions), the `cyclone_feed_pump` (4 x 4 x 5,
  600 kW) and the `cyclone_cluster_large` (6 x 6 x 6, twelve 660 mm cyclones, no motor). Every motor at the medium-voltage tier.
- **Twin pinions:** a big mill has two motors, boxes on its west face at the main cell and 4 m south; each gives half its power.
- **The SAG:** crushed rock (and the pebble crusher's gravel) by a heavy belt over its feed end, water off a water pipe (75 % solids).
  It grinds 1,000 t/h at its normal charge of about 83 t, in proportion below it, 15 % less unless its pebble belt runs into a running
  pebble crusher. 20 % of the crushed rock it grinds leaves as pebbles out of its east face; the rest, the trommel's undersize, goes into
  the box of the pump touching it, with its assay. Over about 120 t (35 % filling) OVERLOAD, and the weigher on its feed belt holds 10 %
  back; at about 160 t its feed stops. WEIGHT on the PLC.
- **The pebble crusher:** pebbles over its top to gravel out of its south end; with its motor stopped they go round it uncrushed.
- **The pump:** the SAG's undersize in its box, the ball mill's discharge on pipe at its north face or either side; water to a 54 %
  cyclone feed, up to 4,200 t/h, out on pipe at its south face.
- **The cluster:** the cyclone feed in at its north face; 1 in 3.5 of the solids to the overflow at 35 %, fines slurry out on pipe at its
  south face; the rest into the large ball mill it touches. PRESSURE on the PLC (90 kPa at 3,500 t/h).
- **The ball mill:** grinds the underflow, 2,500 t/h, and puts it out on pipe under its south end at 70 %, back to the pump.
- **Power:** 18.7 MW of mill motors; with P7a about 20 MW: a Wildcatter load needing a plant of that size.
- **Models and sound:** `tools/models/sagline.py`; the mills sound the ball mill, the pebble crusher the cone, the pump the motor hum.

## The pit line (P7c): flotation and the tails

Spec: [multiblocks/pit-flotation.md](multiblocks/pit-flotation.md) (draft, decided on recommendation); decisions in
[questions/p7-pit-line.md](questions/p7-pit-line.md) #33-#44. The stages are `block.stage.PitFlotationStages`; the numbers and the split
`plant.PitFlotation`.

- **Parts:** the `conditioning_tank_large` (8 x 9 x 8, 90 kW), the `tank_cell` (7 x 7 x 7, one 160 m³ cell, 160 kW), the `column_cell`
  (4 x 14 x 4, 15 kW), the `flotation_blower_large` (4 x 4 x 6, 400 kW at the medium-voltage tier) and the `tailings_thickener_large`
  (45 x 6 x 45, 55 kW). The rest at the industrial tier.
- **The tank:** fines slurry in at its north face, reagents by hopper dosed per tonne as the small tank (no selective mode),
  conditioned slurry out at its south face. Rated 20 % over the line's 1,000 t/h, as every part here.
- **The row:** each cell takes conditioned slurry, or the tails of the cell before it, at its north face; it floats its share of the
  block's floating mineral, 35, 15, 8, 5, 4, 3, 3, 2 % cell by cell (75 % in all, the flotation rung), out of its east face as rougher
  concentrate at 20 % solids, and sends the rest out of its south face. What passes a cell is marked in the assay
  (`tailings:rowN/<id>`), so the next cell floats its own share and a ninth floats nothing; the marks come off at the large thickener.
- **Air:** a cell or column needs a running large blower touching it or on Wildcatter's air tubing joined to it; one blower serves ten.
  NOT BUILT with none, NO AIR with it stopped or past its ten. AIR on the PLC.
- **The columns:** rougher concentrate in at the north face, cleaned to the bank's 30 % out of the south face to the existing
  `concentrate_thickener` and `pressure_filter`, which pay it by their rule; their tails (the water) out of the east face, for cell 1.
- **The large thickener:** the P4 tailings thickener's stage at the line's rate: tails in at the north, 60 % underflow at the south (to
  Wildcatter's lined cell), the overflow water back on a water pipe at the east. TORQUE on the PLC, rising as its underflow backs up.
- **Models:** `tools/models/pitflotation.py`; the thickener's 10,005 empty pieces share one empty model (`build.py`, `share_empty`).
- **Sound:** the tank and cells the agitator, the column, blower and thickener the motor hum.

## Config

One file: `config/tailings-train.properties`. None is created for you.

| Key | Default if missing | Meaning |
|---|---|---|
| `damage` | `true` | Whether the locomotive hurts living entities in the consist box |
| `amount` | `8` | Damage per hit. A bad number falls back to 8 |
| `truck_damage` | `8` | Damage per hit from a moving haul truck or wheel loader (over 1 m/s). `damage=false` turns it off too |

There is no Tailings gamerule.

## World rules

Tim, 2026-11-10 (questions/answers-2026-11-10.md #23). `OptInRules`, saved with the world (`data/tailings/rules.dat`, a version and
each rule): what changes how an existing world plays. A world is **new** when its rules are first made, at server start, with its game
time still 0 and no Tailings data saved in it; a new world gets the defaults below, a world saved before them gets every rule off. A
rule a world never saved (one added later) is off in it. `/tailings rule` lists them; `/tailings rule <name>` reads one;
`/tailings rule <name> <true|false>` sets one (an operator's command, as `/gamerule` is). The old `config/tailings-rules.properties`
and `config/tailings-ventilation.properties` (`interlock`, `stale_air`) are read once, when a world's rules are made: a key either
sets explicitly is taken over that world's default; after that they are not read.

| Rule | New world | Meaning |
|---|---|---|
| `ventilation_interlock` | on | A TBM with no duct air at its back-up for 60 s stops, NO VENTILATION (l1-ventilation.md #1) |
| `stale_air` | on | Players in a drive's stale air get Mining Fatigue, then Weakness (l1-ventilation.md #1) |
| `headframe_hopper` | on | A headframe bin with no belt under it feeds a hopper or chest under it (gaps2.md #4) |
| `paste_unloaded_cure` | on | Paste makes up the time its chunk was unloaded (gaps2.md #6) |
| `dry_mill_all_hmc` | on | A filter with a dryer touching it sends all its HMC to the dry mill (l6-dry-mill.md #3) |
| `paste_wall_breach` | off | A solid wall removed beside wet paste spills it, as a broken bulkhead does (gaps2.md #5) |
| `slope_failures` | off | A dragline's highwall and spoil pile can crack and slide (dragline-hand-control.md #1) |

## Blocks

Blocks with no recipe are placed by the drill, or they exist for creative use only.

| Id | Recipe | Role |
|---|---|---|
| `stamp_mill` | Cobble around an iron ingot and a stick. See below | Hand crusher. Whole block to crushed. Pays nothing |
| `hand_screen` | Sticks and iron. See below | Crushed to gravel, gravel to sand. Pays nothing |
| `shaking_table` | Oak planks and an iron ingot. See below | Gravity, 50%, on sand |
| `magnetic_separator` | Iron and a copper ingot. See below | Magnetic, 50%, on sand |
| `grizzly` | Iron and copper placeholder | Unpowered feed |
| `jaw_crusher` | Iron and copper placeholder | Whole block to crushed. 110 kW |
| `cone_crusher` | Iron and copper placeholder | Crushed to gravel. 132 kW |
| `double_deck_screen` | Iron and copper placeholder | Crushed to gravel, gravel to sand. 22 kW |
| `belt_conveyor` | Iron and copper placeholder | 7.5 kW link in the circuit |
| `ball_mill` | Iron and copper placeholder | Sand to fines. 600 kW at 4.16 kV |
| `cyclone_cluster` | Iron and copper placeholder | 45 kW |
| `conditioning_tank` | Iron and copper placeholder | Flotation controller. 15 kW |
| `flotation_cell` | Iron and copper placeholder | One cell of the fixed bank. 45 kW |
| `air_blower` | Iron and copper placeholder | 75 kW |
| `concentrate_thickener` | Iron and copper placeholder | 5.5 kW |
| `pressure_filter` | Iron and copper placeholder | 15 kW |
| `lining` | 4 gray concrete and 1 iron ingot → 4 | Optional ring. Used only when 28 are stocked |
| `cutterhead`, `segment_erector`, `main_beam`, `track_layer` | 8 iron around a copper ingot (placeholder) | The TBM's parts |
| `cable_junction` | 7 iron around a copper ingot (placeholder) | Its power point |
| `tunnel_drill` | None since R6 | The old one-block cab; it retires itself |
| `dewatering_pump` | 8 iron around a water bucket | The pump multiblock |
| `mine_rail` | Iron and copper, 2 rails | Track, conductor, and rack |
| `traction_rectifier` | Iron, redstone, copper block | 300 kW, feeds joined rail |
| `mine_locomotive` | Item, not a block. See haulage | Spawns the train entity |
| `mine_car` | Item, not a block. See haulage | Marks a rail as a car |
| `track_grizzly` | Iron bars, iron, a rail, smooth stone (placeholder) | 1 x 1 x 4 rail bridge over a pocket: bottom-dump cars dump over it (L3) |
| `dump_cam_rail` | Iron over smooth stone (placeholder) | 1 x 1 x 4, beside a track grizzly: opens the cars' doors (L3) |
| `battery_charger` | Steel, copper, redstone, Wildcatter cable (placeholder) | 2 x 2 x 1, 20 kW on a three-phase 30 A receptacle (L2) |
| `dump_station` | 8 iron around a hopper | Pocket, sorter, bins |
| `block_signal` | Redstone torch over an iron ingot | 16-rail section |
| `mine_switch` | None | Clockwise turnout when thrown |
| `mine_light` | None | Level 15 when a fed rail is beside it |
| `slope` | None. The drill cuts it | Lower, upper, or steep, in the mined stone |
| `mine_stair` | None. The drill cuts it | Walkway stair |
| `mine_landing` | None. The drill cuts it | Walkway landing |
| `mine_floor` | None. The drill cuts it | Flat floor stone |
| `truck_dump_wall` | Smooth stone around an iron ingot (placeholder) | 12 x 5 x 2: 3 m retaining wall and a 1.5 m bumper a reversing truck stops against |
| `pit_hopper` | Iron, a hopper and smooth stone (placeholder) | 10 x 6 x 6, 400 t of bank blocks. A truck whose tail is over it tips in; the apron feeder touching it draws it out. It refuses soil |
| `muck` | None. A blast or a tipped load makes it | Broken rock: holds quarters of the bank blocks it was, falls and settles, dug by a bucket |
| `gyratory_crusher` | Iron blocks round a cone crusher, industrial cable (placeholder) | 6 x 10 x 6, 450 kW at the medium-voltage tier; about 2,400 t/h to crushed (P7a) |
| `gyratory_pocket` | Gray concrete round a hopper (placeholder) | 14 x 8 x 10, 400 t; stands on the gyratory, trucks tip into it (P7a) |
| `rock_breaker` | Steel, a piston, industrial cable (placeholder) | 2 x 3 x 6, 75 kW; breaks a boulder bridging the bowl in 30 s (P7a) |
| `surge_pocket` | Iron round a hopper (placeholder) | 8 x 6 x 8, 500 t of crushed rock under the gyratory (P7a) |
| `primary_apron_feeder` | Iron round an apron feeder, industrial cable (placeholder) | 3 x 2 x 12, 150 kW, up to 3,000 t/h (P7a) |
| `heavy_belt_conveyor` | 3 leather, 3 iron → 3 (placeholder) | 1,400 mm belt, 4 m/s, up to 3,000 t/h, one block a metre (P7a) |
| `heavy_conveyor_drive` | Iron round a conveyor drive, industrial cable (placeholder) | 2 x 2 x 3, 355 kW at the medium-voltage tier (P7a) |
| `stockpile_head` | Iron, a heavy belt, a hopper (placeholder) | 3 x 4 x 4; drops the belt's load onto the pile (P7a) |
| `reclaim_feeder` | Iron, a hopper, an apron feeder (placeholder) | 2 x 2 x 6, 55 kW, up to 500 t/h from under the pile (P7a) |
| `belt_weigher` | Iron round a comparator (placeholder) | 2 x 1 x 2; RATE, SETPOINT, TOTAL; the feeders follow its setpoint (P7a) |
| `sag_mill` | Iron blocks round a ball mill and a copper block (placeholder) | 11 x 11 x 14, 2 x 4.1 MW at the medium-voltage tier, 1,000 t/h (P7b) |
| `pebble_crusher` | Iron round a cone crusher, industrial cable (placeholder) | 4 x 5 x 4, 300 kW; the SAG's pebbles to gravel (P7b) |
| `ball_mill_large` | Iron blocks round a ball mill (placeholder) | 9 x 9 x 16, 2 x 5.25 MW; grinds the underflow (P7b) |
| `cyclone_feed_pump` | Steel round a cauldron, industrial cable (placeholder) | 4 x 4 x 5, 600 kW; the cyclone feed (P7b) |
| `cyclone_cluster_large` | Cyclone clusters round an iron block (placeholder) | 6 x 6 x 6, twelve 660 mm cyclones at 150 µm (P7b) |
| `conditioning_tank_large` | Conditioning tanks round an iron block, industrial cable (placeholder) | 8 x 9 x 8, 90 kW; reagents per tonne (P7c) |
| `tank_cell` | Iron round a flotation bank, industrial cable (placeholder) | 7 x 7 x 7, 160 kW; one cell of the row, its share of 75 % (P7c) |
| `column_cell` | A cleaner bank between iron blocks (placeholder) | 4 x 14 x 4, 15 kW; cleans the rougher concentrate to 30 % (P7c) |
| `flotation_blower_large` | Air blowers round an iron block, industrial cable (placeholder) | 4 x 4 x 6, 400 kW at the medium-voltage tier; ten cells' air (P7c) |
| `tailings_thickener_large` | Tailings thickeners round an iron block (placeholder) | 45 x 6 x 45, 55 kW; 60 % underflow, water back (P7c) |
| `stockpile_rock` | None. The stockpile head makes it | Crushed rock, 2,025 kg; falls, settles and rolls in over a reclaim feeder (P7a) |
| `vent_fan`, `booster_fan` | Steel, copper, iron bars, industrial cable (placeholder) | The drive's forcing fan (75 kW) and an in-line booster (30 kW) (L1) |
| `vent_duct` | 6 yellow wool, 2 string → 8 (placeholder) | 1.4 m ventilation duct, laid like pipe (L1) |
| `headframe` | Iron blocks and iron bars (placeholder) | 9 x 30 x 9 over a 5 x 5 shaft; its sheaves and dump (L4) |
| `headframe_bin` | Iron around a hopper (placeholder) | 4 x 5 x 4, 100 t; the skips dump into it, it feeds a belt under it (L4) |
| `hoist_house` | Iron blocks round a copper block (placeholder) | 10 x 8 x 12, the double-drum hoist, 450 kW at the medium-voltage tier (L4) |
| `measuring_flask` | Iron and a hopper (placeholder) | 2 x 3 x 2, measures each skip's 3 t at the shaft bottom (L4) |
| `skip` | None: its looks only | The skip entity's model; never placed (L4) |
| `paste_filter` | Steel, white wool, a bucket, industrial cable (placeholder) | 5 x 5 x 8 vacuum disc filter, 75 kW: thickened tails to an 80 % cake (L5) |
| `paste_mixer` | Steel, a hopper, copper, industrial cable (placeholder) | 3 x 3 x 5 twin-shaft mixer, 75 kW: cake, a trim and 5 % cement to 78 % paste (L5) |
| `paste_pump` | Steel, a piston, steel pipe, industrial cable (placeholder) | 3 x 3 x 6 piston pump, 110 kW, 35 m³/h at 8 MPa (L5) |
| `fill_outlet` | Steel pipe, iron, iron bars (placeholder) | The open end of the fill line inside the void (L5) |
| `fill_bulkhead` | 4 cement, 5 gravel → 2 | A metre of shotcrete barricade closing a void (L5) |
| `paste_fill` | None, and no item. The fill outlet places it | Paste fill, wet then set after a game day (L5) |
| `dry_tails` | None. The tailings filter makes it | The filter's cake, 1.8 t a block: falls like sand, tipped on dumps, dug and pushed as soft ground (P4) |

Stamp mill:

```
CIC
CSC
CCC
```

`C` cobblestone, `I` iron ingot, `S` stick.

Hand screen:

```
S S
III
S S
```

`S` stick, `I` iron ingot.

Shaking table:

```
PPP
 I
PPP
```

`P` oak planks, `I` iron ingot.

Magnetic separator:

```
I I
 C
I I
```

`I` iron ingot, `C` copper ingot.

## Items

Sized rock, nuggets, concentrates, and reagents are registered from the enums in `TailingsItems`. They are not a hand-written list.

- **Sized:** four sizes times every `Rock` (8 country rocks, 3 vanilla metals, 27 ores).
- **Nuggets:** one per mineral, except iron and gold, which use vanilla. Nine nuggets, shapeless, make the mineral item: a Wildcatter item, a vanilla ingot (copper), or a Tailings item for zircon, ilmenite, rutile, and monazite.
- **Concentrates:** `tailings:zircon_concentrate`, `ilmenite_concentrate`, `rutile_concentrate`, `monazite_concentrate`, `chromite_concentrate`, `scheelite_concentrate`, `pentlandite_concentrate`, `molybdenite_concentrate`, `cobaltite_concentrate`, `platinum_concentrate`. The 50% machines and the pressure filter produce them. Each of a Wildcatter mineral crafts, shapeless, one for one into that mineral (`<mineral>_concentrate_to_mineral`), so chromite reaches Wildcatter's chromate kiln and pentlandite its fluid-bed roaster by hand.
- **Reagents:** `lime`, `xanthate`, `mibc`, `copper_sulfate`. Recipes are in the concentrator section.
- **Haulage items:** `mine_locomotive`, `mine_car`.
- **Blasting items (P3):** `cast_booster` (shapeless: 1 TNT makes 4), `detonator` (shapeless: TNT, copper ingot, redstone make 8),
  `blast_logger` (shapeless: copper ingot, redstone, 2 iron ingots), `blasting_key` (shapeless: iron nugget, redstone), and the
  `blasthole_drill` and `emulsion_truck` machine items (placeholder recipes).
- **Haulage items:** `mine_locomotive`, `mine_car`, `battery_locomotive`, `bottom_dump_car`, `loco_battery` (L2, L3).
- **Ventilation items (L1):** `vent_duct_cassette` (100 m of duct for the reel gantry: 8 duct round an iron block), `gas_detector`.
- **Paste fill items (L5):** `cement` (a 50 kg bag: one quicklime and one clay ball, shapeless, a placeholder until a cement kiln).
- **Dry mill items (L6):** `heavy_mineral_concentrate`, a 100 kg bag of moist HMC with its assay as item data (no recipe; the filter
  makes it).
- **DMS items (L7):** `ferrosilicon`, a 25 kg bag of milled 15 % Si ferrosilicon: 64 from Wildcatter's 1 t bulk bag of ferrosilicon
  75, an iron block and four iron ingots, shapeless (since 2026-11-19; the placeholder from iron, sand and coke is gone).
- **Shaft items:** `skip` (iron, iron bars and a hopper, placeholder): clicked on a headframe, it hangs on the next free rope (L4).

Block items exist for every block above, including the ones with no crafting recipe, except `skip` and `paste_fill`.

## Entities

| Id | Class | Renderer | Role |
|---|---|---|---|
| `tunnel_drill` | `TunnelDrillEntity` | `NoopRenderer` on both loaders | Not spawned since R1; an old one discards itself. Kept registered for the contraption wave |
| `mine_locomotive` | `MineVehicleEntity` | `MineVehicleRenderer` | Drives its train: path, speed, direction, cars |
| `mine_car` | `MineVehicleEntity` | `MineVehicleRenderer` | A car; its load, and whether it is loaded (synced) |
| `battery_locomotive` | `MineVehicleEntity` | `MineVehicleRenderer` (`BatteryLocomotiveModel`) | Drives its train on its own battery (L2) |
| `bottom_dump_car` | `MineVehicleEntity` | `MineVehicleRenderer` (`BottomDumpCarModel`) | A car that dumps through its floor over a track grizzly; its doors synced (L3) |
| `skip` | `ShaftSkipEntity` | `SkipRenderer` | A 3 t skip on its rope in a headframe's compartment; the hoist house sets its height (L4) |
| `mine_train` | `MineTrainEntity` | `NoopRenderer` | The block-stepped train before R5; an old one discards itself |
| `haul_truck` | `HaulTruckEntity` | `PitVehicleRenderer` (`HaulTruckModel`) | The 100 t truck: 91 t in its body by kilograms; driven, tips on jump |
| `wheel_loader` | `WheelLoaderEntity` | `PitVehicleRenderer` (`WheelLoaderModel`) | Digs soft ground or muck into its 20.4 t bucket and dumps it into a truck, on jump |
| `blasthole_drill` | `BlastholeDrillEntity` | `PitVehicleRenderer` (`BlastholeDrillModel`) | Drills a pattern of 270 mm holes to depth (P3); driven, drills one hole on jump |
| `emulsion_truck` | `EmulsionTruckEntity` | `PitVehicleRenderer` (`EmulsionTruckModel`) | 12 t of emulsion matrix; charges primed holes in its hose's reach on jump (P3) |
| `track_dozer` | `TrackDozerEntity` | `PitVehicleRenderer` (`TrackDozerModel`) | Pushes loose ground with its blade (CARRY, CUT, RAISED), cuts ramps to grade, pushes up berms (P4) |
| `ultra_haul_truck` | `UltraHaulTruckEntity` | `PitVehicleRenderer` (`UltraHaulTruckModel`) | The 360 t truck: the 100 t's class with its figures (P5b) |
| `hydraulic_shovel` | `HydraulicShovelEntity` | `PitVehicleRenderer` (`HydraulicShovelModel`) | 27 t bucket; digs, swings and loads either side; diesel or on its cable (P5c) |
| `rope_shovel` | `RopeShovelEntity` | `PitVehicleRenderer` (`RopeShovelModel`) | The lifted rope shovel: 100 t dipper on its trailing cable; no item, built from six parts (P5d) |
| `dragline` | `DraglineEntity` | `PitVehicleRenderer` (`DraglineModel`) | The lifted walking dragline: a 33 m³ bucket on its trailing cable, working its strip; no item, built from eleven parts (P6) |

Vehicles take no damage, except a sneaking empty-hand hit, which breaks them. They deal damage when the config allows it.
