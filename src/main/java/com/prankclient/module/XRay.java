package com.prankclient.module;

import com.prankclient.util.ChunkReload;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;

import java.util.HashSet;
import java.util.Set;

/** Показывает только руды и ценные блоки. Логика отрисовки - в BlockMixin. */
public class XRay extends Module {
    private static final Set<Block> VISIBLE = new HashSet<>();

    static {
        Block[] list = {
                Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE,
                Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE,
                Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE,
                Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE,
                Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE,
                Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE,
                Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE,
                Blocks.COPPER_ORE, Blocks.DEEPSLATE_COPPER_ORE,
                Blocks.NETHER_QUARTZ_ORE, Blocks.NETHER_GOLD_ORE, Blocks.ANCIENT_DEBRIS,
                Blocks.SPAWNER, Blocks.CHEST, Blocks.TRAPPED_CHEST, Blocks.ENDER_CHEST,
                Blocks.END_PORTAL_FRAME
        };
        for (Block b : list) VISIBLE.add(b);
    }

    public XRay() {
        super("XRay", "Видно только руды (экспериментально)", Category.WORLD);
    }

    public static boolean isVisible(BlockState state) {
        return VISIBLE.contains(state.getBlock());
    }

    @Override
    protected void onEnable() {
        ChunkReload.run(MinecraftClient.getInstance());
    }

    @Override
    protected void onDisable() {
        ChunkReload.run(MinecraftClient.getInstance());
    }
}
