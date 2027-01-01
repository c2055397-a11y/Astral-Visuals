package com.astral.visuals.modules.visuals;

import com.astral.visuals.core.BoolSetting;
import com.astral.visuals.core.Category;
import com.astral.visuals.core.Module;
import com.astral.visuals.core.NumberSetting;
import com.astral.visuals.render.Render;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.vector.Matrix4f;
import org.lwjgl.opengl.GL11;

public class BlockOverlay extends Module {
    private final BoolSetting outline = add(new BoolSetting("Контур", true));
    private final BoolSetting fill = add(new BoolSetting("Заливка", true));
    private final NumberSetting color = add(new NumberSetting("Цвет", 0, 360, 172));
    private final NumberSetting alpha = add(new NumberSetting("Непрозрачн.", 0.1f, 0.8f, 0.3f));
    private final NumberSetting line = add(new NumberSetting("Толщина", 1, 6, 2));

    public BlockOverlay() {
        super("BlockOverlay", "Подсветка блока под прицелом", Category.VISUALS);
    }

    @Override
    public void onRenderWorld(MatrixStack ms) {
        if (mc.options.hideGui || mc.hitResult == null || mc.hitResult.getType() != RayTraceResult.Type.BLOCK) return;
        BlockPos pos = ((BlockRayTraceResult) mc.hitResult).getBlockPos();
        VoxelShape shape = mc.level.getBlockState(pos).getShape(mc.level, pos);
        if (shape.isEmpty()) return;
        AxisAlignedBB a = shape.bounds().move(pos).inflate(0.003);
        Matrix4f m = ms.last().pose();
        Color c = Render.hue(color.value);
        double[] x = {a.minX, a.maxX}, y = {a.minY, a.maxY}, z = {a.minZ, a.maxZ};

        Render.begin(false);
        if (fill.value) {
            int al = (int) (alpha.value * 255);
            int[][] quad = {{0, 0}, {1, 0}, {1, 1}, {0, 1}};
            BufferBuilder b = Render.start(GL11.GL_QUADS);
            for (int side = 0; side < 2; side++) {
                for (int[] q : quad) Render.vertex(b, m, x[q[0]], y[side], z[q[1]], c, al);
                for (int[] q : quad) Render.vertex(b, m, x[side], y[q[0]], z[q[1]], c, al);
                for (int[] q : quad) Render.vertex(b, m, x[q[0]], y[q[1]], z[side], c, al);
            }
            Render.finish();
        }
        if (outline.value) {
            RenderSystem.lineWidth(line.value);
            BufferBuilder b = Render.start(GL11.GL_LINES);
            for (int i = 0; i < 2; i++) {
                for (int j = 0; j < 2; j++) {
                    Render.vertex(b, m, x[0], y[i], z[j], c, 255);
                    Render.vertex(b, m, x[1], y[i], z[j], c, 255);
                    Render.vertex(b, m, x[i], y[0], z[j], c, 255);
                    Render.vertex(b, m, x[i], y[1], z[j], c, 255);
                    Render.vertex(b, m, x[i], y[j], z[0], c, 255);
                    Render.vertex(b, m, x[i], y[j], z[1], c, 255);
                }
            }
            Render.finish();
        }
        Render.end();
    }
}
