package com.prankclient.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;

public final class PlaceUtil {
    private PlaceUtil() {}

    /** Поставить блок из слота хотбара на грань блока against. Слот сразу возвращается обратно. */
    public static boolean place(MinecraftClient mc, ClientPlayerEntity p, int slot, BlockPos against, Direction face) {
        if (mc.interactionManager == null) return false;
        int prev = p.getInventory().getSelectedSlot();
        if (slot != prev) p.getInventory().setSelectedSlot(slot);

        Vec3i n = face.getVector();
        Vec3d hitPos = Vec3d.ofCenter(against).add(n.getX() * 0.5, n.getY() * 0.5, n.getZ() * 0.5);
        mc.interactionManager.interactBlock(p, Hand.MAIN_HAND, new BlockHitResult(hitPos, face, against, false));
        p.swingHand(Hand.MAIN_HAND);

        if (slot != prev) p.getInventory().setSelectedSlot(prev);
        return true;
    }
}
