package com.astral.visuals;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.play.NetworkPlayerInfo;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class Events {
    private final Minecraft mc = Minecraft.getInstance();
    private int frames, fps;
    private long lastSecond = System.currentTimeMillis();

    @SubscribeEvent
    public void onFrame(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        frames++;
        long now = System.currentTimeMillis();
        if (now - lastSecond >= 1000) {
            fps = (int) (frames * 1000L / (now - lastSecond));
            frames = 0;
            lastSecond = now;
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        while (AstralVisuals.MENU.consumeClick()) {
            if (mc.screen == null) mc.setScreen(new ClickGui());
        }
        if (Modules.FULLBRIGHT.enabled) {
            if (Modules.savedGamma < 0) {
                Modules.savedGamma = Math.min(1.0, mc.options.gamma);
                Modules.save();
            }
            mc.options.gamma = 15.0;
        } else if (Modules.savedGamma >= 0) {
            mc.options.gamma = Modules.savedGamma;
            Modules.savedGamma = -1;
            Modules.save();
        }
    }

    @SubscribeEvent
    public void onFov(EntityViewRenderEvent.FOVModifier event) {
        if (Modules.ZOOM.enabled && AstralVisuals.ZOOM.isDown()) {
            event.setFOV(event.getFOV() / Modules.ZOOM_POWER.value);
        }
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        if (mc.player == null || mc.options.renderDebug) return;
        MatrixStack ms = event.getMatrixStack();
        if (Modules.WATERMARK.enabled) drawWatermark(ms, Modules.WATERMARK);
        if (Modules.COORDS.enabled) {
            String text = String.format("XYZ  %d  %d  %d",
                    (int) Math.floor(mc.player.getX()),
                    (int) Math.floor(mc.player.getY()),
                    (int) Math.floor(mc.player.getZ()));
            Module m = Modules.COORDS;
            place(m, mc.font.width(text) + 12, 16);
            Draw.round(ms, m.x, m.y, m.width, m.height, 5, Draw.BG);
            mc.font.draw(ms, text, m.x + 6, m.y + 4, Draw.TEXT);
        }
    }

    /** Запоминает размер элемента и не даёт ему уехать за край экрана. */
    private void place(Module m, int w, int h) {
        m.width = w;
        m.height = h;
        m.x = Math.max(0, Math.min(m.x, mc.getWindow().getGuiScaledWidth() - w));
        m.y = Math.max(0, Math.min(m.y, mc.getWindow().getGuiScaledHeight() - h));
    }

    private void drawWatermark(MatrixStack ms, Module m) {
        String name = "Astral";
        String sub = "Visuals";
        StringBuilder stats = new StringBuilder();
        if (Modules.SHOW_PING.value) stats.append(ping()).append(" ms");
        if (Modules.SHOW_FPS.value) {
            if (stats.length() > 0) stats.append("  ·  ");
            stats.append(fps).append(" FPS");
        }
        int nameW = mc.font.width(name);
        int subW = mc.font.width(sub);
        int statsW = stats.length() > 0 ? mc.font.width(stats.toString()) + 12 : 0;
        int w = 20 + nameW + 3 + subW + statsW + 8;

        place(m, w, 20);
        int x = m.x, y = m.y;
        Draw.round(ms, x, y, w, 20, 6, Draw.BG);
        Draw.round(ms, x + 6, y + 18, w - 12, 2, 1, Draw.ACCENT);
        Draw.star(ms, x + 7, y + 5, Draw.ACCENT);

        int tx = x + 20;
        mc.font.draw(ms, name, tx, y + 6, Draw.TEXT);
        tx += nameW + 3;
        mc.font.draw(ms, sub, tx, y + 6, Draw.ACCENT);
        tx += subW + 12;
        if (stats.length() > 0) mc.font.draw(ms, stats.toString(), tx, y + 6, Draw.MUTED);
    }

    private int ping() {
        if (mc.getConnection() == null) return 0;
        NetworkPlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
        return info == null ? 0 : info.getLatency();
    }
}
