package com.leefty.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.leefty.util.Colors;

public class ColorSetting extends Setting<Integer> {
	public ColorSetting(String name, int argb) {
		super(name, 0xFF000000 | argb);
	}

	/** Deckende Farbe (Alpha = 255). */
	public int rgb() {
		return value | 0xFF000000;
	}

	public int withAlpha(int alpha) {
		return Colors.withAlpha(value, alpha);
	}

	public float hue() {
		return Colors.hue(value);
	}

	public void setHue(float hue) {
		value = Colors.hsv(hue, 0.85f, 1f);
	}

	@Override
	public void set(Integer v) {
		value = 0xFF000000 | v;
	}

	@Override
	public JsonElement save() {
		return new JsonPrimitive(String.format("#%06X", value & 0xFFFFFF));
	}

	@Override
	public void load(JsonElement element) {
		if (element == null || !element.isJsonPrimitive()) {
			return;
		}
		try {
			String text = element.getAsString().replace("#", "");
			value = 0xFF000000 | Integer.parseInt(text, 16);
		} catch (NumberFormatException ignored) {
			// ungueltiger Eintrag: Standardwert behalten
		}
	}
}
