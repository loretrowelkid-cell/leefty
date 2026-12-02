package com.leefty.module;

import com.google.gson.JsonObject;
import com.leefty.event.Render2DEvent;

import net.minecraft.client.gui.GuiGraphics;

/** Basis fuer verschiebbare HUD-Elemente. Positionen sind GUI-Pixel (skaliert). */
public abstract class HudModule extends Module {
	private final int defaultX;
	private final int defaultY;
	private final boolean anchorRight;
	private int x;
	private int y;
	private int width = 40;
	private int height = 12;
	private boolean placed;

	protected HudModule(String name, String description, int defaultX, int defaultY, boolean anchorRight) {
		super(name, description, Category.HUD);
		this.defaultX = defaultX;
		this.defaultY = defaultY;
		this.anchorRight = anchorRight;
		hideFromList();
		listen(Render2DEvent.class, this::draw);
	}

	private void draw(Render2DEvent event) {
		if (!placed) {
			x = anchorRight ? event.width() - width - defaultX : defaultX;
			y = defaultY;
			placed = true;
		}
		clamp(event.width(), event.height());
		render(event.graphics(), x, y, event.partialTick());
		clamp(event.width(), event.height());
	}

	private void clamp(int screenW, int screenH) {
		x = Math.max(0, Math.min(x, Math.max(0, screenW - width)));
		y = Math.max(0, Math.min(y, Math.max(0, screenH - height)));
	}

	/** Zeichnet das Element an (x, y) und meldet die Groesse per {@link #size(int, int)}. */
	protected abstract void render(GuiGraphics g, int x, int y, float partialTick);

	protected final void size(int w, int h) {
		this.width = w;
		this.height = h;
	}

	public final int getX() {
		return x;
	}

	public final int getY() {
		return y;
	}

	public final int getWidth() {
		return width;
	}

	public final int getHeight() {
		return height;
	}

	public final void moveTo(int newX, int newY) {
		this.x = newX;
		this.y = newY;
		this.placed = true;
	}

	@Override
	protected void saveExtra(JsonObject json) {
		json.addProperty("x", x);
		json.addProperty("y", y);
		json.addProperty("placed", placed);
	}

	@Override
	protected void loadExtra(JsonObject json) {
		if (json.has("placed") && json.get("placed").getAsBoolean()) {
			x = json.get("x").getAsInt();
			y = json.get("y").getAsInt();
			placed = true;
		}
	}
}
