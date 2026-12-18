package com.prankclient;

import com.prankclient.module.ChatFilter;
import com.prankclient.module.ChatTime;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;

/** Перехват сообщений чата: фильтр рекламы и метки времени. */
public final class ChatHooks {
    private ChatHooks() {}

    public static void register() {
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
            if (overlay || PrankClient.modules == null) return true;
            ChatFilter f = PrankClient.modules.chatFilter;
            return !(f.isEnabled() && f.blocks(message.getString()));
        });
        ClientReceiveMessageEvents.MODIFY_GAME.register((message, overlay) -> {
            if (overlay || PrankClient.modules == null) return message;
            ChatTime t = PrankClient.modules.chatTime;
            return t.isEnabled() ? t.decorate(message) : message;
        });
    }
}
