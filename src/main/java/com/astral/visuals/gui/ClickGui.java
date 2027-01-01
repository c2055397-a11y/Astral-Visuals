package com.astral.visuals.gui;

import com.astral.visuals.AstralVisuals;
import com.astral.visuals.core.BoolSetting;
import com.astral.visuals.core.Category;
import com.astral.visuals.core.ModeSetting;
import com.astral.visuals.core.Module;
import com.astral.visuals.core.ModuleManager;
import com.astral.visuals.core.NumberSetting;
import com.astral.visuals.core.Setting;
import com.astral.visuals.render.Draw;
import com.mojang.blaze3d.matrix.MatrixStack;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.text.StringTextComponent;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL11;

/** Окно: категории слева, поиск сверху, карточки модулей с тумблерами. */
public class ClickGui extends Screen {
    private static final int W = 360, H = 226, SIDE = 92, CARD_H = 28, ROW_H = 18;
    private static Category category = Category.HUD;

    private final long opened = System.currentTimeMillis();
    private long lastFrame = System.currentTimeMillis();
    private String search = "";
    private NumberSetting dragging;
    private Module binding;
    private int scroll;

    public ClickGui() {
        super(new StringTextComponent("Astral Visuals"));
    }

    private int left() { return (width - W) / 2; }

    private int top() {
        float t = Math.min(1, (System.currentTimeMillis() - opened) / 180f);
        return (height - H) / 2 + Math.round(16 * (1 - t) * (1 - t));
    }

    private int listX() { return left() + SIDE + 8; }
    private int listY() { return top() + 30; }
    private int listW() { return W - SIDE - 16; }
    private int listH() { return H - 38; }

    /** Поиск идёт по всем категориям, без поиска — по выбранной. */
    private List<Module> visible() {
        List<Module> result = new ArrayList<>();
        String q = search.toLowerCase(Locale.ROOT);
        for (Module m : ModuleManager.MODULES) {
            boolean match = q.isEmpty() ? m.category == category
                    : (m.name + " " + m.description).toLowerCase(Locale.ROOT).contains(q);
            if (match) result.add(m);
        }
        return result;
    }

    private static int heightOf(Module m) {
        return CARD_H + (m.expanded ? m.settings.size() * ROW_H : 0);
    }

    private int maxScroll() {
        int total = -6;
        for (Module m : visible()) total += heightOf(m) + 6;
        return Math.max(0, total - listH());
    }

    @Override
    public void render(MatrixStack ms, int mouseX, int mouseY, float partial) {
        renderBackground(ms);
        long now = System.currentTimeMillis();
        float step = Math.min(1, (now - lastFrame) / 120f);
        lastFrame = now;

        int x = left(), y = top();
        Draw.glass(ms, x, y, W, H, 10);
        Draw.round(ms, x, y, W, H, 10, Draw.WINDOW);
        // три точки в углу, как у окна macOS
        Draw.round(ms, x + 10, y + 9, 7, 7, 3, 0xFFFF5F57);
        Draw.round(ms, x + 21, y + 9, 7, 7, 3, 0xFFFEBC2E);
        Draw.round(ms, x + 32, y + 9, 7, 7, 3, 0xFF28C840);
        Draw.star(ms, x + 10, y + 26, Draw.ACCENT);
        font.draw(ms, "Astral", x + 23, y + 27, Draw.TEXT);

        int cy = y + 46;
        for (Category c : Category.values()) {
            boolean active = search.isEmpty() && c == category;
            if (active) {
                Draw.round(ms, x + 6, cy, SIDE - 12, 20, 5, Draw.CARD);
                Draw.round(ms, x + 6, cy + 4, 2, 12, 1, Draw.ACCENT);
            }
            font.draw(ms, c.title, x + 16, cy + 6, active ? Draw.TEXT : Draw.MUTED);
            cy += 24;
        }
        Draw.round(ms, x + 6, y + H - 26, SIDE - 12, 18, 5, Draw.CARD);
        font.draw(ms, "Двигать HUD", x + 12, y + H - 21, Draw.ACCENT);

        Draw.round(ms, listX(), y + 7, listW(), 17, 6, Draw.CARD);
        font.draw(ms, search.isEmpty() ? "Поиск..." : search + "_", listX() + 7, y + 12,
                search.isEmpty() ? Draw.MUTED : Draw.TEXT);

        scroll = Math.max(0, Math.min(scroll, maxScroll()));
        double scale = minecraft.getWindow().getGuiScale();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor((int) (listX() * scale), (int) (minecraft.getWindow().getHeight() - (listY() + listH()) * scale),
                (int) (listW() * scale), (int) (listH() * scale));
        int my = listY() - scroll;
        for (Module m : visible()) {
            m.anim += ((m.isEnabled() ? 1 : 0) - m.anim) * step;
            Draw.round(ms, listX(), my, listW(), heightOf(m), 6, Draw.CARD);
            String title = m.name;
            if (binding == m) title += " [нажми клавишу]";
            else if (m.keybind != -1) title += " [" + keyName(m.keybind) + "]";
            font.draw(ms, title, listX() + 9, my + 5, m.isEnabled() ? Draw.TEXT : Draw.MUTED);
            font.draw(ms, font.plainSubstrByWidth(m.description, listW() - 44), listX() + 9, my + 16, 0xFF5F6E7C);
            drawSwitch(ms, listX() + listW() - 29, my + 9, m.anim);
            if (m.expanded) {
                int ry = my + CARD_H;
                for (Setting s : m.settings) {
                    drawSetting(ms, s, ry);
                    ry += ROW_H;
                }
            }
            my += heightOf(m) + 6;
        }
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        super.render(ms, mouseX, mouseY, partial);
    }

    private void drawSetting(MatrixStack ms, Setting s, int ry) {
        int right = listX() + listW();
        if (s instanceof BoolSetting) {
            font.draw(ms, s.name, listX() + 16, ry + 5, Draw.MUTED);
            drawSwitch(ms, right - 29, ry + 4, ((BoolSetting) s).value ? 1 : 0);
        } else if (s instanceof NumberSetting) {
            NumberSetting n = (NumberSetting) s;
            font.draw(ms, s.name + ": " + String.format(Locale.ROOT, "%.1f", n.value), listX() + 16, ry + 5, Draw.MUTED);
            Draw.round(ms, right - 89, ry + 7, 80, 4, 2, Draw.OFF);
            Draw.round(ms, right - 89, ry + 7, Math.max(4, Math.round(80 * n.part())), 4, 2, Draw.ACCENT);
        } else if (s instanceof ModeSetting) {
            String value = ((ModeSetting) s).get();
            font.draw(ms, s.name, listX() + 16, ry + 5, Draw.MUTED);
            font.draw(ms, value, right - 9 - font.width(value), ry + 5, Draw.ACCENT);
        }
    }

    private void drawSwitch(MatrixStack ms, int x, int y, float on) {
        Draw.round(ms, x, y, 20, 10, 5, on > 0.5f ? Draw.ACCENT : Draw.OFF);
        Draw.round(ms, x + 1 + Math.round(10 * on), y + 1, 8, 8, 4, Draw.TEXT);
    }

    private static String keyName(int key) {
        String name = GLFW.glfwGetKeyName(key, 0);
        return name == null ? "#" + key : name.toUpperCase(Locale.ROOT);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (inside(mx, my, left() + 6, top() + H - 26, SIDE - 12, 18)) {
            minecraft.setScreen(new HudEditor());
            return true;
        }
        int cy = top() + 46;
        for (Category c : Category.values()) {
            if (inside(mx, my, left() + 6, cy, SIDE - 12, 20)) {
                category = c;
                search = "";
                scroll = 0;
                return true;
            }
            cy += 24;
        }
        if (!inside(mx, my, listX(), listY(), listW(), listH())) return false;
        int y = listY() - scroll;
        for (Module m : visible()) {
            if (inside(mx, my, listX(), y, listW(), CARD_H)) {
                if (button == 0) m.toggle();
                if (button == 1) m.expanded = !m.expanded && !m.settings.isEmpty();
                if (button == 2) binding = m;
                return true;
            }
            if (m.expanded && button == 0) {
                int ry = y + CARD_H;
                for (Setting s : m.settings) {
                    if (inside(mx, my, listX(), ry, listW(), ROW_H)) {
                        if (s instanceof BoolSetting) ((BoolSetting) s).value = !((BoolSetting) s).value;
                        if (s instanceof ModeSetting) ((ModeSetting) s).next();
                        if (s instanceof NumberSetting) {
                            dragging = (NumberSetting) s;
                            drag(mx);
                        }
                        return true;
                    }
                    ry += ROW_H;
                }
            }
            y += heightOf(m) + 6;
        }
        return false;
    }

    private void drag(double mx) {
        dragging.setPart((float) ((mx - (listX() + listW() - 89)) / 80.0));
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging == null) return false;
        drag(mx);
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) (delta * 18)));
        return true;
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (binding != null || c < ' ' || search.length() >= 24) return false;
        search += c;
        scroll = 0;
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (binding != null) {
            boolean clear = key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_DELETE;
            binding.keybind = clear ? -1 : key;
            binding = null;
            return true;
        }
        if (key == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            return true;
        }
        if (AstralVisuals.MENU.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, mods);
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
