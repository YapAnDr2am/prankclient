package com.prankclient.module;

import com.prankclient.util.MoveUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

public class Strafe extends Module {
    public Strafe() {
        super("Strafe", "Полный контроль направления в воздухе", Category.MOVEMENT);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || p.isOnGround() || p.isTouchingWater() || p.isClimbing()) return;
        Vec3d dir = MoveUtil.inputDir(p);
        if (dir == null) return;
        Vec3d v = p.getVelocity();
        double speed = Math.max(0.2, Math.sqrt(v.x * v.x + v.z * v.z));
        p.setVelocity(dir.x * speed, v.y, dir.z * speed);
    }
}
