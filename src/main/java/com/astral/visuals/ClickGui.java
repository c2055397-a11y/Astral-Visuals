package com.astral.visuals;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.text.StringTextComponent;
import org.lwjgl.opengl.GL11;

/** Меню: категории слева, карточки функций справа. ПКМ по карточке открывает настройки. */
public class ClickGui extends Screen {
    private static final int W = 320, H = 200, SIDE = 90;
    private static final int CARD_H = 24, ROW_H = 18;
    private static String category = "HUD";

    private Module.Slider dragging;
    private int scroll;
    private final long opened = System.currentTimeMillis();
    private long lastFrame = System.currentTimeMillis();

    public ClickGui() {
        super(new StringTextComponent("Astral Visuals"));
    }

    private int left() { return (width - W) / 2; }
    private int top() {
        float t = Math.min(1, (System.currentTimeMillis() - opened) / 180f);
        return (height - H) / 2 + Math.round(16 * (1 - t) * (1 - t));
    }
    private int cardX() { return left() + SIDE + 8; }
    private int cardW() { return W - SIDE - 16; }

    private static int heightOf(Module m) {
        return CARD_H + (m.expanded ? (m.toggles.size() + m.sliders.size()) * ROW_H : 0);
    }

    @Override
    public void render(MatrixStack ms, int mouseX, int mouseY, float partial) {
        renderBackground(ms);
        long now = System.currentTimeMillis();
        float step = Math.min(1, (now - lastFrame) / 120f);
        lastFrame = now;
        for (Module m : Modules.ALL) {
            m.anim += ((m.enabled ? 1 : 0) - m.anim) * step;
        }
        int x = left(), y = top();
        Draw.round(ms, x, y, W, H, 10, Draw.BG);
        Draw.star(ms, x + 10, y + 11, Draw.ACCENT);
        font.draw(ms, "Astral", x + 23, y + 12, Draw.TEXT);

        int cy = y + 34;
        for (String c : Modules.CATEGORIES) {
            boolean active = c.equals(category);
            if (active) {
                Draw.round(ms, x + 6, cy, SIDE - 12, 20, 5, Draw.CARD);
                Draw.round(ms, x + 6, cy + 4, 2, 12, 1, Draw.ACCENT);
            }
            font.draw(ms, c, x + 16, cy + 6, active ? Draw.TEXT : Draw.MUTED);
            cy += 24;
        }

        scroll = Math.max(0, Math.min(scroll, maxScroll()));
        double scale = minecraft.getWindow().getGuiScale();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor((int) (cardX() * scale), (int) (minecraft.getWindow().getHeight() - (y + H - 10) * scale),
                (int) (cardW() * scale), (int) ((H - 20) * scale));
        int my = y + 10 - scroll;
        for (Module m : Modules.ALL) {
            if (!m.category.equals(category)) continue;
            Draw.round(ms, cardX(), my, cardW(), heightOf(m), 6, Draw.CARD);
            font.draw(ms, m.name, cardX() + 10, my + 8, m.enabled ? Draw.TEXT : Draw.MUTED);
            drawSwitch(ms, cardX() + cardW() - 30, my + 7, m.anim);
            if (m.expanded) {
                int ry = my + CARD_H;
                for (Module.Toggle t : m.toggles) {
                    font.draw(ms, t.name, cardX() + 18, ry + 5, Draw.MUTED);
                    drawSwitch(ms, cardX() + cardW() - 30, ry + 4, t.value ? 1 : 0);
                    ry += ROW_H;
                }
                for (Module.Slider s : m.sliders) {
                    font.draw(ms, s.name + ": " + String.format("%.1f", s.value), cardX() + 18, ry + 5, Draw.MUTED);
                    int bx = cardX() + cardW() - 90;
                    int fill = Math.round(80 * (s.value - s.min) / (s.max - s.min));
                    Draw.round(ms, bx, ry + 7, 80, 4, 2, Draw.OFF);
                    Draw.round(ms, bx, ry + 7, Math.max(4, fill), 4, 2, Draw.ACCENT);
                    ry += ROW_H;
                }
            }
            my += heightOf(m) + 6;
        }
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        Draw.round(ms, x + 6, y + H - 38, SIDE - 12, 18, 5, Draw.CARD);
        font.draw(ms, "Двигать HUD", x + 12, y + H - 33, Draw.ACCENT);
        font.draw(ms, "ПКМ — настройки", x + 10, y + H - 14, Draw.MUTED);
        super.render(ms, mouseX, mouseY, partial);
    }

    private int maxScroll() {
        int total = -6;
        for (Module m : Modules.ALL) {
            if (m.category.equals(category)) total += heightOf(m) + 6;
        }
        return Math.max(0, total - (H - 20));
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) (delta * 18)));
        return true;
    }

    private void drawSwitch(MatrixStack ms, int x, int y, float on) {
        Draw.round(ms, x, y, 20, 10, 5, on > 0.5f ? Draw.ACCENT : Draw.OFF);
        Draw.round(ms, x + 1 + Math.round(10 * on), y + 1, 8, 8, 4, Draw.TEXT);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (inside(mx, my, left() + 6, top() + H - 38, SIDE - 12, 18)) {
            minecraft.setScreen(new HudEditor());
            return true;
        }
        int cy = top() + 34;
        for (String c : Modules.CATEGORIES) {
            if (inside(mx, my, left() + 6, cy, SIDE - 12, 20)) {
                category = c;
                scroll = 0;
                return true;
            }
            cy += 24;
        }
        if (!inside(mx, my, cardX(), top() + 10, cardW(), H - 20)) return super.mouseClicked(mx, my, button);
        int y = top() + 10 - scroll;
        for (Module m : Modules.ALL) {
            if (!m.category.equals(category)) continue;
            if (inside(mx, my, cardX(), y, cardW(), CARD_H)) {
                if (button == 0) m.enabled = !m.enabled;
                if (button == 1) m.expanded = !m.expanded && !(m.toggles.isEmpty() && m.sliders.isEmpty());
                return true;
            }
            if (m.expanded && button == 0) {
                int ry = y + CARD_H;
                for (Module.Toggle t : m.toggles) {
                    if (inside(mx, my, cardX(), ry, cardW(), ROW_H)) {
                        t.value = !t.value;
                        return true;
                    }
                    ry += ROW_H;
                }
                for (Module.Slider s : m.sliders) {
                    if (inside(mx, my, cardX(), ry, cardW(), ROW_H)) {
                        dragging = s;
                        drag(mx);
                        return true;
                    }
                    ry += ROW_H;
                }
            }
            y += heightOf(m) + 6;
        }
        return super.mouseClicked(mx, my, button);
    }

    private void drag(double mx) {
        float part = (float) ((mx - (cardX() + cardW() - 90)) / 80.0);
        part = Math.max(0, Math.min(1, part));
        dragging.value = dragging.min + part * (dragging.max - dragging.min);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging != null) {
            drag(mx);
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (AstralVisuals.MENU.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, mods);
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
