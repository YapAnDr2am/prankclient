package com.prankclient.module;

/** Рисуется в gui/Overlay: рамки и названия выпавших предметов. */
public class ItemESP extends Module {
    public final NumberSetting range = number("Range", 48, 8, 128, 8);
    public final BoolSetting names = bool("Names", true);
    public final BoolSetting fill = bool("Fill", false);

    public ItemESP() {
        super("ItemESP", "Подсвечивает выпавшие предметы", Category.RENDER);
    }
}
