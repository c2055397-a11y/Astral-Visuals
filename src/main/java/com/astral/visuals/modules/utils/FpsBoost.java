package com.astral.visuals.modules.utils;

import com.astral.visuals.core.BoolSetting;
import com.astral.visuals.core.Category;
import com.astral.visuals.core.Module;
import java.util.Properties;
import net.minecraft.client.settings.CloudOption;
import net.minecraft.client.settings.ParticleStatus;

/** Меняет только обычные настройки графики и возвращает их при выключении. */
public class FpsBoost extends Module {
    private final BoolSetting particles = add(new BoolSetting("Мало частиц", true));
    private final BoolSetting shadows = add(new BoolSetting("Без теней", true));
    private final BoolSetting clouds = add(new BoolSetting("Без облаков", false));

    private ParticleStatus oldParticles;
    private Boolean oldShadows;
    private CloudOption oldClouds;

    public FpsBoost() {
        super("FpsBoost", "Облегчённые настройки графики", Category.UTILS);
    }

    @Override
    public void onTick() {
        if (particles.value) {
            if (oldParticles == null) oldParticles = mc.options.particles;
            mc.options.particles = ParticleStatus.MINIMAL;
        } else if (oldParticles != null) {
            mc.options.particles = oldParticles;
            oldParticles = null;
        }
        if (shadows.value) {
            if (oldShadows == null) oldShadows = mc.options.entityShadows;
            mc.options.entityShadows = false;
        } else if (oldShadows != null) {
            mc.options.entityShadows = oldShadows;
            oldShadows = null;
        }
        if (clouds.value) {
            if (oldClouds == null) oldClouds = mc.options.renderClouds;
            mc.options.renderClouds = CloudOption.OFF;
        } else if (oldClouds != null) {
            mc.options.renderClouds = oldClouds;
            oldClouds = null;
        }
    }

    @Override
    public void onDisable() {
        if (oldParticles != null) mc.options.particles = oldParticles;
        if (oldShadows != null) mc.options.entityShadows = oldShadows;
        if (oldClouds != null) mc.options.renderClouds = oldClouds;
        oldParticles = null;
        oldShadows = null;
        oldClouds = null;
    }

    // прежние значения переживают перезапуск игры
    @Override
    public void save(Properties p) {
        if (oldParticles != null) p.setProperty(name + ".oldParticles", oldParticles.name());
        if (oldShadows != null) p.setProperty(name + ".oldShadows", oldShadows.toString());
        if (oldClouds != null) p.setProperty(name + ".oldClouds", oldClouds.name());
    }

    @Override
    public void load(Properties p) {
        String a = p.getProperty(name + ".oldParticles");
        String b = p.getProperty(name + ".oldShadows");
        String c = p.getProperty(name + ".oldClouds");
        if (a != null) oldParticles = ParticleStatus.valueOf(a);
        if (b != null) oldShadows = Boolean.valueOf(b);
        if (c != null) oldClouds = CloudOption.valueOf(c);
    }
}
