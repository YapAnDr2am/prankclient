package com.prankclient.module;

import net.minecraft.client.MinecraftClient;

public class AutoWalk extends Module {
    public AutoWalk() {
        super("AutoWalk", "Сам идёт вперёд", Category.MISC);
        persistEnabled = false;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.player != null && mc.currentScreen == null) mc.options.forwardKey.setPressed(true);
    }

    @Override
    protected void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options != null) mc.options.forwardKey.setPressed(false);
    }
}
