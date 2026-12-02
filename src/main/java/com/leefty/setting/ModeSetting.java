package com.leefty.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class ModeSetting extends Setting<String> {
	private final String[] modes;

	public ModeSetting(String name, String defaultMode, String... modes) {
		super(name, defaultMode);
		this.modes = modes;
	}

	public String[] getModes() {
		return modes;
	}

	public boolean is(String mode) {
		return value.equalsIgnoreCase(mode);
	}

	public void cycle(int direction) {
		int index = 0;
		for (int i = 0; i < modes.length; i++) {
			if (modes[i].equalsIgnoreCase(value)) {
				index = i;
				break;
			}
		}
		value = modes[Math.floorMod(index + direction, modes.length)];
	}

	@Override
	public JsonElement save() {
		return new JsonPrimitive(value);
	}

	@Override
	public void load(JsonElement element) {
		if (element != null && element.isJsonPrimitive()) {
			String candidate = element.getAsString();
			for (String mode : modes) {
				if (mode.equalsIgnoreCase(candidate)) {
					value = mode;
					return;
				}
			}
		}
	}
}
