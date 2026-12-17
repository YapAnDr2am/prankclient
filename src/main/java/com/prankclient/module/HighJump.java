package com.prankclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

public class HighJump extends Module {
    private final NumberSetting power = number("Power", 0.9, 0.42, 1.6, 0.02);
    private boolean wasOnGround;

    public HighJump() {
        super("HighJump", "Прыжок выше обычного", Category.MOVEMENT);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null) return;
        Vec3d v = p.getVelocity();
        // первый тик в воздухе после прыжка: усиливаем вертикальную скорость
        if (wasOnGround && !p.isOnGround() && v.y > 0.2) {
            p.setVelocity(v.x, v.y * (power.get() / 0.42), v.z);
        }
        wasOnGround = p.isOnGround();
    }
}
