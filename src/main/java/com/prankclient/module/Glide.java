package com.prankclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

public class Glide extends Module {
    private final NumberSetting fall = number("FallSpeed", 0.08, 0.02, 0.30, 0.01);

    public Glide() {
        super("Glide", "Медленное падение, как с парашютом", Category.MOVEMENT);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || p.isOnGround() || p.isTouchingWater()) return;
        Vec3d v = p.getVelocity();
        if (v.y < -fall.get()) p.setVelocity(v.x, -fall.get(), v.z);
    }
}
