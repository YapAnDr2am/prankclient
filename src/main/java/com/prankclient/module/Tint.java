package com.prankclient.module;

import com.prankclient.util.Theme;
import net.minecraft.client.gui.DrawContext;

/** Цветовая подсветка всего экрана (атмосфера): ночь, закат, лес и другие. */
public class Tint extends Module {
    private static final int[] COLORS = {0x1030A0, 0xFF9A3C, 0x4FA8FF, 0xFF5E7E, 0x2FBF5A, 0xB06BFF, 0x8B5A2B};

    public final ModeSetting mode = mode("Mode", 0, "Night", "Warm", "Cold", "Sunset", "Forest", "Dream", "Sepia");
    public final NumberSetting strength = number("Strength", 25, 5, 70, 5);

    public Tint() {
        super("Tint", "Цветная подсветка экрана: ночь, закат, лес и другие", Category.VISUAL);
    }

    public void render(DrawContext c) {
        int col = Theme.withAlpha(COLORS[mode.index()], (int) strength.get());
        c.fill(0, 0, c.getScaledWindowWidth(), c.getScaledWindowHeight(), col);
    }
}
