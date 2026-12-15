package com.prankclient.util;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Постепенно сканирует куб вокруг игрока и запоминает нужные блоки (руды и т.п.).
 * Работает порциями по несколько тысяч блоков за тик, чтобы не просаживать FPS.
 */
public final class BlockScanner {

    public interface Classifier {
        /** Тип блока (0 и больше) либо -1, если блок не интересен. */
        int classify(BlockState state);
    }

    public static final class Hit {
        public final int x, y, z, type;
        public final double dist2;

        Hit(int x, int y, int z, int type, double dist2) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.type = type;
            this.dist2 = dist2;
        }
    }

    private static final int MAX_HITS = 800;

    private final Map<Long, Integer> found = new HashMap<>();
    private final BlockPos.Mutable mut = new BlockPos.Mutable();
    private List<Hit> hits = Collections.emptyList();

    private int cursor;
    private int lastRadius = -1;
    private int cx, cy, cz;
    private int ticks;

    public List<Hit> hits() {
        return hits;
    }

    public void clear() {
        found.clear();
        hits = Collections.emptyList();
        cursor = 0;
        lastRadius = -1;
    }

    public void step(MinecraftClient mc, int radius, int budget, Classifier cl) {
        ClientWorld w = mc.world;
        ClientPlayerEntity p = mc.player;
        if (w == null || p == null) {
            clear();
            return;
        }

        int side = radius * 2 + 1;
        int total = side * side * side;
        if (radius != lastRadius || cursor >= total) {
            if (radius != lastRadius) found.clear();
            lastRadius = radius;
            cursor = 0;
        }
        if (cursor == 0) {
            cx = (int) Math.floor(p.getX());
            cy = (int) Math.floor(p.getY());
            cz = (int) Math.floor(p.getZ());
        }

        int minY = w.getBottomY();
        int maxY = minY + w.getHeight() - 1;

        for (int i = 0; i < budget && cursor < total; i++, cursor++) {
            int dx = cursor % side - radius;
            int dz = (cursor / side) % side - radius;
            int dy = cursor / (side * side) - radius;
            int x = cx + dx;
            int y = cy + dy;
            int z = cz + dz;
            if (y < minY || y > maxY) continue;

            mut.set(x, y, z);
            int type = cl.classify(w.getBlockState(mut));
            long key = mut.asLong();
            if (type >= 0) found.put(key, type);
            else found.remove(key);
        }

        // конец цикла: убираем то, что осталось далеко позади
        if (cursor >= total) {
            int px = (int) Math.floor(p.getX());
            int py = (int) Math.floor(p.getY());
            int pz = (int) Math.floor(p.getZ());
            int lim = radius + 8;
            found.keySet().removeIf(k -> {
                BlockPos bp = BlockPos.fromLong(k);
                return Math.abs(bp.getX() - px) > lim || Math.abs(bp.getY() - py) > lim || Math.abs(bp.getZ() - pz) > lim;
            });
        }

        // отсортированный список для отрисовки - раз в полсекунды
        if (++ticks >= 10) {
            ticks = 0;
            rebuild(p);
        }
    }

    private void rebuild(ClientPlayerEntity p) {
        double px = p.getX();
        double py = p.getY() + 1.6;
        double pz = p.getZ();
        List<Hit> list = new ArrayList<>(found.size());
        for (Map.Entry<Long, Integer> en : found.entrySet()) {
            BlockPos bp = BlockPos.fromLong(en.getKey());
            double dx = bp.getX() + 0.5 - px;
            double dy = bp.getY() + 0.5 - py;
            double dz = bp.getZ() + 0.5 - pz;
            list.add(new Hit(bp.getX(), bp.getY(), bp.getZ(), en.getValue(), dx * dx + dy * dy + dz * dz));
        }
        list.sort(Comparator.comparingDouble(h -> h.dist2));
        if (list.size() > MAX_HITS) list = new ArrayList<>(list.subList(0, MAX_HITS));
        hits = list;
    }
}
