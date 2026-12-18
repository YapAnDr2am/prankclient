package com.prankclient.module;

import com.prankclient.util.Fx;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;

import java.util.concurrent.ThreadLocalRandom;

/** Частицы при ударе и при убийстве цели (видны только тебе). */
public class HitEffects extends Module {
    private final ModeSetting type = mode("Particle", 0, Fx.NAMES);
    private final NumberSetting count = number("Count", 10, 2, 40, 1);
    private final BoolSetting kill = bool("KillBurst", true);

    public HitEffects() {
        super("HitEffects", "Частицы при ударе и убийстве", Category.VISUAL);
    }

    public void onHit(MinecraftClient mc, Entity target) {
        if (!isEnabled()) return;
        burst(mc, target, type.index(), Fx.scale((int) count.get()), 0.15);
    }

    public void onKill(MinecraftClient mc, Entity target) {
        if (!isEnabled() || !kill.get()) return;
        burst(mc, target, 5, Fx.scale((int) count.get() * 2), 0.35); // Totem
    }

    private static void burst(MinecraftClient mc, Entity e, int type, int n, double speed) {
        ThreadLocalRandom r = ThreadLocalRandom.current();
        double w = e.getWidth();
        double h = e.getHeight();
        for (int i = 0; i < n; i++) {
            Fx.spawn(mc, type,
                    e.getX() + r.nextDouble(-w / 2, w / 2),
                    e.getY() + r.nextDouble(0.1, h),
                    e.getZ() + r.nextDouble(-w / 2, w / 2),
                    r.nextDouble(-speed, speed), r.nextDouble(0, speed), r.nextDouble(-speed, speed));
        }
    }
}
