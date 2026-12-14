package com.prankclient.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;

public final class ChunkReload {
    private ChunkReload() {}

    /**
     * Перерисовать чанки (как F3+A). Игра перестраивает мир при смене сглаженного
     * освещения, поэтому на мгновение переключаем его и возвращаем обратно.
     */
    public static void run(MinecraftClient mc) {
        if (mc.options == null || mc.world == null) return;
        try {
            SimpleOption<Boolean> ao = mc.options.getAo();
            boolean cur = ao.getValue();
            ao.setValue(!cur);
            ao.setValue(cur);
        } catch (Exception e) {
            System.err.println("[PrankClient] не удалось перерисовать чанки: " + e);
        }
    }
}
