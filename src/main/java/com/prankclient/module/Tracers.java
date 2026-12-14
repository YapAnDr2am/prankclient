package com.prankclient.module;

/** Рисуется в gui/Overlay: линии от низа экрана (или центра) к существам. */
public class Tracers extends Module {
    public final BoolSetting players = bool("Players", true);
    public final BoolSetting mobs = bool("Mobs", false);
    public final BoolSetting fromCenter = bool("FromCenter", false);
    public final NumberSetting range = number("Range", 96, 16, 256, 8);

    public Tracers() {
        super("Tracers", "Линии к игрокам и мобам", Category.RENDER);
    }
}
