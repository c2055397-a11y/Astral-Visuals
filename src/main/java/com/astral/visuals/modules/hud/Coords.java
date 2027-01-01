package com.astral.visuals.modules.hud;

import com.astral.visuals.core.HudModule;
import com.astral.visuals.render.Draw;
import com.mojang.blaze3d.matrix.MatrixStack;

public class Coords extends HudModule {
    public Coords() {
        super("Coords", "Твои координаты", 6, 32);
    }

    @Override
    public void onRenderHud(MatrixStack ms) {
        String text = String.format("XYZ  %d  %d  %d", (int) Math.floor(mc.player.getX()),
                (int) Math.floor(mc.player.getY()), (int) Math.floor(mc.player.getZ()));
        place(mc.font.width(text) + 12, 16);
        Draw.glass(ms, x, y, width, height, 5);
        mc.font.draw(ms, text, x + 6, y + 4, Draw.TEXT);
    }
}
