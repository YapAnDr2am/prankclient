package com.prankclient.util;

import com.prankclient.module.PerfMode;
import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

/** Частицы для эффектов (видишь только ты: они создаются на твоей стороне). */
public final class Fx {
    private Fx() {}

    public static final String[] NAMES = {"Crit", "Enchant", "Hearts", "Flame", "SoulFlame", "Totem", "EndRod", "Notes"};

    private static final ParticleEffect[] EFFECTS = {
            ParticleTypes.CRIT, ParticleTypes.ENCHANTED_HIT, ParticleTypes.HEART, ParticleTypes.FLAME,
            ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.TOTEM_OF_UNDYING, ParticleTypes.END_ROD, ParticleTypes.NOTE
    };

    public static void spawn(MinecraftClient mc, int type, double x, double y, double z, double vx, double vy, double vz) {
        if (mc.particleManager == null || mc.world == null) return;
        mc.particleManager.addParticle(EFFECTS[Math.max(0, Math.min(EFFECTS.length - 1, type))], x, y, z, vx, vy, vz);
    }

    /** Режим производительности уменьшает количество частиц втрое. */
    public static int scale(int n) {
        return PerfMode.active ? Math.max(1, n / 3) : n;
    }
}
