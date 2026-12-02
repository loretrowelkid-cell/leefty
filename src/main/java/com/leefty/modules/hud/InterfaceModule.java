package com.leefty.modules.hud;

import com.leefty.module.Category;
import com.leefty.module.Module;
import com.leefty.setting.BoolSetting;
import com.leefty.setting.NumberSetting;

/** Einstellungen fuer das Leefty-Menue selbst. Ausgeschaltet: keine Animationen, keine Blaetter. */
public final class InterfaceModule extends Module {
	public final BoolSetting leaves = add(new BoolSetting("Falling Leaves", true));
	public final NumberSetting leafCount = add(new NumberSetting("Leaf Count", 36, 8, 90, 2))
			.visibleIf(() -> leaves.on());
	public final NumberSetting animSpeed = add(new NumberSetting("Animation Speed", 1.0, 0.5, 2.0, 0.1));
	public final BoolSetting descriptions = add(new BoolSetting("Show Descriptions", true));

	public InterfaceModule() {
		super("Interface", "Aussehen und Animationen des Menues", Category.HUD);
		hideFromList();
	}
}
