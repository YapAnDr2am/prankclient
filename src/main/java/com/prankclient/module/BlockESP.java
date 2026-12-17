package com.prankclient.module;

import com.prankclient.util.BlockScanner;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

/** Рамки вокруг блоков из твоего списка: /pc block add|remove|list <блок>. */
public class BlockESP extends Module {
    private static final int[] COLORS = {0xFFFFE066, 0xFF66E0FF, 0xFFFF7AC6, 0xFF7DFF8A};

    public final NumberSetting radius = number("Radius", 24, 8, 64, 4);
    public final NumberSetting limit = number("Limit", 150, 25, 400, 25);
    public final ModeSetting color = mode("Color", 0, "Yellow", "Cyan", "Pink", "Green");
    public final BoolSetting tracers = bool("Tracers", false);
    public final BoolSetting fill = bool("Fill", false);

    /** Идентификаторы блоков вида minecraft:diamond_block. */
    public final Set<String> ids = new TreeSet<>();
    private final Set<Block> blocks = new HashSet<>();
    public final BlockScanner scanner = new BlockScanner();

    public BlockESP() {
        super("BlockESP", "Рамки вокруг блоков из списка /pc block", Category.RENDER);
    }

    public int[] colors() {
        return new int[]{COLORS[color.index()]};
    }

    private static String norm(String id) {
        String s = id.toLowerCase(Locale.ROOT);
        return s.contains(":") ? s : "minecraft:" + s;
    }

    public boolean add(String id) {
        Identifier i = Identifier.tryParse(norm(id));
        if (i == null || !Registries.BLOCK.containsId(i)) return false;
        ids.add(i.toString());
        rebuild();
        return true;
    }

    public boolean remove(String id) {
        boolean ok = ids.remove(norm(id));
        rebuild();
        return ok;
    }

    public void rebuild() {
        blocks.clear();
        for (String s : ids) {
            Identifier i = Identifier.tryParse(s);
            if (i != null && Registries.BLOCK.containsId(i)) blocks.add(Registries.BLOCK.get(i));
        }
        scanner.clear();
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (blocks.isEmpty()) return;
        scanner.step(mc, (int) radius.get(), PerfMode.active ? 3000 : 8000,
                st -> blocks.contains(st.getBlock()) ? 0 : -1);
    }

    @Override
    protected void onDisable() {
        scanner.clear();
    }
}
