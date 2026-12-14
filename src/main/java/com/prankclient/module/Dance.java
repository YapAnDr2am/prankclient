package com.prankclient.module;

import net.minecraft.client.MinecraftClient;

public class Dance extends Module {
    private final NumberSetting rate = number("Rate", 2, 1, 10, 1);
    private int ticks;

    public Dance() {
        super("Dance", "Быстро приседает - другие видят танец", Category.MISC);
        persistEnabled = false;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.player == null) return;
        ticks++;
        mc.options.sneakKey.setPressed((ticks / (int) rate.get()) % 2 == 0);
    }

    @Override
    protected void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options != null) mc.options.sneakKey.setPressed(false);
        ticks = 0;
    }
}
