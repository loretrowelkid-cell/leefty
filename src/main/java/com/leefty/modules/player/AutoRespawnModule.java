package com.leefty.modules.player;

import com.leefty.event.TickEvent;
import com.leefty.module.Category;
import com.leefty.module.Module;
import com.leefty.setting.NumberSetting;

public final class AutoRespawnModule extends Module {
	private final NumberSetting delay = add(new NumberSetting("Delay (Ticks)", 10, 0, 60, 2));
	private int deadTicks;

	public AutoRespawnModule() {
		super("AutoRespawn", "Wiederbelebt dich automatisch nach dem Tod", Category.PLAYER);
		listen(TickEvent.class, e -> {
			if (mc.player == null || !mc.player.isDeadOrDying()) {
				deadTicks = 0;
				return;
			}
			if (++deadTicks >= delay.asInt()) {
				mc.player.respawn();
				deadTicks = 0;
			}
		});
	}
}
