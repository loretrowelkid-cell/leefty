package com.leefty.modules.render;

import com.leefty.module.Category;
import com.leefty.module.Module;
import com.leefty.setting.BoolSetting;
import com.leefty.setting.ColorSetting;
import com.leefty.setting.ModeSetting;
import com.leefty.setting.NumberSetting;
import com.leefty.util.Colors;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.gui.GuiGraphics;

/** Ersetzt das Vanilla-Fadenkreuz, solange das Modul aktiv ist. */
public final class CrosshairModule extends Module {
	private final ModeSetting style = add(new ModeSetting("Style", "Cross", "Cross", "Dot", "Cross+Dot", "Ring"));
	private final NumberSetting size = add(new NumberSetting("Size", 5, 1, 12, 1));
	private final NumberSetting gap = add(new NumberSetting("Gap", 2, 0, 8, 1));
	private final NumberSetting thickness = add(new NumberSetting("Thickness", 1, 1, 4, 1));
	private final ColorSetting color = add(new ColorSetting("Color", Colors.ORANGE));
	private final BoolSetting outline = add(new BoolSetting("Outline", true));

	public CrosshairModule() {
		super("Crosshair", "Eigenes Fadenkreuz im Herbststil", Category.RENDER);
	}

	public HudElement wrap(HudElement original) {
		return (graphics, deltaTracker) -> {
			if (isEnabled()) {
				draw(graphics);
			} else {
				original.render(graphics, deltaTracker);
			}
		};
	}

	private void draw(GuiGraphics g) {
		if (!mc.options.getCameraType().isFirstPerson()) {
			return;
		}
		int cx = mc.getWindow().getGuiScaledWidth() / 2;
		int cy = mc.getWindow().getGuiScaledHeight() / 2;
		int t = thickness.asInt();
		int s = size.asInt();
		int gp = gap.asInt();
		int c = color.rgb();
		int x0 = cx - t / 2;
		int y0 = cy - t / 2;

		boolean cross = style.is("Cross") || style.is("Cross+Dot");
		boolean dot = style.is("Dot") || style.is("Cross+Dot");

		if (cross) {
			rect(g, cx - gp - s, y0, cx - gp, y0 + t, c);
			rect(g, cx + gp, y0, cx + gp + s, y0 + t, c);
			rect(g, x0, cy - gp - s, x0 + t, cy - gp, c);
			rect(g, x0, cy + gp, x0 + t, cy + gp + s, c);
		}
		if (dot) {
			rect(g, cx - t, cy - t, cx + t, cy + t, c);
		}
		if (style.is("Ring")) {
			int radius = gp + s;
			for (int i = 0; i < 32; i++) {
				double angle = i * Math.PI / 16;
				int px = cx + (int) Math.round(Math.cos(angle) * radius) - t / 2;
				int py = cy + (int) Math.round(Math.sin(angle) * radius) - t / 2;
				rect(g, px, py, px + t, py + t, c);
			}
		}
	}

	private void rect(GuiGraphics g, int x1, int y1, int x2, int y2, int c) {
		if (outline.on()) {
			g.fill(x1 - 1, y1 - 1, x2 + 1, y2 + 1, 0xB0000000);
		}
		g.fill(x1, y1, x2, y2, c);
	}
}
