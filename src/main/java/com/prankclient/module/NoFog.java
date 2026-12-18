package com.prankclient.module;

/** Логика в мixin/FogRendererMixin: дальность тумана подменяется на большое значение. */
public class NoFog extends Module {
    public final NumberSetting distance = number("Distance", 2000, 300, 5000, 100);

    public NoFog() {
        super("NoFog", "Дальняя видимость без тумана (экспериментально)", Category.WORLD);
    }
}
