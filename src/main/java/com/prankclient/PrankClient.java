package com.prankclient;

import com.prankclient.gui.ClickGuiScreen;
import com.prankclient.gui.Commands;
import com.prankclient.gui.Hud;
import com.prankclient.module.Module;
import com.prankclient.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.Locale;

public class PrankClient implements ClientModInitializer {
    public static final String MOD_ID = "prankclient";
    public static ModuleManager modules;

    /** Клавиша меню (меняется кнопкой в самом меню или в Управлении). */
    public static KeyBinding openGuiKey;
    public static int menuKeyCode = GLFW.GLFW_KEY_RIGHT_SHIFT;

    @Override
    public void onInitializeClient() {
        modules = new ModuleManager();

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));

        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.prankclient.gui", InputUtil.Type.KEYSYM, menuKeyCode, category));

        // Бинд на каждый модуль: Настройки - Управление - PrankClient (по умолчанию не назначены)
        for (Module m : modules.all) {
            m.keyBinding = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                    "key.prankclient.module." + m.name.toLowerCase(Locale.ROOT),
                    InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, category));
        }

        Config.load();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ClickGuiScreen());
            }
            for (Module m : modules.all) {
                while (m.keyBinding != null && m.keyBinding.wasPressed()) {
                    if (client.player != null) m.toggle();
                }
            }
            if (client.player != null) modules.tick(client);
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> Config.save());

        // при выходе с сервера камеру нужно вернуть игроку
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> modules.freeCam.setEnabled(false));

        HudElementRegistry.addLast(Identifier.of(MOD_ID, "hud"), (ctx, tickCounter) -> Hud.render(ctx, tickCounter));

        ChatHooks.register();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> Commands.register(dispatcher));
    }

    /** Назначить клавишу вызова меню. */
    public static void setMenuKey(int code, boolean writeOptions) {
        menuKeyCode = code;
        if (openGuiKey == null) return;
        openGuiKey.setBoundKey(InputUtil.Type.KEYSYM.createFromCode(code));
        KeyBinding.updateKeysByCode();
        if (writeOptions) {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.options != null) mc.options.write();
        }
    }

    private static String versionCache;

    /** Версия мода из fabric.mod.json. */
    public static String version() {
        if (versionCache == null) {
            versionCache = FabricLoader.getInstance().getModContainer(MOD_ID)
                    .map(c -> c.getMetadata().getVersion().getFriendlyString())
                    .orElse("1.1");
        }
        return versionCache;
    }

    /** Читаемое имя клавиши меню. */
    public static String menuKeyName() {
        return keyName(menuKeyCode);
    }

    /** Читаемое имя клавиши по коду GLFW. */
    public static String keyName(int code) {
        if (code < 0) return "нет";
        switch (code) {
            case GLFW.GLFW_KEY_RIGHT_SHIFT: return "Right Shift";
            case GLFW.GLFW_KEY_LEFT_SHIFT: return "Left Shift";
            case GLFW.GLFW_KEY_RIGHT_CONTROL: return "Right Ctrl";
            case GLFW.GLFW_KEY_LEFT_CONTROL: return "Left Ctrl";
            case GLFW.GLFW_KEY_RIGHT_ALT: return "Right Alt";
            case GLFW.GLFW_KEY_LEFT_ALT: return "Left Alt";
            case GLFW.GLFW_KEY_TAB: return "Tab";
            case GLFW.GLFW_KEY_GRAVE_ACCENT: return "`";
            case GLFW.GLFW_KEY_INSERT: return "Insert";
            case GLFW.GLFW_KEY_DELETE: return "Delete";
            case GLFW.GLFW_KEY_HOME: return "Home";
            case GLFW.GLFW_KEY_END: return "End";
            case GLFW.GLFW_KEY_SPACE: return "Space";
            default:
                if (code >= GLFW.GLFW_KEY_F1 && code <= GLFW.GLFW_KEY_F12) return "F" + (code - GLFW.GLFW_KEY_F1 + 1);
                try {
                    String n = GLFW.glfwGetKeyName(code, 0);
                    if (n != null) return n.toUpperCase(Locale.ROOT);
                } catch (Throwable ignored) {
                }
                return "Key " + code;
        }
    }
}
