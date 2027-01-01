package com.astral.visuals.modules.visuals;

import com.astral.visuals.core.Category;
import com.astral.visuals.core.Module;
import com.astral.visuals.core.NumberSetting;
import com.astral.visuals.render.Render;
import com.mojang.blaze3d.matrix.MatrixStack;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3d;
import org.lwjgl.opengl.GL11;

public class Trails extends Module {
    private final NumberSetting length = add(new NumberSetting("Длина", 5, 60, 25));
    private final NumberSetting color = add(new NumberSetting("Цвет", 0, 360, 190));
    private final List<Vector3d> points = new ArrayList<>();
    private Object world;

    public Trails() {
        super("Trails", "Светящаяся лента за игроком", Category.VISUALS);
    }

    @Override
    public void onTick() {
        if (world != mc.level) {
            points.clear();
            world = mc.level;
        }
        Vector3d now = mc.player.position();
        if (!points.isEmpty() && points.get(points.size() - 1).distanceToSqr(now) > 64) points.clear();
        if (points.isEmpty() || points.get(points.size() - 1).distanceToSqr(now) > 0.0025) {
            points.add(now);
        } else if (!points.isEmpty()) {
            points.remove(0); // стоим на месте — хвост тает
        }
        while (points.size() > (int) length.value) points.remove(0);
    }

    @Override
    public void onDisable() {
        points.clear();
    }

    @Override
    public void onRenderWorld(MatrixStack ms) {
        if (points.size() < 2) return;
        Matrix4f m = ms.last().pose();
        Color c = Render.hue(color.value);
        Vector3d head = Render.smoothPos(mc.player, mc.getFrameTime());
        Render.begin(true);
        BufferBuilder b = Render.start(GL11.GL_TRIANGLE_STRIP);
        for (int i = 0; i < points.size(); i++) {
            Vector3d p = i == points.size() - 1 ? head : points.get(i);
            int alpha = 150 * i / (points.size() - 1);
            Render.vertex(b, m, p.x, p.y + 0.1, p.z, c, alpha);
            Render.vertex(b, m, p.x, p.y + 0.9, p.z, c, 0);
        }
        Render.finish();
        Render.end();
    }
}
