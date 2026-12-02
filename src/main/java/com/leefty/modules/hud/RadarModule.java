package com.leefty.modules.hud;

import com.leefty.gui.Gfx;
import com.leefty.module.HudModule;
import com.leefty.setting.BoolSetting;
import com.leefty.setting.NumberSetting;
import com.leefty.util.Colors;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Radar: Mobs, Spieler und Items in der Naehe, wahlweise mit der Blickrichtung nach oben. */
public final class RadarModule extends HudModule {
	private final NumberSetting size = add(new NumberSetting("Size", 90, 60, 160, 10));
	private final NumberSetting range = add(new NumberSetting("Range", 32, 8, 96, 4));
	private final BoolSetting players = add(new BoolSetting("Players", true));
	private final BoolSetting mobs = add(new BoolSetting("Mobs", true));
	private final BoolSetting items = add(new BoolSetting("Items", true));
	private final BoolSetting rotate = add(new BoolSetting("Rotate With View", true));

	public RadarModule() {
		super("Radar", "Mobs und Items in der Naehe", 6, 80, false);
	}

	@Override
	protected void render(GuiGraphics g, int x, int y, float partialTick) {
		if (mc.player == null || mc.level == null) {
			return;
		}
		int s = size.asInt();
		int cx = x + s / 2;
		int cy = y + s / 2;
		Gfx.fillRound(g, x, y, s, s, 8, Colors.mulAlpha(Colors.PANEL, 0.92f));
		Gfx.strokeRound(g, x, y, s, s, 8, Colors.BORDER);
		g.fill(x + 6, cy, x + s - 6, cy + 1, Colors.withAlpha(Colors.TEXT_DIM, 40));
		g.fill(cx, y + 6, cx + 1, y + s - 6, Colors.withAlpha(Colors.TEXT_DIM, 40));
		for (int i = 1; i <= 2; i++) {
			int r = (s / 2 - 5) * i / 2;
			ring(g, cx, cy, r, Colors.withAlpha(Colors.TEXT_DIM, 35));
		}

		double yaw = Math.toRadians(mc.player.getYRot());
		double fx = -Math.sin(yaw), fz = Math.cos(yaw);
		double rx = -Math.cos(yaw), rz = -Math.sin(yaw);
		double maxRange = range.get();
		double edge = s / 2.0 - 5;
		Vec3 me = mc.player.getPosition(partialTick);

		for (Entity entity : mc.level.entitiesForRendering()) {
			if (entity == mc.player || entity.isRemoved()) {
				continue;
			}
			int color = colorFor(entity);
			if (color == 0) {
				continue;
			}
			Vec3 p = entity.getPosition(partialTick);
			double dx = p.x - me.x;
			double dz = p.z - me.z;
			if (dx * dx + dz * dz > maxRange * maxRange * 4) {
				continue;
			}
			double sx;
			double sy;
			if (rotate.on()) {
				sx = dx * rx + dz * rz;
				sy = dx * fx + dz * fz;
			} else {
				sx = dx;
				sy = -dz;
			}
			double scale = edge / maxRange;
			double px = sx * scale;
			double py = -sy * scale;
			double len = Math.hypot(px, py);
			if (len > edge) {
				px = px / len * edge;
				py = py / len * edge;
			}
			int dotX = cx + (int) Math.round(px);
			int dotY = cy + (int) Math.round(py);
			g.fill(dotX - 1, dotY - 1, dotX + 2, dotY + 2, 0xB0000000);
			g.fill(dotX, dotY, dotX + 1, dotY + 1, color);
			g.fill(dotX - 1, dotY, dotX + 2, dotY + 1, color);
			g.fill(dotX, dotY - 1, dotX + 1, dotY + 2, color);
		}

		// eigene Position
		g.fill(cx - 1, cy - 1, cx + 2, cy + 2, Colors.TEXT);
		g.fill(cx, cy - 4, cx + 1, cy - 1, Colors.TEXT);
		size(s, s);
	}

	private void ring(GuiGraphics g, int cx, int cy, int r, int color) {
		for (int i = 0; i < 48; i++) {
			double a = i * Math.PI / 24;
			g.fill(cx + (int) Math.round(Math.cos(a) * r), cy + (int) Math.round(Math.sin(a) * r),
					cx + (int) Math.round(Math.cos(a) * r) + 1, cy + (int) Math.round(Math.sin(a) * r) + 1, color);
		}
	}

	private int colorFor(Entity entity) {
		if (entity instanceof Player) {
			return players.on() ? Colors.GOLD : 0;
		}
		if (entity instanceof ItemEntity) {
			return items.on() ? Colors.ORANGE : 0;
		}
		if (entity instanceof LivingEntity && !(entity instanceof ArmorStand)) {
			if (!mobs.on()) {
				return 0;
			}
			return entity instanceof Enemy ? Colors.RED : Colors.GREEN;
		}
		return 0;
	}
}
