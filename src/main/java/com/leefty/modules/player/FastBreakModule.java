package com.leefty.modules.player;

import com.leefty.event.TickEvent;
import com.leefty.module.Category;
import com.leefty.module.Module;
import com.leefty.setting.NumberSetting;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** Schnelleres Abbauen ueber einen clientseitigen Eile-Effekt (Singleplayer / eigene Testserver). */
public final class FastBreakModule extends Module {
	private final NumberSetting level = add(new NumberSetting("Haste Level", 2, 1, 6, 1));

	public FastBreakModule() {
		super("FastBreak", "Schnelleres Abbauen per Eile-Effekt", Category.PLAYER);
		listen(TickEvent.class, e -> {
			if (mc.player != null) {
				mc.player.addEffect(new MobEffectInstance(MobEffects.HASTE, 20, level.asInt() - 1, false, false, false));
			}
		});
	}

	@Override
	protected void onDisable() {
		if (mc.player != null) {
			mc.player.removeEffect(MobEffects.HASTE);
		}
	}
}
