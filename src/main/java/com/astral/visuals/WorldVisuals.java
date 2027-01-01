package com.astral.visuals;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.client.event.DrawHighlightEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.lwjgl.opengl.GL11;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/** Всё, что рисуется в мире: блок под прицелом, кольца прыжка, метка цели. */
public class WorldVisuals {
    private static final long JUMP_MS = 900, TARGET_MS = 3000;

    private static class Ring {
        final Vector3d pos;
        final long born = System.currentTimeMillis();

        Ring(Vector3d pos) {
            this.pos = pos;
        }
    }

    private final Minecraft mc = Minecraft.getInstance();
    private final List<Ring> rings = new ArrayList<>();
    private boolean wasOnGround;
    private Vector3d lastPos;
    private LivingEntity target;
    private long hitAt;

    // ---------- Atmosphere ----------

    private void applyTime() {
        if (!Modules.ATMOSPHERE.enabled || mc.level == null) return;
        // 0 тиков в игре — это 6 утра
        mc.level.setDayTime((long) (((Modules.HOUR.value + 18) % 24) * 1000));
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) applyTime();
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (mc.player == null) {
            rings.clear();
            target = null;
            lastPos = null;
            return;
        }
        applyTime();
        boolean onGround = mc.player.isOnGround();
        if (Modules.JUMP.enabled && wasOnGround && !onGround && lastPos != null
                && mc.player.getDeltaMovement().y > 0) {
            rings.add(new Ring(lastPos));
        }
        wasOnGround = onGround;
        lastPos = mc.player.position();
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        if (event.getPlayer() == mc.player && event.getTarget() instanceof LivingEntity) {
            target = (LivingEntity) event.getTarget();
            hitAt = System.currentTimeMillis();
        }
    }

    // ---------- Block Overlay ----------

    @SubscribeEvent
    public void onHighlight(DrawHighlightEvent.HighlightBlock event) {
        if (!Modules.BLOCK.enabled || mc.level == null) return;
        BlockPos pos = event.getTarget().getBlockPos();
        VoxelShape shape = mc.level.getBlockState(pos).getShape(mc.level, pos);
        if (shape.isEmpty()) return;
        event.setCanceled(true);

        Vector3d cam = event.getInfo().getPosition();
        AxisAlignedBB box = shape.bounds().move(pos).inflate(0.003).move(-cam.x, -cam.y, -cam.z);
        Matrix4f m = event.getMatrix().last().pose();
        Color c = color(Modules.BLOCK_HUE.value);

        begin();
        if (Modules.BLOCK_FILL.value) fillBox(m, box, c, (int) (Modules.BLOCK_ALPHA.value * 255));
        if (Modules.BLOCK_OUTLINE.value) {
            RenderSystem.lineWidth(Modules.BLOCK_WIDTH.value);
            outlineBox(m, box, c);
        }
        end();
    }

    // ---------- Jump Circles и Target ESP ----------

    @SubscribeEvent
    public void onWorld(RenderWorldLastEvent event) {
        if (mc.player == null) return;
        long now = System.currentTimeMillis();
        rings.removeIf(r -> now - r.born > JUMP_MS);

        MatrixStack ms = event.getMatrixStack();
        Vector3d cam = mc.gameRenderer.getMainCamera().getPosition();
        ms.pushPose();
        ms.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f m = ms.last().pose();
        begin();

        if (Modules.JUMP.enabled) {
            Color c = color(Modules.JUMP_HUE.value);
            for (Ring ring : rings) {
                float age = (now - ring.born) / (float) JUMP_MS;
                float radius = Modules.JUMP_SIZE.value * (1 - (1 - age) * (1 - age));
                drawRing(m, ring.pos.x, ring.pos.y + 0.02, ring.pos.z, radius, 0.16f, c, (int) (220 * (1 - age)));
            }
        }

        if (Modules.TARGET.enabled && target != null) {
            if (!target.isAlive() || now - hitAt > TARGET_MS) {
                target = null;
            } else if (mc.player.canSee(target)) {
                float pt = event.getPartialTicks();
                double x = target.xOld + (target.getX() - target.xOld) * pt;
                double y = target.yOld + (target.getY() - target.yOld) * pt;
                double z = target.zOld + (target.getZ() - target.zOld) * pt;
                double wave = (Math.sin(now / 300.0) + 1) / 2 * target.getBbHeight();
                float radius = target.getBbWidth() * 0.9f;
                Color c = color(Modules.TARGET_HUE.value);
                drawRing(m, x, y + wave, z, radius, 0.08f, c, 230);
                drawRing(m, x, y + target.getBbHeight() - wave, z, radius, 0.08f, c, 130);
            }
        }

        end();
        ms.popPose();
    }

    // ---------- рисование ----------

    private static Color color(float hue) {
        return Color.getHSBColor(hue / 360f, 0.8f, 1f);
    }

    private static void begin() {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableTexture();
        RenderSystem.disableAlphaTest();
        RenderSystem.disableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.shadeModel(GL11.GL_SMOOTH);
    }

    private static void end() {
        RenderSystem.shadeModel(GL11.GL_FLAT);
        RenderSystem.lineWidth(1);
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.enableAlphaTest();
        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
    }

    private static void vertex(BufferBuilder b, Matrix4f m, double x, double y, double z, Color c, int alpha) {
        b.vertex(m, (float) x, (float) y, (float) z).color(c.getRed(), c.getGreen(), c.getBlue(), alpha).endVertex();
    }

    /** Плоское кольцо: яркий внешний край, прозрачный внутренний. */
    private static void drawRing(Matrix4f m, double x, double y, double z, float radius, float width, Color c, int alpha) {
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuilder();
        b.begin(GL11.GL_TRIANGLE_STRIP, DefaultVertexFormats.POSITION_COLOR);
        float inner = Math.max(0, radius - width);
        for (int i = 0; i <= 64; i++) {
            double a = Math.PI * 2 * i / 64;
            vertex(b, m, x + Math.cos(a) * radius, y, z + Math.sin(a) * radius, c, alpha);
            vertex(b, m, x + Math.cos(a) * inner, y, z + Math.sin(a) * inner, c, 0);
        }
        t.end();
    }

    private static void fillBox(Matrix4f m, AxisAlignedBB a, Color c, int alpha) {
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuilder();
        b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        double[] x = {a.minX, a.maxX}, y = {a.minY, a.maxY}, z = {a.minZ, a.maxZ};
        int[][] quad = {{0, 0}, {1, 0}, {1, 1}, {0, 1}};
        for (int side = 0; side < 2; side++) {
            for (int[] q : quad) vertex(b, m, x[q[0]], y[side], z[q[1]], c, alpha);
            for (int[] q : quad) vertex(b, m, x[side], y[q[0]], z[q[1]], c, alpha);
            for (int[] q : quad) vertex(b, m, x[q[0]], y[q[1]], z[side], c, alpha);
        }
        t.end();
    }

    private static void outlineBox(Matrix4f m, AxisAlignedBB a, Color c) {
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuilder();
        b.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);
        double[] x = {a.minX, a.maxX}, y = {a.minY, a.maxY}, z = {a.minZ, a.maxZ};
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                vertex(b, m, x[0], y[i], z[j], c, 255);
                vertex(b, m, x[1], y[i], z[j], c, 255);
                vertex(b, m, x[i], y[0], z[j], c, 255);
                vertex(b, m, x[i], y[1], z[j], c, 255);
                vertex(b, m, x[i], y[j], z[0], c, 255);
                vertex(b, m, x[i], y[j], z[1], c, 255);
            }
        }
        t.end();
    }
}
