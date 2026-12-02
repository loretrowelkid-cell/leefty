package com.leefty.modules.hud;

import com.leefty.gui.Gfx;
import com.leefty.module.HudModule;
import com.leefty.setting.BoolSetting;
import com.leefty.util.Colors;

import net.minecraft.client.gui.GuiGraphics;

public final class FpsModule extends HudModule {
	private final BoolSetting colored = add(new BoolSetting("Color By Value", true));

	public FpsModule() {
		super("FPS", "Bilder pro Sekunde", 6, 26, false);
	}

	@Override
	protected void render(GuiGraphics g, int x, int y, float partialTick) {
		int fps = mc.getFps();
		String value = String.valueOf(fps);
		int valueColor = Colors.TEXT;
		if (colored.on()) {
			valueColor = fps >= 60 ? Colors.GREEN : fps >= 30 ? Colors.GOLD : Colors.RED;
		}
		int w = 10 + Gfx.width("FPS") + 5 + Gfx.width(value) + 6;
		Gfx.fillRound(g, x, y, w, 16, 5, Colors.PANEL);
		Gfx.strokeRound(g, x, y, w, 16, 5, Colors.BORDER);
		Gfx.text(g, "FPS", x + 7, y + 4, Colors.TEXT_DIM);
		Gfx.text(g, value, x + 7 + Gfx.width("FPS") + 5, y + 4, valueColor);
		size(w, 16);
	}
}
