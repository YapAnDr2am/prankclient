package com.prankclient.module;

import com.prankclient.util.EatUtil;
import com.prankclient.util.InvUtil;
import com.prankclient.util.ItemUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

/**
 * Спасение хорусом: при низком здоровье, если тотемов, хилок и еды почти нет, а хорус есть,
 * сам съедает его и телепортируется прочь. Хорус переносит в случайное место рядом (до 8 блоков).
 */
public class AutoChorus extends Module {
    private final NumberSetting health = number("Health", 6, 2, 12, 1);
    private final NumberSetting scarce = number("Scarce", 2, 0, 10, 1);
    private int cd;

    public AutoChorus() {
        super("AutoChorus", "При низком здоровье и пустых запасах ест хорус и телепортируется", Category.PLAYER);
    }

    /** Сколько у игрока "спасательных" предметов: тотемы, золотые яблоки, лечебные зелья, еда. */
    private static int supplies(ClientPlayerEntity p) {
        int n = 0;
        for (int i = 0; i < 37; i++) {
            ItemStack st = (i == 36) ? p.getOffHandStack() : p.getInventory().getStack(i);
            if (st.isEmpty()) continue;
            if (st.isOf(Items.TOTEM_OF_UNDYING) || st.isOf(Items.GOLDEN_APPLE) || st.isOf(Items.ENCHANTED_GOLDEN_APPLE)
                    || ItemUtil.hasInstantHealth(st)) {
                n += st.getCount();
            } else if (ItemUtil.isFood(st) && !st.isOf(Items.CHORUS_FRUIT)) {
                n += st.getCount();
            }
        }
        return n;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null) return;
        if (EatUtil.eating || mc.currentScreen != null || !p.isAlive()) return;
        if (cd > 0) {
            cd--;
            return;
        }
        if (p.getHealth() > health.get() || supplies(p) > scarce.get()) return;

        int slot = InvUtil.findHotbar(p, Items.CHORUS_FRUIT);
        if (slot < 0) {
            // хорус лежит в основном инвентаре: переносим в пустой слот хотбара (или в последний)
            int inv = -1;
            for (int i = 9; i < 36; i++) {
                if (p.getInventory().getStack(i).isOf(Items.CHORUS_FRUIT)) {
                    inv = i;
                    break;
                }
            }
            if (inv < 0 || p.currentScreenHandler != p.playerScreenHandler) return;
            int target = 8;
            for (int i = 0; i < 9; i++) {
                if (p.getInventory().getStack(i).isEmpty()) {
                    target = i;
                    break;
                }
            }
            mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, InvUtil.screenSlot(inv), target,
                    SlotActionType.SWAP, p);
            cd = 3;
            return;
        }
        EatUtil.start(mc, p, slot);
        cd = 100;
    }
}
