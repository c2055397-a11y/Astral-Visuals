package com.astral.visuals.core;


public class NumberSetting extends Setting {
    public final float min, max;
    public float value;

    public NumberSetting(String name, float min, float max, float value) {
        super(name);
        this.min = min;
        this.max = max;
        this.value = value;
    }

    /** part от 0 до 1 — положение ползунка. */
    public void setPart(float part) {
        value = min + Math.max(0, Math.min(1, part)) * (max - min);
    }

    public float part() {
        return (value - min) / (max - min);
    }

    @Override
    public String save() {
        return String.valueOf(value);
    }

    @Override
    public void load(String s) {
        try {
            value = Math.max(min, Math.min(max, Float.parseFloat(s)));
        } catch (NumberFormatException ignored) {
            // оставляем значение по умолчанию
        }
    }
}
