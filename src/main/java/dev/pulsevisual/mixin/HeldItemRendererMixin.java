package dev.pulsevisual.mixin;

import dev.pulsevisual.module.Modules;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
	/** Replaces the vanilla first-person swing with a wider "slash". */
	@Inject(method = "applySwingOffset", at = @At("HEAD"), cancellable = true)
	private void pulsevisual$swing(MatrixStack matrices, Arm arm, float swingProgress, CallbackInfo ci) {
		if (!Modules.SWING.isEnabled()) return;

		int side = arm == Arm.RIGHT ? 1 : -1;
		float s1 = MathHelper.sin(swingProgress * swingProgress * (float) Math.PI);
		float s2 = MathHelper.sin(MathHelper.sqrt(swingProgress) * (float) Math.PI);

		matrices.translate(side * -0.08f * s2, 0.04f * s1, -0.22f * s2);
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * (45f + s1 * -20f)));
		matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * s2 * -45f));
		matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(s2 * -70f));
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * -45f));
		ci.cancel();
	}
}
