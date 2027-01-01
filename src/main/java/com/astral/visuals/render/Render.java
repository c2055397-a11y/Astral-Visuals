package com.astral.visuals.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3d;
import org.lwjgl.opengl.GL11;

/** Общий помощник для цветных фигур. Всегда парой: begin() ... end(). */
public final class Render {
    /** glow = true — аддитивное смешивание (неон). */
    public static void begin(boolean glow) {
        RenderSystem.enableBlend();
        if (glow) RenderSystem.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        else RenderSystem.defaultBlendFunc();
        RenderSystem.disableTexture();
        RenderSystem.disableAlphaTest();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        RenderSystem.shadeModel(GL11.GL_SMOOTH);
    }

    public static void end() {
        RenderSystem.shadeModel(GL11.GL_FLAT);
        RenderSystem.lineWidth(1);
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.enableAlphaTest();
        RenderSystem.enableTexture();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    /** После исключения посреди рисования. */
    public static void recover() {
        BufferBuilder b = Tessellator.getInstance().getBuilder();
        if (b.building()) b.end();
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        end();
    }

    public static BufferBuilder start(int mode) {
        BufferBuilder b = Tessellator.getInstance().getBuilder();
        b.begin(mode, DefaultVertexFormats.POSITION_COLOR);
        return b;
    }

    public static void finish() {
        Tessellator.getInstance().end();
    }

    public static void vertex(BufferBuilder b, Matrix4f m, double x, double y, double z, Color c, int alpha) {
        b.vertex(m, (float) x, (float) y, (float) z).color(c.getRed(), c.getGreen(), c.getBlue(), alpha).endVertex();
    }

    public static Color hue(float degrees) {
        return Color.getHSBColor(degrees / 360f, 0.8f, 1f);
    }

    public static void ring(Matrix4f m, Vector3d p, float radius, float width, Color c, int alpha) {
        BufferBuilder b = start(GL11.GL_TRIANGLE_STRIP);
        float inner = Math.max(0, radius - width);
        for (int i = 0; i <= 64; i++) {
            double a = Math.PI * 2 * i / 64;
            vertex(b, m, p.x + Math.cos(a) * radius, p.y, p.z + Math.sin(a) * radius, c, alpha);
            vertex(b, m, p.x + Math.cos(a) * inner, p.y, p.z + Math.sin(a) * inner, c, 0);
        }
        finish();
    }

    /** Положение существа между тиками, чтобы эффекты не дёргались. */
    public static Vector3d smoothPos(LivingEntity e, float partial) {
        return new Vector3d(e.xOld + (e.getX() - e.xOld) * partial,
                e.yOld + (e.getY() - e.yOld) * partial,
                e.zOld + (e.getZ() - e.zOld) * partial);
    }
}
