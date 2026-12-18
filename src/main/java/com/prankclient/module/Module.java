package com.prankclient.module;

import com.prankclient.gui.Toasts;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    public final String name;
    public final String description;
    public final Category category;
    public final List<NumberSetting> settings = new ArrayList<>();
    public final List<BoolSetting> bools = new ArrayList<>();
    public final List<ModeSetting> modes = new ArrayList<>();

    // состояние для GUI
    public float anim = 0f;
    public boolean expanded = false;

    /** Клавиша-бинд (назначается в Настройки - Управление - PrankClient). */
    public KeyBinding keyBinding;

    /** Запоминать ли включённое состояние между запусками. */
    public boolean persistEnabled = true;

    /** Код клавиши-бинда (GLFW) или -1, если не назначена. */
    public int bindCode = -1;

    /** Не показывать в списке включённых модулей на экране (для самих HUD-элементов). */
    public boolean hideInList = false;

    private boolean enabled = false;

    protected Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public void setEnabled(boolean value) {
        if (enabled == value) return;
        enabled = value;
        Toasts.push(name, value);
        if (value) onEnable(); else onDisable();
    }

    protected NumberSetting number(String name, double def, double min, double max, double step) {
        NumberSetting s = new NumberSetting(name, def, min, max, step);
        settings.add(s);
        return s;
    }

    protected BoolSetting bool(String name, boolean def) {
        BoolSetting b = new BoolSetting(name, def);
        bools.add(b);
        return b;
    }

    /** В меню у каждого модуля есть раскрывающаяся часть (минимум строка с биндом). */
    public boolean hasSettings() {
        return true;
    }

    protected ModeSetting mode(String name, int def, String... options) {
        ModeSetting m = new ModeSetting(name, def, options);
        modes.add(m);
        return m;
    }

    /** Назначить клавишу-бинд (-1 - снять). */
    public void setBind(int code) {
        bindCode = code;
        if (keyBinding != null) {
            keyBinding.setBoundKey(code < 0 ? InputUtil.UNKNOWN_KEY : InputUtil.Type.KEYSYM.createFromCode(code));
            KeyBinding.updateKeysByCode();
        }
    }

    protected void onEnable() {}

    protected void onDisable() {}

    public void onTick(MinecraftClient mc) {}
}
