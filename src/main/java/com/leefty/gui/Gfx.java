package com.leefty.gui;

import com.leefty.util.Colors;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** Kleine Zeichenhelfer: abgerundete Flaechen, Text, Blaetter. Alle Koordinaten in GUI-Pixeln. */
public final class Gfx {
	private Gfx() {
	}

	public static Font font() {
		return Minecraft.getInstance().font;
	}

	private static int inset(int r, int row, int h) {
		int d = Math.min(row, h - 1 - row);
		if (d >= r) {
			return 0;
		}
		double yy = r - d - 0.5;
		return (int) Math.round(r - Math.sqrt(r * r - yy * yy));
	}

	public static void fillRound(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
		if (w <= 0 || h <= 0 || Colors.alpha(color) == 0) {
			return;
		}
		r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
		if (r == 0) {
			g.fill(x, y, x + w, y + h, color);
			return;
		}
		for (int i = 0; i < r; i++) {
			int in = inset(r, i, h);
			g.fill(x + in, y + i, x + w - in, y + i + 1, color);
			g.fill(x + in, y + h - 1 - i, x + w - in, y + h - i, color);
		}
		g.fill(x, y + r, x + w, y + h - r, color);
	}

	public static void strokeRound(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
		if (w <= 2 || h <= 2 || Colors.alpha(color) == 0) {
			return;
		}
		r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
		int top = inset(r, 0, h);
		g.fill(x + top, y, x + w - top, y + 1, color);
		g.fill(x + top, y + h - 1, x + w - top, y + h, color);
		for (int i = 1; i < h - 1; i++) {
			int a = inset(r, i, h);
			int b = i < h / 2 ? inset(r, i - 1, h) : inset(r, i + 1, h);
			int end = Math.max(a + 1, b);
			g.fill(x + a, y + i, x + end, y + i + 1, color);
			g.fill(x + w - end, y + i, x + w - a, y + i + 1, color);
		}
	}

	public static void text(GuiGraphics g, String text, int x, int y, int color) {
		if (Colors.alpha(color) < 5) {
			return;
		}
		g.drawString(font(), text, x, y, color, false);
	}

	public static void textShadow(GuiGraphics g, String text, int x, int y, int color) {
		if (Colors.alpha(color) < 5) {
			return;
		}
		g.drawString(font(), text, x, y, color, true);
	}

	public static int width(String text) {
		return font().width(text);
	}

	public static void centered(GuiGraphics g, String text, int cx, int y, int color) {
		text(g, text, cx - width(text) / 2, y, color);
	}

	public static void scaledText(GuiGraphics g, String text, int x, int y, float scale, int color) {
		var pose = g.pose();
		pose.pushMatrix();
		pose.translate(x, y);
		pose.scale(scale, scale);
		text(g, text, 0, 0, color);
		pose.popMatrix();
	}

	/** Ein kleines Blatt, gedreht um {@code rotation} (Bogenmass), Mittelpunkt bei (x, y). */
	public static void leaf(GuiGraphics g, float x, float y, float scale, float rotation, int color) {
		if (Colors.alpha(color) < 5) {
			return;
		}
		int vein = (color & 0xFF000000) | (Colors.lerp(0xFF000000 | color, 0xFF000000, 0.35f) & 0xFFFFFF);
		var pose = g.pose();
		pose.pushMatrix();
		pose.translate(x, y);
		pose.rotate(rotation);
		pose.scale(scale, scale);
		g.fill(-3, -2, 3, 2, color);
		g.fill(-4, -1, 4, 1, color);
		g.fill(-3, 0, 5, 1, vein);
		g.fill(4, 0, 6, 1, vein);
		pose.popMatrix();
	}

	/** Horizontale Farbtonleiste. */
	public static void hueBar(GuiGraphics g, int x, int y, int w, int h) {
		for (int i = 0; i < w; i++) {
			g.fill(x + i, y, x + i + 1, y + h, Colors.hsv(i / (float) w, 0.85f, 1f));
		}
	}
}
