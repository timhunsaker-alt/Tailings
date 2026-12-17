package dev.wildcatter.tailings.plant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.wildcatter.tailings.rock.Mineral;
import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** The nuggets rule's cake (docs/multiblocks/flotation-bank.md): whole nuggets out, a whole item at nine. */
class FilterCakeTest {
	@Test
	void aWholeItemIsNineNuggets() {
		for (Mineral mineral : Mineral.values()) {
			FilterCake cake = new FilterCake();
			double nugget = mineral.nuggetAmount().doubleValue();
			cake.add(mineral, 8.9 * nugget);
			assertFalse(cake.wholeItem(mineral), mineral + " at 8.9");
			cake.add(mineral, 0.1 * nugget);
			assertTrue(cake.wholeItem(mineral), mineral + " at 9");
		}
	}

	/** Loose nuggets sent back from the output are paid again, none lost. */
	@Test
	void nuggetsPutBackAreNotLost() {
		FilterCake cake = new FilterCake();
		cake.add(Mineral.ZIRCON, 12.4 * Mineral.ZIRCON.nuggetAmount().doubleValue());
		assertEquals(12, cake.takeNuggets(Mineral.ZIRCON));
		cake.putBack(Mineral.ZIRCON, 12);
		assertTrue(cake.wholeItem(Mineral.ZIRCON));
		assertEquals(12, cake.takeNuggets(Mineral.ZIRCON));
		assertEquals(0.4 * Mineral.ZIRCON.nuggetAmount().doubleValue(), cake.held(Mineral.ZIRCON), 1e-6);
	}

	@Test
	void looseNuggetsAreKnownByTheirItem() {
		assertTrue(Mineral.isLooseNugget("tailings:zircon_nugget"));
		assertTrue(Mineral.isLooseNugget("minecraft:iron_nugget"));
		assertFalse(Mineral.isLooseNugget("tailings:zircon_concentrate"));
		assertFalse(Mineral.isLooseNugget("minecraft:copper_ingot"));
	}

	/** The minerals with no concentrate or ingot: their nuggets never pack, so none of them waits for its nine. */
	@Test
	void someNuggetsNeverPack() {
		Set<Mineral> never = EnumSet.noneOf(Mineral.class);
		for (Mineral mineral : Mineral.values()) {
			assertEquals(mineral.packs(), Mineral.isLooseNugget(mineral.nuggetId()), mineral.nuggetId());
			if (!mineral.packs()) {
				never.add(mineral);
			}
		}
		assertEquals(EnumSet.of(Mineral.URANINITE, Mineral.PITCHBLENDE, Mineral.SULFUR, Mineral.HALITE, Mineral.SYLVITE, Mineral.FLUORITE,
				Mineral.BAUXITE, Mineral.DOLOMITE, Mineral.GRAPHITE, Mineral.BORAX, Mineral.SPODUMENE, Mineral.BARITE, Mineral.BENTONITE,
				Mineral.PYROLUSITE, Mineral.PHOSPHATE), never);
	}
}
