package com.astral.visuals.modules.visuals;

import com.astral.visuals.core.Category;
import com.astral.visuals.core.ModeSetting;
import com.astral.visuals.core.Module;
import com.astral.visuals.core.NumberSetting;
import com.astral.visuals.render.Render;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3d;
import org.lwjgl.opengl.GL11;

public class KillEffect extends Module {
    private static final long LIFE_MS = 900;
    private final ModeSetting style = add(new ModeSetting("Стиль", "STAR_BURST", "SHARDS", "RING_PULSE"));
    private final NumberSetting color = add(new NumberSetting("Цвет", 0, 360, 280));
    private final List<Burst> bursts = new ArrayList<>();

    private static class Burst {
        final Vector3d pos;
        final long born = System.currentTimeMillis();
        final Vector3d[] dirs = new Vector3d[24];

        Burst(Vector3d pos, Random random) {
            this.pos = pos;
            for (int i = 0; i < dirs.length; i++) {
                dirs[i] = new Vector3d(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).normalize();
            }
        }
    }

    public KillEffect() {
        super("KillEffect", "Эффект в точке смерти цели", Category.VISUALS);
    }

    @Override
    public void onKill(LivingEntity e) {
        bursts.add(new Burst(e.position().add(0, e.getBbHeight() / 2, 0), new Random()));
    }

    @Override
    public void onDisable() {
        bursts.clear();
    }

    @Override
    public void onRenderWorld(MatrixStack ms) {
        long now = System.currentTimeMillis();
        bursts.removeIf(b -> now - b.born > LIFE_MS);
        if (bursts.isEmpty()) return;

        Matrix4f m = ms.last().pose();
        Color c = Render.hue(color.value);
        Render.begin(true);
        for (Burst burst : bursts) {
            float age = (now - burst.born) / (float) LIFE_MS;
            float ease = 1 - (1 - age) * (1 - age);
            int alpha = (int) (255 * (1 - age));
            if (style.get().equals("STAR_BURST")) {
                RenderSystem.lineWidth(2.5f);
                BufferBuilder b = Render.start(GL11.GL_LINES);
                for (Vector3d d : burst.dirs) {
                    Vector3d from = burst.pos.add(d.scale(ease * 0.9));
                    Vector3d to = burst.pos.add(d.scale(ease * 1.8));
                    Render.vertex(b, m, from.x, from.y, from.z, c, 0);
                    Render.vertex(b, m, to.x, to.y, to.z, c, alpha);
                }
                Render.finish();
            } else if (style.get().equals("SHARDS")) {
                BufferBuilder b = Render.start(GL11.GL_TRIANGLES);
                for (Vector3d d : burst.dirs) {
                    Vector3d p = burst.pos.add(d.scale(ease * 1.5)).add(0, -age * age * 0.8, 0);
                    Render.vertex(b, m, p.x, p.y + 0.14, p.z, c, alpha);
                    Render.vertex(b, m, p.x + d.z * 0.08, p.y - 0.06, p.z - d.x * 0.08, c, alpha);
                    Render.vertex(b, m, p.x - d.x * 0.1, p.y - 0.02, p.z - d.z * 0.1, c, alpha / 2);
                }
                Render.finish();
            } else {
                Render.ring(m, burst.pos, ease * 2.2f, 0.35f, c, alpha);
                Render.ring(m, burst.pos.add(0, 0.5, 0), ease * 1.4f, 0.2f, c, alpha / 2);
            }
        }
        Render.end();
    }
}
