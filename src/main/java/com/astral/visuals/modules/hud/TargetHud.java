package com.astral.visuals.modules.hud;

import com.astral.visuals.core.HudModule;
import com.astral.visuals.gui.HudEditor;
import com.astral.visuals.render.Draw;
import com.mojang.blaze3d.matrix.MatrixStack;
import java.util.Locale;
import net.minecraft.entity.LivingEntity;

public class TargetHud extends HudModule {
    private static final long SHOW_MS = 4000;

    private LivingEntity target;
    private long hitAt;
    private float shownHealth;
    private long lastFrame;

    public TargetHud() {
        super("TargetHUD", "Карточка цели: HP, броня, дистанция", 200, 140);
    }

    @Override
    public void onAttack(LivingEntity e) {
        if (e != target) shownHealth = e.getHealth() / e.getMaxHealth();
        target = e;
        hitAt = System.currentTimeMillis();
    }

    @Override
    public void onRenderHud(MatrixStack ms) {
        long now = System.currentTimeMillis();
        if (target != null && (target.level != mc.level || now - hitAt > SHOW_MS)) target = null;

        LivingEntity e = target;
        // в редакторе HUD показываем себя, чтобы было что перетаскивать
        if (e == null && mc.screen instanceof HudEditor) e = mc.player;
        if (e == null || e.isInvisible() || !mc.player.canSee(e)) return;

        float health = Math.max(0, Math.min(1, e.getHealth() / e.getMaxHealth()));
        shownHealth += (health - shownHealth) * Math.min(1, (now - lastFrame) / 150f);
        lastFrame = now;

        String name = mc.font.plainSubstrByWidth(e.getName().getString(), 118);
        place(130, 44);
        Draw.glass(ms, x, y, width, height, 8);
        mc.font.draw(ms, name, x + 6, y + 6, Draw.TEXT);
        String info = String.format(Locale.ROOT, "HP %.1f  Бр %d  %.1f м",
                e.getHealth(), e.getArmorValue(), mc.player.distanceTo(e));
        mc.font.draw(ms, info, x + 6, y + 18, Draw.MUTED);
        Draw.round(ms, x + 6, y + 32, 118, 6, 3, Draw.OFF);
        int bar = Math.round(118 * Math.max(0, Math.min(1, shownHealth)));
        if (bar > 0) Draw.round(ms, x + 6, y + 32, bar, 6, 3, Draw.ACCENT);
    }
}
