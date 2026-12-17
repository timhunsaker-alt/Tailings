package dev.wildcatter.tailings.plant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.wildcatter.tailings.rock.Mineral;
import org.junit.jupiter.api.Test;

/** What a concentrate's by-products pay (docs/multiblocks/full-recovery.md, 4c). */
class ByProductsTest {
	private static ByProducts.Share only(Mineral mineral) {
		assertEquals(1, ByProducts.of(mineral).size());
		return ByProducts.of(mineral).get(0);
	}

	/** Cobalt on Sudbury pentlandite's 1.28 %, times the game's ten: 55.68 kg in a 435 kg concentrate, five items and a part. */
	@Test
	void cobaltIsSudburysShareTimesTen() {
		ByProducts.Share cobalt = only(Mineral.PENTLANDITE);
		assertEquals(0.0128, cobalt.realGrade(), 1e-12);
		assertEquals(0.128, cobalt.grade(), 1e-12);
		double kg = Mineral.PENTLANDITE.itemAmount().doubleValue() * cobalt.grade();
		assertEquals(55.68, kg, 1e-6);
		assertEquals(5, (int) (kg / cobalt.itemKg()));
	}

	/** A 1 kg rhenium item takes about ten molybdenite concentrates of 19.875 kg. */
	@Test
	void rheniumTakesAboutTenConcentrates() {
		ByProducts.Share rhenium = only(Mineral.MOLYBDENITE);
		assertEquals(0.0005, rhenium.realGrade(), 1e-12);
		assertEquals(10.06, rhenium.itemKg() / (Mineral.MOLYBDENITE.itemAmount().doubleValue() * rhenium.grade()), 0.01);
	}

	/** Every by-product but monazite's is scaled by the same ten, and no mineral pays more by-product than its own mass. */
	@Test
	void theScalingIsTenAndStaysUnderTheMineral() {
		for (Mineral mineral : Mineral.values()) {
			double total = 0;
			for (ByProducts.Share share : ByProducts.of(mineral)) {
				assertEquals(mineral == Mineral.MONAZITE ? 1 : ByProducts.GRADE_SCALE, share.scale(), 0, share.itemId());
				total += share.grade();
			}
			assertTrue(total < 1, mineral + " pays " + total);
		}
	}
}
