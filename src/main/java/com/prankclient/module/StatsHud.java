package com.prankclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

/** HUD: пинг, скорость (блоков в секунду) и счётчик комбо ударов. */
public class StatsHud extends Module {
    public final BoolSetting showPing = bool("Ping", true);
    public final BoolSetting showSpeed = bool("Speed", true);
    public final BoolSetting showCombo = bool("Combo", true);

    private double lx, lz;
    private boolean has;
    private double bps;

    public StatsHud() {
        super("Stats", "Пинг, скорость и комбо ударов на экране", Category.HUD);
        hideInList = true;
    }

    public double speed() {
        return bps;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null) {
            has = false;
            return;
        }
        if (has) {
            double d = Math.hypot(p.getX() - lx, p.getZ() - lz);
            bps = bps * 0.7 + d * 20 * 0.3;
        }
        lx = p.getX();
        lz = p.getZ();
        has = true;
    }
}
