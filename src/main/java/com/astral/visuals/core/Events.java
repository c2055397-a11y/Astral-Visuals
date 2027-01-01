package com.astral.visuals.core;

import com.astral.visuals.AstralVisuals;
import com.astral.visuals.gui.ClickGui;
import com.astral.visuals.modules.utils.Zoom;
import com.astral.visuals.modules.visuals.BlockOverlay;
import com.astral.visuals.render.Fps;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.client.event.DrawHighlightEvent;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.lwjgl.glfw.GLFW;

/** Единственное место, где мод подписан на события Forge. */
public class Events {
    private final Minecraft mc = Minecraft.getInstance();
    private LivingEntity lastHit;
    private long lastHitAt;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        while (AstralVisuals.MENU.consumeClick()) {
            if (mc.screen == null) mc.setScreen(new ClickGui());
        }
        if (mc.player == null || mc.level == null) {
            lastHit = null;
            return;
        }
        if (lastHit != null) {
            if (lastHit.level != mc.level || System.currentTimeMillis() - lastHitAt > 5000) {
                lastHit = null;
            } else if (lastHit.isDeadOrDying()) {
                LivingEntity dead = lastHit;
                lastHit = null;
                ModuleManager.each(m -> m.onKill(dead));
            }
        }
        ModuleManager.each(Module::onTick);
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            if (mc.level != null) ModuleManager.each(Module::onFrame);
        } else {
            Fps.frame();
        }
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        if (event.getPlayer() != mc.player || !(event.getTarget() instanceof LivingEntity)) return;
        LivingEntity target = (LivingEntity) event.getTarget();
        if (!target.isAlive()) return;
        lastHit = target;
        lastHitAt = System.currentTimeMillis();
        ModuleManager.each(m -> m.onAttack(target));
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (mc.screen != null || event.getAction() != GLFW.GLFW_PRESS) return;
        for (Module m : ModuleManager.MODULES) {
            if (m.keybind != -1 && m.keybind == event.getKey()) {
                m.toggle();
                ModuleManager.save();
            }
        }
    }

    @SubscribeEvent
    public void onHud(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        if (mc.player == null || mc.options.renderDebug) return;
        ModuleManager.each(m -> m.onRenderHud(event.getMatrixStack()));
    }

    @SubscribeEvent
    public void onWorld(RenderWorldLastEvent event) {
        if (mc.player == null || mc.level == null) return;
        MatrixStack ms = event.getMatrixStack();
        Vector3d cam = mc.gameRenderer.getMainCamera().getPosition();
        ms.pushPose();
        ms.translate(-cam.x, -cam.y, -cam.z);
        ModuleManager.each(m -> m.onRenderWorld(ms));
        ms.popPose();
    }

    @SubscribeEvent
    public void onHighlight(DrawHighlightEvent.HighlightBlock event) {
        if (ModuleManager.isEnabled(BlockOverlay.class)) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onFov(EntityViewRenderEvent.FOVModifier event) {
        for (Module m : ModuleManager.MODULES) {
            if (m instanceof Zoom && m.isEnabled() && AstralVisuals.ZOOM.isDown()) {
                event.setFOV(event.getFOV() / ((Zoom) m).power.value);
            }
        }
    }
}
