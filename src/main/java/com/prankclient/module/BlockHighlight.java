package com.prankclient.module;

/** Рисуется в gui/Overlay: цветная рамка вокруг блока под прицелом. */
public class BlockHighlight extends Module {
    public final NumberSetting thickness = number("Thickness", 2, 1, 4, 1);
    public final BoolSetting fill = bool("Fill", true);

    public BlockHighlight() {
        super("BlockHighlight", "Яркая рамка вокруг блока под прицелом", Category.RENDER);
    }
}
