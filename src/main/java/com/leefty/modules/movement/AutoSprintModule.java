package com.leefty.modules.movement;

import com.leefty.event.TickEvent;
import com.leefty.module.Category;
import com.leefty.module.Module;

public final class AutoSprintModule extends Module {
	public AutoSprintModule() {
		super("AutoSprint", "Sprintet automatisch beim Vorwaertslaufen", Category.MOVEMENT);
		listen(TickEvent.class, e -> {
			if (mc.player == null) {
				return;
			}
			boolean canSprint = mc.options.keyUp.isDown()
					&& !mc.player.isShiftKeyDown()
					&& !mc.player.horizontalCollision
					&& mc.player.getFoodData().getFoodLevel() > 6;
			if (canSprint) {
				mc.options.keySprint.setDown(true);
			}
		});
	}

	@Override
	protected void onDisable() {
		mc.options.keySprint.setDown(false);
	}
}
