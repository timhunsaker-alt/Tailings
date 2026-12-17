package dev.wildcatter.tailings.plant;

import dev.wildcatter.tailings.rock.Mineral;
import java.util.List;
import java.util.Map;

/**
 * Phase 4c (docs/multiblocks/full-recovery.md): what a concentrate's mineral carries. Shares are real concentrates' (proposed, but
 * cobalt's, which is sourced there), paid at {@link #GRADE_SCALE} times, except monazite, which is itself the rare earth ore. Plain Java.
 */
public final class ByProducts {
	private ByProducts() {
	}

	/**
	 * A game scaling, not a real grade (kept by Tim, 2026-12-17): real shares are too small to feel in play, so a by-product is paid at
	 * ten times its own. This pays more of these metals than the rock held; to revisit when they get a use.
	 */
	public static final double GRADE_SCALE = 10;
	/** One by-product item is this many kg (proposed, the size of a Wildcatter mineral's game item). */
	public static final double ITEM_KG = 10;
	/** Rhenium is counted by the kilogram (proposed): at 10 kg an item took a hundred molybdenite concentrates. */
	public static final double RHENIUM_ITEM_KG = 1;

	/** One by-product: its item, the real share of it in the mineral by mass, what that is scaled by, and one item's kg. */
	public record Share(String itemId, double realGrade, double scale, double itemKg) {
		/** The kg of it paid for a kg of the mineral. */
		public double grade() {
			return realGrade * scale;
		}
	}

	private static Share scaled(String itemId, double realGrade) {
		return new Share(itemId, realGrade, GRADE_SCALE, ITEM_KG);
	}

	private static final Map<Mineral, List<Share>> TABLE = Map.of(
			Mineral.SPHALERITE, List.of(scaled("tailings:cadmium", 0.003), scaled("tailings:indium", 0.0001)),
			Mineral.GALENA, List.of(scaled("wildcatter:silver_ingot", 0.005)),
			Mineral.MOLYBDENITE, List.of(new Share("tailings:rhenium", 0.0005, GRADE_SCALE, RHENIUM_ITEM_KG)),
			// Worthington mine, Sudbury: 1.28 % Co by weight (Handbook of Mineralogy; full-recovery.md, 4c)
			Mineral.PENTLANDITE, List.of(scaled("tailings:cobalt", 0.0128)),
			Mineral.MONAZITE, List.of(new Share("tailings:rare_earth_oxide", 0.60, 1, ITEM_KG)));

	public static List<Share> of(Mineral mineral) {
		return TABLE.getOrDefault(mineral, List.of());
	}

	/** The mineral whose paid item this is, or null if it carries nothing. */
	public static Mineral byItem(String itemId) {
		for (Mineral mineral : TABLE.keySet()) {
			if (mineral.phaseOneProductId().equals(itemId)) {
				return mineral;
			}
		}
		return null;
	}
}
