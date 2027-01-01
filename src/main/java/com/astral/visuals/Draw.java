package com.astral.visuals;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.AbstractGui;

public final class Draw {
    public static final int BG = 0xF00B1118;
    public static final int CARD = 0xFF141D27;
    public static final int ACCENT = 0xFF2DD4BF;
    public static final int TEXT = 0xFFE8F1F5;
    public static final int MUTED = 0xFF7D8B99;
    public static final int OFF = 0xFF2B3744;

    /** Прямоугольник со скруглёнными углами. */
    public static void round(MatrixStack ms, int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        AbstractGui.fill(ms, x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = r - (int) Math.round(Math.sqrt(r * r - dy * dy));
            AbstractGui.fill(ms, x + inset, y + i, x + w - inset, y + i + 1, color);
            AbstractGui.fill(ms, x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
    }

    /** Значок Astral: четырёхлучевая звезда 9x9. */
    public static void star(MatrixStack ms, int x, int y, int color) {
        int[] half = {0, 0, 1, 2, 4, 2, 1, 0, 0};
        for (int i = 0; i < half.length; i++) {
            AbstractGui.fill(ms, x + 4 - half[i], y + i, x + 5 + half[i], y + i + 1, color);
        }
    }
}
