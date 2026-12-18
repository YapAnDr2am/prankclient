package com.prankclient.gui;

/** Положение элементов HUD (меняется в редакторе HUD, сохраняется в конфиге). */
public final class HudLayout {
    private HudLayout() {}

    public static final int WM = 0, INFO = 1, LIST = 2, KEYS = 3, ARMOR = 4, EFFECTS = 5, STATS = 6;
    public static final int COUNT = 7;

    public static final String[] NAMES = {
            "Вотермарка", "Координаты", "Список модулей", "Клавиши", "Броня", "Эффекты", "Счётчики"
    };

    /** true: X отсчитывается от правого края экрана. */
    public static final boolean[] RIGHT = {false, false, true, false, true, true, false};

    private static final int[] DEFX = {4, 7, 0, 6, 6, 6, 6};
    private static final int[] DEFY = {4, 24, 4, 84, 150, 210, 40};

    public static final int[] X = DEFX.clone();
    public static final int[] Y = DEFY.clone();

    /** Границы элементов, как они были нарисованы в последний раз: {x, y, ширина, высота}. */
    public static final int[][] bounds = new int[COUNT][4];

    public static void reset() {
        System.arraycopy(DEFX, 0, X, 0, COUNT);
        System.arraycopy(DEFY, 0, Y, 0, COUNT);
    }

    /** Левая координата элемента с учётом привязки к правому краю. */
    public static int px(int i, int screenW, int w) {
        return RIGHT[i] ? screenW - X[i] - w : X[i];
    }

    public static void setBounds(int i, int x, int y, int w, int h) {
        bounds[i][0] = x;
        bounds[i][1] = y;
        bounds[i][2] = w;
        bounds[i][3] = h;
    }
}
