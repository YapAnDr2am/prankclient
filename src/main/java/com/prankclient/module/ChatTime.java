package com.prankclient.module;

import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Добавляет время в начало каждого сообщения чата. */
public class ChatTime extends Module {
    public final BoolSetting seconds = bool("Seconds", false);

    public ChatTime() {
        super("ChatTime", "Метки времени в чате", Category.MISC);
    }

    public Text decorate(Text msg) {
        String t = LocalTime.now().format(DateTimeFormatter.ofPattern(seconds.get() ? "HH:mm:ss" : "HH:mm"));
        return Text.literal("[" + t + "] ").formatted(Formatting.GRAY).append(msg);
    }
}
