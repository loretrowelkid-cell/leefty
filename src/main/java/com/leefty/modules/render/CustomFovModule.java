package com.leefty.modules.render;

import com.leefty.event.TickEvent;
import com.leefty.module.Category;
import com.leefty.module.Module;
import com.leefty.setting.NumberSetting;

/** Setzt das FOV im erlaubten Bereich der Spieloption (30-110) und stellt es beim Ausschalten wieder her. */
public final class CustomFovModule extends Module {
	private final NumberSetting fov = add(new NumberSetting("FOV", 90, 30, 110, 1));
	private int original = -1;

	public CustomFovModule() {
		super("CustomFOV", "Eigenes Sichtfeld", Category.RENDER);
		listen(TickEvent.class, e -> mc.options.fov().set(fov.asInt()));
	}

	@Override
	protected void onEnable() {
		original = mc.options.fov().get();
	}

	@Override
	protected void onDisable() {
		if (original > 0) {
			mc.options.fov().set(original);
			original = -1;
		}
	}
}
