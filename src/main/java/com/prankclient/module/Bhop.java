package com.prankclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public class Bhop extends Module {
    private boolean pressedByUs;

    public Bhop() {
        super("Bhop", "Автопрыжки при беге вперёд", Category.MOVEMENT);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null) return;
        boolean want = p.isOnGround() && p.forwardSpeed > 0 && mc.currentScreen == null;
        if (want) {
            mc.options.jumpKey.setPressed(true);
            pressedByUs = true;
        } else if (pressedByUs) {
            mc.options.jumpKey.setPressed(false);
            pressedByUs = false;
        }
    }

    @Override
    protected void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (pressedByUs && mc.options != null) mc.options.jumpKey.setPressed(false);
        pressedByUs = false;
    }
}
