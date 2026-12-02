package com.leefty;

import com.leefty.config.ConfigManager;
import com.leefty.event.EventBus;
import com.leefty.event.Render2DEvent;
import com.leefty.event.Render3DEvent;
import com.leefty.event.TickEvent;
import com.leefty.gui.LeeftyScreen;
import com.leefty.module.ModuleManager;
import com.leefty.modules.render.CrosshairModule;
import com.leefty.render.ShapeRenderer;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

public final class LeeftyClient implements ClientModInitializer {
	private static KeyMapping menuKey;

	@Override
	public void onInitializeClient() {
		ModuleManager.init();
		ConfigManager.load(ConfigManager.DEFAULT_PROFILE);

		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(Leefty.ID, "main"));
		menuKey = KeyBindingHelper.registerKeyBinding(
				new KeyMapping("key.leefty.menu", InputConstants.Type.KEYSYM, InputConstants.KEY_RSHIFT, category));

		ClientTickEvents.END_CLIENT_TICK.register(this::onTick);

		// HUD-Elemente und eigenes Fadenkreuz
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
				Identifier.fromNamespaceAndPath(Leefty.ID, "hud"), (graphics, deltaTracker) -> {
					Minecraft mc = Minecraft.getInstance();
					if (mc.options.hideGui || mc.player == null) {
						return;
					}
					EventBus.post(new Render2DEvent(graphics, deltaTracker.getGameTimeDeltaPartialTick(false),
							mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight()));
				});
		HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR,
				original -> ModuleManager.get(CrosshairModule.class).wrap(original));

		WorldRenderEvents.BEFORE_TRANSLUCENT.register(this::onWorldRender);

		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
			ConfigManager.save(ConfigManager.current());
			ModuleManager.shutdownAll();
			ShapeRenderer.INSTANCE.close();
		});
		Leefty.LOGGER.info("Leefty {} geladen", Leefty.VERSION);
	}

	private void onTick(Minecraft client) {
		while (menuKey.consumeClick()) {
			if (client.screen == null && client.level != null) {
				client.setScreen(new LeeftyScreen());
			}
		}
		if (client.player != null && client.level != null) {
			EventBus.post(TickEvent.INSTANCE);
		}
	}

	private void onWorldRender(WorldRenderContext context) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.player == null) {
			return;
		}
		PoseStack matrices = context.matrices();
		Vec3 camera = context.worldState().cameraRenderState.pos;
		ShapeRenderer shapes = ShapeRenderer.INSTANCE;
		shapes.begin(matrices.last().pose(), camera);
		EventBus.post(new Render3DEvent(shapes, mc.getDeltaTracker().getGameTimeDeltaPartialTick(false), camera));
		shapes.flush(mc);
	}
}
