package com.prankclient.module;

import com.prankclient.PrankClient;
import com.prankclient.util.AttackUtil;
import com.prankclient.util.EatUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;

public class TriggerBot extends Module {
    public TriggerBot() {
        super("TriggerBot", "Бьёт, когда прицел наведён на цель", Category.FIGHT);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null || mc.currentScreen != null || !p.isAlive() || EatUtil.busy()) return;
        if (!(mc.crosshairTarget instanceof EntityHitResult hit)) return;

        Entity e = hit.getEntity();
        if (!(e instanceof LivingEntity le) || !le.isAlive()) return;
        if (!PrankClient.modules.targets.allowsAttack(e)) return;
        if (p.getAttackCooldownProgress(0.5f) < 1.0f) return;

        AttackUtil.attack(mc, p, e, false);
    }
}
