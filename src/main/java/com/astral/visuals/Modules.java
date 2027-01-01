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
    public static final Module WATERMARK = new Module("watermark", "Водяной знак", "HUD", true);
    public static final Module.Toggle SHOW_PING = WATERMARK.toggle("Пинг", true);
    public static final Module.Toggle SHOW_FPS = WATERMARK.toggle("FPS", true);

    public static final Module COORDS = new Module("coords", "Координаты", "HUD", false);

    public static final Module FULLBRIGHT = new Module("fullbright", "Полная яркость", "Визуалы", false);

    public static final Module ZOOM = new Module("zoom", "Зум (клавиша C)", "Визуалы", true);
    public static final Module.Slider ZOOM_POWER = ZOOM.slider("Сила", 2, 8, 4);

    public static final List<Module> ALL = Arrays.asList(WATERMARK, COORDS, FULLBRIGHT, ZOOM);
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
