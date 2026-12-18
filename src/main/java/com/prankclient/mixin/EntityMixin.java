package com.prankclient.mixin;

import com.prankclient.PrankClient;
import com.prankclient.module.FreeLook;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {

    /** NoSlowDown: паутина и ягодные кусты не замедляют нашего игрока. */
    @Inject(method = "slowMovement(Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/Vec3d;)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void prankclient$noSlow(BlockState state, Vec3d multiplier, CallbackInfo ci) {
        if (PrankClient.modules == null) return;
        if (!PrankClient.modules.noSlow.isEnabled() || !PrankClient.modules.noSlow.webEnabled()) return;
        if ((Object) this == MinecraftClient.getInstance().player) {
            ci.cancel();
        }
    }

    /**
     * FreeLook: перехватываем поворот от мыши до того, как он применится к игроку.
     * Тело и прицел остаются на месте, а наш собственный угол камеры копит те же изменения.
     */
    @Inject(method = "changeLookDirection(DD)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void prankclient$freeLook(double cursorDeltaX, double cursorDeltaY, CallbackInfo ci) {
        if (PrankClient.modules == null || !PrankClient.modules.freeLook.isEnabled()) return;
        if ((Object) this != MinecraftClient.getInstance().player) return;
        PrankClient.modules.freeLook.rotate(cursorDeltaX, cursorDeltaY);
        ci.cancel();
    }
}
