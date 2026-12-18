package com.prankclient.gui;

import com.prankclient.Config;
import com.prankclient.util.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Редактор HUD: элементы перетаскиваются пальцем или мышью. Esc - вернуться в меню. */
public class HudEditorScreen extends Screen {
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

        for (int i = 0; i < HudLayout.COUNT; i++) {
            int[] b = HudLayout.bounds[i];
            int col = (i == dragging) ? 0xFFFFFFFF : Theme.accent(i * 0.9);
            int x1 = b[0] - 2, y1 = b[1] - 2, x2 = b[0] + b[2] + 2, y2 = b[1] + b[3] + 2;
            c.fill(x1, y1, x2, y1 + 1, col);
            c.fill(x1, y2 - 1, x2, y2, col);
            c.fill(x1, y1, x1 + 1, y2, col);
            c.fill(x2 - 1, y1, x2, y2, col);
            c.drawTextWithShadow(tr, HudLayout.NAMES[i], x1, Math.max(0, y1 - 10), col);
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
            // последний элемент рисуется сверху, поэтому проверяем с конца
            for (int i = HudLayout.COUNT - 1; i >= 0; i--) {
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

        int i = dragging;
        int nx = HudLayout.X[i] + (HudLayout.RIGHT[i] ? -dx : dx);
        HudLayout.X[i] = Math.max(0, Math.min(Math.max(0, width - 12), nx));
        HudLayout.Y[i] = Math.max(0, Math.min(Math.max(0, height - 12), HudLayout.Y[i] + dy));
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = -1;
        return super.mouseReleased(click);
    }
}
