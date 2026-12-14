package com.prankclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.math.Vec3d;

/**
 * Свободная камера: камера отделяется от игрока, а сам игрок стоит на месте.
 * Управление - обычные клавиши движения, вверх - прыжок, вниз - присед.
 */
public class FreeCam extends Module {
    private final NumberSetting speed = number("Speed", 1.0, 0.2, 5.0, 0.1);

    private OtherClientPlayerEntity cam;
    private Vec3d savedPos = Vec3d.ZERO;
    private Vec3d camPos = Vec3d.ZERO;
    private boolean fwd, back, left, right, up, down;
    private long lastNs;

    public FreeCam() {
        super("FreeCam", "Летающая камера: смотри вокруг, не двигая игрока", Category.WORLD);
        persistEnabled = false;
    }

    private void start(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        cam = new OtherClientPlayerEntity(mc.world, p.getGameProfile());
        savedPos = new Vec3d(p.getX(), p.getY(), p.getZ());
        camPos = p.getEyePos();
        cam.refreshPositionAndAngles(camPos.x, camPos.y - 1.62, camPos.z, p.getYaw(), p.getPitch());
        mc.setCameraEntity(cam);
        lastNs = System.nanoTime();
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null) return;
        if (cam == null) start(mc);

        GameOptions o = mc.options;
        if (mc.currentScreen == null) {
            KeyBinding.updatePressedStates();
            fwd = o.forwardKey.isPressed();
            back = o.backKey.isPressed();
            left = o.leftKey.isPressed();
            right = o.rightKey.isPressed();
            up = o.jumpKey.isPressed();
            down = o.sneakKey.isPressed();
        } else {
            fwd = back = left = right = up = down = false;
        }

        // игрок не должен двигаться и взаимодействовать, пока камера летает
        o.forwardKey.setPressed(false);
        o.backKey.setPressed(false);
        o.leftKey.setPressed(false);
        o.rightKey.setPressed(false);
        o.jumpKey.setPressed(false);
        o.sneakKey.setPressed(false);
        o.sprintKey.setPressed(false);
        o.attackKey.setPressed(false);
        o.useKey.setPressed(false);

        p.setPosition(savedPos.x, savedPos.y, savedPos.z);
        p.setVelocity(Vec3d.ZERO);
    }

    /** Вызывается каждый кадр из HUD: плавное движение камеры. */
    public void frame(MinecraftClient mc) {
        if (!isEnabled() || cam == null || mc.player == null) return;
        long now = System.nanoTime();
        double dt = Math.min(0.1, (now - lastNs) / 1.0e9);
        lastNs = now;

        float yaw = mc.player.getYaw();
        float pitch = mc.player.getPitch();
        double yr = Math.toRadians(yaw);
        double pr = Math.toRadians(pitch);
        Vec3d fwdV = new Vec3d(-Math.sin(yr) * Math.cos(pr), -Math.sin(pr), Math.cos(yr) * Math.cos(pr));
        Vec3d rightV = new Vec3d(-Math.cos(yr), 0, -Math.sin(yr));

        Vec3d mv = Vec3d.ZERO;
        if (fwd) mv = mv.add(fwdV);
        if (back) mv = mv.subtract(fwdV);
        if (right) mv = mv.add(rightV);
        if (left) mv = mv.subtract(rightV);
        if (up) mv = mv.add(0, 1, 0);
        if (down) mv = mv.add(0, -1, 0);
        if (mv.lengthSquared() > 0) {
            camPos = camPos.add(mv.normalize().multiply(speed.get() * 10.0 * dt));
        }
        cam.refreshPositionAndAngles(camPos.x, camPos.y - 1.62, camPos.z, yaw, pitch);
    }

    @Override
    protected void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) mc.setCameraEntity(mc.player);
        cam = null;
    }
}
