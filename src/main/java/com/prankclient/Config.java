package com.prankclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.prankclient.gui.Toasts;
import com.prankclient.module.BoolSetting;
import com.prankclient.module.Module;
import com.prankclient.module.NumberSetting;
import com.prankclient.module.Targets;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

/** Сохраняет настройки модулей в config/prankclient.json */
public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private Config() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("prankclient.json");
    }

    public static void save() {
        if (PrankClient.modules == null) return;
        try {
            JsonObject root = new JsonObject();
            root.addProperty("_menuKey", PrankClient.menuKeyCode);
            for (Module m : PrankClient.modules.all) {
                JsonObject o = new JsonObject();
                if (m.persistEnabled) o.addProperty("enabled", m.isEnabled());
                for (NumberSetting s : m.settings) o.addProperty(s.name, s.get());
                for (BoolSetting b : m.bools) o.addProperty(b.name, b.get());
                root.add(m.name, o);
            }
            Targets t = PrankClient.modules.targets;
            JsonObject lists = new JsonObject();
            lists.add("friends", toArray(t.friends));
            lists.add("targets", toArray(t.targets));
            lists.add("ignored", toArray(t.ignored));
            root.add("_lists", lists);
            Files.writeString(file(), GSON.toJson(root));
        } catch (Exception e) {
            System.err.println("[PrankClient] не удалось сохранить настройки: " + e);
        }
    }

    public static void load() {
        if (PrankClient.modules == null) return;
        Path f = file();
        if (!Files.exists(f)) return;
        Toasts.muted = true;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(f)).getAsJsonObject();
            if (root.has("_menuKey")) PrankClient.setMenuKey(root.get("_menuKey").getAsInt(), false);
            if (root.has("_lists")) {
                JsonObject lists = root.getAsJsonObject("_lists");
                Targets t = PrankClient.modules.targets;
                fill(t.friends, lists, "friends");
                fill(t.targets, lists, "targets");
                fill(t.ignored, lists, "ignored");
            }
            for (Module m : PrankClient.modules.all) {
                if (!root.has(m.name)) continue;
                JsonObject o = root.getAsJsonObject(m.name);
                for (NumberSetting s : m.settings) {
                    if (o.has(s.name)) s.set(o.get(s.name).getAsDouble());
                }
                for (BoolSetting b : m.bools) {
                    if (o.has(b.name)) {
                        b.set(o.get(b.name).getAsBoolean());
                        b.anim = b.get() ? 1f : 0f;
                    }
                }
                if (m.persistEnabled && o.has("enabled")) m.setEnabled(o.get("enabled").getAsBoolean());
            }
        } catch (Exception e) {
            System.err.println("[PrankClient] не удалось загрузить настройки: " + e);
        } finally {
            Toasts.muted = false;
        }
    }

    private static JsonArray toArray(Set<String> set) {
        JsonArray a = new JsonArray();
        for (String x : set) a.add(x);
        return a;
    }

    private static void fill(Set<String> set, JsonObject lists, String key) {
        set.clear();
        if (!lists.has(key)) return;
        for (var el : lists.getAsJsonArray(key)) set.add(el.getAsString());
    }
}
