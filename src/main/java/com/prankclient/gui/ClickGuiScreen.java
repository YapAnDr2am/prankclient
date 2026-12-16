package com.prankclient.gui;

import com.prankclient.Config;
import com.prankclient.PrankClient;
import com.prankclient.module.BoolSetting;
import com.prankclient.module.Category;
import com.prankclient.module.ModeSetting;
import com.prankclient.module.Module;
import com.prankclient.module.NumberSetting;
import com.prankclient.util.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ClickGuiScreen extends Screen {
    // размеры по режимам меню: 0 мелкий, 1 обычный, 2 крупный
    private static final int[] W_ = {104, 112, 132};
    private static final int[] HEADER_ = {18, 20, 24};
    private static final int[] ROW_ = {16, 18, 22};
    private static final int[] SROW_ = {18, 20, 26};
    private static final int[] BROW_ = {14, 16, 20};

    private static int pw() { return W_[Theme.menuSize]; }
    private static int hdr() { return HEADER_[Theme.menuSize]; }
    private static int row() { return ROW_[Theme.menuSize]; }
    private static int srow() { return SROW_[Theme.menuSize]; }
    private static int brow() { return BROW_[Theme.menuSize]; }

    private static final int TOP = 46;
    private static final int SEARCH_W = 120;

    private static final Map<Category, Panel> PANELS = new EnumMap<>(Category.class);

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

    private static final class Btn {
        final int x, y, w, h;
        final String label;
        final Runnable action;

        Btn(int x, int y, int w, int h, String label, Runnable action) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.label = label;
            this.action = action;
        }
    }

    private final List<Btn> buttons = new ArrayList<>();
    private TextFieldWidget searchField;
    private String query = "";

    private Panel dragging;
    private int dragOffX, dragOffY;
    private double dragDist;
    private boolean dragMoved;
    private NumberSetting activeSlider;
    private int sliderX;
    private Module hovered;
    private boolean listeningMenuKey;
    private Module listeningBind;
    private double scroll;
    private boolean scrolling;
    private final long openTime = System.currentTimeMillis();

    public ClickGuiScreen() {
        super(Text.literal("PrankClient"));
    }

    @Override
    protected void init() {
        searchField = new TextFieldWidget(textRenderer, 8, 6, SEARCH_W, 16, Text.literal("Поиск"));
        searchField.setMaxLength(24);
        searchField.setText(query);
        searchField.setChangedListener(s -> {
            query = s.trim().toLowerCase(Locale.ROOT);
            scroll = 0;
        });
        addDrawableChild(searchField);

        if (PANELS.isEmpty()) relayout();
        for (Panel p : PANELS.values()) {
            p.x = clamp(p.x, 0, Math.max(0, width - pw()));
            p.y = clamp(p.y, 0, Math.max(0, height - hdr()));
        }
    }

    /** Расставить панели сеткой (при первом открытии и смене размера меню). */
    private void relayout() {
        int w = pw();
        int cols = Math.max(1, (width - 14) / (w + 8));
        int i = 0;
        for (Category c : Category.values()) {
            Panel p = PANELS.computeIfAbsent(c, k -> new Panel(k, 0, 0));
            p.x = 14 + (i % cols) * (w + 8);
            p.y = TOP + (i / cols) * 170;
            i++;
        }
        scroll = 0;
    }

    private double openAnim() {
        double t = Math.min(1.0, (System.currentTimeMillis() - openTime) / 250.0);
        return 1 - Math.pow(1 - t, 3);
    }

    private int yOff() {
        return (int) ((1 - openAnim()) * -18);
    }

    private int sy() {
        return (int) scroll;
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    // ---------- данные ----------

    private List<Module> mods(Category cat) {
        List<Module> all = PrankClient.modules.byCategory(cat);
        if (query.isEmpty()) return all;
        List<Module> out = new ArrayList<>();
        for (Module m : all) {
            if (m.name.toLowerCase(Locale.ROOT).contains(query)) out.add(m);
        }
        return out;
    }

    private static int extra(Module m) {
        if (!m.expanded) return 0;
        return m.settings.size() * srow() + (m.modes.size() + m.bools.size() + 1) * brow();
    }

    private int panelHeight(Panel p) {
        int total = hdr();
        if (p.open) {
            for (Module m : mods(p.cat)) total += row() + extra(m);
        }
        return total;
    }

    private int maxScroll() {
        int bottom = 0;
        for (Panel p : PANELS.values()) {
            if (!query.isEmpty() && mods(p.cat).isEmpty()) continue;
            bottom = Math.max(bottom, p.y + panelHeight(p));
        }
        return Math.max(0, bottom - height + 40);
    }

    // ---------- кнопки сверху ----------

    private void layoutButtons() {
        buttons.clear();
        TextRenderer tr = textRenderer;
        String[] labels = {
                listeningMenuKey ? "Нажми клавишу..." : "Клавиша: " + PrankClient.menuKeyName(),
                "Тема: " + Theme.PRESET_NAMES[Theme.preset],
                "Размер: " + Theme.SIZE_NAMES[Theme.menuSize],
                "Редактор HUD"
        };
        Runnable[] actions = {
                () -> {
                    listeningMenuKey = !listeningMenuKey;
                    listeningBind = null;
                },
                () -> {
                    Theme.nextPreset();
                    Config.save();
                },
                () -> {
                    Theme.menuSize = (Theme.menuSize + 1) % 3;
                    relayout();
                    Config.save();
                },
                () -> MinecraftClient.getInstance().setScreen(new HudEditorScreen())
        };

        int minX = 8 + SEARCH_W + 6;
        int x = width - 6;
        int y = 4;
        for (int i = 0; i < labels.length; i++) {
            int bw = tr.getWidth(labels[i]) + 12;
            if (x - bw < minX) {
                x = width - 6;
                y += 20;
            }
            x -= bw;
            buttons.add(new Btn(x, y, bw, 16, labels[i], actions[i]));
            x -= 4;
        }
    }

    // ---------- отрисовка ----------

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        scroll = Math.max(-maxScroll(), Math.min(0, scroll));
        double a = openAnim();
        c.fillGradient(0, 0, width, height, Theme.scaleAlpha(0xB0050510, a), Theme.scaleAlpha(0xD0120A24, a));

        hovered = null;
        TextRenderer tr = textRenderer;
        int idx = 0;
        for (Category cat : Category.values()) {
            List<Module> mods = mods(cat);
            if (query.isEmpty() || !mods.isEmpty()) {
                renderPanel(c, tr, PANELS.get(cat), mods, mx, my, idx);
            }
            idx++;
        }

        // поиск
        searchField.render(c, mx, my, delta);
        if (searchField.getText().isEmpty() && !searchField.isFocused()) {
            c.drawTextWithShadow(tr, "Поиск модулей...", 12, 10, 0xFF6C6C80);
        }

        // кнопки
        layoutButtons();
        for (int i = 0; i < buttons.size(); i++) {
            Btn b = buttons.get(i);
            boolean bh = inside(mx, my, b.x, b.y, b.w, b.h);
            boolean listening = (i == 0 && listeningMenuKey);
            Theme.roundRect(c, b.x, b.y, b.x + b.w, b.y + b.h,
                    listening ? 0xEE2A1F4A : (bh ? 0xEE22222E : 0xEE141419));
            c.drawTextWithShadow(tr, b.label, b.x + (b.w - tr.getWidth(b.label)) / 2, b.y + 4,
                    listening ? Theme.accent(0) : Theme.TEXT);
        }

        if (hovered != null) {
            String t = hovered.description;
            int tw = tr.getWidth(t) + 14;
            int tx = (width - tw) / 2;
            int ty = height - 26;
            Theme.roundRect(c, tx, ty, tx + tw, ty + 16, 0xEE101018);
            Theme.hGradient(c, tx, ty + 14, tx + tw, ty + 16, Theme.accent(0), Theme.accent(1.6));
            c.drawTextWithShadow(tr, t, tx + 7, ty + 4, Theme.TEXT);
        }

        String hint = "Тап по заголовку - свернуть   Тяни пустое место - прокрутка   ПКМ - назад";
        c.drawTextWithShadow(tr, hint, (width - tr.getWidth(hint)) / 2, height - 10, 0xFF6C6C80);
    }

    private void renderPanel(DrawContext c, TextRenderer tr, Panel p, List<Module> mods, int mx, int my, int idx) {
        int W = pw(), HEADER = hdr(), ROW = row(), SROW = srow(), BROW = brow();
        int py = p.y + yOff() + sy();

        int total = HEADER;
        if (p.open) {
            for (Module m : mods) total += ROW + extra(m);
        }

        c.fill(p.x - 1, py - 1, p.x + W + 1, py + total + 2, 0x66000000);

        c.fill(p.x, py, p.x + W, py + HEADER, Theme.HEADER_BG);
        Theme.hGradient(c, p.x, py + HEADER - 2, p.x + W, py + HEADER,
                Theme.accent(idx * 0.8), Theme.accent(idx * 0.8 + 1.6));
        String title = p.cat.label;
        c.drawTextWithShadow(tr, title, p.x + (W - tr.getWidth(title)) / 2, py + (HEADER - 9) / 2 - 1, Theme.TEXT);
        c.drawTextWithShadow(tr, p.open ? "v" : ">", p.x + W - 12, py + (HEADER - 9) / 2 - 1, Theme.TEXT_DIM);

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
            int ty = ry + (ROW - 9) / 2;
            c.drawTextWithShadow(tr, m.name, p.x + 8, ty, tc);
            c.drawTextWithShadow(tr, m.expanded ? "-" : "+", p.x + W - 12, ty, Theme.TEXT_DIM);
            ry += ROW;

            if (!m.expanded) continue;

            for (NumberSetting s : m.settings) {
                c.fill(p.x, ry, p.x + W, ry + SROW, Theme.SETTING_BG);
                c.drawTextWithShadow(tr, s.name, p.x + 8, ry + 3, Theme.TEXT_DIM);
                String v = s.display();
                c.drawTextWithShadow(tr, v, p.x + W - 8 - tr.getWidth(v), ry + 3, Theme.TEXT);

                int tx = p.x + 8;
                int tw = W - 16;
                int ly = ry + SROW - 6;
                c.fill(tx, ly, tx + tw, ly + 3, 0xFF2A2A36);
                int fw = (int) (tw * s.ratio());
                Theme.hGradient(c, tx, ly, tx + fw, ly + 3, Theme.accent(0), Theme.accent(1.6));
                c.fill(tx + fw - 1, ly - 1, tx + fw + 2, ly + 4, 0xFFFFFFFF);
                ry += SROW;
            }
            for (ModeSetting ms : m.modes) {
                c.fill(p.x, ry, p.x + W, ry + BROW, Theme.SETTING_BG);
                int ty2 = ry + (BROW - 9) / 2;
                c.drawTextWithShadow(tr, ms.name, p.x + 8, ty2, Theme.TEXT_DIM);
                String v = ms.get();
                c.drawTextWithShadow(tr, v, p.x + W - 8 - tr.getWidth(v), ty2, Theme.accent(ry / 40.0));
                ry += BROW;
            }
            for (BoolSetting b : m.bools) {
                b.anim += ((b.get() ? 1f : 0f) - b.anim) * 0.3f;
                c.fill(p.x, ry, p.x + W, ry + BROW, Theme.SETTING_BG);
                c.drawTextWithShadow(tr, b.name, p.x + 8, ry + (BROW - 9) / 2, b.get() ? Theme.TEXT : Theme.TEXT_DIM);

                int sx = p.x + W - 8 - 16;
                int sy = ry + (BROW - 8) / 2;
                c.fill(sx, sy, sx + 16, sy + 8, Theme.lerp(0xFF2A2A36, Theme.accent(ry / 40.0), b.anim));
                int kx = sx + 1 + (int) (8 * b.anim);
                c.fill(kx, sy + 1, kx + 6, sy + 7, 0xFFFFFFFF);
                ry += BROW;
            }
            // строка бинда
            c.fill(p.x, ry, p.x + W, ry + BROW, Theme.SETTING_BG);
            int ty3 = ry + (BROW - 9) / 2;
            c.drawTextWithShadow(tr, "Bind", p.x + 8, ty3, Theme.TEXT_DIM);
            boolean listening = (listeningBind == m);
            String bv = listening ? "жми клавишу" : PrankClient.keyName(m.bindCode);
            c.drawTextWithShadow(tr, bv, p.x + W - 8 - tr.getWidth(bv), ty3,
                    listening ? Theme.accent(0) : (m.bindCode < 0 ? Theme.TEXT_DIM : Theme.TEXT));
            ry += BROW;
        }
        c.fill(p.x, ry, p.x + W, ry + 1, Theme.withAlpha(Theme.accent(idx * 0.8), 0xAA));
    }

    // ---------- ввод ----------

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x();
        double my = click.y();
        int btn = click.button();

        if (btn == 0) {
            for (Btn b : buttons) {
                if (inside(mx, my, b.x, b.y, b.w, b.h)) {
                    b.action.run();
                    return true;
                }
            }
        }

        if (inside(mx, my, 8, 6, SEARCH_W, 16)) {
            listeningMenuKey = false;
            listeningBind = null;
            return super.mouseClicked(click, doubled);
        }
        setFocused(null);
        searchField.setFocused(false);
        listeningMenuKey = false;
        listeningBind = null;

        int W = pw(), HEADER = hdr(), ROW = row(), SROW = srow(), BROW = brow();

        for (Category cat : Category.values()) {
            Panel p = PANELS.get(cat);
            List<Module> mods = mods(cat);
            if (!query.isEmpty() && mods.isEmpty()) continue;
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
            for (Module m : mods) {
                if (inside(mx, my, p.x, ry, W, ROW)) {
                    boolean onPlus = mx >= p.x + W - 18;
                    if (btn == 0 && !onPlus) {
                        m.toggle();
                    } else if (btn == 0 || btn == 1) {
                        m.expanded = !m.expanded;
                    }
                    return true;
                }
                ry += ROW;
                if (!m.expanded) continue;

                for (NumberSetting s : m.settings) {
                    if (btn == 0 && inside(mx, my, p.x, ry, W, SROW)) {
                        activeSlider = s;
                        sliderX = p.x + 8;
                        updateSlider(mx);
                        return true;
                    }
                    ry += SROW;
                }
                for (ModeSetting ms : m.modes) {
                    if (inside(mx, my, p.x, ry, W, BROW)) {
                        if (btn == 0) ms.cycle(1);
                        else if (btn == 1) ms.cycle(-1);
                        return true;
                    }
                    ry += BROW;
                }
                for (BoolSetting b : m.bools) {
                    if (btn == 0 && inside(mx, my, p.x, ry, W, BROW)) {
                        b.toggle();
                        return true;
                    }
                    ry += BROW;
                }
                if (inside(mx, my, p.x, ry, W, BROW)) {
                    if (btn == 0) {
                        listeningBind = m;
                    } else if (btn == 1) {
                        m.setBind(-1);
                        Config.save();
                    }
                    return true;
                }
                ry += BROW;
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
                dragging.x = clamp((int) click.x() - dragOffX, 0, Math.max(0, width - pw()));
                dragging.y = clamp((int) click.y() - dragOffY - sy(), 0, Math.max(0, height - hdr()));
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
        if (listeningBind != null) {
            Module m = listeningBind;
            listeningBind = null;
            if (key == GLFW.GLFW_KEY_ESCAPE) return true;
            if (key == GLFW.GLFW_KEY_DELETE || key == GLFW.GLFW_KEY_BACKSPACE) m.setBind(-1);
            else m.setBind(key);
            Config.save();
            return true;
        }
        if (searchField != null && searchField.isFocused()) {
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                setFocused(null);
                searchField.setFocused(false);
                return true;
            }
            return super.keyPressed(input);
        }
        if (key == PrankClient.menuKeyCode) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    private void updateSlider(double mx) {
        double t = (mx - sliderX) / (double) (pw() - 16);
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
