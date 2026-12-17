package com.prankclient.module;

import com.prankclient.util.ToolUtil;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** Ломает ближайшие блоки вокруг игрока. Осторожно: может разрушить постройки. */
public class Nuker extends Module {
    private final NumberSetting radius = number("Radius", 3, 1, 5, 1);
    private final BoolSetting keepFloor = bool("KeepFloor", true);
    private final BoolSetting oresOnly = bool("OresOnly", false);
    private final BoolSetting autoTool = bool("AutoTool", true);

    private BlockPos current;

    public Nuker() {
        super("Nuker", "Ломает блоки вокруг тебя (осторожно с постройками)", Category.WORLD);
    }

    private boolean valid(ClientWorld w, BlockPos bp, BlockPos feet, Vec3d eye) {
        BlockState st = w.getBlockState(bp);
        if (st.isAir() || !st.getFluidState().isEmpty()) return false;
        if (st.getHardness(w, bp) < 0) return false;
        if (keepFloor.get() && bp.getY() < feet.getY()) return false;
        if (oresOnly.get() && !XRay.isOre(st.getBlock())) return false;
        return eye.distanceTo(Vec3d.ofCenter(bp)) <= 4.8;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        ClientWorld w = mc.world;
        if (p == null || w == null || mc.interactionManager == null || mc.currentScreen != null) return;

        BlockPos feet = p.getBlockPos();
        Vec3d eye = p.getEyePos();

        if (current == null || !valid(w, current, feet, eye)) {
            current = null;
            double best = Double.MAX_VALUE;
            int r = (int) radius.get();
            for (int dx = -r; dx <= r; dx++) {
                for (int dy = -r; dy <= r + 1; dy++) {
                    for (int dz = -r; dz <= r; dz++) {
                        BlockPos bp = feet.add(dx, dy, dz);
                        if (!valid(w, bp, feet, eye)) continue;
                        double d = eye.squaredDistanceTo(Vec3d.ofCenter(bp));
                        if (d < best) {
                            best = d;
                            current = bp;
                        }
                    }
                }
            }
        }
        if (current == null) return;

        if (autoTool.get()) {
            int slot = ToolUtil.bestSlot(p, w.getBlockState(current));
            if (slot >= 0) p.getInventory().setSelectedSlot(slot);
        }
        if (p.isCreative()) mc.interactionManager.attackBlock(current, Direction.UP);
        else mc.interactionManager.updateBlockBreakingProgress(current, Direction.UP);
        p.swingHand(Hand.MAIN_HAND);
    }
}
