package com.astral.visuals;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.text.StringTextComponent;

/** Перетаскивание элементов HUD. Сами элементы рисует Events, здесь только рамки. */
public class HudEditor extends Screen {
    private Module dragging;
    private int offsetX, offsetY;

    public HudEditor() {
        super(new StringTextComponent("HUD"));
    }

    @Override
    public void render(MatrixStack ms, int mouseX, int mouseY, float partial) {
        for (Module m : Modules.ALL) {
            if (!m.enabled || m.width == 0) continue;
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
        for (Module m : Modules.ALL) {
            if (!m.enabled || m.width == 0) continue;
            if (mx >= m.x && mx < m.x + m.width && my >= m.y && my < m.y + m.height) {
                if (button == 1) {
                    m.x = m.defaultX;
                    m.y = m.defaultY;
                } else {
                    dragging = m;
                    offsetX = (int) mx - m.x;
                    offsetY = (int) my - m.y;
                }
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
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
        Modules.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
