package com.prankclient.util;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Item;

public final class InvUtil {
    private InvUtil() {}

    /** Слот хотбара (0-8) с предметом или -1. */
    public static int findHotbar(ClientPlayerEntity p, Item item) {
        for (int i = 0; i < 9; i++) {
            if (p.getInventory().getStack(i).isOf(item)) return i;
        }
        return -1;
    }

    /** Индекс слота инвентаря игрока -> номер слота в окне инвентаря (playerScreenHandler). */
    public static int screenSlot(int invIndex) {
        return invIndex < 9 ? 36 + invIndex : invIndex;
    }
}
