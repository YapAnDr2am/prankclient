package com.prankclient.module;

/** HUD: активные эффекты с таймерами. Рисуется в gui/HudElements. */
public class EffectsHud extends Module {
    public EffectsHud() {
        super("EffectsHUD", "Активные эффекты и сколько они ещё действуют", Category.HUD);
        hideInList = true;
    }
}
