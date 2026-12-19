package com.prankclient.module;

import com.prankclient.util.ChatUtil;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Отправляет сообщение из своего списка по таймеру, при убийстве, при своей смерти
 * или при входе в мир. Список и триггеры настраиваются командой /pc automsg и в меню.
 */
public class AutoMessage extends Module {
    public final List<String> messages = new ArrayList<>();
    public final ModeSetting order = mode("Order", 0, "Sequential", "Random");

    public final BoolSetting onTimer = bool("OnTimer", false);
    public final NumberSetting interval = number("Interval", 60, 10, 600, 5);
    public final BoolSetting onKill = bool("OnKill", true);
    public final BoolSetting onDeath = bool("OnDeath", true);
    public final BoolSetting onJoin = bool("OnJoin", false);

    private int index;
    private int ticks;
    private boolean wasDead;
    private boolean sentJoin;

    public AutoMessage() {
        super("AutoMessage", "Шлёт сообщение из списка по таймеру, убийству, смерти или входу", Category.MISC);
    }

    @Override
    protected void onDisable() {
        sentJoin = false;
    }

    private void send(MinecraftClient mc) {
        if (messages.isEmpty() || mc.player == null) return;
        String msg;
        if (order.index() == 1) {
            msg = messages.get(ThreadLocalRandom.current().nextInt(messages.size()));
        } else {
            msg = messages.get(index % messages.size());
            index++;
        }
        ChatUtil.send(mc, msg);
    }

    public void onKill(MinecraftClient mc) {
        if (isEnabled() && onKill.get()) send(mc);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.player == null) {
            sentJoin = false;
            return;
        }
        if (onJoin.get() && !sentJoin) {
            sentJoin = true;
            send(mc);
        }

        boolean dead = mc.player.isDead();
        if (onDeath.get() && dead && !wasDead) send(mc);
        wasDead = dead;

        if (onTimer.get()) {
            if (++ticks >= (int) interval.get() * 20) {
                ticks = 0;
                send(mc);
            }
        } else {
            ticks = 0;
        }
    }
}
