package com.astral.visuals.core;

import java.util.Properties;

/** Элемент HUD, который можно перетаскивать. */
public abstract class HudModule extends Module {
    public int x, y, width, height;
    private final int defaultX, defaultY;

    protected HudModule(String name, String description, int x, int y) {
        super(name, description, Category.HUD);
        this.x = this.defaultX = x;
        this.y = this.defaultY = y;
    }

    public void resetPosition() {
        x = defaultX;
        y = defaultY;
    }

    /** Запоминает размер и не даёт элементу уехать за край экрана. */
    protected void place(int w, int h) {
        width = w;
        height = h;
        x = Math.max(0, Math.min(x, mc.getWindow().getGuiScaledWidth() - w));
        y = Math.max(0, Math.min(y, mc.getWindow().getGuiScaledHeight() - h));
    }

    @Override
    public void save(Properties p) {
        p.setProperty(name + ".x", String.valueOf(x));
        p.setProperty(name + ".y", String.valueOf(y));
    }

    @Override
    public void load(Properties p) {
        try {
            x = Integer.parseInt(p.getProperty(name + ".x", String.valueOf(x)));
            y = Integer.parseInt(p.getProperty(name + ".y", String.valueOf(y)));
        } catch (NumberFormatException e) {
            resetPosition();
        }
    }
}
