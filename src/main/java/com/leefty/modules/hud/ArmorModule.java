package com.leefty.modules.hud;

import com.leefty.gui.Gfx;
import com.leefty.module.HudModule;
import com.leefty.setting.ModeSetting;
import com.leefty.util.Colors;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/** Ruestung mit Haltbarkeitsbalken, waagerecht oder senkrecht. */
public final class ArmorModule extends HudModule {
	private static final EquipmentSlot[] SLOTS = {
			EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
	};

	private final ModeSetting layout = add(new ModeSetting("Layout", "Horizontal", "Horizontal", "Vertical"));

	public ArmorModule() {
		super("Armor", "Ruestungsanzeige mit Haltbarkeit", 6, 180, false);
	}

	@Override
	protected void render(GuiGraphics g, int x, int y, float partialTick) {
		if (mc.player == null) {
			return;
		}
		boolean horizontal = layout.is("Horizontal");
		int w = horizontal ? 4 * 18 + 6 : 24;
		int h = horizontal ? 24 : 4 * 18 + 6;
		Gfx.fillRound(g, x, y, w, h, 5, Colors.PANEL);
		Gfx.strokeRound(g, x, y, w, h, 5, Colors.BORDER);
		for (int i = 0; i < SLOTS.length; i++) {
			ItemStack stack = mc.player.getItemBySlot(SLOTS[i]);
			int ix = horizontal ? x + 4 + i * 18 : x + 4;
			int iy = horizontal ? y + 4 : y + 4 + i * 18;
			if (stack.isEmpty()) {
				Gfx.strokeRound(g, ix, iy, 16, 16, 3, Colors.withAlpha(Colors.TEXT_DIM, 60));
				continue;
			}
			g.renderItem(stack, ix, iy);
			g.renderItemDecorations(Gfx.font(), stack, ix, iy);
		}
		size(w, h);
	}
}
