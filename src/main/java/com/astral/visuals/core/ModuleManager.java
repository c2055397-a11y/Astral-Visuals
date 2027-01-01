package com.astral.visuals.core;

import com.astral.visuals.modules.hud.Coords;
import com.astral.visuals.modules.hud.TargetHud;
import com.astral.visuals.modules.hud.Watermark;
import com.astral.visuals.modules.misc.CustomSound;
import com.astral.visuals.modules.misc.LowHpOverlay;
import com.astral.visuals.modules.utils.FpsBoost;
import com.astral.visuals.modules.utils.Fullbright;
import com.astral.visuals.modules.utils.HitCounter;
import com.astral.visuals.modules.utils.Zoom;
import com.astral.visuals.modules.visuals.Atmosphere;
import com.astral.visuals.modules.visuals.BlockOverlay;
import com.astral.visuals.modules.visuals.JumpCircles;
import com.astral.visuals.modules.visuals.KillEffect;
import com.astral.visuals.modules.visuals.TargetEsp;
import com.astral.visuals.modules.visuals.Trails;
import com.astral.visuals.render.Render;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.function.Consumer;
import net.minecraftforge.fml.loading.FMLPaths;

public final class ModuleManager {
    public static final List<Module> MODULES = new ArrayList<>(Arrays.asList(
            new Watermark(), new TargetHud(), new Coords(),
            new KillEffect(), new Trails(), new BlockOverlay(), new Atmosphere(), new JumpCircles(), new TargetEsp(),
            new CustomSound(), new LowHpOverlay(),
            new HitCounter(), new FpsBoost(), new Fullbright(), new Zoom()));

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve("astralvisuals.properties");
    }

    /** Вызывает действие у включённых модулей. Сломавшийся модуль выключается, игра не падает. */
    public static void each(Consumer<Module> action) {
        for (Module m : MODULES) {
            if (!m.isEnabled()) continue;
            try {
                action.accept(m);
            } catch (RuntimeException e) {
                System.err.println("Astral Visuals: модуль " + m.name + " выключен из-за ошибки: " + e);
                e.printStackTrace();
                Render.recover();
                m.restoreEnabled(false);
            }
        }
    }

    public static boolean isEnabled(Class<? extends Module> type) {
        for (Module m : MODULES) {
            if (m.getClass() == type) return m.isEnabled();
        }
        return false;
    }

    public static void load() {
        if (!Files.exists(file())) {
            for (Module m : MODULES) {
                if (m instanceof Watermark) m.restoreEnabled(true);
                if (m instanceof Zoom) m.restoreEnabled(true);
            }
            return;
        }
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file())) {
            p.load(in);
        } catch (IOException e) {
            System.err.println("Astral Visuals: не удалось прочитать настройки: " + e);
            return;
        }
        for (Module m : MODULES) {
            m.restoreEnabled(Boolean.parseBoolean(p.getProperty(m.name, "false")));
            try {
                m.keybind = Integer.parseInt(p.getProperty(m.name + ".key", "-1"));
            } catch (NumberFormatException e) {
                m.keybind = -1;
            }
            for (Setting s : m.settings) {
                String value = p.getProperty(m.name + "." + s.name);
                if (value != null) s.load(value);
            }
            m.load(p);
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (Module m : MODULES) {
            p.setProperty(m.name, String.valueOf(m.isEnabled()));
            p.setProperty(m.name + ".key", String.valueOf(m.keybind));
            for (Setting s : m.settings) p.setProperty(m.name + "." + s.name, s.save());
            m.save(p);
        }
        try (OutputStream out = Files.newOutputStream(file())) {
            p.store(out, "Astral Visuals");
        } catch (IOException e) {
            System.err.println("Astral Visuals: не удалось сохранить настройки: " + e);
        }
    }
}
