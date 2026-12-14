package com.prankclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

public class FastLadder extends Module {
    private final NumberSetting speed = number("Speed", 0.25, 0.10, 0.50, 0.01);

    public FastLadder() {
        super("FastLadder", "Быстро лазить по лестницам и лозам", Category.MOVEMENT);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p != null && p.isClimbing() && p.horizontalCollision && p.forwardSpeed > 0) {
            Vec3d v = p.getVelocity();
            p.setVelocity(v.x, speed.get(), v.z);
        }
    }
}
