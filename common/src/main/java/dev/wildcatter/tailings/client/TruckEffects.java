package dev.wildcatter.tailings.client;

import dev.wildcatter.tailings.TailingsSounds;
import dev.wildcatter.tailings.entity.HaulTruckEntity;
import dev.wildcatter.tailings.pit.Pour;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * A haul truck's dump on the client (Tim, 2026-12-10), from what the entity already syncs (its lift and its pour's way):
 * <ul>
 * <li>the hoist's hydraulic whine while the body rises or lowers;</li>
 * <li>the carried rock's own particles off the tail lip for as long as load is falling from it;</li>
 * <li>a dust puff, and the rock's particles, where the first of it lands.</li>
 * </ul>
 * The tumbling chunks are drawn by {@link PitVehicleRenderer}. Rates fade from 16 to 64 blocks away, halve at Decreased particles,
 * stop at Minimal, and every truck together spawns at most {@link #BUDGET} a tick. No packets: the pour's way is synced once, at its start.
 */
public final class TruckEffects {
	private static final int BUDGET = 30;
	/** Particles a tick off the lip while load falls, and in the first landing's puff. */
	private static final double LIP = 3.0;
	private static final int PUFF_DUST = 10, PUFF_ROCK = 12;
	private static final double FULL_TO = 16, NONE_FROM = 64;
	private static final RandomSource RANDOM = RandomSource.create();
	/** Each truck's lift last tick, its hoist sound, and the pour (by its first launch) whose first landing has had its puff. */
	private static final Map<Integer, Float> LIFT = new HashMap<>();
	private static final Map<Integer, HoistSound> HOIST = new HashMap<>();
	private static final Map<Integer, Long> PUFFED = new HashMap<>();
	private static long budgetAt = Long.MIN_VALUE;
	private static int left;

	private TruckEffects() {
	}

	public static void tick(HaulTruckEntity truck) {
		Minecraft mc = Minecraft.getInstance();
		ClientLevel level = mc.level;
		if (level == null || truck.level() != level || mc.player == null) {
			return;
		}
		int id = truck.getId();
		float lift = truck.lift();
		Float before = LIFT.put(id, lift);
		if (before != null && Math.abs(lift - before) > 1e-5F) {
			HoistSound playing = HOIST.get(id);
			if (playing == null || playing.isStopped()) {
				HoistSound sound = new HoistSound(truck);
				HOIST.put(id, sound);
				mc.getSoundManager().play(sound);
			}
		}
		Pour.Shown shown = truck.shownPour();
		if (shown.globs().isEmpty()) {
			PUFFED.remove(id);
			return;
		}
		ParticleStatus setting = mc.options.particles().get();
		double d = mc.player.getEyePosition().distanceTo(truck.position());
		double scale = setting == ParticleStatus.MINIMAL ? 0 : setting == ParticleStatus.DECREASED ? 0.5 : 1;
		scale *= d <= FULL_TO ? 1 : d >= NONE_FROM ? 0 : 1 - (d - FULL_TO) / (NONE_FROM - FULL_TO);
		if (scale <= 0) {
			return;
		}
		long now = level.getGameTime();
		if (budgetAt != now) {
			budgetAt = now;
			left = BUDGET;
		}
		Pour.Glob falling = null, first = null;
		long start = Long.MAX_VALUE;
		for (Pour.Glob g : shown.globs()) {
			if (g.kind() == Pour.BODY) {
				continue;
			}
			start = Math.min(start, g.launch());
			if (first == null || g.launch() + g.fall() < first.launch() + first.fall()) {
				first = g;
			}
			long dt = now - g.launch();
			if (dt >= 0 && dt < g.fall()) {
				falling = g;
			}
		}
		// off the lip, while any of the load is falling from it
		if (falling != null) {
			BlockState rock = Block.stateById(falling.state());
			Vec3 tail = PitVehicleRenderer.drawnLip(truck, 0);
			Vec3 lip = tail != null ? tail : falling.lip(), land = falling.land();
			Vec3 out = new Vec3(land.x - lip.x, 0, land.z - lip.z);
			out = out.lengthSqr() < 1e-6 ? Vec3.ZERO : out.normalize().scale(0.08);
			for (int n = count(LIP * scale); n > 0; n--) {
				double across = (RANDOM.nextDouble() - 0.5) * falling.wide();
				Vec3 side = new Vec3(-out.z, 0, out.x).normalize().scale(across);
				level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, rock), lip.x + side.x, lip.y - RANDOM.nextDouble() * 0.6, lip.z + side.z,
						out.x, -0.05, out.z);
			}
		}
		// a puff where the first of it lands, once a pour
		if (first != null && now >= first.launch() + first.fall() && !Long.valueOf(start).equals(PUFFED.get(id))) {
			PUFFED.put(id, start);
			BlockState rock = Block.stateById(first.state());
			Vec3 at = first.land();
			for (int n = count(PUFF_DUST * scale); n > 0; n--) {
				double a = RANDOM.nextDouble() * Math.PI * 2, s = 0.04 + RANDOM.nextDouble() * 0.06;
				level.addParticle(ParticleTypes.DUST_PLUME, at.x, at.y + 0.3, at.z, Math.cos(a) * s, 0.04 + RANDOM.nextDouble() * 0.04, Math.sin(a) * s);
			}
			for (int n = count(PUFF_ROCK * scale); n > 0; n--) {
				double a = RANDOM.nextDouble() * Math.PI * 2, s = 0.1 + RANDOM.nextDouble() * 0.1;
				level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, rock), at.x, at.y + 0.3, at.z, Math.cos(a) * s, 0.15, Math.sin(a) * s);
			}
		}
	}

	private static int count(double rate) {
		int n = (int) rate + (RANDOM.nextDouble() < rate - (int) rate ? 1 : 0);
		n = Math.min(n, left);
		left -= n;
		return n;
	}

	/** Whether any truck's hoist whine is playing (for the game test). */
	public static boolean hoistPlayingForTest() {
		return HOIST.values().stream().anyMatch(s -> !s.isStopped());
	}

	/** Forgets every truck; called when the world changes. */
	public static void clear() {
		LIFT.clear();
		HOIST.clear();
		PUFFED.clear();
	}

	/** The hoist's whine, bound to its truck: it plays while the body moves and fades out when it stops, or the truck is gone. */
	private static final class HoistSound extends AbstractTickableSoundInstance {
		private static final float FADE = 0.08F, LOUD = 1.6F;
		private final HaulTruckEntity truck;
		/** Ticks since the body last moved: the lift is synced now and then, so it fades only after a few still ticks. */
		private static final int STILL = 6;
		private float lastLift, fade;
		private int still;
		private boolean rising = true;

		HoistSound(HaulTruckEntity truck) {
			super(TailingsSounds.TRUCK_HOIST, SoundSource.NEUTRAL, RandomSource.create());
			this.truck = truck;
			this.looping = true;
			this.delay = 0;
			this.attenuation = SoundInstance.Attenuation.LINEAR;
			this.lastLift = truck.lift();
			this.volume = 0.01F;
			place();
		}

		private void place() {
			Vec3 lip = truck.position();
			this.x = lip.x;
			this.y = lip.y + 2;
			this.z = lip.z;
		}

		@Override
		public void tick() {
			float lift = truck.lift();
			boolean moved = Math.abs(lift - lastLift) > 1e-5F;
			if (moved) {
				rising = lift > lastLift;
			}
			still = moved ? 0 : still + 1;
			lastLift = lift;
			fade = !truck.isRemoved() && still < STILL ? Math.min(1, fade + FADE) : fade - FADE;
			if (fade <= 0 && still >= STILL) {
				stop();
				return;
			}
			place();
			volume = Math.max(0.01F, LOUD * fade);
			// the pump works harder lifting the loaded body than letting the empty one down
			pitch = rising ? 1.0F : 0.85F;
		}

		@Override
		public boolean canStartSilent() {
			return true;
		}
	}
}
