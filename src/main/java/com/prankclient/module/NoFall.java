package com.prankclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public class NoFall extends Module {
    public NoFall() {
        super("NoFall", "Нет урона от падения", Category.PLAYER);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        ClientPlayNetworkHandler net = mc.getNetworkHandler();
        if (p == null || net == null) return;
        if (p.isOnGround() || p.isTouchingWater() || p.getAbilities().flying) return;
        if (p.getVelocity().y < -0.5) {
            net.sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(true, p.horizontalCollision));
        }
    }
}
