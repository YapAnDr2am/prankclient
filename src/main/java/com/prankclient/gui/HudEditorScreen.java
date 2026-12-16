package com.prankclient.gui;

import com.prankclient.Config;
import com.prankclient.util.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Редактор HUD: элементы перетаскиваются пальцем или мышью. Esc - готово. */
public class HudEditorScreen extends Screen {
    private static final String[] LABELS = {"Вотермарка", "Координаты", "Список модулей"};
    private int dragging = -1;
    private double accX, accY;

    public HudEditorScreen() {
        super(Text.literal("HUD"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        MinecraftClient.getInstance().setScreen(new ClickGuiScreen());
    }

    @Override
    public void removed() {
        Config.save();
    }

    private static boolean inside(double mx, double my, int[] b) {
        return mx >= b[0] && mx < b[0] + b[2] && my >= b[1] && my < b[1] + b[3];
    }

    private boolean onReset(double mx, double my) {
        return mx >= width / 2.0 - 40 && mx < width / 2.0 + 40 && my >= height - 28 && my < height - 10;
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x88000008);
        MinecraftClient mc = MinecraftClient.getInstance();
        TextRenderer tr = textRenderer;
        Hud.drawElements(c, mc, tr, true);

        for (int i = 0; i < 3; i++) {
            int[] b = HudLayout.bounds[i];
            int col = (i == dragging) ? 0xFFFFFFFF : Theme.accent(i * 0.9);
            int x1 = b[0] - 2, y1 = b[1] - 2, x2 = b[0] + b[2] + 2, y2 = b[1] + b[3] + 2;
            c.fill(x1, y1, x2, y1 + 1, col);
            c.fill(x1, y2 - 1, x2, y2, col);
            c.fill(x1, y1, x1 + 1, y2, col);
            c.fill(x2 - 1, y1, x2, y2, col);
            c.drawTextWithShadow(tr, LABELS[i], x1, Math.max(0, y1 - 10), col);
        }

        String hint = "Тяни элементы пальцем. Esc - вернуться в меню";
        c.drawTextWithShadow(tr, hint, (width - tr.getWidth(hint)) / 2, height / 2 - 4, Theme.TEXT_DIM);

        boolean hov = onReset(mx, my);
        Theme.roundRect(c, width / 2 - 40, height - 28, width / 2 + 40, height - 10, hov ? 0xEE2A2A36 : 0xEE141419);
        String reset = "Сброс";
        c.drawTextWithShadow(tr, reset, (width - tr.getWidth(reset)) / 2, height - 23, Theme.TEXT);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x();
        double my = click.y();
        if (click.button() == 0) {
            if (onReset(mx, my)) {
                HudLayout.reset();
                return true;
            }
            // последний элемент в списке рисуется сверху, поэтому проверяем с конца
            for (int i = 2; i >= 0; i--) {
                if (inside(mx, my, HudLayout.bounds[i])) {
                    dragging = i;
                    accX = 0;
                    accY = 0;
                    return true;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragging < 0) return super.mouseDragged(click, offsetX, offsetY);
        accX += offsetX;
        accY += offsetY;
        int dx = (int) accX;
        int dy = (int) accY;
        accX -= dx;
        accY -= dy;

        switch (dragging) {
            case 0 -> {
                HudLayout.wmX = clamp(HudLayout.wmX + dx, 0, Math.max(0, width - 20));
                HudLayout.wmY = clamp(HudLayout.wmY + dy, 0, Math.max(0, height - 20));
            }
            case 1 -> {
                HudLayout.infoX = clamp(HudLayout.infoX + dx, 0, Math.max(0, width - 20));
                HudLayout.infoY = clamp(HudLayout.infoY + dy, 0, Math.max(0, height - 12));
            }
            default -> {
                HudLayout.listRight = clamp(HudLayout.listRight - dx, 0, Math.max(0, width - 30));
                HudLayout.listY = clamp(HudLayout.listY + dy, 0, Math.max(0, height - 20));
            }
        }
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = -1;
        return super.mouseReleased(click);
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
