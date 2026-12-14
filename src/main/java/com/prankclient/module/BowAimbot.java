package com.prankclient.module;

import com.prankclient.util.TargetUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;

/** Наводит лук/арбалет на ближайшую цель с учётом гравитации и движения цели. */
public class BowAimbot extends Module {
    private final NumberSetting range = number("Range", 50, 10, 100, 5);
    private final BoolSetting players = bool("Players", true);
    private final BoolSetting mobs = bool("Mobs", false);
    private final BoolSetting predict = bool("Predict", true);

    private final Map<Integer, Vec3d> last = new HashMap<>();

    public BowAimbot() {
        super("BowAimbot", "Автонаведение лука с упреждением", Category.FIGHT);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null) return;

        // скорости целей за тик
        Map<Integer, Vec3d> vel = new HashMap<>();
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity)) continue;
            Vec3d now = new Vec3d(e.getX(), e.getY(), e.getZ());
            Vec3d prev = last.get(e.getId());
            if (prev != null) vel.put(e.getId(), now.subtract(prev));
            last.put(e.getId(), now);
        }
        if (last.size() > 400) last.clear();

        ItemStack held = p.getMainHandStack();
        boolean bow = held.isOf(Items.BOW) && p.isUsingItem();
        boolean crossbow = held.isOf(Items.CROSSBOW) && mc.options.useKey.isPressed();
        if (!bow && !crossbow) return;

        LivingEntity target = TargetUtil.nearest(mc, range.get(), players.get(), mobs.get(), false);
        if (target == null) return;

        double speed;
        if (bow) {
            double pull = p.getItemUseTime() / 20.0;
            pull = (pull * pull + pull * 2.0) / 3.0;
            pull = Math.min(1.0, pull);
            if (pull < 0.3) return;
            speed = pull * 3.0;
        } else {
            speed = 3.15;
        }

        Vec3d eye = p.getEyePos();
        Vec3d aim = new Vec3d(target.getX(), target.getY() + target.getHeight() * 0.65, target.getZ());
        Vec3d v = vel.getOrDefault(target.getId(), Vec3d.ZERO);

        double yaw = 0;
        double pitch = 0;
        double ticks = 0;
        for (int pass = 0; pass < 2; pass++) {
            Vec3d a = aim;
            if (predict.get() && pass > 0) a = aim.add(v.multiply(ticks));
            double dx = a.x - eye.x;
            double dz = a.z - eye.z;
            double dy = a.y - eye.y;
            double dist = Math.sqrt(dx * dx + dz * dz);

            double bestErr = Double.MAX_VALUE;
            double bestTheta = 0;
            double bestTicks = dist / Math.max(0.1, speed);
            for (double theta = -85; theta <= 85; theta += 0.25) {
                double rad = Math.toRadians(theta);
                double vx = speed * Math.cos(rad);
                double vy = speed * Math.sin(rad);
                double x = 0;
                double y = 0;
                for (int t = 1; t <= 160; t++) {
                    x += vx;
                    y += vy;
                    vx *= 0.99;
                    vy = vy * 0.99 - 0.05;
                    if (x >= dist) {
                        double err = Math.abs(y - dy);
                        if (err < bestErr) {
                            bestErr = err;
                            bestTheta = theta;
                            bestTicks = t;
                        }
                        break;
                    }
                }
            }
            yaw = Math.toDegrees(Math.atan2(dz, dx)) - 90.0;
            pitch = -bestTheta;
            ticks = bestTicks;
        }

        p.setYaw((float) yaw);
        p.setPitch((float) pitch);
    }
}
