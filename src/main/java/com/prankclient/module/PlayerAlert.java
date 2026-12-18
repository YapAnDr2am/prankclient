package com.prankclient.module;

import com.prankclient.PrankClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Сообщение в чат, когда рядом появляется игрок. */
public class PlayerAlert extends Module {
    private final NumberSetting range = number("Range", 64, 16, 128, 8);
    private final BoolSetting ignoreFriends = bool("IgnoreFriends", true);
    private final Set<UUID> seen = new HashSet<>();
    private int ticks;

    public PlayerAlert() {
        super("PlayerAlert", "Сообщает, когда рядом появился игрок", Category.MISC);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) return;
        if (++ticks < 10) return;
        ticks = 0;

        Set<UUID> now = new HashSet<>();
        for (PlayerEntity e : mc.world.getPlayers()) {
            if (e == mc.player || !PrankClient.modules.targets.showInOverlay(e)) continue;
            if (ignoreFriends.get() && PrankClient.modules.targets.friends.contains(
                    e.getName().getString().toLowerCase(java.util.Locale.ROOT))) continue;
            double d = mc.player.distanceTo(e);
            if (d > range.get()) continue;
            now.add(e.getUuid());
            if (seen.add(e.getUuid())) {
                mc.player.sendMessage(Text.literal("[PrankClient] Рядом игрок: " + e.getName().getString()
                        + " (" + (int) d + " м)"), false);
            }
        }
        seen.retainAll(now);
    }

    @Override
    protected void onDisable() {
        seen.clear();
    }
}
