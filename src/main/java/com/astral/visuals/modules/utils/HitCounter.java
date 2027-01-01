package com.astral.visuals.modules.utils;

import com.astral.visuals.core.Category;
import com.astral.visuals.core.Module;
import com.astral.visuals.core.NumberSetting;
import com.astral.visuals.render.Draw;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.entity.LivingEntity;

public class HitCounter extends Module {
    private final NumberSetting reset = add(new NumberSetting("Сброс, сек", 1, 10, 3));
    private int combo;
    private long lastHit;

    public HitCounter() {
        super("HitCounter", "Счётчик серии ударов", Category.UTILS);
    }

    @Override
    public void onAttack(LivingEntity e) {
        combo++;
        lastHit = System.currentTimeMillis();
    }

    @Override
    public void onRenderHud(MatrixStack ms) {
        if (combo == 0) return;
        if (System.currentTimeMillis() - lastHit > reset.value * 1000) {
            combo = 0;
            return;
        }
        String text = "x" + combo;
        int cx = mc.getWindow().getGuiScaledWidth() / 2 + 14;
        int cy = mc.getWindow().getGuiScaledHeight() / 2 + 8;
        Draw.glass(ms, cx, cy, mc.font.width(text) + 10, 15, 5);
        mc.font.draw(ms, text, cx + 5, cy + 4, Draw.ACCENT);
    }

    @Override
    public void onDisable() {
        combo = 0;
    }
}
