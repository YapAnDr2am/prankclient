package com.prankclient.module;

import com.prankclient.util.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Красная виньетка по краям экрана, когда здоровье низкое. */
public class LowHealth extends Module {
    public final NumberSetting threshold = number("Threshold", 8, 2, 18, 1);
    public final NumberSetting strength = number("Strength", 150, 50, 230, 10);
    public final BoolSetting pulse = bool("Pulse", true);

    public LowHealth() {
        super("LowHealth", "Красная виньетка при низком здоровье", Category.HUD);
    }

    public void render(DrawContext c, MinecraftClient mc) {
        if (mc.player == null || !mc.player.isAlive()) return;
        double hp = mc.player.getHealth();
        if (hp > threshold.get()) return;

        double k = 1.0 - hp / threshold.get();
        if (pulse.get()) k *= 0.65 + 0.35 * Math.sin(System.currentTimeMillis() / 220.0);
        int alpha = (int) Math.max(0, Math.min(255, strength.get() * k));
        if (alpha < 6) return;

        int w = c.getScaledWindowWidth();
        int h = c.getScaledWindowHeight();
        int edgeX = Math.max(16, w / 6);
        int edgeY = Math.max(16, h / 6);
        int solid = Theme.withAlpha(0xFF1010, alpha);
        int clear = Theme.withAlpha(0xFF1010, 0);

        Theme.hGradient(c, 0, 0, edgeX, h, solid, clear);
        Theme.hGradient(c, w - edgeX, 0, w, h, clear, solid);
        c.fillGradient(0, 0, w, edgeY, solid, clear);
        c.fillGradient(0, h - edgeY, w, h, clear, solid);
    }
}
