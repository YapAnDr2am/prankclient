package com.prankclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerAbilities;

public class Fly extends Module {
    private final NumberSetting speed = number("Speed", 0.08, 0.02, 0.5, 0.01);

    public Fly() {
        super("Fly", "Полёт как в креативе", Category.MOVEMENT);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null) return;
        PlayerAbilities a = p.getAbilities();
        a.allowFlying = true;
        a.flying = true;
        a.setFlySpeed(speed.getF());
    }

    @Override
    protected void onDisable() {
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        if (p == null) return;
        PlayerAbilities a = p.getAbilities();
        a.setFlySpeed(0.05f);
        if (!p.isCreative() && !p.isSpectator()) {
            a.allowFlying = false;
            a.flying = false;
        }
    }
}
