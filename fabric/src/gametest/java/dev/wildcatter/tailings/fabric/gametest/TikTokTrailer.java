package dev.wildcatter.tailings.fabric.gametest;

import dev.wildcatter.fluid.Product;
import dev.wildcatter.fluid.SlurryAssay;
import dev.wildcatter.tailings.TailingsBlocks;
import dev.wildcatter.tailings.TailingsEntities;
import dev.wildcatter.tailings.TailingsItems;
import dev.wildcatter.tailings.block.DraglineBlockEntity;
import dev.wildcatter.tailings.block.DrillBlockEntity;
import dev.wildcatter.tailings.block.DumpBlockEntity;
import dev.wildcatter.tailings.block.MuckBlockEntity;
import dev.wildcatter.tailings.block.PitSwitchHouseBlockEntity;
import dev.wildcatter.tailings.block.PlantBlockEntity;
import dev.wildcatter.tailings.block.RopeShovelBlockEntity;
import dev.wildcatter.tailings.block.TbmCore;
import dev.wildcatter.tailings.entity.DraglineEntity;
import dev.wildcatter.tailings.entity.MineVehicleEntity;
import dev.wildcatter.tailings.entity.RopeShovelEntity;
import dev.wildcatter.tailings.entity.TbmEntity;
import dev.wildcatter.tailings.entity.UltraHaulTruckEntity;
import dev.wildcatter.tailings.fabric.gametest.Trailer.Cam;
import dev.wildcatter.tailings.item.TrailingCableItem;
import dev.wildcatter.tailings.pit.Dragline;
import dev.wildcatter.tailings.pit.DraglineLayout;
import dev.wildcatter.tailings.pit.RopeShovelLayout;
import dev.wildcatter.tailings.plant.Machine;
import dev.wildcatter.tailings.rock.Mineral;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The TikTok trailer's films (TAILINGS_ONLY=tiktok; test-only, never part of the full suite): the mod's big machines staged on the
 * seed's own ground at golden hour, shaded, in a portrait window (540 x 960 points: 1080 x 1920 films at 60 fps). Every machine is
 * built with the mod's own parts and layouts, as the trailer, pit_big, dragline and crusher scenes build them, and runs for real: the
 * TBM bores (its advance sped up off camera), the rope shovel digs and loads an ultra truck, the dragline strips and casts, an ultra
 * tips into the gyratory and the flotation row floats. No HUD, chat, card or cursor. TAILINGS_TIKTOK_SHOTS=2,5 films only those (a
 * set none of whose shots is wanted is not built). Films to {@code fabric/build/scene-videos/tiktok_NN_<name>.mov}; each sound-worthy
 * beat is logged as "[tiktok] shot N event ... at film tick T".
 * <ul>
 * <li>01 tbm_breakthrough: the cold open. The TBM's cutterhead breaks out of a ridge's cliff at sunrise, the camera already pulling back.</li>
 * <li>02 tbm_face: the ridge cut open on its sunlit side: the wheel cutting the face, the machine and the lined drive behind.</li>
 * <li>03 shovel_bite: low on the pit floor, the rope shovel's dipper biting up through the muck at sunset.</li>
 * <li>04 shovel_dump: from under the ultra's flank, the dipper swinging over and dumping, against the sunset.</li>
 * <li>05 dragline_cast: across the pit, the walking dragline swinging its 75 m boom and casting.</li>
 * <li>06 dragline_scale: from its feet, craning up the dragline's house and boom.</li>
 * <li>07 crusher_tip: from the ground, the whole primary stack, an ultra tipping 363 t into the gyratory.</li>
 * <li>08 crusher_belt: low by the heavy belt, the crushed rock coming off the apron feeder, the stack behind.</li>
 * <li>09 flotation_froth: along the flotation row's tank cells, frothing, toward the setting sun.</li>
 * <li>10 pit_dusk: high over the pit at dusk, the shovel and the dragline still working.</li>
 * </ul>
 */
final class TikTokTrailer {
	private static final int W = 540, H = 960;
	/** Ticks the camera holds still at the end of each film, for the editor's out point. */
	private static final int TAIL = 20;
	private static final String SEED = System.getenv().getOrDefault("TAILINGS_TRAILER_SEED", "tailings");
	/** The ridge's length from the portal to its north cliff, where the TBM breaks out. */
	private static final int RIDGE = 46;

	private final ClientGameTestContext context;
	private TestServerContext server;
	private float lastYaw = Float.NaN;
	private int ft;
	private int shot;
	private final List<String> summary = new ArrayList<>();
	/** Run once just before a film's trigger is first checked (the TBM's set unfreezes the world there). */
	private Runnable beforeTrigger;

	// the TBM's set
	private BlockPos c;
	private volatile boolean section;
	private volatile int lastRemaining = -1;
	// the pit's set
	private BlockPos b;
	private UUID shovelId, draglineId, pitTruckId;
	private PitSwitchHouseBlockEntity dHouse, sHouse;
	private DraglineBlockEntity tub;
	private RopeShovelBlockEntity crawlers;
	private boolean wasDigging, wasSwinging;
	private long lastTruckKg = -1;
	private Dragline.Phase lastPhase;
	// the plant's set
	private BlockPos o;
	private UltraHaulTruckEntity plantTruck;
	private PlantBlockEntity source, gyratory, feeder, beltDrive;
	private PlantBlockEntity[] cells;
	private int lastPocket = -1;

	TikTokTrailer(ClientGameTestContext context) {
		this.context = context;
	}

	private static void log(String line) {
		System.out.println("[tiktok] " + line);
	}

	private static boolean wanted(int n) {
		String only = System.getenv("TAILINGS_TIKTOK_SHOTS");
		return only == null || only.isBlank() || java.util.Arrays.asList(only.split(",")).contains(Integer.toString(n));
	}

	private static boolean anyWanted(int... ns) {
		for (int n : ns) {
			if (wanted(n)) {
				return true;
			}
		}
		return false;
	}

	void run() {
		context.runOnClient(client -> {
			var op = client.options;
			op.applyGraphicsPreset(net.minecraft.client.GraphicsPreset.FANCY);
			op.renderDistance().set(16);
			op.particles().set(ParticleStatus.ALL);
			op.entityDistanceScaling().set(3.0);
			op.bobView().set(false);
			op.fov().set(75);
			op.gamma().set(1.0);
			op.cloudStatus().set(net.minecraft.client.CloudStatus.FANCY);
			op.menuBackgroundBlurriness().set(0);
			op.chatVisibility().set(net.minecraft.world.entity.player.ChatVisiblity.HIDDEN);
			// a client with no input for ten minutes drops to 10 fps (FramerateLimitTracker LONG_AFK): throttle only when minimized
			op.inactivityFpsLimit().set(net.minecraft.client.InactivityFpsLimit.MINIMIZED);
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
			server.runCommand("tp @p 0 160 0");
			hud(false);
			context.waitTicks(20);
			List<String> failed = new ArrayList<>();
			Runnable[] sets = {this::tbmSet, this::pitSet, this::plantSet};
			String[] names = {"tbm", "pit", "plant"};
			for (int i = 0; i < sets.length; i++) {
				try {
					sets[i].run();
				} catch (RuntimeException | AssertionError ex) {
					log("set " + names[i] + " FAILED: " + ex);
					ex.printStackTrace();
					failed.add(names[i]);
					server.runCommand("tick unfreeze");
				}
			}
			hud(true);
			log("summary:\n  " + String.join("\n  ", summary));
			log("done; failed sets " + failed);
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

	/** Puts the camera at {@code c} on the client (and on the server for a cut), so the recorder blends it between ticks. */
	private void cam(Cam at, boolean cut) {
		double dx = at.tx() - at.x(), dy = at.ty() - at.y(), dz = at.tz() - at.z();
		float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
		float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
		if (!cut && !Float.isNaN(lastYaw)) {
			yaw = lastYaw + Mth.wrapDegrees(yaw - lastYaw);
		}
		lastYaw = yaw;
		float y = yaw;
		if (cut) {
			server.runCommand(String.format(Locale.ROOT, "tp @p %.3f %.3f %.3f %.2f %.2f", at.x(), at.y() - 1.62, at.z(), yaw, pitch));
		}
		context.runOnClient(client -> {
			var p = client.player;
			if (p == null) {
				return;
			}
			p.setDeltaMovement(Vec3.ZERO);
			p.setPos(at.x(), at.y() - 1.62, at.z());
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

	/** A beat for the editor's sound: logged with the film's tick. */
	private void event(String what) {
		log(String.format(Locale.ROOT, "shot %d event %s at film tick %d (%.2f s)", shot, what, ft, ft / 20.0));
	}

	interface Beat {
		/** On the server thread, each tick of the film, with the film's tick. */
		void at(ServerLevel level, int t);
	}

	private static double ease(double t) {
		t = Math.max(0, Math.min(1, t));
		return t * t * (3 - 2 * t);
	}

	/** Eased out only: moving from the first frame, settling at the end (the cold open's move). */
	private static double easeOut(double t) {
		t = Math.max(0, Math.min(1, t));
		return 1 - (1 - t) * (1 - t);
	}

	private static IntFunction<Cam> move(Cam a, Cam e, int ticks) {
		return t -> a.lerp(e, ease((double) t / ticks));
	}

	private static IntFunction<Cam> moveOut(Cam a, Cam e, int ticks) {
		return t -> a.lerp(e, easeOut((double) t / ticks));
	}

	/** Round a centre at a radius and height, from an angle (degrees, 0 = south of it), turning {@code turn} degrees over the move. */
	private static IntFunction<Cam> orbit(BlockPos base, double cx, double cy, double cz, double r, double h, double from, double turn, int ticks) {
		return t -> {
			double a = Math.toRadians(from + turn * ease((double) t / ticks));
			return Cam.of(base, cx + Math.sin(a) * r, cy + h, cz + Math.cos(a) * r, cx, cy, cz);
		};
	}

	private void killStrays() {
		server.runCommand("kill @e[type=minecraft:item]");
		for (String mob : new String[] {"cow", "pig", "sheep", "chicken", "horse", "donkey", "rabbit", "llama", "goat", "fox", "wolf", "cat", "frog", "bee", "armadillo", "turtle", "parrot", "camel", "sniffer"}) {
			server.runCommand("kill @e[type=minecraft:" + mob + "]");
		}
	}

	/**
	 * A film: the camera put at the path's start and the chunks settled; then (if {@code trigger}) held there until the trigger holds
	 * and {@code lead} ticks more; then filmed along the path for {@code move} ticks, held {@link #TAIL} ticks.
	 */
	private void film(int n, String name, int move, IntFunction<Cam> path, Beat beat, Predicate<ServerLevel> trigger, int lead) {
		shot = n;
		killStrays();
		cam(path.apply(0), true);
		settle(40);
		cam(path.apply(0), true);
		context.waitTicks(5);
		hideCursor();
		if (trigger != null) {
			if (beforeTrigger != null) {
				beforeTrigger.run();
				beforeTrigger = null;
			}
			boolean met = false;
			for (int w = 0; w < 1600 && !met; w++) {
				context.waitTick();
				met = server.computeOnServer(srv -> trigger.test(srv.overworld()));
				if (w % 20 == 0) {
					server.runCommand("kill @e[type=minecraft:item]");
				}
			}
			log("shot " + n + " trigger " + (met ? "met" : "NOT met in 1600 ticks"));
			context.waitTicks(lead);
		}
		String id = String.format(Locale.ROOT, "tiktok_%02d_%s", n, name);
		Filming film = context.computeOnClient(client -> Filming.start(client, id));
		long start = System.nanoTime();
		for (ft = 0; ft <= move + TAIL; ft++) {
			cam(path.apply(Math.min(move, ft)), false);
			int t = ft;
			if (beat != null) {
				server.runOnServer(srv -> beat.at(srv.overworld(), t));
			}
			if (ft % 10 == 0) {
				hideCursor();
			}
			if (ft % 20 == 0) {
				server.runCommand("kill @e[type=minecraft:item]");
			}
			context.waitTick();
		}
		if (film != null) {
			film.stop();
		}
		String line = String.format(Locale.ROOT, "%s: %.2f s of film, %.1f s by the clock", id, (move + TAIL + 1) / 20.0, (System.nanoTime() - start) / 1e9);
		log(line);
		summary.add(line);
	}

	private void ticks(int n, Runnable each) {
		for (int t = 0; t < n; t++) {
			if (t % 20 == 0) {
				server.runCommand("kill @e[type=minecraft:item]");
				if (each != null) {
					each.run();
				}
			}
			context.waitTick();
		}
	}

	private void time(int t) {
		server.runCommand("time set " + t);
	}

	// ---- the TBM ------------------------------------------------------------------------------------------------------------------

	private TbmEntity machine(ServerLevel level) {
		List<TbmEntity> all = level.getEntitiesOfClass(TbmEntity.class, new AABB(c).inflate(160));
		return all.isEmpty() ? null : all.get(0);
	}

	private double driven(ServerLevel level) {
		return c.getZ() - Trailer.tbmFront(level, c);
	}

	/** Rock left on the bore's axis between the face and the ridge's north cliff. */
	private int remaining(ServerLevel level) {
		int fz = (int) Math.floor(Trailer.tbmFront(level, c));
		int n = 0;
		for (int z = fz - 1; z >= c.getZ() - RIDGE; z--) {
			if (!level.getBlockState(new BlockPos(c.getX() + 3, c.getY() + 4, z)).isAir()) {
				n++;
			}
		}
		return n;
	}

	private void testTicks(int ticks) {
		server.runOnServer(srv -> {
			TbmEntity m = machine(srv.overworld());
			if (m != null) {
				m.core().setTestTicks(ticks);
			}
		});
	}

	/** Lining, rail and gravel put in by the scene, its muck taken off as it comes (the muck train's work, off camera). */
	private void keepTbm(ServerLevel level) {
		Trailer.feedTbm(level, c);
		TbmEntity m = machine(level);
		if (m != null) {
			m.setItem(TbmCore.SLOT_COBBLE, new ItemStack(net.minecraft.world.item.Items.COBBLESTONE, 64));
			for (int i = TbmCore.INPUTS; i < TbmCore.SLOTS; i++) {
				m.setItem(i, ItemStack.EMPTY);
			}
		}
		for (MineVehicleEntity v : level.getEntitiesOfClass(MineVehicleEntity.class, new AABB(c).inflate(160))) {
			v.load().clear();
		}
		if (section) {
			cutSection(level);
		}
	}

	/** Off camera: the advance at {@code ticksPerMetre} until {@code done} holds (checked each tick), its muck taken off. */
	private boolean drive(int ticksPerMetre, int most, Predicate<ServerLevel> done) {
		testTicks(ticksPerMetre);
		for (int t = 0; t < most; t++) {
			if (t % 20 == 0) {
				server.runOnServer(srv -> keepTbm(srv.overworld()));
			}
			if (server.computeOnServer(srv -> done.test(srv.overworld()))) {
				return true;
			}
			context.waitTick();
		}
		return false;
	}

	/** The ridge east of the bore taken away from a little ahead of the face back to the portal, so the machine shows from its sunny side. */
	private void openSection(ServerLevel level) {
		int fz = (int) Math.floor(Trailer.tbmFront(level, c)) - c.getZ();
		for (int x = 8; x <= 26; x++) {
			for (int z = fz - 9; z <= 0; z++) {
				for (int y = 0; y <= 26; y++) {
					BlockPos at = c.offset(x, y, z);
					if (!level.getBlockState(at).isAir()) {
						level.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
					}
				}
				level.setBlock(c.offset(x, -1, z), (Math.floorMod(x * 7 + z * 13, 5) < 2 ? Blocks.GRAVEL : Blocks.STONE).defaultBlockState(), Block.UPDATE_CLIENTS);
			}
		}
		section = true;
		cutSection(level);
	}

	/** The bore's east wall along the machine, and the east half of the face three metres ahead, cut away (as Hi05Scenes' section). */
	private void cutSection(ServerLevel level) {
		int fz = (int) Math.floor(Trailer.tbmFront(level, c)) - c.getZ();
		for (int z = fz - 3; z <= Math.min(0, fz + 40); z++) {
			for (int x = z < fz ? (z >= fz - 2 ? 1 : 4) : 7; x < 8; x++) {
				for (int y = z < fz ? 0 : -1; y <= 9; y++) {
					BlockPos at = c.offset(x, y, z);
					BlockState s = level.getBlockState(at);
					if (!s.isAir() && !s.is(TailingsBlocks.MINE_RAIL) && !(z >= fz && x < 7)) {
						level.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
					}
				}
			}
			if (z >= fz) {
				for (int y = 0; y <= 4; y++) {
					BlockPos at = c.offset(6, y, z);
					BlockState s = level.getBlockState(at);
					if (s.is(TailingsBlocks.LINING) && s.getValue(dev.wildcatter.tailings.block.LiningBlock.FOOT)) {
						level.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
					}
				}
			}
		}
	}

	private Beat tbmBeat() {
		int[] advances = {-1};
		return (level, t) -> {
			if (t % 20 == 0) {
				keepTbm(level);
			}
			TbmEntity m = machine(level);
			int r = remaining(level);
			if (lastRemaining > 0 && r == 0) {
				event("breakthrough (the last rock off the cliff)");
			}
			lastRemaining = r;
			int d = (int) Math.floor(driven(level));
			if (advances[0] >= 0 && d != advances[0]) {
				event("advance to " + d + " m (cut, ring set)");
			}
			advances[0] = d;
			if (t % 40 == 0 && m != null) {
				log("tbm: " + m.core().readout());
			}
		};
	}

	private void tbmSet() {
		if (!anyWanted(1, 2)) {
			return;
		}
		server.runCommand("tailings rule ventilation_interlock false");
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			BlockPos s = Trailer.site(level, 400, -200, 90, 130);
			int g = s.getY();
			c = new BlockPos(s.getX() + 40, g, s.getZ() + 90);
			Trailer.pad(level, c.getX() - 44, c.getZ() - RIDGE - 40, c.getX() + 50, c.getZ() + 45, g, 14, 40);
			// a ridge from the portal north to a sheer cliff, its sides falling away west and east
			int west = c.getX() - 34, east = c.getX() + 26;
			Trailer.hill(level, west, c.getZ() - RIDGE, east, c.getZ() - 1, g, (x, z) -> {
				int fromSouth = c.getZ() - 1 - z;
				int side = Math.min(x - west, east - x);
				return Math.min(17, Math.min(6 + fromSouth * 3, 4 + side));
			});
			// the cliff's foot and the apron north of it: bare rock and gravel
			for (int x = west; x <= east; x++) {
				for (int z = c.getZ() - RIDGE - 30; z < c.getZ() - RIDGE; z++) {
					level.setBlock(new BlockPos(x, g - 1, z), (Math.floorMod(x * 31 + z * 17, 4) == 0 ? Blocks.GRAVEL : Math.floorMod(x * 7 + z * 5, 6) == 0 ? Blocks.COARSE_DIRT : Blocks.GRASS_BLOCK).defaultBlockState(), Block.UPDATE_CLIENTS);
				}
			}
			BlockPos beam = Trailer.tbm(level, c, 10);
			DrillBlockEntity cab = (DrillBlockEntity) level.getBlockEntity(beam);
			cab.program().setFlatLength(RIDGE + 30);
			log("tbm set at " + c.toShortString() + ", cliff at z " + (c.getZ() - RIDGE));
		});
		time(23600);
		cam(Cam.of(c, 20, 10, 20, 3, 3, -4), true);
		settle(60);
		server.runOnServer(srv -> ((DrillBlockEntity) srv.overworld().getBlockEntity(c.offset(3, 3, 3))).press(10, null));
		ticks(60, null);
		require(server.computeOnServer(srv -> machine(srv.overworld()) != null), "the TBM should lift into one machine and run");
		boolean in = drive(10, 4000, level -> driven(level) >= 22);
		log("tbm in 22 m: " + in + "; " + server.computeOnServer(srv -> machine(srv.overworld()).core().readout()));
		// 02: the face, cut open on the sunny side
		if (wanted(2)) {
			testTicks(40);
			server.runOnServer(srv -> openSection(srv.overworld()));
			ticks(60, () -> server.runOnServer(srv -> keepTbm(srv.overworld())));
			double f = server.computeOnServer(srv -> Trailer.tbmFront(srv.overworld(), c)) - c.getZ();
			// from the cut's floor ahead of the wheel and east, a slow dolly round to alongside, the look panning from the wheel back down
			// the machine and its lined drive
			film(2, "tbm_face", 200, move(Cam.of(c, 13, 6, f - 8, 3.5, 4, f), Cam.of(c, 16, 7.5, f + 4, 3.5, 4, f + 6), 200), tbmBeat(), null, 0);
			section = false;
		}
		// 01: on to the cliff fast, then the last metres at a metre a second, filmed from in front of the cliff
		boolean near = drive(10, 6000, level -> remaining(level) <= 3);
		log("tbm near the cliff: " + near + ", " + server.computeOnServer(srv -> remaining(srv.overworld())) + " m of rock left");
		server.runCommand("tick freeze");
		time(100);   // the sun just up: more light on the cliff than the face's film had
		testTicks(20);
		int cliff = -RIDGE;
		IntFunction<Cam> pull = moveOut(Cam.of(c, 6.0, 3.2, cliff - 13, 4.0, 4.4, cliff), Cam.of(c, 8.0, 4.6, cliff - 24, 4.0, 4.4, cliff + 2), 220);
		cam(pull.apply(0), true);
		settle(60);
		lastRemaining = -1;
		beforeTrigger = () -> server.runCommand("tick unfreeze");
		if (wanted(1)) {
			// the film starts 8 ticks after a cut leaves one metre: the next cut, 20 ticks after the last, breaks out at about film tick 12
			film(1, "tbm_breakthrough", 220, pull, tbmBeat(), level -> {
				keepTbm(level);
				return remaining(level) == 1;
			}, 8);
		}
		server.runCommand("tick unfreeze");
		beforeTrigger = null;
		testTicks(1_000_000);   // parked once it has broken out
	}

	// ---- the open pit -------------------------------------------------------------------------------------------------------------

	private Beat pitBeat() {
		return (level, t) -> {
			if (level.getEntity(shovelId) instanceof RopeShovelEntity e) {
				boolean dig = e.digging();
				if (dig && !wasDigging) {
					event("shovel dipper bites the face (dig starts)");
				}
				wasDigging = dig;
				boolean swing = e.cycle() > 1.0F;
				if (swing && !wasSwinging) {
					event("shovel swings to the truck");
				}
				wasSwinging = swing;
			}
			if (level.getEntity(pitTruckId) instanceof UltraHaulTruckEntity tr) {
				long kg = tr.load().total();
				if (lastTruckKg >= 0 && kg > lastTruckKg) {
					event(String.format(Locale.ROOT, "shovel dumps into the ultra (%,d t in it)", kg / 1000));
				}
				lastTruckKg = kg;
			}
			if (level.getEntity(draglineId) instanceof DraglineEntity d) {
				Dragline.Phase p = d.phase();
				if (p != lastPhase && lastPhase != null) {
					event("dragline " + p);
				}
				lastPhase = p;
			}
			if (t % 40 == 0) {
				log("pit: shovel " + (level.getEntity(shovelId) instanceof RopeShovelEntity e ? e.passes() + " passes; " + e.status() : "gone")
						+ "; dragline " + (level.getEntity(draglineId) instanceof DraglineEntity d ? d.mode() + "; " + d.status() : "gone"));
			}
		};
	}

	/** Off camera: the ultra emptied once it is nearly full (as if it had gone to the crusher and come back), so the shovel keeps loading it. */
	private void emptyTruck() {
		server.runOnServer(srv -> {
			if (srv.overworld().getEntity(pitTruckId) instanceof UltraHaulTruckEntity tr && tr.load().room() < 200_000) {
				tr.load().clear();
				tr.refreshLoad();
				lastTruckKg = -1;
				log("pit: the ultra emptied off camera");
			}
		});
	}

	/** True once the shovel starts a swing to the truck, after being seen not swinging (so the film starts at the swing's start). */
	private Predicate<ServerLevel> freshSwing() {
		boolean[] seenDig = {false};
		return level -> {
			if (!(level.getEntity(shovelId) instanceof RopeShovelEntity e)) {
				return false;
			}
			if (e.cycle() <= 1.0F) {
				seenDig[0] = true;
				return false;
			}
			return seenDig[0];
		};
	}

	/** True as the shovel starts a dig, after being seen not digging. */
	private Predicate<ServerLevel> freshDig() {
		boolean[] seenIdle = {false};
		return level -> {
			boolean dig = shovelDigging(level);
			if (!dig) {
				seenIdle[0] = true;
			}
			return dig && seenIdle[0];
		};
	}

	private boolean shovelDigging(ServerLevel level) {
		return level.getEntity(shovelId) instanceof RopeShovelEntity e && e.digging();
	}

	private void pitSet() {
		if (!anyWanted(3, 4, 5, 6, 10)) {
			return;
		}
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			BlockPos s = Trailer.site(level, 300, 400, 170, 160);
			int g = s.getY();
			b = new BlockPos(s.getX() + 20, g, s.getZ() + 90);
			Trailer.pad(level, b.getX() - 30, b.getZ() - 95, b.getX() + 150, b.getZ() + 50, g, 18, 45);
			// the pit, as the trailer's: benches 5 deep and 6 wide, x 52..136, z -64..34, its floor 20 down
			int px0 = 52, px1 = 136, pz0 = -64, pz1 = 34;
			for (int x = px0; x <= px1; x++) {
				for (int z = pz0; z <= pz1; z++) {
					int in = Math.min(Math.min(x - px0, px1 - x), Math.min(z - pz0, pz1 - z));
					int depth = Math.min(4, in / 6 + 1) * 5;
					for (int yy = -depth; yy < 0; yy++) {
						level.setBlock(b.offset(x, yy, z), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
					}
					level.setBlock(b.offset(x, -depth - 1, z), ((x * 7 + z * 13) % 5 == 0 ? Blocks.GRAVEL : Blocks.STONE).defaultBlockState(), Block.UPDATE_CLIENTS);
					for (int yy = -depth - 6; yy < -depth - 1; yy++) {
						level.setBlock(b.offset(x, yy, z), Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
					}
				}
			}
			// the dragline's strip on the west rim, as its scene lays it: grass and dirt over a bauxite seam
			Block bauxite = BuiltInRegistries.BLOCK.getValue(Identifier.parse("wildcatter:bauxite_ore"));
			for (int x = -20; x <= 51; x++) {
				for (int z = -85; z <= 45; z++) {
					boolean strip = x >= 40 && x <= 49 && z >= -52 && z <= 17;
					boolean dug = strip && z >= -46 && z <= 5;
					for (int yy = -10; yy <= -1; yy++) {
						BlockState st;
						if (strip && yy >= -3) {
							st = dug ? Blocks.AIR.defaultBlockState() : (yy == -1 ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState();
						} else if (yy == -5 || yy == -4) {
							st = bauxite.defaultBlockState();
						} else {
							st = (yy == -1 ? Blocks.GRASS_BLOCK : yy >= -3 ? Blocks.DIRT : Blocks.STONE).defaultBlockState();
						}
						level.setBlock(b.offset(x, yy, z), st, Block.UPDATE_CLIENTS);
					}
				}
			}
			BlockPos dl = b.offset(20, 0, 10);
			for (DraglineLayout.Part p : DraglineLayout.Part.values()) {
				int[] off = p.offset();
				Trailer.part(level, TailingsBlocks.plantBlock(p.machine()), dl.offset(off[0], off[1], off[2]));
			}
			Trailer.part(level, TailingsBlocks.PIT_SWITCH_HOUSE, b.offset(2, 0, 40));
			dHouse = (PitSwitchHouseBlockEntity) level.getBlockEntity(b.offset(2, 0, 40));
			dHouse.forceSupply(true);
			ItemStack reel = new ItemStack(TailingsItems.TRAILING_CABLE);
			TrailingCableItem.pickUp(reel, dHouse);
			long[] from = TrailingCableItem.from(reel);
			tub = (DraglineBlockEntity) level.getBlockEntity(dl);
			log("dragline cable " + tub.couple(level, BlockPos.of(from[0]), (int) from[1]));
			tub.job().set(0, 10);   // a 10 m strip, 70 m long, to the seam 3 m down
			tub.job().set(1, 70);
			tub.job().set(2, 3);
			// the rope shovel on the pit floor, its own switch house, the ultra on its right
			BlockPos sh = b.offset(80, -20, -30);
			for (RopeShovelLayout.Part p : RopeShovelLayout.Part.values()) {
				int[] off = p.offset();
				Trailer.part(level, TailingsBlocks.plantBlock(p.machine()), sh.offset(off[0], off[1], off[2]));
			}
			Trailer.part(level, TailingsBlocks.PIT_SWITCH_HOUSE, b.offset(118, -20, 10));
			sHouse = (PitSwitchHouseBlockEntity) level.getBlockEntity(b.offset(118, -20, 10));
			sHouse.forceSupply(true);
			ItemStack reel2 = new ItemStack(TailingsItems.TRAILING_CABLE);
			TrailingCableItem.pickUp(reel2, sHouse);
			long[] from2 = TrailingCableItem.from(reel2);
			crawlers = (RopeShovelBlockEntity) level.getBlockEntity(sh);
			log("shovel cable " + crawlers.couple(level, BlockPos.of(from2[0]), (int) from2[1]));
			var truck = TailingsEntities.ULTRA_HAUL_TRUCK.create(level, EntitySpawnReason.COMMAND);
			truck.setPos(sh.getX() + 30.0, sh.getY(), sh.getZ() + 6.0);
			truck.setYRot(180);
			truck.setFuel(truck.tank());
			level.addFreshEntity(truck);
			pitTruckId = truck.getUUID();
		});
		time(12200);
		cam(Cam.of(b, 120, 30, 60, 70, -10, -10), true);
		settle(80);
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			log("dragline outlet " + dHouse.close(0) + "; shovel outlet " + sHouse.close(0));
			draglineId = tub.machine();
			log("dragline: " + tub.run(level));
			if (level.getEntity(draglineId) instanceof DraglineEntity e) {
				e.fastCycles(3);
			}
			shovelId = crawlers.machine();
			log("shovel: " + crawlers.run(level));
			// the face where its dipper reaches the floor, 16.5 m ahead of its centre (as pit_big lays it since 0448210d), 12 wide and 6 deep
			BlockPos s = crawlers.getBlockPos();
			for (int x = 1; x <= 12; x++) {
				for (int z = -16; z <= -11; z++) {
					for (int yy = 0; yy <= 12; yy++) {
						BlockPos p = s.offset(x, yy, z);
						if (!level.getBlockState(p).isAir()) {
							continue;
						}
						level.setBlock(p, TailingsBlocks.MUCK.defaultBlockState(), Block.UPDATE_ALL);
						((MuckBlockEntity) level.getBlockEntity(p)).set(Map.of((x + z + yy) % 3 == 0 ? "minecraft:copper_ore" : "minecraft:cobblestone", 3));
					}
				}
			}
			if (level.getEntity(shovelId) instanceof RopeShovelEntity e) {
				e.fastPasses(3);
				e.setAutoHere();
			}
		});
		ticks(300, null);
		double sx = RopeShovelLayout.CENTRE_X, sz = RopeShovelLayout.CENTRE_Z;
		BlockPos sc = b.offset(80, -20, -30);   // the crawlers' main cell; its centre at (sx, sz) from it
		// 03: low on the pit floor south-west of the face, pushing in as the dipper bites up through the muck
		if (wanted(3)) {
			film(3, "shovel_bite", 130, moveOut(Cam.of(sc, sx - 16, 5, sz - 12, sx + 1, 8, sz - 17), Cam.of(sc, sx - 14, 7, sz - 16, sx + 1, 9, sz - 17), 130),
					pitBeat(), freshDig(), 0);
			emptyTruck();
		}
		// 04: from under the ultra's tail, looking up as the dipper swings over and dumps, the sunset behind it
		if (wanted(4)) {
			film(4, "shovel_dump", 170, move(Cam.of(sc, sx + 28, 2.5, sz + 26, sx + 18, 10, sz - 2), Cam.of(sc, sx + 26, 3.5, sz + 21, sx + 18, 11, sz - 2), 170),
					pitBeat(), freshSwing(), 0);
			emptyTruck();
		}
		// 05: across the pit from the south-east, the dragline swinging its boom out and casting, the pit's benches in front
		if (wanted(5)) {
			film(5, "dragline_cast", 180, move(Cam.of(b, 92, 8, 48, 46, 18, 12), Cam.of(b, 86, 11, 44, 46, 19, 12), 180),
					pitBeat(), level -> level.getEntity(draglineId) instanceof DraglineEntity d && d.phase() == Dragline.Phase.SWING_OUT, 0);
			emptyTruck();
		}
		// 06: from its feet by the switch house, craning up the house and the boom
		if (wanted(6)) {
			film(6, "dragline_scale", 160, move(Cam.of(b, 9, 1.7, 36, 30, 22, 4), Cam.of(b, 12, 8, 38, 34, 32, 0), 160), pitBeat(), null, 0);
			emptyTruck();
		}
		// 10: high over the pit at dusk, both machines working, a slow turn
		if (wanted(10)) {
			time(12900);
			film(10, "pit_dusk", 200, orbit(b, 72, -6, -12, 82, 52, 150, -22, 200), pitBeat(), null, 0);
		}
	}

	// ---- the primary and the flotation row ----------------------------------------------------------------------------------------

	private DumpBlockEntity pocket(ServerLevel level) {
		return level.getBlockEntity(o.offset(0, 18, 0)) instanceof DumpBlockEntity d ? d : null;
	}

	private int floating() {
		int n = 0;
		for (PlantBlockEntity cell : cells) {
			n += cell.status().startsWith("floating") ? 1 : 0;
		}
		return n;
	}

	/** The row's feed: the cyclones' overflow put in by the scene (the mill upstream is off camera), the cells' products taken away. */
	private void feedRow() {
		String copper = Mineral.COPPER.mineralItemId();
		double short_ = 3000 - source.out().held(Product.FINES_SLURRY);
		if (short_ > 0) {
			source.out().offer(Product.FINES_SLURRY, short_, SlurryAssay.of(Map.of(copper, 0.004)));
		}
		for (PlantBlockEntity cell : cells) {
			cell.out().give(Product.TAILS_SLURRY, Double.MAX_VALUE);
			cell.out().give(Product.CONCENTRATE_SLURRY, Double.MAX_VALUE);
		}
	}

	private Beat plantBeat() {
		return (level, t) -> {
			if (t % 20 == 0) {
				feedRow();
			}
			DumpBlockEntity p = pocket(level);
			int now = p == null ? -1 : p.pocket();
			if (lastPocket >= 0 && now > lastPocket && lastPocket == 0) {
				event("rock lands in the gyratory's pocket");
			}
			lastPocket = now;
			if (t % 40 == 0) {
				log(String.format(Locale.ROOT, "plant: pocket %d; gyratory %s; feeder %s; belt %s; floating %d of 8; cell 1 %s", now, gyratory.status(), feeder.status(),
						beltDrive.status(), floating(), cells[0].status()));
			}
		};
	}

	private void plantSet() {
		if (!anyWanted(7, 8, 9)) {
			return;
		}
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			BlockPos s = Trailer.site(level, -400, 300, 110, 170);
			int g = s.getY();
			o = new BlockPos(s.getX() + 40, g, s.getZ() + 60);
			Trailer.pad(level, o.getX() - 40, o.getZ() - 60, o.getX() + 70, o.getZ() + 110, g, 16, 45);
			// the trucks' bench, 26 up north of the crusher (as the trailer and the crusher short lay it)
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
			gyratory = Trailer.plant(level, Machine.GYRATORY_CRUSHER, o.offset(4, 8, 2));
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
			beltDrive = Trailer.plant(level, Machine.HEAVY_CONVEYOR_DRIVE, o.offset(7, by, 73));
			Trailer.plant(level, Machine.STOCKPILE_HEAD, o.offset(5, by - 4, 76));
			BlockPos tip = o.offset(6, 30, 79);
			for (int i = 0; i < 900; i++) {
				dev.wildcatter.tailings.pit.Loose.muck(level, tip, TailingsBlocks.STOCKPILE_ROCK.defaultBlockState(), Map.of("minecraft:copper_ore", 3));
			}
			for (PlantBlockEntity part : new PlantBlockEntity[] {feeder, gyratory, breaker, beltDrive}) {
				part.forceRunning();
			}
			// the flotation row east of the belt, as p7_flotation lays it: the cyclone feed, the conditioning tank, eight tank cells, the blower
			BlockPos f = o.offset(24, 0, 4);
			Block tubing = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("wildcatter", "air_tubing"));
			source = Trailer.plant(level, Machine.CYCLONE, f);
			Trailer.pipe(level, f.offset(0, 0, 2), f.offset(1, 0, 2));
			PlantBlockEntity tank = Trailer.plant(level, Machine.CONDITIONING_TANK_LARGE, f.offset(0, 0, 3));
			Trailer.pipe(level, f.offset(3, 0, 11));
			cells = new PlantBlockEntity[8];
			for (int k = 0; k < 8; k++) {
				int z = 12 + 8 * k;
				cells[k] = Trailer.plant(level, Machine.TANK_CELL, f.offset(0, 0, z));
				Trailer.pipe(level, f.offset(3, 0, z + 7));
				for (int dz = 0; dz < 8; dz++) {
					if (z + dz <= 74) {
						Trailer.pipe(level, f.offset(7, 0, z + dz));
					}
					level.setBlock(f.offset(3, 7, z + dz), tubing.defaultBlockState(), Block.UPDATE_ALL);
				}
			}
			PlantBlockEntity blower = Trailer.plant(level, Machine.FLOTATION_BLOWER_LARGE, f.offset(9, 0, 12));
			for (int x = 4; x <= 10; x++) {
				level.setBlock(f.offset(x, 7, 13), tubing.defaultBlockState(), Block.UPDATE_ALL);
			}
			for (int dy = 4; dy <= 6; dy++) {
				level.setBlock(f.offset(10, dy, 13), tubing.defaultBlockState(), Block.UPDATE_ALL);
			}
			for (PlantBlockEntity part : cells) {
				part.forceRunning();
			}
			tank.forceRunning();
			blower.forceRunning();
			for (String reagent : new String[] {"lime", "xanthate", "mibc"}) {
				ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.getValue(dev.wildcatter.tailings.Tailings.id(reagent)), 64);
				while (!stack.isEmpty() && tank.offer(stack)) {
					// a stack of each into the hopper
				}
			}
			plantTruck = TailingsEntities.ULTRA_HAUL_TRUCK.create(level, EntitySpawnReason.COMMAND);
			plantTruck.setPos(o.getX() + 7.0, o.getY() + 26, o.getZ() - 3.0 - plantTruck.spec().length() / 2);
			plantTruck.setYRot(180);
			plantTruck.setFuel(plantTruck.tank());
			plantTruck.load().add("minecraft:copper_ore", 363_000);
			plantTruck.refreshLoad();
			level.addFreshEntity(plantTruck);
			log("plant set at " + o.toShortString());
		});
		time(12400);
		cam(Cam.of(o, 52, 20, 40, 8, 16, -2), true);
		settle(80);
		ticks(400, () -> server.runOnServer(srv -> feedRow()));
		log("plant warm: floating " + server.computeOnServer(srv -> floating()) + " of 8; " + server.computeOnServer(srv -> gyratory.status()));
		lastPocket = -1;
		// 07: from the ground south-west, the whole stack, the ultra tipping into the gyratory at its top
		if (wanted(7)) {
			Beat base = plantBeat();
			film(7, "crusher_tip", 220, move(Cam.of(o, -22, 24, 14, 7, 22, -4), Cam.of(o, -18, 25, 9, 7, 22, -4), 220), (level, t) -> {
				base.at(level, t);
				if (t == 16) {
					plantTruck.testDrive(new Input(false, false, false, false, true, false, false));
					event("the ultra's body starts to tip (363 t of ore)");
				} else if (t == 26) {
					plantTruck.testDrive(Input.EMPTY);
				}
				if (t % 40 == 0) {
					log("plant: truck " + plantTruck.load().total() / 1000 + " t");
				}
			}, null, 0);
		} else {
			server.runOnServer(srv -> plantTruck.testDrive(new Input(false, false, false, false, true, false, false)));
			ticks(10, null);
			server.runOnServer(srv -> plantTruck.testDrive(Input.EMPTY));
		}
		// the crushed rock reaches the feeder and the belt
		ticks(360, () -> server.runOnServer(srv -> feedRow()));
		// 08: low by the heavy belt west of it, the crushed rock coming off the feeder toward the camera, the stack behind
		if (wanted(8)) {
			film(8, "crusher_belt", 180, move(Cam.of(o, 10, 10, 42, 6, 4, 16), Cam.of(o, 9, 8, 34, 6, 4, 17), 180), plantBeat(), null, 0);
		}
		// 09: the flotation row at the sun's last light, along the cells' froth
		if (wanted(9)) {
			int waited = 0;
			while (waited < 1600 && server.computeOnServer(srv -> floating()) < 6) {
				ticks(20, () -> server.runOnServer(srv -> feedRow()));
				waited += 20;
			}
			log("flotation: floating " + server.computeOnServer(srv -> floating()) + " of 8 after " + waited + " more ticks");
			time(12700);
			BlockPos f = o.offset(24, 0, 4);
			film(9, "flotation_froth", 200, move(Cam.of(f, 11.5, 9.0, 20, 3.5, 6.8, 33), Cam.of(f, 10.5, 10.8, 36, 3.5, 6.6, 50), 200), plantBeat(), null, 0);
		}
	}

	private static void require(boolean ok, String what) {
		if (!ok) {
			throw new AssertionError("[tiktok] " + what);
		}
	}
}
