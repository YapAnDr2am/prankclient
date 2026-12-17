package com.prankclient.module;

import com.prankclient.util.TargetUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Items;

/** Держит щит поднятым, пока цель рядом, а индикатор атаки ещё не восстановился. */
public class AutoBlock extends Module {
    private final NumberSetting range = number("Range", 4.5, 2.0, 6.0, 0.5);
    private final BoolSetting players = bool("Players", true);
    private final BoolSetting mobs = bool("Mobs", true);
    private boolean pressed;

    public AutoBlock() {
        super("AutoBlock", "Поднимает щит, пока рядом цель и идёт перезарядка удара", Category.FIGHT);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null) return;
        boolean shield = p.getOffHandStack().isOf(Items.SHIELD) || p.getMainHandStack().isOf(Items.SHIELD);
        boolean want = shield && mc.currentScreen == null && p.isAlive()
                && p.getAttackCooldownProgress(0.5f) < 1.0f
                && TargetUtil.nearest(mc, range.get(), players.get(), mobs.get(), false) != null;
        if (want) {
            mc.options.useKey.setPressed(true);
            pressed = true;
        } else if (pressed) {
            mc.options.useKey.setPressed(false);
            pressed = false;
        }
    }

    @Override
    protected void onDisable() {
        if (pressed) {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.options != null) mc.options.useKey.setPressed(false);
            pressed = false;
        }
    }
}
