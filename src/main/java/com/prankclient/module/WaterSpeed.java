package com.prankclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

public class WaterSpeed extends Module {
    private final NumberSetting mult = number("Multiplier", 1.15, 1.0, 1.6, 0.05);

    public WaterSpeed() {
        super("WaterSpeed", "Быстрее плавать", Category.MOVEMENT);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || !p.isTouchingWater()) return;
        Vec3d v = p.getVelocity();
        p.setVelocity(v.x * mult.get(), v.y, v.z * mult.get());
    }
}
