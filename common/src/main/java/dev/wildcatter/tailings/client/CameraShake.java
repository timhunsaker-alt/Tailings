package dev.wildcatter.tailings.client;

import net.minecraft.client.Minecraft;

/**
 * A subtle shake of the player's view near a running gyratory (Tim, 2026-12-10): the strongest crusher close by offers its strength each
 * client tick, and each loader's camera hook adds {@link #angles} to the view. Off with {@code cameraShake=false} in
 * {@code config/tailings-client.properties}. Visual only.
 */
public final class CameraShake {
	/** At full strength: the sway at the eccentric's 2.5 Hz and the crushing's jitter, degrees. */
	private static final float SWAY_DEG = 0.22F, JITTER_DEG = 0.08F;
	private static final double ECCENTRIC_HZ = 2.5, JITTER_HZ = 11.0;
	private static float offered, strength;
	private static long offeredAt = Long.MIN_VALUE, strengthAt = Long.MIN_VALUE;

	private CameraShake() {
	}

	/** A crusher close by asks for a shake of {@code s} (0 to 1) this tick; the strongest wins. */
	public static void offer(long gameTime, float s) {
		if (offeredAt != gameTime) {
			offeredAt = gameTime;
			offered = 0;
		}
		offered = Math.max(offered, s);
	}

	/** The yaw, pitch and roll to add to the view now, degrees; zeros when nothing shakes it or the player turned it off. */
	public static float[] angles(float partialTick) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || !ClientSettings.cameraShake()) {
			return null;
		}
		long now = mc.level.getGameTime();
		if (strengthAt != now) {
			// eased toward what this tick's crushers offered, so walking up to one or its feed stopping does not jerk the view
			float target = offeredAt >= now - 1 ? offered : 0;
			strength += (target - strength) * 0.25F;
			strengthAt = now;
		}
		if (strength < 0.01F) {
			return null;
		}
		double t = (now + partialTick) / 20.0;
		double e = 2 * Math.PI * ECCENTRIC_HZ * t, j = 2 * Math.PI * JITTER_HZ * t;
		float pitch = (float) (strength * (SWAY_DEG * Math.sin(e) + JITTER_DEG * Math.sin(j)));
		float yaw = (float) (strength * (SWAY_DEG * 0.6 * Math.cos(e) + JITTER_DEG * 0.5 * Math.sin(j * 1.3 + 1)));
		float roll = (float) (strength * SWAY_DEG * 0.4 * Math.sin(e + 0.7));
		return new float[] {yaw, pitch, roll};
	}
}
