package com.prankclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

/** След твоего пути линией на экране (рисуется в gui/Overlay). */
public class Breadcrumbs extends Module {
    public final NumberSetting length = number("Length", 150, 50, 400, 25);
    public final NumberSetting interval = number("Interval", 3, 1, 10, 1);
    public final List<Vec3d> points = new ArrayList<>();

    private Object lastWorld;
    private int ticks;

    public Breadcrumbs() {
        super("Breadcrumbs", "Рисует линию твоего пройденного пути", Category.RENDER);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null) return;
        if (mc.world != lastWorld) {
            points.clear();
            lastWorld = mc.world;
        }
        if (++ticks < (int) interval.get()) return;
        ticks = 0;

        Vec3d now = new Vec3d(p.getX(), p.getY() + 0.1, p.getZ());
        if (points.isEmpty() || points.get(points.size() - 1).squaredDistanceTo(now) > 0.25) points.add(now);
        while (points.size() > (int) length.get()) points.remove(0);
    }

    @Override
    protected void onDisable() {
        points.clear();
    }
}
