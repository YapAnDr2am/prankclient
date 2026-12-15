package com.prankclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.scoreboard.AbstractTeam;

import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

/**
 * Общие правила выбора целей для боевых модулей и подсветки.
 * Модуль выключен - фильтры не работают, и всё ведёт себя как раньше.
 */
public class Targets extends Module {
    public final BoolSetting targetsOnly = bool("TargetsOnly", false);
    public final BoolSetting skipNpc = bool("SkipNPC", true);
    public final BoolSetting tabCheck = bool("TabListCheck", true);
    public final BoolSetting teamCheck = bool("TeamCheck", true);
    public final BoolSetting uuidCheck = bool("UuidCheck", false);
    public final BoolSetting nameCheck = bool("NameCheck", false);
    public final BoolSetting skipFriends = bool("SkipFriends", true);

    /** Списки ников (в нижнем регистре). Меняются командами /pc friend, /pc target, /pc ignore. */
    public final Set<String> friends = new TreeSet<>();
    public final Set<String> targets = new TreeSet<>();
    public final Set<String> ignored = new TreeSet<>();

    public Targets() {
        super("Targets", "Правила целей: друзья, список целей, фильтр NPC", Category.FIGHT);
        setEnabled(true);
    }

    public static String nameOf(PlayerEntity p) {
        return p.getName().getString().toLowerCase(Locale.ROOT);
    }

    // ---- признаки NPC ----

    public boolean inTabList(PlayerEntity p) {
        ClientPlayNetworkHandler net = MinecraftClient.getInstance().getNetworkHandler();
        return net == null || net.getPlayerListEntry(p.getUuid()) != null;
    }

    public String teamName(PlayerEntity p) {
        AbstractTeam t = p.getScoreboardTeam();
        return t == null ? "" : t.getName();
    }

    public int uuidVersion(PlayerEntity p) {
        return p.getUuid().version();
    }

    public boolean oddName(PlayerEntity p) {
        return !p.getName().getString().matches("[A-Za-z0-9_]{3,16}");
    }

    /** Считается ли игрок NPC по включённым признакам. */
    public boolean isNpc(PlayerEntity p) {
        if (p == MinecraftClient.getInstance().player) return false;
        if (tabCheck.get() && !inTabList(p)) return true;
        if (teamCheck.get() && teamName(p).toLowerCase(Locale.ROOT).contains("npc")) return true;
        if (uuidCheck.get()) {
            int v = uuidVersion(p);
            if (v != 3 && v != 4) return true;
        }
        return nameCheck.get() && oddName(p);
    }

    // ---- решения ----

    /** Можно ли бить / целиться в это существо. */
    public boolean allowsAttack(Entity e) {
        if (!isEnabled()) return true;
        if (e instanceof PlayerEntity pe) {
            String n = nameOf(pe);
            if (skipNpc.get() && isNpc(pe)) return false;
            if (ignored.contains(n)) return false;
            if (skipFriends.get() && friends.contains(n)) return false;
            if (targetsOnly.get()) return targets.contains(n);
            return true;
        }
        return !targetsOnly.get();
    }

    /** Показывать ли существо в ESP, Tracers и NameTags (NPC и игнор скрываются). */
    public boolean showInOverlay(Entity e) {
        if (!isEnabled()) return true;
        if (e instanceof PlayerEntity pe) {
            if (skipNpc.get() && isNpc(pe)) return false;
            return !ignored.contains(nameOf(pe));
        }
        return true;
    }

    /** Цвет подсветки: друзья зелёные, цели красные. */
    public int overlayColor(Entity e, int def) {
        if (!isEnabled() || !(e instanceof PlayerEntity pe)) return def;
        String n = nameOf(pe);
        if (friends.contains(n)) return 0xFF55FF55;
        if (targets.contains(n)) return 0xFFFF5555;
        return def;
    }
}
