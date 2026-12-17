# The dozer on the coarse-ore stockpile (2026-11-28), a fix while filming

Branch `dozer-stockpile`. The spec ([primary-gyratory-stockpile.md](../multiblocks/primary-gyratory-stockpile.md), "Dozing the dead
pile in") says the track dozer works on `stockpile_rock` like muck. As built it did not: the blade took only `muck` and soft ground, so
stockpile rock stopped it ("blocked by Stockpile Rock"), and what it laid was muck, which the reclaim feeders do not draw. Found while
planning the dozer short. Format as in `README.md` here.

**Accepted as built by Tim 2026-12-17** (all three entries, with the backlog's Wave 1).

### 1. The dozer takes stockpile rock
- **Chosen:** stockpile rock goes into the blade with its crushed rock, quarter by quarter, as muck does. Cut from under the pile's
  slope, the slope above rolls into the gap by the stockpile's own rule (the same stir as a feeder's draw).
- **Why:** the spec; and dozing the dead pile over the drawholes is what real coarse-ore stockpiles do.
- **Alternatives:** none.

### 2. What it lays: stockpile rock if the blade holds nothing else
- **Chosen:** a blade holding only stockpile rock lays it back as stockpile rock (pushed over a drawhole's rim, left in front when it
  reverses, spilled off the blade's ends, a berm or a spread lift), so it stays crushed and the feeders can draw it. Once the blade has
  taken any muck or soil, the whole load lays as muck (and soil as itself) until the blade is empty again.
- **Why:** crushed rock with run-of-mine muck in it is no longer the crushed size class; keeping a per-block record of what is in the
  blade is more than the case needs. The flag is saved with the dozer (`blade_crushed`).
- **Alternatives:** lay by the majority of the blade (more to explain, little gained).

### 3. How a dozer gets the dead rock in
- **Chosen:** no new rule. The dozer cannot climb a 37-degree slope (it climbs a 1-block step and a 40 % ramp), so it works at the
  bench's level from outside the pile: it cuts the dead pile's toe, the slope rolls into the cut, and it pushes the load to the edge of a
  feeder's drawhole. At the opening it is at a crest and pushes the load over; short of it the operator reverses and the load is left in
  front, rolling into the draw-down cone. The scene's operator stops with the blade 4.4 m short of the opening, backs 8 m to the dead
  pile's face and goes again.
- **Measured** (`p7_stockpile_doze`, four runs): the three-feeder pile drawn to NO FEED is 34-35 % live; twelve pushes along the middle
  feeder's line take it to 41-49 %.
