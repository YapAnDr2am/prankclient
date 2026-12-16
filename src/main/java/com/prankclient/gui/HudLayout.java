package com.prankclient.gui;

/** Положение элементов HUD (меняется в редакторе HUD, сохраняется в конфиге). */
public final class HudLayout {
    private HudLayout() {}

    public static int wmX = 4, wmY = 4;
    public static int infoX = 7, infoY = 24;
    /** Расстояние от правого края экрана до списка модулей и его высота. */
    public static int listRight = 0, listY = 4;

    /** Границы элементов, как они были нарисованы в последний раз: {x, y, ширина, высота}. */
    public static final int[][] bounds = new int[3][4];

    public static void reset() {
        wmX = 4;
        wmY = 4;
        infoX = 7;
        infoY = 24;
        listRight = 0;
        listY = 4;
    }
}
