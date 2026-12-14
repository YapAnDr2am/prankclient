package com.prankclient.module;

public class BoolSetting {
    public final String name;
    public float anim;
    private boolean value;

    public BoolSetting(String name, boolean def) {
        this.name = name;
        this.value = def;
        this.anim = def ? 1f : 0f;
    }

    public boolean get() {
        return value;
    }

    public void set(boolean v) {
        value = v;
    }

    public void toggle() {
        value = !value;
    }
}
