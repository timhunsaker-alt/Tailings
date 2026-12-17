package dev.wildcatter.tailings.fabric.gametest;

import dev.wildcatter.block.BigPartBlock;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.server.level.ServerPlayer;
import dev.wildcatter.fluid.Product;
import dev.wildcatter.fluid.SlurryAssay;
import dev.wildcatter.tailings.Tailings;
import dev.wildcatter.tailings.block.BeltConveyorBlock;
import dev.wildcatter.tailings.block.PlantBlockEntity;
import dev.wildcatter.tailings.plant.Reagent;
import dev.wildcatter.tailings.rock.Mineral;
import dev.wildcatter.tailings.rock.Rock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import dev.wildcatter.multiblock.BigParts;
import dev.wildcatter.tailings.TailingsBlocks;
import dev.wildcatter.tailings.block.DewateringPumpBlock;
import dev.wildcatter.tailings.block.DrillBlockEntity;
import dev.wildcatter.tailings.entity.GantryEntity;
import dev.wildcatter.tailings.entity.MineVehicleEntity;
import dev.wildcatter.tailings.entity.TbmEntity;
import dev.wildcatter.tailings.mine.TbmGantry;
import dev.wildcatter.tailings.block.MineRailBlock;
import dev.wildcatter.tailings.block.RectifierBlockEntity;
import dev.wildcatter.tailings.entity.MineVehicleEntity;
import dev.wildcatter.tailings.mine.Heading;
import dev.wildcatter.tailings.mine.TbmPart;
import dev.wildcatter.tailings.plant.Machine;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Every scene in a real game client, filmed: the first live look at what the NeoForge server scenes check (docs/ROADMAP.md, R7).
 * TAILINGS_ONLY=sceneA,sceneB runs just those. The films land in {@code fabric/build/scene-videos}, the screenshots in the run's
 * screenshots folder.
 */
public class TailingsClientGameTest implements FabricClientGameTest {
	private int y;
	/** Every sound the client started: what the scenes check the machines' sounds against, since nobody can listen in a test. */
	/** Counted by sound instance, since the game re-announces a playing loop to its listeners many times. */
	private static final java.util.Map<String, java.util.Set<Integer>> HEARD = new java.util.concurrent.ConcurrentHashMap<>();

	private static void heard(String scene, String... sounds) {
		java.util.List<String> missing = new java.util.ArrayList<>();
		for (String sound : sounds) {
			if (!HEARD.containsKey(sound)) {
				missing.add(sound);
			}
		}
		System.out.println("[tailings-test] " + scene + " heard " + new java.util.TreeMap<>(HEARD).entrySet().stream().filter(h -> h.getKey().startsWith("tailings:") || h.getKey().startsWith("wildcatter:")).map(h -> h.getKey() + "=" + h.getValue().size()).toList());
		require(missing.isEmpty(), scene + " should have sounded " + missing);
		HEARD.clear();
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		// the 60 fps recorder's proof film (film60): its own world, only when named
		if ("film60".equals(System.getenv("TAILINGS_ONLY"))) {
			new Film60Proof(context).run();
			return;
		}
		// the playthrough is its own long run in its own real world: only when named
		if ("playthrough".equals(System.getenv("TAILINGS_ONLY"))) {
			new Playthrough(context).run();
			return;
		}
		// the PLC trailer's shots: their own real world, only when named
		if ("plcTrailer".equals(System.getenv("TAILINGS_ONLY"))) {
			new PlcTrailer(context).run();
			return;
		}
		// the PLC shorts' belts footage: its own real world, only when named
		if ("plcBelts".equals(System.getenv("TAILINGS_ONLY"))) {
			new PlcBelts(context).run();
			return;
		}
		// the pit shorts' footage: its own real world, only when named
		if ("pitShorts".equals(System.getenv("TAILINGS_ONLY"))) {
			new PitShorts(context).run();
			return;
		}
		// Rock to Metal episode 1's films: their own real world, on real power, only when named
		if ("rtm01".equals(System.getenv("TAILINGS_ONLY"))) {
			new Rtm01Scenes(context).run();
			return;
		}
		// Rock to Metal episode 2's films: the SAG mill line on two gas turbines, only when named
		if ("rtm02".equals(System.getenv("TAILINGS_ONLY"))) {
			new Rtm02Scenes(context).run();
			return;
		}
		// Rock to Metal episode 3's films: the dump station, the crushing circuit, DMS and the X-ray sorter, only when named
		if ("rtm03".equals(System.getenv("TAILINGS_ONLY"))) {
			new Rtm03Scenes(context).run();
			return;
		}
		// Rock to Metal episode 4's films: the spiral banks and the dry mill, on a diesel set, only when named
		if ("rtm04".equals(System.getenv("TAILINGS_ONLY"))) {
			new Rtm04Scenes(context).run();
			return;
		}
		// Rock to Metal episode 5's films: the flotation bank and the pit row, on generator sets, only when named
		if ("rtm05".equals(System.getenv("TAILINGS_ONLY"))) {
			new Rtm05Scenes(context).run();
			return;
		}
		// Rock to Metal episode 6's films: selective lead-zinc flotation and the same feed on a plain bank, on generator sets, only when named
		if ("rtm06".equals(System.getenv("TAILINGS_ONLY"))) {
			new Rtm06Scenes(context).run();
			return;
		}
		// Rock to Metal episode 7's films: the small plant's copper past flotation (scavengers to the cells, the heap, by-products) and a
		// bank's start tripping a spare set, on generator sets, only when named
		if ("rtm07".equals(System.getenv("TAILINGS_ONLY"))) {
			new Rtm07Scenes(context).run();
			return;
		}
		// Rock to Metal episode 8's films: where the tails go, the small plant's dry stack and paste fill and the pit plant's 45 m
		// thickener to a lined cell, on generator sets, only when named
		if ("rtm08".equals(System.getenv("TAILINGS_ONLY"))) {
			new Rtm08Scenes(context).run();
			return;
		}
		// Rock to Metal episode 9's films: the copper smelter line, concentrate to cathode to ingot, its off-gas to an acid plant, on
		// generator sets, only when named
		if ("rtm09".equals(System.getenv("TAILINGS_ONLY"))) {
			new Rtm09Scenes(context).run();
			return;
		}
		// Heavy Iron episode 1's films: the walking dragline stripping a bauxite seam, on a gas turbine through a pit switch house, only
		// when named
		// the Heavy Iron fixes' stills (flyrock, the dozer, the TBM's round bore, the cage), only when named
		if ("hifix".equals(System.getenv("TAILINGS_ONLY"))) {
			new HiFixScenes(context).run();
			return;
		}
		if ("hi01".equals(System.getenv("TAILINGS_ONLY"))) {
			new Hi01Scenes(context).run();
			return;
		}
		// Heavy Iron episode 2's films: a rope shovel loading an ultra truck that hauls itself up a ramp to a waste dump, on a gas
		// turbine through a pit switch house, only when named
		if ("hi02".equals(System.getenv("TAILINGS_ONLY"))) {
			new Hi02Scenes(context).run();
			return;
		}
		// Heavy Iron episode 3's films: a blasthole drill's pattern charged, tied in and fired, with its flyrock, zone and siren, only when
		// named
		if ("hi03".equals(System.getenv("TAILINGS_ONLY"))) {
			new Hi03Scenes(context).run();
			return;
		}
		// Heavy Iron episode 4's films: the track dozer cutting, pushing and building a berm at a waste dump for a self-driving ultra
		// truck, and spreading a lift on the plant's dry stack under the press and load-out on a diesel set, only when named
		if ("hi04".equals(System.getenv("TAILINGS_ONLY"))) {
			new Hi04Scenes(context).run();
			return;
		}
		// Heavy Iron episode 5's films: the tunnel boring machine boring into a ridge from a portal, on two gas sets through the cable
		// junction, only when named
		if ("hi05".equals(System.getenv("TAILINGS_ONLY"))) {
			new Hi05Scenes(context).run();
			return;
		}
		// Heavy Iron episode 6's films: the battery locomotive and its bottom-dump cars on a drive cut into a ridge, its charger on a
		// diesel set, only when named
		if ("hi06".equals(System.getenv("TAILINGS_ONLY"))) {
			new Hi06Scenes(context).run();
			return;
		}
		// Heavy Iron episode 7's films: a shaft and hoist with its cage, a raise borer boring a vent raise and the fan at its collar, on two
		// gas sets and a diesel set, only when named
		if ("hi07".equals(System.getenv("TAILINGS_ONLY"))) {
			new Hi07Scenes(context).run();
			return;
		}
		// shorts batch 4's footage (TBM, rock to concentrate, the hoist): their own real world, only when named
		// the gyratory and the haul truck on camera, each state (Tim, 2026-12-10): its own world, only when named
		if ("visual".equals(System.getenv("TAILINGS_ONLY"))) {
			new VisualScene(context).run();
			return;
		}
		// frame times with eight fed gyratories (Tim, 2026-12-10): its own world, only when named
		if ("crusher_perf".equals(System.getenv("TAILINGS_ONLY"))) {
			new CrusherPerf(context).run();
			return;
		}
		if ("batch4".equals(System.getenv("TAILINGS_ONLY"))) {
			new Batch4Scenes(context).run();
			return;
		}
		// the trailer's shots: their own real world, only when named
		if ("trailer".equals(System.getenv("TAILINGS_ONLY"))) {
			new Trailer(context).run();
			return;
		}
		// Tailings' rules on Wildcatter's World Rules screen (Create World), after Wildcatter's (Tim, 2026-11-10)
		if (only("world_rules")) {
			context.setScreen(() -> new dev.wildcatter.client.WorldRulesScreen(null));
			context.waitTicks(10);
			context.takeScreenshot("tailings-world-rules");
			context.setScreen(() -> null);
			dev.wildcatter.NewWorldSetup.clear();
		}
		context.runOnClient(client -> client.getSoundManager().addListener((sound, accessor, range) -> HEARD.computeIfAbsent(sound.getIdentifier().toString(), id -> java.util.concurrent.ConcurrentHashMap.newKeySet()).add(System.identityHashCode(sound))));
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			TestServerContext server = world.getServer();
			context.waitTicks(40);
			y = server.computeOnServer(srv -> srv.overworld().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 0, 0));
			server.runCommand("time set noon");
			server.runCommand("gamemode spectator @p");
			if (only("parts")) {
				parts(context, world, server);
			}
			if (only("train")) {
				train(context, world, server);
			}
			if (only("tbm")) {
				tbm(context, world, server);
			}
			if (only("crushing")) {
				crushing(context, world, server);
			}
			if (only("flotation")) {
				flotation(context, world, server);
			}
			if (only("spirals")) {
				spirals(context, world, server);
			}
			if (only("recovery")) {
				recovery(context, world, server);
			}
			if (only("selective")) {
				selective(context, world, server);
			}
			if (only("dump")) {
				dump(context, world, server);
			}
			if (only("haul")) {
				haul(context, world, server);
			}
			if (only("pit")) {
				pit(context, world, server);
			}
			if (only("pit_haul")) {
				pitHaul(context, world, server);
			}
			if (only("pit_blast")) {
				pitBlast(context, world, server);
			}
			if (only("pit_dispatch")) {
				pitDispatch(context, world, server);
			}
			if (only("battery_bottom_dump")) {
				batteryBottomDump(context, world, server);
			}
			if (only("shaft_hoist")) {
				shaftHoist(context, world, server);
			}
			if (only("pit_dry_stack")) {
				pitDryStack(context, world, server);
			}
			if (only("pit_big")) {
				pitBig(context, world, server);
			}
			if (only("pit_drill_parts")) {
				pitDrillParts(context, world, server);
			}
			if (only("dragline")) {
				dragline(context, world, server);
			}
			if (only("vent")) {
				vent(context, world, server);
			}
			if (only("paste")) {
				paste(context, world, server);
			}
			if (only("dry_mill")) {
				dryMill(context, world, server);
			}
			if (only("dms")) {
				dms(context, world, server);
			}
			if (only("xrt")) {
				xrt(context, world, server);
			}
			if (only("p7_line")) {
				p7Line(context, world, server);
			}
			if (only("p7_flotation")) {
				p7Flotation(context, world, server);
			}
			if (only("pit_pour")) {
				new PourScene(context, server, y).run();
			}
			if (only("dms_floats_belt")) {
				dmsFloatsBelt(context, world, server);
			}
			if (only("belt_grade")) {
				beltGrade(context, world, server);
			}
			// every screen of the mod's own, worked by key presses
			if (only("keys")) {
				new KeyClientScenes(context, server, y).run();
			}
			// the dragline by hand and its slopes failing (dragline-hand-control.md, Wave B)
			if (only("dragline_hand") || only("highwall_slide") || only("spoil_slide") || only("dragline_wrecked")) {
				new SlopeScenes(context, server, y).run(only("dragline_hand"), only("highwall_slide"), only("spoil_slide"), only("dragline_wrecked"));
			}
		}
		if (only("hand")) {
			hand(context);
		}
	}

	private static boolean only(String scene) {
		String only = System.getenv("TAILINGS_ONLY");
		return only == null || only.isBlank() || java.util.Arrays.asList(only.split(",")).contains(scene);
	}

	private static void part(ServerLevel level, Block block, BlockPos at) {
		BlockState state = block.defaultBlockState().setValue(BigPartBlock.FACING, Direction.NORTH);
		level.setBlock(at, state, Block.UPDATE_ALL);
		BigParts.grow(level, at, level.getBlockState(at));
	}

	private Filming film(ClientGameTestContext context, TestSingleplayerContext world, String scene) {
		context.waitTicks(40);
		return context.computeOnClient(client -> Filming.start(client, scene));
	}

	/** All the plant and machine parts in rows, the camera moving along them. */
	private void parts(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		int z0 = 40;
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			int x = 0;
			for (Machine machine : Machine.values()) {
				part(level, TailingsBlocks.plantBlock(machine), new BlockPos(x, y, z0));
				x += machine.width() + 3;
			}
			x = 0;
			for (TbmPart part : TbmPart.values()) {
				part(level, TailingsBlocks.tbmBlock(part), new BlockPos(x, y, z0 + 22));
				x += part.width() + 4;
			}
		});
		server.runCommand("tp @p 4 " + (y + 9) + " " + (z0 + 19) + " 180 22");
		context.waitTicks(40);
		Filming film = film(context, world, "parts");
		for (int x = 4; x <= 112; x += 2) {
			server.runCommand("tp @p " + x + " " + (y + 9) + " " + (z0 + 19) + " 180 22");
			context.waitTicks(4);
		}
		context.takeScreenshot("tailings-parts");
		server.runCommand("tp @p 12 " + (y + 12) + " " + (z0 + 44) + " 180 25");
		context.waitTicks(60);
		context.takeScreenshot("tailings-tbm-parts");
		film.stop();
	}

	/** A locomotive and three cars, one loaded, glide along fed track to its end and back. */
	private void train(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		int x = 0;
		int z0 = 120;
		MineVehicleEntity[] loco = new MineVehicleEntity[1];
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			BlockState rail = TailingsBlocks.MINE_RAIL.defaultBlockState().setValue(MineRailBlock.FACING, Direction.NORTH);
			for (int z = 0; z <= 40; z++) {
				level.setBlock(new BlockPos(x, y, z0 + z), rail, Block.UPDATE_ALL);
			}
			part(level, TailingsBlocks.TRACTION_RECTIFIER, new BlockPos(x - 2, y, z0 + 36));
			((RectifierBlockEntity) level.getBlockEntity(new BlockPos(x - 2, y, z0 + 36))).forceRunning();
		});
		server.runCommand("tp @p " + (x + 7) + " " + (y + 4) + " " + (z0 + 22) + " 90 15");
		context.waitTicks(30);
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			loco[0] = MineVehicleEntity.placeLocomotive(level, new BlockPos(x, y, z0 + 30), Heading.NORTH);
			for (int i = 1; i <= 3; i++) {
				MineVehicleEntity car = MineVehicleEntity.placeCar(level, new BlockPos(x, y, z0 + 30 + 3 + (int) ((i - 1) * 2.5)), Heading.NORTH);
				if (i == 1) {
					car.load().add("minecraft:cobblestone", 64);
					car.refreshLoad();
				}
			}
		});
		Filming film = film(context, world, "train");
		for (int i = 0; i < 40; i++) {
			context.waitTicks(10);
			double z = server.computeOnServer(srv -> loco[0].getZ());
			server.runCommand("tp @p " + (x + 7) + " " + (y + 4) + " " + ((int) z + 2) + " 90 15");
			if (i == 15) {
				context.takeScreenshot("tailings-train");
			}
		}
		film.stop();
	}

	/** The machine as blocks drives flat into a stone hill: the rings and track go down behind it. */
	/** Filmed from the side as the machine lifts and glides into the rock; on the flat it then stops and sets down. */
	private void tbm(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		drive(context, world, server, "tbm", 0, 0, 8);
		drive(context, world, server, "tbm_decline", 60, 14, 30);
	}

	private void drive(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server, String scene, int cx, int drop, int advances) {
		int cz = 220;
		BlockPos c = new BlockPos(cx, y + drop, cz);
		BlockPos beam = c.offset(3, 3, 3);
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			for (int z = 1; z <= 36; z++) {
				for (int x = -2; x < 10; x++) {
					for (int yy = -drop - 2; yy < 10; yy++) {
						level.setBlock(c.offset(x, yy, -z), Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
					}
				}
			}
			part(level, TailingsBlocks.CUTTERHEAD, c);
			part(level, TailingsBlocks.SEGMENT_ERECTOR, c.offset(0, 0, 1));
			part(level, TailingsBlocks.MAIN_BEAM, beam);
			part(level, TailingsBlocks.TRACK_LAYER, c.offset(1, 2, 8));
			level.setBlock(c.offset(-2, 0, 14), TailingsBlocks.CABLE_JUNCTION.defaultBlockState(), Block.UPDATE_ALL);
			BlockState track = TailingsBlocks.MINE_RAIL.defaultBlockState().setValue(MineRailBlock.FACING, Direction.NORTH);
			for (int z = 11; z <= 40; z++) {
				level.setBlock(c.offset(2, 1, z), track, Block.UPDATE_ALL);
				level.setBlock(c.offset(5, 1, z), track, Block.UPDATE_ALL);
			}
			DrillBlockEntity cab = (DrillBlockEntity) level.getBlockEntity(beam);
			cab.forceRunning();
			cab.program().setTargetY(c.getY() + 1 - drop);
			cab.program().setFlatLength(32);
			cab.setItem(DrillBlockEntity.SLOT_RAIL, new ItemStack(TailingsBlocks.MINE_RAIL, 64));
			cab.setItem(DrillBlockEntity.SLOT_GRAVEL, new ItemStack(Items.GRAVEL, 64));
			cab.setItem(DrillBlockEntity.SLOT_COBBLE, new ItemStack(Items.COBBLESTONE, 64));
			cab.setItem(DrillBlockEntity.SLOT_SEGMENTS, new ItemStack(TailingsBlocks.LINING, 64));
			cab.core().setTestTicks(40);
			for (TbmGantry kind : TbmGantry.values()) {
				GantryEntity gantry = GantryEntity.place(level, c.offset(2, 1, kind.row()), kind, Direction.NORTH);
				System.out.println("[tailings-test] " + kind.displayName() + ": " + gantry.couple());
			}
			MineVehicleEntity.placeCar(level, c.offset(2, 1, 28), dev.wildcatter.tailings.mine.Heading.NORTH);
		});
		// the decline is filmed in section: no rock or lining on the camera's side, so the train can be seen going over the crest
		boolean section = drop > 0;
		if (section) {
			server.runOnServer(srv -> cutAway(srv.overworld(), c, drop));
			server.runCommand("tp @p " + (cx + 34) + " " + (c.getY() - 3) + " " + (cz - 4) + " 90 0");
		} else {
			server.runCommand("tp @p " + (cx + 24) + " " + (c.getY() + 8) + " " + (cz + 14) + " 90 15");
		}
		context.waitTicks(40);
		Filming film = film(context, world, scene);
		context.takeScreenshot("tailings-" + scene + "-built");
		server.runOnServer(srv -> ((DrillBlockEntity) srv.overworld().getBlockEntity(beam)).press(10, null));
		for (int t = 0; t < advances * 2; t++) {
			context.waitTicks(20);
			server.runOnServer(srv -> {
				if (section) {
					cutAway(srv.overworld(), c, drop);
				}
				for (TbmEntity machine : srv.overworld().getEntitiesOfClass(TbmEntity.class, new AABB(c).inflate(40))) {
					machine.setItem(DrillBlockEntity.SLOT_SEGMENTS, new ItemStack(TailingsBlocks.LINING, 64));
					System.out.println("[tailings-test] " + scene + " " + machine.position() + " pitch " + machine.pitch() + ": " + machine.core().readout());
				}
			});
			if (t == advances) {
				context.takeScreenshot("tailings-" + scene + "-gliding");
			}
		}
		context.takeScreenshot("tailings-" + scene + "-driven");
		server.runOnServer(srv -> {
			for (TbmEntity machine : srv.overworld().getEntitiesOfClass(TbmEntity.class, new AABB(c).inflate(40))) {
				machine.core().setRunning(false);
			}
		});
		context.waitTicks(80);
		context.takeScreenshot("tailings-" + scene + "-stopped");
		server.runCommand("tp @p " + (cx + 4) + " " + (c.getY() + 4) + " " + (cz + 46) + " 180 10");
		context.waitTicks(40);
		context.takeScreenshot("tailings-" + scene + "-behind");
		film.stop();
		if (section) {   // the camera stands off further than the one-shots carry
			heard(scene, "tailings:tbm_cutter", "tailings:belt_conveyor", "wildcatter:motor_hum");
		} else {
			heard(scene, "tailings:tbm_cutter", "tailings:ring_set", "tailings:muck_load", "tailings:belt_conveyor", "wildcatter:motor_hum", "wildcatter:structure_formed");
		}
	}

	/**
	 * The drive's ventilation, filmed (ventilation.md, L1): a fan blows through hand-laid duct to the TBM's back-up, and the reel
	 * gantry's cassette pays duct out at the crown a metre a block as the machine bores; the air at the back-up is logged.
	 */
	private void vent(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		int cx = 140, cz = 220;
		BlockPos c = new BlockPos(cx, y, cz);
		BlockPos beam = c.offset(3, 3, 3);
		BlockPos[] fanAt = {null};
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			for (int z = 1; z <= 24; z++) {
				for (int x = -2; x < 10; x++) {
					for (int yy = -2; yy < 10; yy++) {
						level.setBlock(c.offset(x, yy, -z), Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
					}
				}
			}
			part(level, TailingsBlocks.CUTTERHEAD, c);
			part(level, TailingsBlocks.SEGMENT_ERECTOR, c.offset(0, 0, 1));
			part(level, TailingsBlocks.MAIN_BEAM, beam);
			part(level, TailingsBlocks.TRACK_LAYER, c.offset(1, 2, 8));
			level.setBlock(c.offset(-2, 0, 14), TailingsBlocks.CABLE_JUNCTION.defaultBlockState(), Block.UPDATE_ALL);
			BlockState track = TailingsBlocks.MINE_RAIL.defaultBlockState().setValue(MineRailBlock.FACING, Direction.NORTH);
			for (int z = 11; z <= 40; z++) {
				level.setBlock(c.offset(2, 1, z), track, Block.UPDATE_ALL);
				level.setBlock(c.offset(5, 1, z), track, Block.UPDATE_ALL);
			}
			DrillBlockEntity cab = (DrillBlockEntity) level.getBlockEntity(beam);
			cab.forceRunning();
			cab.program().setTargetY(c.getY() + 1);
			cab.program().setFlatLength(32);
			cab.setItem(DrillBlockEntity.SLOT_RAIL, new ItemStack(TailingsBlocks.MINE_RAIL, 64));
			cab.setItem(DrillBlockEntity.SLOT_GRAVEL, new ItemStack(Items.GRAVEL, 64));
			cab.setItem(DrillBlockEntity.SLOT_COBBLE, new ItemStack(Items.COBBLESTONE, 64));
			cab.setItem(DrillBlockEntity.SLOT_SEGMENTS, new ItemStack(TailingsBlocks.LINING, 64));
			cab.core().setTestTicks(40);
			for (TbmGantry kind : TbmGantry.values()) {
				GantryEntity gantry = GantryEntity.place(level, c.offset(2, 1, kind.row()), kind, Direction.NORTH);
				System.out.println("[tailings-test] " + kind.displayName() + ": " + gantry.couple());
			}
			cab.core().loadCassette();
			cab.press(10, null);
			var drill = cab.core().drill();
			BlockPos end = new BlockPos(drill.worldX(dev.wildcatter.tailings.block.TbmCore.DUCT_ACROSS, -dev.wildcatter.tailings.block.TbmCore.DUCT_ROW),
					drill.worldY(dev.wildcatter.tailings.block.TbmCore.DUCT_UP, -dev.wildcatter.tailings.block.TbmCore.DUCT_ROW),
					drill.worldZ(dev.wildcatter.tailings.block.TbmCore.DUCT_ACROSS, -dev.wildcatter.tailings.block.TbmCore.DUCT_ROW));
			BlockState duct = TailingsBlocks.VENT_DUCT.defaultBlockState();
			for (int z = 0; z <= 14; z++) {
				level.setBlock(end.offset(0, 0, z), duct, Block.UPDATE_ALL);
			}
			for (int x = 1; x <= 4; x++) {
				level.setBlock(end.offset(x, 0, 14), duct, Block.UPDATE_ALL);
			}
			fanAt[0] = end.offset(3, -1, 9);
			plant(level, Machine.VENT_FAN, fanAt[0]).forceRunning();
			// the fan's skid on a pad of stone
			for (int x = 3; x <= 5; x++) {
				for (int z = 9; z <= 13; z++) {
					level.setBlock(end.offset(x, -2, z), Blocks.STONE.defaultBlockState(), Block.UPDATE_ALL);
				}
			}
		});
		server.runCommand("tp @p " + (cx + 14) + " " + (y + 9) + " " + (cz + 46) + " 145 18");
		context.waitTicks(40);
		Filming film = film(context, world, "vent");
		context.takeScreenshot("tailings-vent-fan");
		for (int t = 0; t < 24; t++) {
			context.waitTicks(20);
			if (t == 6) {
				server.runCommand("tp @p " + (cx + 22) + " " + (y + 9) + " " + (cz + 22) + " 110 20");
			}
			server.runOnServer(srv -> {
				for (TbmEntity machine : srv.overworld().getEntitiesOfClass(TbmEntity.class, new AABB(c).inflate(60))) {
					machine.setItem(DrillBlockEntity.SLOT_SEGMENTS, new ItemStack(TailingsBlocks.LINING, 64));
					System.out.println("[tailings-test] vent: " + machine.core().readout());
				}
				if (srv.overworld().getBlockEntity(fanAt[0]) instanceof PlantBlockEntity fan) {
					System.out.println("[tailings-test] vent fan: " + fan.status());
				}
			});
		}
		context.takeScreenshot("tailings-vent-paid-out");
		film.stop();
		heard("vent", "wildcatter:fan");
	}

	/**
	 * Paste backfill (L5): the disc filter, the mixer and the piston pump on a hill of stone, their fill line down into a closed 10 x 6 x 6
	 * drive branch inside it, one of its walls glass to see it fill from the bottom up. The plant pumps for real (sped up); the outlet is
	 * also handed paste, a cubic metre a tick, so the branch fills in about 20 s rather than eleven hours.
	 */
	private void paste(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		int x0 = 600, z0 = 600;
		int g = server.computeOnServer(srv -> srv.overworld().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0));
		PlantBlockEntity[] parts = new PlantBlockEntity[3];
		dev.wildcatter.tailings.block.FillOutletBlockEntity[] outlet = new dev.wildcatter.tailings.block.FillOutletBlockEntity[1];
		SlurryAssay thickened = SlurryAssay.of(java.util.Map.of(dev.wildcatter.tailings.pit.DryStack.SOLIDS_KEY, dev.wildcatter.tailings.pit.DryStack.UNDERFLOW_SOLIDS));
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			for (int x = x0 - 6; x <= x0 + 40; x++) {
				for (int z = z0 - 6; z <= z0 + 30; z++) {
					for (int yy = g; yy <= g + 24; yy++) {
						boolean hill = x >= x0 && x <= x0 + 15 && z >= z0 && z <= z0 + 15 && yy <= g + 12;
						level.setBlock(new BlockPos(x, yy, z), hill ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
					}
				}
			}
			// the drive branch inside the hill, its mouth closed by fill bulkheads, its east wall glass to look in
			for (int x = x0 + 5; x <= x0 + 14; x++) {
				for (int yy = g + 2; yy <= g + 7; yy++) {
					for (int z = z0 + 5; z <= z0 + 10; z++) {
						level.setBlock(new BlockPos(x, yy, z), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
					}
					level.setBlock(new BlockPos(x, yy, z0 + 4), TailingsBlocks.FILL_BULKHEAD.defaultBlockState(), Block.UPDATE_CLIENTS);
				}
			}
			for (int yy = g + 2; yy <= g + 7; yy++) {
				for (int z = z0 + 4; z <= z0 + 11; z++) {
					level.setBlock(new BlockPos(x0 + 15, yy, z), Blocks.GLASS.defaultBlockState(), Block.UPDATE_CLIENTS);
				}
			}
			int top = g + 13;
			parts[0] = plant(level, Machine.PASTE_FILTER, new BlockPos(x0 + 1, top, z0 + 1));
			parts[1] = plant(level, Machine.PASTE_MIXER, new BlockPos(x0 + 6, top, z0 + 1));
			parts[2] = plant(level, Machine.PASTE_PUMP, new BlockPos(x0 + 6, top, z0 + 8));
			for (PlantBlockEntity p : parts) {
				p.forceRunning();
				p.fastCycle(40);
			}
			parts[1].offer(new ItemStack(dev.wildcatter.tailings.TailingsItems.CEMENT, 64));
			for (int i = 0; i < 39; i++) {
				parts[1].offer(new ItemStack(dev.wildcatter.tailings.TailingsItems.CEMENT, 1));
			}
			pipe(level, new BlockPos(x0 + 7, top, z0 + 6), new BlockPos(x0 + 7, top, z0 + 7));
			// the fill line: out of the pump's south face and down a borehole into the branch's roof
			pipe(level, new BlockPos(x0 + 7, top, z0 + 14), new BlockPos(x0 + 7, top - 1, z0 + 14), new BlockPos(x0 + 7, top - 2, z0 + 14));
			for (int yy = g + 8; yy <= top - 3; yy++) {
				pipe(level, new BlockPos(x0 + 7, yy, z0 + 14));
			}
			for (int z = z0 + 9; z <= z0 + 13; z++) {
				pipe(level, new BlockPos(x0 + 7, g + 8, z));
			}
			BlockPos at = new BlockPos(x0 + 7, g + 7, z0 + 9);
			level.setBlock(at, TailingsBlocks.FILL_OUTLET.defaultBlockState(), Block.UPDATE_ALL);
			pipe(level, at.above());
			outlet[0] = (dev.wildcatter.tailings.block.FillOutletBlockEntity) level.getBlockEntity(at);
		});
		server.runCommand("tp @p " + (x0 + 30) + " " + (g + 16) + " " + (z0 + 22) + " 130 25");
		context.waitTicks(60);
		Filming film = film(context, world, "paste");
		context.takeScreenshot("tailings-paste-plant");
		for (int t = 0; t < 200; t++) {
			context.waitTicks(2);
			if (t == 30) {
				server.runCommand("tp @p " + (x0 + 24) + " " + (g + 5) + " " + (z0 + 8) + " 90 5");
			}
			int tick = t;
			server.runOnServer(srv -> {
				if (parts[0].back().held(Product.TAILS_SLURRY) < 200) {
					parts[0].back().offer(Product.TAILS_SLURRY, 200, thickened);
				}
				if (parts[1].back().held(Product.TAILS_SLURRY) < 200) {
					parts[1].back().offer(Product.TAILS_SLURRY, 200, thickened);
				}
				if (tick >= 30) {
					outlet[0].receive(2 * dev.wildcatter.tailings.paste.PasteFill.PASTE_KG_PER_M3);
				}
				if (tick % 40 == 0) {
					System.out.println("[tailings-test] paste: " + parts[0].status() + " / " + parts[1].status() + " / " + parts[2].status() + " / " + outlet[0].status());
				}
			});
			if (t == 110) {
				context.takeScreenshot("tailings-paste-filling");
			}
		}
		for (int t = 0; t < 200 && !server.computeOnServer(srv -> outlet[0].scan() != null && outlet[0].scan().full()); t++) {
			context.waitTicks(2);
			server.runOnServer(srv -> outlet[0].receive(2 * dev.wildcatter.tailings.paste.PasteFill.PASTE_KG_PER_M3));
		}
		context.waitTicks(30);
		context.takeScreenshot("tailings-paste-full");
		film.stop();
		long filled = server.computeOnServer(srv -> outlet[0].filled());
		String status = server.computeOnServer(srv -> outlet[0].status());
		System.out.println("[tailings-test] paste end: " + filled + " m3; " + status);
		require(filled >= 300, "the branch should fill with paste, got " + filled + " m3: " + status);
		heard("paste", "wildcatter:motor_hum");
	}

	/**
	 * L6, the dry mill (dry-mill.md): zircon and ilmenite fines over the spiral bank and the scavenger spirals; both concentrates to the
	 * thickener and filter; the filter's HMC into the gas-fired dryer touching it, and on through the roll magnet, the high-tension roll
	 * and the induced roll. In a new world (dry_mill_all_hmc on) the filter touching the dryer
	 * pays nothing: all the HMC goes to the separators, which pay both shares.
	 */
	private void dryMill(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		BlockPos o = new BlockPos(-200, y + 1, -300);
		PlantBlockEntity[][] parts = new PlantBlockEntity[1][];
		Mineral zircon = Mineral.ZIRCON, ilmenite = Mineral.ILMENITE;
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			for (int x = -2; x <= 22; x++) {
				for (int z = -2; z <= 38; z++) {
					level.setBlock(o.offset(x, -1, z), Blocks.SMOOTH_STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
					for (int h = 0; h < 7; h++) {
						level.setBlock(o.offset(x, h, z), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
					}
				}
			}
			double total = 600;
			PlantBlockEntity source = plant(level, Machine.CYCLONE, o);
			source.out().offer(Product.FINES_SLURRY, total, SlurryAssay.of(java.util.Map.of(zircon.mineralItemId(), 8 * zircon.nuggetAmount().doubleValue() / total,
					ilmenite.mineralItemId(), 8 * ilmenite.nuggetAmount().doubleValue() / total)));
			pipe(level, o.offset(0, 0, 2), o.offset(1, 0, 2));
			PlantBlockEntity spirals = plant(level, Machine.SPIRAL_BANK, o.offset(0, 0, 3));
			pipe(level, o.offset(0, 0, 9), o.offset(0, 0, 10));
			PlantBlockEntity scavenger = plant(level, Machine.SCAVENGER_SPIRAL_BANK, o.offset(0, 0, 11));
			pipe(level, o.offset(3, 0, 9), o.offset(4, 0, 9), o.offset(5, 0, 9), o.offset(6, 0, 9), o.offset(3, 0, 17), o.offset(4, 0, 17));
			for (int z = 10; z <= 16; z++) {
				pipe(level, o.offset(4, 0, z));
			}
			PlantBlockEntity thickener = plant(level, Machine.THICKENER, o.offset(6, 0, 10));
			pipe(level, o.offset(6, 0, 18));
			PlantBlockEntity filter = plant(level, Machine.FILTER, o.offset(6, 0, 19));
			PlantBlockEntity dryer = plant(level, Machine.FLUID_BED_DRYER, o.offset(9, 0, 19));
			part(level, BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("wildcatter", "stock_tank")), o.offset(13, 0, 20));
			((dev.wildcatter.block.StorageTankBlockEntity) level.getBlockEntity(o.offset(13, 0, 20))).testFill(Product.PIPELINE_GAS, 5000);
			pipe(level, o.offset(12, 0, 21));
			PlantBlockEntity rer = plant(level, Machine.RER_SEPARATOR, o.offset(9, 0, 25));
			PlantBlockEntity ht = plant(level, Machine.HT_ROLL_SEPARATOR, o.offset(9, 0, 28));
			PlantBlockEntity irm = plant(level, Machine.IRM_SEPARATOR, o.offset(9, 0, 32));
			for (PlantBlockEntity part : new PlantBlockEntity[] {spirals, scavenger, thickener, filter, dryer, rer, ht, irm}) {
				part.forceRunning();
			}
			for (PlantBlockEntity part : new PlantBlockEntity[] {dryer, rer, ht, irm}) {
				part.fastCycle(20);
			}
			parts[0] = new PlantBlockEntity[] {spirals, scavenger, thickener, filter, dryer, rer, ht, irm};
		});
		server.runCommand("tp @p " + (o.getX() + 24) + " " + (o.getY() + 11) + " " + (o.getZ() + 4) + " 135 30");
		context.waitTicks(40);
		Filming film = film(context, world, "dry_mill");
		context.takeScreenshot("tailings-dry-mill-built");
		for (int t = 0; t < 36; t++) {
			context.waitTicks(20);
			if (t == 14) {
				server.runCommand("tp @p " + (o.getX() + 20) + " " + (o.getY() + 7) + " " + (o.getZ() + 40) + " 150 22");
			}
			if (t % 6 == 0) {
				server.runOnServer(srv -> {
					for (PlantBlockEntity part : parts[0]) {
						System.out.println("[tailings-test] dry_mill: " + part.inspect().getString());
					}
				});
			}
		}
		context.takeScreenshot("tailings-dry-mill-end");
		film.stop();
		int[] four = dev.wildcatter.tailings.block.stage.DryMillStages.OUTPUT_SLOTS;
		java.util.function.BiFunction<PlantBlockEntity, Mineral, Integer> paid = (part, m) -> part.countIn(four, dev.wildcatter.tailings.block.Feeds.stack(m.nuggetId(), 1))
				+ 9 * part.countIn(four, dev.wildcatter.tailings.block.Feeds.stack(m.phaseOneProductId(), 1));
		int[] pay = server.computeOnServer(srv -> new int[] {paid.apply(parts[0][3], zircon), paid.apply(parts[0][3], ilmenite), paid.apply(parts[0][7], zircon), paid.apply(parts[0][5], ilmenite)});
		System.out.println("[tailings-test] dry_mill paid (nuggets): filter " + pay[0] + " zircon, " + pay[1] + " ilmenite; induced roll " + pay[2] + " zircon; roll magnet " + pay[3] + " ilmenite");
		require(pay[0] == 0 && pay[1] == 0, "a filter touching a dryer should send all its HMC on (dry_mill_all_hmc)");
		require(pay[2] == 8 && pay[3] == 8, "the dry mill should pay both shares: 8 nuggets of each");
		heard("dry_mill", "tailings:slurry_rush", "wildcatter:fan");
	}

	/**
	 * L7, dense-medium separation (dense-medium-separation.md): the deslime screen on top of the DMS cyclone module, the floats'
	 * drain-and-rinse screen north of it over a hopper and chest, the sinks' screen south of it onto a belt, the medium recovery east
	 * with four bags of ferrosilicon. A block of copper ore gravel goes into the module and one of granite gravel over the deslime
	 * screen: the granite floats out as vanilla gravel, the copper ore sinks onto the belt. Force-run at 8 times, as the other part films.
	 */
	private void dms(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		BlockPos o = new BlockPos(-260, y + 1, -340);
		PlantBlockEntity[][] parts = new PlantBlockEntity[1][];
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			for (int x = -3; x <= 9; x++) {
				for (int z = -3; z <= 20; z++) {
					level.setBlock(o.offset(x, -1, z), Blocks.SMOOTH_STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
					for (int h = 0; h < 10; h++) {
						level.setBlock(o.offset(x, h, z), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
					}
				}
			}
			PlantBlockEntity floats = plant(level, Machine.DRAIN_RINSE_SCREEN, o);
			// the floats' gravel down a hopper into a chest; both stay above the flat world's bottom
			level.setBlock(o.offset(0, -1, 0), Blocks.HOPPER.defaultBlockState(), Block.UPDATE_ALL);
			level.setBlock(o.offset(0, -2, 0), Blocks.CHEST.defaultBlockState(), Block.UPDATE_ALL);
			PlantBlockEntity module = plant(level, Machine.DMS_MODULE, o.offset(0, 0, 5));
			PlantBlockEntity sinks = plant(level, Machine.DRAIN_RINSE_SCREEN, o.offset(0, 0, 9));
			for (int z = 14; z <= 16; z++) {
				level.setBlock(o.offset(0, 0, z), belt(Direction.Axis.Z), Block.UPDATE_ALL);
			}
			PlantBlockEntity sinksBelt = plant(level, Machine.CONVEYOR_DRIVE, o.offset(1, 0, 16));
			level.setBlock(o.offset(0, -1, 16), Blocks.CHEST.defaultBlockState(), Block.UPDATE_ALL);
			PlantBlockEntity recovery = plant(level, Machine.MEDIUM_RECOVERY, o.offset(3, 0, 5));
			PlantBlockEntity deslime = plant(level, Machine.DESLIME_SCREEN, o.offset(0, 6, 5));
			for (int x = 2; x <= 4; x++) {
				level.setBlock(o.offset(x, 6, 6), belt(Direction.Axis.X), Block.UPDATE_ALL);
			}
			PlantBlockEntity fines = plant(level, Machine.CONVEYOR_DRIVE, o.offset(5, 6, 6));
			level.setBlock(o.offset(4, 5, 6), Blocks.CHEST.defaultBlockState(), Block.UPDATE_ALL);
			for (int i = 0; i < 4; i++) {
				recovery.offer(new ItemStack(dev.wildcatter.tailings.TailingsItems.FERROSILICON));
			}
			parts[0] = new PlantBlockEntity[] {deslime, module, floats, sinks, recovery, sinksBelt, fines};
			for (PlantBlockEntity part : parts[0]) {
				part.forceRunning();
				part.fastCycle(8);
			}
			module.addWater(1000);
			module.offer(new ItemStack(BuiltInRegistries.ITEM.getValue(Tailings.id("gravel_copper"))));
			deslime.offer(new ItemStack(BuiltInRegistries.ITEM.getValue(Tailings.id("gravel_granite"))));
		});
		server.runCommand("tp @p " + (o.getX() + 13) + " " + (o.getY() + 9) + " " + (o.getZ() + 19) + " 140 28");
		context.waitTicks(40);
		Filming film = film(context, world, "dms");
		context.takeScreenshot("tailings-dms-built");
		for (int t = 0; t < 44; t++) {
			context.waitTicks(20);
			server.runOnServer(srv -> parts[0][1].addWater(1000));
			if (t == 22) {
				server.runCommand("tp @p " + (o.getX() - 9) + " " + (o.getY() + 7) + " " + (o.getZ() - 6) + " -40 25");
			}
			if (t % 8 == 0) {
				server.runOnServer(srv -> {
					for (PlantBlockEntity part : parts[0]) {
						System.out.println("[tailings-test] dms: " + part.inspect().getString());
					}
				});
			}
		}
		context.takeScreenshot("tailings-dms-end");
		film.stop();
		double[] got = server.computeOnServer(srv -> {
			ServerLevel level = srv.overworld();
			int gravel = parts[0][2].getItem(1).getCount();
			if (level.getBlockEntity(o.offset(0, -2, 0)) instanceof net.minecraft.world.Container chest) {
				for (int i = 0; i < chest.getContainerSize(); i++) {
					if (chest.getItem(i).is(Items.GRAVEL)) {
						gravel += chest.getItem(i).getCount();
					}
				}
			}
			if (level.getBlockEntity(o.offset(0, -1, 0)) instanceof net.minecraft.world.Container hopper) {
				for (int i = 0; i < hopper.getContainerSize(); i++) {
					if (hopper.getItem(i).is(Items.GRAVEL)) {
						gravel += hopper.getItem(i).getCount();
					}
				}
			}
			PlantBlockEntity belt = parts[0][5];
			double copper = parts[0][3].hold().kg(Rock.COPPER, dev.wildcatter.tailings.rock.SizeClass.GRAVEL) + belt.hold().kg(Rock.COPPER, dev.wildcatter.tailings.rock.SizeClass.GRAVEL)
					+ belt.made().kg(Rock.COPPER, dev.wildcatter.tailings.rock.SizeClass.GRAVEL);
			return new double[] {gravel, copper, parts[0][4].dryKg()};
		});
		System.out.println("[tailings-test] dms: " + (int) got[0] + " gravel floated, " + (int) got[1] + " kg of copper ore sunk, " + got[2] + " kg of ferrosilicon left");
		require(got[0] >= 1, "the granite should float out as vanilla gravel");
		require(got[1] > 1000, "the copper ore should sink onto the belt");
		require(got[2] < 100, "the medium recovery should have lost ferrosilicon");
		heard("dms", "tailings:vibrating_screen", "tailings:slurry_rush");
	}

	/**
	 * L7's floats on a belt (Tim, 2026-11-10, l7-dms.md #4, #11): rock salt and copper ore gravel through the DMS at SG 2.75. The salt
	 * floats, as it does at any setting, and rides a belt off the floats screen's north end, as rock salt gravel, back toward the plant
	 * (a chest at its head end stands for it), where before it was lost as vanilla gravel; the copper ore sinks onto the belt to the
	 * cone. Force-run at 8 times, as the other part films.
	 */
	private void dmsFloatsBelt(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		BlockPos o = new BlockPos(-260, y + 1, -420);
		PlantBlockEntity[][] parts = new PlantBlockEntity[1][];
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			for (int x = -3; x <= 9; x++) {
				for (int z = -8; z <= 20; z++) {
					level.setBlock(o.offset(x, -1, z), Blocks.SMOOTH_STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
					for (int h = 0; h < 10; h++) {
						level.setBlock(o.offset(x, h, z), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
					}
				}
			}
			PlantBlockEntity floats = plant(level, Machine.DRAIN_RINSE_SCREEN, o);
			// the floats belt off the floats screen's north end, to a chest standing for the plant
			for (int z = -5; z <= -1; z++) {
				level.setBlock(o.offset(0, 0, z), belt(Direction.Axis.Z), Block.UPDATE_ALL);
			}
			PlantBlockEntity floatsBelt = plant(level, Machine.CONVEYOR_DRIVE, o.offset(1, 0, -5));
			level.setBlock(o.offset(0, -1, -5), Blocks.CHEST.defaultBlockState(), Block.UPDATE_ALL);
			PlantBlockEntity module = plant(level, Machine.DMS_MODULE, o.offset(0, 0, 5));
			PlantBlockEntity sinks = plant(level, Machine.DRAIN_RINSE_SCREEN, o.offset(0, 0, 9));
			for (int z = 14; z <= 16; z++) {
				level.setBlock(o.offset(0, 0, z), belt(Direction.Axis.Z), Block.UPDATE_ALL);
			}
			PlantBlockEntity sinksBelt = plant(level, Machine.CONVEYOR_DRIVE, o.offset(1, 0, 16));
			level.setBlock(o.offset(0, -1, 16), Blocks.CHEST.defaultBlockState(), Block.UPDATE_ALL);
			PlantBlockEntity recovery = plant(level, Machine.MEDIUM_RECOVERY, o.offset(3, 0, 5));
			for (int i = 0; i < 4; i++) {
				recovery.offer(new ItemStack(dev.wildcatter.tailings.TailingsItems.FERROSILICON));
			}
			parts[0] = new PlantBlockEntity[] {module, floats, sinks, recovery, floatsBelt, sinksBelt};
			for (PlantBlockEntity part : parts[0]) {
				part.forceRunning();
				part.fastCycle(8);
			}
			module.addWater(1000);
			module.offer(new ItemStack(BuiltInRegistries.ITEM.getValue(Tailings.id("gravel_halite"))));
			module.offer(new ItemStack(BuiltInRegistries.ITEM.getValue(Tailings.id("gravel_copper"))));
		});
		server.runCommand("tp @p " + (o.getX() + 12) + " " + (o.getY() + 8) + " " + (o.getZ() - 10) + " 50 28");
		context.waitTicks(40);
		Filming film = film(context, world, "dms_floats_belt");
		context.takeScreenshot("tailings-dms-floats-belt-built");
		for (int t = 0; t < 40; t++) {
			context.waitTicks(20);
			server.runOnServer(srv -> parts[0][0].addWater(1000));
			if (t == 24) {
				context.takeScreenshot("tailings-dms-floats-belt-running");
				server.runCommand("tp @p " + (o.getX() + 11) + " " + (o.getY() + 7) + " " + (o.getZ() + 18) + " 135 25");
			}
			if (t % 8 == 0) {
				server.runOnServer(srv -> {
					for (PlantBlockEntity part : parts[0]) {
						System.out.println("[tailings-test] dms_floats_belt: " + part.inspect().getString());
					}
				});
			}
		}
		context.takeScreenshot("tailings-dms-floats-belt-end");
		film.stop();
		double[] got = server.computeOnServer(srv -> {
			PlantBlockEntity belt = parts[0][4];
			double salt = belt.hold().kg(Rock.HALITE, dev.wildcatter.tailings.rock.SizeClass.GRAVEL) + belt.made().kg(Rock.HALITE, dev.wildcatter.tailings.rock.SizeClass.GRAVEL);
			if (srv.overworld().getBlockEntity(o.offset(0, -1, -5)) instanceof net.minecraft.world.Container chest) {
				for (int i = 0; i < chest.getContainerSize(); i++) {
					if (chest.getItem(i).is(BuiltInRegistries.ITEM.getValue(Tailings.id("gravel_halite")))) {
						salt += chest.getItem(i).getCount() * dev.wildcatter.tailings.plant.PlantRates.BLOCK_KG;
					}
				}
			}
			return new double[] {salt, parts[0][1].getItem(1).getCount()};
		});
		System.out.println("[tailings-test] dms_floats_belt: " + (int) got[0] + " kg of rock salt on the floats belt, " + (int) got[1] + " vanilla gravel");
		require(got[0] > 1500, "the rock salt should float onto the floats belt, got " + got[0]);
		require(got[1] == 0, "no vanilla gravel with a belt off the floats screen");
	}

	/**
	 * L8, the X-ray ore sorter (xrt-ore-sorter.md): crushed galena ore and andesite come in on a belt over its feed end; its compressor
	 * beside it gives the ejectors air; the galena is blown onto the product belt off its south end, the andesite drops onto the waste
	 * belt off its east face, each to a chest.
	 */
	private void xrt(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		BlockPos o = new BlockPos(-300, y + 1, -300);
		PlantBlockEntity[][] parts = new PlantBlockEntity[1][];
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			for (int x = -9; x <= 14; x++) {
				for (int z = -3; z <= 17; z++) {
					level.setBlock(o.offset(x, -1, z), Blocks.SMOOTH_STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
					for (int h = 0; h < 8; h++) {
						level.setBlock(o.offset(x, h, z), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
					}
				}
			}
			PlantBlockEntity sorter = plant(level, Machine.XRT_SORTER, o);
			PlantBlockEntity compressor = plant(level, Machine.SORTER_COMPRESSOR, o.offset(-2, 0, 0));
			// the feed belt over its north (feed) end, on trestles of the run's own height
			for (int x = -6; x <= 2; x++) {
				level.setBlock(o.offset(x, 5, 1), belt(Direction.Axis.X), Block.UPDATE_ALL);
			}
			PlantBlockEntity feed = plant(level, Machine.CONVEYOR_DRIVE, o.offset(3, 5, 0));
			// the product belt off its south end, the waste belt off its east face, each over a chest
			for (int z = 8; z <= 14; z++) {
				level.setBlock(o.offset(1, 0, z), belt(Direction.Axis.Z), Block.UPDATE_ALL);
			}
			PlantBlockEntity product = plant(level, Machine.CONVEYOR_DRIVE, o.offset(2, 0, 14));
			level.setBlock(o.offset(1, -1, 14), Blocks.CHEST.defaultBlockState(), Block.UPDATE_ALL);
			for (int x = 4; x <= 10; x++) {
				level.setBlock(o.offset(x, 0, 4), belt(Direction.Axis.X), Block.UPDATE_ALL);
			}
			PlantBlockEntity waste = plant(level, Machine.CONVEYOR_DRIVE, o.offset(11, 0, 4));
			level.setBlock(o.offset(10, -1, 4), Blocks.CHEST.defaultBlockState(), Block.UPDATE_ALL);
			for (PlantBlockEntity part : new PlantBlockEntity[] {sorter, compressor, feed, product, waste}) {
				part.forceRunning();
			}
			parts[0] = new PlantBlockEntity[] {sorter, compressor, feed, product, waste};
		});
		server.runCommand("tp @p " + (o.getX() + 13) + " " + (o.getY() + 9) + " " + (o.getZ() + 18) + " 140 30");
		context.waitTicks(40);
		Filming film = film(context, world, "xrt");
		context.takeScreenshot("tailings-xrt-built");
		for (int t = 0; t < 40; t++) {
			context.waitTicks(20);
			server.runOnServer(srv -> {
				PlantBlockEntity feed = parts[0][2];
				if (feed.hold().total() < 200) {
					dev.wildcatter.tailings.plant.RockLoad load = new dev.wildcatter.tailings.plant.RockLoad();
					load.add(Rock.GALENA, dev.wildcatter.tailings.rock.SizeClass.CRUSHED, 100);
					load.add(Rock.ANDESITE, dev.wildcatter.tailings.rock.SizeClass.CRUSHED, 100);
					feed.receive(load);
				}
			});
			if (t == 20) {
				context.takeScreenshot("tailings-xrt-sorting");
				server.runCommand("tp @p " + (o.getX() + 16) + " " + (o.getY() + 6) + " " + (o.getZ() + 3) + " 88 22");
			}
			if (t % 8 == 0) {
				server.runOnServer(srv -> System.out.println("[tailings-test] xrt: " + parts[0][0].inspect().getString() + " | " + parts[0][1].status()));
			}
		}
		context.takeScreenshot("tailings-xrt-end");
		film.stop();
		double[] sent = server.computeOnServer(srv -> new double[] {parts[0][0].xrt().productKg(), parts[0][0].xrt().wasteKg()});
		System.out.println("[tailings-test] xrt end: " + sent[0] + " kg to product, " + sent[1] + " kg to waste");
		require(sent[0] > 500 && sent[1] > 500 && Math.abs(sent[0] / (sent[0] + sent[1]) - 0.51) < 0.02, "half galena, half andesite: 51 % to product (97 % of one, 5 % of the other)");
		heard("xrt", "tailings:xrt_sorter", "wildcatter:motor_hum");
	}

	private static PlantBlockEntity plant(ServerLevel level, Machine machine, BlockPos at) {
		part(level, TailingsBlocks.plantBlock(machine), at);
		return (PlantBlockEntity) level.getBlockEntity(at);
	}

	/** Where belt_grade's stills go: BELT_GRADE_OUT, or the run folder's belt-grade. */
	private static final java.nio.file.Path BELT_GRADE_OUT = java.nio.file.Path.of(System.getenv().getOrDefault("BELT_GRADE_OUT", "belt-grade")).toAbsolutePath();

	/** Lays a run along +z at column x from {@code o}: {@code flat} level blocks, a step up every {@code every} blocks {@code steps} times, {@code flat} more. */
	private static List<BlockPos> gradeRun(ServerLevel level, BlockPos o, Block kind, int x, int every, int steps, int flat) {
		List<BlockPos> laid = new java.util.ArrayList<>();
		int by = 0;
		for (int z = 0; z < flat * 2 + every * steps; z++) {
			if (z >= flat && z < flat + every * steps && (z - flat) % every == 0) {
				by++;
			}
			BlockPos at = o.offset(x, by, z);
			level.setBlock(at, kind.defaultBlockState().setValue(BeltConveyorBlock.AXIS, Direction.Axis.Z), Block.UPDATE_ALL);
			laid.add(at);
		}
		return laid;
	}

	private static void look(TestServerContext server, BlockPos o, double x, double y, double z, double tx, double ty, double tz) {
		double dx = tx - x, dy = ty - y - 1.62, dz = tz - z;
		double yaw = Math.toDegrees(Math.atan2(-dx, dz));
		double pitch = -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
		server.runCommand(String.format(java.util.Locale.ROOT, "tp @p %.3f %.3f %.3f %.2f %.2f", o.getX() + x, o.getY() + y, o.getZ() + z, yaw, pitch));
	}

	private static void gradeStill(ClientGameTestContext context, String name) {
		context.waitTicks(30);
		try {
			context.waitFor(client -> client.levelRenderer.hasRenderedAllSections(), 400);
		} catch (RuntimeException | AssertionError ex) {
			System.out.println("[tailings-test] belt_grade: sections still compiling");
		}
		context.waitTicks(10);
		java.nio.file.Path at = context.takeScreenshot(net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions.of(name).withSize(1920, 1080).withDestinationDir(BELT_GRADE_OUT).disableCounterPrefix());
		System.out.println("[tailings-test] belt_grade still " + at);
	}

	/**
	 * Belts on a grade (crushing-circuit.md, "A belt on a grade"): a 1-in-1 and a 1-in-3 run of the 600 mm belt going up, a 1-in-2
	 * and a 1-in-4 beside them, and a long 1-in-3 heavy incline climbing 10 m over open ground as the plant's does, each carrying
	 * rock. Stills in daylight with the HUD hidden, close enough to see each is one straight belt.
	 */
	private void beltGrade(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		BlockPos o = new BlockPos(700, y + 1, 700);
		List<List<BlockPos>> runs = new java.util.ArrayList<>();
		// the player there first, so the chunks tick and the belts' scheduled grading runs
		server.runCommand("tp @p " + (o.getX() + 20) + " " + (o.getY() + 12) + " " + (o.getZ() + 10));
		context.waitTicks(40);
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			for (int x = -20; x <= 64; x++) {
				for (int z = -24; z <= 64; z++) {
					for (int h = -4; h < 0; h++) {
						level.setBlock(o.offset(x, h, z), (h == -1 ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState(), Block.UPDATE_CLIENTS);
					}
					for (int h = 0; h < 24; h++) {
						level.setBlock(o.offset(x, h, z), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
					}
				}
			}
			runs.add(gradeRun(level, o, TailingsBlocks.BELT_CONVEYOR, 0, 1, 6, 3));
			runs.add(gradeRun(level, o, TailingsBlocks.BELT_CONVEYOR, 12, 3, 5, 3));
			runs.add(gradeRun(level, o, TailingsBlocks.BELT_CONVEYOR, 20, 2, 5, 3));
			runs.add(gradeRun(level, o, TailingsBlocks.BELT_CONVEYOR, 26, 4, 4, 3));
			runs.add(gradeRun(level, o, TailingsBlocks.HEAVY_BELT_CONVEYOR, 44, 3, 10, 3));
		});
		context.waitTicks(10);
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			for (List<BlockPos> run : runs) {
				for (BlockPos p : run) {
					if (level.getBlockEntity(p) instanceof dev.wildcatter.tailings.block.BeltBlockEntity belt) {
						belt.set(null, Rock.ANDESITE.name(), 0.75f, Direction.SOUTH, true);
					}
				}
			}
		});
		int sloped = server.computeOnServer(srv -> {
			int n = 0;
			for (List<BlockPos> run : runs) {
				for (BlockPos p : run) {
					n += srv.overworld().getBlockState(p).getValue(BeltConveyorBlock.SLOPED) ? 1 : 0;
				}
			}
			return n;
		});
		System.out.println("[tailings-test] belt_grade: " + sloped + " sloped blocks");
		require(sloped > 60, "the runs should be graded, got " + sloped + " sloped blocks");
		server.runCommand("weather clear");
		context.runOnClient(client -> {
			if (!client.gui.hud.isHidden()) {
				client.gui.hud.toggle();
			}
		});
		look(server, o, -6.5, 3.5, 6, 0.5, 3.5, 6);
		gradeStill(context, "belt-grade-1in1-side");
		look(server, o, -4.5, 9, -3, 0.5, 3, 7);
		gradeStill(context, "belt-grade-1in1-along");
		look(server, o, 5, 3.5, 10.5, 12.5, 3, 10.5);
		gradeStill(context, "belt-grade-1in3-side");
		look(server, o, 8, 7, -4, 12.5, 3, 9);
		gradeStill(context, "belt-grade-1in3-along");
		look(server, o, 14, 8, -10, 24, 2, 14);
		gradeStill(context, "belt-grade-overview");
		look(server, o, 28, 8, 4, 44.5, 6, 20);
		gradeStill(context, "belt-grade-incline");
		look(server, o, 38, 2.5, 14, 44.5, 5, 17);
		gradeStill(context, "belt-grade-incline-close");
		context.runOnClient(client -> {
			if (client.gui.hud.isHidden()) {
				client.gui.hud.toggle();
			}
		});
	}

	private static BlockState belt(Direction.Axis axis) {
		return TailingsBlocks.BELT_CONVEYOR.defaultBlockState().setValue(BeltConveyorBlock.AXIS, axis);
	}

	private static void pipe(ServerLevel level, BlockPos... at) {
		Block steel = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("wildcatter", "gas_line"));
		for (BlockPos pos : at) {
			level.setBlock(pos, steel.defaultBlockState(), Block.UPDATE_ALL);
		}
	}

	/** The crushing circuit running on copper ore, its parts laid out as crushing-circuit.md's game test has them. */
	private void crushing(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		BlockPos o = new BlockPos(0, y + 3, 340);
		PlantBlockEntity[][] parts = new PlantBlockEntity[1][];
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			// every part fed only through its feed face (crushing-circuit.md, "Nozzles and faces"); the NeoForge scene crushing_circuit has the same layout
			PlantBlockEntity jaw = plant(level, Machine.JAW, o);
			PlantBlockEntity grizzly = plant(level, Machine.GRIZZLY, o.offset(0, 4, 0));
			PlantBlockEntity screen = plant(level, Machine.SCREEN, o.offset(5, 0, 4));
			PlantBlockEntity cone = plant(level, Machine.CONE, o.offset(5, 0, 14));
			PlantBlockEntity mill = plant(level, Machine.BALL_MILL, o.offset(9, -2, 4));
			PlantBlockEntity cyclone = plant(level, Machine.CYCLONE, o.offset(13, -2, 6));
			PlantBlockEntity bypassDrive = plant(level, Machine.CONVEYOR_DRIVE, o.offset(3, 3, 3));
			PlantBlockEntity jawDrive = plant(level, Machine.CONVEYOR_DRIVE, o.offset(7, 3, 3));
			PlantBlockEntity oversizeDrive = plant(level, Machine.CONVEYOR_DRIVE, o.offset(6, 4, 15));
			PlantBlockEntity sandDrive = plant(level, Machine.CONVEYOR_DRIVE, o.offset(11, 2, 4));
			// the jaw's discharge up over the screen's north end; the sand off its east face over the mill's north end
			for (BlockPos at : new BlockPos[] {o.offset(0, 0, 4), o.offset(1, 0, 4), o.offset(2, 0, 4), o.offset(3, 1, 4), o.offset(4, 2, 4), o.offset(5, 3, 4), o.offset(6, 3, 4),
					o.offset(8, 2, 5), o.offset(9, 2, 5), o.offset(10, 2, 5)}) {
				level.setBlock(at, belt(Direction.Axis.X), Block.UPDATE_ALL);
			}
			// the grizzly's undersize down onto the jaw's belt; the screen's oversize up over the cone
			for (BlockPos at : new BlockPos[] {o.offset(3, 4, 1), o.offset(3, 3, 2), o.offset(3, 2, 3),
					o.offset(6, 0, 10), o.offset(6, 1, 11), o.offset(6, 2, 12), o.offset(6, 3, 13), o.offset(6, 4, 14)}) {
				level.setBlock(at, belt(Direction.Axis.Z), Block.UPDATE_ALL);
			}
			pipe(level, o.offset(12, -2, 10), o.offset(13, -2, 10), o.offset(14, -2, 10), o.offset(15, -2, 10), o.offset(15, -2, 9), o.offset(15, -2, 8),
					o.offset(15, -2, 7), o.offset(15, -2, 6), o.offset(15, -2, 5), o.offset(14, -2, 5));
			for (PlantBlockEntity part : new PlantBlockEntity[] {jaw, screen, cone, bypassDrive, jawDrive, oversizeDrive, sandDrive, mill, cyclone}) {
				part.forceRunning();
			}
			parts[0] = new PlantBlockEntity[] {grizzly, jaw, screen, cone, mill, cyclone};
		});
		server.runCommand("tp @p 22 " + (y + 12) + " 362 135 25");
		context.waitTicks(40);
		Filming film = film(context, world, "crushing");
		context.takeScreenshot("tailings-crushing-built");
		for (int t = 0; t < 30; t++) {
			int second = t;
			server.runOnServer(srv -> {
				PlantBlockEntity[] p = parts[0];
				p[4].addWater(1000);
				p[5].addWater(1000);
				if (second % 4 == 0) {
					p[0].offer(new ItemStack(Blocks.COPPER_ORE));
				}
				if (second % 5 == 0) {
					System.out.println("[tailings-test] crushing: jaw " + p[1].status() + "; screen " + p[2].status() + "; cone " + p[3].status() + "; mill " + p[4].status()
							+ "; cyclone " + p[5].status() + "; fines " + p[5].out().held(Product.FINES_SLURRY) + " kg");
				}
			});
			context.waitTicks(20);
			if (t == 15) {
				context.takeScreenshot("tailings-crushing-running");
			}
		}
		context.takeScreenshot("tailings-crushing-end");
		film.stop();
		heard("crushing", "tailings:jaw_crusher", "tailings:vibrating_screen", "tailings:ball_mill", "tailings:belt_conveyor", "tailings:slurry_rush");
	}

	/** Fines slurry through the conditioner, the bank with its blower, thickener and filter to ingots, and the tails to the pond. */
	private void flotation(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		BlockPos o = new BlockPos(60, y + 1, 340);
		PlantBlockEntity[][] parts = new PlantBlockEntity[1][];
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			// the assay counts metal in kg: the block's four copper ingots are 400 kg
			double copper = Rock.COPPER.contained(Mineral.COPPER).doubleValue() * Mineral.COPPER.kgPerUnit();
			PlantBlockEntity source = plant(level, Machine.CYCLONE, o);
			source.out().offer(Product.FINES_SLURRY, 1200, SlurryAssay.of(java.util.Map.of("minecraft:copper_ingot", copper / 1200)));
			pipe(level, o.offset(0, 0, 2), o.offset(1, 0, 2));
			PlantBlockEntity tank = plant(level, Machine.CONDITIONER, o.offset(0, 0, 3));
			pipe(level, o.offset(0, 0, 6));
			PlantBlockEntity bank = plant(level, Machine.FLOTATION_BANK, o.offset(0, 0, 7));
			PlantBlockEntity blower = plant(level, Machine.BLOWER, o.offset(7, 0, 7));
			pipe(level, o.offset(6, 0, 20));
			PlantBlockEntity thickener = plant(level, Machine.THICKENER, o.offset(6, 0, 21));
			pipe(level, o.offset(6, 0, 29));
			PlantBlockEntity filter = plant(level, Machine.FILTER, o.offset(6, 0, 30));
			pipe(level, o.offset(0, 0, 20), o.offset(0, 0, 21));
			PlantBlockEntity pond = plant(level, Machine.TAILINGS_POND, o.offset(0, 0, 22));
			for (PlantBlockEntity part : new PlantBlockEntity[] {tank, bank, blower, thickener, filter}) {
				part.forceRunning();
			}
			for (Reagent reagent : new Reagent[] {Reagent.LIME, Reagent.XANTHATE, Reagent.MIBC}) {
				tank.offer(new ItemStack(BuiltInRegistries.ITEM.getValue(Tailings.id(reagent.id()))));
			}
			parts[0] = new PlantBlockEntity[] {tank, bank, thickener, filter, pond};
		});
		server.runCommand("tp @p 85 " + (y + 15) + " 358 90 30");
		context.waitTicks(40);
		Filming film = film(context, world, "flotation");
		context.takeScreenshot("tailings-flotation-built");
		for (int t = 0; t < 30; t++) {
			int second = t;
			context.waitTicks(20);
			server.runOnServer(srv -> {
				if (second % 5 == 0) {
					PlantBlockEntity[] p = parts[0];
					System.out.println("[tailings-test] flotation: tank " + p[0].status() + "; bank " + p[1].status() + "; thickener " + p[2].status() + "; filter " + p[3].status()
							+ " paid " + p[3].countIn(new int[] {1, 2}, new ItemStack(Items.COPPER_INGOT)) + "; pond " + p[4].status());
				}
			});
			if (t == 15) {
				context.takeScreenshot("tailings-flotation-running");
			}
		}
		context.takeScreenshot("tailings-flotation-end");
		film.stop();
		heard("flotation", "tailings:agitator", "wildcatter:fan", "wildcatter:motor_hum", "tailings:pressure_filter");
	}

	/** Phase 4: a block's last quarter of copper through the scavengers, regrind, cleaners, leach, wash and cells (full-recovery.md). */
	private void recovery(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		BlockPos o = new BlockPos(120, y + 1, 400);
		PlantBlockEntity[][] parts = new PlantBlockEntity[1][];
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			PlantBlockEntity source = plant(level, Machine.FLOTATION_BANK, o.offset(3, 0, 0));
			source.out().offer(Product.TAILS_SLURRY, 800, SlurryAssay.of(java.util.Map.of("minecraft:copper_ingot", 2 * Mineral.COPPER.kgPerUnit() / 800)));
			pipe(level, o.offset(3, 0, 13));
			PlantBlockEntity scavenger = plant(level, Machine.SCAVENGER_BANK, o.offset(3, 0, 14));
			PlantBlockEntity blower = plant(level, Machine.BLOWER, o.offset(1, 0, 15));
			pipe(level, o.offset(7, 0, 23), o.offset(8, 0, 23), o.offset(9, 0, 23), o.offset(10, 0, 23), o.offset(11, 0, 23), o.offset(12, 0, 23));
			PlantBlockEntity regrind = plant(level, Machine.REGRIND_MILL, o.offset(12, 0, 24));
			pipe(level, o.offset(12, 0, 29));
			PlantBlockEntity cleaner = plant(level, Machine.CLEANER_BANK, o.offset(12, 0, 30));
			pipe(level, o.offset(12, 0, 36));
			PlantBlockEntity thickener = plant(level, Machine.THICKENER, o.offset(12, 0, 37));
			pipe(level, o.offset(12, 0, 45));
			PlantBlockEntity filter = plant(level, Machine.FILTER, o.offset(12, 0, 46));
			pipe(level, o.offset(3, 0, 23));
			PlantBlockEntity leach = plant(level, Machine.LEACH_TANK, o.offset(1, 0, 24));
			part(level, BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("wildcatter", "stock_tank")), o.offset(7, 0, 25));
			((dev.wildcatter.block.StorageTankBlockEntity) level.getBlockEntity(o.offset(7, 0, 25))).testFill(Product.SULFURIC_ACID, 5000);
			pipe(level, o.offset(6, 0, 26), o.offset(3, 0, 29));
			PlantBlockEntity ccd = plant(level, Machine.CCD_THICKENER, o.offset(0, 0, 30));
			pipe(level, o.offset(11, 0, 42));
			PlantBlockEntity cells = plant(level, Machine.ELECTROWINNING_BANK, o.offset(7, 0, 43));
			pipe(level, o.offset(0, 0, 42));
			PlantBlockEntity pond = plant(level, Machine.TAILINGS_POND, o.offset(0, 0, 43));
			for (PlantBlockEntity one : new PlantBlockEntity[] {scavenger, blower, regrind, cleaner, thickener, filter, leach, ccd, cells}) {
				one.forceRunning();
			}
			parts[0] = new PlantBlockEntity[] {scavenger, leach, ccd, filter, cells, pond};
		});
		server.runCommand("tp @p " + (o.getX() + 34) + " " + (o.getY() + 24) + " " + (o.getZ() + 24) + " 90 35");
		context.waitTicks(40);
		Filming film = film(context, world, "recovery");
		context.takeScreenshot("tailings-recovery-built");
		for (int t = 0; t < 30; t++) {
			context.waitTicks(20);
			if (t % 5 == 0) {
				server.runOnServer(srv -> System.out.println("[tailings-test] recovery: scavenger " + parts[0][0].status() + "; leach " + parts[0][1].status() + "; wash " + parts[0][2].status() + "; filter " + parts[0][3].status() + "; cells " + parts[0][4].status()));
			}
		}
		context.takeScreenshot("tailings-recovery-end");
		film.stop();
		var nugget = dev.wildcatter.tailings.block.Feeds.stack(Mineral.COPPER.nuggetId(), 1);
		int cells = server.computeOnServer(srv -> parts[0][4].countIn(new int[] {1, 2}, nugget) + 9 * parts[0][4].countIn(new int[] {1, 2}, new ItemStack(Items.COPPER_INGOT)));
		require(cells > 0, "the cells should plate copper");
		heard("recovery", "tailings:agitator");
	}

	/** selective-flotation.md: lead off the first bank, zinc off the second, each through its own filter. Force-run, as the other part films. */
	private void selective(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		BlockPos o = new BlockPos(180, y + 1, 400);
		PlantBlockEntity[][] parts = new PlantBlockEntity[1][];
		Mineral lead = Mineral.GALENA, zinc = Mineral.SPHALERITE;
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			double kg = 1500;
			PlantBlockEntity tank = plant(level, Machine.CONDITIONER, o.offset(0, 0, 3));
			tank.back().offer(Product.FINES_SLURRY, kg, SlurryAssay.of(java.util.Map.of(lead.mineralItemId(), 72.0 * 3 / kg, zinc.mineralItemId(), 250.0 * 3 / kg)));
			tank.toggleSelective();
			pipe(level, o.offset(0, 0, 6));
			PlantBlockEntity one = plant(level, Machine.FLOTATION_BANK, o.offset(0, 0, 7));
			PlantBlockEntity blowerOne = plant(level, Machine.BLOWER, o.offset(7, 0, 7));
			pipe(level, o.offset(6, 0, 20), o.offset(7, 0, 20), o.offset(8, 0, 20), o.offset(9, 0, 20));
			PlantBlockEntity thickenerOne = plant(level, Machine.THICKENER, o.offset(9, 0, 21));
			pipe(level, o.offset(9, 0, 29));
			PlantBlockEntity filterOne = plant(level, Machine.FILTER, o.offset(9, 0, 30));
			pipe(level, o.offset(0, 0, 20));
			PlantBlockEntity activation = plant(level, Machine.ACTIVATION_TANK, o.offset(0, 0, 21));
			pipe(level, o.offset(0, 0, 24));
			PlantBlockEntity two = plant(level, Machine.FLOTATION_BANK, o.offset(0, 0, 25));
			PlantBlockEntity blowerTwo = plant(level, Machine.BLOWER, o.offset(7, 0, 25));
			pipe(level, o.offset(6, 0, 38));
			PlantBlockEntity thickenerTwo = plant(level, Machine.THICKENER, o.offset(6, 0, 39));
			pipe(level, o.offset(6, 0, 47));
			PlantBlockEntity filterTwo = plant(level, Machine.FILTER, o.offset(6, 0, 48));
			pipe(level, o.offset(0, 0, 38));
			plant(level, Machine.TAILINGS_POND, o.offset(0, 0, 39));
			for (PlantBlockEntity part : new PlantBlockEntity[] {tank, one, blowerOne, thickenerOne, filterOne, activation, two, blowerTwo, thickenerTwo, filterTwo}) {
				part.forceRunning();
			}
			for (Reagent reagent : java.util.List.of(Reagent.LIME, Reagent.XANTHATE, Reagent.MIBC, Reagent.ZINC_SULFATE)) {
				tank.offer(new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(reagent.itemId()))));
			}
			for (Reagent reagent : java.util.List.of(Reagent.LIME, Reagent.XANTHATE, Reagent.MIBC, Reagent.COPPER_SULFATE)) {
				activation.offer(new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(reagent.itemId()))));
			}
			parts[0] = new PlantBlockEntity[] {tank, one, activation, two, filterOne, filterTwo};
		});
		server.runCommand("tp @p " + (o.getX() + 30) + " " + (o.getY() + 26) + " " + (o.getZ() + 26) + " 90 40");
		context.waitTicks(40);
		Filming film = film(context, world, "selective");
		context.takeScreenshot("tailings-selective-built");
		for (int t = 0; t < 40; t++) {
			context.waitTicks(20);
			if (t % 5 == 0) {
				server.runOnServer(srv -> System.out.println("[tailings-test] selective: tank " + parts[0][0].status() + "; lead " + parts[0][4].status() + "; activation " + parts[0][2].status() + "; zinc " + parts[0][5].status()));
			}
		}
		context.takeScreenshot("tailings-selective-end");
		film.stop();
		// nine nuggets pack into the ladder's item, so both count
		java.util.function.BiFunction<PlantBlockEntity, Mineral, Integer> paid = (filter, mineral) -> filter.countIn(new int[] {1, 2}, dev.wildcatter.tailings.block.Feeds.stack(mineral.nuggetId(), 1))
				+ 9 * filter.countIn(new int[] {1, 2}, dev.wildcatter.tailings.block.Feeds.stack(mineral.phaseOneProductId(), 1));
		int[] pay = server.computeOnServer(srv -> new int[] {paid.apply(parts[0][4], lead), paid.apply(parts[0][5], zinc), paid.apply(parts[0][4], zinc), paid.apply(parts[0][5], lead)});
		System.out.println("[tailings-test] selective paid: lead filter " + pay[0] + " lead, " + pay[2] + " zinc; zinc filter " + pay[1] + " zinc, " + pay[3] + " lead (nuggets)");
		require(pay[0] > 0, "the first filter should pay lead");
		require(pay[1] > 0, "the second filter should pay zinc");
		require(pay[2] == 0, "no zinc through the lead filter");
		require(pay[3] == 0, "no lead floats a second time");
		heard("selective", "tailings:agitator");
	}

	/** Tin slurry over the spiral bank: half its tin to the filter, the rest on (gravity-circuit.md). */
	private void spirals(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		BlockPos o = new BlockPos(60, y + 1, 400);
		PlantBlockEntity[][] parts = new PlantBlockEntity[1][];
		Mineral tin = Mineral.CASSITERITE;
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			PlantBlockEntity source = plant(level, Machine.CYCLONE, o);
			source.out().offer(Product.FINES_SLURRY, 800, SlurryAssay.of(java.util.Map.of(tin.mineralItemId(), tin.itemAmount().doubleValue() * 2 / 400)));
			pipe(level, o.offset(0, 0, 2), o.offset(1, 0, 2));
			PlantBlockEntity bank = plant(level, Machine.SPIRAL_BANK, o.offset(0, 0, 3));
			pipe(level, o.offset(0, 0, 9));
			PlantBlockEntity pond = plant(level, Machine.TAILINGS_POND, o.offset(0, 0, 10));
			pipe(level, o.offset(3, 0, 9), o.offset(4, 0, 9), o.offset(5, 0, 9), o.offset(6, 0, 9), o.offset(7, 0, 9));
			PlantBlockEntity thickener = plant(level, Machine.THICKENER, o.offset(7, 0, 10));
			pipe(level, o.offset(7, 0, 18));
			PlantBlockEntity filter = plant(level, Machine.FILTER, o.offset(7, 0, 19));
			for (PlantBlockEntity part : new PlantBlockEntity[] {bank, thickener, filter}) {
				part.forceRunning();
			}
			parts[0] = new PlantBlockEntity[] {bank, thickener, filter, pond};
		});
		server.runCommand("tp @p " + (o.getX() + 14) + " " + (o.getY() + 9) + " " + (o.getZ() + 2) + " 120 28");
		context.waitTicks(40);
		Filming film = film(context, world, "spirals");
		context.takeScreenshot("tailings-spirals-built");
		for (int t = 0; t < 30; t++) {
			context.waitTicks(20);
			if (t % 5 == 0) {
				server.runOnServer(srv -> System.out.println("[tailings-test] spirals: " + parts[0][0].status() + "; thickener " + parts[0][1].status() + "; filter " + parts[0][2].inspect().getString()));
			}
		}
		context.takeScreenshot("tailings-spirals-end");
		film.stop();
		int paid = server.computeOnServer(srv -> parts[0][2].countIn(new int[] {1, 2}, dev.wildcatter.tailings.block.Feeds.stack(tin.phaseOneProductId(), 1)));
		require(paid == 2, "the spirals should pay half the tin: two items, got " + paid);
		heard("spirals", "tailings:slurry_rush", "tailings:pressure_filter");
	}

	/** The pocket, its feeder, the sorter and bins under one rail. Returns the parts: feeder, sorter, ore bin, waste bin. */
	private static PlantBlockEntity[] dumpStation(ServerLevel level, BlockPos rail) {
		part(level, TailingsBlocks.DUMP_POCKET, rail.offset(-1, -3, 0));
		part(level, TailingsBlocks.DUMP_RAMP, rail.offset(1, 0, 0));
		PlantBlockEntity feeder = plant(level, Machine.APRON_FEEDER, rail.offset(-1, -3, 3));
		PlantBlockEntity sorter = plant(level, Machine.ORE_SORTER, rail.offset(-2, -3, 7));
		PlantBlockEntity oreBin = plant(level, Machine.ORE_BIN, rail.offset(1, -3, 7));
		PlantBlockEntity wasteBin = plant(level, Machine.ORE_BIN, rail.offset(-2, -3, 10));
		feeder.forceRunning();
		sorter.forceRunning();
		sorter.setSide(Direction.EAST, new ItemStack(Blocks.COPPER_ORE));
		sorter.setWasteSide(Direction.SOUTH);
		return new PlantBlockEntity[] {feeder, sorter, oreBin, wasteBin};
	}

	/**
	 * L2 and L3 (battery-locomotive.md, bottom-dump-cars.md): a battery locomotive leaves its charger on a branch with no rectifier,
	 * pulling four bottom-dump cars of copper ore and cobble, and drops each car's load on the move through its doors over a track
	 * grizzly into the pocket under the track; the cam rail opens the doors and the closing ramp shuts them.
	 */
	private void batteryBottomDump(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		int x = 200, z0 = 900, ry = y + 5;
		MineVehicleEntity[] train = new MineVehicleEntity[5];
		dev.wildcatter.tailings.block.DumpBlockEntity[] pocket = new dev.wildcatter.tailings.block.DumpBlockEntity[1];
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			BlockState rail = TailingsBlocks.MINE_RAIL.defaultBlockState().setValue(MineRailBlock.FACING, Direction.NORTH);
			for (int z = -2; z <= 56; z++) {
				level.setBlock(new BlockPos(x, ry - 1, z0 + z), Blocks.GRAVEL.defaultBlockState(), Block.UPDATE_ALL);
				level.setBlock(new BlockPos(x, ry, z0 + z), rail, Block.UPDATE_ALL);
			}
			// the track grizzly under the rails from z 12 to 15, the cam rail beside it, the pocket under it turned along the track
			for (int k = 0; k < 4; k++) {
				level.setBlock(new BlockPos(x, ry - 1, z0 + 12 + k), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
			}
			part(level, TailingsBlocks.TRACK_GRIZZLY, new BlockPos(x, ry - 1, z0 + 12));
			part(level, TailingsBlocks.DUMP_CAM_RAIL, new BlockPos(x + 1, ry, z0 + 12));
			BlockPos pocketAt = new BlockPos(x + 1, ry - 4, z0 + 12);
			level.setBlock(pocketAt, TailingsBlocks.DUMP_POCKET.defaultBlockState().setValue(BigPartBlock.FACING, Direction.EAST), Block.UPDATE_ALL);
			BigParts.grow(level, pocketAt, level.getBlockState(pocketAt));
			pocket[0] = (dev.wildcatter.tailings.block.DumpBlockEntity) level.getBlockEntity(pocketAt);
			for (int k = 0; k < 4; k++) {
				level.setBlock(new BlockPos(x, ry, z0 + 12 + k), rail, Block.UPDATE_ALL);
			}
			// the charging bay at the far end: the charger on a wall beside the track
			for (int yy = 0; yy < 3; yy++) {
				for (int z = 41; z <= 44; z++) {
					level.setBlock(new BlockPos(x - 4, ry + yy, z0 + z), Blocks.STONE_BRICKS.defaultBlockState(), Block.UPDATE_ALL);
				}
			}
			part(level, TailingsBlocks.BATTERY_CHARGER, new BlockPos(x - 3, ry, z0 + 42));   // 2 m wide, clear of the track
			System.out.println("[tailings-test] battery_bottom_dump station: rail " + level.getBlockState(new BlockPos(x, ry, z0 + 13)) + "; under " + level.getBlockState(new BlockPos(x, ry - 1, z0 + 13))
					+ "; pocket " + level.getBlockState(new BlockPos(x, ry - 2, z0 + 13)) + "; cam " + level.getBlockState(new BlockPos(x + 1, ry, z0 + 13))
					+ "; finds " + dev.wildcatter.tailings.block.DumpBlockEntity.grizzlyUnder(level, new BlockPos(x, ry, z0 + 13)));
		});
		server.runCommand("tp @p " + (x + 8) + " " + (ry + 3) + " " + (z0 + 38) + " 90 15");
		context.waitTicks(40);
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			train[0] = MineVehicleEntity.placeLocomotive(level, new BlockPos(x, ry, z0 + 38), Heading.NORTH, dev.wildcatter.tailings.TailingsEntities.BATTERY_LOCOMOTIVE);
			train[0].setBatteryWh(dev.wildcatter.tailings.haul.Battery.USABLE_WH * 0.9);
			String[] loads = {"minecraft:copper_ore", "minecraft:cobblestone", "minecraft:copper_ore", "minecraft:cobblestone"};
			for (int i = 0; i < 4; i++) {
				double slot = z0 + 38.5 + dev.wildcatter.tailings.haul.Haul.carOffset(i);
				train[i + 1] = MineVehicleEntity.placeCar(level, new BlockPos(x, ry, (int) Math.floor(slot)), Heading.NORTH, dev.wildcatter.tailings.TailingsEntities.BOTTOM_DUMP_CAR);
				train[i + 1].load().add(loads[i], 320);
				train[i + 1].refreshLoad();
			}
			train[0].setRunning(false);
		});
		Filming film = film(context, world, "battery_bottom_dump");
		context.takeScreenshot("tailings-battery-bay");
		context.waitTicks(30);
		server.runOnServer(srv -> train[0].setRunning(true));
		boolean shot = false;
		for (int t = 0; t < 150; t++) {
			context.waitTicks(5);
			double z = server.computeOnServer(srv -> train[0].getZ());
			if (t > 20 && server.computeOnServer(srv -> java.util.Arrays.stream(train, 1, 5).allMatch(c -> c.load().total() == 0 && !c.doorsOpen()))) {
				context.waitTicks(30);
				break;
			}
			// follow the train until its locomotive is past the grizzly, then hold on the grizzly while the cars cross it
			int camZ = (int) Math.max(z0 + 14, z + 4);
			server.runCommand("tp @p " + (x + 8) + " " + (ry + 3) + " " + camZ + " 90 15");
			boolean open = server.computeOnServer(srv -> java.util.Arrays.stream(train, 1, 5).anyMatch(MineVehicleEntity::doorsOpen));
			if (open && !shot) {
				context.takeScreenshot("tailings-bottom-dump-doors");
				shot = true;
			}
			if (t % 10 == 0) {
				server.runOnServer(srv -> System.out.println("[tailings-test] battery_bottom_dump: " + train[0].status() + "; cars "
						+ java.util.Arrays.stream(train, 1, 5).map(c -> c.load().total() + (c.doorsOpen() ? " open" : "")).toList() + "; pocket " + pocket[0].pocket()));
			}
		}
		context.takeScreenshot("tailings-bottom-dump-end");
		film.stop();
		int left = server.computeOnServer(srv -> java.util.Arrays.stream(train, 1, 5).mapToInt(c -> c.load().total()).sum());
		require(left == 0, "every bottom-dump car should drop its load over the grizzly, " + left + " left");
		heard("battery_bottom_dump", "tailings:mine_locomotive", "tailings:muck_tip");
	}

	/**
	 * L4 (shaft-and-hoist.md): a headframe over a 40 m shaft, cut away on its east side so the shaft shows, the hoist house behind it,
	 * the measuring flask at the bottom and the headframe bin at the top. The two skips wind in balance: the loaded one comes up, dumps
	 * into the bin, and goes back down as the other comes up loaded.
	 */
	private void shaftHoist(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		int x0 = 300, z0 = 1200, depth = 40;
		// the test world is flat near the bottom of the world: the collar goes high enough that the shaft's floor is above it
		int collar = server.computeOnServer(srv -> Math.max(srv.overworld().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0 + 4, z0 + 4),
				srv.overworld().getMinY() + depth + 3));
		PlantBlockEntity[] parts = new PlantBlockEntity[4];
		dev.wildcatter.tailings.entity.ShaftSkipEntity[] skips = new dev.wildcatter.tailings.entity.ShaftSkipEntity[2];
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			// a level yard over it all, and the shaft: its 5 x 5 down to the flask, and the ground east of it cut away to show it
			for (int x = x0 - 8; x <= x0 + 30; x++) {
				for (int z = z0 - 8; z <= z0 + 34; z++) {
					level.setBlock(new BlockPos(x, collar - 1, z), Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
					for (int yy = collar; yy < collar + 34; yy++) {
						level.setBlock(new BlockPos(x, yy, z), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
					}
				}
			}
			// solid rock under the yard, down to the shaft's floor (the flat world's ground may be thinner than the shaft is deep)
			for (int yy = collar - depth - 1; yy < collar - 1; yy++) {
				for (int x = x0 - 8; x <= x0 + 30; x++) {
					for (int z = z0 - 8; z <= z0 + 34; z++) {
						level.setBlock(new BlockPos(x, yy, z), Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
					}
				}
			}
			for (int yy = collar - depth - 1; yy < collar; yy++) {
				for (int x = x0 + 2; x <= x0 + 30; x++) {
					for (int z = z0 - 8; z <= z0 + 14; z++) {
						boolean shaft = x <= x0 + 6 && z >= z0 + 2 && z <= z0 + 6;
						boolean cut = x >= x0 + 7 && yy < collar - 2;
						BlockState to = yy == collar - depth - 1 && (cut || shaft) ? Blocks.STONE.defaultBlockState()
								: shaft || cut ? Blocks.AIR.defaultBlockState() : null;
						if (to != null) {
							level.setBlock(new BlockPos(x, yy, z), to, Block.UPDATE_CLIENTS);
						}
					}
				}
			}
			parts[0] = plant(level, Machine.HEADFRAME, new BlockPos(x0, collar, z0));
			parts[1] = plant(level, Machine.HEADFRAME_BIN, new BlockPos(x0 + 2, collar, z0 - 4));
			parts[2] = plant(level, Machine.HOIST_HOUSE, new BlockPos(x0, collar, z0 + 20));
			parts[3] = plant(level, Machine.MEASURING_FLASK, new BlockPos(x0 + 7, collar - depth, z0 + 4));
			parts[2].forceRunning();
			var frame = dev.wildcatter.tailings.block.ShaftLayout.Frame.of(parts[0]);
			skips[0] = dev.wildcatter.tailings.entity.ShaftSkipEntity.hang(level, frame);
			skips[1] = dev.wildcatter.tailings.entity.ShaftSkipEntity.hang(level, frame);
			parts[3].made().add(Rock.GRANITE, null, 2700);
		});
		server.runCommand("tp @p " + (x0 + 30) + " " + (collar + 6) + " " + (z0 + 4) + " 90 10");
		context.waitTicks(60);
		Filming film = film(context, world, "shaft_hoist");
		context.takeScreenshot("tailings-shaft-collar");
		boolean shotMid = false;
		int lastDumps = 0;
		for (int t = 0; t < 260; t++) {
			context.waitTicks(5);
			server.runOnServer(srv -> {
				if (parts[3].made().isEmpty()) {
					parts[3].made().add(Rock.GRANITE, null, 2700);
				}
			});
			// follow the skip coming up loaded, from the cutaway's side
			double[] at = server.computeOnServer(srv -> {
				var w = parts[2].winder();
				int up = w.winding() ? w.bottom() : w.top();
				return new double[] {skips[up].getY(), w.speed(), w.dumps()};
			});
			int camY = (int) Math.round(Math.min(collar + 22, Math.max(collar - depth + 4, at[0] + 2)));
			server.runCommand("tp @p " + (x0 + 24) + " " + camY + " " + (z0 + 4) + " 90 8");
			if (!shotMid && at[1] > 4) {
				context.takeScreenshot("tailings-shaft-winding");
				shotMid = true;
			}
			if (t % 20 == 0) {
				server.runOnServer(srv -> System.out.println("[tailings-test] shaft_hoist: " + parts[2].status() + "; bin " + parts[1].hold().total() + " kg; flask " + parts[3].hold().total()));
			}
			if ((int) at[2] > lastDumps) {
				lastDumps = (int) at[2];
				context.takeScreenshot("tailings-shaft-dump-" + lastDumps);
			}
			if (lastDumps >= 2) {
				context.waitTicks(40);
				break;
			}
		}
		server.runCommand("tp @p " + (x0 + 26) + " " + (collar + 18) + " " + (z0 + 30) + " 135 20");
		context.waitTicks(60);
		context.takeScreenshot("tailings-shaft-end");
		film.stop();
		int dumps = server.computeOnServer(srv -> parts[2].winder().dumps());
		require(dumps >= 2, "the skips should dump twice into the headframe bin, got " + dumps);
	}

	/** A train tips a car of copper ore and a car of cobble on the move, and the sorter splits them to their bins. */
	private void dump(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		BlockPos rail = new BlockPos(120, y + 4, 346);
		PlantBlockEntity[][] parts = new PlantBlockEntity[1][];
		MineVehicleEntity[] cars = new MineVehicleEntity[3];
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			BlockState track = TailingsBlocks.MINE_RAIL.defaultBlockState().setValue(MineRailBlock.FACING, Direction.NORTH);
			for (int z = -6; z <= 9; z++) {
				level.setBlock(rail.offset(0, 0, z), track, Block.UPDATE_ALL);
			}
			part(level, TailingsBlocks.TRACTION_RECTIFIER, rail.offset(-2, 0, -4));
			((RectifierBlockEntity) level.getBlockEntity(rail.offset(-2, 0, -4))).forceRunning();
			parts[0] = dumpStation(level, rail);
		});
		server.runCommand("tp @p " + (rail.getX() + 13) + " " + (rail.getY() + 4) + " " + (rail.getZ() + 3) + " 90 15");
		context.waitTicks(30);
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			cars[0] = MineVehicleEntity.placeLocomotive(level, rail.offset(0, 0, 3), Heading.NORTH);
			cars[1] = MineVehicleEntity.placeCar(level, rail.offset(0, 0, 6), Heading.NORTH);
			cars[2] = MineVehicleEntity.placeCar(level, rail.offset(0, 0, 8), Heading.NORTH);
			cars[1].load().add("minecraft:copper_ore", 64);
			cars[2].load().add("minecraft:cobblestone", 64);
			cars[1].refreshLoad();
			cars[2].refreshLoad();
		});
		Filming film = film(context, world, "dump");
		context.takeScreenshot("tailings-dump-built");
		for (int t = 0; t < 30; t++) {
			int second = t;
			context.waitTicks(20);
			server.runOnServer(srv -> {
				if (second % 5 == 0) {
					PlantBlockEntity[] p = parts[0];
					System.out.println("[tailings-test] dump: train " + cars[0].status() + " cars " + cars[1].load().total() + "," + cars[2].load().total() + "; feeder " + p[0].status() + "; sorter " + p[1].status()
							+ "; ore bin " + p[2].binned() + "; waste bin " + p[3].binned());
				}
			});
			if (t == 10) {
				context.takeScreenshot("tailings-dump-tipping");
			}
		}
		context.takeScreenshot("tailings-dump-end");
		film.stop();
		heard("dump", "tailings:mine_locomotive", "tailings:muck_tip", "tailings:apron_feeder", "tailings:ore_sorter", "tailings:car_couple");
	}

	/**
	 * The open pit, P1 (open-pit.md): the player sits in the wheel loader and loads a haul truck from a face of broken rock with the
	 * jump key, then drives the truck back to the truck dump's bumper with the movement keys and tips it into the hopper, which the
	 * apron feeder draws to the sorter's bin. A second truck tips sand on the ground, where it settles. Passes are a quarter of their
	 * real 40 s, so the film stays short.
	 */
	private void pit(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		BlockPos b = new BlockPos(40, y + 8, 600);   // a raised pad: the hopper's cut goes 7 below it, past a flat world's floor
		dev.wildcatter.tailings.entity.PitVehicleEntity[] v = new dev.wildcatter.tailings.entity.PitVehicleEntity[3];
		dev.wildcatter.tailings.block.DumpBlockEntity[] hopper = new dev.wildcatter.tailings.block.DumpBlockEntity[1];
		PlantBlockEntity[] plant = new PlantBlockEntity[3];
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			// a flat stone pad, cleared above
			for (int x = -12; x <= 44; x++) {
				for (int z = -12; z <= 60; z++) {
					for (int yy = -8; yy <= 14; yy++) {
						level.setBlock(b.offset(x, yy, z), (yy < 0 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), Block.UPDATE_CLIENTS);
					}
				}
			}
			// the truck dump in an open cut: the hopper under the pad's edge, its wall and bumper, the feeder, sorter and bin
			for (int x = 2; x <= 17; x++) {
				for (int z = -9; z <= 9; z++) {
					for (int yy = -7; yy <= -1; yy++) {
						level.setBlock(b.offset(x, yy, z), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
					}
				}
			}
			part(level, TailingsBlocks.PIT_HOPPER, b.offset(5, -6, 4));
			part(level, TailingsBlocks.TRUCK_DUMP_WALL, b.offset(4, -3, 10));
			part(level, TailingsBlocks.plantBlock(Machine.APRON_FEEDER), b.offset(8, -6, 0));
			part(level, TailingsBlocks.plantBlock(Machine.ORE_SORTER), b.offset(7, -6, -3));
			part(level, TailingsBlocks.plantBlock(Machine.ORE_BIN), b.offset(7, -6, -6));
			hopper[0] = (dev.wildcatter.tailings.block.DumpBlockEntity) level.getBlockEntity(b.offset(5, -6, 4));
			plant[0] = (PlantBlockEntity) level.getBlockEntity(b.offset(8, -6, 0));
			plant[1] = (PlantBlockEntity) level.getBlockEntity(b.offset(7, -6, -3));
			plant[2] = (PlantBlockEntity) level.getBlockEntity(b.offset(7, -6, -6));
			plant[1].setWasteSide(Direction.NORTH);
			plant[0].forceRunning();
			plant[1].forceRunning();
			// a face of broken copper-ore rock and cobble, as a blast leaves it
			for (int x = 0; x <= 6; x++) {
				for (int z = 30; z <= 34; z++) {
					for (int yy = 0; yy <= 4; yy++) {
						BlockPos at = b.offset(x, yy, z);
						level.setBlock(at, TailingsBlocks.MUCK.defaultBlockState(), Block.UPDATE_ALL);
						((dev.wildcatter.tailings.block.MuckBlockEntity) level.getBlockEntity(at)).set(java.util.Map.of((x + yy + z) % 3 == 0 ? "minecraft:copper_ore" : "minecraft:cobblestone", 3));
					}
				}
			}
			// vehicles left from an earlier run of this scene in the same test world
			var stale = level.getEntitiesOfClass(dev.wildcatter.tailings.entity.PitVehicleEntity.class, new net.minecraft.world.phys.AABB(b).inflate(80));
			System.out.println("[tailings-test] pit: " + stale.size() + " vehicles already here");
			stale.forEach(e -> e.discard());
			var loader = dev.wildcatter.tailings.TailingsEntities.WHEEL_LOADER.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
			loader.setPos(b.getX() + 3.5, b.getY(), b.getZ() + 22.3);
			loader.setYRot(0);
			loader.fastPasses(4);
			level.addFreshEntity(loader);
			var truck = dev.wildcatter.tailings.TailingsEntities.HAUL_TRUCK.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
			truck.setPos(b.getX() + 10.0, b.getY(), b.getZ() + 26.0);
			truck.setYRot(0);
			level.addFreshEntity(truck);
			var other = dev.wildcatter.tailings.TailingsEntities.HAUL_TRUCK.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
			other.setPos(b.getX() + 30.0, b.getY(), b.getZ() + 30.0);
			other.setYRot(0);
			other.load().add("minecraft:sand", 40_000);
			other.refreshLoad();
			level.addFreshEntity(other);
			v[0] = loader;
			v[1] = truck;
			v[2] = other;
		});
		server.runCommand("tp @p " + (b.getX() + 26) + " " + (b.getY() + 14) + " " + (b.getZ() + 40) + " 135 30");
		context.waitTicks(40);
		// their chunks may have unloaded and loaded again before the camera came: hold the entities the world has now
		java.util.UUID[] ids = server.computeOnServer(srv -> new java.util.UUID[] {v[0].getUUID(), v[1].getUUID(), v[2].getUUID()});
		Runnable fresh = () -> server.runOnServer(srv -> {
			for (int i = 0; i < 3; i++) {
				if (srv.overworld().getEntity(ids[i]) instanceof dev.wildcatter.tailings.entity.PitVehicleEntity e) {
					v[i] = e;
				}
			}
		});
		fresh.run();
		context.takeScreenshot("tailings-pit-built");
		Filming film = film(context, world, "pit");
		// into the loader's cab, and five passes with the jump key
		server.runCommand("gamemode creative @p");
		server.runOnServer(srv -> srv.getPlayerList().getPlayers().get(0).startRiding(v[0]));
		context.waitTicks(20);
		for (int pass = 0; pass < 16 && v[1].load().room() > 0; pass++) {
			context.getInput().holdKey(options -> options.keyJump);
			context.waitTicks(10);   // held long enough for the server to see it down
			context.getInput().releaseKey(options -> options.keyJump);
			context.waitTicks(5);
			int p = pass;
			server.runOnServer(srv -> System.out.println("[tailings-test] pit: press " + p + ": loader " + v[0].status() + "; truck " + v[1].load().tonnes() + " at " + v[1].position() + "; other " + v[2].load().tonnes() + " at " + v[2].position() + "; loader at " + v[0].position()));
			for (int t = 0; t < 20 && !server.computeOnServer(srv -> v[0].busy()); t++) {
				context.waitTicks(2);   // the press may still be on its way to the server
			}
			for (int t = 0; t < 60 && server.computeOnServer(srv -> v[0].busy()); t++) {
				context.waitTicks(5);
			}
			if (pass == 1) {
				context.takeScreenshot("tailings-pit-loader-cab");
			}
		}
		double loaded = server.computeOnServer(srv -> (double) v[1].load().total());
		require(loaded >= 85_000, "the loader should fill the truck with the jump key, it holds " + loaded + " kg");
		// out, and into the truck: back it up to the bumper with the movement keys
		context.getInput().holdKey(options -> options.keyShift);
		context.waitTicks(5);
		context.getInput().releaseKey(options -> options.keyShift);
		context.waitTicks(15);   // the sneak reaches the server first, or it would take them out of the truck too
		server.runOnServer(srv -> srv.getPlayerList().getPlayers().get(0).startRiding(v[1]));
		context.waitTicks(20);
		context.getInput().holdKey(options -> options.keyDown);
		for (int t = 0; t < 30; t++) {
			context.waitTicks(10);
			server.runOnServer(srv -> {
				var pl = srv.getPlayerList().getPlayers().get(0);
				System.out.println("[tailings-test] pit: backing: riding " + (pl.getVehicle() != null) + "; z " + (v[1].getZ() - b.getZ()) + "; speed " + v[1].speed() + "; " + v[1].status());
			});
			if (server.computeOnServer(srv -> v[1].speed() == 0 && v[1].getZ() < b.getZ() + 18)) {
				break;
			}
		}
		context.getInput().releaseKey(options -> options.keyDown);
		server.runOnServer(srv -> System.out.println("[tailings-test] pit: truck backed to z " + (v[1].getZ() - b.getZ()) + "; hopper under it " + (((dev.wildcatter.tailings.entity.HaulTruckEntity) v[1]).hopperBehind(srv.overworld()) != null)));
		context.getInput().holdKey(options -> options.keyShift);
		context.waitTicks(5);
		context.getInput().releaseKey(options -> options.keyShift);
		server.runCommand("gamemode spectator @p");
		server.runCommand("tp @p " + (b.getX() + 24) + " " + (b.getY() + 8) + " " + (b.getZ() + 6) + " 100 25");
		fresh.run();
		server.runOnServer(srv -> {
			v[1].pressJump(srv.overworld());
			v[2].pressJump(srv.overworld());
		});
		context.waitTicks(150);
		context.takeScreenshot("tailings-pit-tipping");
		for (int t = 0; t < 30 && server.computeOnServer(srv -> v[1].busy()); t++) {
			context.waitTicks(10);
		}
		server.runOnServer(srv -> System.out.println("[tailings-test] pit: truck " + v[1].status() + ", left in it " + v[1].load().contents() + "; hopper " + hopper[0].pocket() + " blocks; other truck " + v[2].status()));
		require(server.computeOnServer(srv -> hopper[0].pocket() > 0 || plant[2].binned().getOrDefault("minecraft:cobblestone", 0) > 0), "the truck should tip into the hopper");
		server.runCommand("tp @p " + (b.getX() + 30) + " " + (b.getY() + 6) + " " + (b.getZ() + 10) + " 0 25");
		fresh.run();
		context.waitTicks(60);
		context.takeScreenshot("tailings-pit-sand-tipped");
		server.runCommand("tp @p " + (b.getX() + 22) + " " + (b.getY() + 2) + " " + (b.getZ() - 6) + " 90 10");
		fresh.run();
		context.waitTicks(200);
		server.runOnServer(srv -> System.out.println("[tailings-test] pit: feeder " + plant[0].status() + "; sorter " + plant[1].status() + "; bin " + plant[2].binned() + "; hopper " + hopper[0].pocket()));
		context.takeScreenshot("tailings-pit-feeder");
		film.stop();
		// the contact sheet's close looks: the truck with its body up, the loader with its arms up
		server.runOnServer(srv -> {
			v[2].load().add("minecraft:gravel", 9_000);
			v[2].pressJump(srv.overworld());
			((dev.wildcatter.tailings.entity.WheelLoaderEntity) v[0]).fastPasses(1);
			v[0].pressJump(srv.overworld());   // a real-length pass from what is left of the face: its arms are up as it carries
		});
		context.waitTicks(200);
		server.runCommand("tp @p " + (b.getX() + 40) + " " + (b.getY() + 6) + " " + (b.getZ() + 20) + " 50 15");
		fresh.run();
		context.waitTicks(20);
		context.takeScreenshot("tailings-pit-truck-close");
		server.runCommand("tp @p " + (b.getX() + 13) + " " + (b.getY() + 6) + " " + (b.getZ() + 14) + " 50 20");
		fresh.run();
		context.waitTicks(20);
		context.takeScreenshot("tailings-pit-loader-close");
		heard("pit", "wildcatter:diesel_idle", "tailings:muck_load", "tailings:muck_tip", "tailings:apron_feeder");
	}


	/**
	 * The open pit's P2a haul, filmed (docs/multiblocks/open-pit.md): a truck on a 7-stake survey route turns round and backs to a
	 * self-running loader, is filled, climbs a 10 % ramp, turns round and backs to the truck dump's bumper, tips into the hopper and
	 * comes back, with nobody driving. The camera follows the truck. The same layout as the server scene pit_truck_haul.
	 */
	private void pitHaul(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		BlockPos b = new BlockPos(40, y + 8, 1000).offset(0, -59, 0);   // b + (x, 59, z) is the dump pad's road level
		dev.wildcatter.tailings.entity.PitVehicleEntity[] v = new dev.wildcatter.tailings.entity.PitVehicleEntity[2];
		dev.wildcatter.tailings.block.DumpBlockEntity[] hopper = new dev.wildcatter.tailings.block.DumpBlockEntity[1];
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			for (int x = -14; x <= 128; x++) {
				for (int z = -8; z <= 80; z++) {
					int top = x <= 60 ? (z >= 12 ? 58 : 51) : x <= 70 ? 57 : x <= 80 ? 56 : 55;
					if (x <= 90 && x > 60 && z < 12) {
						top = 51;
					}
					for (int yy = 50; yy <= 75; yy++) {
						level.setBlock(b.offset(x, yy, z), (yy <= top ? Blocks.STONE : Blocks.AIR).defaultBlockState(), Block.UPDATE_CLIENTS);
					}
				}
			}
			part(level, TailingsBlocks.PIT_HOPPER, b.offset(2, 53, 4));
			part(level, TailingsBlocks.TRUCK_DUMP_WALL, b.offset(1, 56, 10));
			hopper[0] = (dev.wildcatter.tailings.block.DumpBlockEntity) level.getBlockEntity(b.offset(2, 53, 4));
			for (int x = 98; x <= 102; x++) {
				for (int z = 18; z <= 21; z++) {
					for (int yy = 56; yy <= 58; yy++) {
						BlockPos at = b.offset(x, yy, z);
						level.setBlock(at, TailingsBlocks.MUCK.defaultBlockState(), Block.UPDATE_ALL);
						((dev.wildcatter.tailings.block.MuckBlockEntity) level.getBlockEntity(at)).set(java.util.Map.of((x + yy + z) % 3 == 0 ? "minecraft:copper_ore" : "minecraft:cobblestone", 3));
					}
				}
			}
			int[][] stakes = {{93, 56, 15}, {93, 56, 58}, {88, 56, 52}, {55, 59, 52}, {40, 59, 42}, {14, 59, 42}, {7, 59, 13}};
			dev.wildcatter.tailings.pit.StopKind[] kinds = {dev.wildcatter.tailings.pit.StopKind.LOAD, null, null, null, null, null, dev.wildcatter.tailings.pit.StopKind.DUMP_POCKET};
			ItemStack book = new ItemStack(dev.wildcatter.tailings.TailingsItems.SURVEY_BOOK);
			java.util.List<BlockPos> route = new java.util.ArrayList<>();
			for (int i = 0; i < stakes.length; i++) {
				BlockPos at = b.offset(stakes[i][0], stakes[i][1], stakes[i][2]);
				level.setBlock(at, TailingsBlocks.SURVEY_STAKE.defaultBlockState().setValue(dev.wildcatter.tailings.block.SurveyStakeBlock.KIND,
						kinds[i] == null ? dev.wildcatter.tailings.pit.StopKind.WAYPOINT : kinds[i]), Block.UPDATE_ALL);
				System.out.println("[tailings-test] pit_haul: " + dev.wildcatter.tailings.item.SurveyBookItem.addStake(level, book, at));
				route.add(at);
			}
			var loader = dev.wildcatter.tailings.TailingsEntities.WHEEL_LOADER.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
			loader.setPos(b.getX() + 100.5, b.getY() + 56, b.getZ() + 28);
			loader.setYRot(180);
			loader.fastPasses(8);
			loader.setFuel(loader.tank());
			level.addFreshEntity(loader);
			System.out.println("[tailings-test] pit_haul: loader " + loader.setAuto(level, route));
			var truck = dev.wildcatter.tailings.TailingsEntities.HAUL_TRUCK.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
			truck.setPos(b.getX() + 93.5, b.getY() + 56, b.getZ() + 62);
			truck.setYRot(0);
			truck.setFuel(truck.tank());
			level.addFreshEntity(truck);
			System.out.println("[tailings-test] pit_haul: truck " + truck.takeRoute(level, route));
			v[0] = loader;
			v[1] = truck;
		});
		server.runCommand("tp @p " + (b.getX() + 120) + " " + (b.getY() + 95) + " " + (b.getZ() + 95) + " 130 35");
		context.waitTicks(60);
		java.util.UUID[] ids = server.computeOnServer(srv -> new java.util.UUID[] {v[0].getUUID(), v[1].getUUID()});
		Runnable fresh = () -> server.runOnServer(srv -> {
			for (int i = 0; i < 2; i++) {
				if (srv.overworld().getEntity(ids[i]) instanceof dev.wildcatter.tailings.entity.PitVehicleEntity e) {
					v[i] = e;
				}
			}
		});
		fresh.run();
		context.takeScreenshot("tailings-pit-haul-route");
		Filming film = film(context, world, "pit_haul");
		java.util.Set<String> shot = new java.util.HashSet<>();
		boolean tipped = false;
		for (int t = 0; t < 900; t++) {
			fresh.run();
			String status = server.computeOnServer(srv -> v[1].status());
			double[] at = server.computeOnServer(srv -> new double[] {v[1].getX(), v[1].getZ(), v[1].getYRot(), v[1].lift(), v[1].load().total()});
			// the camera: behind and above the truck's right side, looking at it
			double yaw = Math.toRadians(at[2]);
			double cx = at[0] + Math.cos(yaw) * 22 + Math.sin(yaw) * 14, cz = at[1] + Math.sin(yaw) * 22 - Math.cos(yaw) * 14;
			double look = Math.toDegrees(Math.atan2(-(at[0] - cx), at[1] - cz));
			if (t % 4 == 0) {
				server.runCommand(String.format(java.util.Locale.ROOT, "tp @p %.1f %.1f %.1f %.0f 30", cx, b.getY() + 74.0, cz, look));
			}
			context.waitTicks(10);
			String key = status.startsWith("turning round to back in to LOAD") ? "turn-load" : status.startsWith("backing in to LOAD") ? "back-load"
					: status.startsWith("loading") ? "loading" : status.startsWith("hauling") && at[0] < b.getX() + 80 && at[0] > b.getX() + 58 ? "ramp"
					: status.startsWith("backing in to DUMP") ? "back-dump" : at[3] > 0.6 ? "tipping" : tipped && at[0] > b.getX() + 30 ? "back" : null;
			if (key != null && shot.add(key)) {
				context.takeScreenshot("tailings-pit-haul-" + key);
				System.out.println("[tailings-test] pit_haul: " + key + " at tick " + t * 10 + ": " + status);
			}
			if (at[3] > 0.6) {
				tipped = true;
			}
			if (tipped && at[0] > b.getX() + 30 && at[4] == 0) {
				break;
			}
		}
		film.stop();
		server.runOnServer(srv -> System.out.println("[tailings-test] pit_haul: truck " + v[1].status() + "; fuel " + Math.round(v[1].fuel()) + " L; hopper " + hopper[0].pocket()
				+ " blocks; loader " + v[0].status() + "; fuel " + Math.round(v[0].fuel()) + " L"));
		require(server.computeOnServer(srv -> hopper[0].pocket() >= 33), "the truck should tip a full load into the hopper");
		require(shot.contains("back"), "the truck should come back after tipping");
		heard("pit_haul", "wildcatter:diesel_load", "tailings:muck_load", "tailings:muck_tip");
	}

	/**
	 * The open pit's P3 (open-pit-p3-blasting.md), the spec's film: the drill walks a 3 x 4 staggered pattern on a 14 m bench, each hole
	 * is primed, the emulsion truck charges them from two stands, they are stemmed with their cuttings and logged, the blasting machine
	 * 60 m off arms, sounds its siren and fires; the bench breaks to muck spilled off the face; a loader digs it into a truck.
	 */
	private void pitBlast(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		BlockPos b = new BlockPos(300, y + 8, 1400).offset(0, -45, 0);   // b + (x, 59, z) is the bench top, b + (x, 45, z) the pit floor (on the world, not below its floor); the face north at z 43
		Object[] v = new Object[4];
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			for (int x = -10; x <= 70; x++) {
				for (int z = -10; z <= 84; z++) {
					int top = x >= 6 && x <= 60 && z >= 44 ? 59 : 45;
					for (int yy = 40; yy <= 75; yy++) {
						level.setBlock(b.offset(x, yy, z), (yy <= top ? Blocks.STONE : Blocks.AIR).defaultBlockState(), Block.UPDATE_CLIENTS);
					}
				}
			}
			var drill = dev.wildcatter.tailings.TailingsEntities.BLASTHOLE_DRILL.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
			drill.setPos(b.getX() + 44.5, b.getY() + 60, b.getZ() + 56.5);   // its mast over the pattern's first hole, x 44, z 50
			drill.setYRot(0);
			drill.setFuel(drill.tank());
			drill.fast(40);   // the film's speed-up: 12 holes in under 2 minutes (real: about 40 minutes); kept over a chunk reload
			drill.setting("Rows", 3);
			drill.setting("Columns", 4);
			level.addFreshEntity(drill);
			System.out.println("[tailings-test] pit_blast: " + drill.go());
			v[0] = drill;
		});
		server.runCommand("tp @p " + (b.getX() + 78) + " " + (b.getY() + 92) + " " + (b.getZ() + 18) + " 45 35");
		context.waitTicks(60);
		context.takeScreenshot("tailings-pit-blast-bench");
		Filming film = film(context, world, "pit_blast");
		java.util.UUID drillId = server.computeOnServer(srv -> ((net.minecraft.world.entity.Entity) v[0]).getUUID());
		for (int t = 0; t < 1200; t++) {
			context.waitTicks(10);
			// done when it says so: a drill whose chunk is reloading is not found for a tick, which is not done
			boolean running = server.computeOnServer(srv -> !(srv.overworld().getEntity(drillId) instanceof dev.wildcatter.tailings.entity.BlastholeDrillEntity d)
					|| d.running() || !(d.status().startsWith("DONE") || d.status().contains("OUT OF FUEL") || d.status().contains("BLOCKED") || d.status().contains("NOT LEVEL")));
			if (t % 50 == 0) {
				server.runOnServer(srv -> System.out.println("[tailings-test] pit_blast: drill at " + (srv.overworld().getEntity(drillId) instanceof dev.wildcatter.tailings.entity.BlastholeDrillEntity d ? d.status() + ", running " + d.running() : "not found")));
			}
			if (t == 20) {
				context.takeScreenshot("tailings-pit-blast-drilling");
			}
			if (!running) {
				break;
			}
		}
		context.takeScreenshot("tailings-pit-blast-drilled");
		// prime every hole, then the truck charges them from two stands
		java.util.List<BlockPos> collars = server.computeOnServer(srv -> {
			ServerLevel level = srv.overworld();
			java.util.List<BlockPos> out = new java.util.ArrayList<>();
			if (level.getEntity(drillId) instanceof dev.wildcatter.tailings.entity.BlastholeDrillEntity d) {
				System.out.println("[tailings-test] pit_blast: drill " + d.status());
				d.setPos(b.getX() + 54.5, b.getY() + 60, b.getZ() + 74.5);   // out of the shot
			}
			for (BlockPos p : BlockPos.betweenClosed(b.offset(6, 59, 44), b.offset(60, 59, 80))) {
				if (level.getBlockEntity(p) instanceof dev.wildcatter.tailings.block.BlastholeBlockEntity hole && hole.isCollar()) {
					hole.addBooster();
					hole.addDetonator(1 + out.size());
					out.add(p.immutable());
				}
			}
			var truck = dev.wildcatter.tailings.TailingsEntities.EMULSION_TRUCK.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
			truck.setPos(b.getX() + 38.5, b.getY() + 60, b.getZ() + 53.25);
			truck.setYRot(180);
			truck.setFuel(truck.tank());
			truck.setMatrix(dev.wildcatter.tailings.pit.Blasting.TRUCK_MATRIX_KG);
			truck.fastPump(10);
			level.addFreshEntity(truck);
			v[1] = truck;
			return out;
		});
		System.out.println("[tailings-test] pit_blast: " + collars.size() + " holes primed");
		require(collars.size() == 12, "the drill should leave 12 holes, found " + collars.size());
		java.util.UUID truckId = server.computeOnServer(srv -> ((net.minecraft.world.entity.Entity) v[1]).getUUID());
		for (double standX : new double[] {38.5, 22.5}) {
			server.runOnServer(srv -> {
				if (srv.overworld().getEntity(truckId) instanceof dev.wildcatter.tailings.entity.EmulsionTruckEntity truck) {
					truck.setPos(b.getX() + standX, b.getY() + 60, b.getZ() + 53.25);
				}
			});
			context.waitTicks(5);
			server.runOnServer(srv -> {
				if (srv.overworld().getEntity(truckId) instanceof dev.wildcatter.tailings.entity.EmulsionTruckEntity truck) {
					System.out.println("[tailings-test] pit_blast: truck " + truck.chargeAll(srv.overworld()));
				}
			});
			for (int t = 0; t < 120; t++) {
				context.waitTicks(10);
				if (t == 4) {
					context.takeScreenshot("tailings-pit-blast-charging-" + (int) standX);
				}
				if (!server.computeOnServer(srv -> srv.overworld().getEntity(truckId) instanceof dev.wildcatter.tailings.entity.EmulsionTruckEntity truck && truck.busy())) {
					break;
				}
			}
		}
		// stem with the cuttings, log, and fire from 60 m
		BlockPos firing = b.offset(30, 60, 126);
		String armed = server.computeOnServer(srv -> {
			ServerLevel level = srv.overworld();
			if (level.getEntity(truckId) instanceof dev.wildcatter.tailings.entity.EmulsionTruckEntity truck) {
				truck.setPos(b.getX() + 30.5, b.getY() + 46, b.getZ() + 6.5);   // out of the shot
			}
			ItemStack logger = new ItemStack(dev.wildcatter.tailings.TailingsItems.BLAST_LOGGER);
			for (BlockPos p : collars) {
				if (level.getBlockEntity(p) instanceof dev.wildcatter.tailings.block.BlastholeBlockEntity hole) {
					hole.charge(0, level.getGameTime() - dev.wildcatter.tailings.pit.Blasting.SLEEP_TICKS);   // the film does not wait the gassing minute
					hole.stemWithCuttings();
					dev.wildcatter.tailings.item.BlastLoggerItem.log(level, logger, p);
				}
			}
			level.setBlock(firing, TailingsBlocks.BLASTING_MACHINE.defaultBlockState(), Block.UPDATE_ALL);
			var machine = (dev.wildcatter.tailings.block.BlastingMachineBlockEntity) level.getBlockEntity(firing);
			System.out.println("[tailings-test] pit_blast: machine " + machine.load(logger));
			machine.setKey(true);
			String said = machine.arm();
			System.out.println("[tailings-test] pit_blast: " + said + " | " + machine.fire());
			return said;
		});
		require(armed.startsWith("ARMED: 12 of 12"), "the shot should arm with all 12 holes: " + armed);
		context.takeScreenshot("tailings-pit-blast-siren");
		for (int t = 0; t < 60; t++) {
			context.waitTicks(10);
			String status = server.computeOnServer(srv -> srv.overworld().getBlockEntity(firing) instanceof dev.wildcatter.tailings.block.BlastingMachineBlockEntity m ? m.status() : "gone");
			if (status.startsWith("FIRED")) {
				System.out.println("[tailings-test] pit_blast: " + status);
				break;
			}
		}
		context.waitTicks(20);
		context.takeScreenshot("tailings-pit-blast-fired");
		context.waitTicks(100);
		server.runCommand("tp @p " + (b.getX() + 30) + " " + (b.getY() + 66) + " " + (b.getZ() + 4) + " 0 25");
		context.waitTicks(40);
		context.takeScreenshot("tailings-pit-blast-muck");
		// a loader digs the muck pile at the face into a haul truck beside it
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			var loader = dev.wildcatter.tailings.TailingsEntities.WHEEL_LOADER.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
			loader.setPos(b.getX() + 30.5, b.getY() + 46, b.getZ() + 22.5);   // its bucket at the toe of the pile (tune when filming)
			loader.setYRot(0);
			loader.fastPasses(8);
			loader.setFuel(loader.tank());
			level.addFreshEntity(loader);
			var truck = dev.wildcatter.tailings.TailingsEntities.HAUL_TRUCK.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
			truck.setPos(b.getX() + 38.5, b.getY() + 46, b.getZ() + 28.5);
			truck.setYRot(90);
			truck.setFuel(truck.tank());
			boolean added = level.addFreshEntity(truck);
			System.out.println("[tailings-test] pit_blast: spawned loader " + loader.isAlive() + " at " + loader.blockPosition() + " in " + level.getBlockState(loader.blockPosition()) + ", truck " + added);
			v[2] = loader;
			v[3] = truck;
		});
		java.util.UUID loaderId = server.computeOnServer(srv -> ((net.minecraft.world.entity.Entity) v[2]).getUUID());
		for (int t = 0; t < 120; t++) {
			context.waitTicks(10);
			server.runOnServer(srv -> {
				if (srv.overworld().getEntity(loaderId) instanceof dev.wildcatter.tailings.entity.WheelLoaderEntity loader && !loader.busy()) {
					loader.pressJump(srv.overworld());
					// nothing in reach of an empty bucket: its driver edges into the pile, as a loader works into a muck pile
					boolean edge = !loader.busy() && loader.bucket().empty() && loader.status().startsWith("nothing in reach");
					loader.testDrive(edge ? new net.minecraft.world.entity.player.Input(true, false, false, false, false, false, false) : net.minecraft.world.entity.player.Input.EMPTY);
				}
			});
			if (t % 30 == 0) {
				int at = t;
				server.runOnServer(srv -> System.out.println("[tailings-test] pit_blast: t " + at + " loader " + (srv.overworld().getEntity(loaderId) instanceof dev.wildcatter.tailings.entity.WheelLoaderEntity l ? l.blockPosition() + " " + l.status() : "gone (removal " + ((net.minecraft.world.entity.Entity) v[2]).getRemovalReason() + ")")));
			}
			if (t == 30) {
				context.takeScreenshot("tailings-pit-blast-loading");
			}
		}
		film.stop();
		server.runOnServer(srv -> System.out.println("[tailings-test] pit_blast: loader " + (srv.overworld().getEntity(loaderId) instanceof dev.wildcatter.tailings.entity.WheelLoaderEntity l ? l.status() : "gone")));
		heard("pit_blast", "tailings:rotary_drill", "tailings:blast_siren", "wildcatter:diesel_idle", "minecraft:entity.generic.explode");
	}

	/**
	 * The open pit's P2b, filmed: a haul dispatch office runs a route. In HAND the truck hauls and tips at the dump point (LOADS counts
	 * it); switched OFF it drives back and parks at the PARK stake with its engine off; back in HAND it goes to work. (The PLC's RUN in
	 * AUTO is proved by the server scenes pit_dispatch and pit_dispatch_fallback.)
	 */
	private void pitDispatch(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		BlockPos b = new BlockPos(-300, y + 8, 1400).offset(0, -59, 0);   // b + (x, 59, z) is road level
		dev.wildcatter.tailings.entity.HaulTruckEntity[] truck = new dev.wildcatter.tailings.entity.HaulTruckEntity[1];
		dev.wildcatter.tailings.block.HaulDispatchBlockEntity[] office = new dev.wildcatter.tailings.block.HaulDispatchBlockEntity[1];
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			for (int x = -28; x <= 68; x++) {
				for (int z = -4; z <= 170; z++) {
					for (int yy = 54; yy <= 72; yy++) {
						level.setBlock(b.offset(x, yy, z), (yy <= 58 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), Block.UPDATE_CLIENTS);
					}
				}
			}
			int[] zs = {0, 30, 70, 110, 140};
			dev.wildcatter.tailings.pit.StopKind[] kinds = {dev.wildcatter.tailings.pit.StopKind.LOAD, dev.wildcatter.tailings.pit.StopKind.WAYPOINT,
					dev.wildcatter.tailings.pit.StopKind.PARK, dev.wildcatter.tailings.pit.StopKind.WAYPOINT, dev.wildcatter.tailings.pit.StopKind.DUMP_POINT};
			java.util.List<BlockPos> route = new java.util.ArrayList<>();
			for (int i = 0; i < zs.length; i++) {
				BlockPos at = b.offset(20, 59, zs[i]);
				level.setBlock(at, TailingsBlocks.SURVEY_STAKE.defaultBlockState().setValue(dev.wildcatter.tailings.block.SurveyStakeBlock.KIND, kinds[i]), Block.UPDATE_ALL);
				route.add(at);
			}
			part(level, TailingsBlocks.HAUL_DISPATCH, b.offset(50, 59, 4));
			office[0] = (dev.wildcatter.tailings.block.HaulDispatchBlockEntity) level.getBlockEntity(b.offset(50, 59, 4));
			office[0].forcePowered(true);
			System.out.println("[tailings-test] pit_dispatch: " + office[0].addRoute(route));
			var t = dev.wildcatter.tailings.TailingsEntities.HAUL_TRUCK.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
			t.setPos(b.getX() + 16.5, b.getY() + 59, b.getZ() + 40);
			t.setYRot(0);
			t.setFuel(t.tank());
			t.load().add("minecraft:sand", 30_000);
			t.refreshLoad();
			level.addFreshEntity(t);
			System.out.println("[tailings-test] pit_dispatch: truck " + t.takeRoute(level, route));
			truck[0] = t;
		});
		server.runCommand("tp @p " + (b.getX() + 75) + " " + (b.getY() + 100) + " " + (b.getZ() - 15) + " 33 38");   // over the office, down the road
		context.waitTicks(60);
		java.util.UUID id = server.computeOnServer(srv -> truck[0].getUUID());
		Runnable fresh = () -> server.runOnServer(srv -> {
			if (srv.overworld().getEntity(id) instanceof dev.wildcatter.tailings.entity.HaulTruckEntity e) {
				truck[0] = e;
			}
		});
		fresh.run();
		context.takeScreenshot("tailings-pit-dispatch-route");
		Filming film = film(context, world, "pit_dispatch");
		java.util.function.Consumer<String> follow = name -> {
			fresh.run();
			double[] at = server.computeOnServer(srv -> new double[] {truck[0].getX(), truck[0].getZ(), truck[0].getYRot()});
			double yaw = Math.toRadians(at[2]);
			double cx = at[0] + Math.cos(yaw) * 20 + Math.sin(yaw) * 12, cz = at[1] + Math.sin(yaw) * 20 - Math.cos(yaw) * 12;
			double look = Math.toDegrees(Math.atan2(-(at[0] - cx), at[1] - cz));
			server.runCommand(String.format(java.util.Locale.ROOT, "tp @p %.1f %.1f %.1f %.0f 30", cx, b.getY() + 74.0, cz, look));
		};
		// HAND: it hauls to the dump point and tips
		for (int t = 0; t < 400 && server.computeOnServer(srv -> office[0].loads(0)) == 0; t++) {
			if (t % 4 == 0) {
				follow.accept("haul");
			}
			context.waitTicks(10);
		}
		server.runOnServer(srv -> System.out.println("[tailings-test] pit_dispatch: tipped; loads " + office[0].loads(0) + ", " + Math.round(office[0].tonnesLastHour(0)) + " t in the hour; " + truck[0].status()));
		follow.accept("tipped");
		context.waitTicks(20);
		context.takeScreenshot("tailings-pit-dispatch-tipped");
		// OFF: it drives back and parks at the PARK stake
		server.runOnServer(srv -> System.out.println("[tailings-test] pit_dispatch: selector " + office[0].cycleHoa(b.offset(50, 59, 4))));
		for (int t = 0; t < 400 && !server.computeOnServer(srv -> truck[0].parked() && truck[0].speed() == 0); t++) {
			if (t % 4 == 0) {
				follow.accept("park");
			}
			context.waitTicks(10);
		}
		server.runOnServer(srv -> System.out.println("[tailings-test] pit_dispatch: " + truck[0].status() + " at z " + Math.round(truck[0].getZ() - b.getZ()) + "; engine on " + truck[0].engineOn()));
		follow.accept("parked");
		context.waitTicks(40);
		context.takeScreenshot("tailings-pit-dispatch-parked");
		require(server.computeOnServer(srv -> truck[0].parked() && Math.abs(truck[0].getZ() - b.getZ() - 70) < 8), "switched OFF, the truck should park at the PARK stake");
		// back to HAND (through AUTO): it goes to work
		server.runOnServer(srv -> {
			office[0].cycleHoa(b.offset(50, 59, 4));
			System.out.println("[tailings-test] pit_dispatch: selector " + office[0].cycleHoa(b.offset(50, 59, 4)));
		});
		for (int t = 0; t < 120 && server.computeOnServer(srv -> truck[0].parked() || Math.abs(truck[0].getZ() - b.getZ() - 70) < 15); t++) {
			if (t % 4 == 0) {
				follow.accept("work");
			}
			context.waitTicks(10);
		}
		follow.accept("work");
		context.waitTicks(20);
		context.takeScreenshot("tailings-pit-dispatch-back-to-work");
		film.stop();
		require(server.computeOnServer(srv -> !truck[0].parked()), "back in HAND, the truck should go to work");
		heard("pit_dispatch", "wildcatter:diesel_load", "tailings:muck_tip");
	}

	/**
	 * The open pit's P4, filmed: the tailings filter over the load-out drops a cake into the bin; a self-driving truck drives through the
	 * load-out's lane, is filled under the gate, loops round and goes to a DUMP POINT at a crest with no berm, where it stops reading NO
	 * BERM; the track dozer pushes a berm up along the crest; the truck backs to the berm and tips over it, down the face.
	 */
	private void pitDryStack(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		BlockPos b = new BlockPos(-700, y + 8, 1400).offset(0, -59, 0);   // b + (x, 59, z) is the bench's road level
		dev.wildcatter.tailings.entity.HaulTruckEntity[] truck = new dev.wildcatter.tailings.entity.HaulTruckEntity[1];
		dev.wildcatter.tailings.entity.TrackDozerEntity[] dozer = new dev.wildcatter.tailings.entity.TrackDozerEntity[1];
		dev.wildcatter.tailings.block.PlantBlockEntity[] filter = new dev.wildcatter.tailings.block.PlantBlockEntity[1];
		dev.wildcatter.tailings.block.PlantBlockEntity[] bin = new dev.wildcatter.tailings.block.PlantBlockEntity[1];
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			// the bench, its crest at z -10 with a 6 m drop to the dump's floor beyond
			for (int x = -30; x <= 60; x++) {
				for (int z = -40; z <= 140; z++) {
					for (int yy = 44; yy <= 100; yy++) {
						boolean solid = z >= -10 ? yy <= 58 : yy <= 52;
						level.setBlock(b.offset(x, yy, z), (solid ? Blocks.STONE : Blocks.AIR).defaultBlockState(), Block.UPDATE_CLIENTS);
					}
				}
			}
			part(level, TailingsBlocks.LOADOUT_FRAME, b.offset(14, 59, 60));
			part(level, TailingsBlocks.LOADOUT_BIN, b.offset(15, 69, 61));
			part(level, TailingsBlocks.TAILINGS_FILTER, b.offset(17, 76, 58));
			part(level, TailingsBlocks.TAILINGS_THICKENER, b.offset(30, 59, 75));
			var frame = (dev.wildcatter.tailings.block.PlantBlockEntity) level.getBlockEntity(b.offset(14, 59, 60));
			frame.forceRunning();
			bin[0] = (dev.wildcatter.tailings.block.PlantBlockEntity) level.getBlockEntity(b.offset(15, 69, 61));
			bin[0].setDryKg(80_000);
			filter[0] = (dev.wildcatter.tailings.block.PlantBlockEntity) level.getBlockEntity(b.offset(17, 76, 58));
			filter[0].forceRunning();
			filter[0].fastCycle(30);
			filter[0].back().offer(dev.wildcatter.fluid.Product.TAILS_SLURRY, 26_000, dev.wildcatter.fluid.SlurryAssay.of(java.util.Map.of(dev.wildcatter.tailings.pit.DryStack.SOLIDS_KEY, 0.6)));
			int[] zs = {-8, 25, 45, 59};
			dev.wildcatter.tailings.pit.StopKind[] kinds = {dev.wildcatter.tailings.pit.StopKind.DUMP_POINT, dev.wildcatter.tailings.pit.StopKind.WAYPOINT,
					dev.wildcatter.tailings.pit.StopKind.WAYPOINT, dev.wildcatter.tailings.pit.StopKind.LOADOUT};
			java.util.List<BlockPos> route = new java.util.ArrayList<>();
			for (int i = 0; i < zs.length; i++) {
				BlockPos at = b.offset(19, 59, zs[i]);
				level.setBlock(at, TailingsBlocks.SURVEY_STAKE.defaultBlockState().setValue(dev.wildcatter.tailings.block.SurveyStakeBlock.KIND, kinds[i]), Block.UPDATE_ALL);
				route.add(at);
			}
			var t = dev.wildcatter.tailings.TailingsEntities.HAUL_TRUCK.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
			t.setPos(b.getX() + 19.5, b.getY() + 59, b.getZ() + 38);
			t.setYRot(0);
			t.setFuel(t.tank());
			level.addFreshEntity(t);
			System.out.println("[tailings-test] pit_dry_stack: truck " + t.takeRoute(level, route));
			truck[0] = t;
			var d = dev.wildcatter.tailings.TailingsEntities.TRACK_DOZER.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
			// along the crest, heading east, the crest on its left; the berm (a block a metre) must run past the stake at x 19 across
			// the whole tail (x 16 to 22), so it starts at x 6 with blocks to spare
			d.setPos(b.getX() + 6.5, b.getY() + 59, b.getZ() - 3.5);
			d.setYRot(-90);
			d.setFuel(d.tank());
			d.loadBlade(dev.wildcatter.tailings.pit.PitMass.DRY_TAILS, 24);
			level.addFreshEntity(d);
			dozer[0] = d;
		});
		server.runCommand("tp @p " + (b.getX() + 45) + " " + (b.getY() + 90) + " " + (b.getZ() + 40) + " 120 35");   // over the load-out
		context.waitTicks(60);
		java.util.UUID truckId = server.computeOnServer(srv -> truck[0].getUUID());
		java.util.UUID dozerId = server.computeOnServer(srv -> dozer[0].getUUID());
		Runnable fresh = () -> server.runOnServer(srv -> {
			if (srv.overworld().getEntity(truckId) instanceof dev.wildcatter.tailings.entity.HaulTruckEntity e) {
				truck[0] = e;
			}
			if (srv.overworld().getEntity(dozerId) instanceof dev.wildcatter.tailings.entity.TrackDozerEntity e) {
				dozer[0] = e;
			}
		});
		fresh.run();
		context.takeScreenshot("tailings-pit-dry-stack-layout");
		Filming film = film(context, world, "pit_dry_stack");
		// the filter's cycle: a cake drops into the bin
		for (int t = 0; t < 120 && server.computeOnServer(srv -> filter[0].cycles()) == 0; t++) {
			context.waitTicks(10);
		}
		server.runOnServer(srv -> System.out.println("[tailings-test] pit_dry_stack: cake dropped; bin " + Math.round(bin[0].dryKg() / 1000) + " t; " + filter[0].status()));
		context.takeScreenshot("tailings-pit-dry-stack-cake");
		java.util.function.Consumer<double[]> follow = at -> {
			double yaw = Math.toRadians(at[2]);
			double cx = at[0] + Math.cos(yaw) * 22 + Math.sin(yaw) * 12, cz = at[1] + Math.sin(yaw) * 22 - Math.cos(yaw) * 12;
			double look = Math.toDegrees(Math.atan2(-(at[0] - cx), at[1] - cz));
			server.runCommand(String.format(java.util.Locale.ROOT, "tp @p %.1f %.1f %.1f %.0f 30", cx, b.getY() + 76.0, cz, look));
		};
		Runnable followTruck = () -> {
			fresh.run();
			follow.accept(server.computeOnServer(srv -> new double[] {truck[0].getX(), truck[0].getZ(), truck[0].getYRot()}));
		};
		// through the lane and filled under the gate
		for (int t = 0; t < 400 && server.computeOnServer(srv -> truck[0].load().room()) > 0; t++) {
			if (t % 4 == 0) {
				followTruck.run();
			}
			context.waitTicks(10);
		}
		server.runOnServer(srv -> System.out.println("[tailings-test] pit_dry_stack: filled " + truck[0].load().tonnes() + " at z " + Math.round(truck[0].getZ() - b.getZ())));
		context.takeScreenshot("tailings-pit-dry-stack-loaded");
		// round the loop, back through, to the dump: no berm
		for (int t = 0; t < 600 && !server.computeOnServer(srv -> truck[0].status().startsWith("NO BERM")); t++) {
			if (t % 4 == 0) {
				followTruck.run();
			}
			context.waitTicks(10);
		}
		server.runOnServer(srv -> System.out.println("[tailings-test] pit_dry_stack: " + truck[0].status()));
		context.takeScreenshot("tailings-pit-dry-stack-no-berm");
		require(server.computeOnServer(srv -> truck[0].status().startsWith("NO BERM")), "the truck should stop short of an unbermed crest");
		// the dozer pushes up the berm along the crest
		server.runOnServer(srv -> dozer[0].testDrive(new net.minecraft.world.entity.player.Input(true, false, false, false, false, false, false)));
		for (int t = 0; t < 300 && server.computeOnServer(srv -> dozer[0].getX() - b.getX() < 30 && dozer[0].bladeBlocks() > 0); t++) {
			if (t % 4 == 0) {
				fresh.run();
				follow.accept(server.computeOnServer(srv -> new double[] {dozer[0].getX(), dozer[0].getZ(), dozer[0].getYRot()}));
			}
			context.waitTicks(10);
		}
		server.runOnServer(srv -> {
			dozer[0].testDrive(net.minecraft.world.entity.player.Input.EMPTY);
			System.out.println("[tailings-test] pit_dry_stack: dozer " + dozer[0].status());
		});
		context.takeScreenshot("tailings-pit-dry-stack-berm");
		// the truck backs to the berm and tips over it
		for (int t = 0; t < 400 && !server.computeOnServer(srv -> truck[0].load().empty()); t++) {
			if (t % 4 == 0) {
				followTruck.run();
			}
			context.waitTicks(10);
		}
		server.runOnServer(srv -> System.out.println("[tailings-test] pit_dry_stack: " + truck[0].status()));
		context.waitTicks(40);
		context.takeScreenshot("tailings-pit-dry-stack-tipped");
		film.stop();
		require(server.computeOnServer(srv -> truck[0].load().empty()), "with the berm up, the truck should tip over it");
		heard("pit_dry_stack", "wildcatter:diesel_load", "tailings:track_dozer", "tailings:muck_tip");
	}

	/** The whole mine: the machine drives down a decline in section while a real train takes its muck to the dump and comes back. */
	private void haul(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		int drop = 8;
		BlockPos c = new BlockPos(180, y + drop, 340);
		BlockPos beam = c.offset(3, 3, 3);
		BlockPos rail = c.offset(2, 1, 44);
		PlantBlockEntity[][] parts = new PlantBlockEntity[1][];
		MineVehicleEntity[] train = new MineVehicleEntity[3];
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			for (int z = 1; z <= 36; z++) {
				for (int x = -2; x < 10; x++) {
					for (int yy = -drop - 2; yy < 10; yy++) {
						level.setBlock(c.offset(x, yy, -z), Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
					}
				}
			}
			part(level, TailingsBlocks.CUTTERHEAD, c);
			part(level, TailingsBlocks.SEGMENT_ERECTOR, c.offset(0, 0, 1));
			part(level, TailingsBlocks.MAIN_BEAM, beam);
			part(level, TailingsBlocks.TRACK_LAYER, c.offset(1, 2, 8));
			level.setBlock(c.offset(-2, 0, 14), TailingsBlocks.CABLE_JUNCTION.defaultBlockState(), Block.UPDATE_ALL);
			BlockState track = TailingsBlocks.MINE_RAIL.defaultBlockState().setValue(MineRailBlock.FACING, Direction.NORTH);
			for (int z = 11; z <= 40; z++) {
				level.setBlock(c.offset(5, 1, z), track, Block.UPDATE_ALL);
			}
			for (int z = 11; z <= 50; z++) {
				level.setBlock(c.offset(2, 1, z), track, Block.UPDATE_ALL);
			}
			part(level, TailingsBlocks.TRACTION_RECTIFIER, c.offset(0, 1, 36));
			((RectifierBlockEntity) level.getBlockEntity(c.offset(0, 1, 36))).forceRunning();
			parts[0] = dumpStation(level, rail);
			DrillBlockEntity cab = (DrillBlockEntity) level.getBlockEntity(beam);
			cab.forceRunning();
			cab.program().setTargetY(c.getY() + 1 - drop);
			cab.program().setFlatLength(32);
			cab.setItem(DrillBlockEntity.SLOT_RAIL, new ItemStack(TailingsBlocks.MINE_RAIL, 64));
			cab.setItem(DrillBlockEntity.SLOT_GRAVEL, new ItemStack(Items.GRAVEL, 64));
			cab.setItem(DrillBlockEntity.SLOT_COBBLE, new ItemStack(Items.COBBLESTONE, 64));
			cab.setItem(DrillBlockEntity.SLOT_SEGMENTS, new ItemStack(TailingsBlocks.LINING, 64));
			cab.core().setTestTicks(40);
			for (TbmGantry kind : TbmGantry.values()) {
				GantryEntity gantry = GantryEntity.place(level, c.offset(2, 1, kind.row()), kind, Direction.NORTH);
				System.out.println("[tailings-test] " + kind.displayName() + ": " + gantry.couple());
			}
			cutAway(level, c, drop);
		});
		server.runCommand("tp @p " + (c.getX() + 38) + " " + (c.getY() + 1) + " " + (c.getZ() + 22) + " 90 0");
		context.waitTicks(40);
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			train[0] = MineVehicleEntity.placeLocomotive(level, c.offset(2, 1, 42), Heading.NORTH);
			train[1] = MineVehicleEntity.placeCar(level, c.offset(2, 1, 45), Heading.NORTH);
			train[2] = MineVehicleEntity.placeCar(level, c.offset(2, 1, 47), Heading.NORTH);
		});
		Filming film = film(context, world, "haul");
		context.takeScreenshot("tailings-haul-built");
		server.runOnServer(srv -> ((DrillBlockEntity) srv.overworld().getBlockEntity(beam)).press(10, null));
		for (int t = 0; t < 110; t++) {
			int second = t;
			context.waitTicks(20);
			server.runOnServer(srv -> {
				cutAway(srv.overworld(), c, drop);
				for (TbmEntity machine : srv.overworld().getEntitiesOfClass(TbmEntity.class, new AABB(c).inflate(60))) {
					machine.setItem(DrillBlockEntity.SLOT_SEGMENTS, new ItemStack(TailingsBlocks.LINING, 64));
					machine.setItem(DrillBlockEntity.SLOT_RAIL, new ItemStack(TailingsBlocks.MINE_RAIL, 64));
					machine.setItem(DrillBlockEntity.SLOT_GRAVEL, new ItemStack(Items.GRAVEL, 64));
					if (second % 5 == 0) {
						PlantBlockEntity[] p = parts[0];
						System.out.println("[tailings-test] haul " + second + "s: " + machine.core().readout() + " | train z " + (train[0].getZ() - c.getZ()) + " " + train[0].status()
								+ " cars " + train[1].load().total() + "," + train[2].load().total() + " | waste bin " + p[3].binned() + "; sorter " + p[1].status());
					}
				}
			});
			if (t % 25 == 24) {
				context.takeScreenshot("tailings-haul-" + (t + 1));
			}
		}
		film.stop();
		heard("haul", "tailings:tbm_cutter", "tailings:mine_locomotive");
	}

	/** Stands the creative player, flying, at the point and aims the crosshair at the block. */
	private void aim(ClientGameTestContext context, TestServerContext server, double x, double yy, double z, BlockPos at) {
		server.runCommand("tp @p " + x + " " + yy + " " + z);
		context.waitTicks(3);
		context.getInput().lookAt(at);
		context.waitTicks(3);
	}

	private static void require(boolean ok, String what) {
		if (!ok) {
			throw new AssertionError("[tailings-test] " + what);
		}
	}

	private static List<TbmEntity> machines(ServerLevel level, BlockPos c) {
		return level.getEntitiesOfClass(TbmEntity.class, new AABB(c).inflate(80));
	}

	/**
	 * What only a player can do, and what only a real save can show: the gantries placed and coupled with real clicks, the cab opened
	 * and started from its screen, a gantry broken by hand; then save and quit in mid-drive, and the machine goes on after reopening.
	 */
	private void hand(ClientGameTestContext context) {
		BlockPos c;
		BlockPos beam;
		TestWorldSave save;
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			TestServerContext server = world.getServer();
			context.waitTicks(40);
			y = server.computeOnServer(srv -> srv.overworld().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 0, 0));
			c = new BlockPos(0, y, 40);
			beam = c.offset(3, 3, 3);
			save = world.getWorldSave();
			BlockPos cc = c;
			BlockPos bb = beam;
			server.runCommand("time set noon");
			server.runCommand("gamemode creative @p");
			server.runOnServer(srv -> {
				ServerLevel level = srv.overworld();
				for (int z = 1; z <= 24; z++) {
					for (int x = -2; x < 10; x++) {
						for (int yy = -2; yy < 10; yy++) {
							level.setBlock(cc.offset(x, yy, -z), Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
						}
					}
				}
				part(level, TailingsBlocks.CUTTERHEAD, cc);
				part(level, TailingsBlocks.SEGMENT_ERECTOR, cc.offset(0, 0, 1));
				part(level, TailingsBlocks.MAIN_BEAM, bb);
				part(level, TailingsBlocks.TRACK_LAYER, cc.offset(1, 2, 8));
				level.setBlock(cc.offset(-2, 0, 14), TailingsBlocks.CABLE_JUNCTION.defaultBlockState(), Block.UPDATE_ALL);
				BlockState track = TailingsBlocks.MINE_RAIL.defaultBlockState().setValue(MineRailBlock.FACING, Direction.NORTH);
				for (int z = 11; z <= 40; z++) {
					level.setBlock(cc.offset(2, 1, z), track, Block.UPDATE_ALL);
					level.setBlock(cc.offset(5, 1, z), track, Block.UPDATE_ALL);
				}
				DrillBlockEntity cab = (DrillBlockEntity) level.getBlockEntity(bb);
				cab.forceRunning();
				cab.program().setTargetY(cc.getY() + 1);
				cab.program().setFlatLength(20);
				cab.setItem(DrillBlockEntity.SLOT_RAIL, new ItemStack(TailingsBlocks.MINE_RAIL, 64));
				cab.setItem(DrillBlockEntity.SLOT_GRAVEL, new ItemStack(Items.GRAVEL, 64));
				cab.setItem(DrillBlockEntity.SLOT_COBBLE, new ItemStack(Items.COBBLESTONE, 64));
				cab.setItem(DrillBlockEntity.SLOT_SEGMENTS, new ItemStack(TailingsBlocks.LINING, 64));
				cab.core().setTestTicks(40);
				for (ServerPlayer player : srv.getPlayerList().getPlayers()) {
					player.getAbilities().flying = true;
					player.onUpdateAbilities();
				}
			});
			context.waitTicks(20);
			Filming film = film(context, world, "hand");
			// place each gantry on the left rail, looking north along it
			for (TbmGantry kind : TbmGantry.values()) {
				server.runCommand("item replace entity @p weapon.mainhand with tailings:" + kind.id());
				aim(context, server, cc.getX() + 2.5, cc.getY() + 4, cc.getZ() + kind.row() + 3.5, cc.offset(2, 1, kind.row()));
				context.getInput().pressKey(options -> options.keyUse);
				context.waitTicks(10);
			}
			server.runCommand("item replace entity @p weapon.mainhand with air");
			context.takeScreenshot("tailings-hand-placed");
			server.runOnServer(srv -> {
				List<GantryEntity> placed = srv.overworld().getEntitiesOfClass(GantryEntity.class, new AABB(cc).inflate(60));
				for (GantryEntity gantry : placed) {
					System.out.println("[tailings-test] hand: " + gantry.kind() + " at " + gantry.position().subtract(cc.getX(), cc.getY(), cc.getZ()));
				}
				require(placed.size() == 3, "three gantries should be on the rail, got " + placed.size());
			});
			// its screen with the gantries not coupled yet: Go reads NOT BUILT and names the first
			aim(context, server, cc.getX() + 4.5, cc.getY() + 7, cc.getZ() + 11.5, cc.offset(4, 4, 9));
			context.getInput().pressKey(options -> options.keyUse);
			context.waitTicks(20);
			context.runOnClient(client -> client.gameMode.handleInventoryButtonClick(client.player.containerMenu.containerId, 10));
			context.waitTicks(20);
			context.takeScreenshot("tailings-hand-not-built");
			// and off again, or it starts by itself as soon as it is whole
			context.runOnClient(client -> client.gameMode.handleInventoryButtonClick(client.player.containerMenu.containerId, 10));
			context.waitTicks(5);
			context.runOnClient(client -> client.player.closeContainer());
			context.waitTicks(5);
			server.runOnServer(srv -> System.out.println("[tailings-test] hand: uncoupled, " + ((DrillBlockEntity) srv.overworld().getBlockEntity(bb)).core().readout()));
			// without the sneak a click only reports; with it, it couples
			aim(context, server, cc.getX() + 8.5, cc.getY() + 3, cc.getZ() + 13.5, cc.offset(6, 3, 13));
			context.getInput().pressKey(options -> options.keyUse);
			context.waitTicks(5);
			server.runOnServer(srv -> require(((DrillBlockEntity) srv.overworld().getBlockEntity(bb)).core().gantry(TbmGantry.PUMP) == null, "a plain click should not couple"));
			context.getInput().holdKey(options -> options.keyShift);
			for (TbmGantry kind : TbmGantry.values()) {
				int row = kind.row() + 1;
				aim(context, server, cc.getX() + 8.5, cc.getY() + 3, cc.getZ() + row + 0.5, cc.offset(6, 3, row));
				context.getInput().pressKey(options -> options.keyUse);
				context.waitTicks(10);
			}
			context.getInput().releaseKey(options -> options.keyShift);
			server.runOnServer(srv -> {
				DrillBlockEntity cab = (DrillBlockEntity) srv.overworld().getBlockEntity(bb);
				for (TbmGantry kind : TbmGantry.values()) {
					require(cab.core().gantry(kind) != null, kind.displayName() + " should couple from a sneak-click");
				}
			});
			context.takeScreenshot("tailings-hand-coupled");
			// a spare gantry placed behind, broken with a sneaking hit: it comes back as its item
			server.runCommand("item replace entity @p weapon.mainhand with tailings:" + TbmGantry.PUMP.id());
			aim(context, server, cc.getX() + 2.5, cc.getY() + 4, cc.getZ() + 39.5, cc.offset(2, 1, 36));
			context.getInput().pressKey(options -> options.keyUse);
			context.waitTicks(10);
			server.runCommand("item replace entity @p weapon.mainhand with air");
			context.waitTicks(3);
			aim(context, server, cc.getX() + 8.5, cc.getY() + 3, cc.getZ() + 37.5, cc.offset(6, 3, 37));
			context.getInput().holdKey(options -> options.keyShift);
			context.waitTicks(2);
			context.getInput().pressKey(options -> options.keyAttack);
			context.waitTicks(10);
			context.getInput().releaseKey(options -> options.keyShift);
			server.runOnServer(srv -> require(srv.overworld().getEntitiesOfClass(GantryEntity.class, new AABB(cc).inflate(60)).size() == 3, "a sneaking hit should break the spare gantry"));
			server.runCommand("kill @e[type=item]");
			// the cab's screen, opened by a click on the beam's tail and started from it
			aim(context, server, cc.getX() + 4.5, cc.getY() + 7, cc.getZ() + 11.5, cc.offset(4, 4, 9));
			context.getInput().pressKey(options -> options.keyUse);
			context.waitTicks(20);
			require(context.computeOnClient(client -> client.player.containerMenu != client.player.inventoryMenu), "a click on the cab should open its screen");
			context.takeScreenshot("tailings-hand-cab");
			boolean waiting = server.computeOnServer(srv -> srv.overworld().getBlockEntity(bb) instanceof DrillBlockEntity cab && !cab.core().running());
			if (waiting) {
				context.runOnClient(client -> client.gameMode.handleInventoryButtonClick(client.player.containerMenu.containerId, 10));
			}
			context.waitTicks(20);
			context.runOnClient(client -> client.player.closeContainer());
			server.runCommand("tp @p " + (cc.getX() + 24) + " " + (cc.getY() + 8) + " " + (cc.getZ() + 14) + " 90 15");
			context.waitTicks(200);
			int before = server.computeOnServer(srv -> {
				List<TbmEntity> found = machines(srv.overworld(), cc);
				require(found.size() == 1, "the machine should be running from its screen");
				System.out.println("[tailings-test] hand: " + found.get(0).core().readout());
				return found.get(0).core().drill().advanceCount();
			});
			require(before >= 3, "it should have driven, got " + before);
			context.takeScreenshot("tailings-hand-driving");
			film.stop();
		}
		// save and quit in mid-drive; reopen
		try (TestSingleplayerContext world = save.open()) {
			TestServerContext server = world.getServer();
			BlockPos cc = c;
			context.waitTicks(40);
			Filming film = film(context, world, "reload");
			context.takeScreenshot("tailings-reload-open");
			int at = server.computeOnServer(srv -> {
				List<TbmEntity> found = machines(srv.overworld(), cc);
				require(found.size() == 1, "the machine should come back from the save, found " + found.size());
				TbmEntity machine = found.get(0);
				System.out.println("[tailings-test] reload: " + machine.position() + " " + machine.core().readout());
				for (TbmGantry kind : TbmGantry.values()) {
					require(srv.overworld().getEntity(machine.core().gantry(kind)) instanceof GantryEntity, kind.displayName() + " should still be coupled after the reload");
				}
				return machine.core().drill().advanceCount();
			});
			context.waitTicks(200);
			int later = server.computeOnServer(srv -> {
				TbmEntity machine = machines(srv.overworld(), cc).get(0);
				System.out.println("[tailings-test] reload later: " + machine.position() + " " + machine.core().readout());
				for (GantryEntity gantry : srv.overworld().getEntitiesOfClass(GantryEntity.class, new AABB(cc).inflate(80))) {
					System.out.println("[tailings-test] reload gantry " + gantry.kind() + " " + gantry.position());
				}
				return machine.core().drill().advanceCount();
			});
			require(later > at, "the machine should go on driving after the reload: " + at + " then " + later);
			context.takeScreenshot("tailings-reload-driving");
			film.stop();
		}
	}

	/** Clears the bore's camera-side wall (column 7) and the rock outside it, the length of the mountain and back to the start. */
	private static void cutAway(ServerLevel level, BlockPos c, int drop) {
		for (int z = -36; z <= 12; z++) {
			for (int x = 7; x < 10; x++) {
				for (int yy = -drop - 2; yy < 10; yy++) {
					BlockPos at = c.offset(x, yy, z);
					BlockState there = level.getBlockState(at);
					if (there.is(Blocks.STONE) || there.is(TailingsBlocks.LINING)) {
						level.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
					}
				}
			}
		}
	}

	/**
	 * The open pit's P5 (open-pit-p5-big-machines.md), the spec's film: a rope shovel built from its six parts on a bench, its trailing
	 * cable from a pit switch house; RUN lifts it into one machine; in AUTO it digs the muck face and loads an ultra truck on its right
	 * in four passes, swinging to it and back; loaded, the ultra drives off.
	 */
	private void pitBig(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		BlockPos b = new BlockPos(700, y + 8, 1400).offset(0, -59, 0);   // b + (x, 60, z) is the bench's floor
		Object[] v = new Object[3];
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			for (int x = -12; x <= 82; x++) {
				for (int z = -12; z <= 92; z++) {
					for (int yy = 50; yy <= 90; yy++) {
						level.setBlock(b.offset(x, yy, z), (yy <= 59 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), Block.UPDATE_CLIENTS);
					}
				}
			}
			BlockPos at = b.offset(20, 60, 40);
			for (dev.wildcatter.tailings.pit.RopeShovelLayout.Part p : dev.wildcatter.tailings.pit.RopeShovelLayout.Part.values()) {
				int[] o = p.offset();
				part(level, TailingsBlocks.plantBlock(p.machine()), at.offset(o[0], o[1], o[2]));
			}
			part(level, TailingsBlocks.PIT_SWITCH_HOUSE, b.offset(62, 60, 75));
			var house = (dev.wildcatter.tailings.block.PitSwitchHouseBlockEntity) level.getBlockEntity(b.offset(62, 60, 75));
			house.forceSupply(true);
			ItemStack reel = new ItemStack(dev.wildcatter.tailings.TailingsItems.TRAILING_CABLE);
			dev.wildcatter.tailings.item.TrailingCableItem.pickUp(reel, house);
			long[] from = dev.wildcatter.tailings.item.TrailingCableItem.from(reel);
			var crawlers = (dev.wildcatter.tailings.block.RopeShovelBlockEntity) level.getBlockEntity(at);
			System.out.println("[tailings-test] pit_big: cable " + crawlers.couple(level, BlockPos.of(from[0]), (int) from[1]));
			v[0] = house;
			v[1] = crawlers;
			var truck = dev.wildcatter.tailings.TailingsEntities.ULTRA_HAUL_TRUCK.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
			truck.setPos(b.getX() + 50.0, b.getY() + 60, b.getZ() + 46.0);
			truck.setYRot(180);
			truck.setFuel(truck.tank());
			level.addFreshEntity(truck);
			v[2] = truck;
		});
		server.runCommand("tp @p " + (b.getX() + 70) + " " + (b.getY() + 84) + " " + (b.getZ() + 88) + " 145 28");
		context.waitTicks(60);
		context.takeScreenshot("tailings-pit-big-parts");
		Filming film = film(context, world, "pit_big");
		java.util.UUID[] ids = new java.util.UUID[2];
		ids[0] = server.computeOnServer(srv -> {
			var house = (dev.wildcatter.tailings.block.PitSwitchHouseBlockEntity) v[0];
			System.out.println("[tailings-test] pit_big: outlet " + house.close(0));
			var crawlers = (dev.wildcatter.tailings.block.RopeShovelBlockEntity) v[1];
			java.util.UUID name = crawlers.machine();
			System.out.println("[tailings-test] pit_big: " + crawlers.run(srv.overworld()));
			// the face: 10 wide and 4 deep where its dipper reaches the floor, 16.5 m ahead of its centre (27, 46), so z 26 to 29
			for (int x = 22; x <= 31; x++) {
				for (int z = 26; z <= 29; z++) {
					for (int yy = 60; yy <= 72; yy++) {
						BlockPos p = b.offset(x, yy, z);
						srv.overworld().setBlock(p, TailingsBlocks.MUCK.defaultBlockState(), Block.UPDATE_ALL);
						((dev.wildcatter.tailings.block.MuckBlockEntity) srv.overworld().getBlockEntity(p)).set(java.util.Map.of("minecraft:cobblestone", 3));
					}
				}
			}
			if (srv.overworld().getEntity(name) instanceof dev.wildcatter.tailings.entity.RopeShovelEntity shovel) {
				shovel.fastPasses(2);
				shovel.setAutoHere();
			}
			return name;
		});
		ids[1] = server.computeOnServer(srv -> ((net.minecraft.world.entity.Entity) v[2]).getUUID());
		context.waitTicks(40);
		context.takeScreenshot("tailings-pit-big-lifted");
		for (int t = 0; t < 240; t++) {
			context.waitTicks(10);
			String said = server.computeOnServer(srv -> srv.overworld().getEntity(ids[0]) instanceof dev.wildcatter.tailings.entity.RopeShovelEntity shovel
					? shovel.passes() + " passes; " + shovel.status() : "gone");
			if (t % 20 == 0) {
				System.out.println("[tailings-test] pit_big: " + said);
			}
			if (t == 12) {
				context.takeScreenshot("tailings-pit-big-digging");
			}
			if (t == 22) {
				server.runCommand("tp @p " + (b.getX() + 40) + " " + (b.getY() + 78) + " " + (b.getZ() + 78) + " 165 30");
			}
			if (t == 30) {
				context.takeScreenshot("tailings-pit-big-dumping");
			}
			if (said.startsWith("4 passes") && server.computeOnServer(srv -> srv.overworld().getEntity(ids[1]) instanceof dev.wildcatter.tailings.entity.UltraHaulTruckEntity tr
					&& tr.load().room() < 50_000)) {
				break;
			}
		}
		String loaded = server.computeOnServer(srv -> srv.overworld().getEntity(ids[1]) instanceof dev.wildcatter.tailings.entity.UltraHaulTruckEntity tr ? tr.load().tonnes() : "gone");
		System.out.println("[tailings-test] pit_big: the ultra holds " + loaded);
		context.takeScreenshot("tailings-pit-big-loaded");
		server.runOnServer(srv -> {
			if (srv.overworld().getEntity(ids[1]) instanceof dev.wildcatter.tailings.entity.UltraHaulTruckEntity tr) {
				tr.testDrive(new net.minecraft.world.entity.player.Input(true, false, false, false, false, false, false));
			}
		});
		context.waitTicks(160);
		context.takeScreenshot("tailings-pit-big-away");
		film.stop();
		require(loaded.startsWith("362") || loaded.startsWith("363"), "the rope shovel should fill the ultra: " + loaded);
		// the dipper's dig sounds at the face, out of the camera's hearing; the dump into the truck is heard
		heard("pit_big", "wildcatter:motor_hum", "tailings:muck_tip");
	}

	/**
	 * The blasthole drill as its four parts (open-pit-p3-blasting.md, As built: four parts): crawlers, deck, mast and dust collector
	 * standing on a stone bench, a trailing cable from a pit switch house to the crawlers. GO lifts them into one drill, which drills a
	 * 1 x 3 pattern on its cable (ten times fast) and, at STOP, sets its four parts down where it stands.
	 */
	private void pitDrillParts(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		BlockPos b = new BlockPos(1500, y + 8, 2100).offset(0, -59, 0);   // b + (x, 60, z) is the bench's floor
		Object[] v = new Object[2];
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			for (int x = -12; x <= 56; x++) {
				for (int z = -12; z <= 50; z++) {
					for (int yy = 36; yy <= 92; yy++) {
						level.setBlock(b.offset(x, yy, z), (yy <= 59 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), Block.UPDATE_CLIENTS);
					}
				}
			}
			BlockPos at = b.offset(12, 60, 6);
			for (dev.wildcatter.tailings.pit.BlastholeDrillLayout.Part p : dev.wildcatter.tailings.pit.BlastholeDrillLayout.Part.values()) {
				int[] o = p.offset();
				part(level, TailingsBlocks.plantBlock(p.machine()), at.offset(o[0], o[1], o[2]));
			}
			part(level, TailingsBlocks.PIT_SWITCH_HOUSE, b.offset(2, 60, 30));
			var house = (dev.wildcatter.tailings.block.PitSwitchHouseBlockEntity) level.getBlockEntity(b.offset(2, 60, 30));
			house.forceSupply(true);
			ItemStack reel = new ItemStack(dev.wildcatter.tailings.TailingsItems.TRAILING_CABLE);
			dev.wildcatter.tailings.item.TrailingCableItem.pickUp(reel, house);
			long[] from = dev.wildcatter.tailings.item.TrailingCableItem.from(reel);
			var crawlers = (dev.wildcatter.tailings.block.BlastholeDrillBlockEntity) level.getBlockEntity(at);
			System.out.println("[tailings-test] pit_drill_parts: cable " + crawlers.couple(level, BlockPos.of(from[0]), (int) from[1]) + "; " + crawlers.status());
			crawlers.setting("Rows", 1);
			crawlers.setting("Columns", 3);
			crawlers.fast(10);
			v[0] = house;
			v[1] = crawlers;
		});
		server.runCommand("tp @p " + (b.getX() + 42) + " " + (b.getY() + 78) + " " + (b.getZ() + 38) + " 135 18");
		context.waitTicks(60);
		context.takeScreenshot("tailings-pit-drill-parts-standing");
		Filming film = film(context, world, "pit_drill_parts");
		java.util.UUID name = server.computeOnServer(srv -> {
			var house = (dev.wildcatter.tailings.block.PitSwitchHouseBlockEntity) v[0];
			System.out.println("[tailings-test] pit_drill_parts: outlet " + house.close(0));
			var crawlers = (dev.wildcatter.tailings.block.BlastholeDrillBlockEntity) v[1];
			java.util.UUID id = crawlers.machine();
			System.out.println("[tailings-test] pit_drill_parts: " + crawlers.run(srv.overworld()));
			return id;
		});
		context.waitTicks(40);
		context.takeScreenshot("tailings-pit-drill-parts-lifted");
		boolean shotDrilling = false;
		String said = "";
		for (int t = 0; t < 300; t++) {
			context.waitTicks(10);
			said = server.computeOnServer(srv -> srv.overworld().getEntity(name) instanceof dev.wildcatter.tailings.entity.BlastholeDrillEntity d
					? (d.done() ? "DONE " : "") + d.lift() + " " + d.status() : "gone");
			if (t % 20 == 0) {
				System.out.println("[tailings-test] pit_drill_parts: " + said);
			}
			if (!shotDrilling && !said.startsWith("DONE") && !said.startsWith("0.0 ") && !said.startsWith("gone")) {
				context.waitTicks(20);
				context.takeScreenshot("tailings-pit-drill-parts-drilling");
				shotDrilling = true;
			}
			if (said.startsWith("DONE") || said.startsWith("gone")) {
				break;
			}
		}
		context.takeScreenshot("tailings-pit-drill-parts-done");
		String down = server.computeOnServer(srv -> srv.overworld().getEntity(name) instanceof dev.wildcatter.tailings.entity.BlastholeDrillEntity d
				? d.stopAndSetDown(srv.overworld()) : "gone");
		System.out.println("[tailings-test] pit_drill_parts: STOP " + down);
		context.waitTicks(40);
		context.takeScreenshot("tailings-pit-drill-parts-set-down");
		film.stop();
		require(said.startsWith("DONE"), "the drill should drill its 1 x 3 pattern: " + said);
		require(down.startsWith("set down"), "STOP should set its parts down: " + down);
	}

	/**
	 * The walking dragline (dragline.md, P6), the spec's film: built from its parts on a bench of grass and dirt over a bauxite seam,
	 * beside the last strip's hole; its trailing cable from a pit switch house. RUN lifts it into one machine. It digs the near end of
	 * its strip from the top down, swinging and casting each bucket into the old hole, where the spoil settles; with nothing left in its
	 * reach it walks on 2 m at a step to the strip's far end, digs it and reads DONE, the seam uncovered. Its cycles run ten times fast.
	 */
	private void dragline(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		BlockPos b = new BlockPos(1100, y + 8, 1700).offset(0, -59, 0);   // b + (x, 60, z) is the bench's floor
		Object[] v = new Object[2];
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			Block bauxite = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.parse("wildcatter:bauxite_ore"));
			for (int x = -20; x <= 100; x++) {
				for (int z = -85; z <= 60; z++) {
					boolean strip = x >= 40 && x <= 49 && z >= -52 && z <= 17;
					boolean hole = x >= 56 && x <= 78 && z >= -70 && z <= 30;   // the last strip, its seam taken
					boolean dug = strip && z >= -46 && z <= 5;                 // this strip's middle, already uncovered
					for (int yy = 50; yy <= 59; yy++) {
						BlockState st;
						if (hole && yy >= 55) {
							st = Blocks.AIR.defaultBlockState();
						} else if (strip && yy >= 57) {
							st = dug ? Blocks.AIR.defaultBlockState() : (yy == 59 ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState();
						} else if (yy == 55 || yy == 56) {
							st = bauxite.defaultBlockState();
						} else {
							st = (yy == 59 ? Blocks.GRASS_BLOCK : yy >= 57 ? Blocks.DIRT : Blocks.STONE).defaultBlockState();
						}
						level.setBlock(b.offset(x, yy, z), st, Block.UPDATE_CLIENTS);
					}
				}
			}
			BlockPos at = b.offset(20, 60, 10);
			for (dev.wildcatter.tailings.pit.DraglineLayout.Part p : dev.wildcatter.tailings.pit.DraglineLayout.Part.values()) {
				int[] o = p.offset();
				part(level, TailingsBlocks.plantBlock(p.machine()), at.offset(o[0], o[1], o[2]));
			}
			part(level, TailingsBlocks.PIT_SWITCH_HOUSE, b.offset(2, 60, 40));
			var house = (dev.wildcatter.tailings.block.PitSwitchHouseBlockEntity) level.getBlockEntity(b.offset(2, 60, 40));
			house.forceSupply(true);
			ItemStack reel = new ItemStack(dev.wildcatter.tailings.TailingsItems.TRAILING_CABLE);
			dev.wildcatter.tailings.item.TrailingCableItem.pickUp(reel, house);
			long[] from = dev.wildcatter.tailings.item.TrailingCableItem.from(reel);
			var tub = (dev.wildcatter.tailings.block.DraglineBlockEntity) level.getBlockEntity(at);
			System.out.println("[tailings-test] dragline: cable " + tub.couple(level, BlockPos.of(from[0]), (int) from[1]));
			tub.job().set(0, 10);   // a 10 m strip, 70 m long, to the seam 3 m down, casting right
			tub.job().set(1, 70);
			tub.job().set(2, 3);
			v[0] = house;
			v[1] = tub;
		});
		server.runCommand("tp @p " + (b.getX() + 78) + " " + (b.getY() + 98) + " " + (b.getZ() - 28) + " 90 32");
		context.waitTicks(80);
		context.takeScreenshot("tailings-dragline-parts");
		Filming film = film(context, world, "dragline");
		java.util.UUID name = server.computeOnServer(srv -> {
			var house = (dev.wildcatter.tailings.block.PitSwitchHouseBlockEntity) v[0];
			System.out.println("[tailings-test] dragline: outlet " + house.close(0));
			var tub = (dev.wildcatter.tailings.block.DraglineBlockEntity) v[1];
			java.util.UUID id = tub.machine();
			System.out.println("[tailings-test] dragline: " + tub.run(srv.overworld()));
			if (srv.overworld().getEntity(id) instanceof dev.wildcatter.tailings.entity.DraglineEntity d) {
				d.fastCycles(10);
			}
			return id;
		});
		context.waitTicks(60);
		context.takeScreenshot("tailings-dragline-lifted");
		boolean walkShot = false;
		String said = "";
		for (int t = 0; t < 420; t++) {
			context.waitTicks(10);
			said = server.computeOnServer(srv -> srv.overworld().getEntity(name) instanceof dev.wildcatter.tailings.entity.DraglineEntity d
					? (d.walking() ? "walking; " : "") + d.mode() + "; " + d.status() : "gone");
			if (t % 20 == 0) {
				System.out.println("[tailings-test] dragline: " + said);
			}
			if (t == 6) {
				context.takeScreenshot("tailings-dragline-digging");
			}
			if (t == 14) {
				server.runCommand("tp @p " + (b.getX() + 58) + " " + (b.getY() + 84) + " " + (b.getZ() + 48) + " 160 22");
			}
			if (t == 24) {
				context.takeScreenshot("tailings-dragline-casting");
			}
			if (!walkShot && said.startsWith("walking")) {
				walkShot = true;
				server.runCommand("tp @p " + (b.getX() - 8) + " " + (b.getY() + 66) + " " + (b.getZ() + 18) + " -90 6");
				context.waitTicks(40);
				context.takeScreenshot("tailings-dragline-walking");
			}
			if (said.startsWith("DONE")) {
				break;
			}
		}
		server.runCommand("tp @p " + (b.getX() + 58) + " " + (b.getY() + 84) + " " + (b.getZ() + 48) + " 160 22");
		context.waitTicks(60);
		context.takeScreenshot("tailings-dragline-done");
		film.stop();
		int left = server.computeOnServer(srv -> {
			int n = 0;
			for (int x = 40; x <= 49; x++) {
				for (int z = -52; z <= 17; z++) {
					for (int yy = 57; yy <= 59; yy++) {
						if (!srv.overworld().getBlockState(b.offset(x, yy, z)).isAir()) {
							if (n++ < 4) {
								System.out.println("[tailings-test] dragline: left at " + x + "," + yy + "," + z + " " + srv.overworld().getBlockState(b.offset(x, yy, z)));
							}
						}
					}
				}
			}
			return n;
		});
		System.out.println("[tailings-test] dragline: " + said + "; " + left + " blocks left over the seam in its strip");
		require(left == 0, "the strip uncovered to the seam: " + left + " left");
		require(said.startsWith("DONE"), "the dragline should uncover its strip and read DONE: " + said);
		require(walkShot, "the dragline should have walked");
		heard("dragline", "wildcatter:motor_hum", "tailings:muck_tip");
	}

	private static BlockState heavyBelt(Direction.Axis axis) {
		return TailingsBlocks.HEAVY_BELT_CONVEYOR.defaultBlockState().setValue(BeltConveyorBlock.AXIS, axis);
	}

	private static void fillBox(ServerLevel level, BlockPos o, Block block, int x0, int x1, int y0, int y1, int z0, int z1) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				for (int yy = y0; yy <= y1; yy++) {
					level.setBlock(o.offset(x, yy, z), block.defaultBlockState(), Block.UPDATE_CLIENTS);
				}
			}
		}
	}

	/**
	 * P7, the pit line (primary-gyratory-stockpile.md, sag-mill-line.md): an ultra truck on its bench tips 363 t of copper ore into the
	 * gyratory's dump pocket; the gyratory crushes into the surge pocket and the primary apron feeder sends it up a 60 m heavy belt to the
	 * stockpile head, dropping it onto a pile of 1,500 blocks; three reclaim feeders in the tunnel under the pile draw it past the belt
	 * weigher and up a heavy belt to the SAG mill, whose undersize goes through the pump, the cyclones and the large ball mill. Every part
	 * on its forced motors at the real rate. Built on the flat world's ground, never below it.
	 */
	private void p7Line(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		BlockPos o = new BlockPos(1100, y, 2100);
		final int sy = 6, sz = 149;
		Object[] v = new Object[16];
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			net.minecraft.world.level.ChunkPos c0 = net.minecraft.world.level.ChunkPos.containing(o.offset(-30, 0, -50));
			net.minecraft.world.level.ChunkPos c1 = net.minecraft.world.level.ChunkPos.containing(o.offset(70, 0, 200));
			for (int cx = c0.x(); cx <= c1.x(); cx++) {
				for (int cz = c0.z(); cz <= c1.z(); cz++) {
					level.setChunkForced(cx, cz, true);
				}
			}
			fillBox(level, o, Blocks.AIR, -25, 40, 0, 45, -45, 190);
			// the primary: the apron feeder at the ground, the surge pocket, the gyratory, the dump pocket 18 m up, the breaker on its rim
			PlantBlockEntity feeder = plant(level, Machine.PRIMARY_APRON_FEEDER, o.offset(5, 0, 3));
			PlantBlockEntity surge = plant(level, Machine.SURGE_POCKET, o.offset(3, 2, 1));
			PlantBlockEntity crusher = plant(level, Machine.GYRATORY_CRUSHER, o.offset(4, 8, 2));
			part(level, TailingsBlocks.GYRATORY_POCKET, o.offset(0, 18, 0));
			PlantBlockEntity breaker = plant(level, Machine.ROCK_BREAKER, o.offset(12, 26, 2));
			// the trucks' bench north of it, its dump wall at the pocket's rim
			fillBox(level, o, Blocks.STONE, -2, 15, 0, 25, -40, -3);
			fillBox(level, o, Blocks.STONE, -2, 15, 0, 21, -2, -1);
			part(level, TailingsBlocks.TRUCK_DUMP_WALL, o.offset(1, 22, -2));
			// the stockpile conveyor off the feeder's south face, 1 in 3 up to the head
			int by = 0;
			for (int z = 15; z <= 75; z++) {
				if (z > 15 && (z - 15) % 3 == 0) {
					by++;
				}
				level.setBlock(o.offset(6, by, z), heavyBelt(Direction.Axis.Z), Block.UPDATE_ALL);
			}
			PlantBlockEntity stackDrive = plant(level, Machine.HEAVY_CONVEYOR_DRIVE, o.offset(7, by, 73));
			PlantBlockEntity head = plant(level, Machine.STOCKPILE_HEAD, o.offset(5, by - 4, 76));
			// the stockpile's bench with the reclaim tunnel in it, its roof open over each feeder's north end
			fillBox(level, o, Blocks.SMOOTH_STONE, -16, 28, 0, 4, 58, 100);
			fillBox(level, o, Blocks.AIR, 6, 9, 1, 3, 62, 100);
			PlantBlockEntity[] feeders = new PlantBlockEntity[3];
			int[] at = {73, 79, 85};
			for (int i = 0; i < 3; i++) {
				feeders[i] = plant(level, Machine.RECLAIM_FEEDER, o.offset(6, 2, at[i]));
				fillBox(level, o, Blocks.AIR, 6, 7, 4, 4, at[i], at[i]);
			}
			BlockPos tip = o.offset(6, 30, 79);
			for (int i = 0; i < 1500; i++) {
				dev.wildcatter.tailings.pit.Loose.muck(level, tip, TailingsBlocks.STOCKPILE_ROCK.defaultBlockState(), java.util.Map.of("minecraft:copper_ore", 3));
			}
			// the SAG feed belt: along the tunnel under the feeders, out and up 1 in 3 over the SAG's feed chute; the weigher beside it
			int ry = 1;
			for (int z = 70; z <= sz; z++) {
				if (z > 100 && (z - 100) % 3 == 0) {
					ry++;
				}
				level.setBlock(o.offset(6, ry, z), heavyBelt(Direction.Axis.Z), Block.UPDATE_ALL);
			}
			PlantBlockEntity sagDrive = plant(level, Machine.HEAVY_CONVEYOR_DRIVE, o.offset(7, ry, sz - 2));
			PlantBlockEntity weigher = plant(level, Machine.BELT_WEIGHER, o.offset(7, 1, 92));
			// the SAG line on its slab, as the NeoForge scenes lay it
			fillBox(level, o, Blocks.SMOOTH_STONE, -2, 22, 0, sy - 2, sz, sz + 36);
			fillBox(level, o, Blocks.AIR, 17, 22, 0, sy - 2, sz + 8, sz + 19);
			PlantBlockEntity sag = plant(level, Machine.SAG_MILL, o.offset(1, sy, sz));
			PlantBlockEntity pump = plant(level, Machine.CYCLONE_FEED_PUMP, o.offset(4, sy, sz + 14));
			PlantBlockEntity cluster = plant(level, Machine.CYCLONE_CLUSTER_LARGE, o.offset(5, sy, sz + 22));
			PlantBlockEntity ball = plant(level, Machine.BALL_MILL_LARGE, o.offset(11, sy, sz + 20));
			pipe(level, o.offset(5, sy, sz + 19), o.offset(5, sy, sz + 20), o.offset(5, sy, sz + 21));
			pipe(level, o.offset(11, sy, sz + 36), o.offset(11, sy - 1, sz + 36), o.offset(10, sy - 1, sz + 36), o.offset(9, sy - 1, sz + 36), o.offset(8, sy - 1, sz + 36));
			for (int z = sz + 35; z >= sz + 16; z--) {
				pipe(level, o.offset(8, sy - 1, z));
			}
			pipe(level, o.offset(8, sy, sz + 16));
			for (int x = 12; x <= 17; x++) {
				level.setBlock(o.offset(x, sy, sz + 10), heavyBelt(Direction.Axis.X), Block.UPDATE_ALL);
			}
			PlantBlockEntity pebbleDrive = plant(level, Machine.HEAVY_CONVEYOR_DRIVE, o.offset(16, sy + 1, sz + 8));
			PlantBlockEntity pebbles = plant(level, Machine.PEBBLE_CRUSHER, o.offset(18, sy - 5, sz + 9));
			for (int z = sz + 12; z <= sz + 18; z++) {
				level.setBlock(o.offset(19, sy - 6, z), heavyBelt(Direction.Axis.Z), Block.UPDATE_ALL);
			}
			PlantBlockEntity returnDrive = plant(level, Machine.HEAVY_CONVEYOR_DRIVE, o.offset(20, sy - 6, sz + 16));
			level.setBlock(o.offset(19, sy - 6, sz + 19), Blocks.CHEST.defaultBlockState(), Block.UPDATE_ALL);
			dev.wildcatter.tailings.plant.RockLoad charge = new dev.wildcatter.tailings.plant.RockLoad();
			charge.add(dev.wildcatter.tailings.rock.Rock.COPPER, dev.wildcatter.tailings.rock.SizeClass.CRUSHED, dev.wildcatter.tailings.plant.PitLine.SAG_NORMAL_CHARGE_KG);
			sag.receive(charge);
			PlantBlockEntity[] all = {feeder, crusher, breaker, stackDrive, feeders[0], feeders[1], feeders[2], sagDrive, sag, pump, ball, pebbleDrive, pebbles, returnDrive};
			for (PlantBlockEntity part : all) {
				part.forceRunning();
			}
			var truck = dev.wildcatter.tailings.TailingsEntities.ULTRA_HAUL_TRUCK.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
			truck.setPos(o.getX() + 7.0, o.getY() + 26, o.getZ() - 3.0 - truck.spec().length() / 2);
			truck.setYRot(180);
			truck.setFuel(truck.tank());
			truck.load().add("minecraft:copper_ore", 363_000);
			truck.refreshLoad();
			level.addFreshEntity(truck);
			v[0] = truck;
			v[1] = crusher;
			v[2] = head;
			v[3] = feeders;
			v[4] = weigher;
			v[5] = sag;
			v[6] = cluster;
			v[7] = pump;
			v[8] = ball;
			v[9] = all;
			v[10] = surge;
		});
		Runnable water = () -> server.runOnServer(srv -> {
			((PlantBlockEntity) v[5]).addWater(100_000);
			((PlantBlockEntity) v[7]).addWater(100_000);
			((PlantBlockEntity) v[6]).out().give(dev.wildcatter.fluid.Product.FINES_SLURRY, Double.MAX_VALUE);
		});
		water.run();
		server.runCommand("effect give @p minecraft:night_vision 600 0 true");
		server.runCommand("tp @p " + (o.getX() + 30) + " " + (o.getY() + 38) + " " + (o.getZ() - 20) + " 44 23");
		context.waitTicks(60);
		context.takeScreenshot("tailings-p7-primary");
		Filming film = film(context, world, "p7_line");
		server.runOnServer(srv -> ((dev.wildcatter.tailings.entity.UltraHaulTruckEntity) v[0]).testDrive(new net.minecraft.world.entity.player.Input(false, false, false, false, true, false, false)));
		context.waitTicks(10);
		server.runOnServer(srv -> ((dev.wildcatter.tailings.entity.UltraHaulTruckEntity) v[0]).testDrive(net.minecraft.world.entity.player.Input.EMPTY));
		String[] shots = {"tailings-p7-tipping", "tailings-p7-stockpile", "tailings-p7-reclaim", "tailings-p7-sag", "tailings-p7-sag-close"};
		for (int t = 0; t < 90; t++) {
			context.waitTicks(20);
			water.run();
			if (t == 18) {
				context.takeScreenshot(shots[0]);
				server.runCommand("tp @p " + (o.getX() + 34) + " " + (o.getY() + 22) + " " + (o.getZ() + 58) + " 53 19");
			}
			if (t == 38) {
				context.takeScreenshot(shots[1]);
				server.runCommand("tp @p " + (o.getX() + 8) + " " + (o.getY() + 2) + " " + (o.getZ() + 64) + " 0 8");
			}
			if (t == 52) {
				context.takeScreenshot(shots[2]);
				server.runCommand("tp @p " + (o.getX() + 36) + " " + (o.getY() + 24) + " " + (o.getZ() + sz - 12) + " 49 21");
			}
			if (t == 72) {
				context.takeScreenshot(shots[3]);
				server.runCommand("tp @p " + (o.getX() + 26) + " " + (o.getY() + 12) + " " + (o.getZ() + sz + 28) + " 120 15");
			}
			if (t % 10 == 0) {
				server.runOnServer(srv -> {
					for (PlantBlockEntity part : (PlantBlockEntity[]) v[9]) {
						System.out.println("[tailings-test] p7_line: " + part.inspect().getString());
					}
					System.out.println("[tailings-test] p7_line: " + ((PlantBlockEntity) v[4]).inspect().getString());
					System.out.println("[tailings-test] p7_line: " + ((PlantBlockEntity) v[6]).inspect().getString());
				});
			}
		}
		context.takeScreenshot(shots[4]);
		film.stop();
		double[] got = server.computeOnServer(srv -> {
			double drawn = 0;
			for (PlantBlockEntity f : (PlantBlockEntity[]) v[3]) {
				drawn += f.pit().drawnKg();
			}
			return new double[] {((PlantBlockEntity) v[10]).hold().total() + ((PlantBlockEntity) v[2]).pit().stackedKg(), ((PlantBlockEntity) v[2]).pit().dropped(), drawn,
					((PlantBlockEntity) v[4]).pit().totalKg(), ((PlantBlockEntity) v[6]).pit().totalKg(), ((dev.wildcatter.tailings.entity.UltraHaulTruckEntity) v[0]).load().total()};
		});
		System.out.printf("[tailings-test] p7_line end: %.0f kg crushed, %.0f blocks stacked, %.0f kg reclaimed, %.0f kg weighed, %.0f kg classified, %.0f kg left in the truck%n",
				got[0], got[1], got[2], got[3], got[4], got[5]);
		require(got[5] < 1, "the ultra should tip its load into the gyratory's pocket");
		require(got[0] > 20_000, "the gyratory should crush the load");
		require(got[1] >= 1, "the stockpile head should drop blocks onto the pile");
		require(got[2] > 10_000 && got[3] > 10_000, "the reclaim feeders should draw the pile past the weigher");
		require(got[4] > 10_000, "the SAG line should classify its undersize");
		heard("p7_line", "tailings:gyratory_crusher", "tailings:sag_mill", "tailings:large_ball_mill", "tailings:slurry_pump", "tailings:cone_crusher");
	}

	/**
	 * The pit line's flotation (pit-flotation.md, P7c): fines slurry through the large conditioning tank into a row of eight tank cells,
	 * their concentrate through two column cleaners to the concentrate thickener and filter, the row's tails into the 45 m thickener and
	 * its underflow over the rim of a lined cell; the large blower's air line over the cells' tops.
	 */
	private void p7Flotation(ClientGameTestContext context, TestSingleplayerContext world, TestServerContext server) {
		BlockPos o = new BlockPos(1500, y, 2600);
		Object[] v = new Object[8];
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			net.minecraft.world.level.ChunkPos c0 = net.minecraft.world.level.ChunkPos.containing(o.offset(-40, 0, -30));
			net.minecraft.world.level.ChunkPos c1 = net.minecraft.world.level.ChunkPos.containing(o.offset(60, 0, 145));
			for (int cx = c0.x(); cx <= c1.x(); cx++) {
				for (int cz = c0.z(); cz <= c1.z(); cz++) {
					level.setChunkForced(cx, cz, true);
				}
			}
			fillBox(level, o, Blocks.AIR, -25, 35, 0, 20, -5, 135);
			Block tubing = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("wildcatter", "air_tubing"));
			PlantBlockEntity source = plant(level, Machine.CYCLONE, o);
			pipe(level, o.offset(0, 0, 2), o.offset(1, 0, 2));
			PlantBlockEntity tank = plant(level, Machine.CONDITIONING_TANK_LARGE, o.offset(0, 0, 3));
			pipe(level, o.offset(3, 0, 11));
			PlantBlockEntity[] cells = new PlantBlockEntity[8];
			for (int k = 0; k < 8; k++) {
				int z = 12 + 8 * k;
				cells[k] = plant(level, Machine.TANK_CELL, o.offset(0, 0, z));
				pipe(level, o.offset(3, 0, z + 7));
				for (int dz = 0; dz < 8; dz++) {
					if (z + dz <= 74) {
						pipe(level, o.offset(7, 0, z + dz));   // the concentrate header along their east launders
					}
					level.setBlock(o.offset(3, 7, z + dz), tubing.defaultBlockState(), Block.UPDATE_ALL);   // the air line over their tops
				}
			}
			// the blower beside cell 1, its air up into the line
			PlantBlockEntity blower = plant(level, Machine.FLOTATION_BLOWER_LARGE, o.offset(9, 0, 12));
			for (int x = 4; x <= 10; x++) {
				level.setBlock(o.offset(x, 7, 13), tubing.defaultBlockState(), Block.UPDATE_ALL);
			}
			for (int dy = 4; dy <= 6; dy++) {
				level.setBlock(o.offset(10, dy, 13), tubing.defaultBlockState(), Block.UPDATE_ALL);
			}
			// two column cleaners off the header, their air off the line, their cleaned concentrate to the concentrate thickener and filter
			PlantBlockEntity[] columns = {plant(level, Machine.COLUMN_CELL, o.offset(8, 0, 40)), plant(level, Machine.COLUMN_CELL, o.offset(8, 0, 46))};
			pipe(level, o.offset(8, 0, 39), o.offset(8, 0, 45));
			for (int x = 4; x <= 7; x++) {
				level.setBlock(o.offset(x, 7, 41), tubing.defaultBlockState(), Block.UPDATE_ALL);
				level.setBlock(o.offset(x, 7, 47), tubing.defaultBlockState(), Block.UPDATE_ALL);
			}
			pipe(level, o.offset(11, 0, 44), o.offset(12, 0, 44), o.offset(13, 0, 44), o.offset(14, 0, 44), o.offset(15, 0, 44));
			pipe(level, o.offset(11, 0, 50), o.offset(11, 1, 50), o.offset(12, 1, 50), o.offset(13, 1, 50), o.offset(13, 1, 49), o.offset(13, 1, 48), o.offset(13, 1, 47),
					o.offset(13, 1, 46), o.offset(13, 1, 45), o.offset(13, 1, 44));
			PlantBlockEntity concThickener = plant(level, Machine.THICKENER, o.offset(15, 0, 45));
			pipe(level, o.offset(18, 0, 53));
			PlantBlockEntity filter = plant(level, Machine.FILTER, o.offset(17, 0, 54));
			// the row's tails into the 45 m thickener, its underflow over the rim of a lined cell to the south
			PlantBlockEntity thickener = plant(level, Machine.TAILINGS_THICKENER_LARGE, o.offset(-19, 0, 76));
			Block liner = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("wildcatter", "cell_liner"));
			for (int x = -6; x <= 12; x++) {
				for (int z = 124; z <= 134; z++) {
					level.setBlock(o.offset(x, 0, z), liner.defaultBlockState(), Block.UPDATE_ALL);
					if (x == -6 || x == 12 || z == 124 || z == 134) {
						level.setBlock(o.offset(x, 1, z), liner.defaultBlockState(), Block.UPDATE_ALL);
						level.setBlock(o.offset(x, 2, z), liner.defaultBlockState(), Block.UPDATE_ALL);
					}
				}
			}
			level.setBlock(o.offset(3, 1, 129), BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("wildcatter", "decant_tower")).defaultBlockState(), Block.UPDATE_ALL);
			pipe(level, o.offset(3, 0, 121), o.offset(3, 1, 121), o.offset(3, 2, 121), o.offset(3, 3, 121));
			for (int z = 122; z <= 129; z++) {
				pipe(level, o.offset(3, 3, z));
			}
			pipe(level, o.offset(3, 2, 129));
			Block water = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("wildcatter", "pipe"));
			for (int x = 26; x <= 30; x++) {
				level.setBlock(o.offset(x, 0, 98), water.defaultBlockState(), Block.UPDATE_ALL);   // the overflow water's line back to the plant
			}
			for (PlantBlockEntity part : cells) {
				part.forceRunning();
			}
			for (PlantBlockEntity part : new PlantBlockEntity[] {tank, blower, columns[0], columns[1], concThickener, filter, thickener}) {
				part.forceRunning();
			}
			for (String reagent : new String[] {"lime", "xanthate", "mibc"}) {
				net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(BuiltInRegistries.ITEM.getValue(dev.wildcatter.tailings.Tailings.id(reagent)), 64);
				while (!stack.isEmpty() && tank.offer(stack)) {
					// a stack of each into the hopper
				}
			}
			v[0] = source;
			v[1] = tank;
			v[2] = cells;
			v[3] = columns;
			v[4] = concThickener;
			v[5] = filter;
			v[6] = thickener;
			v[7] = blower;
		});
		String copper = dev.wildcatter.tailings.rock.Mineral.COPPER.mineralItemId();
		Runnable feed = () -> server.runOnServer(srv -> {
			PlantBlockEntity source = (PlantBlockEntity) v[0];
			double short_ = 3000 - source.out().held(dev.wildcatter.fluid.Product.FINES_SLURRY);
			if (short_ > 0) {
				source.out().offer(dev.wildcatter.fluid.Product.FINES_SLURRY, short_, dev.wildcatter.fluid.SlurryAssay.of(java.util.Map.of(copper, 0.004)));
			}
			for (PlantBlockEntity column : (PlantBlockEntity[]) v[3]) {
				column.out().give(dev.wildcatter.fluid.Product.TAILS_SLURRY, Double.MAX_VALUE);   // their water, back to cell 1 in a real plant
			}
		});
		feed.run();
		server.runCommand("effect give @p minecraft:night_vision 600 0 true");
		server.runCommand("tp @p " + (o.getX() + 22) + " " + (o.getY() + 17) + " " + (o.getZ() + 2) + " 48 28");
		context.waitTicks(60);
		Filming film = film(context, world, "p7_flotation");
		String[] shots = {"tailings-p7c-row", "tailings-p7c-cells", "tailings-p7c-columns", "tailings-p7c-thickener", "tailings-p7c-lined-cell"};
		for (int t = 0; t < 90; t++) {
			context.waitTicks(20);
			feed.run();
			if (t == 16) {
				context.takeScreenshot(shots[0]);
				server.runCommand("tp @p " + (o.getX() + 14) + " " + (o.getY() + 12) + " " + (o.getZ() + 22) + " 125 32");
			}
			if (t == 34) {
				context.takeScreenshot(shots[1]);
				server.runCommand("tp @p " + (o.getX() + 24) + " " + (o.getY() + 9) + " " + (o.getZ() + 34) + " 58 12");
			}
			if (t == 52) {
				context.takeScreenshot(shots[2]);
				server.runCommand("tp @p " + (o.getX() + 34) + " " + (o.getY() + 30) + " " + (o.getZ() + 70) + " 47 36");
			}
			if (t == 72) {
				context.takeScreenshot(shots[3]);
				server.runCommand("tp @p " + (o.getX() + 18) + " " + (o.getY() + 12) + " " + (o.getZ() + 118) + " 54 33");
			}
			if (t % 10 == 0) {
				server.runOnServer(srv -> {
					System.out.println("[tailings-test] p7_flotation: " + ((PlantBlockEntity) v[1]).inspect().getString());
					for (PlantBlockEntity cell : (PlantBlockEntity[]) v[2]) {
						System.out.println("[tailings-test] p7_flotation: " + cell.inspect().getString());
					}
					for (PlantBlockEntity column : (PlantBlockEntity[]) v[3]) {
						System.out.println("[tailings-test] p7_flotation: " + column.inspect().getString());
					}
					for (int i = 4; i <= 7; i++) {
						System.out.println("[tailings-test] p7_flotation: " + ((PlantBlockEntity) v[i]).inspect().getString());
					}
				});
			}
		}
		context.takeScreenshot(shots[4]);
		film.stop();
		double[] got = server.computeOnServer(srv -> {
			double floated = 0;
			int floating = 0;
			for (PlantBlockEntity cell : (PlantBlockEntity[]) v[2]) {
				floated += cell.pit().totalKg();
				floating += cell.pit().totalKg() > 0 ? 1 : 0;
			}
			var tower = (dev.wildcatter.block.DecantTowerBlockEntity) srv.overworld().getBlockEntity(o.offset(3, 1, 129));
			PlantBlockEntity filter = (PlantBlockEntity) v[5];
			int nuggets = filter.countIn(new int[] {1, 2}, dev.wildcatter.tailings.block.Feeds.stack(dev.wildcatter.tailings.rock.Mineral.COPPER.nuggetId(), 1))
					+ 9 * filter.countIn(new int[] {1, 2}, dev.wildcatter.tailings.block.Feeds.stack(dev.wildcatter.tailings.rock.Mineral.COPPER.phaseOneProductId(), 1));
			return new double[] {floated, floating, nuggets, tower == null ? 0 : tower.settledKg()};
		});
		System.out.printf("[tailings-test] p7_flotation end: %.0f kg floated, %.0f cells floating, %.0f nuggets paid, %.0f kg settled in the lined cell%n", got[0], got[1], got[2], got[3]);
		require(got[1] == 8, "all eight cells should float");
		require(got[2] > 0, "the filter should pay the row's concentrate");
		require(got[3] > 0, "the large thickener's underflow should settle in the lined cell");
		heard("p7_flotation", "tailings:tank_cell", "tailings:agitator");
	}
}
