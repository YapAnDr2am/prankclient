package com.prankclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

/** Не даёт упасть в бездну: у нижней границы мира подбрасывает вверх. */
public class AntiVoid extends Module {
    private final NumberSetting margin = number("Margin", 8, 2, 20, 1);
    private final NumberSetting boost = number("Boost", 0.6, 0.3, 1.2, 0.05);

    public AntiVoid() {
        super("AntiVoid", "Не даёт упасть в бездну", Category.MOVEMENT);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null || p.isOnGround()) return;
        Vec3d v = p.getVelocity();
        if (v.y >= -0.1) return;
        if (p.getY() < mc.world.getBottomY() + margin.get()) {
            p.setVelocity(v.x, boost.get(), v.z);
        }
    }
}
