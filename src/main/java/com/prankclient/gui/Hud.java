package com.prankclient.gui;

import com.prankclient.PrankClient;
import com.prankclient.module.Module;
import com.prankclient.util.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class Hud {
    private Hud() {}

    public static void render(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden || !PrankClient.modules.hud.isEnabled()) return;
        TextRenderer tr = mc.textRenderer;

        // вотермарка
        String name = "PrankClient";
        int w = tr.getWidth(name) + 12;
        c.fill(4, 4, 4 + w, 17, 0xCC121218);
        c.fill(4, 4, 6, 17, Theme.accent(0));
        Theme.hGradient(c, 4, 17, 4 + w, 19, Theme.accent(0), Theme.accent(1.6));
        c.drawTextWithShadow(tr, name, 10, 7, Theme.TEXT);

        // координаты и FPS
        String info = String.format(Locale.ROOT, "XYZ %.0f %.0f %.0f  |  %d FPS",
                mc.player.getX(), mc.player.getY(), mc.player.getZ(), mc.getCurrentFps());
        c.drawTextWithShadow(tr, info, 6, 23, Theme.TEXT_DIM);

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
            int tw = tr.getWidth(m.name);
            int x = sw - tw - 10;
            int col = Theme.accent(i * 0.5);
            c.fill(x - 2, y, sw, y + 11, 0xAA101018);
            c.fill(sw - 2, y, sw, y + 11, col);
            c.drawTextWithShadow(tr, m.name, x + 2, y + 2, col);
            y += 11;
            i++;
        }
    }
}
