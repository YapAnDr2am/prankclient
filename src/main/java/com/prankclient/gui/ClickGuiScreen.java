package com.prankclient.gui;

import com.prankclient.PrankClient;
import com.prankclient.module.BoolSetting;
import com.prankclient.module.Category;
import com.prankclient.module.Module;
import com.prankclient.module.NumberSetting;
import com.prankclient.util.Theme;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ClickGuiScreen extends Screen {
    private static final int W = 112;
    private static final int HEADER = 20;
    private static final int ROW = 18;
    private static final int SROW = 20; // ползунок
    private static final int BROW = 16; // переключатель

    private static final Map<Category, Panel> PANELS = new EnumMap<>(Category.class);

    private Panel dragging;
    private int dragOffX, dragOffY;
    private NumberSetting activeSlider;
    private int sliderX;
    private Module hovered;

    private static final class Panel {
        final Category cat;
        int x, y;
        boolean open = true;

        Panel(Category cat, int x, int y) {
            this.cat = cat;
            this.x = x;
            this.y = y;
        }
    }

    public ClickGuiScreen() {
        super(Text.literal("PrankClient"));
    }

    @Override
    protected void init() {
        if (PANELS.isEmpty()) {
            int cols = Math.max(1, (width - 14) / (W + 8));
            int i = 0;
            for (Category c : Category.values()) {
                int col = i % cols;
                int row = i / cols;
                PANELS.put(c, new Panel(c, 14 + col * (W + 8), 24 + row * 150));
                i++;
            }
        }
        for (Panel p : PANELS.values()) {
            p.x = clamp(p.x, 0, Math.max(0, width - W));
            p.y = clamp(p.y, 0, Math.max(0, height - HEADER));
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static int extra(Module m) {
        return m.expanded ? m.settings.size() * SROW + m.bools.size() * BROW : 0;
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        c.fillGradient(0, 0, width, height, 0xB0050510, 0xD0120A24);

        hovered = null;
        TextRenderer tr = textRenderer;
        int idx = 0;
        for (Category cat : Category.values()) {
            renderPanel(c, tr, PANELS.get(cat), mx, my, idx++);
        }

        if (hovered != null) {
            String t = hovered.description;
            int tw = tr.getWidth(t) + 14;
            int tx = (width - tw) / 2;
            int ty = height - 26;
            c.fill(tx, ty, tx + tw, ty + 16, 0xEE101018);
            Theme.hGradient(c, tx, ty + 14, tx + tw, ty + 16, Theme.accent(0), Theme.accent(1.6));
            c.drawTextWithShadow(tr, t, tx + 7, ty + 4, Theme.TEXT);
        }

        String hint = "ЛКМ - вкл/выкл   ПКМ или + - настройки   тяни заголовок, чтобы двигать";
        c.drawTextWithShadow(tr, hint, (width - tr.getWidth(hint)) / 2, height - 10, 0xFF6C6C80);
    }

    private void renderPanel(DrawContext c, TextRenderer tr, Panel p, int mx, int my, int idx) {
        List<Module> mods = PrankClient.modules.byCategory(p.cat);

        int total = HEADER;
        if (p.open) {
            for (Module m : mods) total += ROW + extra(m);
        }

        c.fill(p.x - 1, p.y - 1, p.x + W + 1, p.y + total + 2, 0x66000000);

        c.fill(p.x, p.y, p.x + W, p.y + HEADER, Theme.HEADER_BG);
        Theme.hGradient(c, p.x, p.y + HEADER - 2, p.x + W, p.y + HEADER,
                Theme.accent(idx * 0.8), Theme.accent(idx * 0.8 + 1.6));
        String title = p.cat.label;
        c.drawTextWithShadow(tr, title, p.x + (W - tr.getWidth(title)) / 2, p.y + 6, Theme.TEXT);
        c.drawTextWithShadow(tr, p.open ? "v" : ">", p.x + W - 12, p.y + 6, Theme.TEXT_DIM);

        if (!p.open) return;

        int ry = p.y + HEADER;
        for (Module m : mods) {
            boolean hov = inside(mx, my, p.x, ry, W, ROW);
            if (hov) hovered = m;

            m.anim += ((m.isEnabled() ? 1f : 0f) - m.anim) * 0.25f;
            int accent = Theme.accent(ry / 40.0);

            int bg = Theme.lerp(Theme.PANEL_BG, Theme.withAlpha(accent, 0xF0), 0.30 * m.anim);
            if (hov) bg = Theme.lerp(bg, 0xFFFFFFFF, 0.07);
            c.fill(p.x, ry, p.x + W, ry + ROW, bg);
            c.fill(p.x, ry, p.x + 2, ry + ROW, Theme.withAlpha(accent, (int) (255 * m.anim)));

            int tc = Theme.lerp(Theme.TEXT_DIM, Theme.TEXT, m.anim);
            c.drawTextWithShadow(tr, m.name, p.x + 8, ry + 5, tc);
            if (m.hasSettings()) {
                c.drawTextWithShadow(tr, m.expanded ? "-" : "+", p.x + W - 12, ry + 5, Theme.TEXT_DIM);
            }
            ry += ROW;

            if (m.expanded) {
                for (NumberSetting s : m.settings) {
                    c.fill(p.x, ry, p.x + W, ry + SROW, Theme.SETTING_BG);
                    c.drawTextWithShadow(tr, s.name, p.x + 8, ry + 3, Theme.TEXT_DIM);
                    String v = s.display();
                    c.drawTextWithShadow(tr, v, p.x + W - 8 - tr.getWidth(v), ry + 3, Theme.TEXT);

                    int tx = p.x + 8;
                    int tw = W - 16;
                    int ty = ry + 14;
                    c.fill(tx, ty, tx + tw, ty + 3, 0xFF2A2A36);
                    int fw = (int) (tw * s.ratio());
                    Theme.hGradient(c, tx, ty, tx + fw, ty + 3, Theme.accent(0), Theme.accent(1.6));
                    c.fill(tx + fw - 1, ty - 1, tx + fw + 2, ty + 4, 0xFFFFFFFF);
                    ry += SROW;
                }
                for (BoolSetting b : m.bools) {
                    b.anim += ((b.get() ? 1f : 0f) - b.anim) * 0.3f;
                    c.fill(p.x, ry, p.x + W, ry + BROW, Theme.SETTING_BG);
                    c.drawTextWithShadow(tr, b.name, p.x + 8, ry + 4, b.get() ? Theme.TEXT : Theme.TEXT_DIM);

                    int sx = p.x + W - 8 - 16;
                    int sy = ry + 4;
                    c.fill(sx, sy, sx + 16, sy + 8, Theme.lerp(0xFF2A2A36, Theme.accent(ry / 40.0), b.anim));
                    int kx = sx + 1 + (int) (8 * b.anim);
                    c.fill(kx, sy + 1, kx + 6, sy + 7, 0xFFFFFFFF);
                    ry += BROW;
                }
            }
        }
        c.fill(p.x, ry, p.x + W, ry + 1, Theme.withAlpha(Theme.accent(idx * 0.8), 0xAA));
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x();
        double my = click.y();
        int btn = click.button();

        for (Category cat : Category.values()) {
            Panel p = PANELS.get(cat);

            if (inside(mx, my, p.x, p.y, W, HEADER)) {
                if (btn == 0) {
                    dragging = p;
                    dragOffX = (int) mx - p.x;
                    dragOffY = (int) my - p.y;
                } else if (btn == 1) {
                    p.open = !p.open;
                }
                return true;
            }
            if (!p.open) continue;

            int ry = p.y + HEADER;
            for (Module m : PrankClient.modules.byCategory(cat)) {
                if (inside(mx, my, p.x, ry, W, ROW)) {
                    boolean onPlus = m.hasSettings() && mx >= p.x + W - 18;
                    if (btn == 0 && !onPlus) {
                        m.toggle();
                    } else if ((btn == 0 || btn == 1) && m.hasSettings()) {
                        m.expanded = !m.expanded;
                    }
                    return true;
                }
                ry += ROW;
                if (m.expanded) {
                    for (NumberSetting s : m.settings) {
                        if (btn == 0 && inside(mx, my, p.x, ry, W, SROW)) {
                            activeSlider = s;
                            sliderX = p.x + 8;
                            updateSlider(mx);
                            return true;
                        }
                        ry += SROW;
                    }
                    for (BoolSetting b : m.bools) {
                        if (btn == 0 && inside(mx, my, p.x, ry, W, BROW)) {
                            b.toggle();
                            return true;
                        }
                        ry += BROW;
                    }
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragging != null) {
            dragging.x = clamp((int) click.x() - dragOffX, 0, Math.max(0, width - W));
            dragging.y = clamp((int) click.y() - dragOffY, 0, Math.max(0, height - HEADER));
            return true;
        }
        if (activeSlider != null) {
            updateSlider(click.x());
            return true;
        }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = null;
        activeSlider = null;
        return super.mouseReleased(click);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    private void updateSlider(double mx) {
        double t = (mx - sliderX) / (double) (W - 16);
        t = Math.max(0, Math.min(1, t));
        activeSlider.set(activeSlider.min + t * (activeSlider.max - activeSlider.min));
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
