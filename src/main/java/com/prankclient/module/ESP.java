package com.prankclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;

public class ESP extends Module {
    private final BoolSetting mobs = bool("Mobs", false);

    public ESP() {
        super("ESP", "Подсвечивает игроков через стены", Category.RENDER);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.world == null || mc.player == null) return;
        for (Entity e : mc.world.getEntities()) {
            if (e == mc.player) continue;
            if (e instanceof PlayerEntity || (mobs.get() && e instanceof Monster)) {
                e.setGlowing(true);
            }
        }
    }

    @Override
    protected void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) return;
        for (Entity e : mc.world.getEntities()) {
            if (e instanceof PlayerEntity || e instanceof Monster) e.setGlowing(false);
        }
    }
}
