package com.astral.visuals.core;


public class BoolSetting extends Setting {
    public boolean value;

    public BoolSetting(String name, boolean value) {
        super(name);
        this.value = value;
    }

    @Override
    public String save() {
        return String.valueOf(value);
    }

    @Override
    public void load(String s) {
        value = Boolean.parseBoolean(s);
    }
}
