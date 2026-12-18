package com.prankclient.module;

import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

/** Скрывает сообщения сервера со словами из списка (реклама и спам). Список: /pc chat add|remove|list. */
public class ChatFilter extends Module {
    public final BoolSetting boxes = bool("HideBoxes", false);
    public final Set<String> words = new TreeSet<>();

    public ChatFilter() {
        super("ChatFilter", "Скрывает рекламу и спам в чате по словам из списка", Category.MISC);
    }

    public boolean blocks(String text) {
        String low = text.toLowerCase(Locale.ROOT);
        for (String w : words) {
            if (!w.isEmpty() && low.contains(w)) return true;
        }
        if (boxes.get()) {
            String t = text.stripLeading();
            if (!t.isEmpty() && "╔╠╚║╦╩═".indexOf(t.charAt(0)) >= 0) return true;
        }
        return false;
    }
}
