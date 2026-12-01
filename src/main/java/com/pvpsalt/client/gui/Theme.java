package com.pvpsalt.client.gui;

public final class Theme {
    public static final String[] NAMES = {"Purple", "Blue", "Green", "Red", "Orange", "Pink", "Gold"};
    public static final int[] COLORS = {0xFF8B5CF6, 0xFF3B82F6, 0xFF22C55E, 0xFFEF4444, 0xFFF97316, 0xFFEC4899, 0xFFF2C46D};
    public static final int GOLD = 6;
    public static int index = GOLD;
    public static boolean showDesc = true;
    public static boolean dim = true;
    public static boolean grid = true;

    private Theme() {}

    public static int accent() { return COLORS[Math.max(0, Math.min(index, COLORS.length - 1))]; }
}
