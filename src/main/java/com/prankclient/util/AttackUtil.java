package com.prankclient.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.util.Hand;

public final class AttackUtil {
    private AttackUtil() {}

    /**
     * Один удар по цели.
     * wantCrit = true: перед ударом сбрасываем спринт на сервере (в спринте крита не бывает),
     * а сразу после удара возвращаем его.
     */
    public static void attack(MinecraftClient mc, ClientPlayerEntity p, Entity target, boolean wantCrit) {
        if (mc.interactionManager == null) return;
        ClientPlayNetworkHandler net = mc.getNetworkHandler();

        boolean resumeSprint = false;
        if (wantCrit && p.isSprinting() && net != null) {
            net.sendPacket(new ClientCommandC2SPacket(p, ClientCommandC2SPacket.Mode.STOP_SPRINTING));
            resumeSprint = true;
        }

        CritUtil.apply(mc);
        mc.interactionManager.attackEntity(p, target);
        p.swingHand(Hand.MAIN_HAND);

        if (resumeSprint) {
            net.sendPacket(new ClientCommandC2SPacket(p, ClientCommandC2SPacket.Mode.START_SPRINTING));
        }
    }
}
