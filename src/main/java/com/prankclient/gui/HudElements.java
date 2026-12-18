package com.prankclient.gui;

import com.prankclient.PrankClient;
import com.prankclient.module.Keystrokes;
import com.prankclient.module.StatsHud;
import com.prankclient.util.HitTracker;
import com.prankclient.util.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.GameOptions;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Элементы HUD: клавиши, броня, эффекты и счётчики. Положение берётся из HudLayout. */
public final class HudElements {
    private HudElements() {}

    // ---------- клавиши ----------

    private static void key(DrawContext c, TextRenderer tr, int x, int y, int w, int h, String label, boolean down) {
        Theme.roundRect(c, x, y, x + w, y + h, down ? Theme.withAlpha(Theme.accent(x * 0.02), 0xDD) : 0xAA101018);
        c.drawTextWithShadow(tr, label, x + (w - tr.getWidth(label)) / 2, y + (h - 9) / 2 + 1,
                down ? Theme.TEXT : Theme.TEXT_DIM);
    }

    public static void keystrokes(DrawContext c, TextRenderer tr, MinecraftClient mc, Keystrokes k) {
        int s = 18;
        int g = 2;
        int w = 3 * s + 2 * g;
        int sw = c.getScaledWindowWidth();
        int x = HudLayout.px(HudLayout.KEYS, sw, w);
        int y = HudLayout.Y[HudLayout.KEYS];
        GameOptions o = mc.options;

        key(c, tr, x + s + g, y, s, s, "W", o.forwardKey.isPressed());
        key(c, tr, x, y + s + g, s, s, "A", o.leftKey.isPressed());
        key(c, tr, x + s + g, y + s + g, s, s, "S", o.backKey.isPressed());
        key(c, tr, x + 2 * (s + g), y + s + g, s, s, "D", o.rightKey.isPressed());

        int end = y + 2 * s + g;
        if (k.space.get()) {
            end += g;
            key(c, tr, x, end, w, 12, "----", o.jumpKey.isPressed());
            end += 12;
        }
        if (k.mouse.get()) {
            end += g;
            int bw = (w - g) / 2;
            key(c, tr, x, end, bw, s, "L " + k.cpsL(), o.attackKey.isPressed());
            key(c, tr, x + bw + g, end, bw, s, "R " + k.cpsR(), o.useKey.isPressed());
            end += s;
        }
        HudLayout.setBounds(HudLayout.KEYS, x, y, w, end - y);
    }

    // ---------- броня ----------

    public static void armor(DrawContext c, TextRenderer tr, MinecraftClient mc, boolean preview) {
        ClientPlayerEntity p = mc.player;
        if (p == null) return;

        List<ItemStack> rows = new ArrayList<>();
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack st = p.getEquippedStack(slot);
            if (!st.isEmpty()) rows.add(st);
        }
        if (!p.getMainHandStack().isEmpty()) rows.add(p.getMainHandStack());
        if (!p.getOffHandStack().isEmpty()) rows.add(p.getOffHandStack());
        if (rows.isEmpty() && preview) rows.add(new ItemStack(Items.DIAMOND_CHESTPLATE));

        int w = 4 + 16 + 4 + tr.getWidth("100%") + 6;
        int h = rows.size() * 18 + 4;
        int sw = c.getScaledWindowWidth();
        int x = HudLayout.px(HudLayout.ARMOR, sw, w);
        int y = HudLayout.Y[HudLayout.ARMOR];
        HudLayout.setBounds(HudLayout.ARMOR, x, y, w, Math.max(h, 12));
        if (rows.isEmpty()) return;

        Theme.roundRect(c, x, y, x + w, y + h, 0xAA101018);
        for (int i = 0; i < rows.size(); i++) {
            ItemStack st = rows.get(i);
            int ry = y + 2 + i * 18;
            c.drawItemWithoutEntity(st, x + 4, ry);

            String t = "";
            int col = Theme.TEXT_DIM;
            if (st.isDamageable() && st.getMaxDamage() > 0) {
                double ratio = (st.getMaxDamage() - st.getDamage()) / (double) st.getMaxDamage();
                t = (int) Math.round(ratio * 100) + "%";
                col = Theme.lerp(0xFFFF5555, 0xFF55FF55, ratio);
            } else if (st.getCount() > 1) {
                t = "x" + st.getCount();
                col = Theme.TEXT;
            }
            c.drawTextWithShadow(tr, t, x + 24, ry + 4, col);
        }
    }

    // ---------- эффекты ----------

    public static void effects(DrawContext c, TextRenderer tr, MinecraftClient mc, boolean preview) {
        ClientPlayerEntity p = mc.player;
        if (p == null) return;

        List<String> names = new ArrayList<>();
        List<String> times = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        for (StatusEffectInstance e : p.getStatusEffects()) {
            String n = e.getEffectType().value().getName().getString();
            if (e.getAmplifier() > 0) n += " " + (e.getAmplifier() + 1);
            int sec = e.getDuration() / 20;
            names.add(n);
            times.add(e.isInfinite() ? "inf" : String.format(Locale.ROOT, "%d:%02d", sec / 60, sec % 60));
            colors.add(e.getEffectType().value().getCategory() == StatusEffectCategory.HARMFUL ? 0xFFFF6B6B : 0xFF6BFF8B);
        }
        if (names.isEmpty() && preview) {
            names.add("Speed 2");
            times.add("1:30");
            colors.add(0xFF6BFF8B);
        }

        int maxW = 0;
        for (int i = 0; i < names.size(); i++) {
            maxW = Math.max(maxW, tr.getWidth(names.get(i)) + tr.getWidth(times.get(i)) + 12);
        }
        int w = maxW + 8;
        int h = names.size() * 11 + 4;
        int sw = c.getScaledWindowWidth();
        int x = HudLayout.px(HudLayout.EFFECTS, sw, w);
        int y = HudLayout.Y[HudLayout.EFFECTS];
        HudLayout.setBounds(HudLayout.EFFECTS, x, y, w, Math.max(h, 12));
        if (names.isEmpty()) return;

        Theme.roundRect(c, x, y, x + w, y + h, 0xAA101018);
        for (int i = 0; i < names.size(); i++) {
            int ry = y + 3 + i * 11;
            c.drawTextWithShadow(tr, names.get(i), x + 4, ry, colors.get(i));
            c.drawTextWithShadow(tr, times.get(i), x + w - 4 - tr.getWidth(times.get(i)), ry, Theme.TEXT);
        }
    }

    // ---------- счётчики ----------

    public static void stats(DrawContext c, TextRenderer tr, MinecraftClient mc, StatsHud s) {
        List<String> lines = new ArrayList<>();
        if (s.showPing.get()) {
            int ping = 0;
            ClientPlayNetworkHandler net = mc.getNetworkHandler();
            if (net != null && mc.player != null && net.getPlayerListEntry(mc.player.getUuid()) != null) {
                ping = net.getPlayerListEntry(mc.player.getUuid()).getLatency();
            }
            lines.add("Ping: " + ping + " ms");
        }
        if (s.showSpeed.get()) lines.add(String.format(Locale.ROOT, "Speed: %.1f b/s", s.speed()));
        if (s.showCombo.get()) lines.add("Combo: " + HitTracker.combo);

        int maxW = 40;
        for (String l : lines) maxW = Math.max(maxW, tr.getWidth(l));
        int w = maxW + 10;
        int h = lines.size() * 11 + 4;
        int sw = c.getScaledWindowWidth();
        int x = HudLayout.px(HudLayout.STATS, sw, w);
        int y = HudLayout.Y[HudLayout.STATS];
        HudLayout.setBounds(HudLayout.STATS, x, y, w, Math.max(h, 12));
        if (lines.isEmpty()) return;

        Theme.roundRect(c, x, y, x + w, y + h, 0xAA101018);
        for (int i = 0; i < lines.size(); i++) {
            c.drawTextWithShadow(tr, lines.get(i), x + 5, y + 3 + i * 11, Theme.TEXT);
        }
    }
}
