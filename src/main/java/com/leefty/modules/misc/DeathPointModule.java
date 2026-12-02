package com.leefty.modules.misc;

import com.leefty.event.TickEvent;
import com.leefty.module.Category;
import com.leefty.module.Module;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/** Schreibt die Todeskoordinaten in den Chat und zeigt sie als Info in der Modulliste. */
public final class DeathPointModule extends Module {
	private BlockPos lastDeath;
	private boolean wasDead;

	public DeathPointModule() {
		super("DeathPoint", "Merkt sich, wo du gestorben bist", Category.MISC);
		listen(TickEvent.class, e -> {
			if (mc.player == null) {
				return;
			}
			boolean dead = mc.player.isDeadOrDying();
			if (dead && !wasDead) {
				lastDeath = mc.player.blockPosition();
				mc.player.displayClientMessage(Component.literal("§6[Leefty] §fTodespunkt: "
						+ lastDeath.getX() + " " + lastDeath.getY() + " " + lastDeath.getZ()), false);
			}
			wasDead = dead;
		});
	}

	@Override
	public String getInfo() {
		return lastDeath == null ? null : lastDeath.getX() + " " + lastDeath.getY() + " " + lastDeath.getZ();
	}
}
