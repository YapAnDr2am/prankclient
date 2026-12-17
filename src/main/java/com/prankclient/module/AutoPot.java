package com.prankclient.module;

import com.prankclient.util.EatUtil;
import com.prankclient.util.ItemUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

/** При низком здоровье бросает взрывное зелье лечения из хотбара (под ноги). */
public class AutoPot extends Module {
    private final NumberSetting health = number("Health", 8, 2, 18, 1);
    private final NumberSetting delay = number("Delay", 20, 5, 60, 1);
    private final BoolSetting lookDown = bool("LookDown", true);

    private int cd;
    private int stage;
    private int prevSlot;
    private float oldPitch;

    public AutoPot() {
        super("AutoPot", "Бросает зелье лечения под ноги при низком здоровье", Category.FIGHT);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null || !p.isAlive()) {
            stage = 0;
            return;
        }

        if (stage == 1) {
            // второй тик: серверу уже известен взгляд вниз и выбранный слот
            mc.interactionManager.interactItem(p, Hand.MAIN_HAND);
            p.setPitch(oldPitch);
            p.getInventory().setSelectedSlot(prevSlot);
            cd = (int) delay.get();
            stage = 0;
            return;
        }

        if (cd > 0) {
            cd--;
            return;
        }
        if (mc.currentScreen != null || EatUtil.eating) return;
        if (p.getHealth() > health.get()) return;

        int slot = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack st = p.getInventory().getStack(i);
            if (st.isOf(Items.SPLASH_POTION) && ItemUtil.hasInstantHealth(st)) {
                slot = i;
                break;
            }
        }
        if (slot < 0) return;

        prevSlot = p.getInventory().getSelectedSlot();
        p.getInventory().setSelectedSlot(slot);
        oldPitch = p.getPitch();
        if (lookDown.get()) p.setPitch(90f);
        stage = 1;
    }
}
