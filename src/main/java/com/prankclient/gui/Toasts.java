package com.prankclient.gui;

import com.prankclient.util.Theme;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

/** Всплывающие уведомления "Fly ON / OFF" в правом нижнем углу. */
public final class Toasts {
    private Toasts() {}

    private record Toast(String name, boolean on, long time) {}

    private static final List<Toast> LIST = new ArrayList<>();
    private static final long LIFE = 2200;
    public static boolean muted = false;

    public static void push(String name, boolean on) {
        if (muted) return;
        LIST.add(new Toast(name, on, System.currentTimeMillis()));
        if (LIST.size() > 5) LIST.remove(0);
    }

    private static double easeOut(double t) {
        t = Math.max(0, Math.min(1, t));
        return 1 - Math.pow(1 - t, 3);
    }

    public static void render(DrawContext c, TextRenderer tr) {
        long now = System.currentTimeMillis();
        LIST.removeIf(t -> now - t.time() > LIFE);

        int sw = c.getScaledWindowWidth();
        int sh = c.getScaledWindowHeight();
        int y = sh - 44;

        for (int i = LIST.size() - 1; i >= 0; i--) {
            Toast t = LIST.get(i);
            String state = t.on() ? "ON" : "OFF";
            int w = tr.getWidth(t.name()) + tr.getWidth(state) + 22;
            int h = 16;

            long age = now - t.time();
            double slide = 0;
            if (age < 200) slide = 1 - easeOut(age / 200.0);
            else if (age > LIFE - 250) slide = easeOut((age - (LIFE - 250)) / 250.0);

            int x = sw - w - 6 + (int) (slide * (w + 12));
            int accent = t.on() ? 0xFF4ADE80 : 0xFFF87171;

            Theme.roundRect(c, x, y - h, x + w, y, 0xDD101018);
            c.fill(x + 1, y - h + 3, x + 3, y - 3, accent);
            c.drawTextWithShadow(tr, t.name(), x + 9, y - h + 4, Theme.TEXT);
            c.drawTextWithShadow(tr, state, x + 9 + tr.getWidth(t.name()) + 6, y - h + 4, accent);
            y -= h + 4;
        }
    }
}
