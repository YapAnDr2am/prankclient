package com.prankclient.module;

import com.prankclient.util.InvUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EntityPose;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

/** Пока летишь на элитрах, сам запускает фейерверк из хотбара, чтобы не терять скорость. */
public class AutoFirework extends Module {
    private final NumberSetting delay = number("Delay", 10, 5, 40, 1);
    private int cd;

    public AutoFirework() {
        super("AutoFirework", "Сам запускает фейерверк для полёта на элитрах", Category.WORLD);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null || mc.currentScreen != null) return;
        if (p.getPose() != EntityPose.FALL_FLYING) {
            cd = 0;
            return;
        }
        if (cd > 0) {
            cd--;
            return;
        }

        int slot = InvUtil.findHotbar(p, Items.FIREWORK_ROCKET);
        if (slot < 0) return;

        int prev = p.getInventory().getSelectedSlot();
        p.getInventory().setSelectedSlot(slot);
        mc.interactionManager.interactItem(p, Hand.MAIN_HAND);
        p.swingHand(Hand.MAIN_HAND);
        p.getInventory().setSelectedSlot(prev);
        cd = (int) delay.get();
    }
}
