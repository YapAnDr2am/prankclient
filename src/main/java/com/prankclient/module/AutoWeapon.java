package com.prankclient.module;

import com.prankclient.util.ItemUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;

/** Перед ударом (KillAura, TriggerBot) берёт лучшее оружие из хотбара, а против щита - топор. */
public class AutoWeapon extends Module {
    private final BoolSetting axeVsShield = bool("AxeVsShield", true);

    public AutoWeapon() {
        super("AutoWeapon", "Сам выбирает лучшее оружие, против щита берёт топор", Category.FIGHT);
    }

    private static double score(ItemStack st, boolean blocking) {
        if (st.isEmpty()) return -1;
        String id = ItemUtil.path(st);
        double mat = ItemUtil.material(id);
        if (id.endsWith("_sword")) return (blocking ? 20 : 50) + mat;
        if (id.endsWith("_axe")) return (blocking ? 60 : 40) + mat;
        if (id.endsWith("_spear")) return 30 + mat;
        if (id.equals("mace")) return 35;
        if (id.equals("trident")) return 25;
        return -1;
    }

    public void apply(ClientPlayerEntity p, Entity target) {
        boolean blocking = axeVsShield.get() && target instanceof LivingEntity le && le.isBlocking();
        int best = -1;
        double bestScore = -1;
        for (int i = 0; i < 9; i++) {
            double sc = score(p.getInventory().getStack(i), blocking);
            if (sc > bestScore) {
                bestScore = sc;
                best = i;
            }
        }
        if (best >= 0 && best != p.getInventory().getSelectedSlot()) p.getInventory().setSelectedSlot(best);
    }
}
