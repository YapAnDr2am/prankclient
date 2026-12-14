package com.prankclient.module;

import net.minecraft.client.MinecraftClient;

public class Sneak extends Module {
    public Sneak() {
        super("Sneak", "Всегда приседает", Category.MOVEMENT);
        persistEnabled = false;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.player != null) mc.options.sneakKey.setPressed(true);
    }

    @Override
    protected void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options != null) mc.options.sneakKey.setPressed(false);
    }
}
