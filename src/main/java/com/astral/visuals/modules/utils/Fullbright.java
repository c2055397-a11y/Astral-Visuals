package com.astral.visuals.modules.utils;

import com.astral.visuals.core.Category;
import com.astral.visuals.core.Module;
import com.astral.visuals.core.ModuleManager;
import java.util.Properties;

public class Fullbright extends Module {
    private double saved = -1;

    public Fullbright() {
        super("Fullbright", "Полная яркость", Category.UTILS);
    }

    @Override
    public void onTick() {
        if (saved < 0) {
            saved = Math.min(1.0, mc.options.gamma);
            ModuleManager.save();
        }
        mc.options.gamma = 15.0;
    }

    @Override
    public void onDisable() {
        if (saved >= 0) mc.options.gamma = saved;
        saved = -1;
    }

    @Override
    public void save(Properties p) {
        p.setProperty(name + ".saved", String.valueOf(saved));
    }

    @Override
    public void load(Properties p) {
        saved = Double.parseDouble(p.getProperty(name + ".saved", "-1"));
    }
}
