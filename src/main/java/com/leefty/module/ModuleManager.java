package com.leefty.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import com.leefty.modules.combat.HitboxesModule;
import com.leefty.modules.hud.ArmorModule;
import com.leefty.modules.hud.CoordinatesModule;
import com.leefty.modules.hud.FpsModule;
import com.leefty.modules.hud.InterfaceModule;
import com.leefty.modules.hud.ModuleListModule;
import com.leefty.modules.hud.RadarModule;
import com.leefty.modules.hud.RegionMapModule;
import com.leefty.modules.hud.TargetInfoModule;
import com.leefty.modules.hud.WatermarkModule;
import com.leefty.modules.misc.AutoSaveModule;
import com.leefty.modules.misc.DeathPointModule;
import com.leefty.modules.movement.AutoSprintModule;
import com.leefty.modules.movement.FlightModule;
import com.leefty.modules.movement.FreeCamModule;
import com.leefty.modules.movement.StepModule;
import com.leefty.modules.player.AutoRespawnModule;
import com.leefty.modules.player.AutoToolModule;
import com.leefty.modules.player.FastBreakModule;
import com.leefty.modules.render.ChunkScannerModule;
import com.leefty.modules.render.CrosshairModule;
import com.leefty.modules.render.CustomFovModule;
import com.leefty.modules.render.EspModule;
import com.leefty.modules.render.FullbrightModule;
import com.leefty.modules.render.ItemOutlineModule;
import com.leefty.modules.render.LightFinderModule;
import com.leefty.modules.render.NoRenderModule;
import com.leefty.modules.render.SusChunkModule;

public final class ModuleManager {
	private static final List<Module> MODULES = new ArrayList<>();

	private ModuleManager() {
	}

	/** Neue Module werden hier mit einer Zeile ergaenzt. */
	public static void init() {
		// Combat
		register(new HitboxesModule());
		// Movement
		register(new AutoSprintModule());
		register(new FlightModule());
		register(new FreeCamModule());
		register(new StepModule());
		// Render
		register(new EspModule());
		register(new ChunkScannerModule());
		register(new SusChunkModule());
		register(new LightFinderModule());
		register(new ItemOutlineModule());
		register(new FullbrightModule());
		register(new CustomFovModule());
		register(new NoRenderModule());
		register(new CrosshairModule());
		// Player
		register(new AutoToolModule());
		register(new FastBreakModule());
		register(new AutoRespawnModule());
		// Misc
		register(new DeathPointModule());
		register(new AutoSaveModule());
		// HUD/GUI
		register(new WatermarkModule());
		register(new ModuleListModule());
		register(new CoordinatesModule());
		register(new FpsModule());
		register(new ArmorModule());
		register(new RadarModule());
		register(new RegionMapModule());
		register(new TargetInfoModule());
		register(new InterfaceModule());

		// Sinnvolle Startkonfiguration, falls noch kein Profil existiert
		get(WatermarkModule.class).setEnabled(true);
		get(ModuleListModule.class).setEnabled(true);
		get(CoordinatesModule.class).setEnabled(true);
		get(FpsModule.class).setEnabled(true);
		get(InterfaceModule.class).setEnabled(true);
		get(AutoSaveModule.class).setEnabled(true);
	}

	private static void register(Module module) {
		MODULES.add(module);
	}

	public static List<Module> all() {
		return Collections.unmodifiableList(MODULES);
	}

	public static List<Module> in(Category category) {
		List<Module> result = new ArrayList<>();
		for (Module module : MODULES) {
			if (module.getCategory() == category) {
				result.add(module);
			}
		}
		return result;
	}

	public static List<Module> search(String query) {
		String needle = query.trim().toLowerCase(Locale.ROOT);
		List<Module> result = new ArrayList<>();
		for (Module module : MODULES) {
			if (module.getName().toLowerCase(Locale.ROOT).contains(needle)) {
				result.add(module);
			}
		}
		return result;
	}

	public static <T extends Module> T get(Class<T> type) {
		for (Module module : MODULES) {
			if (type.isInstance(module)) {
				return type.cast(module);
			}
		}
		throw new IllegalStateException("Modul nicht registriert: " + type.getSimpleName());
	}

	public static void shutdownAll() {
		for (Module module : MODULES) {
			module.shutdown();
		}
	}
}
