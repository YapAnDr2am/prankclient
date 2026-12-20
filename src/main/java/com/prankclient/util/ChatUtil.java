package com.prankclient.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;

/** Отправка текста в чат: обычный текст как сообщение, текст с "/" как команда. */
public final class ChatUtil {
    private ChatUtil() {}

    public static void send(MinecraftClient mc, String text) {
        if (mc.player == null || text == null || text.isBlank()) return;
        ClientPlayNetworkHandler net = mc.getNetworkHandler();
        if (net == null) return;
        try {
            if (text.startsWith("/")) {
                net.sendChatCommand(text.substring(1));
            } else {
                net.sendChatMessage(text);
            }
        } catch (Throwable e) {
            System.err.println("[PrankClient] не удалось отправить сообщение в чат: " + e);
        }
    }
}
