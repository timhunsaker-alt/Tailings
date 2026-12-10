package dev.wildcatter.tailings.fabric.mixin;

import dev.wildcatter.tailings.client.CameraShake;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fabric has no camera-angles event: a running gyratory's subtle shake of the view close by ({@link CameraShake}) is added after the
 * camera has placed itself each frame. NeoForge does the same through its ViewportEvent.ComputeCameraAngles. Off in
 * {@code config/tailings-client.properties}.
 */
@Mixin(Camera.class)
public abstract class CameraShakeMixin {
	@Shadow
	protected abstract void setRotation(float yRot, float xRot);

	@Shadow
	public abstract float yRot();

	@Shadow
	public abstract float xRot();

	@Inject(method = "update", at = @At("TAIL"))
	private void tailings$shake(DeltaTracker delta, CallbackInfo ci) {
		float[] shake = CameraShake.angles(delta.getGameTimeDeltaPartialTick(true));
		if (shake != null) {
			setRotation(yRot() + shake[0], xRot() + shake[1]);
		}
	}
}
