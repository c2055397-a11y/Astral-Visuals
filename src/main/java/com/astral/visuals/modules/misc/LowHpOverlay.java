package com.astral.visuals.modules.misc;

import com.astral.visuals.core.Category;
import com.astral.visuals.core.Module;
import com.astral.visuals.core.NumberSetting;
import com.astral.visuals.render.Render;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.util.math.vector.Matrix4f;
import org.lwjgl.opengl.GL11;

public class LowHpOverlay extends Module {
    private final NumberSetting threshold = add(new NumberSetting("Порог HP", 2, 16, 7));
    private final NumberSetting strength = add(new NumberSetting("Сила", 0.2f, 1, 0.6f));

    public LowHpOverlay() {
        super("LowHpOverlay", "Пульсация краёв при низком HP", Category.MISC);
    }

    @Override
    public void onRenderHud(MatrixStack ms) {
        float hp = mc.player.getHealth();
        if (mc.player.isCreative() || mc.player.isSpectator() || hp <= 0 || hp > threshold.value) return;

        double pulse = 0.75 + 0.25 * Math.sin(System.currentTimeMillis() / 220.0);
        int alpha = (int) (200 * strength.value * pulse * (1 - 0.5 * hp / threshold.value));
        int w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight();
        int d = h / 4;
        Matrix4f m = ms.last().pose();
        Color red = new Color(255, 30, 60);

        // пары: точка на внешней рамке и на внутренней
        int[][] outer = {{0, 0}, {w, 0}, {w, h}, {0, h}, {0, 0}};
        int[][] inner = {{d, d}, {w - d, d}, {w - d, h - d}, {d, h - d}, {d, d}};
        Render.begin(false);
        RenderSystem.disableDepthTest();
        BufferBuilder b = Render.start(GL11.GL_TRIANGLE_STRIP);
        for (int i = 0; i < outer.length; i++) {
            Render.vertex(b, m, outer[i][0], outer[i][1], 0, red, alpha);
            Render.vertex(b, m, inner[i][0], inner[i][1], 0, red, 0);
        }
        Render.finish();
        RenderSystem.enableDepthTest();
        Render.end();
    }
}
