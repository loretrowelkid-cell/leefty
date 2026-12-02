package com.leefty.modules.misc;

import com.leefty.config.ConfigManager;
import com.leefty.event.TickEvent;
import com.leefty.module.Category;
import com.leefty.module.Module;
import com.leefty.setting.NumberSetting;

/** Speichert das aktuelle Profil in regelmaessigen Abstaenden. */
public final class AutoSaveModule extends Module {
	private final NumberSetting minutes = add(new NumberSetting("Interval (Min)", 5, 1, 30, 1));
	private int ticks;

	public AutoSaveModule() {
		super("AutoSave", "Speichert dein Profil automatisch", Category.MISC);
		hideFromList();
		listen(TickEvent.class, e -> {
			if (++ticks >= minutes.asInt() * 1200) {
				ticks = 0;
				ConfigManager.save(ConfigManager.current());
			}
		});
	}

	@Override
	protected void onEnable() {
		ticks = 0;
	}
}
