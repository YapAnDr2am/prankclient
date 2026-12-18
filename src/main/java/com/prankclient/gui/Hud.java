package com.prankclient.gui;

import com.prankclient.PrankClient;
import com.prankclient.module.Module;
import com.prankclient.module.ModuleManager;
import com.prankclient.util.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class Hud {
    private Hud() {}

    public static void render(DrawContext c, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        ModuleManager mm = PrankClient.modules;

        // покадровые обновления (плавная камера, без тряски при уроне)
        mm.freeCam.frame(mc);
        mm.noHurtCam.frame(mc);

        if (mc.options.hudHidden) return;
        TextRenderer tr = mc.textRenderer;

        // экранные эффекты
        if (mm.tint.isEnabled()) mm.tint.render(c);
        if (mm.lowHealth.isEnabled()) mm.lowHealth.render(c, mc);

        // ESP, Tracers, NameTags, XRay и другие
        Overlay.render(c, mc, tickCounter.getTickProgress(false));

        if (mm.crosshair.isEnabled()) mm.crosshair.render(c, mc);

        // уведомления работают всегда, даже если HUD выключен
        Toasts.render(c, tr);

        drawElements(c, mc, tr, false);
    }

    /**
     * Рисует элементы HUD по положениям из HudLayout и запоминает их границы.
     * preview = true: для редактора HUD (рисуются все элементы, даже выключенные).
     */
    public static void drawElements(DrawContext c, MinecraftClient mc, TextRenderer tr, boolean preview) {
        ModuleManager mm = PrankClient.modules;

        if (preview || mm.hud.isEnabled()) {
            watermark(c, tr);
            info(c, mc, tr);
            list(c, tr, preview);
        }
        if (preview || mm.keystrokes.isEnabled()) HudElements.keystrokes(c, tr, mc, mm.keystrokes);
        if (preview || mm.armorHud.isEnabled()) HudElements.armor(c, tr, mc, preview);
        if (preview || mm.effectsHud.isEnabled()) HudElements.effects(c, tr, mc, preview);
        if (preview || mm.statsHud.isEnabled()) HudElements.stats(c, tr, mc, mm.statsHud);
    }

    private static void watermark(DrawContext c, TextRenderer tr) {
        String name = "PrankClient";
        String ver = " " + PrankClient.version();
        int w = tr.getWidth(name) + tr.getWidth(ver) + 14;
        int x = HudLayout.X[HudLayout.WM];
        int y = HudLayout.Y[HudLayout.WM];
        Theme.roundRect(c, x, y, x + w, y + 15, 0xCC121218);
        Theme.hGradient(c, x + 3, y + 13, x + w - 3, y + 14, Theme.accent(0), Theme.accent(1.6));
        int tw = Theme.gradientText(c, tr, name, x + 6, y + 4, 0);
        c.drawTextWithShadow(tr, ver, x + 6 + tw, y + 4, Theme.TEXT_DIM);
        HudLayout.setBounds(HudLayout.WM, x, y, w, 15);
    }

    private static void info(DrawContext c, MinecraftClient mc, TextRenderer tr) {
        String info = "XYZ 0 0 0  |  0 FPS";
        if (mc.player != null) {
            info = String.format(Locale.ROOT, "XYZ %.0f %.0f %.0f  |  %d FPS",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ(), mc.getCurrentFps());
        }
        int x = HudLayout.X[HudLayout.INFO];
        int y = HudLayout.Y[HudLayout.INFO];
        c.drawTextWithShadow(tr, info, x, y, Theme.TEXT_DIM);
        HudLayout.setBounds(HudLayout.INFO, x, y, tr.getWidth(info), 10);
    }

    private static void list(DrawContext c, TextRenderer tr, boolean preview) {
        List<Module> on = new ArrayList<>();
        for (Module m : PrankClient.modules.all) {
            if (m.isEnabled() && m != PrankClient.modules.hud && !m.hideInList) on.add(m);
        }
        if (preview && on.isEmpty()) {
            for (int i = 0; i < Math.min(4, PrankClient.modules.all.size()); i++) on.add(PrankClient.modules.all.get(i));
        }
        on.sort(Comparator.comparingInt((Module m) -> tr.getWidth(m.name)).reversed());

        int sw = c.getScaledWindowWidth();
        int right = sw - HudLayout.X[HudLayout.LIST];
        int ly = HudLayout.Y[HudLayout.LIST];
        int maxW = 0;
        int i = 0;
        int cy = ly;
        for (Module m : on) {
            int mw = tr.getWidth(m.name);
            maxW = Math.max(maxW, mw);
            int tx = right - mw - 10;
            int col = Theme.accent(i * 0.5);
            c.fill(tx - 2, cy, right, cy + 11, 0xAA101018);
            c.fill(right - 2, cy, right, cy + 11, col);
            c.fill(tx - 3, cy, tx - 2, cy + 11, Theme.withAlpha(col, 0x80));
            c.drawTextWithShadow(tr, m.name, tx + 2, cy + 2, col);
            cy += 11;
            i++;
        }
        int bw = maxW + 14;
        HudLayout.setBounds(HudLayout.LIST, right - bw, ly, bw, Math.max(11, cy - ly));
    }
}
