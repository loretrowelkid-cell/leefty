package com.leefty.modules.hud;

import com.leefty.gui.Gfx;
import com.leefty.module.HudModule;
import com.leefty.setting.BoolSetting;
import com.leefty.util.Colors;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.level.Level;

public final class CoordinatesModule extends HudModule {
	private final BoolSetting counterpart = add(new BoolSetting("Nether/Overworld Coords", true));
	private final BoolSetting facing = add(new BoolSetting("Facing", true));

	public CoordinatesModule() {
		super("Coordinates", "Koordinaten und Blickrichtung", 6, 46, false);
	}

	@Override
	protected void render(GuiGraphics g, int x, int y, float partialTick) {
		if (mc.player == null || mc.level == null) {
			return;
		}
		String main = String.format("%d  %d  %d", (int) Math.floor(mc.player.getX()),
				(int) Math.floor(mc.player.getY()), (int) Math.floor(mc.player.getZ()));
		String second = null;
		if (counterpart.on()) {
			boolean nether = mc.level.dimension() == Level.NETHER;
			double factor = nether ? 8.0 : 1.0 / 8.0;
			second = (nether ? "Overworld  " : "Nether  ")
					+ (int) Math.floor(mc.player.getX() * factor) + "  " + (int) Math.floor(mc.player.getZ() * factor);
		}
		String dir = facing.on() ? mc.player.getDirection().getName().toUpperCase() : null;

		int w = Math.max(Gfx.width(main) + 14, second == null ? 0 : Gfx.width(second) + 14);
		w = Math.max(w, 70);
		int h = 8 + 10 + (second != null ? 10 : 0) + (dir != null ? 0 : 0);
		Gfx.fillRound(g, x, y, w, h, 5, Colors.PANEL);
		Gfx.strokeRound(g, x, y, w, h, 5, Colors.BORDER);
		g.fill(x + 3, y + 4, x + 5, y + 4 + 9, Colors.ORANGE);
		Gfx.text(g, main, x + 9, y + 4, Colors.TEXT);
		if (dir != null) {
			Gfx.text(g, dir, x + w - Gfx.width(dir) - 5, y + 4, Colors.GOLD);
		}
		if (second != null) {
			Gfx.text(g, second, x + 9, y + 14, Colors.TEXT_DIM);
		}
		size(w, h);
	}
}
