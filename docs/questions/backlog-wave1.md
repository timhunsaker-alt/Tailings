# Backlog Wave 1 (branch `backlog-wave1`, 2026-12-17)

Tim approved the wave and its recommended answers on 2026-12-17. These are the calls made while building it that the approval did not
name. Format as in [README.md](README.md). Entries 1, 2 and 6 need Tim.

### 1. The rhenium item is 1 kg
- **Chosen:** 1 kg *(proposed)*; every other by-product item stays 10 kg. About ten molybdenite concentrates make one.
- **Why:** Tim asked for a smaller item. Rhenium is counted and priced by the kilogram (US Geological Survey, *Mineral Commodity
  Summaries 2026*, Rhenium). Rhenium has no use yet, so nothing is priced on it. *Needs Tim:* the size.
- **Alternatives:** 0.1 kg (one a concentrate); 10 kg with a higher share (not real).

### 2. The switch house's relay can trip a little early
- **Found:** the relay measures when the circuit is solved, every 4 ticks and later in a busy world, and counts the whole time since the
  solve before, the part before the overload too. So a 1 s trip comes 0.85 to 1 s after the load goes up.
- **Chosen:** only the test was changed (`pit_switch_house` times it from the relay's own measurements); the relay is as it was.
- *Needs Tim:* recommended: count only from the first solve over the pickup, as Wildcatter is doing for its relays (its W-51n-timer).
  Trips would then come 1 to 1.2 s after the overload.

### 3. What the rope shovel answers
- **Chosen:** RUN is its AUTO, at the stake it was stopped at or where it stands. RUNNING stays on until the pass in hand is done. DONE
  never comes on, as it has no job to finish. Somebody in its cab keeps it whatever the PLC says, with HAND on. A PLC that goes quiet
  leaves it as it was, as the dragline. RUN does not lift it off its parts.
- **Why:** the dragline's and the drill's rules (p6-dragline.md, 18), applied to a machine without a job.
- **Alternatives:** RUN off stopping a driver too, as the dragline by hand does (its brakes); DONE when its face is worked out.

### 4. Parts with nothing to command have no selector
- **Chosen:** a plant part with no motor (a grizzly, a bin, a thickener pond) shows no label, and the Selector Key says it has no
  selector. Before, the key stepped one that did nothing.
- **Why:** a label on it would promise a control that is not there; plain rails already worked this way.

### 5. The nuggets a hopper leaves
- **Chosen:** when loose nuggets of other minerals hold every output stack, one mineral's go back into the part's cake so that a whole
  item can come out, and FULL means a whole item is waiting.
- **Why:** with hoppers leaving nuggets, three minerals through one filter would otherwise jam it for good. Nothing is lost: the cake
  pays them again.
- **Alternatives:** a third output stack for every mineral; hoppers taking nuggets once the output is full (they would never pack).

### 6. Nuggets with nothing to pack into
- **Found in review:** fifteen minerals (uraninite, sulfur, halite and others; the list is in flotation-bank.md) have no concentrate or
  ingot, so their nuggets never pack. The new rule kept them in the electrowinning bank for good: a heap on tuff, with a hopper under the
  cells, stopped giving uraninite.
- **Chosen:** a hopper takes those nuggets, as it did in 0.3.1, and loose nuggets that are waiting to pack give way to them.
- *Needs Tim:* it is an exception to "whole items only". Recommended: keep it, as nothing changes for a heap line already built.
- **Alternatives:** the bank packs nine into the mineral itself (nine uraninite nuggets to a uraninite, the same as crafting them), so a
  hopper takes whole items with no exception.
