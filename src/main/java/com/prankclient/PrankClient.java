package com.prankclient;

import com.prankclient.gui.ClickGuiScreen;
import com.prankclient.gui.Commands;
import com.prankclient.gui.Hud;
import com.prankclient.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class PrankClient implements ClientModInitializer {
    public static final String MOD_ID = "prankclient";
    public static ModuleManager modules;

    private static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        modules = new ModuleManager();

        // Клавиша меню (в Zalith можно назначить на экранную кнопку). Запасной вариант: команда /pc
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.prankclient.gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.create(Identifier.of(MOD_ID, "main"))
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ClickGuiScreen());
            }
            if (client.player != null) modules.tick(client);
        });

        HudElementRegistry.addLast(Identifier.of(MOD_ID, "hud"), (ctx, tickCounter) -> Hud.render(ctx));

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> Commands.register(dispatcher));
    }
}
