package com.leefty.modules.render;

import com.leefty.event.TickEvent;
import com.leefty.module.Category;
import com.leefty.module.Module;
import com.leefty.setting.BoolSetting;

import net.minecraft.client.ParticleStatus;

/**
 * Blendet Effekte ueber die vorhandenen Spieloptionen aus (kein Eingriff in den Renderer).
 * Die urspruenglichen Werte werden beim Ausschalten und beim Beenden wiederhergestellt.
 */
public final class NoRenderModule extends Module {
	private final BoolSetting particles = add(new BoolSetting("Particles", true));
	private final BoolSetting hurtCam = add(new BoolSetting("Hurt Camera", true));
	private final BoolSetting bobbing = add(new BoolSetting("View Bobbing", false));
	private final BoolSetting fovEffects = add(new BoolSetting("FOV Effects", false));

	private ParticleStatus savedParticles;
	private double savedTilt;
	private boolean savedBob;
	private double savedFovEffects;

	public NoRenderModule() {
		super("NoRender", "Schaltet Partikel, Hurt-Cam und Wackeln ab", Category.RENDER);
		listen(TickEvent.class, e -> apply());
	}

	@Override
	protected void onEnable() {
		savedParticles = mc.options.particles().get();
		savedTilt = mc.options.damageTiltStrength().get();
		savedBob = mc.options.bobView().get();
		savedFovEffects = mc.options.fovEffectScale().get();
	}

	@Override
	protected void onDisable() {
		if (savedParticles != null) {
			mc.options.particles().set(savedParticles);
			mc.options.damageTiltStrength().set(savedTilt);
			mc.options.bobView().set(savedBob);
			mc.options.fovEffectScale().set(savedFovEffects);
			savedParticles = null;
		}
	}

	private void apply() {
		if (savedParticles == null) {
			return;
		}
		mc.options.particles().set(particles.on() ? ParticleStatus.MINIMAL : savedParticles);
		mc.options.damageTiltStrength().set(hurtCam.on() ? 0.0 : savedTilt);
		mc.options.bobView().set(bobbing.on() ? false : savedBob);
		mc.options.fovEffectScale().set(fovEffects.on() ? 0.0 : savedFovEffects);
	}
}
