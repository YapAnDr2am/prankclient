package com.prankclient.module;

import com.prankclient.util.InvUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.SlotActionType;

import java.util.Locale;

/** Надевает лучшую броню из инвентаря, если слот пуст или броня почти сломана. */
public class AutoArmor extends Module {
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final String[] SUFFIX = {"_helmet", "_chestplate", "_leggings", "_boots"};

    private final NumberSetting delay = number("Delay", 3, 1, 10, 1);
    private final BoolSetting replaceWorn = bool("ReplaceWorn", true);
    private final BoolSetting upgrade = bool("Upgrade", false);
    private int cd;

    public AutoArmor() {
        super("AutoArmor", "Сам надевает лучшую броню при поломке", Category.PLAYER);
    }

    private static String idPath(ItemStack s) {
        return Registries.ITEM.getId(s.getItem()).getPath().toLowerCase(Locale.ROOT);
    }

    private static boolean isPiece(ItemStack s, int slotIdx) {
        return !s.isEmpty() && idPath(s).endsWith(SUFFIX[slotIdx]);
    }

    private static double score(ItemStack s) {
        String id = idPath(s);
        double mat = 1;
        if (id.startsWith("netherite")) mat = 6;
        else if (id.startsWith("diamond")) mat = 5;
        else if (id.startsWith("iron")) mat = 4;
        else if (id.startsWith("chainmail")) mat = 3;
        else if (id.startsWith("copper")) mat = 2.5;
        else if (id.startsWith("golden")) mat = 2;
        else if (id.startsWith("turtle")) mat = 2;
        double dur = 1.0;
        if (s.isDamageable() && s.getMaxDamage() > 0) {
            dur = (s.getMaxDamage() - s.getDamage()) / (double) s.getMaxDamage();
        }
        return mat + dur * 0.9;
    }

    private static boolean worn(ItemStack s) {
        return s.isDamageable() && s.getMaxDamage() > 0
                && (s.getMaxDamage() - s.getDamage()) <= s.getMaxDamage() * 0.08;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null) return;
        if (p.currentScreenHandler != p.playerScreenHandler) return;
        if (cd > 0) {
            cd--;
            return;
        }

        for (int s = 0; s < 4; s++) {
            ItemStack cur = p.getEquippedStack(SLOTS[s]);

            // лучший кандидат в инвентаре (не изношенный)
            int bestIdx = -1;
            double bestScore = -1;
            for (int i = 0; i < 36; i++) {
                ItemStack st = p.getInventory().getStack(i);
                if (!isPiece(st, s) || worn(st)) continue;
                double sc = score(st);
                if (sc > bestScore) {
                    bestScore = sc;
                    bestIdx = i;
                }
            }
            if (bestIdx < 0) continue;

            int armorScreenSlot = 5 + s; // 5 голова, 6 грудь, 7 ноги, 8 ботинки
            if (cur.isEmpty()) {
                quickMove(mc, p, InvUtil.screenSlot(bestIdx));
                return;
            }
            boolean shouldSwap = (replaceWorn.get() && worn(cur))
                    || (upgrade.get() && bestScore > score(cur) + 1.0);
            if (shouldSwap) {
                quickMove(mc, p, armorScreenSlot); // снять в инвентарь, надеть новую на следующем тике
                return;
            }
        }
    }

    private void quickMove(MinecraftClient mc, ClientPlayerEntity p, int screenSlot) {
        mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, screenSlot, 0, SlotActionType.QUICK_MOVE, p);
        cd = (int) delay.get();
    }
}
