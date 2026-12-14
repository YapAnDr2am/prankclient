package com.prankclient.module;

import com.prankclient.util.InvUtil;
import com.prankclient.util.TargetUtil;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * Когда рядом игрок: ставит обсидиан и кристалл на него, затем ломает кристалл.
 * Нужны кристаллы (и обсидиан) в хотбаре. Кристаллы не ставятся ближе 3 блоков к тебе.
 */
public class AutoCrystal extends Module {
    private final NumberSetting range = number("Range", 6.0, 3.0, 8.0, 0.5);
    private final NumberSetting delay = number("Delay", 2, 1, 10, 1);
    private final BoolSetting placeObsidian = bool("Obsidian", true);
    private final BoolSetting breakCrystals = bool("Break", true);
    private int cd;

    public AutoCrystal() {
        super("AutoCrystal", "Сам ставит и взрывает кристаллы возле игрока", Category.FIGHT);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        ClientWorld w = mc.world;
        if (p == null || w == null || mc.interactionManager == null || mc.currentScreen != null || !p.isAlive()) return;
        if (cd > 0) {
            cd--;
            return;
        }

        LivingEntity target = TargetUtil.nearest(mc, range.get(), true, false, false);
        if (target == null) return;

        // 1) ломаем кристаллы возле цели (не ближе 3 блоков к себе)
        if (breakCrystals.get()) {
            for (Entity e : w.getEntities()) {
                if (!(e instanceof EndCrystalEntity)) continue;
                double ds = p.squaredDistanceTo(e);
                if (ds > 20.0 || ds < 9.0) continue;
                if (e.squaredDistanceTo(target) > 36.0) continue;
                mc.interactionManager.attackEntity(p, e);
                p.swingHand(Hand.MAIN_HAND);
                cd = (int) delay.get();
                return;
            }
        }

        // 2) ставим обсидиан / кристалл
        int crystalSlot = InvUtil.findHotbar(p, Items.END_CRYSTAL);
        if (crystalSlot < 0) return;
        int obsidianSlot = placeObsidian.get() ? InvUtil.findHotbar(p, Items.OBSIDIAN) : -1;

        BlockPos tp = target.getBlockPos();
        Vec3d eye = p.getEyePos();

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (dx == 0 && dz == 0) continue;
                for (int dy = -1; dy <= 0; dy++) {
                    BlockPos base = tp.add(dx, dy, dz);
                    Vec3d top = Vec3d.ofCenter(base).add(0, 0.5, 0);
                    if (eye.distanceTo(top) > 4.5) continue;
                    if (p.squaredDistanceTo(Vec3d.ofCenter(base.up())) < 9.0) continue;

                    BlockState bs = w.getBlockState(base);
                    boolean crystalBase = bs.isOf(Blocks.OBSIDIAN) || bs.isOf(Blocks.BEDROCK);

                    if (crystalBase) {
                        if (w.getBlockState(base.up()).isAir() && w.getBlockState(base.up(2)).isAir()
                                && !crystalAt(w, base.up())) {
                            useOn(mc, p, crystalSlot, base);
                            cd = (int) delay.get();
                            return;
                        }
                    } else if (dy == 0 && obsidianSlot >= 0 && bs.isAir()) {
                        BlockPos support = base.down();
                        if (w.getBlockState(support).isSolidBlock(w, support)) {
                            useOn(mc, p, obsidianSlot, support);
                            cd = (int) delay.get();
                            return;
                        }
                    }
                }
            }
        }
    }

    private static boolean crystalAt(ClientWorld w, BlockPos pos) {
        for (Entity e : w.getEntities()) {
            if (e instanceof EndCrystalEntity && e.getBlockPos().equals(pos)) return true;
        }
        return false;
    }

    /** Взять предмет из слота хотбара и использовать на верхней грани блока. */
    private static void useOn(MinecraftClient mc, ClientPlayerEntity p, int slot, BlockPos against) {
        int prev = p.getInventory().getSelectedSlot();
        p.getInventory().setSelectedSlot(slot);
        BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(against).add(0, 0.5, 0), Direction.UP, against, false);
        mc.interactionManager.interactBlock(p, Hand.MAIN_HAND, hit);
        p.swingHand(Hand.MAIN_HAND);
        p.getInventory().setSelectedSlot(prev);
    }
}
