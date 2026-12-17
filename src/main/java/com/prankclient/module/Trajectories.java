package com.prankclient.module;

/** Рисуется в gui/Overlay: траектория лука, арбалета, трезубца, жемчуга эндера, снежка и зелий. */
public class Trajectories extends Module {
    public final NumberSetting steps = number("Steps", 100, 30, 200, 10);
    public final BoolSetting landing = bool("Landing", true);

    public Trajectories() {
        super("Trajectories", "Показывает, куда полетит снаряд из руки", Category.RENDER);
    }
}
