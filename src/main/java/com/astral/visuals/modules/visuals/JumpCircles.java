package com.astral.visuals.modules.visuals;

import com.astral.visuals.core.Category;
import com.astral.visuals.core.Module;
import com.astral.visuals.core.NumberSetting;
import com.astral.visuals.render.Render;
import com.mojang.blaze3d.matrix.MatrixStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.vector.Vector3d;

public class JumpCircles extends Module {
    private static final long LIFE_MS = 900;
    private final NumberSetting color = add(new NumberSetting("Цвет", 0, 360, 172));
    private final NumberSetting size = add(new NumberSetting("Радиус", 0.5f, 3, 1.4f));
    private final List<Ring> rings = new ArrayList<>();
    private boolean wasOnGround;
    private Vector3d lastPos;

    private static class Ring {
        final Vector3d pos;
        final long born = System.currentTimeMillis();

        Ring(Vector3d pos) {
            this.pos = pos;
        }
    }

    public JumpCircles() {
        super("JumpCircles", "Кольца при прыжке", Category.VISUALS);
    }

    @Override
    public void onTick() {
        boolean onGround = mc.player.isOnGround();
        if (wasOnGround && !onGround && lastPos != null && mc.player.getDeltaMovement().y > 0) {
            rings.add(new Ring(lastPos.add(0, 0.02, 0)));
        }
        wasOnGround = onGround;
        lastPos = mc.player.position();
    }

    @Override
    public void onDisable() {
        rings.clear();
        lastPos = null;
    }

    @Override
    public void onRenderWorld(MatrixStack ms) {
        long now = System.currentTimeMillis();
        rings.removeIf(r -> now - r.born > LIFE_MS);
        if (rings.isEmpty()) return;
        Render.begin(true);
        for (Ring r : rings) {
            float age = (now - r.born) / (float) LIFE_MS;
            Render.ring(ms.last().pose(), r.pos, size.value * (1 - (1 - age) * (1 - age)), 0.16f,
                    Render.hue(color.value), (int) (220 * (1 - age)));
        }
        Render.end();
    }
}
