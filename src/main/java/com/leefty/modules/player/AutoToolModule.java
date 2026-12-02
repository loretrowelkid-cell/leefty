package com.leefty.modules.player;

import com.leefty.event.TickEvent;
import com.leefty.module.Category;
import com.leefty.module.Module;
import com.leefty.setting.BoolSetting;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Waehlt beim Abbauen das schnellste Werkzeug der Hotbar und wechselt danach optional zurueck. */
public final class AutoToolModule extends Module {
	private final BoolSetting switchBack = add(new BoolSetting("Switch Back", true));
	private int previousSlot = -1;

	public AutoToolModule() {
		super("AutoTool", "Waehlt das beste Werkzeug beim Abbauen", Category.PLAYER);
		listen(TickEvent.class, e -> tick());
	}

	@Override
	protected void onDisable() {
		restore();
	}

	private void tick() {
		if (mc.player == null || mc.level == null) {
			return;
		}
		boolean mining = mc.options.keyAttack.isDown()
				&& mc.hitResult instanceof BlockHitResult hit
				&& hit.getType() == HitResult.Type.BLOCK;
		if (!mining) {
			restore();
			return;
		}
		BlockState state = mc.level.getBlockState(((BlockHitResult) mc.hitResult).getBlockPos());
		Inventory inventory = mc.player.getInventory();
		int current = inventory.getSelectedSlot();
		int best = current;
		float bestSpeed = inventory.getItem(current).getDestroySpeed(state);
		for (int slot = 0; slot < 9; slot++) {
			float speed = inventory.getItem(slot).getDestroySpeed(state);
			if (speed > bestSpeed + 0.01f) {
				bestSpeed = speed;
				best = slot;
			}
		}
		if (best != current) {
			if (previousSlot < 0) {
				previousSlot = current;
			}
			inventory.setSelectedSlot(best);
		}
	}

	private void restore() {
		if (previousSlot >= 0 && mc.player != null && switchBack.on()) {
			mc.player.getInventory().setSelectedSlot(previousSlot);
		}
		previousSlot = -1;
	}
}
