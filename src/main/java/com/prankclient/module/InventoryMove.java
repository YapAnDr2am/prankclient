package com.prankclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.AnvilScreen;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.option.KeyBinding;

public class InventoryMove extends Module {
    public InventoryMove() {
        super("InventoryMove", "Ходить с открытым инвентарём и сундуками", Category.MOVEMENT);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.player == null) return;
        if (!(mc.currentScreen instanceof HandledScreen<?>)) return;
        if (mc.currentScreen instanceof CreativeInventoryScreen || mc.currentScreen instanceof AnvilScreen) return;

        // подтягиваем реальное состояние клавиш (при открытии экрана игра их сбрасывает)
        KeyBinding.updatePressedStates();
        mc.options.attackKey.setPressed(false);
        mc.options.useKey.setPressed(false);
    }
}
