package com.leefty.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

import com.google.gson.JsonObject;
import com.leefty.Leefty;
import com.leefty.event.Event;
import com.leefty.event.EventBus;
import com.leefty.setting.Setting;

import net.minecraft.client.Minecraft;

public abstract class Module {
	protected static final Minecraft mc = Minecraft.getInstance();

	private final String name;
	private final String description;
	private final Category category;
	private final List<Setting<?>> settings = new ArrayList<>();
	private boolean enabled;
	private boolean listed = true;

	protected Module(String name, String description, Category category) {
		this.name = name;
		this.description = description;
		this.category = category;
	}

	public final String getName() {
		return name;
	}

	public final String getDescription() {
		return description;
	}

	public final Category getCategory() {
		return category;
	}

	public final List<Setting<?>> getSettings() {
		return Collections.unmodifiableList(settings);
	}

	public final boolean isEnabled() {
		return enabled;
	}

	/** Ob das Modul in der HUD-Modulliste auftaucht. */
	public final boolean isListed() {
		return listed;
	}

	protected final void hideFromList() {
		this.listed = false;
	}

	public final void toggle() {
		setEnabled(!enabled);
	}

	public final void setEnabled(boolean value) {
		if (enabled == value) {
			return;
		}
		enabled = value;
		try {
			if (value) {
				onEnable();
			} else {
				onDisable();
			}
		} catch (Throwable t) {
			Leefty.LOGGER.error("Fehler beim Umschalten von {}", name, t);
		}
	}

	/** Beim Beenden: Aufraeumen (z. B. geaenderte Optionen zuruecksetzen), ohne den Zustand zu aendern. */
	public final void shutdown() {
		if (enabled) {
			try {
				onDisable();
			} catch (Throwable t) {
				Leefty.LOGGER.error("Fehler beim Beenden von {}", name, t);
			}
		}
	}

	protected void onEnable() {
	}

	protected void onDisable() {
	}

	/** Zusatzinfo hinter dem Modulnamen in der Modulliste, z. B. eine Anzahl. */
	public String getInfo() {
		return null;
	}

	protected final <S extends Setting<?>> S add(S setting) {
		settings.add(setting);
		return setting;
	}

	protected final <T extends Event> void listen(Class<T> type, Consumer<T> handler) {
		EventBus.subscribe(type, this::isEnabled, handler);
	}

	protected void saveExtra(JsonObject json) {
	}

	protected void loadExtra(JsonObject json) {
	}

	public final JsonObject save() {
		JsonObject json = new JsonObject();
		json.addProperty("enabled", enabled);
		JsonObject values = new JsonObject();
		for (Setting<?> setting : settings) {
			values.add(setting.getName(), setting.save());
		}
		json.add("settings", values);
		saveExtra(json);
		return json;
	}

	public final void load(JsonObject json) {
		if (json.has("settings") && json.get("settings").isJsonObject()) {
			JsonObject values = json.getAsJsonObject("settings");
			for (Setting<?> setting : settings) {
				if (values.has(setting.getName())) {
					setting.load(values.get(setting.getName()));
				}
			}
		}
		loadExtra(json);
		if (json.has("enabled") && json.get("enabled").isJsonPrimitive()) {
			setEnabled(json.get("enabled").getAsBoolean());
		}
	}
}
