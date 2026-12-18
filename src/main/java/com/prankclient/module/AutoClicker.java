package com.prankclient.module;

import com.prankclient.PrankClient;
import com.prankclient.util.EatUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

public class AutoClicker extends Module {
    private final NumberSetting delay = number("Delay", 4, 1, 20, 1);
    private final BoolSetting left = bool("Left", true);
    private final BoolSetting right = bool("Right", false);
    private final BoolSetting holdOnly = bool("HoldOnly", true);
    private final BoolSetting respectCooldown = bool("RespectCooldown", true);
    private int cd;

    public AutoClicker() {
        super("AutoClicker", "Сам кликает ЛКМ/ПКМ с задержкой после прошлого клика", Category.FIGHT);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null || mc.currentScreen != null || !p.isAlive() || EatUtil.busy()) return;
        if (cd > 0) {
            cd--;
            return;
        }

        boolean did = false;

        if (left.get() && (!holdOnly.get() || mc.options.attackKey.isPressed())) {
            if (mc.crosshairTarget instanceof EntityHitResult hit && PrankClient.modules.targets.allowsAttack(hit.getEntity())) {
                if (!respectCooldown.get() || p.getAttackCooldownProgress(0.5f) >= 1.0f) {
                    mc.interactionManager.attackEntity(p, hit.getEntity());
                    com.prankclient.util.HitTracker.registerHit(mc, hit.getEntity());
                    p.swingHand(Hand.MAIN_HAND);
                    did = true;
                }
            }
        }

        if (right.get() && (!holdOnly.get() || mc.options.useKey.isPressed())) {
            if (mc.crosshairTarget instanceof BlockHitResult bhr && bhr.getType() == HitResult.Type.BLOCK) {
                mc.interactionManager.interactBlock(p, Hand.MAIN_HAND, bhr);
            } else {
                mc.interactionManager.interactItem(p, Hand.MAIN_HAND);
            }
            p.swingHand(Hand.MAIN_HAND);
            did = true;
        }

        if (did) cd = (int) delay.get();
    }
}
