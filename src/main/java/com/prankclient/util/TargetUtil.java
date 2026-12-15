package com.prankclient.util;

import com.prankclient.PrankClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

public final class TargetUtil {
    private TargetUtil() {}

    public static LivingEntity nearest(MinecraftClient mc, double range, boolean players, boolean mobs, boolean animals) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null) return null;

        LivingEntity best = null;
        double bestD = range * range;
        for (Entity e : mc.world.getEntities()) {
            if (e == p || !(e instanceof LivingEntity le) || !le.isAlive()) continue;
            if (e instanceof ArmorStandEntity) continue;

            boolean ok = false;
            if (e instanceof PlayerEntity pe) ok = players && !pe.isSpectator();
            else if (e instanceof Monster) ok = mobs;
            else if (e instanceof AnimalEntity) ok = animals;
            if (!ok) continue;
            if (PrankClient.modules != null && !PrankClient.modules.targets.allowsAttack(e)) continue;

            double d = p.squaredDistanceTo(e);
            if (d <= bestD) {
                bestD = d;
                best = le;
            }
        }
        return best;
    }

    /** Повернуть камеру к цели. */
    public static void face(ClientPlayerEntity p, Entity target) {
        Vec3d eye = p.getEyePos();
        Vec3d to = target.getBoundingBox().getCenter();
        double dx = to.x - eye.x;
        double dy = to.y - eye.y;
        double dz = to.z - eye.z;
        double flat = Math.sqrt(dx * dx + dz * dz);
        p.setYaw((float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0));
        p.setPitch((float) -Math.toDegrees(Math.atan2(dy, flat)));
    }
}
