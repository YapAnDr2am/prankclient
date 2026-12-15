package com.prankclient.gui;

import com.prankclient.Config;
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
    private double dragDist;
    private boolean dragMoved;
    private NumberSetting activeSlider;
    private int sliderX;
    private Module hovered;
    private boolean listeningMenuKey;
    private double scroll;
    private boolean scrolling;
    private final long openTime = System.currentTimeMillis();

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
                PANELS.put(c, new Panel(c, 14 + col * (W + 8), 28 + row * 150));
                i++;
            }
        }
        for (Panel p : PANELS.values()) {
            p.x = clamp(p.x, 0, Math.max(0, width - W));
            p.y = clamp(p.y, 0, Math.max(0, height - HEADER));
        }
    }

    private double openAnim() {
        double t = Math.min(1.0, (System.currentTimeMillis() - openTime) / 250.0);
        return 1 - Math.pow(1 - t, 3);
    }

    private int sy() {
        return (int) scroll;
    }

    private int panelHeight(Panel p) {
        int total = HEADER;
        if (p.open) {
            for (Module m : PrankClient.modules.byCategory(p.cat)) total += ROW + extra(m);
        }
        return total;
    }

    private int maxScroll() {
        int bottom = 0;
        for (Panel p : PANELS.values()) bottom = Math.max(bottom, p.y + panelHeight(p));
        return Math.max(0, bottom - height + 40);
    }

    private int yOff() {
        return (int) ((1 - openAnim()) * -18);
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static int extra(Module m) {
        return m.expanded ? m.settings.size() * SROW + m.bools.size() * BROW : 0;
    }

    // кнопка выбора клавиши меню (справа сверху)
    private int btnX() {
        return width - 150;
    }

    private static final int BTN_Y = 5;
    private static final int BTN_W = 142;
    private static final int BTN_H = 16;

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        scroll = Math.max(-maxScroll(), Math.min(0, scroll));
        double a = openAnim();
        c.fillGradient(0, 0, width, height, Theme.scaleAlpha(0xB0050510, a), Theme.scaleAlpha(0xD0120A24, a));

        hovered = null;
        TextRenderer tr = textRenderer;
        int idx = 0;
        for (Category cat : Category.values()) {
            renderPanel(c, tr, PANELS.get(cat), mx, my, idx++);
        }

        // кнопка "Menu key"
        boolean bh = inside(mx, my, btnX(), BTN_Y, BTN_W, BTN_H);
        Theme.roundRect(c, btnX(), BTN_Y, btnX() + BTN_W, BTN_Y + BTN_H,
                listeningMenuKey ? 0xEE2A1F4A : (bh ? 0xEE22222E : 0xEE141419));
        String label = listeningMenuKey ? "Нажми клавишу..." : "Клавиша меню: " + PrankClient.menuKeyName();
        c.drawTextWithShadow(tr, label, btnX() + (BTN_W - tr.getWidth(label)) / 2, BTN_Y + 4,
                listeningMenuKey ? Theme.accent(0) : Theme.TEXT);

        if (hovered != null) {
            String t = hovered.description;
            int tw = tr.getWidth(t) + 14;
            int tx = (width - tw) / 2;
            int ty = height - 26;
            Theme.roundRect(c, tx, ty, tx + tw, ty + 16, 0xEE101018);
            Theme.hGradient(c, tx, ty + 14, tx + tw, ty + 16, Theme.accent(0), Theme.accent(1.6));
            c.drawTextWithShadow(tr, t, tx + 7, ty + 4, Theme.TEXT);
        }

        String hint = "Тап по заголовку - свернуть   Тяни пустое место - прокрутка   ПКМ или + - настройки";
        c.drawTextWithShadow(tr, hint, (width - tr.getWidth(hint)) / 2, height - 10, 0xFF6C6C80);
    }

    private void renderPanel(DrawContext c, TextRenderer tr, Panel p, int mx, int my, int idx) {
        int py = p.y + yOff() + sy();
        List<Module> mods = PrankClient.modules.byCategory(p.cat);

        int total = HEADER;
        if (p.open) {
            for (Module m : mods) total += ROW + extra(m);
        }

        c.fill(p.x - 1, py - 1, p.x + W + 1, py + total + 2, 0x66000000);

        c.fill(p.x, py, p.x + W, py + HEADER, Theme.HEADER_BG);
        Theme.hGradient(c, p.x, py + HEADER - 2, p.x + W, py + HEADER,
                Theme.accent(idx * 0.8), Theme.accent(idx * 0.8 + 1.6));
        String title = p.cat.label;
        c.drawTextWithShadow(tr, title, p.x + (W - tr.getWidth(title)) / 2, py + 6, Theme.TEXT);
        c.drawTextWithShadow(tr, p.open ? "v" : ">", p.x + W - 12, py + 6, Theme.TEXT_DIM);

        if (!p.open) return;

        int ry = py + HEADER;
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

        // кнопка выбора клавиши меню
        if (btn == 0 && inside(mx, my, btnX(), BTN_Y, BTN_W, BTN_H)) {
            listeningMenuKey = !listeningMenuKey;
            return true;
        }
        listeningMenuKey = false;

        for (Category cat : Category.values()) {
            Panel p = PANELS.get(cat);
            int py = p.y + yOff() + sy();

            if (inside(mx, my, p.x, py, W, HEADER)) {
                if (btn == 0) {
                    dragging = p;
                    dragOffX = (int) mx - p.x;
                    dragOffY = (int) my - py;
                    dragDist = 0;
                    dragMoved = false;
                } else if (btn == 1) {
                    p.open = !p.open;
                }
                return true;
            }
            if (!p.open) continue;

            int ry = py + HEADER;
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
        if (btn == 0) {
            scrolling = true;
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (scrolling) {
            scroll = Math.max(-maxScroll(), Math.min(0, scroll + offsetY));
            return true;
        }
        if (dragging != null) {
            dragDist += Math.abs(offsetX) + Math.abs(offsetY);
            if (dragDist > 6) dragMoved = true; // маленькое дрожание пальца - это ещё тап
            if (dragMoved) {
                dragging.x = clamp((int) click.x() - dragOffX, 0, Math.max(0, width - W));
                dragging.y = clamp((int) click.y() - dragOffY - sy(), 0, Math.max(0, height - HEADER));
            }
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
        // короткий тап по заголовку сворачивает/разворачивает панель
        if (dragging != null && !dragMoved) dragging.open = !dragging.open;
        dragging = null;
        activeSlider = null;
        scrolling = false;
        return super.mouseReleased(click);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.key();
        if (listeningMenuKey) {
            listeningMenuKey = false;
            if (key != GLFW.GLFW_KEY_ESCAPE) PrankClient.setMenuKey(key, true);
            return true;
        }
        if (key == PrankClient.menuKeyCode) {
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
