package com.prankclient.module;

import com.prankclient.util.BlockScanner;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;

import java.util.HashMap;
import java.util.Map;

/**
 * Рамки вокруг руд сквозь стены. Мир остаётся обычным: сканер находит блоки,
 * а gui/Overlay рисует их контуры поверх экрана (работает вместе с Sodium).
 */
public class XRay extends Module {
    public static final String[] GROUPS = {"Diamond", "Debris", "Gold", "Iron", "Coal", "Redstone", "Emerald", "Misc", "Lava"};
    public static final int[] COLORS = {
            0xFF55FFFF, 0xFFC8782D, 0xFFFFD83A, 0xFFD8AF93, 0xFFBBBBBB, 0xFFFF3B3B, 0xFF3BFF6E, 0xFFB47BFF, 0xFFFF6A00
    };
    private static final boolean[] DEFAULTS = {true, true, true, false, false, false, true, false, false};

    private static final Map<Block, Integer> TYPE_OF = new HashMap<>();

    private static void put(int group, Block... blocks) {
        for (Block b : blocks) TYPE_OF.put(b, group);
    }

    static {
        put(0, Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE);
        put(1, Blocks.ANCIENT_DEBRIS);
        put(2, Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE, Blocks.NETHER_GOLD_ORE);
        put(3, Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE);
        put(4, Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE);
        put(5, Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE);
        put(6, Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE);
        put(8, Blocks.LAVA);
        put(7, Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE, Blocks.COPPER_ORE, Blocks.DEEPSLATE_COPPER_ORE,
                Blocks.NETHER_QUARTZ_ORE, Blocks.SPAWNER, Blocks.CHEST, Blocks.TRAPPED_CHEST,
                Blocks.ENDER_CHEST, Blocks.END_PORTAL_FRAME);
    }

    public final NumberSetting radius = number("Radius", 32, 16, 64, 4);
    public final NumberSetting limit = number("Limit", 150, 25, 400, 25);
    public final BoolSetting tracers = bool("Tracers", false);
    public final BoolSetting fill = bool("Fill", false);
    private final BoolSetting[] groups = new BoolSetting[GROUPS.length];
    private final boolean[] on = new boolean[GROUPS.length];

    public final BlockScanner scanner = new BlockScanner();

    public XRay() {
        super("XRay", "Рамки руд сквозь стены (контурный режим)", Category.WORLD);
        for (int i = 0; i < GROUPS.length; i++) groups[i] = bool(GROUPS[i], DEFAULTS[i]);
    }

    /** Руда (алмаз, незерит, золото, железо, уголь, редстоун, изумруд). */
    public static boolean isOre(Block b) {
        Integer g = TYPE_OF.get(b);
        return g != null && g <= 6;
    }

    private int classify(BlockState state) {
        Integer g = TYPE_OF.get(state.getBlock());
        return (g != null && on[g]) ? g : -1;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        for (int i = 0; i < groups.length; i++) on[i] = groups[i].get();
        scanner.step(mc, (int) radius.get(), PerfMode.active ? 3000 : 8000, this::classify);
    }

    @Override
    protected void onDisable() {
        scanner.clear();
    }
}
