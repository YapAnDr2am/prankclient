package com.prankclient.module;

/** Логика в WorldMixin: дождь и гроза не отображаются. */
public class NoWeather extends Module {
    public NoWeather() {
        super("NoWeather", "Убирает дождь и грозу (экспериментально)", Category.WORLD);
    }
}
