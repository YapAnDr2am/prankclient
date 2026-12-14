package com.prankclient.module;

public enum Category {
    FIGHT("Fight"),
    MOVEMENT("Movement"),
    RENDER("Render"),
    WORLD("World"),
    PLAYER("Player"),
    MISC("Misc");

    public final String label;

    Category(String label) {
        this.label = label;
    }
}
