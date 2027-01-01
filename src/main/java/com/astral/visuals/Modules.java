package com.astral.visuals;

import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

public final class Modules {
    public static final Module WATERMARK = new Module("watermark", "Водяной знак", "HUD", true).at(6, 6);
    public static final Module.Toggle SHOW_PING = WATERMARK.toggle("Пинг", true);
    public static final Module.Toggle SHOW_FPS = WATERMARK.toggle("FPS", true);

    public static final Module COORDS = new Module("coords", "Координаты", "HUD", false).at(6, 30);

    public static final Module FULLBRIGHT = new Module("fullbright", "Полная яркость", "Визуалы", false);

    public static final Module ZOOM = new Module("zoom", "Зум (клавиша C)", "Визуалы", true);
    public static final Module.Slider ZOOM_POWER = ZOOM.slider("Сила", 2, 8, 4);

    public static final Module BLOCK = new Module("block", "Block Overlay", "Визуалы", false);
    public static final Module.Toggle BLOCK_OUTLINE = BLOCK.toggle("Контур", true);
    public static final Module.Toggle BLOCK_FILL = BLOCK.toggle("Заливка", true);
    public static final Module.Slider BLOCK_HUE = BLOCK.slider("Цвет", 0, 360, 172);
    public static final Module.Slider BLOCK_ALPHA = BLOCK.slider("Прозрачн.", 0.1f, 0.8f, 0.3f);
    public static final Module.Slider BLOCK_WIDTH = BLOCK.slider("Толщина", 1, 6, 2);

    public static final Module ATMOSPHERE = new Module("atmosphere", "Atmosphere", "Визуалы", false);
    public static final Module.Slider HOUR = ATMOSPHERE.slider("Час", 0, 23.9f, 18);

    public static final Module JUMP = new Module("jump", "Jump Circles", "Визуалы", false);
    public static final Module.Slider JUMP_HUE = JUMP.slider("Цвет", 0, 360, 172);
    public static final Module.Slider JUMP_SIZE = JUMP.slider("Радиус", 0.5f, 3, 1.4f);

    public static final Module TARGET = new Module("target", "Target ESP", "Визуалы", false);
    public static final Module.Slider TARGET_HUE = TARGET.slider("Цвет", 0, 360, 265);

    public static final List<Module> ALL = Arrays.asList(
            WATERMARK, COORDS, FULLBRIGHT, ZOOM, BLOCK, ATMOSPHERE, JUMP, TARGET);
    public static final String[] CATEGORIES = {"HUD", "Визуалы"};

    /** Яркость игрока до включения Fullbright; меньше нуля — ничего не сохранено. */
    public static double savedGamma = -1;

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve("astralvisuals.properties");
    }

    public static void load() {
        if (!Files.exists(file())) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file())) {
            p.load(in);
            for (Module m : ALL) {
                m.x = Integer.parseInt(p.getProperty(m.id + ".x", String.valueOf(m.x)));
                m.y = Integer.parseInt(p.getProperty(m.id + ".y", String.valueOf(m.y)));
                m.enabled = Boolean.parseBoolean(p.getProperty(m.id, String.valueOf(m.enabled)));
                for (Module.Toggle t : m.toggles) {
                    t.value = Boolean.parseBoolean(p.getProperty(m.id + "." + t.name, String.valueOf(t.value)));
                }
                for (Module.Slider s : m.sliders) {
                    float v = Float.parseFloat(p.getProperty(m.id + "." + s.name, String.valueOf(s.value)));
                    s.value = Math.max(s.min, Math.min(s.max, v));
                }
            }
            savedGamma = Double.parseDouble(p.getProperty("savedGamma", "-1"));
        } catch (IOException | NumberFormatException e) {
            System.err.println("Astral Visuals: не удалось прочитать настройки: " + e);
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (Module m : ALL) {
            p.setProperty(m.id, String.valueOf(m.enabled));
            p.setProperty(m.id + ".x", String.valueOf(m.x));
            p.setProperty(m.id + ".y", String.valueOf(m.y));
            for (Module.Toggle t : m.toggles) p.setProperty(m.id + "." + t.name, String.valueOf(t.value));
            for (Module.Slider s : m.sliders) p.setProperty(m.id + "." + s.name, String.valueOf(s.value));
        }
        p.setProperty("savedGamma", String.valueOf(savedGamma));
        try (OutputStream out = Files.newOutputStream(file())) {
            p.store(out, "Astral Visuals");
        } catch (IOException e) {
            System.err.println("Astral Visuals: не удалось сохранить настройки: " + e);
        }
    }
}
