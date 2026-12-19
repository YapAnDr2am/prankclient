package com.prankclient.util;

import com.prankclient.mixin.ChatScreenInvoker;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;

/** Отправка текста в чат из кода - тем же путём, что Enter в чате (без открытия экрана). */
public final class ChatUtil {
    private ChatUtil() {}

    public static void send(MinecraftClient mc, String text) {
        if (mc.player == null || text == null || text.isBlank()) return;
        try {
            ChatScreen cs = new ChatScreen("");
            cs.init(mc, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight());
            ((ChatScreenInvoker) (Object) cs).prankclient$sendMessage(text, true);
        } catch (Throwable e) {
            System.err.println("[PrankClient] не удалось отправить сообщение в чат: " + e);
        }
    }
}
