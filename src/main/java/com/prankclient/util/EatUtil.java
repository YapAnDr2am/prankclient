package com.prankclient.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.Hand;

/** Общий "едок": берёт предмет из хотбара, держит использование до конца и возвращает слот. */
public final class EatUtil {
    private EatUtil() {}

    public static boolean eating;

    /** true, пока выбран слот с едой/зельем/хорусом: боевые модули на это время не бьют. */
    public static boolean busy() {
        return eating;
    }
    private static int prevSlot = -1;
    private static int ticks;

    public static boolean start(MinecraftClient mc, ClientPlayerEntity p, int hotbarSlot) {
        if (eating || mc.interactionManager == null) return false;
        prevSlot = p.getInventory().getSelectedSlot();
        p.getInventory().setSelectedSlot(hotbarSlot);
        mc.interactionManager.interactItem(p, Hand.MAIN_HAND);
        mc.options.useKey.setPressed(true);
        eating = true;
        ticks = 0;
        return true;
    }

    /** Вызывается каждый тик из ModuleManager. */
    public static void tick(MinecraftClient mc, ClientPlayerEntity p) {
        if (!eating) return;
        ticks++;
        if (p == null || !p.isAlive()) {
            finish(mc, p);
            return;
        }
        if (p.isUsingItem() || ticks < 4) {
            mc.options.useKey.setPressed(true);
            return;
        }
        finish(mc, p);
    }

    private static void finish(MinecraftClient mc, ClientPlayerEntity p) {
        mc.options.useKey.setPressed(false);
        if (p != null && prevSlot >= 0) p.getInventory().setSelectedSlot(prevSlot);
        prevSlot = -1;
        eating = false;
    }
}
