package com.leefty.setting;

import java.util.function.BooleanSupplier;

import com.google.gson.JsonElement;

public abstract class Setting<T> {
	private final String name;
	protected T value;
	private BooleanSupplier visible = () -> true;

	protected Setting(String name, T defaultValue) {
		this.name = name;
		this.value = defaultValue;
	}

	public String getName() {
		return name;
	}

	public T get() {
		return value;
	}

	public void set(T value) {
		this.value = value;
	}

	public boolean isVisible() {
		return visible.getAsBoolean();
	}

	@SuppressWarnings("unchecked")
	public <S extends Setting<T>> S visibleIf(BooleanSupplier condition) {
		this.visible = condition;
		return (S) this;
	}

	public abstract JsonElement save();

	public abstract void load(JsonElement element);
}
