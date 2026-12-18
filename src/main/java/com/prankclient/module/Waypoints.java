package com.prankclient.module;

import com.prankclient.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ServerInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * Метки на местности и точка смерти. Рисуются в gui/Overlay: название, расстояние и стрелка у края экрана.
 * Команды: /pc wp add|remove|list <имя>, /pc mark (метка на блоке под прицелом).
 */
public class Waypoints extends Module {
    public static final class Waypoint {
        public String name = "";
        public double x, y, z;
        public String dim = "";
        public String server = "";
    }

    public final List<Waypoint> list = new ArrayList<>();
    public final BoolSetting distance = bool("Distance", true);
    public final BoolSetting arrows = bool("Arrows", true);
    public final BoolSetting deathPoint = bool("DeathPoint", true);
    private boolean wasDead;

    public Waypoints() {
        super("Waypoints", "Метки на местности и точка смерти", Category.RENDER);
    }

    public static String serverKey(MinecraftClient mc) {
        ServerInfo si = mc.getCurrentServerEntry();
        return si != null ? si.address : "local";
    }

    public static String dimKey(MinecraftClient mc) {
        return mc.world != null ? mc.world.getRegistryKey().getValue().toString() : "";
    }

    public void add(MinecraftClient mc, String name, double x, double y, double z) {
        String srv = serverKey(mc);
        String dim = dimKey(mc);
        list.removeIf(w -> w.name.equalsIgnoreCase(name) && w.dim.equals(dim) && w.server.equals(srv));
        Waypoint w = new Waypoint();
        w.name = name;
        w.x = x;
        w.y = y;
        w.z = z;
        w.dim = dim;
        w.server = srv;
        list.add(w);
    }

    public boolean remove(MinecraftClient mc, String name) {
        String srv = serverKey(mc);
        String dim = dimKey(mc);
        return list.removeIf(w -> w.name.equalsIgnoreCase(name) && w.dim.equals(dim) && w.server.equals(srv));
    }

    /** Метки текущего сервера и измерения. */
    public List<Waypoint> here(MinecraftClient mc) {
        String srv = serverKey(mc);
        String dim = dimKey(mc);
        List<Waypoint> out = new ArrayList<>();
        for (Waypoint w : list) {
            if (w.dim.equals(dim) && w.server.equals(srv)) out.add(w);
        }
        return out;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null) return;
        boolean dead = p.isDead();
        if (deathPoint.get() && dead && !wasDead) {
            add(mc, "death", p.getX(), p.getY(), p.getZ());
            Config.save();
        }
        wasDead = dead;
    }
}
