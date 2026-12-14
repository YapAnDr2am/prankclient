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

        // ESP / Tracers / NameTags
        Overlay.render(c, mc, tickCounter.getTickProgress(false));

        // уведомления работают всегда, даже если HUD выключен
        Toasts.render(c, tr);

        if (!PrankClient.modules.hud.isEnabled()) return;

        // вотермарка
        String name = "PrankClient";
        String ver = " 1.0";
        int w = tr.getWidth(name) + tr.getWidth(ver) + 14;
        Theme.roundRect(c, 4, 4, 4 + w, 19, 0xCC121218);
        Theme.hGradient(c, 7, 17, 1 + w, 18, Theme.accent(0), Theme.accent(1.6));
        int tw = Theme.gradientText(c, tr, name, 10, 8, 0);
        c.drawTextWithShadow(tr, ver, 10 + tw, 8, Theme.TEXT_DIM);

        // координаты и FPS
        String info = String.format(Locale.ROOT, "XYZ %.0f %.0f %.0f  |  %d FPS",
                mc.player.getX(), mc.player.getY(), mc.player.getZ(), mc.getCurrentFps());
        c.drawTextWithShadow(tr, info, 7, 24, Theme.TEXT_DIM);

        // список включённых модулей справа
        List<Module> on = new ArrayList<>();
        for (Module m : PrankClient.modules.all) {
            if (m.isEnabled() && m != PrankClient.modules.hud) on.add(m);
        }
        on.sort(Comparator.comparingInt((Module m) -> tr.getWidth(m.name)).reversed());

        int sw = c.getScaledWindowWidth();
        int y = 4;
        int i = 0;
        for (Module m : on) {
            int mw = tr.getWidth(m.name);
            int x = sw - mw - 10;
            int col = Theme.accent(i * 0.5);
            c.fill(x - 2, y, sw, y + 11, 0xAA101018);
            c.fill(sw - 2, y, sw, y + 11, col);
            c.fill(x - 3, y, x - 2, y + 11, Theme.withAlpha(col, 0x80));
            c.drawTextWithShadow(tr, m.name, x + 2, y + 2, col);
            y += 11;
            i++;
        }
    }
}
