package dev.wildcatter.tailings.fabric.gametest;

import dev.wildcatter.client.MachineSound;
import dev.wildcatter.multiblock.BigParts;
import dev.wildcatter.tailings.TailingsBlocks;
import dev.wildcatter.tailings.TailingsEntities;
import dev.wildcatter.tailings.block.DumpBlockEntity;
import dev.wildcatter.tailings.block.PlantBlockEntity;
import dev.wildcatter.tailings.entity.HaulTruckEntity;
import dev.wildcatter.tailings.plant.Machine;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * The gyratory and the haul truck on camera (TAILINGS_ONLY=visual; Tim, 2026-12-10): each state filmed, stilled and checked from what
 * the client holds. The crusher off, powered and empty, powered and fed; the truck idle, dumping, lowering its body. Stills go to
 * VISUAL_OUT (default {@code visual-shots} in the run folder), films to {@code fabric/build/scene-videos/visual_*.mov}. VISUAL_SHOTS=a,b
 * runs only those of crusher, truck.
 */
final class VisualScene {
	private static final Path OUT = Path.of(System.getenv().getOrDefault("VISUAL_OUT", "visual-shots")).toAbsolutePath();
	private static final int W = 1080, H = 1350;

	private final ClientGameTestContext context;
	private final List<String> failures = new ArrayList<>();
	private TestServerContext server;
	private BlockPos b;

	VisualScene(ClientGameTestContext context) {
		this.context = context;
	}

	private static void log(String line) {
		System.out.println("[tailings-test] visual: " + line);
	}

	void run() {
		context.runOnClient(client -> {
			client.options.particles().set(ParticleStatus.ALL);
			client.options.inactivityFpsLimit().set(net.minecraft.client.InactivityFpsLimit.MINIMIZED);
			if (!client.gui.hud.isHidden()) {
				client.gui.hud.toggle();
			}
		});
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			server = world.getServer();
			context.waitTicks(40);
			int y = server.computeOnServer(srv -> srv.overworld().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 0, 0));
			b = new BlockPos(200, y + 2, 200);
			server.runCommand("time set noon");
			server.runCommand("gamerule advance_time false");
			server.runCommand("weather clear");
			server.runCommand("gamemode spectator @p");
			look(b.getX() - 10, b.getY() + 20, b.getZ() - 10, b.getX(), b.getY(), b.getZ());
			context.waitTicks(40);
			if (shot("crusher")) {
				crusher();
			}
			if (shot("truck")) {
				truck();
			}
		} finally {
			context.runOnClient(client -> {
				if (client.gui.hud.isHidden()) {
					client.gui.hud.toggle();
				}
			});
		}
		if (!failures.isEmpty()) {
			throw new AssertionError("[tailings-test] visual: " + failures);
		}
	}

	private void check(boolean ok, String what) {
		log((ok ? "ok: " : "FAILED: ") + what);
		if (!ok) {
			failures.add(what);
		}
	}

	/** The primary as the pit line has it: the surge pocket, the gyratory on it, its dump pocket on top. */
	private void crusher() {
		BlockPos o = b;
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			force(level, o.offset(-20, 0, -20), o.offset(40, 0, 40));
			Trailer.fillBox(level, o, Blocks.AIR, -12, 26, 0, 34, -12, 22);
			Trailer.fillBox(level, o, Blocks.STONE, -12, 26, -3, -1, -12, 22);
			Trailer.plant(level, Machine.SURGE_POCKET, o.offset(3, 2, 1));
			Trailer.plant(level, Machine.GYRATORY_CRUSHER, o.offset(4, 8, 2));
			Trailer.part(level, TailingsBlocks.GYRATORY_POCKET, o.offset(0, 18, 0));
		});
		BlockPos main = o.offset(4, 8, 2);
		// the bowl's centre: the part's (3, 9.2, 3) from its main cell
		double bx = main.getX() + 3.0, by = main.getY() + 9.2, bz = main.getZ() + 3.0;
		context.waitTicks(60);
		sections();
		// 1: off
		top(bx, by, bz);
		boolean moving = context.computeOnClient(client -> plant(client, main).moving());
		check(!moving, "crusher off: its mantle stands (moving=" + moving + ")");
		still("crusher_0off_top");
		side(bx, by, bz);
		still("crusher_0off_side");
		// 2: powered, nothing in the pocket
		server.runOnServer(srv -> ((PlantBlockEntity) srv.overworld().getBlockEntity(main)).forceRunning());
		context.waitTicks(40);
		top(bx, by, bz);
		context.waitTicks(10);
		String empty = context.computeOnClient(client -> {
			PlantBlockEntity p = plant(client, main);
			return p.moving() + "," + p.feedShare() + "," + MachineSound.playingForTest(main) + "," + p.soundVolume() + "," + p.soundPitch();
		});
		String[] e = empty.split(",");
		check(Boolean.parseBoolean(e[0]), "powered and empty: its mantle moves (" + empty + ")");
		check(Float.parseFloat(e[1]) == 0, "powered and empty: no feed drawn (" + empty + ")");
		check(Boolean.parseBoolean(e[2]), "powered and empty: its idle rumble plays (" + empty + ")");
		log("empty: status " + server.computeOnServer(srv -> ((PlantBlockEntity) srv.overworld().getBlockEntity(main)).status()));
		film("crusher_1empty", 100, 25, null);
		// 3: powered and fed: copper ore in its pocket
		server.runOnServer(srv -> {
			DumpBlockEntity pocket = (DumpBlockEntity) BigParts.entity(srv.overworld(), o.offset(0, 18, 0));
			boolean took = pocket.offer(Map.of("minecraft:copper_ore", Math.min(400, pocket.capacity() / 2)));
			log("pocket took the ore: " + took + ", " + pocket.pocket() + " in it");
		});
		context.waitTicks(80);
		String fed = context.computeOnClient(client -> {
			PlantBlockEntity p = plant(client, main);
			return p.moving() + "," + p.feedShare() + "," + p.feedRock() + "," + MachineSound.playingForTest(main) + "," + p.soundVolume() + "," + p.soundPitch() + ","
					+ client.particleEngine.countParticles();
		});
		log("fed: client " + fed + "; server " + server.computeOnServer(srv -> ((PlantBlockEntity) srv.overworld().getBlockEntity(main)).status()));
		String[] f = fed.split(",");
		check(Float.parseFloat(f[1]) > 0, "powered and fed: its feed reaches the client (" + fed + ")");
		check("minecraft:copper_ore".equals(f[2]), "powered and fed: the rock it crushes reaches the client (" + fed + ")");
		check(Boolean.parseBoolean(f[3]) && Float.parseFloat(f[5]) == 1F, "powered and fed: its full rumble plays (" + fed + ")");
		top(bx, by, bz);
		film("crusher_2fed_top", 200, 25, null);
		side(bx, by, bz);
		film("crusher_2fed_side", 120, 40, null);
		// the shake: a player standing 2 m off the crusher's east side, at its shell
		look(bx + 5.0, by - 6.0, bz + 1.0, bx, by - 4.0, bz);
		context.waitTicks(20);
		float[] shake = context.computeOnClient(client -> dev.wildcatter.tailings.client.CameraShake.angles(0));
		check(shake != null && Math.abs(shake[0]) + Math.abs(shake[1]) > 0, "a player on the rim feels the shake");
		film("crusher_3rim", 80, 40, null);
		// off again: the rock and dust stop
		server.runOnServer(srv -> ((PlantBlockEntity) srv.overworld().getBlockEntity(main)).stopForced());
		context.waitTicks(80);
		String stopped = context.computeOnClient(client -> plant(client, main).moving() + "," + plant(client, main).feedShare());
		check(stopped.startsWith("false"), "stopped: its mantle stands again (" + stopped + ")");
	}

	private static PlantBlockEntity plant(net.minecraft.client.Minecraft client, BlockPos at) {
		return (PlantBlockEntity) client.level.getBlockEntity(at);
	}

	/** Looking down into the bowl from over the pocket's north rim. */
	private void top(double bx, double by, double bz) {
		look(bx + 0.3, by + 11.5, bz - 4.0, bx, by - 0.6, bz);
	}

	/** The whole primary from the north-east, the pocket and the bowl's top showing. */
	private void side(double bx, double by, double bz) {
		look(bx + 18.0, by + 12.0, bz - 16.0, bx, by + 2.0, bz);
	}

	/** A loaded 100 t truck on a flat pad: standing, tipping its load to the ground behind it, and lowering its body again. */
	private void truck() {
		BlockPos t0 = b.offset(80, -2, 0);
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			force(level, t0.offset(-30, 0, -30), t0.offset(40, 0, 50));
			Trailer.fillBox(level, t0, Blocks.AIR, -20, 30, 0, 20, -20, 40);
			Trailer.fillBox(level, t0, Blocks.STONE, -20, 30, -3, -2, -20, 40);
			Trailer.fillBox(level, t0, Blocks.COARSE_DIRT, -20, 30, -1, -1, -20, 40);
		});
		double tx = t0.getX() + 5.5, tz = t0.getZ() + 10.5;
		// from behind the tail (it faces south, +z), to the side: the hoist, the body and the pour
		look(tx + 11.0, t0.getY() + 4.0, tz - 13.0, tx, t0.getY() + 2.5, tz - 3.0);
		context.waitTicks(40);
		HaulTruckEntity[] truck = new HaulTruckEntity[1];
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			HaulTruckEntity t = TailingsEntities.HAUL_TRUCK.create(level, EntitySpawnReason.COMMAND);
			t.setPos(tx, t0.getY(), tz);
			t.setYRot(0);
			t.setFuel(t.tank());
			t.load().add("minecraft:granite", 50_000L);
			t.load().add("minecraft:copper_ore", 30_000L);
			t.refreshLoad();
			level.addFreshEntity(t);
			truck[0] = t;
		});
		context.waitTicks(40);
		sections();
		// 1: idle, loaded
		String idle = context.computeOnClient(client -> clientTruck(client) == null ? "none" : clientTruck(client).lift() + "," + clientTruck(client).fill());
		check(idle.startsWith("0.0,1.0"), "idle: body down, load full (" + idle + ")");
		still("truck_0idle");
		// 2: dumping: the body rises, the load pours out over the tail
		Filming film = context.computeOnClient(client -> Filming.start(client, "visual_truck_dump"));
		server.runOnServer(srv -> truck[0].pressJump(srv.overworld()));
		boolean whine = false, cylinders = false, chunks = false;
		float lastFill = 1;
		boolean shrank = false;
		int t = 0;
		for (int at : new int[] {20, 60, 92, 110, 130, 160, 200, 240, 280, 320}) {
			context.waitTicks(at - t);
			t = at;
			String s = context.computeOnClient(client -> {
				HaulTruckEntity c = clientTruck(client);
				var r = (dev.wildcatter.tailings.client.PitVehicleRenderer) client.getEntityRenderDispatcher().getRenderer(c);
				var state = r.createRenderState();
				r.extractRenderState(c, state, 0);
				return c.lift() + "," + c.fill() + "," + state.lift + "," + state.hoist.length + "," + state.chunks.length + "," + hoistPlaying(client) + "," + client.particleEngine.countParticles();
			});
			String[] p = s.split(",");
			log(String.format(Locale.ROOT, "dump t%03d: lift, fill, drawn lift, hoist floats, chunk floats, whine, particles = %s", at, s));
			whine |= Boolean.parseBoolean(p[5]);
			cylinders |= Integer.parseInt(p[3]) == 36;
			chunks |= Integer.parseInt(p[4]) > 0;
			float fill = Float.parseFloat(p[1]);
			shrank |= fill < lastFill - 0.05F && fill > 0.02F;
			lastFill = fill;
			still(String.format(Locale.ROOT, "truck_1dump_t%03d", at));
		}
		check(whine, "dumping: the hoist whines while the body rises");
		check(cylinders, "dumping: the hoist cylinders are drawn");
		check(chunks, "dumping: chunks tumble off the tail");
		check(shrank, "dumping: the load is seen part-poured, not gone at once");
		// 3: lowering its body again
		for (int i = 0; i < 40 && server.computeOnServer(srv -> truck[0].pouring()) > 0; i++) {
			context.waitTicks(10);
			t += 10;
		}
		float[] liftBefore = {context.computeOnClient(client -> clientTruck(client).lift())};
		boolean lowering = false;
		for (int i = 0; i < 6; i++) {
			context.waitTicks(30);
			float now = context.computeOnClient(client -> clientTruck(client).lift());
			String s = context.computeOnClient(client -> clientTruck(client).lift() + "," + hoistPlaying(client));
			log("lowering: lift, whine = " + s);
			lowering |= now < liftBefore[0] - 0.01F;
			liftBefore[0] = now;
			if (i % 2 == 0) {
				still(String.format(Locale.ROOT, "truck_2lower_%d", i));
			}
		}
		film.stop();
		check(lowering, "returning: the body comes down again");
		look(tx - 10.0, t0.getY() + 7.0, tz - 16.0, tx, t0.getY() + 1.0, tz - 8.0);
		context.waitTicks(20);
		still("truck_3pile");
		server.runOnServer(srv -> truck[0].discard());
	}

	private static boolean hoistPlaying(net.minecraft.client.Minecraft client) {
		return dev.wildcatter.tailings.client.TruckEffects.hoistPlayingForTest();
	}

	private HaulTruckEntity clientTruck(net.minecraft.client.Minecraft client) {
		var all = client.level.getEntitiesOfClass(HaulTruckEntity.class, new net.minecraft.world.phys.AABB(b.offset(80, 0, 0)).inflate(60));
		return all.isEmpty() ? null : all.get(0);
	}

	private void force(ServerLevel level, BlockPos from, BlockPos to) {
		var c0 = net.minecraft.world.level.ChunkPos.containing(from);
		var c1 = net.minecraft.world.level.ChunkPos.containing(to);
		for (int cx = c0.x(); cx <= c1.x(); cx++) {
			for (int cz = c0.z(); cz <= c1.z(); cz++) {
				level.setChunkForced(cx, cz, true);
			}
		}
	}

	private void sections() {
		try {
			context.waitFor(client -> client.levelRenderer.hasRenderedAllSections(), 400);
		} catch (RuntimeException | AssertionError ex) {
			log("sections still compiling: " + ex.getMessage());
		}
	}

	private void look(double x, double y, double z, double tx, double ty, double tz) {
		double dx = tx - x, dy = ty - y - 1.62, dz = tz - z;
		double yaw = Math.toDegrees(Math.atan2(-dx, dz));
		double pitch = -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
		server.runCommand(String.format(Locale.ROOT, "tp @p %.3f %.3f %.3f %.2f %.2f", x, y, z, yaw, pitch));
	}

	private void still(String name) {
		Path at = context.takeScreenshot(TestScreenshotOptions.of("visual_" + name).withSize(W, H).withDestinationDir(OUT).disableCounterPrefix());
		log("still " + at);
	}

	private void film(String name, int ticks, int stills, Runnable every) {
		// the last film's window is put back as this one starts: let the render target follow it first, or the recorder takes its
		// size from the last film's doubled target and drops every frame as the wrong size (crusher_2fed_side, 2026-12-10)
		context.waitTicks(5);
		Filming film = context.computeOnClient(client -> Filming.start(client, "visual_" + name));
		for (int t = 0; t < ticks; t += 5) {
			context.waitTicks(5);
			if (every != null) {
				every.run();
			}
			if (t % stills == 0) {
				still(String.format(Locale.ROOT, "%s_t%03d", name, t));
			}
		}
		film.stop();
	}

	private static boolean shot(String name) {
		String only = System.getenv("VISUAL_SHOTS");
		return only == null || only.isBlank() || java.util.Arrays.asList(only.split(",")).contains(name);
	}
}
