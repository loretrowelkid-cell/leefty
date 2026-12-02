package com.leefty.modules.movement;

import com.leefty.event.TickEvent;
import com.leefty.module.Category;
import com.leefty.module.Module;
import com.leefty.setting.NumberSetting;

import net.minecraft.world.entity.player.Abilities;

/** Clientseitiges Fliegen fuer Singleplayer und eigene Testserver mit angepassten Regeln. */
public final class FlightModule extends Module {
	private final NumberSetting speed = add(new NumberSetting("Speed", 0.05, 0.02, 0.5, 0.01));
	private float originalSpeed = 0.05f;

	public FlightModule() {
		super("Flight", "Fliegen mit einstellbarer Geschwindigkeit", Category.MOVEMENT);
		listen(TickEvent.class, e -> {
			if (mc.player == null) {
				return;
			}
			Abilities abilities = mc.player.getAbilities();
			abilities.mayfly = true;
			abilities.flying = true;
			abilities.setFlyingSpeed(speed.asFloat());
		});
	}

	@Override
	protected void onEnable() {
		if (mc.player != null) {
			originalSpeed = mc.player.getAbilities().getFlyingSpeed();
		}
	}

	@Override
	protected void onDisable() {
		if (mc.player == null) {
			return;
		}
		Abilities abilities = mc.player.getAbilities();
		abilities.setFlyingSpeed(originalSpeed);
		if (!mc.player.isCreative() && !mc.player.isSpectator()) {
			abilities.mayfly = false;
			abilities.flying = false;
		}
	}
}
