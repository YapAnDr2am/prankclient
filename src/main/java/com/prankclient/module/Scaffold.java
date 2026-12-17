package com.prankclient.module;

import com.prankclient.util.PlaceUtil;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.FallingBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** Сам ставит блоки из хотбара под ноги (и чуть впереди по ходу движения). */
public class Scaffold extends Module {
    private static final Direction[] ORDER = {
            Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST
    };

    private final NumberSetting delay = number("Delay", 1, 0, 5, 1);
    private final BoolSetting ahead = bool("Ahead", true);
    private int cd;

    public Scaffold() {
        super("Scaffold", "Сам строит мост из блоков под ногами", Category.WORLD);
    }

    private static boolean placeable(ItemStack st) {
        if (st.isEmpty() || !(st.getItem() instanceof BlockItem bi)) return false;
        Block b = bi.getBlock();
        return !(b instanceof FallingBlock) && !(b instanceof BlockEntityProvider);
    }

    private static int blockSlot(ClientPlayerEntity p) {
        int sel = p.getInventory().getSelectedSlot();
        if (placeable(p.getInventory().getStack(sel))) return sel;
        for (int i = 0; i < 9; i++) {
            if (placeable(p.getInventory().getStack(i))) return i;
        }
        return -1;
    }

    private boolean tryPlace(MinecraftClient mc, ClientPlayerEntity p, ClientWorld w, BlockPos pos) {
        BlockState st = w.getBlockState(pos);
        if (!st.isReplaceable()) return false;
        int slot = blockSlot(p);
        if (slot < 0) return false;

        Vec3d eye = p.getEyePos();
        for (Direction d : ORDER) {
            BlockPos nb = pos.offset(d);
            BlockState ns = w.getBlockState(nb);
            if (ns.isReplaceable() || !ns.getFluidState().isEmpty()) continue;
            if (ns.getCollisionShape(w, nb).isEmpty()) continue;
            if (eye.distanceTo(Vec3d.ofCenter(nb)) > 4.5) continue;
            return PlaceUtil.place(mc, p, slot, nb, d.getOpposite());
        }
        return false;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        ClientWorld w = mc.world;
        if (p == null || w == null || mc.interactionManager == null || mc.currentScreen != null) return;
        if (cd > 0) {
            cd--;
            return;
        }

        BlockPos below = BlockPos.ofFloored(p.getX(), p.getY() - 1.0, p.getZ());
        if (tryPlace(mc, p, w, below)) {
            cd = (int) delay.get();
            return;
        }
        if (ahead.get()) {
            Vec3d v = p.getVelocity();
            BlockPos a = BlockPos.ofFloored(p.getX() + v.x * 3, p.getY() - 1.0, p.getZ() + v.z * 3);
            if (!a.equals(below) && tryPlace(mc, p, w, a)) cd = (int) delay.get();
        }
    }
}
