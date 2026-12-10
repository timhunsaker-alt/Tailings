package dev.wildcatter.tailings.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.wildcatter.tailings.Tailings;
import dev.wildcatter.tailings.entity.HaulTruckEntity;
import dev.wildcatter.tailings.entity.PitVehicleEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/**
 * Draws a haul truck or wheel loader at its real size where its entity is, turned to its heading, with the truck's body tipped or the
 * loader's arms lifted as the entity says (open-pit.md). The model's ground is its root, so nothing is offset.
 */
public class PitVehicleRenderer extends EntityRenderer<PitVehicleEntity, PitVehicleRenderer.PitState> {
	private static final Identifier TRUCK_TEXTURE = Tailings.id("textures/entity/haul_truck.png");
	private static final Identifier LOADER_TEXTURE = Tailings.id("textures/entity/wheel_loader.png");
	private static final Identifier DRILL_TEXTURE = Tailings.id("textures/entity/blasthole_drill.png");
	private static final Identifier EMULSION_TEXTURE = Tailings.id("textures/entity/emulsion_truck.png");
	private static final Identifier DOZER_TEXTURE = Tailings.id("textures/entity/track_dozer.png");
	private static final Identifier ULTRA_TEXTURE = Tailings.id("textures/entity/ultra_haul_truck.png");
	private static final Identifier HYD_TEXTURE = Tailings.id("textures/entity/hydraulic_shovel.png");
	private static final Identifier ROPE_TEXTURE = Tailings.id("textures/entity/rope_shovel.png");
	private static final Identifier DRAGLINE_TEXTURE = Tailings.id("textures/entity/dragline.png");

	private final HaulTruckModel truck;
	private final WheelLoaderModel loader;
	private final BlastholeDrillModel drill;
	private final EmulsionTruckModel emulsion;
	private final TrackDozerModel dozer;
	private final UltraHaulTruckModel ultra;
	private final HydraulicShovelModel hydraulic;
	private final RopeShovelModel rope;
	private final DraglineModel dragline;

	public PitVehicleRenderer(EntityRendererProvider.Context context) {
		super(context);
		truck = new HaulTruckModel(context.bakeLayer(HaulTruckModel.LAYER));
		loader = new WheelLoaderModel(context.bakeLayer(WheelLoaderModel.LAYER));
		drill = new BlastholeDrillModel(context.bakeLayer(BlastholeDrillModel.LAYER));
		emulsion = new EmulsionTruckModel(context.bakeLayer(EmulsionTruckModel.LAYER));
		dozer = new TrackDozerModel(context.bakeLayer(TrackDozerModel.LAYER));
		ultra = new UltraHaulTruckModel(context.bakeLayer(UltraHaulTruckModel.LAYER));
		hydraulic = new HydraulicShovelModel(context.bakeLayer(HydraulicShovelModel.LAYER));
		rope = new RopeShovelModel(context.bakeLayer(RopeShovelModel.LAYER));
		dragline = new DraglineModel(context.bakeLayer(DraglineModel.LAYER));
	}

	@Override
	public PitState createRenderState() {
		return new PitState();
	}

	@Override
	public boolean shouldRender(PitVehicleEntity entity, Frustum frustum, double cameraX, double cameraY, double cameraZ, float partialTick) {
		// its trailing cable runs far from it, to the switch house: drawn while the machine is tracked at all
		if (entity instanceof dev.wildcatter.tailings.entity.DraglineEntity) {
			return entity.cableHouse().isPresent() || frustum.isVisible(entity.getBoundingBox().inflate(80.0, 40.0, 80.0));   // its boom reaches 72 m out and 45 m up
		}
		if (!entity.shownPour().globs().isEmpty()) {
			return frustum.isVisible(entity.getBoundingBox().inflate(24.0));   // its load runs out behind it as it pours
		}
		return entity.cableHouse().isPresent() || frustum.isVisible(entity.getBoundingBox().inflate(4.0));   // the drill's box runs to its mast top
	}

	@Override
	public void extractRenderState(PitVehicleEntity entity, PitState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.shadowRadius = 2.5F;
		state.truck = entity instanceof HaulTruckEntity;
		state.kind = entity instanceof dev.wildcatter.tailings.entity.DraglineEntity ? 8 : entity instanceof dev.wildcatter.tailings.entity.RopeShovelEntity ? 7 : entity instanceof dev.wildcatter.tailings.entity.HydraulicShovelEntity ? 6 : entity instanceof dev.wildcatter.tailings.entity.UltraHaulTruckEntity ? 5 : entity instanceof dev.wildcatter.tailings.entity.BlastholeDrillEntity ? 2 : entity instanceof dev.wildcatter.tailings.entity.EmulsionTruckEntity ? 3
				: entity instanceof dev.wildcatter.tailings.entity.TrackDozerEntity ? 4 : state.truck ? 0 : 1;
		state.loaded = entity.loaded();
		state.fill = entity instanceof HaulTruckEntity t ? t.fill() : state.loaded ? 1F : 0F;
		// from where the truck is drawn, which is where the pose stands
		state.pour = PourRenderer.mesh(entity, partialTick, state.x, state.y, state.z);
		state.lift = entity.lift();
		state.hoist = NO_CABLE;
		state.chunks = NO_CABLE;
		if (entity instanceof HaulTruckEntity truck) {
			// the body eases into and out of its tip, over the same 13 s (Tim, 2026-12-10: drawn only, the dump's timing is the server's)
			state.lift = eased(truck.lift());
			if (state.kind == 0) {
				state.hoist = hoist(entity.getYRot(partialTick), state.lift);
			}
			state.chunks = chunks(truck, partialTick, state.x, state.y, state.z);
		}
		state.spin = entity.tickCount + partialTick;
		state.yaw = entity.getYRot(partialTick);
		state.roll = entity.rolled(partialTick);
		state.swing = entity instanceof dev.wildcatter.tailings.entity.PitShovelEntity shovel ? shovel.swing() : 0;
		state.cycle = entity instanceof dev.wildcatter.tailings.entity.PitShovelEntity shovel ? shovel.cycle() : 0;
		if (entity instanceof dev.wildcatter.tailings.entity.DraglineEntity d) {
			state.swing = d.swing();
			state.bucketOut = d.bucketOut();
			state.bucketUp = d.bucketUp();
			state.walk = d.walkPhase();
			state.shadowRadius = 9F;
			float[] tip = d.tipped(partialTick);
			state.tip = tip[0];
			state.tipX = tip[1];
			state.tipZ = tip[2];
			state.tipDrop = tip[3];
			state.tipShift = tip[4];
			state.tipPivot = tip[5];
			if (state.tip != 0) {
				state.shadowRadius = 0;
			}
		}
		state.groundPitch = state.groundRoll = state.groundDy = 0;
		if (state.kind == 4) {
			ground(entity, state, partialTick);
		}
		state.cable = entity.cableHouse().map(house -> cable(entity, house, partialTick)).orElse(NO_CABLE);
		state.ropes = state.kind == 7 ? ropes(state.yaw, state.swing, state.cycle) : state.kind == 8 ? draglineRopes(state) : NO_CABLE;
		state.hose = state.kind == 2 ? hose(state.yaw, state.lift) : NO_CABLE;
	}

	/** A smooth start and stop to the body's tip: smoothstep of its lift. */
	static float eased(float lift) {
		float l = Math.max(0, Math.min(1, lift));
		return l * l * (3 - 2 * l);
	}

	/** The 100 t truck's body hinge (HaulTruckModel: y 2.0, z 4.6 back) and how far its body tips at full lift, radians. */
	private static final double BODY_HINGE_Y = 2.0, BODY_HINGE_Z = 4.6, BODY_TIP = 0.84;
	/** Each hoist cylinder: its foot on the frame behind the cab, its head under the body's floor (at rest), x either side, m. */
	private static final double HOIST_X = 1.55, FOOT_Y = 1.6, FOOT_Z = -1.9, HEAD_Y = 2.75, HEAD_Z = -0.6, BARREL = 1.6;

	/**
	 * The 100 t truck's two hoist cylinders (Tim, 2026-12-10), each a barrel on the frame and two stages run out to the body's floor as
	 * it tips: the head moves with the body about its hinge, and the stages share what the cylinder has grown past its barrel.
	 */
	private static float[] hoist(float yaw, float lift) {
		double t = lift * BODY_TIP;
		double dy = HEAD_Y - BODY_HINGE_Y, dz = HEAD_Z - BODY_HINGE_Z;
		double hy = BODY_HINGE_Y + dy * Math.cos(t) - dz * Math.sin(t), hz = BODY_HINGE_Z + dz * Math.cos(t) + dy * Math.sin(t);
		double ly = hy - FOOT_Y, lz = hz - FOOT_Z, len = Math.sqrt(ly * ly + lz * lz);
		double uy = ly / len, uz = lz / len;
		double barrel = Math.min(BARREL, len), mid = Math.min(len, BARREL + (len - BARREL) / 2 + 0.15);
		float[] out = new float[36];
		int n = 0;
		for (double side : new double[] {-HOIST_X, HOIST_X}) {
			n = put(out, n, yaw, 0, side, FOOT_Y, FOOT_Z);
			n = put(out, n, yaw, 0, side, FOOT_Y + uy * barrel, FOOT_Z + uz * barrel);
			n = put(out, n, yaw, 0, side, FOOT_Y + uy * (barrel - 0.15), FOOT_Z + uz * (barrel - 0.15));
			n = put(out, n, yaw, 0, side, FOOT_Y + uy * mid, FOOT_Z + uz * mid);
			n = put(out, n, yaw, 0, side, FOOT_Y + uy * (mid - 0.15), FOOT_Z + uz * (mid - 0.15));
			n = put(out, n, yaw, 0, side, hy, hz);
		}
		return out;
	}

	/** The 100 t truck's tail lip at rest, where the load leaves the body: the floor's top at its tail edge, a load's depth up, m. */
	private static final double LIP_Y = 3.2, LIP_Z = 4.95;

	/**
	 * Where a 100 t truck's load leaves its body as drawn this frame (Tim, 2026-12-10: the stream came out under the body, at the
	 * server's lip by the hinge): the tail edge of the floor, tipped with the drawn body about its hinge. Null for any other truck,
	 * whose stream keeps the server's lip. Drawing only; the server's pour is unchanged.
	 */
	static net.minecraft.world.phys.@org.jspecify.annotations.Nullable Vec3 drawnLip(PitVehicleEntity entity, float partialTick) {
		if (entity.getClass() != HaulTruckEntity.class) {
			return null;
		}
		double t = eased(entity.lift()) * BODY_TIP;
		double dy = LIP_Y - BODY_HINGE_Y, dz = LIP_Z - BODY_HINGE_Z;
		double y = BODY_HINGE_Y + dy * Math.cos(t) - dz * Math.sin(t), z = BODY_HINGE_Z + dz * Math.cos(t) + dy * Math.sin(t);
		double r = Math.toRadians(entity.getYRot(partialTick));
		net.minecraft.world.phys.Vec3 at = entity.getPosition(partialTick);
		// z is back: the truck's forward is (-sin yaw, cos yaw)
		return new net.minecraft.world.phys.Vec3(at.x + z * Math.sin(r), at.y + y, at.z - z * Math.cos(r));
	}

	/** At most this many chunks tumble off a tail at once. */
	private static final int CHUNKS = 6;

	/**
	 * Rock tumbling off a truck's tail as it pours (Tim, 2026-12-10): one chunk for every few blocks on their way down, from the lip to
	 * where they land, falling faster as it goes and turning over, each in its own block's texture.
	 */
	private static float[] chunks(HaulTruckEntity truck, float partialTick, double ox, double oy, double oz) {
		var globs = truck.shownPour().globs();
		if (globs.isEmpty()) {
			return NO_CABLE;
		}
		double now = truck.level().getGameTime() + partialTick;
		var tail = drawnLip(truck, partialTick);
		float[] out = new float[CHUNKS * 6];
		int n = 0, k = 0;
		for (var g : globs) {
			double dt = now - g.launch();
			if (g.kind() == dev.wildcatter.tailings.pit.Pour.BODY || dt < 0 || dt >= g.fall() || k++ % 3 != 0) {
				continue;
			}
			double u = dt / Math.max(1, g.fall());
			var lip = tail != null ? tail : g.lip();
			var land = g.land();
			out[n] = (float) (lip.x + (land.x - lip.x) * u - ox);
			out[n + 1] = (float) (lip.y + (land.y + 0.3 - lip.y) * u * u - oy);
			out[n + 2] = (float) (lip.z + (land.z - lip.z) * u - oz);
			out[n + 3] = 0.3f + 0.1f * (g.x() & 1);
			out[n + 4] = (float) (dt * 21 + (g.z() * 37 % 90));
			out[n + 5] = g.state();
			n += 6;
			if (n >= out.length) {
				break;
			}
		}
		return java.util.Arrays.copyOf(out, n);
	}

	/** The drill's air hose, from its compressor up the mast and in a loop down to its rotary head, as a line of points (DrillHose). */
	private static float[] hose(float yaw, float lift) {
		double[] p = dev.wildcatter.tailings.pit.DrillHose.points(lift);
		float[] out = new float[p.length];
		for (int i = 0; i + 2 < p.length; i += 3) {
			put(out, i, yaw, 0, p[i], p[i + 1], p[i + 2]);
		}
		return out;
	}

	/**
	 * The rope shovel's ropes, from the entity, as pairs of points: two hoist ropes from the boom's point sheaves down to the dipper's
	 * bail, and two suspension ropes from the gantry's head to the boom point (open-pit-p5-big-machines.md, P5d).
	 */
	private static float[] ropes(float yaw, float swing, float cycle) {
		float[] pose = RopeShovelModel.pose(cycle);
		double up = RopeShovelModel.BOOM_ANGLE, a = pose[0];
		double[] foot = {0, 5.0, -6.5}, saddle = {0, RopeShovelModel.SADDLE_UP, -RopeShovelModel.SADDLE_OUT};
		double[] point = {0, foot[1] + 20.8 * Math.sin(up), foot[2] - 20.8 * Math.cos(up)};
		// the bail on the dipper, out along the handle by its crowd
		double d = RopeShovelModel.BAIL_ALONG + pose[1], h = RopeShovelModel.BAIL_UP;
		double[] bail = {0, saddle[1] + h * Math.cos(a) - d * Math.sin(a), saddle[2] - d * Math.cos(a) - h * Math.sin(a)};
		double[] head = {0, 16.5, -3.1};
		float[] out = new float[24];
		int n = 0;
		for (double side : new double[] {-0.6, 0.6}) {
			n = put(out, n, yaw, swing, side, point[1], point[2]);
			n = put(out, n, yaw, swing, side, bail[1], bail[2]);
		}
		for (double side : new double[] {-0.9, 0.9}) {
			n = put(out, n, yaw, swing, side * 2.8, head[1], head[2]);
			n = put(out, n, yaw, swing, side, point[1], point[2]);
		}
		return java.util.Arrays.copyOf(out, n);
	}

	/**
	 * The dragline's ropes, as pairs of points (dragline.md, P6): two hoist ropes from the boom point's sheaves down to the bucket's
	 * spreader bar, two drag ropes from the fairlead at the house's front out to the bucket's mouth, and two suspension ropes from the
	 * mast head to the boom point.
	 */
	private static float[] draglineRopes(PitState state) {
		double up = DraglineModel.BOOM_ANGLE;
		double[] foot = {0, 4.4, -8.5};
		double[] point = {0, foot[1] + 76.0 * Math.sin(up), foot[2] - 76.0 * Math.cos(up)};
		double bx = 0, by = state.bucketUp, bz = -state.bucketOut;
		float[] out = new float[36];
		int n = 0;
		for (double side : new double[] {-1.0, 1.0}) {
			n = put(out, n, state.yaw, state.swing, side * 0.6, point[1], point[2]);
			n = put(out, n, state.yaw, state.swing, bx + side * 2.3, by + 3.9, bz - 0.1);
		}
		for (double side : new double[] {-0.5, 0.5}) {
			n = put(out, n, state.yaw, state.swing, side, 4.0, -9.0);
			n = put(out, n, state.yaw, state.swing, bx + side * 3, by + 0.5, bz + 3.0);
		}
		for (double side : new double[] {-1.0, 1.0}) {
			n = put(out, n, state.yaw, state.swing, side * 1.2, 34.0, -6.5);
			n = put(out, n, state.yaw, state.swing, side * 0.9, point[1] + 0.5, point[2] + 1.0);
		}
		return java.util.Arrays.copyOf(out, n);
	}

	/** A point of the machine (x to its right, y up, z back, from its centre on the ground), its house swung, from the entity. */
	private static int put(float[] out, int n, float yaw, float swing, double x, double y, double z) {
		double s = Math.toRadians(swing), r = Math.toRadians(yaw);
		double xs = x * Math.cos(s) - z * Math.sin(s), zs = x * Math.sin(s) + z * Math.cos(s);
		double rx = -Math.cos(r), rz = -Math.sin(r), ax = -Math.sin(r), az = Math.cos(r);
		out[n] = (float) (xs * rx - zs * ax);
		out[n + 1] = (float) y;
		out[n + 2] = (float) (xs * rz - zs * az);
		return n + 3;
	}

	/** Each tracked machine's pitch, roll and drop as last drawn, eased toward the ground's from frame to frame. */
	private final java.util.Map<Integer, float[]> eased = new java.util.HashMap<>();

	/** The track dozer's tracks: 5.2 m long on the ground, their centres 3.3 m apart (TrackDozerModel). */
	private static final double TRACK_HALF = 2.6, TRACK_GAUGE = 3.3;

	/**
	 * The track dozer stands on the ground under its tracks, not level (heavy-iron-fixes): the ground under the front and rear of its
	 * tracks pitches it, under its left and right tracks rolls it, each from the highest ground there (a track bridges a hollow and rests
	 * on the highest points). Eased, so a block edge passing under it tips it over a few frames, as a track walks over it.
	 */
	private void ground(PitVehicleEntity entity, PitState state, float partialTick) {
		net.minecraft.world.level.Level level = entity.level();
		// where it is drawn this frame (getX(double) is x plus the box's width times its argument, not a lerp)
		net.minecraft.world.phys.Vec3 at = entity.getPosition(partialTick);
		double ox = at.x, oy = at.y, oz = at.z;
		double yaw = Math.toRadians(state.yaw);
		double fx = -Math.sin(yaw), fz = Math.cos(yaw), rx = -Math.cos(yaw), rz = -Math.sin(yaw);
		double front = -1e9, rear = -1e9, left = -1e9, right = -1e9;
		for (double side : new double[] {-TRACK_GAUGE / 2, TRACK_GAUGE / 2}) {
			for (int k = 0; k <= 8; k++) {
				double along = -TRACK_HALF + k * TRACK_HALF / 4;
				double h = GantryRenderer.floorAt(level, ox + fx * along + rx * side, oz + fz * along + rz * side, oy) - oy;
				if (along >= TRACK_HALF / 2) {
					front = Math.max(front, h);
				}
				if (along <= -TRACK_HALF / 2) {
					rear = Math.max(rear, h);
				}
				if (side > 0) {
					right = Math.max(right, h);
				} else {
					left = Math.max(left, h);
				}
			}
		}
		float pitch = (float) Math.toDegrees(Math.atan2(front - rear, TRACK_HALF * 1.5));
		float roll = (float) Math.toDegrees(Math.atan2(left - right, TRACK_GAUGE));
		float dy = (float) Math.max(-1.5, Math.min(1.5, (front + rear) / 2));
		pitch = Math.max(-35, Math.min(35, pitch));
		roll = Math.max(-25, Math.min(25, roll));
		if (eased.size() > 512) {
			eased.clear();
		}
		float[] e = eased.computeIfAbsent(entity.getId(), id -> new float[] {Float.NaN, 0, 0});
		if (Float.isNaN(e[0])) {
			e[0] = pitch;
			e[1] = roll;
			e[2] = dy;
		} else {
			e[0] += (pitch - e[0]) * 0.15F;
			e[1] += (roll - e[1]) * 0.15F;
			e[2] += (dy - e[2]) * 0.15F;
		}
		state.groundPitch = e[0];
		state.groundRoll = e[1];
		state.groundDy = e[2];
	}

	private static final float[] NO_CABLE = new float[0];
	/** The most metres of trailing cable drawn: four reels. */
	private static final int MOST_METRES = 1600;
	private static final float CABLE_THICK = 0.12f;
	/** The drill's air hose: about 100 mm, drawn a little thicker to be seen on the 26 m mast. */
	private static final float HOSE_THICK = 0.16f;

	/**
	 * Its trailing cable's points, from the entity: off the switch house's coupler, down to the ground, then a point every metre along the
	 * straight line to the machine, lying on whatever ground is there (over a berm, along the pit floor), hanging off a crest in a curve
	 * that touches down beyond the toe ({@link dev.wildcatter.tailings.pit.CableDrape}), and up to its reel at its back (P5a; the path it
	 * has driven is counted, not drawn).
	 */
	private static float[] cable(PitVehicleEntity entity, net.minecraft.core.BlockPos house, float partialTick) {
		net.minecraft.world.level.Level level = entity.level();
		net.minecraft.world.level.block.state.BlockState hs = level.getBlockState(house);
		if (!(hs.getBlock() instanceof dev.wildcatter.tailings.block.PlantMachineBlock)) {
			return NO_CABLE;
		}
		// where it is drawn this frame (getX(double) is x plus the box's width times its argument, not a lerp)
		net.minecraft.world.phys.Vec3 at = entity.getPosition(partialTick);
		double ox = at.x, oy = at.y, oz = at.z;
		net.minecraft.world.phys.Vec3 from = dev.wildcatter.tailings.block.PitSwitchHouseBlockEntity.coupler(house, hs, entity.cableOutlet());
		double yaw = Math.toRadians(entity.getYRot(partialTick));
		double back = entity.spec().length() / 2 - 0.5;
		// its reel at its back, low down: behind the centre along its heading
		double rx = ox + Math.sin(yaw) * back, rz = oz - Math.cos(yaw) * back;
		double dx = rx - from.x, dz = rz - from.z, run = Math.hypot(dx, dz);
		int metres = (int) Math.min(MOST_METRES, Math.floor(run));
		float[] out = new float[3 * (metres + 4)];
		int n = 0;
		out[n++] = (float) (from.x - ox);
		out[n++] = (float) (from.y - oy);
		out[n++] = (float) (from.z - oz);
		double floor = from.y;
		double[] ground = new double[metres];
		for (int m = 1; m <= metres; m++) {
			floor = groundAt(level, from.x + dx / run * m, from.z + dz / run * m, floor);
			ground[m - 1] = floor;
		}
		// off a crest it hangs clear of the face and touches down beyond the toe, not straight down the face (CableDrape)
		double[] hung = dev.wildcatter.tailings.pit.CableDrape.drape(ground);
		for (int m = 1; m <= metres; m++) {
			out[n++] = (float) (from.x + dx / run * m - ox);
			out[n++] = (float) (hung[m - 1] + 0.06 - oy);
			out[n++] = (float) (from.z + dz / run * m - oz);
		}
		out[n++] = (float) (rx - ox);
		out[n++] = 1.0f;
		out[n++] = (float) (rz - oz);
		return java.util.Arrays.copyOf(out, n);
	}

	/** Cable climbs and drops this many metres a step at most: a berm or a bench's full face, the pit's depth. */
	private static final int CLIMB = 16, DROP = 64;

	/**
	 * The top of the ground under a point of the cable, from the last point's height: up through solid ground (a berm, the toe of a bench)
	 * or down through air (off a crest to the floor below), so the cable lies on the ground and hangs down a face instead of running
	 * straight through the air from the rim.
	 */
	private static double groundAt(net.minecraft.world.level.Level level, double x, double z, double last) {
		net.minecraft.core.BlockPos.MutableBlockPos at = new net.minecraft.core.BlockPos.MutableBlockPos();
		int y = (int) Math.floor(last + 0.01);
		if (top(level, at.set(x, y, z)) >= 0) {
			for (int k = 0; k < CLIMB; k++) {
				if (top(level, at.set(x, y + 1, z)) < 0) {
					break;
				}
				y++;
			}
			return y + top(level, at.set(x, y, z));
		}
		for (int k = 0; k < DROP; k++) {
			y--;
			double t = top(level, at.set(x, y, z));
			if (t >= 0) {
				return y + t;
			}
		}
		return last;
	}

	/** The top of a cell's collision shape, 0 to 1; -1 with none. */
	private static double top(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) {
		net.minecraft.world.phys.shapes.VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
		return shape.isEmpty() ? -1 : shape.max(net.minecraft.core.Direction.Axis.Y);
	}

	@Override
	public void submit(PitState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
		pose.pushPose();
		if (state.tip != 0) {
			// a dragline going down with a slide: it tips over its tub's edge toward the cut, sliding out and down with the ground
			pose.translate(state.tipX * state.tipShift, -state.tipDrop, state.tipZ * state.tipShift);
			pose.translate(state.tipX * state.tipPivot, 0, state.tipZ * state.tipPivot);
			pose.rotateDegrees(Axis.of(new org.joml.Vector3f(state.tipZ, 0, -state.tipX)), state.tip);
			pose.translate(-state.tipX * state.tipPivot, 0, -state.tipZ * state.tipPivot);
		}
		pose.pushPose();
		if (state.groundPitch != 0 || state.groundRoll != 0 || state.groundDy != 0) {
			// on the ground under its tracks: nose up about its right, right side down about its forward
			double yaw = Math.toRadians(state.yaw);
			pose.translate(0, state.groundDy, 0);
			pose.rotateDegrees(Axis.of(new org.joml.Vector3f((float) -Math.cos(yaw), 0, (float) -Math.sin(yaw))), state.groundPitch);
			pose.rotateDegrees(Axis.of(new org.joml.Vector3f((float) -Math.sin(yaw), 0, (float) Math.cos(yaw))), state.groundRoll);
		}
		pose.rotateDegrees(Axis.YP, 180.0F - state.yaw);
		pose.scale(-1.0F, -1.0F, 1.0F);
		EntityModel<PitState> model = switch (state.kind) {
			case 0 -> truck;
			case 2 -> drill;
			case 3 -> emulsion;
			case 4 -> dozer;
			case 5 -> ultra;
			case 6 -> hydraulic;
			case 7 -> rope;
			case 8 -> dragline;
			default -> loader;
		};
		Identifier texture = switch (state.kind) {
			case 0 -> TRUCK_TEXTURE;
			case 2 -> DRILL_TEXTURE;
			case 3 -> EMULSION_TEXTURE;
			case 4 -> DOZER_TEXTURE;
			case 5 -> ULTRA_TEXTURE;
			case 6 -> HYD_TEXTURE;
			case 7 -> ROPE_TEXTURE;
			case 8 -> DRAGLINE_TEXTURE;
			default -> LOADER_TEXTURE;
		};
		collector.submitModel(model, state, pose, texture, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
		pose.popPose();
		PourRenderer.submit(state.pour, pose, collector, state.lightCoords);
		float[] r = state.ropes;
		if (r.length >= 6) {
			net.minecraft.client.renderer.texture.TextureAtlasSprite steel = net.minecraft.client.Minecraft.getInstance().getAtlasManager()
					.getAtlasOrThrow(net.minecraft.data.AtlasIds.BLOCKS).getSprite(Identifier.withDefaultNamespace("block/gray_concrete"));
			int light = state.lightCoords;
			collector.submitCustomGeometry(pose, net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS),
					(at, v) -> {
						for (int i = 0; i + 5 < r.length; i += 6) {
							GantryRenderer.rod(at, v, steel, r[i], r[i + 1], r[i + 2], r[i + 3], r[i + 4], r[i + 5], 0.09f, light);
						}
					});
		}
		float[] hc = state.hoist;
		if (hc.length >= 6) {
			var atlas = net.minecraft.client.Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(net.minecraft.data.AtlasIds.BLOCKS);
			var barrel = atlas.getSprite(Identifier.withDefaultNamespace("block/gray_concrete"));
			var chrome = atlas.getSprite(Identifier.withDefaultNamespace("block/iron_block"));
			int light = state.lightCoords;
			collector.submitCustomGeometry(pose, net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS),
					(at, v) -> {
						// each side: the barrel, the middle stage, the rod
						for (int i = 0; i + 17 < hc.length; i += 18) {
							GantryRenderer.rod(at, v, barrel, hc[i], hc[i + 1], hc[i + 2], hc[i + 3], hc[i + 4], hc[i + 5], 0.36f, light);
							GantryRenderer.rod(at, v, chrome, hc[i + 6], hc[i + 7], hc[i + 8], hc[i + 9], hc[i + 10], hc[i + 11], 0.27f, light);
							GantryRenderer.rod(at, v, chrome, hc[i + 12], hc[i + 13], hc[i + 14], hc[i + 15], hc[i + 16], hc[i + 17], 0.19f, light);
						}
					});
		}
		float[] ch = state.chunks;
		if (ch.length >= 6) {
			int light = state.lightCoords;
			collector.submitCustomGeometry(pose, net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS),
					(at, v) -> {
						for (int i = 0; i + 5 < ch.length; i += 6) {
							var sprite = net.minecraft.client.Minecraft.getInstance().getModelManager().getBlockStateModelSet()
									.getParticleMaterial(net.minecraft.world.level.block.Block.stateById((int) ch[i + 5])).sprite();
							PoseStack one = new PoseStack();
							one.last().pose().set(at.pose());
							one.last().normal().set(at.normal());
							one.translate(ch[i], ch[i + 1], ch[i + 2]);
							one.rotateDegrees(Axis.XP, ch[i + 4]);
							one.rotateDegrees(Axis.ZP, ch[i + 4] * 0.7f);
							float s = ch[i + 3] / 2;
							PlantRenderer.box(one.last(), v, sprite, -s, -s, -s, s, s, s, light);
						}
					});
		}
		float[] h = state.hose;
		if (h.length >= 6) {
			net.minecraft.client.renderer.texture.TextureAtlasSprite rubber = net.minecraft.client.Minecraft.getInstance().getAtlasManager()
					.getAtlasOrThrow(net.minecraft.data.AtlasIds.BLOCKS).getSprite(Identifier.withDefaultNamespace("block/black_concrete"));
			int light = state.lightCoords;
			collector.submitCustomGeometry(pose, net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS),
					(at, v) -> {
						for (int i = 0; i + 5 < h.length; i += 3) {
							GantryRenderer.rod(at, v, rubber, h[i], h[i + 1], h[i + 2], h[i + 3], h[i + 4], h[i + 5], HOSE_THICK, light);
						}
					});
		}
		float[] p = state.cable;
		if (p.length >= 6) {
			net.minecraft.client.renderer.texture.TextureAtlasSprite sprite = net.minecraft.client.Minecraft.getInstance().getAtlasManager()
					.getAtlasOrThrow(net.minecraft.data.AtlasIds.BLOCKS).getSprite(Identifier.withDefaultNamespace("block/black_concrete"));
			int light = state.lightCoords;
			collector.submitCustomGeometry(pose, net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS),
					(at, v) -> {
						for (int i = 0; i + 5 < p.length; i += 3) {
							GantryRenderer.rod(at, v, sprite, p[i], p[i + 1], p[i + 2], p[i + 3], p[i + 4], p[i + 5], CABLE_THICK, light);
						}
					});
		}
		pose.popPose();
		super.submit(state, pose, collector, camera);
	}

	public static class PitState extends EntityRenderState {
		public boolean truck = true;
		/** 0 the haul truck, 1 the wheel loader, 2 the blasthole drill, 3 the emulsion truck, 4 the track dozer, 5 the ultra truck, 6 the hydraulic shovel, 7 the rope shovel, 8 the dragline. */
		public int kind;
		public boolean loaded;
		/** How full a truck's body looks, 0 to 1, as its load pours out. */
		public float fill;
		/** A truck's load on its way out, to draw (open-pit.md, Pouring). */
		public PourRenderer.Quad[] pour = PourRenderer.NONE;
		public float lift;
		/** A haul truck's hoist cylinders (x, y, z pairs from where it is drawn: barrel, middle stage, rod for each side), or none. */
		public float[] hoist = new float[0];
		/** Rock tumbling off a truck's tail: x, y, z from where it is drawn, size, turn (degrees) and block state id for each. */
		public float[] chunks = new float[0];
		/** Ticks it has lived, for parts that turn while it works (the drill's rotary head). */
		public float spin;
		public float yaw;
		/** Metres its wheels have rolled. */
		public float roll;
		/** A shovel's house swung from its tracks, degrees, plus to its right. */
		public float swing;
		/** A shovel's pass: 0 to 1 through the dig, 1 to 2 through the swing, dump and back (the rope shovel's handle and door follow it). */
		public float cycle;
		/** Its trailing cable's points from it, x y z in turn; empty with none. */
		public float[] cable = NO_CABLE;
		/** The dragline's bucket, metres out and up from its centre, and how far through a step its shoes are. */
		public float bucketOut;
		public float bucketUp;
		public float walk;
		/** The blasthole drill's air hose, a line of points from it; empty for any other machine. */
		public float[] hose = NO_CABLE;
		/** The rope shovel's or dragline's ropes, pairs of points from it; empty for any other machine. */
		public float[] ropes = NO_CABLE;
		/** A dragline going down with a slide: degrees tipped, toward x z (a unit vector), metres dropped and slid out, and its pivot's distance out. */
		public float tip, tipX, tipZ, tipDrop, tipShift, tipPivot;
		/** The track dozer on the ground under its tracks: degrees nose up, degrees right side down, metres up from its entity. */
		public float groundPitch, groundRoll, groundDy;
	}
}
