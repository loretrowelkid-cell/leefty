package com.leefty.modules.movement;

import com.leefty.event.TickEvent;
import com.leefty.module.Category;
import com.leefty.module.Module;
import com.leefty.setting.NumberSetting;

import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class StepModule extends Module {
	private static final double VANILLA_STEP = 0.6;
	private final NumberSetting height = add(new NumberSetting("Height", 1.0, 0.6, 2.5, 0.1));

	public StepModule() {
		super("Step", "Hoehere Stufen ohne Springen", Category.MOVEMENT);
		listen(TickEvent.class, e -> {
			AttributeInstance step = mc.player == null ? null : mc.player.getAttribute(Attributes.STEP_HEIGHT);
			if (step != null) {
				step.setBaseValue(height.get());
			}
		});
	}

	@Override
	protected void onDisable() {
		if (mc.player != null) {
			AttributeInstance step = mc.player.getAttribute(Attributes.STEP_HEIGHT);
			if (step != null) {
				step.setBaseValue(VANILLA_STEP);
			}
		}
	}
}
