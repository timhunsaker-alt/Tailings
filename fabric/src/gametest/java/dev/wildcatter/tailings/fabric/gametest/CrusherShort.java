package dev.wildcatter.tailings.fabric.gametest;

import dev.wildcatter.tailings.TailingsBlocks;
import dev.wildcatter.tailings.TailingsEntities;
import dev.wildcatter.tailings.block.DumpBlockEntity;
import dev.wildcatter.tailings.block.PlantBlockEntity;
import dev.wildcatter.tailings.entity.UltraHaulTruckEntity;
import dev.wildcatter.tailings.fabric.gametest.Trailer.Cam;
import dev.wildcatter.tailings.plant.Machine;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.IntFunction;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * The crusher short's footage (TAILINGS_ONLY=crusherShort; test-only, never part of the full suite): the pit line's primary gyratory
 * as the pit line lays it (the trucks' bench, the dump pocket, the gyratory, the surge pocket, the primary apron feeder and the heavy
 * belt climbing away to the stockpile head), its motors force-run as the shorts' scenes run them, and a mannequin standing in for the
 * player at the bottom of the stack, among the conveyors, looking up at it. Filmed by the 60 fps recorder in a portrait window (540 x
 * 960 points, so the films are 1080 x 1920, the vertical short's own frame), clean view: no HUD, card, chat or cursor. Each film holds
 * still {@link #PAD} ticks at each end. CRUSHER_SHOTS=tip,belt films only those (the rest still run, unfilmed). Films to
 * {@code fabric/build/scene-videos/crusher__<NN_name>.mov}; beats logged as "[crusher] event".
 * <ul>
 * <li>{@code crusher__01_tip}: from over the pocket, an ultra truck tips 363 t into the gyratory's bowl.</li>
 * <li>{@code crusher__02_hook}: low at the bottom, behind the mannequin, looking up the stack while it crushes.</li>
 * <li>{@code crusher__03_belt}: close on the apron feeder's head, crushed rock coming off onto the heavy belt.</li>
 * <li>{@code crusher__04_ride}: along the heavy belt with the rock as it climbs away.</li>
 * <li>{@code crusher__05_crusher}: the gyratory between its dump pocket and its surge pocket.</li>
 * <li>{@code crusher__06_player}: the mannequin turns from the machine to the camera and gestures, the stack behind.</li>
 * <li>{@code crusher__07_tiplow}: the next truck tips at the top, seen from the bottom past the mannequin.</li>
 * <li>{@code crusher__08_wide}: the whole line from high up, the belt climbing to the stockpile.</li>
 * </ul>
 */
final class CrusherShort {
	private static final int W = 540, H = 960;
	private static final int PAD = 30;
	private static final String SEED = System.getenv().getOrDefault("TAILINGS_TRAILER_SEED", "tailings");

	private final ClientGameTestContext context;
	private TestServerContext server;
	private BlockPos o;
	private UltraHaulTruckEntity truck;
	private LivingEntity man;
	private PlantBlockEntity crusher, feeder, drive;
	private int ft;
	private long filmStart;
	private float lastYaw = Float.NaN;
	private final List<String> summary = new ArrayList<>();

	CrusherShort(ClientGameTestContext context) {
		this.context = context;
	}

	private static void log(String line) {
		System.out.println("[crusher] " + line);
	}

	private static void require(boolean ok, String what) {
		if (!ok) {
			throw new AssertionError("[crusher] " + what);
		}
	}

	private static boolean wanted(String id) {
		String only = System.getenv("CRUSHER_SHOTS");
		return only == null || only.isBlank() || java.util.Arrays.stream(only.split(",")).anyMatch(id::contains);
	}

	void run() {
		context.runOnClient(client -> {
			var o = client.options;
			o.applyGraphicsPreset(net.minecraft.client.GraphicsPreset.FANCY);
			o.renderDistance().set(12);
			o.particles().set(ParticleStatus.ALL);
			o.entityDistanceScaling().set(3.0);
			o.bobView().set(false);
			o.fov().set(70);
			o.gamma().set(0.8);
			o.cloudStatus().set(net.minecraft.client.CloudStatus.FANCY);
			o.chatVisibility().set(net.minecraft.world.entity.player.ChatVisiblity.HIDDEN);
			o.inactivityFpsLimit().set(net.minecraft.client.InactivityFpsLimit.MINIMIZED);
		});
		context.getInput().resizeWindow(W, H);
		context.waitTicks(10);
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> {
			s.setSeed(SEED);
			s.setGameMode(WorldCreationUiState.SelectedGameMode.CREATIVE);
		}).create()) {
			server = world.getServer();
			context.waitTicks(40);
			server.runCommand("gamerule advance_time false");
			server.runCommand("gamerule advance_weather false");
			server.runCommand("gamerule spawn_mobs false");
			server.runCommand("gamerule send_command_feedback false");
			server.runCommand("weather clear");
			server.runCommand("difficulty peaceful");
			server.runCommand("gamemode spectator @p");
			server.runCommand("time set 2500");
			server.runCommand("tp @p 0 160 0");
			hud(false);
			context.waitTicks(20);
			try {
				shots();
			} catch (RuntimeException | AssertionError ex) {
				log("FAILED: " + ex);
				ex.printStackTrace();
				throw ex;
			} finally {
				server.runCommand("tick rate 20");
				hud(true);
				log("summary:\n  " + String.join("\n  ", summary));
				log("done");
			}
		}
	}

	// ---- window, camera, films ----------------------------------------------------------------------------------------------------

	private void hud(boolean shown) {
		context.runOnClient(client -> {
			if (client.gui.hud.isHidden() == shown) {
				client.gui.hud.toggle();
			}
		});
	}

	private void hideCursor() {
		context.runOnClient(client -> org.lwjgl.sdl.SDLMouse.SDL_HideCursor());
	}

	/** Puts the camera at {@code c} on the client (and on the server for a cut), so the game draws it eased between ticks. */
	private void cam(Cam c, boolean cut) {
		double dx = c.tx() - c.x(), dy = c.ty() - c.y(), dz = c.tz() - c.z();
		float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
		float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
		if (!cut && !Float.isNaN(lastYaw)) {
			yaw = lastYaw + Mth.wrapDegrees(yaw - lastYaw);
		}
		lastYaw = yaw;
		float y = yaw;
		if (cut) {
			server.runCommand(String.format(Locale.ROOT, "tp @p %.3f %.3f %.3f %.2f %.2f", c.x(), c.y() - 1.62, c.z(), yaw, pitch));
		}
		context.runOnClient(client -> {
			var p = client.player;
			if (p == null) {
				return;
			}
			p.setDeltaMovement(Vec3.ZERO);
			p.setPos(c.x(), c.y() - 1.62, c.z());
			p.setYRot(y);
			p.setYHeadRot(y);
			p.setXRot(pitch);
			if (cut) {
				p.setOldPosAndRot();
			}
		});
	}

	private void settle(int ticks) {
		context.waitTicks(ticks);
		try {
			context.waitFor(client -> client.levelRenderer.hasRenderedAllSections(), 600);
		} catch (RuntimeException | AssertionError ex) {
			log("sections still compiling: " + ex.getMessage());
		}
		context.waitTicks(5);
	}

	private void event(String id, String what) {
		log(String.format(Locale.ROOT, "event %s %.2f s (clock %.2f s): %s", id, ft / 20.0, (System.nanoTime() - filmStart) / 1e9, what));
	}

	interface Beat {
		/** Runs on the server thread each tick of the film, with the move's tick (negative in the first pad). */
		void at(ServerLevel level, int s);
	}

	private static double ease(double t) {
		t = Math.max(0, Math.min(1, t));
		return t * t * (3 - 2 * t);
	}

	private Cam cam(double x, double y, double z, double tx, double ty, double tz) {
		return Cam.of(o, x, y, z, tx, ty, tz);
	}

	private static IntFunction<Cam> move(Cam a, Cam b, int ticks) {
		return t -> a.lerp(b, ease((double) t / ticks));
	}

	/** A steady move (no easing), for riding along with the belt. */
	private static IntFunction<Cam> glide(Cam a, Cam b, int ticks) {
		return t -> a.lerp(b, Math.max(0, Math.min(1, (double) t / ticks)));
	}

	/** A film: {@link #PAD} still, {@code move} ticks along {@code path}, {@link #PAD} still. */
	private void film(String id, int move, IntFunction<Cam> path, Beat beat) {
		boolean want = wanted(id);
		cam(path.apply(0), true);
		settle(want ? 40 : 2);
		cam(path.apply(0), true);
		context.waitTicks(5);
		hideCursor();
		Filming film = want ? context.computeOnClient(client -> Filming.start(client, id)) : null;
		filmStart = System.nanoTime();
		for (ft = 0; ft <= PAD + move + PAD; ft++) {
			int t = Math.max(0, Math.min(move, ft - PAD));
			cam(path.apply(t), false);
			int s = ft - PAD;
			if (beat != null) {
				server.runOnServer(srv -> beat.at(srv.overworld(), s));
			}
			if (ft % 10 == 0) {
				hideCursor();
			}
			if (ft % 20 == 0) {
				server.runCommand("kill @e[type=item]");
			}
			context.waitTick();
		}
		double clock = (System.nanoTime() - filmStart) / 1e9;
		if (film != null) {
			film.stop();
		}
		String line = String.format(Locale.ROOT, "%s: %.1f s by ticks, %.1f s by the clock%s; %s", id, ft / 20.0, clock, want ? "" : " (not filmed)", plant());
		log(line);
		summary.add(line);
	}

	private void ticks(int n) {
		for (int t = 0; t < n; t++) {
			if (t % 20 == 0) {
				server.runCommand("kill @e[type=item]");
			}
			context.waitTick();
		}
	}

	// ---- the plant ----------------------------------------------------------------------------------------------------------------

	private DumpBlockEntity pocket(ServerLevel level) {
		return level.getBlockEntity(o.offset(0, 18, 0)) instanceof DumpBlockEntity d ? d : null;
	}

	private String plant() {
		return server.computeOnServer(srv -> {
			DumpBlockEntity p = pocket(srv.overworld());
			return String.format(Locale.ROOT, "pocket %d blocks; gyratory %s; feeder %s; belt %s", p == null ? -1 : p.pocket(), crusher.status(), feeder.status(), drive.status());
		});
	}

	/** The primary as the pit line has it (Batch4Scenes' ore set): the trucks' bench 26 up north, the pocket, the gyratory, the surge pocket, the apron feeder, the heavy belt. */
	private void build() {
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			BlockPos s = Trailer.site(level, -400, 300, 110, 170);
			int g = s.getY();
			o = new BlockPos(s.getX() + 50, g, s.getZ() + 60);
			Trailer.pad(level, o.getX() - 50, o.getZ() - 60, o.getX() + 70, o.getZ() + 110, g, 16, 45);
			Trailer.hill(level, o.getX() - 40, o.getZ() - 60, o.getX() + 40, o.getZ() - 1, g, (x, z) -> {
				int dx = Math.max(Math.max(o.getX() - 2 - x, x - (o.getX() + 15)), 0);
				int dz = Math.max(z - (o.getZ() - 3), 0);
				int north = z - (o.getZ() - 60);
				return Math.min(26 - Math.max(dx, dz) * 2, north);
			}, true);
			Trailer.fillBox(level, o, Blocks.STONE, -2, 15, 0, 25, -40, -3);
			Trailer.fillBox(level, o, Blocks.STONE, -2, 15, 0, 21, -2, -1);
			Trailer.fillBox(level, o, Blocks.GRAVEL, -2, 15, 25, 25, -40, -3);
			feeder = Trailer.plant(level, Machine.PRIMARY_APRON_FEEDER, o.offset(5, 0, 3));
			Trailer.plant(level, Machine.SURGE_POCKET, o.offset(3, 2, 1));
			crusher = Trailer.plant(level, Machine.GYRATORY_CRUSHER, o.offset(4, 8, 2));
			Trailer.part(level, TailingsBlocks.GYRATORY_POCKET, o.offset(0, 18, 0));
			PlantBlockEntity breaker = Trailer.plant(level, Machine.ROCK_BREAKER, o.offset(12, 26, 2));
			Trailer.part(level, TailingsBlocks.TRUCK_DUMP_WALL, o.offset(1, 22, -2));
			int by = 0;
			for (int z = 15; z <= 75; z++) {
				if (z > 15 && (z - 15) % 3 == 0) {
					by++;
				}
				level.setBlock(o.offset(6, by, z), Trailer.heavyBelt(Direction.Axis.Z), Block.UPDATE_ALL);
			}
			drive = Trailer.plant(level, Machine.HEAVY_CONVEYOR_DRIVE, o.offset(7, by, 73));
			Trailer.plant(level, Machine.STOCKPILE_HEAD, o.offset(5, by - 4, 76));
			for (PlantBlockEntity part : new PlantBlockEntity[] {feeder, crusher, breaker, drive}) {
				part.forceRunning();
			}
			log("built at " + o.toShortString() + ", the belt's head " + by + " m up");
		});
		ticks(40);
	}

	/** A loaded ultra at the dump wall, backed to the pocket, tipping when told. */
	private void spawnTruck() {
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			truck = TailingsEntities.ULTRA_HAUL_TRUCK.create(level, EntitySpawnReason.COMMAND);
			require(truck != null, "an ultra truck");
			truck.setPos(o.getX() + 7.0, o.getY() + 26, o.getZ() - 3.0 - truck.spec().length() / 2);
			truck.setYRot(180);
			truck.setFuel(truck.tank());
			truck.load().add("minecraft:copper_ore", 363_000);
			truck.refreshLoad();
			level.addFreshEntity(truck);
		});
	}

	/** The player's stand-in at the bottom of the stack, east of the belt's tail, in a yellow hard hat and an orange vest. */
	private void standIn() {
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			var m = net.minecraft.world.entity.EntityTypes.MANNEQUIN.create(level, EntitySpawnReason.COMMAND);
			require(m != null, "a mannequin");
			m.snapTo(o.getX() + 9.5, o.getY(), o.getZ() + 17.5, 166f, -45f);
			m.setYHeadRot(166f);
			m.setYBodyRot(166f);
			ItemStack hat = new ItemStack(Items.LEATHER_HELMET);
			hat.set(net.minecraft.core.component.DataComponents.DYED_COLOR, new net.minecraft.world.item.component.DyedItemColor(0xF2C21B));
			ItemStack vest = new ItemStack(Items.LEATHER_CHESTPLATE);
			vest.set(net.minecraft.core.component.DataComponents.DYED_COLOR, new net.minecraft.world.item.component.DyedItemColor(0xF26A10));
			m.setItemSlot(EquipmentSlot.HEAD, hat);
			m.setItemSlot(EquipmentSlot.CHEST, vest);
			level.addFreshEntity(m);
			man = m;
		});
	}

	/** Turns the stand-in's head (and body with it) toward yaw and pitch. */
	private void look(float yaw, float pitch) {
		man.setYRot(yaw);
		man.setYHeadRot(yaw);
		man.setYBodyRot(yaw);
		man.setXRot(pitch);
	}

	private void wave() {
		man.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
	}

	// ---- the shots --------------------------------------------------------------------------------------------------------------

	private void shots() {
		build();
		standIn();
		spawnTruck();
		ticks(40);
		// 1: from over the pocket, the ultra tips 363 t into the bowl
		film("crusher__01_tip", 300, move(cam(13, 33, 12, 7, 24, -2), cam(11, 31, 10, 7, 24, -1), 300), (level, s) -> {
			if (s == 20) {
				truck.testDrive(new Input(false, false, false, false, true, false, false));
				event("crusher__01_tip", "the truck tips");
			} else if (s == 30) {
				truck.testDrive(Input.EMPTY);
			}
			if (s % 40 == 0) {
				DumpBlockEntity p = pocket(level);
				event("crusher__01_tip", "truck " + truck.load().total() / 1000 + " t, pocket " + (p == null ? -1 : p.pocket()) + " blocks, gyratory " + crusher.status());
			}
		});
		server.runOnServer(srv -> {
			truck.discard();   // back to the pit
		});
		// the crushed rock reaches the belt and climbs it
		ticks(500);
		log("before the bottom shots: " + plant());
		server.runOnServer(srv -> {
			require(crusher.status().startsWith("crushing"), "the gyratory should be crushing: " + crusher.status());
		});
		// 2: low at the bottom, behind the stand-in, looking up the stack
		film("crusher__02_hook", 240, move(cam(12.0, 0.7, 22.5, 6.5, 13, 4), cam(11.2, 1.0, 20.6, 6.5, 15, 4), 240), null);
		// 3: close on the apron feeder's head: crushed rock off onto the heavy belt
		film("crusher__03_belt", 200, move(cam(8.9, 2.5, 18.8, 6.0, 0.6, 14.2), cam(8.3, 2.1, 17.6, 6.0, 0.6, 14.4), 200), null);
		// 4: along the belt with the rock, climbing away
		film("crusher__04_ride", 200, glide(cam(7.9, 2.4, 16.5, 6.0, 1.4, 24), cam(7.9, 2.4 + 20 / 3.0, 36.5, 6.0, 1.4 + 20 / 3.0, 44), 200), null);
		// 5: the gyratory between its dump pocket and its surge pocket
		film("crusher__05_crusher", 200, move(cam(13.5, 8.5, 15.0, 6.5, 12.5, 4.5), cam(12.0, 9.5, 12.8, 6.5, 12.5, 4.5), 200), null);
		// 6: the stand-in turns from the machine to the camera and gestures, the stack behind
		film("crusher__06_player", 260, move(cam(11.2, 1.6, 22.8, 9.0, 3.6, 15.0), cam(10.8, 1.65, 21.6, 9.0, 3.7, 15.0), 260), (level, s) -> {
			if (s == 20) {
				look(-17f, -5f);
				event("crusher__06_player", "turns to the camera");
			}
			if (s >= 30 && s % 14 == 0) {
				wave();
			}
			if (s == 200) {
				look(166f, -45f);
				event("crusher__06_player", "looks back up at the machine");
			}
		});
		server.runOnServer(srv -> {
			look(166f, -50f);
		});
		// the pocket crushed out (fast), then the next truck
		server.runCommand("tick rate 100");
		int waited = 0;
		for (; waited < 14000; waited += 20) {
			ticks(20);
			boolean empty = server.computeOnServer(srv -> {
				DumpBlockEntity p = pocket(srv.overworld());
				return p != null && p.pocket() == 0;
			});
			if (empty) {
				break;
			}
		}
		server.runCommand("tick rate 20");
		log("pocket crushed out after " + waited + " more ticks: " + plant());
		ticks(100);
		spawnTruck();
		ticks(40);
		// 7: from the bottom, past the stand-in: the next truck tips at the top
		film("crusher__07_tiplow", 300, move(cam(11.4, 0.9, 21.8, 7, 19, -4), cam(11.0, 1.0, 20.8, 7, 21, -4), 300), (level, s) -> {
			if (s == 30) {
				truck.testDrive(new Input(false, false, false, false, true, false, false));
				event("crusher__07_tiplow", "the truck tips");
			} else if (s == 40) {
				truck.testDrive(Input.EMPTY);
			}
		});
		ticks(200);
		// 8: the whole line from high up, the belt climbing to the stockpile
		film("crusher__08_wide", 300, move(cam(34, 34, 66, 6, 10, 22), cam(29, 30, 58, 6, 10, 22), 300), null);
	}
}
