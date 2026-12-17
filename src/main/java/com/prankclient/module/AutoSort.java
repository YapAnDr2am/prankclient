package com.prankclient.module;

import com.prankclient.util.ItemUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;

/** Включил: сортирует основной инвентарь (по названию предмета, затем по количеству) и сам выключается. */
public class AutoSort extends Module {
    private int cd;
    private int swaps;

    public AutoSort() {
        super("AutoSort", "Сортирует инвентарь и выключается", Category.PLAYER);
        persistEnabled = false;
    }

    @Override
    protected void onEnable() {
        swaps = 0;
        cd = 0;
    }

    private static boolean less(ItemStack a, ItemStack b) {
        if (a.isEmpty()) return false;
        if (b.isEmpty()) return true;
        int c = ItemUtil.path(a).compareTo(ItemUtil.path(b));
        if (c != 0) return c < 0;
        return a.getCount() > b.getCount();
    }

    private static void swap(MinecraftClient mc, ClientPlayerEntity p, int i, int j) {
        int id = p.playerScreenHandler.syncId;
        mc.interactionManager.clickSlot(id, i, 0, SlotActionType.PICKUP, p);
        mc.interactionManager.clickSlot(id, j, 0, SlotActionType.PICKUP, p);
        mc.interactionManager.clickSlot(id, i, 0, SlotActionType.PICKUP, p);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null) return;
        if (p.currentScreenHandler != p.playerScreenHandler) return;
        if (!p.playerScreenHandler.getCursorStack().isEmpty()) return;
        if (cd > 0) {
            cd--;
            return;
        }

        for (int i = 9; i < 36; i++) {
            int bestJ = i;
            for (int j = i + 1; j < 36; j++) {
                if (less(p.getInventory().getStack(j), p.getInventory().getStack(bestJ))) bestJ = j;
            }
            if (bestJ != i) {
                swap(mc, p, i, bestJ);
                cd = 1;
                if (++swaps > 80) setEnabled(false); // защита от зацикливания
                return;
            }
        }
        setEnabled(false); // всё отсортировано
    }
}
