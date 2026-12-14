package com.prankclient.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.SimpleOption;

public final class ChunkReload {
    private ChunkReload() {}

    /**
     * Перерисовать чанки (как F3+A). Игра делает это при смене графики, поэтому
     * на мгновение переключаем режим графики и возвращаем обратно.
     */
    public static void run(MinecraftClient mc) {
        if (mc.options == null || mc.world == null) return;
        try {
            SimpleOption<GraphicsMode> opt = mc.options.getGraphicsMode();
            GraphicsMode cur = opt.getValue();
            for (GraphicsMode m : GraphicsMode.values()) {
                if (m != cur) {
                    opt.setValue(m);
                    break;
                }
            }
            opt.setValue(cur);
        } catch (Exception e) {
            System.err.println("[PrankClient] не удалось перерисовать чанки: " + e);
        }
    }
}
