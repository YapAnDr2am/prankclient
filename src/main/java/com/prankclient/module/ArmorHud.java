package com.prankclient.module;

/** HUD: броня и предметы в руках с прочностью. Рисуется в gui/HudElements. */
public class ArmorHud extends Module {
    public ArmorHud() {
        super("ArmorHUD", "Броня и предметы в руках с прочностью", Category.HUD);
        hideInList = true;
    }
}
