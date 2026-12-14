package com.prankclient.util;

import com.prankclient.PrankClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public final class CritUtil {
    private CritUtil() {}

    /** Если включён модуль Criticals - отправляет "мини-прыжок" перед ударом, чтобы удар стал критическим. */
    public static void apply(MinecraftClient mc) {
        if (PrankClient.modules == null || !PrankClient.modules.criticals.isEnabled()) return;
        ClientPlayerEntity p = mc.player;
        ClientPlayNetworkHandler net = mc.getNetworkHandler();
        if (p == null || net == null) return;
        if (!p.isOnGround() || p.isTouchingWater() || p.isClimbing()) return;

        double x = p.getX();
        double y = p.getY();
        double z = p.getZ();
        net.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y + 0.0625, z, false, false));
        net.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, false, false));
    }
}
