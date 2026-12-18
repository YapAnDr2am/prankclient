package com.prankclient.module;

import com.prankclient.util.Fx;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

import java.util.concurrent.ThreadLocalRandom;

/** След из частиц за игроком при движении. */
public class Trail extends Module {
    private final ModeSetting type = mode("Particle", 3, Fx.NAMES);
    private final NumberSetting count = number("Count", 2, 1, 8, 1);

    public Trail() {
        super("Trail", "След из частиц за тобой", Category.VISUAL);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null) return;
        Vec3d v = p.getVelocity();
        if (v.x * v.x + v.z * v.z < 0.0025) return;
        ThreadLocalRandom r = ThreadLocalRandom.current();
        int n = Fx.scale((int) count.get());
        for (int i = 0; i < n; i++) {
            Fx.spawn(mc, type.index(), p.getX() + r.nextDouble(-0.2, 0.2), p.getY() + 0.05, p.getZ() + r.nextDouble(-0.2, 0.2),
                    r.nextDouble(-0.02, 0.02), r.nextDouble(0, 0.04), r.nextDouble(-0.02, 0.02));
        }
    }
}
