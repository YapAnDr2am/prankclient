package com.prankclient.module;

import com.prankclient.util.TargetUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;

public class KillAura extends Module {
    private final NumberSetting range = number("Range", 3.0, 1.0, 6.0, 0.1);
    private final BoolSetting players = bool("Players", true);
    private final BoolSetting mobs = bool("Mobs", true);
    private final BoolSetting animals = bool("Animals", false);
    private final BoolSetting rotate = bool("Rotate", true);
    private final BoolSetting onlyCrits = bool("OnlyCrits", false);

    public KillAura() {
        super("KillAura", "Сам бьёт ближайшую цель в радиусе", Category.FIGHT);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null || mc.currentScreen != null) return;

        LivingEntity t = TargetUtil.nearest(mc, range.get(), players.get(), mobs.get(), animals.get());
        if (t == null) return;

        if (rotate.get()) TargetUtil.face(p, t);
        if (p.getAttackCooldownProgress(0.5f) < 1.0f) return;
        if (onlyCrits.get() && (p.isOnGround() || p.getVelocity().y >= 0 || p.isTouchingWater())) return;

        mc.interactionManager.attackEntity(p, t);
        p.swingHand(Hand.MAIN_HAND);
    }
}
