package com.leefty.modules.render;

import com.leefty.event.TickEvent;
import com.leefty.module.Category;
import com.leefty.module.Module;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** Clientseitiger Nachtsicht-Effekt, ohne Partikel und Icon. */
public final class FullbrightModule extends Module {
	public FullbrightModule() {
		super("Fullbright", "Volle Helligkeit ueberall", Category.RENDER);
		listen(TickEvent.class, e -> {
			if (mc.player != null) {
				mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 420, 0, false, false, false));
			}
		});
	}

	@Override
	protected void onDisable() {
		if (mc.player != null) {
			mc.player.removeEffect(MobEffects.NIGHT_VISION);
		}
	}
}
