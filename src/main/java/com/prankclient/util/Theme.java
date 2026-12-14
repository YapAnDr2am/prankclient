package com.prankclient.util;

import net.minecraft.client.gui.DrawContext;

public final class Theme {
    private Theme() {}

    public static final int PANEL_BG = 0xE6141419;
    public static final int HEADER_BG = 0xF01A1A24;
    public static final int SETTING_BG = 0xE60E0E13;
    public static final int TEXT = 0xFFFFFFFF;
    public static final int TEXT_DIM = 0xFFA8A8B8;

    private static final int ACCENT_A = 0xFF8B5CF6; // фиолетовый
    private static final int ACCENT_B = 0xFF22D3EE; // голубой

    /** Плавно переливающийся акцентный цвет. offset сдвигает фазу. */
    public static int accent(double offset) {
        double t = (Math.sin(System.currentTimeMillis() / 900.0 + offset) + 1.0) / 2.0;
        return lerp(ACCENT_A, ACCENT_B, t);
    }

    public static int lerp(int a, int b, double t) {
        t = Math.max(0, Math.min(1, t));
        int aa = (int) (((a >>> 24) & 255) + ((((b >>> 24) & 255) - ((a >>> 24) & 255)) * t));
        int ar = (int) (((a >> 16) & 255) + ((((b >> 16) & 255) - ((a >> 16) & 255)) * t));
        int ag = (int) (((a >> 8) & 255) + ((((b >> 8) & 255) - ((a >> 8) & 255)) * t));
        int ab = (int) ((a & 255) + (((b & 255) - (a & 255)) * t));
        return (aa << 24) | (ar << 16) | (ag << 8) | ab;
    }

    public static int withAlpha(int color, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (color & 0xFFFFFF);
    }

    /** Горизонтальный градиент (DrawContext умеет только вертикальный). */
    public static void hGradient(DrawContext c, int x1, int y1, int x2, int y2, int left, int right) {
        int w = x2 - x1;
        if (w <= 0) return;
        int step = 2;
        for (int i = 0; i < w; i += step) {
            c.fill(x1 + i, y1, Math.min(x1 + i + step, x2), y2, lerp(left, right, i / (double) w));
        }
    }
}
