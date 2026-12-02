package com.leefty.modules.hud;

import com.leefty.Leefty;
import com.leefty.gui.Gfx;
import com.leefty.module.HudModule;
import com.leefty.util.Colors;

import net.minecraft.client.gui.GuiGraphics;

public final class WatermarkModule extends HudModule {
	public WatermarkModule() {
		super("Watermark", "Leefty-Logo mit Version", 6, 6, false);
	}

	@Override
	protected void render(GuiGraphics g, int x, int y, float partialTick) {
		String name = Leefty.NAME;
		String version = "v" + Leefty.VERSION;
		int w = 26 + Gfx.width(name) + 6 + Gfx.width(version) + 8 - 6;
		Gfx.fillRound(g, x, y, w, 16, 5, Colors.PANEL);
		Gfx.strokeRound(g, x, y, w, 16, 5, Colors.BORDER);
		Gfx.leaf(g, x + 10, y + 8, 1.2f, -0.6f, Colors.ORANGE);
		Gfx.text(g, name, x + 20, y + 4, Colors.GOLD);
		Gfx.text(g, version, x + 20 + Gfx.width(name) + 5, y + 4, Colors.TEXT_DIM);
		size(w, 16);
	}
}
