package com.prankclient.module;

/** Настройка-список: нажатие в меню переключает варианты по кругу. */
public class ModeSetting {
    public final String name;
    public final String[] modes;
    private int index;

    public ModeSetting(String name, int def, String... modes) {
        this.name = name;
        this.modes = modes;
        this.index = Math.max(0, Math.min(modes.length - 1, def));
    }

    public int index() {
        return index;
    }

    public String get() {
        return modes[index];
    }

    public void set(int i) {
        int n = modes.length;
        index = ((i % n) + n) % n;
    }

    public void cycle(int dir) {
        set(index + dir);
    }
}
