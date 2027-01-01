package com.astral.visuals.modules.visuals;

import com.astral.visuals.core.Category;
import com.astral.visuals.core.Module;
import com.astral.visuals.core.NumberSetting;

public class Atmosphere extends Module {
    private final NumberSetting hour = add(new NumberSetting("Час", 0, 23.9f, 18));

    public Atmosphere() {
        super("Atmosphere", "Своё время суток (видно только тебе)", Category.VISUALS);
    }

    @Override
    public void onTick() {
        apply();
    }

    @Override
    public void onFrame() {
        apply();
    }

    private void apply() {
        // 0 тиков в игре — это 6 утра
        if (mc.level != null) mc.level.setDayTime((long) (((hour.value + 18) % 24) * 1000));
    }
}
