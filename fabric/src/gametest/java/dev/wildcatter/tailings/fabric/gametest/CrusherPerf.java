package dev.wildcatter.tailings.fabric.gametest;

import dev.wildcatter.multiblock.BigParts;
import dev.wildcatter.tailings.TailingsBlocks;
import dev.wildcatter.tailings.block.DumpBlockEntity;
import dev.wildcatter.tailings.block.PlantBlockEntity;
import dev.wildcatter.tailings.plant.Machine;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Frame times with eight gyratories in view (TAILINGS_ONLY=crusher_perf; Tim, 2026-12-10): a client game test draws a frame a tick and
 * waits out the tick, so each frame's own time is the client's ({@code Minecraft.getFrameTimeNs}), read after every tick. Measured with them all stopped, then all
 * running and fed. Uses only what Tailings had before the gyratory's dust and rock, so the same file times the old build.
 */
final class CrusherPerf {
	private static final int SETS = 8, TICKS = 300;
	private final ClientGameTestContext context;

	CrusherPerf(ClientGameTestContext context) {
		this.context = context;
	}

	private static void log(String line) {
		System.out.println("[tailings-test] crusher_perf: " + line);
	}

	void run() {
		context.runOnClient(client -> {
			client.options.particles().set(ParticleStatus.ALL);
			client.options.inactivityFpsLimit().set(net.minecraft.client.InactivityFpsLimit.MINIMIZED);
		});
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			TestServerContext server = world.getServer();
			context.waitTicks(40);
			int y = server.computeOnServer(srv -> srv.overworld().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 0, 0));
			BlockPos b = new BlockPos(-300, y + 2, 200);
			server.runCommand("time set noon");
			server.runCommand("gamerule advance_time false");
			server.runCommand("weather clear");
			server.runCommand("gamemode spectator @p");
			// a row of eight primaries 16 m apart, seen from the south, about 25 to 70 m away
			server.runCommand(String.format(Locale.ROOT, "tp @p %d %d %d 180 30", b.getX() + 8 * SETS, b.getY() + 28, b.getZ() + 26));
			context.waitTicks(40);
			List<BlockPos> mains = new ArrayList<>();
			server.runOnServer(srv -> {
				ServerLevel level = srv.overworld();
				var c0 = net.minecraft.world.level.ChunkPos.containing(b.offset(-20, 0, -20));
				var c1 = net.minecraft.world.level.ChunkPos.containing(b.offset(16 * SETS + 20, 0, 40));
				for (int cx = c0.x(); cx <= c1.x(); cx++) {
					for (int cz = c0.z(); cz <= c1.z(); cz++) {
						level.setChunkForced(cx, cz, true);
					}
				}
				Trailer.fillBox(level, b, Blocks.AIR, -10, 16 * SETS + 10, 0, 30, -10, 20);
				Trailer.fillBox(level, b, Blocks.STONE, -10, 16 * SETS + 10, -3, -1, -10, 20);
				for (int i = 0; i < SETS; i++) {
					BlockPos o = b.offset(16 * i, 0, 0);
					Trailer.plant(level, Machine.SURGE_POCKET, o.offset(3, 2, 1));
					Trailer.plant(level, Machine.GYRATORY_CRUSHER, o.offset(4, 8, 2));
					Trailer.part(level, TailingsBlocks.GYRATORY_POCKET, o.offset(0, 18, 0));
					mains.add(o.offset(4, 8, 2));
				}
			});
			context.waitTicks(100);
			try {
				context.waitFor(client -> client.levelRenderer.hasRenderedAllSections(), 600);
			} catch (RuntimeException | AssertionError ex) {
				log("sections still compiling");
			}
			context.waitTicks(100);
			double[] off = time("all stopped");
			server.runOnServer(srv -> {
				ServerLevel level = srv.overworld();
				for (int i = 0; i < SETS; i++) {
					((PlantBlockEntity) level.getBlockEntity(mains.get(i))).forceRunning();
					DumpBlockEntity pocket = (DumpBlockEntity) BigParts.entity(level, b.offset(16 * i, 18, 0));
					pocket.offer(Map.of("minecraft:copper_ore", Math.min(600, pocket.capacity() / 2)));
				}
			});
			context.waitTicks(100);
			double[] on = time("all running and fed");
			log("status of the first: " + server.computeOnServer(srv -> ((PlantBlockEntity) srv.overworld().getBlockEntity(mains.get(0))).status()));
			log(String.format(Locale.ROOT, "RESULT frame ms (median, 95th): stopped %.2f, %.2f; running and fed %.2f, %.2f", off[0], off[1], on[0], on[1]));
		}
	}

	/** The wall time of each of {@link #TICKS} frames: its median and 95th percentile, ms. */
	private double[] time(String what) {
		double[] ms = new double[TICKS];
		for (int i = 0; i < TICKS; i++) {
			context.waitTick();
			ms[i] = context.computeOnClient(client -> client.getFrameTimeNs()) / 1e6;
		}
		String particles = context.computeOnClient(client -> client.particleEngine.countParticles());
		Arrays.sort(ms);
		double[] r = {ms[TICKS / 2], ms[TICKS * 95 / 100]};
		log(String.format(Locale.ROOT, "%s: median %.2f ms, 95th %.2f ms a frame, particles %s", what, r[0], r[1], particles));
		return r;
	}
}
