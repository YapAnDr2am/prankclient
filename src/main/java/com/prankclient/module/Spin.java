package com.prankclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public class Spin extends Module {
    private final NumberSetting speed = number("Speed", 20, 2, 90, 1);

    public Spin() {
        super("Spin", "Крутит камеру вокруг оси", Category.MISC);
        persistEnabled = false;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.currentScreen != null) return;
        p.setYaw(p.getYaw() + speed.getF());
    }
}
