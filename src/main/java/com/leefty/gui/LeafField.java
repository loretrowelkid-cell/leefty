package com.leefty.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.leefty.util.Colors;

import net.minecraft.client.gui.GuiGraphics;

/** Sanft fallende Herbstblaetter als Hintergrundanimation. */
final class LeafField {
	private static final int[] COLORS = {
			Colors.ORANGE, Colors.RED, Colors.GOLD, Colors.BROWN, 0xFFB5651D, Colors.GREEN
	};

	private static final class Leaf {
		float x;
		float y;
		float fall;
		float sway;
		float phase;
		float rotation;
		float spin;
		float scale;
		int color;
	}

	private final List<Leaf> leaves = new ArrayList<>();
	private final Random random = new Random();
	private float time;

	void render(GuiGraphics g, int width, int height, int count, float alpha, float speed, float dt) {
		time += dt * speed;
		while (leaves.size() < count) {
			leaves.add(spawn(width, height, true));
		}
		while (leaves.size() > count) {
			leaves.remove(leaves.size() - 1);
		}
		for (Leaf leaf : leaves) {
			leaf.y += leaf.fall * dt * speed;
			leaf.x += (float) Math.sin(time * 1.3f + leaf.phase) * leaf.sway * dt * speed + 6f * dt * speed;
			leaf.rotation += leaf.spin * dt * speed;
			if (leaf.y > height + 12 || leaf.x > width + 20) {
				Leaf fresh = spawn(width, height, false);
				leaf.x = fresh.x;
				leaf.y = fresh.y;
			}
			float fadeEdge = Math.min(1f, Math.min(leaf.y / 30f + 0.2f, (height - leaf.y) / 40f + 0.2f));
			int color = Colors.withAlpha(leaf.color, Math.round(200 * alpha * Math.max(0f, fadeEdge)));
			Gfx.leaf(g, leaf.x, leaf.y, leaf.scale, leaf.rotation, color);
		}
	}

	private Leaf spawn(int width, int height, boolean anywhere) {
		Leaf leaf = new Leaf();
		leaf.x = random.nextFloat() * (width + 40) - 20;
		leaf.y = anywhere ? random.nextFloat() * height : -10 - random.nextFloat() * 40;
		leaf.fall = 14 + random.nextFloat() * 22;
		leaf.sway = 10 + random.nextFloat() * 18;
		leaf.phase = random.nextFloat() * 6.28f;
		leaf.rotation = random.nextFloat() * 6.28f;
		leaf.spin = (random.nextFloat() - 0.5f) * 1.8f;
		leaf.scale = 0.55f + random.nextFloat() * 0.7f;
		leaf.color = COLORS[random.nextInt(COLORS.length)];
		return leaf;
	}
}
