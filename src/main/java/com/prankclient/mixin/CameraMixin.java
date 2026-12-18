package com.prankclient.mixin;

import com.prankclient.PrankClient;
import com.prankclient.module.FreeCam;
import com.prankclient.module.FreeLook;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * FreeCam: после обычного обновления камеры подменяем её позицию и поворот на наши.
 * FreeLook: подменяем только поворот, позиция остаётся как у игрока.
 * Это не трогает сетевой код и позицию игрока, поэтому дёрганья и рассинхрона с сервером нет.
 */
@Mixin(Camera.class)
public abstract class CameraMixin {

    protected abstract void setPos(Vec3d pos);

    protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "update(Lnet/minecraft/world/BlockView;Lnet/minecraft/entity/Entity;ZZF)V",
            at = @At("TAIL"), require = 0)
    private void prankclient$overrideCamera(BlockView area, Entity focusedEntity, boolean thirdPerson,
                                            boolean inverseView, float tickDelta, CallbackInfo ci) {
        if (PrankClient.modules == null) return;
        FreeCam fc = PrankClient.modules.freeCam;
        FreeLook fl = PrankClient.modules.freeLook;

        float yaw = fl.isEnabled() ? fl.yaw() : focusedEntity.getYaw();
        float pitch = fl.isEnabled() ? fl.pitch() : focusedEntity.getPitch();

        if (fc.isEnabled()) {
            setPos(fc.camPos());
            setRotation(yaw, pitch);
        } else if (fl.isEnabled()) {
            setRotation(yaw, pitch);
        }
    }
}
