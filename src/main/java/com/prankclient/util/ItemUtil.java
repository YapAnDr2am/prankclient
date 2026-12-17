package com.prankclient.util;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;

import java.util.Locale;

public final class ItemUtil {
    private ItemUtil() {}

    public static String path(ItemStack s) {
        return Registries.ITEM.getId(s.getItem()).getPath().toLowerCase(Locale.ROOT);
    }

    public static boolean isFood(ItemStack s) {
        return !s.isEmpty() && s.contains(DataComponentTypes.FOOD);
    }

    /** Зелье с мгновенным лечением (обычное, взрывное или оседающее). */
    public static boolean hasInstantHealth(ItemStack s) {
        if (s.isEmpty()) return false;
        PotionContentsComponent pc = s.get(DataComponentTypes.POTION_CONTENTS);
        if (pc == null) return false;
        for (StatusEffectInstance e : pc.getEffects()) {
            if (e.getEffectType().equals(StatusEffects.INSTANT_HEALTH)) return true;
        }
        return false;
    }

    /** Оценка материала инструмента, оружия или брони по названию предмета. */
    public static double material(String id) {
        if (id.startsWith("netherite")) return 6;
        if (id.startsWith("diamond")) return 5;
        if (id.startsWith("iron")) return 4;
        if (id.startsWith("copper")) return 3.5;
        if (id.startsWith("stone")) return 3;
        if (id.startsWith("golden")) return 2;
        return 1;
    }
}
