package com.astral.visuals.core;


public enum Category {
    HUD("HUD"), VISUALS("Visuals"), MISC("Misc"), UTILS("Utils");

    public final String title;

    Category(String title) {
        this.title = title;
    }
}
