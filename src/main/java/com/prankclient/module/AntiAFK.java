package com.prankclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.Hand;

public class AntiAFK extends Module {
    private int ticks;

    public AntiAFK() {
        super("AntiAFK", "Периодически двигается, чтобы не кикнуло за AFK", Category.MISC);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null) return;
        ticks++;
        if (ticks % 300 == 0) {
            p.swingHand(Hand.MAIN_HAND);
            p.setYaw(p.getYaw() + (ticks % 600 == 0 ? 8 : -8));
        }
    }
}
