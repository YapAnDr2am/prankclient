package com.prankclient.module;

import com.prankclient.util.Fx;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

import java.util.ArrayList;
import java.util.List;

/** При прыжке от места отталкивания расходится кольцо из частиц. */
public class JumpCircles extends Module {
    private final ModeSetting type = mode("Particle", 6, Fx.NAMES);
    private final NumberSetting size = number("Size", 2.0, 1.0, 5.0, 0.5);
    private final List<double[]> rings = new ArrayList<>(); // {x, y, z, возраст}
    private boolean wasOnGround;

    public JumpCircles() {
        super("JumpCircles", "Кольцо из частиц при прыжке", Category.VISUAL);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null) return;

        if (wasOnGround && !p.isOnGround() && p.getVelocity().y > 0.2) {
            rings.add(new double[]{p.getX(), p.getY() + 0.05, p.getZ(), 0});
            if (rings.size() > 4) rings.remove(0);
        }
        wasOnGround = p.isOnGround();

        int life = 10;
        for (int k = rings.size() - 1; k >= 0; k--) {
            double[] r = rings.get(k);
            double radius = 0.3 + r[3] * (size.get() / life);
            int n = Fx.scale(10 + (int) (r[3] * 2));
            for (int i = 0; i < n; i++) {
                double a = i * (Math.PI * 2 / n);
                Fx.spawn(mc, type.index(), r[0] + Math.cos(a) * radius, r[1], r[2] + Math.sin(a) * radius, 0, 0.01, 0);
            }
            r[3]++;
            if (r[3] >= life) rings.remove(k);
        }
    }

    @Override
    protected void onDisable() {
        rings.clear();
    }
}
