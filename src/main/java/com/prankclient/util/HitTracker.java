package com.prankclient.util;

import com.prankclient.PrankClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Считает удары (комбо), следит за уроном и убийствами: для хитмаркера, цифр урона и эффектов. */
public final class HitTracker {
    private HitTracker() {}

    public static final class Pop {
        public final Vec3d pos;
        public final String text;
        public final int color;
        public final long born;

        Pop(Vec3d pos, String text, int color, long born) {
            this.pos = pos;
            this.text = text;
            this.color = color;
            this.born = born;
        }
    }

    public static int combo;
    public static long hitmarkerUntil;
    public static final List<Pop> POPS = new ArrayList<>();

    private static long lastHit;
    private static boolean lastAttack;
    private static LivingEntity watch;
    private static float watchHealth;
    private static int watchTicks;

    /** Вызывается при каждом нашем ударе (KillAura, TriggerBot, AutoClicker и ручной удар). */
    public static void registerHit(MinecraftClient mc, Entity target) {
        long now = System.currentTimeMillis();
        combo++;
        lastHit = now;
        hitmarkerUntil = now + 220;
        if (target instanceof LivingEntity le) {
            watch = le;
            watchHealth = le.getHealth();
            watchTicks = 0;
        }
        if (PrankClient.modules != null) PrankClient.modules.hitEffects.onHit(mc, target);
    }

    public static void tick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null) return;
        long now = System.currentTimeMillis();

        // ручной удар: кнопка атаки нажата, а в прицеле существо
        boolean a = mc.options.attackKey.isPressed();
        if (a && !lastAttack && mc.currentScreen == null
                && mc.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity
                && p.getAttackCooldownProgress(0.5f) > 0.3f) {
            registerHit(mc, hit.getEntity());
        }
        lastAttack = a;

        if (p.hurtTime > 0 || now - lastHit > 3000) combo = 0;

        if (watch != null) {
            watchTicks++;
            if (!watch.isAlive()) {
                if (PrankClient.modules != null) PrankClient.modules.hitEffects.onKill(mc, watch);
                if (PrankClient.modules != null) PrankClient.modules.autoMessage.onKill(mc);
                watch = null;
            } else if (watch.getHealth() < watchHealth - 0.01f) {
                double dmg = watchHealth - watch.getHealth();
                String t = String.format(Locale.ROOT, "%.1f", dmg);
                if (t.endsWith(".0")) t = t.substring(0, t.length() - 2);
                POPS.add(new Pop(new Vec3d(watch.getX(), watch.getY() + watch.getHeight(), watch.getZ()),
                        "-" + t, dmg >= 6 ? 0xFFFFD83A : 0xFFFF6B6B, now));
                if (POPS.size() > 20) POPS.remove(0);
                watch = null;
            } else if (watchTicks > 12) {
                watch = null;
            }
        }
        POPS.removeIf(pop -> now - pop.born > 1000);
    }
}
