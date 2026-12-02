package com.leefty.modules.movement;

import com.leefty.event.TickEvent;
import com.leefty.module.Category;
import com.leefty.module.Module;
import com.leefty.setting.BoolSetting;
import com.leefty.setting.NumberSetting;

import net.minecraft.world.phys.Vec3;

/**
 * Noclip-Flug: Der Spieler bewegt sich ohne Kollision frei durch die Welt und kann beim Ausschalten
 * an den Startpunkt zurueckgesetzt werden. Gedacht fuer Singleplayer und eigene Testserver.
 */
public final class FreeCamModule extends Module {
	private final NumberSetting speed = add(new NumberSetting("Speed", 0.6, 0.1, 3.0, 0.1));
	private final BoolSetting returnToStart = add(new BoolSetting("Return To Start", true));
	private Vec3 start;

	public FreeCamModule() {
		super("FreeCam", "Noclip-Flug mit Rueckkehr zum Startpunkt", Category.MOVEMENT);
		listen(TickEvent.class, e -> tick());
	}

	@Override
	protected void onEnable() {
		start = mc.player != null ? mc.player.position() : null;
	}

	@Override
	protected void onDisable() {
		if (mc.player == null) {
			return;
		}
		mc.player.noPhysics = false;
		mc.player.setDeltaMovement(Vec3.ZERO);
		if (returnToStart.on() && start != null) {
			mc.player.setPos(start.x, start.y, start.z);
		}
		start = null;
	}

	private void tick() {
		if (mc.player == null) {
			return;
		}
		double yaw = Math.toRadians(mc.player.getYRot());
		Vec3 forward = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw));
		Vec3 right = new Vec3(-Math.cos(yaw), 0, -Math.sin(yaw));

		Vec3 move = Vec3.ZERO;
		if (mc.options.keyUp.isDown()) {
			move = move.add(forward);
		}
		if (mc.options.keyDown.isDown()) {
			move = move.subtract(forward);
		}
		if (mc.options.keyRight.isDown()) {
			move = move.add(right);
		}
		if (mc.options.keyLeft.isDown()) {
			move = move.subtract(right);
		}
		if (mc.options.keyJump.isDown()) {
			move = move.add(0, 1, 0);
		}
		if (mc.options.keyShift.isDown()) {
			move = move.add(0, -1, 0);
		}
		if (move.lengthSqr() > 0) {
			move = move.normalize().scale(speed.get());
		}
		mc.player.noPhysics = true;
		mc.player.setOnGround(false);
		mc.player.fallDistance = 0;
		mc.player.setDeltaMovement(move);
	}
}
