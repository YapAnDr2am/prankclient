package com.prankclient.module;

import com.prankclient.util.InvUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;

/** Пополняет хотбар предметами из инвентаря, когда стак кончается. */
public class AutoRefill extends Module {
    private final NumberSetting threshold = number("Threshold", 8, 1, 32, 1);
    private final NumberSetting delay = number("Delay", 3, 1, 10, 1);
    private final Item[] lastItem = new Item[9];
    private int cd;

    public AutoRefill() {
        super("AutoRefill", "Пополняет хотбар из инвентаря", Category.PLAYER);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null) return;
        if (p.currentScreenHandler != p.playerScreenHandler || p.isUsingItem()) return;
        if (cd > 0) {
            cd--;
            return;
        }

        for (int i = 0; i < 9; i++) {
            ItemStack st = p.getInventory().getStack(i);

            if (st.isEmpty()) {
                Item was = lastItem[i];
                if (was == null) continue;
                int src = find(p, was);
                if (src >= 0) {
                    // положить найденный стак точно в этот слот хотбара
                    mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, InvUtil.screenSlot(src), i,
                            SlotActionType.SWAP, p);
                    cd = (int) delay.get();
                    return;
                }
                lastItem[i] = null;
                continue;
            }

            lastItem[i] = st.getItem();
            if (st.getMaxCount() > 1 && st.getCount() <= (int) threshold.get() && st.getCount() < st.getMaxCount()) {
                int src = find(p, st.getItem());
                if (src >= 0) {
                    // shift-клик: стак из инвентаря добавляется к неполному стаку в хотбаре
                    mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, InvUtil.screenSlot(src), 0,
                            SlotActionType.QUICK_MOVE, p);
                    cd = (int) delay.get();
                    return;
                }
            }
        }
    }

    private static int find(ClientPlayerEntity p, Item item) {
        for (int i = 9; i < 36; i++) {
            if (p.getInventory().getStack(i).isOf(item)) return i;
        }
        return -1;
    }
}
