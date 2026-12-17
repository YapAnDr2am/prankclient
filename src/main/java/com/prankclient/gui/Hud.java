package com.prankclient.gui;

import com.prankclient.PrankClient;
import com.prankclient.module.Module;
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

        // покадровые обновления (плавная камера, без тряски при уроне)
        PrankClient.modules.freeCam.frame(mc);
        PrankClient.modules.noHurtCam.frame(mc);

        if (mc.options.hudHidden) return;
        TextRenderer tr = mc.textRenderer;

        // ESP / Tracers / NameTags / XRay
        Overlay.render(c, mc, tickCounter.getTickProgress(false));

        // уведомления работают всегда, даже если HUD выключен
        Toasts.render(c, tr);

        if (!PrankClient.modules.hud.isEnabled()) return;
        drawElements(c, mc, tr, false);
    }

    /**
     * Рисует элементы HUD по положениям из HudLayout и запоминает их границы.
     * preview = true: для редактора HUD (список модулей показывается, даже если ничего не включено).
     */
    public static void drawElements(DrawContext c, MinecraftClient mc, TextRenderer tr, boolean preview) {
        // вотермарка
        String name = "PrankClient";
        String ver = " " + PrankClient.version();
        int w = tr.getWidth(name) + tr.getWidth(ver) + 14;
        int x = HudLayout.wmX;
        int y = HudLayout.wmY;
        Theme.roundRect(c, x, y, x + w, y + 15, 0xCC121218);
        Theme.hGradient(c, x + 3, y + 13, x + w - 3, y + 14, Theme.accent(0), Theme.accent(1.6));
        int tw = Theme.gradientText(c, tr, name, x + 6, y + 4, 0);
        c.drawTextWithShadow(tr, ver, x + 6 + tw, y + 4, Theme.TEXT_DIM);
        setBounds(0, x, y, w, 15);

        // координаты и FPS
        String info = "XYZ 0 0 0  |  0 FPS";
        if (mc.player != null) {
            info = String.format(Locale.ROOT, "XYZ %.0f %.0f %.0f  |  %d FPS",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ(), mc.getCurrentFps());
        }
        c.drawTextWithShadow(tr, info, HudLayout.infoX, HudLayout.infoY, Theme.TEXT_DIM);
        setBounds(1, HudLayout.infoX, HudLayout.infoY, tr.getWidth(info), 10);

        // список включённых модулей
        List<Module> on = new ArrayList<>();
        for (Module m : PrankClient.modules.all) {
            if (m.isEnabled() && m != PrankClient.modules.hud) on.add(m);
        }
        if (preview && on.isEmpty()) {
            for (int i = 0; i < Math.min(4, PrankClient.modules.all.size()); i++) on.add(PrankClient.modules.all.get(i));
        }
        on.sort(Comparator.comparingInt((Module m) -> tr.getWidth(m.name)).reversed());

        int sw = c.getScaledWindowWidth();
        int right = sw - HudLayout.listRight;
        int ly = HudLayout.listY;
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
        setBounds(2, right - bw, ly, bw, Math.max(11, cy - ly));
                TargetHud.render(c, mc, tr, preview);
        
    }

    private static void setBounds(int i, int x, int y, int w, int h) {
        HudLayout.bounds[i][0] = x;
        HudLayout.bounds[i][1] = y;
        HudLayout.bounds[i][2] = w;
        HudLayout.bounds[i][3] = h;
    }
}
