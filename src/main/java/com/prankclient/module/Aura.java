package com.prankclient.module;

import com.prankclient.util.Fx;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

/** Аура из частиц вокруг игрока: кольцо у ног, ореол над головой или спираль. Видишь только ты. */
public class Aura extends Module {
    private final ModeSetting shape = mode("Shape", 0, "Ring", "Halo", "Spiral");
    private final ModeSetting type = mode("Particle", 3, Fx.NAMES);
    private final NumberSetting count = number("Count", 6, 1, 20, 1);
    private final NumberSetting radius = number("Radius", 0.7, 0.3, 1.6, 0.1);
    private double angle;

    public Aura() {
        super("Aura", "Кольцо, ореол или спираль из частиц вокруг тебя", Category.VISUAL);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null) return;
        int n = Fx.scale((int) count.get());
        angle += 0.25;
        for (int i = 0; i < n; i++) {
            double a = angle + i * (Math.PI * 2 / n);
            double y;
            switch (shape.index()) {
                case 1 -> y = p.getY() + p.getHeight() + 0.25;
                case 2 -> y = p.getY() + 0.1 + (((angle * 0.15) + i / (double) n) % 1.0) * p.getHeight();
                default -> y = p.getY() + 0.1;
            }
            Fx.spawn(mc, type.index(), p.getX() + Math.cos(a) * radius.get(), y, p.getZ() + Math.sin(a) * radius.get(), 0, 0, 0);
        }
    }
}
