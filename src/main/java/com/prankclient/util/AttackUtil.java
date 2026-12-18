package com.prankclient.util;

import com.prankclient.PrankClient;
import com.prankclient.module.ModuleManager;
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
     * Если включены AutoWeapon и WTap, они тоже срабатывают здесь.
     */
    public static void attack(MinecraftClient mc, ClientPlayerEntity p, Entity target, boolean wantCrit) {
        if (mc.interactionManager == null) return;
        ModuleManager mm = PrankClient.modules;
        if (mm != null && mm.autoWeapon.isEnabled()) mm.autoWeapon.apply(p, target);

        ClientPlayNetworkHandler net = mc.getNetworkHandler();
        boolean wasSprinting = p.isSprinting();

        boolean resumeSprint = false;
        if (wantCrit && wasSprinting && net != null) {
            net.sendPacket(new ClientCommandC2SPacket(p, ClientCommandC2SPacket.Mode.STOP_SPRINTING));
            resumeSprint = true;
        }

        CritUtil.apply(mc);
        mc.interactionManager.attackEntity(p, target);
        p.swingHand(Hand.MAIN_HAND);
        HitTracker.registerHit(mc, target);

        if (resumeSprint) {
            net.sendPacket(new ClientCommandC2SPacket(p, ClientCommandC2SPacket.Mode.START_SPRINTING));
        } else if (wasSprinting && net != null && mm != null && mm.wtap.isEnabled()) {
            // W-Tap: сброс и возврат спринта между ударами, чтобы следующий удар снова отбрасывал сильнее
            net.sendPacket(new ClientCommandC2SPacket(p, ClientCommandC2SPacket.Mode.STOP_SPRINTING));
            net.sendPacket(new ClientCommandC2SPacket(p, ClientCommandC2SPacket.Mode.START_SPRINTING));
        }
    }
}
