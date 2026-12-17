package com.prankclient.module;

import com.prankclient.util.AttackUtil;
import com.prankclient.util.CritUtil;
import com.prankclient.util.TargetUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class AttackAura extends Module {

    public final NumberSetting range = new NumberSetting("Range", 3.1, 2.5, 6.0, 0.1);
    public final NumberSetting fov = new NumberSetting("FOV", 110.0, 30.0, 360.0, 5.0);
    public final ModeSetting rotationMode = new ModeSetting("Rotation", "Smooth", "Smooth", "Snap", "Silent");
    public final NumberSetting yawSpeed = new NumberSetting("Yaw Speed", 55.0, 10.0, 180.0, 5.0);
    public final NumberSetting pitchSpeed = new NumberSetting("Pitch Speed", 35.0, 10.0, 180.0, 5.0);
    public final BoolSetting onlyCrits = new BoolSetting("Only Crits", true);
    public final BoolSetting smartCrits = new BoolSetting("Smart Crits", true);
    public final BoolSetting moveFix = new BoolSetting("Move Fix", true);
    public final BoolSetting gcdFix = new BoolSetting("GCD Fix", true);
    public final BoolSetting sprintReset = new BoolSetting("Sprint Reset", true);

    public LivingEntity target;
    private float serverYaw;
    private float serverPitch;
    private boolean hasServerRotation;

    public AttackAura() {
        super("AttackAura", Category.FIGHT);
        addSettings(range, fov, rotationMode, yawSpeed, pitchSpeed, onlyCrits, smartCrits, moveFix, gcdFix, sprintReset);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) {
            serverYaw = mc.player.getYaw();
            serverPitch = mc.player.getPitch();
        }
        hasServerRotation = false;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        target = null;
        hasServerRotation = false;
    }

    public void onTick(MinecraftClient mc) {
        if (!isEnabled() || mc.player == null || mc.world == null) {
            target = null;
            hasServerRotation = false;
            return;
        }

        target = TargetUtil.findTarget(mc, range.getValue(), fov.getValue());
        if (target == null) {
            serverYaw = mc.player.getYaw();
            serverPitch = mc.player.getPitch();
            hasServerRotation = false;
            return;
        }

        updateRotation(mc, target);

        if (canAttack(mc, target)) {
            performAttack(mc, target);
        }
    }

    private void updateRotation(MinecraftClient mc, LivingEntity entity) {
        Vec3d eyes = mc.player.getEyePos();
        Vec3d aimPoint = new Vec3d(
                entity.getX(),
                entity.getY() + entity.getStandingEyeHeight() * 0.82,
                entity.getZ()
        );

        double dx = aimPoint.x - eyes.x;
        double dy = aimPoint.y - eyes.y;
        double dz = aimPoint.z - eyes.z;
        double distXZ = Math.sqrt(dx * dx + dz * dz);

        float targetYaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0f;
        float targetPitch = (float) -Math.toDegrees(Math.atan2(dy, distXZ));

        String mode = rotationMode.getMode();
        if (mode.equals("Snap") || mode.equals("Silent")) {
            serverYaw = targetYaw;
            serverPitch = MathHelper.clamp(targetPitch, -90.0f, 90.0f);
        } else {
            serverYaw = stepAngle(serverYaw, targetYaw, (float) yawSpeed.getValue());
            serverPitch = MathHelper.clamp(
                    stepAngle(serverPitch, targetPitch, (float) pitchSpeed.getValue()),
                    -90.0f, 90.0f
            );
        }

        if (gcdFix.isEnabled()) {
            double sens = mc.options.getMouseSensitivity().getValue() * 0.6 + 0.2;
            double gcd = sens * sens * sens * 1.2;
            serverYaw -= (float) (serverYaw % gcd);
            serverPitch -= (float) (serverPitch % gcd);
        }

        hasServerRotation = true;

        if (!mode.equals("Silent")) {
            mc.player.setYaw(serverYaw);
            mc.player.setPitch(serverPitch);
        }
    }

    private boolean canAttack(MinecraftClient mc, LivingEntity entity) {
        if (mc.player.getAttackCooldownProgress(0.5f)  range.getValue()) {
            return false;
        }

        if (onlyCrits.isEnabled()) {
            boolean canCrit = CritUtil.canCrit(mc);
            if (!canCrit) {
                if (smartCrits.isEnabled() && mc.player.isOnGround() && !mc.options.jumpKey.isPressed()) {
                    return true;
                }
                return false;
            }
        }

        return true;
    }

    private void performAttack(MinecraftClient mc, LivingEntity entity) {
        boolean wasSprinting = mc.player.isSprinting();

        if (sprintReset.isEnabled() && wasSprinting) {
            mc.player.setSprinting(false);
        }

        AttackUtil.attack(mc, entity);
        mc.player.swingHand(Hand.MAIN_HAND);

        if (sprintReset.isEnabled() && wasSprinting) {
            mc.player.setSprinting(true);
        }
    }

    private float stepAngle(float current, float target, float maxStep) {
        float delta = MathHelper.wrapDegrees(target - current);
        if (delta > maxStep) delta = maxStep;
        if (delta < -maxStep) delta = -maxStep;
        return current + delta;
    }

    public float getServerYaw() {
        return hasServerRotation ? serverYaw : MinecraftClient.getInstance().player.getYaw();
    }

    public float getServerPitch() {
        return hasServerRotation ? serverPitch : MinecraftClient.getInstance().player.getPitch();
    }

    public boolean isRotating() {
        return isEnabled() && hasServerRotation && target != null;
    }
          }
