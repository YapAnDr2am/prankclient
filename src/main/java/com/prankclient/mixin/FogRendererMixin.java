package com.prankclient.mixin;

import com.prankclient.PrankClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** NoFog: подменяем дальность, которую движок использует для расчёта тумана. */
@Mixin(net.minecraft.client.render.fog.FogRenderer.class)
public class FogRendererMixin {

    @ModifyVariable(
            method = "applyFog(Lnet/minecraft/client/render/Camera;ILnet/minecraft/client/render/RenderTickCounter;FLnet/minecraft/client/world/ClientWorld;)Lorg/joml/Vector4f;",
            at = @At("HEAD"), ordinal = 0, require = 0)
    private int prankclient$noFog(int viewDistance) {
        if (PrankClient.modules != null && PrankClient.modules.noFog.isEnabled()) {
            return (int) PrankClient.modules.noFog.distance.get();
        }
        return viewDistance;
    }
}
