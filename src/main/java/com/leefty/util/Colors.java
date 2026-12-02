package com.leefty.util;

public final class Colors {
	// Herbstpalette
	public static final int PANEL = 0xEB141C16;
	public static final int SIDEBAR = 0xF00F150F;
	public static final int CARD = 0xD0222C25;
	public static final int CARD_HOVER = 0xE02B382F;
	public static final int FIELD = 0xFF101712;
	public static final int ORANGE = 0xFFF28C28;
	public static final int RED = 0xFFD9482B;
	public static final int GOLD = 0xFFF2B84B;
	public static final int BROWN = 0xFF8B5A2B;
	public static final int GREEN = 0xFF5C8A4D;
	public static final int TEXT = 0xFFF5E9D6;
	public static final int TEXT_DIM = 0xFFB8A58C;
	public static final int BORDER = 0x55F2B84B;

	public static final int[] PRESETS = {
			ORANGE, RED, GOLD, BROWN, GREEN, 0xFFE8D5B0, 0xFFC77DFF, 0xFF4FC3F7
	};

	private Colors() {
	}

	public static int alpha(int argb) {
		return argb >>> 24;
	}

	public static int withAlpha(int argb, int alpha) {
		return (Math.clamp(alpha, 0, 255) << 24) | (argb & 0xFFFFFF);
	}

	public static int mulAlpha(int argb, float factor) {
		return withAlpha(argb, Math.round(alpha(argb) * Math.clamp(factor, 0f, 1f)));
	}

	public static int lerp(int a, int b, float t) {
		t = Math.clamp(t, 0f, 1f);
		int aa = Math.round(alpha(a) + (alpha(b) - alpha(a)) * t);
		int ar = Math.round(((a >> 16) & 255) + (((b >> 16) & 255) - ((a >> 16) & 255)) * t);
		int ag = Math.round(((a >> 8) & 255) + (((b >> 8) & 255) - ((a >> 8) & 255)) * t);
		int ab = Math.round((a & 255) + ((b & 255) - (a & 255)) * t);
		return (aa << 24) | (ar << 16) | (ag << 8) | ab;
	}

	public static int hsv(float h, float s, float v) {
		h = h - (float) Math.floor(h);
		float c = v * s;
		float x = c * (1 - Math.abs((h * 6) % 2 - 1));
		float m = v - c;
		float r, g, b;
		int sector = (int) (h * 6);
		switch (sector) {
			case 0 -> { r = c; g = x; b = 0; }
			case 1 -> { r = x; g = c; b = 0; }
			case 2 -> { r = 0; g = c; b = x; }
			case 3 -> { r = 0; g = x; b = c; }
			case 4 -> { r = x; g = 0; b = c; }
			default -> { r = c; g = 0; b = x; }
		}
		int ri = Math.round((r + m) * 255);
		int gi = Math.round((g + m) * 255);
		int bi = Math.round((b + m) * 255);
		return 0xFF000000 | (ri << 16) | (gi << 8) | bi;
	}

	/** Liefert den Farbton (0..1) einer Farbe. */
	public static float hue(int argb) {
		float r = ((argb >> 16) & 255) / 255f;
		float g = ((argb >> 8) & 255) / 255f;
		float b = (argb & 255) / 255f;
		float max = Math.max(r, Math.max(g, b));
		float min = Math.min(r, Math.min(g, b));
		float d = max - min;
		if (d == 0) {
			return 0;
		}
		float h;
		if (max == r) {
			h = ((g - b) / d) % 6;
		} else if (max == g) {
			h = (b - r) / d + 2;
		} else {
			h = (r - g) / d + 4;
		}
		h /= 6f;
		return h < 0 ? h + 1 : h;
	}

	/** Sanfter Herbstverlauf Rot -> Orange -> Gold -> Gruen (t zyklisch). */
	public static int autumn(float t) {
		t = t - (float) Math.floor(t);
		int[] stops = {RED, ORANGE, GOLD, GREEN, RED};
		float f = t * (stops.length - 1);
		int i = Math.min((int) f, stops.length - 2);
		return lerp(stops[i], stops[i + 1], f - i);
	}
}
