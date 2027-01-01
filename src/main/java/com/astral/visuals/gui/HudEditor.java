package com.astral.visuals.gui;

import com.astral.visuals.core.HudModule;
import com.astral.visuals.core.Module;
import com.astral.visuals.core.ModuleManager;
import com.astral.visuals.render.Draw;
import com.mojang.blaze3d.matrix.MatrixStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.text.StringTextComponent;

/** Перетаскивание элементов HUD: сами элементы рисуют модули, здесь только рамки. */
public class HudEditor extends Screen {
    private HudModule dragging;
    private int offsetX, offsetY;

    public HudEditor() {
        super(new StringTextComponent("HUD"));
    }

    private static List<HudModule> elements() {
        List<HudModule> result = new ArrayList<>();
        for (Module m : ModuleManager.MODULES) {
            if (m instanceof HudModule && m.isEnabled() && ((HudModule) m).width > 0) result.add((HudModule) m);
        }
        return result;
    }

    @Override
    public void render(MatrixStack ms, int mouseX, int mouseY, float partial) {
        for (HudModule m : elements()) {
            int color = m == dragging ? Draw.ACCENT : Draw.MUTED;
            fill(ms, m.x - 1, m.y - 1, m.x + m.width + 1, m.y, color);
            fill(ms, m.x - 1, m.y + m.height, m.x + m.width + 1, m.y + m.height + 1, color);
            fill(ms, m.x - 1, m.y, m.x, m.y + m.height, color);
            fill(ms, m.x + m.width, m.y, m.x + m.width + 1, m.y + m.height, color);
        }
        drawCenteredString(ms, font, "Тащи мышью · ПКМ — сброс · Esc — назад", width / 2, height / 2, Draw.TEXT);
        super.render(ms, mouseX, mouseY, partial);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (HudModule m : elements()) {
            if (mx >= m.x && mx < m.x + m.width && my >= m.y && my < m.y + m.height) {
                if (button == 1) {
                    m.resetPosition();
                } else {
                    dragging = m;
                    offsetX = (int) mx - m.x;
                    offsetY = (int) my - m.y;
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging == null) return false;
        dragging.x = Math.max(0, Math.min((int) mx - offsetX, width - dragging.width));
        dragging.y = Math.max(0, Math.min((int) my - offsetY, height - dragging.height));
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        return true;
    }

    @Override
    public void onClose() {
        minecraft.setScreen(new ClickGui());
    }

    @Override
    public void removed() {
        ModuleManager.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
