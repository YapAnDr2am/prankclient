package com.prankclient.module;

/** Рисуется в gui/Overlay: рамки вокруг существ через стены. */
public class ESP extends Module {
    public final BoolSetting players = bool("Players", true);
    public final BoolSetting mobs = bool("Mobs", true);
    public final BoolSetting animals = bool("Animals", false);
    public final BoolSetting allLiving = bool("AllLiving", false);
    public final BoolSetting health = bool("Health", true);
    public final BoolSetting fill = bool("Fill", true);
    public final BoolSetting counter = bool("Counter", true);
    public final NumberSetting range = number("Range", 96, 16, 256, 8);
    public final ModeSetting style = mode("Style", 0, "Box", "Corners");

    public ESP() {
        super("ESP", "Рамки вокруг игроков и мобов через стены", Category.RENDER);
    }
}
