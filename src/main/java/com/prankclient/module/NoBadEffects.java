package com.prankclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffects;

public class NoBadEffects extends Module {
    public NoBadEffects() {
        super("NoBadEffects", "Убирает слепоту, тошноту и тьму с экрана", Category.PLAYER);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null) return;
        p.removeStatusEffect(StatusEffects.BLINDNESS);
        p.removeStatusEffect(StatusEffects.NAUSEA);
        p.removeStatusEffect(StatusEffects.DARKNESS);
    }
}
