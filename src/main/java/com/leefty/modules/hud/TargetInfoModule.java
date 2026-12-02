package com.leefty.modules.hud;

import com.leefty.gui.Gfx;
import com.leefty.module.HudModule;
import com.leefty.util.Colors;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Zeigt Name und Lebenspunkte des anvisierten Lebewesens. */
public final class TargetInfoModule extends HudModule {
	private static final long HOLD_MS = 2500;
	private LivingEntity target;
	private long lastSeen;

	public TargetInfoModule() {
		super("TargetInfo", "Name und Leben des anvisierten Ziels", 6, 150, true);
	}

	@Override
	protected void render(GuiGraphics g, int x, int y, float partialTick) {
		Entity looking = mc.crosshairPickEntity;
		long now = System.currentTimeMillis();
		if (looking instanceof LivingEntity living) {
			target = living;
			lastSeen = now;
		}
		if (target == null || target.isRemoved() || now - lastSeen > HOLD_MS) {
			target = null;
			// Platzhalter, damit das Element beim Verschieben sichtbar bleibt
			size(110, 28);
			return;
		}
		String name = target.getName().getString();
		float health = Math.max(0, target.getHealth());
		float max = Math.max(1, target.getMaxHealth());
		int w = Math.max(110, Gfx.width(name) + 16);
		Gfx.fillRound(g, x, y, w, 28, 6, Colors.PANEL);
		Gfx.strokeRound(g, x, y, w, 28, 6, Colors.BORDER);
		Gfx.text(g, name, x + 8, y + 5, Colors.TEXT);
		int barW = w - 16;
		Gfx.fillRound(g, x + 8, y + 17, barW, 6, 3, Colors.FIELD);
		float ratio = Math.min(1f, health / max);
		int fill = Math.max(ratio > 0 ? 4 : 0, Math.round(barW * ratio));
		Gfx.fillRound(g, x + 8, y + 17, fill, 6, 3, Colors.lerp(Colors.RED, Colors.GREEN, ratio));
		String hp = String.format(java.util.Locale.ROOT, "%.1f", health);
		Gfx.text(g, hp, x + w - 8 - Gfx.width(hp), y + 5, Colors.GOLD);
		size(w, 28);
	}
}
