package com.prankclient.module;

import java.util.Locale;

public class NumberSetting {
    public final String name;
    public final double min, max, step;
    private double value;

    public NumberSetting(String name, double def, double min, double max, double step) {
        this.name = name;
        this.min = min;
        this.max = max;
        this.step = step;
        this.value = def;
    }

    public double get() {
        return value;
    }

    public float getF() {
        return (float) value;
    }

    public void set(double v) {
        v = Math.round(v / step) * step;
        value = Math.max(min, Math.min(max, v));
    }

    public double ratio() {
        return (value - min) / (max - min);
    }

    public String display() {
        return step >= 1 ? String.valueOf((int) Math.round(value)) : String.format(Locale.ROOT, "%.2f", value);
    }
}
