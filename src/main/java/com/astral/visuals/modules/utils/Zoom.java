package com.astral.visuals.modules.utils;

import com.astral.visuals.core.Category;
import com.astral.visuals.core.Module;
import com.astral.visuals.core.NumberSetting;

public class Zoom extends Module {
    public final NumberSetting power = add(new NumberSetting("Сила", 2, 8, 4));

    public Zoom() {
        super("Zoom", "Приближение на клавишу C", Category.UTILS);
    }
}
