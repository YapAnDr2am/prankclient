package com.prankclient.mixin;

import net.minecraft.client.gui.screen.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Даёт доступ к методу ChatScreen, который реально отправляет текст на сервер
 * (тот же путь, что и Enter в чате: команды, обычный текст, история). Invoker работает
 * независимо от того, public метод или нет, поэтому не зависит от точной видимости в этой версии.
 */
@Mixin(ChatScreen.class)
public interface ChatScreenInvoker {
    @Invoker("sendMessage")
    void prankclient$sendMessage(String chatText, boolean addToHistory);
}
