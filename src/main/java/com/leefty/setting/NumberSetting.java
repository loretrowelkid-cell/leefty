package com.leefty.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class NumberSetting extends Setting<Double> {
	private final double min;
	private final double max;
	private final double step;

	public NumberSetting(String name, double defaultValue, double min, double max, double step) {
		super(name, defaultValue);
		this.min = min;
		this.max = max;
		this.step = step;
	}

	public double getMin() {
		return min;
	}

	public double getMax() {
		return max;
	}

	public double getStep() {
		return step;
	}

	@Override
	public void set(Double v) {
		double snapped = step > 0 ? Math.round(v / step) * step : v;
		value = Math.min(max, Math.max(min, snapped));
	}

	public float asFloat() {
		return value.floatValue();
	}

	public int asInt() {
		return (int) Math.round(value);
	}

	public double fraction() {
		return (value - min) / (max - min);
	}

	public String display() {
		if (step >= 1 || value == Math.rint(value)) {
			return String.valueOf(Math.round(value));
		}
		return String.format(java.util.Locale.ROOT, "%.2f", value);
	}

	@Override
	public JsonElement save() {
		return new JsonPrimitive(value);
	}

	@Override
	public void load(JsonElement element) {
		if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
			set(element.getAsDouble());
		}
	}
}
