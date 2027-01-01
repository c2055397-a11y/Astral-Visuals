package com.astral.visuals.modules.hud;

import com.astral.visuals.core.BoolSetting;
import com.astral.visuals.core.HudModule;
import com.astral.visuals.render.Draw;
import com.astral.visuals.render.Fps;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.network.play.NetworkPlayerInfo;

public class Watermark extends HudModule {
    private final BoolSetting showFps = add(new BoolSetting("FPS", true));
    private final BoolSetting showPing = add(new BoolSetting("Пинг", true));

    public Watermark() {
        super("Watermark", "Плашка с названием, FPS и пингом", 6, 6);
    }

    @Override
    public void onRenderHud(MatrixStack ms) {
        StringBuilder stats = new StringBuilder();
        if (showPing.value) stats.append(ping()).append(" ms");
        if (showFps.value) {
            if (stats.length() > 0) stats.append("  ·  ");
            stats.append(Fps.get()).append(" FPS");
        }
        int nameW = mc.font.width("Astral ");
        int subW = mc.font.width("Visuals");
        int statsW = stats.length() > 0 ? mc.font.width(stats.toString()) + 12 : 0;
        place(20 + nameW + subW + statsW + 8, 20);

        Draw.glass(ms, x, y, width, height, 6);
        Draw.round(ms, x + 6, y + 18, width - 12, 2, 1, Draw.ACCENT);
        Draw.star(ms, x + 7, y + 5, Draw.ACCENT); // лого-заглушка
        mc.font.draw(ms, "Astral ", x + 20, y + 6, Draw.TEXT);
        mc.font.draw(ms, "Visuals", x + 20 + nameW, y + 6, Draw.ACCENT);
        mc.font.draw(ms, stats.toString(), x + 20 + nameW + subW + 12, y + 6, Draw.MUTED);
    }

    private int ping() {
        if (mc.getConnection() == null || mc.player == null) return 0;
        NetworkPlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
        return info == null ? 0 : info.getLatency();
    }
}
