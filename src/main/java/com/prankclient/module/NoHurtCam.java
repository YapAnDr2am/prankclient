package com.prankclient.module;

import net.minecraft.client.MinecraftClient;

public class NoHurtCam extends Module {
    public NoHurtCam() {
        super("NoHurtCam", "Камера не трясётся при получении урона", Category.WORLD);
    }

    /** Вызывается каждый кадр из HUD. */
    public void frame(MinecraftClient mc) {
        if (isEnabled() && mc.player != null) mc.player.hurtTime = 0;
    }
}
