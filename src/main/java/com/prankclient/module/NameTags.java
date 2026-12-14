package com.prankclient.module;

/** Рисуется в gui/Overlay: имя, здоровье и дистанция над существом. */
public class NameTags extends Module {
    public final BoolSetting players = bool("Players", true);
    public final BoolSetting mobs = bool("Mobs", false);
    public final BoolSetting animals = bool("Animals", false);
    public final BoolSetting distance = bool("Distance", true);
    public final NumberSetting range = number("Range", 96, 16, 256, 8);

    public NameTags() {
        super("NameTags", "Имя, здоровье и дистанция над головой", Category.RENDER);
    }
}
