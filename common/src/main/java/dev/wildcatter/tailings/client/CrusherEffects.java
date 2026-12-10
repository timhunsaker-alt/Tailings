package dev.wildcatter.tailings.client;

import dev.wildcatter.multiblock.BigParts;
import dev.wildcatter.tailings.block.PlantBlockEntity;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * A gyratory's dust and rock on the client (Tim, 2026-12-10), from what its block entity last synced: whether its motor runs, the share of
 * its rated throughput it crushes and the block of that rock. No packet per particle. Vanilla particle types, so shaders light them:
 * <ul>
 * <li>at the pinch, the closed side the mantle leans toward: the rock's own block-break particles;</li>
 * <li>over the bowl: a slow dust plume;</li>
 * <li>under the discharge: the rock's fines falling.</li>
 * </ul>
 * Each follows the feed rate, fades from 16 to 64 blocks away, halves at Decreased particles and stops at Minimal; all crushers together
 * spawn at most {@link #BUDGET} a tick. A player within {@link #SHAKE_RANGE} blocks gets a subtle camera shake ({@link CameraShake}).
 */
public final class CrusherEffects {
	/** The bowl's centre and the throat's shape in the part's frame (as PlantRenderer draws it), m. */
	static final float CX = 3.0F, CZ = 3.0F, THROAT_TOP = 9.2F, THROAT_BOTTOM = 7.4F, THROAT_R_TOP = 1.95F, THROAT_R_BOTTOM = 1.75F;
	/** Particles a client tick, every crusher together. */
	private static final int BUDGET = 40;
	/** At full feed: particles a tick at the pinch, of dust over the bowl, and of fines under the discharge. */
	private static final double PINCH = 2.0, PLUME = 0.35, FINES = 1.0;
	private static final double FULL_TO = 16, NONE_FROM = 64, SHAKE_RANGE = 6;
	private static final RandomSource RANDOM = RandomSource.create();
	private static final Map<String, BlockState> STATES = new HashMap<>();
	private static long budgetAt = Long.MIN_VALUE;
	private static int left;

	private CrusherEffects() {
	}

	/** One crusher's client tick. */
	public static void tick(PlantBlockEntity plant) {
		Minecraft mc = Minecraft.getInstance();
		ClientLevel level = mc.level;
		if (level == null || plant.getLevel() != level || mc.player == null || !plant.moving()) {
			return;
		}
		int turns = BigParts.turns(plant.getBlockState());
		float feed = plant.feedShare();
		Vec3 centre = at(plant, turns, CX, 8.4, CZ);
		Vec3 eye = mc.player.getEyePosition();
		double d = eye.distanceTo(centre);
		// the shake by how far the player is from the crusher's body, not its middle: beside it or on its top, it is felt
		double near = Math.sqrt(new net.minecraft.world.phys.AABB(at(plant, turns, 0.2, 0, 0.2), at(plant, turns, 5.8, 10, 5.8)).distanceToSqr(eye));
		if (near < SHAKE_RANGE) {
			CameraShake.offer(level.getGameTime(), (feed > 0 ? 1.0F : 0.4F) * (float) (1 - near / SHAKE_RANGE));
		}
		if (feed <= 0) {
			return;
		}
		ParticleStatus setting = mc.options.particles().get();
		double scale = setting == ParticleStatus.MINIMAL ? 0 : setting == ParticleStatus.DECREASED ? 0.5 : 1;
		scale *= d <= FULL_TO ? 1 : d >= NONE_FROM ? 0 : 1 - (d - FULL_TO) / (NONE_FROM - FULL_TO);
		if (scale <= 0) {
			return;
		}
		if (budgetAt != level.getGameTime()) {
			budgetAt = level.getGameTime();
			left = BUDGET;
		}
		double rate = Math.min(1.5, feed) * scale;
		BlockState rock = state(plant.feedRock());
		// the pinch: where the mantle leans in toward the concave this instant, as the renderer draws it
		double lean = Math.toRadians(plant.lastTurned());
		for (int n = count(PINCH * rate); n > 0; n--) {
			double a = lean + (RANDOM.nextDouble() - 0.5) * 0.9, r = 1.55 + RANDOM.nextDouble() * 0.25;
			double y = 8.0 + RANDOM.nextDouble() * 0.9;
			Vec3 p = at(plant, turns, CX + r * Math.cos(a), y, CZ + r * Math.sin(a));
			Vec3 out = turn(turns, Math.cos(a) * 0.04, Math.sin(a) * 0.04);
			add(level, new BlockParticleOption(ParticleTypes.BLOCK, rock), p, out.x, 0.06 + RANDOM.nextDouble() * 0.08, out.z);
		}
		// dust rising slowly out of the bowl
		for (int n = count(PLUME * rate); n > 0; n--) {
			double a = RANDOM.nextDouble() * Math.PI * 2, r = 0.8 + RANDOM.nextDouble() * 1.1;
			Vec3 p = at(plant, turns, CX + r * Math.cos(a), THROAT_TOP + 0.3, CZ + r * Math.sin(a));
			add(level, ParticleTypes.DUST_PLUME, p, 0, 0.02 + RANDOM.nextDouble() * 0.02, 0);
		}
		// the fines falling out of the discharge, into the surge pocket under it
		for (int n = count(FINES * rate); n > 0; n--) {
			Vec3 p = at(plant, turns, 2.3 + RANDOM.nextDouble() * 1.4, 0.55, 2.3 + RANDOM.nextDouble() * 1.4);
			add(level, new BlockParticleOption(ParticleTypes.FALLING_DUST, rock), p, 0, -0.05, 0);
		}
	}

	/** How many to spawn for a rate a tick: its whole part, its fraction by chance, within what is left of the tick's budget. */
	private static int count(double rate) {
		int n = (int) rate + (RANDOM.nextDouble() < rate - (int) rate ? 1 : 0);
		n = Math.min(n, left);
		left -= n;
		return n;
	}

	private static void add(ClientLevel level, ParticleOptions what, Vec3 p, double vx, double vy, double vz) {
		level.addParticle(what, p.x, p.y, p.z, vx, vy, vz);
	}

	/** A point in the part's frame (x east, z south from the main cell's corner, facing north), in the world. */
	static Vec3 at(PlantBlockEntity plant, int turns, double x, double y, double z) {
		Vec3 t = turn(turns, x - 0.5, z - 0.5);
		return new Vec3(plant.getBlockPos().getX() + 0.5 + t.x, plant.getBlockPos().getY() + y, plant.getBlockPos().getZ() + 0.5 + t.z);
	}

	/** A horizontal vector in the part's frame, turned as the part is (the renderer's -90 degrees about y a turn). */
	private static Vec3 turn(int turns, double x, double z) {
		for (int i = 0; i < turns; i++) {
			double t = x;
			x = -z;
			z = t;
		}
		return new Vec3(x, 0, z);
	}

	/** A block's default state by id, cobblestone for none or an unknown one. */
	static BlockState state(String id) {
		return STATES.computeIfAbsent(id, key -> {
			Identifier at = key.isEmpty() ? null : Identifier.tryParse(key);
			BlockState s = at == null ? Blocks.AIR.defaultBlockState() : BuiltInRegistries.BLOCK.getValue(at).defaultBlockState();
			return s.isAir() ? Blocks.COBBLESTONE.defaultBlockState() : s;
		});
	}
}
