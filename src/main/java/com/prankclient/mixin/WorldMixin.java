package com.prankclient.mixin;

import com.prankclient.PrankClient;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public abstract class WorldMixin {

    /** NoWeather: на клиентском мире дождь и гроза равны нулю. */
    @Inject(method = "getRainGradient(F)F", at = @At("HEAD"), cancellable = true, require = 0)
    private void prankclient$noRain(float delta, CallbackInfoReturnable<Float> cir) {
        if (PrankClient.modules != null && PrankClient.modules.noWeather.isEnabled()
                && ((World) (Object) this).isClient()) {
            cir.setReturnValue(0.0f);
        }
    }

    @Inject(method = "getThunderGradient(F)F", at = @At("HEAD"), cancellable = true, require = 0)
    private void prankclient$noThunder(float delta, CallbackInfoReturnable<Float> cir) {
        if (PrankClient.modules != null && PrankClient.modules.noWeather.isEnabled()
                && ((World) (Object) this).isClient()) {
            cir.setReturnValue(0.0f);
        }
    }
}
