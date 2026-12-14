package com.prankclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

public class Jesus extends Module {
    public Jesus() {
        super("Jesus", "Держаться на поверхности воды", Category.MOVEMENT);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || !p.isTouchingWater() || p.isSneaking()) return;
        Vec3d v = p.getVelocity();
        p.setVelocity(v.x, 0.11, v.z);
    }
}
