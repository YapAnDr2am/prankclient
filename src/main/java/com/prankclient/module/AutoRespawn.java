package com.prankclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public class AutoRespawn extends Module {
    public AutoRespawn() {
        super("AutoRespawn", "Сам возрождается после смерти", Category.PLAYER);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p != null && p.isDead()) {
            p.requestRespawn();
        }
    }
}
