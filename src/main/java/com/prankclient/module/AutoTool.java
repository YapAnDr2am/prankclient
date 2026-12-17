package com.prankclient.module;

import com.prankclient.util.ToolUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

/** Пока ломаешь блок, сам берёт лучший инструмент из хотбара, потом возвращает слот. */
public class AutoTool extends Module {
    private final BoolSetting switchBack = bool("SwitchBack", true);
    private int prev = -1;

    public AutoTool() {
        super("AutoTool", "Сам выбирает лучший инструмент для блока", Category.WORLD);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null || mc.currentScreen != null) return;

        boolean mining = mc.options.attackKey.isPressed()
                && mc.crosshairTarget instanceof BlockHitResult bhr
                && bhr.getType() == HitResult.Type.BLOCK;
        if (mining) {
            BlockHitResult bhr = (BlockHitResult) mc.crosshairTarget;
            int slot = ToolUtil.bestSlot(p, mc.world.getBlockState(bhr.getBlockPos()));
            if (slot >= 0 && slot != p.getInventory().getSelectedSlot()) {
                if (prev < 0) prev = p.getInventory().getSelectedSlot();
                p.getInventory().setSelectedSlot(slot);
            }
        } else if (prev >= 0) {
            if (switchBack.get()) p.getInventory().setSelectedSlot(prev);
            prev = -1;
        }
    }

    @Override
    protected void onDisable() {
        prev = -1;
    }
}
