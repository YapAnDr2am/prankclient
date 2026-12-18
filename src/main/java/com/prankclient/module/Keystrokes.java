package com.prankclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;

import java.util.ArrayDeque;
import java.util.Deque;

/** HUD: клавиши WASD, пробел и кнопки мыши с подсветкой и счётчиком CPS (кликов в секунду). */
public class Keystrokes extends Module {
    public final BoolSetting space = bool("Space", true);
    public final BoolSetting mouse = bool("Mouse", true);

    private final Deque<Long> left = new ArrayDeque<>();
    private final Deque<Long> right = new ArrayDeque<>();
    private boolean lastL, lastR;

    public Keystrokes() {
        super("Keystrokes", "Клавиши WASD и мышь с подсветкой и счётчиком CPS", Category.HUD);
        hideInList = true;
    }

    private static int count(Deque<Long> d) {
        long now = System.currentTimeMillis();
        while (!d.isEmpty() && now - d.peekFirst() > 1000) d.pollFirst();
        return d.size();
    }

    public int cpsL() {
        return count(left);
    }

    public int cpsR() {
        return count(right);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        GameOptions o = mc.options;
        long now = System.currentTimeMillis();
        boolean l = o.attackKey.isPressed();
        boolean r = o.useKey.isPressed();
        if (l && !lastL) left.addLast(now);
        if (r && !lastR) right.addLast(now);
        lastL = l;
        lastR = r;
    }
}
