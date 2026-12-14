package com.prankclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

public class ChestStealer extends Module {
    private final NumberSetting delay = number("Delay", 2, 0, 10, 1);
    private int cooldown;

    public ChestStealer() {
        super("ChestStealer", "Забирает всё из открытого сундука", Category.PLAYER);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null) return;
        if (!(mc.currentScreen instanceof GenericContainerScreen screen)) return;
        if (cooldown > 0) {
            cooldown--;
            return;
        }

        boolean hasSpace = false;
        for (int i = 0; i < 36; i++) {
            if (p.getInventory().getStack(i).isEmpty()) {
                hasSpace = true;
                break;
            }
        }
        if (!hasSpace) return;

        GenericContainerScreenHandler handler = screen.getScreenHandler();
        int size = handler.getRows() * 9;
        for (int i = 0; i < size; i++) {
            if (!handler.getSlot(i).getStack().isEmpty()) {
                mc.interactionManager.clickSlot(handler.syncId, i, 0, SlotActionType.QUICK_MOVE, p);
                cooldown = (int) delay.get();
                return;
            }
        }
    }
}
