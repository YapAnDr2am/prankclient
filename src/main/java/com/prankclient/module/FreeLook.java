package com.prankclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.MathHelper;

/**
 * Камера смотрит отдельно от тела игрока: тело (и прицел/атака) остаётся повёрнуто туда,
 * где было в момент включения, а картинка на экране крутится отдельно. Экспериментально.
 */
public class FreeLook extends Module {
    private float camYaw;
    private float camPitch;

    public FreeLook() {
        super("FreeLook", "Камера смотрит отдельно от тела (экспериментально)", Category.WORLD);
        persistEnabled = false;
    }

    public float yaw() {
        return camYaw;
    }

    public float pitch() {
        return camPitch;
    }

    @Override
    protected void onEnable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        if (p != null) {
            camYaw = p.getYaw();
            camPitch = p.getPitch();
        }
    }

    /** Вызывается из миксина на Entity.changeLookDirection, вместо применения поворота к игроку. */
    public void rotate(double cursorDeltaX, double cursorDeltaY) {
        camPitch = MathHelper.clamp((float) (camPitch + cursorDeltaY * 0.15), -90f, 90f);
        camYaw += (float) (cursorDeltaX * 0.15);
    }
}
