package com.prankclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

public class LongJump extends Module {
    private final NumberSetting boost = number("Boost", 1.8, 1.0, 3.5, 0.1);
    private boolean wasOnGround;

    public LongJump() {
        super("LongJump", "Прыжок вперёд на большую дистанцию", Category.MOVEMENT);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null) return;
        Vec3d v = p.getVelocity();
        if (wasOnGround && !p.isOnGround() && v.y > 0.2 && p.forwardSpeed > 0) {
            p.setVelocity(v.x * boost.get(), v.y, v.z * boost.get());
        }
        wasOnGround = p.isOnGround();
    }
}
