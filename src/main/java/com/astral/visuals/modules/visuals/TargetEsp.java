package com.astral.visuals.modules.visuals;

import com.astral.visuals.core.Category;
import com.astral.visuals.core.Module;
import com.astral.visuals.core.NumberSetting;
import com.astral.visuals.render.Render;
import com.mojang.blaze3d.matrix.MatrixStack;
import java.awt.Color;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.vector.Vector3d;

public class TargetEsp extends Module {
    private final NumberSetting color = add(new NumberSetting("Цвет", 0, 360, 265));
    private LivingEntity target;
    private long hitAt;

    public TargetEsp() {
        super("TargetESP", "Кольцо на цели, сквозь стены не видно", Category.VISUALS);
    }

    @Override
    public void onAttack(LivingEntity e) {
        target = e;
        hitAt = System.currentTimeMillis();
    }

    @Override
    public void onRenderWorld(MatrixStack ms) {
        if (target == null) return;
        long now = System.currentTimeMillis();
        if (!target.isAlive() || target.level != mc.level || now - hitAt > 3000) {
            target = null;
            return;
        }
        if (target.isInvisible() || !mc.player.canSee(target)) return;
        Vector3d p = Render.smoothPos(target, mc.getFrameTime());
        double wave = (Math.sin(now / 300.0) + 1) / 2 * target.getBbHeight();
        float radius = target.getBbWidth() * 0.9f;
        Color c = Render.hue(color.value);
        Render.begin(true);
        Render.ring(ms.last().pose(), p.add(0, wave, 0), radius, 0.08f, c, 230);
        Render.ring(ms.last().pose(), p.add(0, target.getBbHeight() - wave, 0), radius, 0.08f, c, 130);
        Render.end();
    }
}
