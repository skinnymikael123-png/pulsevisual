package dev.pulsevisual.mixin;

import dev.pulsevisual.module.Modules;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public class WorldMixin {
	@Inject(method = "getRainGradient", at = @At("HEAD"), cancellable = true)
	private void pulsevisual$noRain(float delta, CallbackInfoReturnable<Float> cir) {
		if (((World) (Object) this).isClient() && Modules.CLEAR_WEATHER.isEnabled()) {
			cir.setReturnValue(0f);
		}
	}

	@Inject(method = "getThunderGradient", at = @At("HEAD"), cancellable = true)
	private void pulsevisual$noThunder(float delta, CallbackInfoReturnable<Float> cir) {
		if (((World) (Object) this).isClient() && Modules.CLEAR_WEATHER.isEnabled()) {
			cir.setReturnValue(0f);
		}
	}
}
