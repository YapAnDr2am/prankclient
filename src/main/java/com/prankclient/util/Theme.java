package com.prankclient.util;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

public final class Theme {
    private Theme() {}

    public static final int PANEL_BG = 0xE6141419;
    public static final int HEADER_BG = 0xF01A1A24;
    public static final int SETTING_BG = 0xE60E0E13;
    public static final int TEXT = 0xFFFFFFFF;
    public static final int TEXT_DIM = 0xFFA8A8B8;

    public static final String[] PRESET_NAMES = {"Violet", "Sunset", "Emerald", "Ice", "Crimson", "Candy"};
    private static final int[][] PRESETS = {
            {0xFF8B5CF6, 0xFF22D3EE},
            {0xFFFF7A18, 0xFFFF3D81},
            {0xFF34D399, 0xFF38BDF8},
            {0xFF93C5FD, 0xFFE0F2FE},
            {0xFFEF4444, 0xFFF97316},
            {0xFFF472B6, 0xFFA78BFA}
    };

    /** Текущая цветовая тема (индекс в PRESETS) и размер меню (0 мелкий, 1 обычный, 2 крупный). */
    public static int preset = 0;
    public static int menuSize = 1;
    public static final String[] SIZE_NAMES = {"Мелкий", "Обычный", "Крупный"};

    public static void nextPreset() {
        preset = (preset + 1) % PRESETS.length;
    }

    /** Плавно переливающийся акцентный цвет. offset сдвигает фазу. */
    public static int accent(double offset) {
        double t = (Math.sin(System.currentTimeMillis() / 900.0 + offset) + 1.0) / 2.0;
        return lerp(PRESETS[preset][0], PRESETS[preset][1], t);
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
    public static int scaleAlpha(int color, double f) {
        int a = (int) (((color >>> 24) & 255) * Math.max(0, Math.min(1, f)));
        return (a << 24) | (color & 0xFFFFFF);
    }

    /** Прямоугольник со скруглёнными углами (радиус 2 px). */
    public static void roundRect(DrawContext c, int x1, int y1, int x2, int y2, int color) {
        if (x2 - x1 < 6 || y2 - y1 < 6) {
            c.fill(x1, y1, x2, y2, color);
            return;
        }
        c.fill(x1 + 2, y1, x2 - 2, y1 + 1, color);
        c.fill(x1 + 1, y1 + 1, x2 - 1, y1 + 2, color);
        c.fill(x1, y1 + 2, x2, y2 - 2, color);
        c.fill(x1 + 1, y2 - 2, x2 - 1, y2 - 1, color);
        c.fill(x1 + 2, y2 - 1, x2 - 2, y2, color);
    }

    /** Текст, каждая буква которого переливается своим цветом. Возвращает ширину. */
    public static int gradientText(DrawContext c, TextRenderer tr, String text, int x, int y, double offset) {
        int cx = x;
        for (int i = 0; i < text.length(); i++) {
            String ch = text.substring(i, i + 1);
            c.drawTextWithShadow(tr, ch, cx, y, accent(offset + i * 0.25));
            cx += tr.getWidth(ch);
        }
        return cx - x;
    }
}
