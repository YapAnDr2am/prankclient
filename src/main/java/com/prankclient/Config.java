package com.prankclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.prankclient.gui.HudLayout;
import com.prankclient.gui.Toasts;
import com.prankclient.module.BoolSetting;
import com.prankclient.module.ModeSetting;
import com.prankclient.module.Module;
import com.prankclient.module.NumberSetting;
import com.prankclient.module.Targets;
import com.prankclient.module.Waypoints;
import com.prankclient.util.Theme;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Основной конфиг: config/prankclient.json.
 * Профили настроек модулей: config/prankclient/<имя>.json (команда /pc config).
 */
public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private Config() {}

    private static Path dir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    private static Path file() {
        return dir().resolve("prankclient.json");
    }

    private static Path profileDir() {
        return dir().resolve("prankclient");
    }

    // ---------- основной конфиг ----------

    public static void save() {
        if (PrankClient.modules == null) return;
        try {
            JsonObject root = writeModules(true);
            root.addProperty("_menuKey", PrankClient.menuKeyCode);
            root.addProperty("_theme", Theme.preset);
            root.addProperty("_menuSize", Theme.menuSize);

            JsonObject hud = new JsonObject();
            JsonArray hx = new JsonArray();
            JsonArray hy = new JsonArray();
            for (int i = 0; i < HudLayout.COUNT; i++) {
                hx.add(HudLayout.X[i]);
                hy.add(HudLayout.Y[i]);
            }
            hud.add("x", hx);
            hud.add("y", hy);
            root.add("_hud", hud);

            JsonArray wps = new JsonArray();
            for (Waypoints.Waypoint w : PrankClient.modules.waypoints.list) {
                JsonObject o = new JsonObject();
                o.addProperty("name", w.name);
                o.addProperty("x", w.x);
                o.addProperty("y", w.y);
                o.addProperty("z", w.z);
                o.addProperty("dim", w.dim);
                o.addProperty("server", w.server);
                wps.add(o);
            }
            root.add("_waypoints", wps);
            root.add("_chat", toArray(PrankClient.modules.chatFilter.words));
            JsonArray am = new JsonArray();
            for (String m : PrankClient.modules.autoMessage.messages) am.add(m);
            root.add("_automsg", am);

            Targets t = PrankClient.modules.targets;
            JsonObject lists = new JsonObject();
            lists.add("friends", toArray(t.friends));
            lists.add("targets", toArray(t.targets));
            lists.add("ignored", toArray(t.ignored));
            root.add("_lists", lists);
            root.add("_blocks", toArray(PrankClient.modules.blockEsp.ids));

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
            if (root.has("_theme")) Theme.preset = Math.max(0, Math.min(Theme.PRESET_NAMES.length - 1, root.get("_theme").getAsInt()));
            if (root.has("_menuSize")) Theme.menuSize = Math.max(0, Math.min(2, root.get("_menuSize").getAsInt()));

            if (root.has("_hud")) {
                JsonObject h = root.getAsJsonObject("_hud");
                if (h.has("x") && h.has("y")) {
                    JsonArray hx = h.getAsJsonArray("x");
                    JsonArray hy = h.getAsJsonArray("y");
                    for (int i = 0; i < HudLayout.COUNT && i < hx.size() && i < hy.size(); i++) {
                        HudLayout.X[i] = hx.get(i).getAsInt();
                        HudLayout.Y[i] = hy.get(i).getAsInt();
                    }
                }
            }

            if (root.has("_waypoints")) {
                PrankClient.modules.waypoints.list.clear();
                for (var el : root.getAsJsonArray("_waypoints")) {
                    JsonObject o = el.getAsJsonObject();
                    Waypoints.Waypoint w = new Waypoints.Waypoint();
                    w.name = o.get("name").getAsString();
                    w.x = o.get("x").getAsDouble();
                    w.y = o.get("y").getAsDouble();
                    w.z = o.get("z").getAsDouble();
                    w.dim = o.get("dim").getAsString();
                    w.server = o.get("server").getAsString();
                    PrankClient.modules.waypoints.list.add(w);
                }
            }
            if (root.has("_chat")) fill(PrankClient.modules.chatFilter.words, root, "_chat");
            if (root.has("_automsg")) {
                PrankClient.modules.autoMessage.messages.clear();
                for (var el : root.getAsJsonArray("_automsg")) PrankClient.modules.autoMessage.messages.add(el.getAsString());
            }

            if (root.has("_lists")) {
                JsonObject lists = root.getAsJsonObject("_lists");
                Targets t = PrankClient.modules.targets;
                fill(t.friends, lists, "friends");
                fill(t.targets, lists, "targets");
                fill(t.ignored, lists, "ignored");
            }

            if (root.has("_blocks")) {
                fill(PrankClient.modules.blockEsp.ids, root, "_blocks");
                PrankClient.modules.blockEsp.rebuild();
            }

            readModules(root, true);
        } catch (Exception e) {
            System.err.println("[PrankClient] не удалось загрузить настройки: " + e);
        } finally {
            Toasts.muted = false;
        }
    }

    // ---------- профили ----------

    /** Допустимое имя профиля: буквы, цифры, _ и -, до 24 символов. Иначе null. */
    public static String cleanName(String name) {
        if (name == null || !name.matches("[A-Za-z0-9_-]{1,24}")) return null;
        return name;
    }

    public static boolean saveProfile(String name) {
        String n = cleanName(name);
        if (n == null || PrankClient.modules == null) return false;
        try {
            Files.createDirectories(profileDir());
            JsonObject root = new JsonObject();
            root.add("modules", writeModules(false));
            Files.writeString(profileDir().resolve(n + ".json"), GSON.toJson(root));
            return true;
        } catch (Exception e) {
            System.err.println("[PrankClient] не удалось сохранить профиль: " + e);
            return false;
        }
    }

    public static boolean loadProfile(String name) {
        String n = cleanName(name);
        if (n == null || PrankClient.modules == null) return false;
        Path f = profileDir().resolve(n + ".json");
        if (!Files.exists(f)) return false;
        Toasts.muted = true;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(f)).getAsJsonObject();
            readModules(root.getAsJsonObject("modules"), false);
            save();
            return true;
        } catch (Exception e) {
            System.err.println("[PrankClient] не удалось загрузить профиль: " + e);
            return false;
        } finally {
            Toasts.muted = false;
        }
    }

    public static boolean deleteProfile(String name) {
        String n = cleanName(name);
        if (n == null) return false;
        try {
            return Files.deleteIfExists(profileDir().resolve(n + ".json"));
        } catch (IOException e) {
            return false;
        }
    }

    public static List<String> listProfiles() {
        List<String> out = new ArrayList<>();
        Path d = profileDir();
        if (!Files.isDirectory(d)) return out;
        try (Stream<Path> s = Files.list(d)) {
            s.forEach(p -> {
                String fn = p.getFileName().toString();
                if (fn.endsWith(".json")) out.add(fn.substring(0, fn.length() - 5));
            });
        } catch (IOException ignored) {
        }
        Collections.sort(out);
        return out;
    }

    // ---------- сериализация модулей ----------

    private static JsonObject writeModules(boolean binds) {
        JsonObject root = new JsonObject();
        for (Module m : PrankClient.modules.all) {
            JsonObject o = new JsonObject();
            if (m.persistEnabled) o.addProperty("enabled", m.isEnabled());
            for (NumberSetting s : m.settings) o.addProperty(s.name, s.get());
            for (BoolSetting b : m.bools) o.addProperty(b.name, b.get());
            for (ModeSetting ms : m.modes) o.addProperty("mode." + ms.name, ms.index());
            if (binds) o.addProperty("bind", m.bindCode);
            root.add(m.name, o);
        }
        return root;
    }

    private static void readModules(JsonObject src, boolean binds) {
        for (Module m : PrankClient.modules.all) {
            if (!src.has(m.name)) continue;
            JsonObject o = src.getAsJsonObject(m.name);
            for (NumberSetting s : m.settings) {
                if (o.has(s.name)) s.set(o.get(s.name).getAsDouble());
            }
            for (BoolSetting b : m.bools) {
                if (o.has(b.name)) {
                    b.set(o.get(b.name).getAsBoolean());
                    b.anim = b.get() ? 1f : 0f;
                }
            }
            for (ModeSetting ms : m.modes) {
                if (o.has("mode." + ms.name)) ms.set(o.get("mode." + ms.name).getAsInt());
            }
            if (binds && o.has("bind")) m.setBind(o.get("bind").getAsInt());
            if (m.persistEnabled && o.has("enabled")) m.setEnabled(o.get("enabled").getAsBoolean());
        }
    }

    private static int intOr(JsonObject o, String key, int def) {
        return o.has(key) ? o.get(key).getAsInt() : def;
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
