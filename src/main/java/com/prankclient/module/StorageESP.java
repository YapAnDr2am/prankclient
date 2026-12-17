package com.prankclient.module;

import com.prankclient.util.BlockScanner;
import net.minecraft.block.AbstractFurnaceBlock;
import net.minecraft.block.BarrelBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.HopperBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.MinecraftClient;

/** Рамки вокруг контейнеров: сундуки, эндер-сундуки, бочки, шалкеры, печи, воронки. */
public class StorageESP extends Module {
    public static final String[] GROUPS = {"Chests", "Ender", "Barrels", "Shulkers", "Furnaces", "Hoppers"};
    public static final int[] COLORS = {0xFFFFAA00, 0xFFB47BFF, 0xFFC8782D, 0xFFFF77FF, 0xFFBBBBBB, 0xFF77DDFF};
    private static final boolean[] DEFAULTS = {true, true, true, true, false, false};

    public final NumberSetting radius = number("Radius", 24, 8, 64, 4);
    public final NumberSetting limit = number("Limit", 150, 25, 400, 25);
    public final BoolSetting tracers = bool("Tracers", false);
    public final BoolSetting fill = bool("Fill", false);
    private final BoolSetting[] groups = new BoolSetting[GROUPS.length];
    private final boolean[] on = new boolean[GROUPS.length];

    public final BlockScanner scanner = new BlockScanner();

    public StorageESP() {
        super("StorageESP", "Рамки вокруг сундуков, бочек и других контейнеров", Category.RENDER);
        for (int i = 0; i < GROUPS.length; i++) groups[i] = bool(GROUPS[i], DEFAULTS[i]);
    }

    private int classify(BlockState st) {
        Block b = st.getBlock();
        if (on[0] && b instanceof ChestBlock) return 0;
        if (on[1] && b instanceof EnderChestBlock) return 1;
        if (on[2] && b instanceof BarrelBlock) return 2;
        if (on[3] && b instanceof ShulkerBoxBlock) return 3;
        if (on[4] && b instanceof AbstractFurnaceBlock) return 4;
        if (on[5] && (b instanceof HopperBlock || b instanceof DispenserBlock)) return 5;
        return -1;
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
