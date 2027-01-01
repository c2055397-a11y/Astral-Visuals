package com.astral.visuals.core;

import com.mojang.blaze3d.matrix.MatrixStack;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.LivingEntity;

public abstract class Module {
    protected static final Minecraft mc = Minecraft.getInstance();

    public final String name, description;
    public final Category category;
    public final List<Setting> settings = new ArrayList<>();
    /** Код клавиши GLFW, -1 — не назначена. */
    public int keybind = -1;
    /** Состояние интерфейса. */
    public boolean expanded;
    public float anim;

    private boolean enabled;

    protected Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    protected <T extends Setting> T add(T setting) {
        settings.add(setting);
        return setting;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void toggle() {
        enabled = !enabled;
        if (enabled) onEnable();
        else onDisable();
    }

    /** Для загрузки настроек: без вызова onEnable, мир ещё не создан. */
    void restoreEnabled(boolean value) {
        enabled = value;
    }

    public void onEnable() {}

    public void onDisable() {}

    public void onTick() {}

    public void onFrame() {}

    public void onRenderHud(MatrixStack ms) {}

    /** Матрица уже сдвинута на камеру: можно рисовать в мировых координатах. */
    public void onRenderWorld(MatrixStack ms) {}

    public void onAttack(LivingEntity target) {}

    public void onKill(LivingEntity target) {}

    public void save(Properties p) {}

    public void load(Properties p) {}
}
