package com.astral.visuals.core;


public class ModeSetting extends Setting {
    private final String[] modes;
    private int index;

    public ModeSetting(String name, String... modes) {
        super(name);
        this.modes = modes;
    }

    public String get() {
        return modes[index];
    }

    public void next() {
        index = (index + 1) % modes.length;
    }

    @Override
    public String save() {
        return get();
    }

    @Override
    public void load(String s) {
        for (int i = 0; i < modes.length; i++) {
            if (modes[i].equals(s)) index = i;
        }
    }
}
