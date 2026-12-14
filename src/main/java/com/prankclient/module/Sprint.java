package com.prankclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public class Sprint extends Module {
    public Sprint() {
        super("Sprint", "Всегда бежишь, когда идёшь вперёд", Category.MOVEMENT);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p != null && p.forwardSpeed > 0 && !p.isSneaking() && !p.horizontalCollision) {
            p.setSprinting(true);
        }
    }
}
