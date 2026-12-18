package com.prankclient.module;

import com.prankclient.util.HitTracker;
import com.prankclient.util.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/**
 * Надстройка над ванильным прицелом: кольцо, скобки, точка или плюс, динамический зазор и хитмаркер.
 * Ванильный прицел остаётся на месте.
 */
public class Crosshair extends Module {
    private static final int[] COLORS = {0, 0xFFFFFFFF, 0xFF55FF55, 0xFFFF5555, 0xFF55FFFF};

    public final ModeSetting style = mode("Style", 0, "Ring", "Brackets", "Dot", "Plus");
    public final ModeSetting color = mode("Color", 0, "Accent", "White", "Green", "Red", "Cyan");
    public final NumberSetting size = number("Size", 8, 3, 20, 1);
    public final BoolSetting dynamic = bool("Dynamic", true);
    public final BoolSetting hitmarker = bool("Hitmarker", true);

    public Crosshair() {
        super("Crosshair", "Свой прицел поверх ванильного и хитмаркер при попадании", Category.HUD);
    }

    private int col() {
        return color.index() == 0 ? Theme.accent(0) : COLORS[color.index()];
    }

    public void render(DrawContext c, MinecraftClient mc) {
        if (mc.player == null || mc.currentScreen != null || !mc.options.getPerspective().isFirstPerson()) return;
        int cx = c.getScaledWindowWidth() / 2;
        int cy = c.getScaledWindowHeight() / 2;

        int r = (int) size.get();
        if (dynamic.get()) {
            double sp = mc.player.getVelocity().horizontalLength();
            if (sp > 0.05) r += 2;
            if (!mc.player.isOnGround()) r += 3;
        }
        int col = col();

        switch (style.index()) {
            case 1 -> {
                int len = Math.max(3, r / 2);
                brackets(c, cx, cy, r, len, 0xFF000000, 3);
                brackets(c, cx, cy, r, len, col, 1);
            }
            case 2 -> {
                c.fill(cx - 2, cy - 2, cx + 3, cy + 3, 0xFF000000);
                c.fill(cx - 1, cy - 1, cx + 2, cy + 2, col);
            }
            case 3 -> {
                int g = Math.max(2, r / 3);
                plus(c, cx, cy, g, r, 0xFF000000, 3);
                plus(c, cx, cy, g, r, col, 1);
            }
            default -> {
                for (int i = 0; i < 32; i++) {
                    double a = i * Math.PI * 2 / 32;
                    int x = cx + (int) Math.round(Math.cos(a) * r);
                    int y = cy + (int) Math.round(Math.sin(a) * r);
                    c.fill(x - 1, y - 1, x + 2, y + 2, 0xFF000000);
                }
                for (int i = 0; i < 32; i++) {
                    double a = i * Math.PI * 2 / 32;
                    int x = cx + (int) Math.round(Math.cos(a) * r);
                    int y = cy + (int) Math.round(Math.sin(a) * r);
                    c.fill(x, y, x + 1, y + 1, col);
                }
            }
        }

        if (hitmarker.get() && System.currentTimeMillis() < HitTracker.hitmarkerUntil) {
            for (int i = 4; i <= 9; i++) {
                for (int sx = -1; sx <= 1; sx += 2) {
                    for (int sy = -1; sy <= 1; sy += 2) {
                        c.fill(cx + sx * i - 1, cy + sy * i - 1, cx + sx * i + 1, cy + sy * i + 1, 0xFFFFFFFF);
                    }
                }
            }
        }
    }

    private static void brackets(DrawContext c, int cx, int cy, int r, int len, int col, int t) {
        int h = t / 2;
        // верхний левый, верхний правый, нижний левый, нижний правый
        c.fill(cx - r - h, cy - r - h, cx - r + len, cy - r + h + 1, col);
        c.fill(cx - r - h, cy - r - h, cx - r + h + 1, cy - r + len, col);
        c.fill(cx + r - len, cy - r - h, cx + r + h + 1, cy - r + h + 1, col);
        c.fill(cx + r - h, cy - r - h, cx + r + h + 1, cy - r + len, col);
        c.fill(cx - r - h, cy + r - h, cx - r + len, cy + r + h + 1, col);
        c.fill(cx - r - h, cy + r - len, cx - r + h + 1, cy + r + h + 1, col);
        c.fill(cx + r - len, cy + r - h, cx + r + h + 1, cy + r + h + 1, col);
        c.fill(cx + r - h, cy + r - len, cx + r + h + 1, cy + r + h + 1, col);
    }

    private static void plus(DrawContext c, int cx, int cy, int gap, int r, int col, int t) {
        int h = t / 2;
        c.fill(cx - r, cy - h, cx - gap, cy + h + 1, col);
        c.fill(cx + gap + 1, cy - h, cx + r + 1, cy + h + 1, col);
        c.fill(cx - h, cy - r, cx + h + 1, cy - gap, col);
        c.fill(cx - h, cy + gap + 1, cx + h + 1, cy + r + 1, col);
    }
}
