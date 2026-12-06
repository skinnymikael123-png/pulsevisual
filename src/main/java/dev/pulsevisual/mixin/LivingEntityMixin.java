package dev.pulsevisual.mixin;

import dev.pulsevisual.module.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
	/** Longer visual swing for the local player only. */
	@Inject(method = "getHandSwingDuration", at = @At("HEAD"), cancellable = true)
	private void pulsevisual$swingDuration(CallbackInfoReturnable<Integer> cir) {
		if (Modules.SLOW_SWING.isEnabled() && (Object) this == MinecraftClient.getInstance().player) {
			cir.setReturnValue(12);
		}
	}
}
