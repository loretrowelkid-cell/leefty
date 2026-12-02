package com.leefty.modules.render;

import com.leefty.event.Render3DEvent;
import com.leefty.module.Category;
import com.leefty.module.Module;
import com.leefty.setting.BoolSetting;
import com.leefty.setting.ColorSetting;
import com.leefty.setting.NumberSetting;
import com.leefty.util.Colors;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class EspModule extends Module {
	private final BoolSetting players = add(new BoolSetting("Players", true));
	private final BoolSetting mobs = add(new BoolSetting("Mobs", true));
	private final BoolSetting items = add(new BoolSetting("Items", true));
	private final ColorSetting playerColor = add(new ColorSetting("Player Color", Colors.GOLD));
	private final ColorSetting hostileColor = add(new ColorSetting("Hostile Color", Colors.RED));
	private final ColorSetting passiveColor = add(new ColorSetting("Passive Color", Colors.GREEN));
	private final ColorSetting itemColor = add(new ColorSetting("Item Color", Colors.ORANGE));
	private final NumberSetting outlineWidth = add(new NumberSetting("Outline Width", 2, 1, 8, 0.5));
	private final NumberSetting fillAlpha = add(new NumberSetting("Fill Alpha", 30, 0, 120, 5));
	private final NumberSetting range = add(new NumberSetting("Range", 64, 8, 128, 4));

	public EspModule() {
		super("ESP", "Outline fuer Spieler, Mobs und Items", Category.RENDER);
		listen(Render3DEvent.class, this::render);
	}

	private void render(Render3DEvent event) {
		if (mc.level == null || mc.player == null) {
			return;
		}
		double maxSq = range.get() * range.get();
		for (Entity entity : mc.level.entitiesForRendering()) {
			if (entity == mc.player || entity.isRemoved() || entity.distanceToSqr(mc.player) > maxSq) {
				continue;
			}
			int color = colorFor(entity);
			if (color == 0) {
				continue;
			}
			Vec3 p = entity.getPosition(event.partialTick());
			AABB box = entity.getBoundingBox().move(p.x - entity.getX(), p.y - entity.getY(), p.z - entity.getZ());
			if (entity instanceof ItemEntity) {
				box = box.inflate(0.06);
			}
			double dist = Math.sqrt(entity.distanceToSqr(event.camera()));
			double thickness = outlineWidth.get() * 0.01 * (1 + dist / 10);
			if (fillAlpha.asInt() > 0) {
				event.shapes().box(box, Colors.withAlpha(color, fillAlpha.asInt()));
			}
			event.shapes().outline(box, thickness, Colors.withAlpha(color, 235));
		}
	}

	/** Liefert 0, wenn die Entity nicht angezeigt werden soll. */
	private int colorFor(Entity entity) {
		if (entity instanceof Player) {
			return players.on() ? playerColor.rgb() : 0;
		}
		if (entity instanceof ItemEntity) {
			return items.on() ? itemColor.rgb() : 0;
		}
		if (entity instanceof LivingEntity && !(entity instanceof ArmorStand)) {
			if (!mobs.on()) {
				return 0;
			}
			return entity instanceof Enemy ? hostileColor.rgb() : passiveColor.rgb();
		}
		return 0;
	}
}
