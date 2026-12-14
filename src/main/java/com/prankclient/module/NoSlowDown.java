package com.prankclient.module;

import com.prankclient.util.MoveUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

/** Паутина: отключается замедление в EntityMixin. Еда, лук и щит: компенсируем скорость здесь. */
public class NoSlowDown extends Module {
    private final BoolSetting items = bool("Items", true);
    private final BoolSetting web = bool("Web", true);

    public NoSlowDown() {
        super("NoSlowDown", "Нет замедления в паутине и при еде/луке", Category.MOVEMENT);
    }

    public boolean webEnabled() {
        return web.get();
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || !items.get()) return;
        if (!p.isUsingItem() || p.hasVehicle() || !p.isOnGround()) return;
        Vec3d dir = MoveUtil.inputDir(p);
        if (dir == null) return;
        Vec3d v = p.getVelocity();
        p.setVelocity(dir.x * 0.215, v.y, dir.z * 0.215);
    }
}
