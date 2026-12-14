package com.prankclient.module;

import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    public final String name;
    public final String description;
    public final Category category;
    public final List<NumberSetting> settings = new ArrayList<>();
    public final List<BoolSetting> bools = new ArrayList<>();

    // состояние для GUI
    public float anim = 0f;
    public boolean expanded = false;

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

    public boolean hasSettings() {
        return !settings.isEmpty() || !bools.isEmpty();
    }

    protected void onEnable() {}

    protected void onDisable() {}

    public void onTick(MinecraftClient mc) {}
}
