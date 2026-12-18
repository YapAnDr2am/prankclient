package com.prankclient.module;

import com.prankclient.util.AttackUtil;
import com.prankclient.util.TargetUtil;
import com.prankclient.util.EatUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;

public class KillAura extends Module {
    private final NumberSetting range = number("Range", 3.0, 1.0, 6.0, 0.1);
    private final NumberSetting margin = number("Margin", 1, 0, 5, 1);
    private final BoolSetting players = bool("Players", true);
    private final BoolSetting mobs = bool("Mobs", true);
    private final BoolSetting animals = bool("Animals", false);
    private final BoolSetting rotate = bool("Rotate", true);
    private final BoolSetting onlyCrits = bool("OnlyCrits", false);
    private final BoolSetting skipHurt = bool("SkipHurt", true);
    private final ModeSetting priority = mode("Priority", 0, "Distance", "Health");

    private int readyTicks;
    private int fallTicks;
    private boolean critUsed;

    public KillAura() {
        super("KillAura", "Бьёт ближайшую цель только при полном индикаторе атаки", Category.FIGHT);
    }

    /** Условия обычного крита в Minecraft (без учёта спринта: его мы сбрасываем при ударе). */
    private static boolean canCrit(ClientPlayerEntity p) {
        return !p.isOnGround()
                && p.getVelocity().y < 0
                && !p.isClimbing()
                && !p.isTouchingWater()
                && !p.hasVehicle()
                && !p.hasStatusEffect(StatusEffects.BLINDNESS);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null) return;

        // счётчики ведём каждый тик, даже когда цели нет
        if (p.getAttackCooldownProgress(0.5f) >= 1.0f) readyTicks++;
        else readyTicks = 0;

        if (p.isOnGround()) critUsed = false;
        if (!p.isOnGround() && p.getVelocity().y < 0) fallTicks++;
        else fallTicks = 0;

        if (mc.currentScreen != null || !p.isAlive() || EatUtil.busy()) return;

        LivingEntity t = TargetUtil.nearest(mc, range.get(), players.get(), mobs.get(), animals.get(), priority.index() == 1);
        if (t == null) return;

        if (rotate.get()) TargetUtil.face(p, t);

        // 1) индикатор атаки полностью восстановился (+ запас, чтобы сервер тоже успел зарядиться)
        if (readyTicks <= (int) margin.get()) return;

        // 2) у цели не идут кадры неуязвимости, иначе урон не пройдёт
        if (skipHurt.get() && t.hurtTime > 0) return;

        // 3) режим "только криты": бьём в падении, один раз за прыжок
        if (onlyCrits.get()) {
            if (critUsed || fallTicks < 2 || !canCrit(p)) return;
        }

        AttackUtil.attack(mc, p, t, onlyCrits.get());
        readyTicks = 0;
        if (onlyCrits.get()) critUsed = true;
    }
}
