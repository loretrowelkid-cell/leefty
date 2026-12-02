package com.leefty.modules.render;

import com.leefty.event.Render2DEvent;
import com.leefty.gui.Gfx;
import com.leefty.module.Category;
import com.leefty.module.Module;
import com.leefty.setting.BoolSetting;
import com.leefty.setting.ColorSetting;
import com.leefty.setting.ModeSetting;
import com.leefty.util.Colors;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

/** Leuchtender Umriss um den aktuell gehaltenen Gegenstand in der Hotbar. */
public final class ItemOutlineModule extends Module {
	private final ModeSetting mode = add(new ModeSetting("Mode", "Pulse", "Pulse", "Autumn", "Solid"));
	private final ColorSetting color = add(new ColorSetting("Color", Colors.ORANGE))
			.visibleIf(() -> !mode.is("Autumn"));
	private final BoolSetting toolsOnly = add(new BoolSetting("Only Tools & Gear", false));

	public ItemOutlineModule() {
		super("ItemOutline", "Umriss um Tools und Items in der Hand", Category.RENDER);
		listen(Render2DEvent.class, this::render);
	}

	private void render(Render2DEvent event) {
		if (mc.player == null) {
			return;
		}
		ItemStack stack = mc.player.getMainHandItem();
		if (stack.isEmpty()) {
			return;
		}
		if (toolsOnly.on() && !(stack.has(DataComponents.TOOL) || stack.isDamageableItem())) {
			return;
		}
		int slot = mc.player.getInventory().getSelectedSlot();
		int x = event.width() / 2 - 90 + slot * 20;
		int y = event.height() - 21;

		double time = System.currentTimeMillis() / 1000.0;
		int base = mode.is("Autumn") ? Colors.autumn((float) (time * 0.18)) : color.rgb();
		float pulse = mode.is("Pulse") ? (float) (0.6 + 0.4 * Math.sin(time * 3.0)) : 1f;

		Gfx.strokeRound(event.graphics(), x - 2, y - 2, 24, 24, 6, Colors.withAlpha(base, Math.round(70 * pulse)));
		Gfx.strokeRound(event.graphics(), x - 1, y - 1, 22, 22, 5, Colors.withAlpha(base, Math.round(140 * pulse)));
		Gfx.strokeRound(event.graphics(), x, y, 20, 20, 4, Colors.withAlpha(base, Math.round(255 * pulse)));
	}
}
