package com.prankclient.util;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

public final class MoveUtil {
    private MoveUtil() {}

    /** Направление, куда игрок хочет идти (единичный вектор по XZ) или null, если стоит. */
    public static Vec3d inputDir(ClientPlayerEntity p) {
        float f = p.forwardSpeed;
        float s = p.sidewaysSpeed;
        if (f == 0 && s == 0) return null;
        double yaw = Math.toRadians(p.getYaw());
        double dx = -Math.sin(yaw) * f + Math.cos(yaw) * s;
        double dz = Math.cos(yaw) * f + Math.sin(yaw) * s;
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len == 0) return null;
        return new Vec3d(dx / len, 0, dz / len);
    }
}
