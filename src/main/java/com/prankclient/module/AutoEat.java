package com.prankclient.module;

import com.prankclient.util.EatUtil;
import com.prankclient.util.ItemUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** Ест еду из хотбара, когда голодно, а при низком здоровье - золотое яблоко. */
public class AutoEat extends Module {
    private static final Set<String> BAD = Set.of(
            "rotten_flesh", "spider_eye", "poisonous_potato", "pufferfish", "suspicious_stew", "chicken", "chorus_fruit");
    private static final Map<String, Double> VALUE = new HashMap<>();

    static {
        VALUE.put("cooked_beef", 8.0);
        VALUE.put("cooked_porkchop", 8.0);
        VALUE.put("rabbit_stew", 8.0);
        VALUE.put("pumpkin_pie", 7.0);
        VALUE.put("golden_carrot", 7.0);
        VALUE.put("cooked_mutton", 6.0);
        VALUE.put("cooked_chicken", 6.0);
        VALUE.put("cooked_salmon", 6.0);
        VALUE.put("mushroom_stew", 6.0);
        VALUE.put("beetroot_soup", 6.0);
        VALUE.put("bread", 5.0);
        VALUE.put("baked_potato", 5.0);
        VALUE.put("cooked_cod", 5.0);
        VALUE.put("cooked_rabbit", 5.0);
        VALUE.put("apple", 4.0);
        VALUE.put("carrot", 3.0);
        VALUE.put("beef", 3.0);
        VALUE.put("porkchop", 3.0);
    }

    private final NumberSetting hunger = number("Hunger", 14, 4, 19, 1);
    private final NumberSetting gappleHp = number("GappleHP", 10, 2, 18, 1);
    private final BoolSetting gapple = bool("Gapple", true);
    private final BoolSetting avoidBad = bool("AvoidBad", true);
    private int cd;

    public AutoEat() {
        super("AutoEat", "Сам ест при голоде, золотое яблоко при низком здоровье", Category.PLAYER);
    }

    private static boolean isGoldenApple(String path) {
        return path.equals("golden_apple") || path.equals("enchanted_golden_apple");
    }

    private static int gappleSlot(ClientPlayerEntity p) {
        int best = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack st = p.getInventory().getStack(i);
            if (st.isOf(Items.ENCHANTED_GOLDEN_APPLE)) return i;
            if (st.isOf(Items.GOLDEN_APPLE)) best = i;
        }
        return best;
    }

    private int foodSlot(ClientPlayerEntity p) {
        int best = -1;
        double bestVal = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack st = p.getInventory().getStack(i);
            if (!ItemUtil.isFood(st)) continue;
            String path = ItemUtil.path(st);
            if (isGoldenApple(path)) continue; // золотые яблоки берегим на случай низкого здоровья
            if (avoidBad.get() && BAD.contains(path)) continue;
            double v = VALUE.getOrDefault(path, 3.0);
            if (v > bestVal) {
                bestVal = v;
                best = i;
            }
        }
        return best;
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

        if (gapple.get() && p.getHealth() <= gappleHp.get()) {
            int s = gappleSlot(p);
            if (s >= 0) {
                EatUtil.start(mc, p, s);
                cd = 20;
                return;
            }
        }
        if (p.getHungerManager().getFoodLevel() <= hunger.get()) {
            int s = foodSlot(p);
            if (s >= 0) {
                EatUtil.start(mc, p, s);
                cd = 10;
            }
        }
    }
}
