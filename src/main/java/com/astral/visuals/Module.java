package com.astral.visuals;

import java.util.ArrayList;
import java.util.List;

public class Module {
    public static class Toggle {
        public final String name;
        public boolean value;

        Toggle(String name, boolean value) {
            this.name = name;
            this.value = value;
        }
    }

    public static class Slider {
        public final String name;
        public final float min, max;
        public float value;

        Slider(String name, float min, float max, float value) {
            this.name = name;
            this.min = min;
            this.max = max;
            this.value = value;
        }
    }

    public final String id, name, category;
    public boolean enabled;
    public boolean expanded;
    /** Положение на экране и последний нарисованный размер (только для HUD). */
    public int x, y, width, height;
    public int defaultX, defaultY;
    /** Анимация переключателя: 0 — выключено, 1 — включено. */
    public float anim;
    public final List<Toggle> toggles = new ArrayList<>();
    public final List<Slider> sliders = new ArrayList<>();

    Module(String id, String name, String category, boolean enabled) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.enabled = enabled;
    }

    Module at(int x, int y) {
        this.x = this.defaultX = x;
        this.y = this.defaultY = y;
        return this;
    }

    Toggle toggle(String name, boolean value) {
        Toggle t = new Toggle(name, value);
        toggles.add(t);
        return t;
    }

    Slider slider(String name, float min, float max, float value) {
        Slider s = new Slider(name, min, max, value);
        sliders.add(s);
        return s;
    }
}
