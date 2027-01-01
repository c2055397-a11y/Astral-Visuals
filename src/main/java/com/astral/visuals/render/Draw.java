package com.astral.visuals.render;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.AbstractGui;

/** 2D: стеклянные панели и значок. */
public final class Draw {
    public static final int GLASS = 0xD00D131B;
    public static final int WINDOW = 0xEE0B1017;
    public static final int CARD = 0x2EFFFFFF;
    public static final int BORDER = 0x30FFFFFF;
    public static final int ACCENT = 0xFF2DD4BF;
    public static final int TEXT = 0xFFE8F1F5;
    public static final int MUTED = 0xFF8695A3;
    public static final int OFF = 0xFF2B3744;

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

    /** Тёмное стекло: мягкое неоновое свечение, тонкая рамка, заливка. */
    public static void glass(MatrixStack ms, int x, int y, int w, int h, int r) {
        round(ms, x - 2, y - 2, w + 4, h + 4, r + 2, 0x142DD4BF);
        round(ms, x - 1, y - 1, w + 2, h + 2, r + 1, BORDER);
        round(ms, x, y, w, h, r, GLASS);
    }

    public static void star(MatrixStack ms, int x, int y, int color) {
        int[] half = {0, 0, 1, 2, 4, 2, 1, 0, 0};
        for (int i = 0; i < half.length; i++) {
            AbstractGui.fill(ms, x + 4 - half[i], y + i, x + 5 + half[i], y + i + 1, color);
        }
    }
}
