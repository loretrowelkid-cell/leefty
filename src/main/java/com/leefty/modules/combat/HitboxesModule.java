package com.leefty.modules.combat;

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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Zeigt die Trefferboxen lebender Entities an (rein visuell). */
public final class HitboxesModule extends Module {
	private final BoolSetting players = add(new BoolSetting("Players", true));
	private final BoolSetting mobs = add(new BoolSetting("Mobs", true));
	private final ColorSetting color = add(new ColorSetting("Color", Colors.RED));
	private final NumberSetting width = add(new NumberSetting("Line Width", 1.5, 0.5, 6, 0.5));
	private final NumberSetting range = add(new NumberSetting("Range", 24, 4, 64, 2));

	public HitboxesModule() {
		super("Hitboxes", "Sichtbare Trefferboxen", Category.COMBAT);
		listen(Render3DEvent.class, this::render);
	}

	private void render(Render3DEvent event) {
		if (mc.level == null || mc.player == null) {
			return;
		}
		double maxSq = range.get() * range.get();
		for (Entity entity : mc.level.entitiesForRendering()) {
			if (entity == mc.player || entity.isRemoved() || !(entity instanceof LivingEntity)
					|| entity instanceof ArmorStand || entity.distanceToSqr(mc.player) > maxSq) {
				continue;
			}
			boolean isPlayer = entity instanceof Player;
			if (isPlayer ? !players.on() : !mobs.on()) {
				continue;
			}
			Vec3 p = entity.getPosition(event.partialTick());
			AABB box = entity.getBoundingBox()
					.move(p.x - entity.getX(), p.y - entity.getY(), p.z - entity.getZ())
					.inflate(entity.getPickRadius());
			double dist = Math.sqrt(entity.distanceToSqr(event.camera()));
			event.shapes().outline(box, width.get() * 0.01 * (1 + dist / 10), color.withAlpha(235));
		}
	}
}
