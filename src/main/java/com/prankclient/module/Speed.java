package com.prankclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

public class Speed extends Module {
    private final NumberSetting speed = number("Speed", 0.30, 0.10, 1.00, 0.05);

    public Speed() {
        super("Speed", "Быстрый бег по земле", Category.MOVEMENT);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || !p.isOnGround() || p.isSneaking()) return;

        float f = p.forwardSpeed;
        float s = p.sidewaysSpeed;
        if (f == 0 && s == 0) return;

        double yaw = Math.toRadians(p.getYaw());
        double dx = -Math.sin(yaw) * f + Math.cos(yaw) * s;
        double dz = Math.cos(yaw) * f + Math.sin(yaw) * s;
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len == 0) return;

        Vec3d v = p.getVelocity();
        p.setVelocity(dx / len * speed.get(), v.y, dz / len * speed.get());
    }
}
