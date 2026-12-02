package com.leefty.modules.hud;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.leefty.gui.Gfx;
import com.leefty.module.HudModule;
import com.leefty.module.Module;
import com.leefty.module.ModuleManager;
import com.leefty.setting.BoolSetting;
import com.leefty.util.Colors;

import net.minecraft.client.gui.GuiGraphics;

/** Liste aller aktiven Module, rechtsbuendig und nach Breite sortiert. */
public final class ModuleListModule extends HudModule {
	private final BoolSetting background = add(new BoolSetting("Background", true));
	private final BoolSetting info = add(new BoolSetting("Show Info", true));

	public ModuleListModule() {
		super("ModuleList", "Zeigt aktive Module an", 6, 6, true);
	}

	private String label(Module module) {
		return module.getName();
	}

	@Override
	protected void render(GuiGraphics g, int x, int y, float partialTick) {
		List<Module> active = new ArrayList<>();
		for (Module module : ModuleManager.all()) {
			if (module.isEnabled() && module.isListed()) {
				active.add(module);
			}
		}
		active.sort(Comparator.comparingInt((Module m) -> -rowWidth(m)));

		int maxWidth = 40;
		for (Module module : active) {
			maxWidth = Math.max(maxWidth, rowWidth(module));
		}
		double time = System.currentTimeMillis() / 1000.0;
		int rowY = y;
		int index = 0;
		for (Module module : active) {
			int rowW = rowWidth(module);
			int rowX = x + maxWidth - rowW;
			int accent = Colors.autumn((float) (time * 0.12 + index * 0.07));
			if (background.on()) {
				Gfx.fillRound(g, rowX, rowY, rowW, 12, 3, Colors.mulAlpha(Colors.PANEL, 0.9f));
			}
			g.fill(rowX + rowW - 2, rowY + 2, rowX + rowW, rowY + 10, accent);
			Gfx.textShadow(g, label(module), rowX + 4, rowY + 2, accent);
			String extra = info.on() ? module.getInfo() : null;
			if (extra != null) {
				Gfx.textShadow(g, extra, rowX + 4 + Gfx.width(label(module)) + 4, rowY + 2, Colors.TEXT_DIM);
			}
			rowY += 13;
			index++;
		}
		size(maxWidth, Math.max(12, rowY - y));
	}

	private int rowWidth(Module module) {
		String extra = info.on() ? module.getInfo() : null;
		int w = 4 + Gfx.width(label(module)) + 5;
		if (extra != null) {
			w += Gfx.width(extra) + 4;
		}
		return w;
	}
}
