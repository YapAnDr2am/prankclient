package com.prankclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

/** Подсекает, когда поплавок резко тонет, и сразу забрасывает удочку снова. Первый заброс - вручную. */
public class AutoFish extends Module {
    private final NumberSetting sensitivity = number("Sensitivity", 0.08, 0.03, 0.30, 0.01);
    private int cd;
    private boolean armed;
    private double lastY = Double.NaN;

    public AutoFish() {
        super("AutoFish", "Автоподсечка и перезаброс удочки (экспериментально)", Category.PLAYER);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null) return;
        if (!p.getMainHandStack().isOf(Items.FISHING_ROD)) return;
        if (cd > 0) {
            cd--;
            return;
        }

        FishingBobberEntity hook = p.fishHook;
        if (hook == null || hook.isRemoved()) {
            lastY = Double.NaN;
            if (armed) {
                mc.interactionManager.interactItem(p, Hand.MAIN_HAND);
                armed = false;
                cd = 20;
            }
            return;
        }

        if (hook.isTouchingWater()) {
            double y = hook.getY();
            if (!Double.isNaN(lastY) && lastY - y > sensitivity.get()) {
                mc.interactionManager.interactItem(p, Hand.MAIN_HAND);
                armed = true;
                cd = 15;
                lastY = Double.NaN;
                return;
            }
            lastY = y;
        }
    }
}
