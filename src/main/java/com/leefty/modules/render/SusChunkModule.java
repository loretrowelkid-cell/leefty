package com.leefty.modules.render;

import java.util.HashSet;
import java.util.Set;

import com.leefty.event.Render3DEvent;
import com.leefty.event.TickEvent;
import com.leefty.module.Category;
import com.leefty.module.Module;
import com.leefty.setting.BoolSetting;
import com.leefty.setting.NumberSetting;
import com.leefty.util.ChunkAnalyzer;
import com.leefty.util.ChunkAnalyzer.ChunkInfo;
import com.leefty.util.Colors;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;

/**
 * Hebt Chunks mit auffaellig vielen Container-Bloecken hervor. Der Score ergibt sich aus gewichteten
 * Block-Entities (Shulker 5, Truhe/Fass 2, Spawner 3, Rest 1); Farbe geht von Gold nach Rot.
 */
public final class SusChunkModule extends Module {
	private final NumberSetting range = add(new NumberSetting("Range (Chunks)", 8, 2, 16, 1));
	private final NumberSetting threshold = add(new NumberSetting("Threshold (Score)", 14, 4, 60, 1));
	private final NumberSetting outlineWidth = add(new NumberSetting("Outline Width", 3, 1, 8, 0.5));
	private final NumberSetting fillAlpha = add(new NumberSetting("Fill Alpha", 18, 0, 80, 2));
	private final BoolSetting notify = add(new BoolSetting("Chat Notify", true));

	private final Set<Long> notified = new HashSet<>();
	private int susCount;

	public SusChunkModule() {
		super("SusChunks", "Hebt ungewoehnlich dichte Chunks hervor", Category.RENDER);
		listen(TickEvent.class, e -> tick());
		listen(Render3DEvent.class, this::render);
	}

	@Override
	protected void onEnable() {
		notified.clear();
	}

	@Override
	public String getInfo() {
		return susCount > 0 ? String.valueOf(susCount) : null;
	}

	private void tick() {
		if (mc.level == null || mc.player == null) {
			return;
		}
		ChunkAnalyzer.request(mc.level, mc.player, range.asInt(), 40);
		ChunkPos center = mc.player.chunkPosition();
		int count = 0;
		for (ChunkInfo info : ChunkAnalyzer.results()) {
			if (!isSus(info, center)) {
				continue;
			}
			count++;
			if (notify.on() && notified.add(info.pos.toLong())) {
				mc.player.displayClientMessage(Component.literal("§c[Leefty] §fSUS-Chunk bei "
						+ info.pos.getMiddleBlockX() + " / " + info.pos.getMiddleBlockZ()
						+ " (Score " + info.score + ")"), false);
			}
		}
		susCount = count;
	}

	private boolean isSus(ChunkInfo info, ChunkPos center) {
		return info.score >= threshold.asInt()
				&& Math.abs(info.pos.x - center.x) <= range.asInt()
				&& Math.abs(info.pos.z - center.z) <= range.asInt();
	}

	private void render(Render3DEvent event) {
		if (mc.player == null) {
			return;
		}
		ChunkPos center = mc.player.chunkPosition();
		for (ChunkInfo info : ChunkAnalyzer.results()) {
			if (!isSus(info, center)) {
				continue;
			}
			float heat = Math.clamp((info.score - threshold.asInt()) / (float) threshold.asInt(), 0f, 1f);
			int color = Colors.lerp(Colors.GOLD, Colors.RED, heat);
			AABB box = new AABB(info.pos.getMinBlockX(), info.minY - 1, info.pos.getMinBlockZ(),
					info.pos.getMinBlockX() + 16, info.maxY + 2, info.pos.getMinBlockZ() + 16);
			double dist = Math.sqrt(box.getCenter().distanceToSqr(event.camera()));
			double thickness = outlineWidth.get() * 0.01 * (1 + dist / 20);
			if (fillAlpha.asInt() > 0) {
				event.shapes().box(box, Colors.withAlpha(color, fillAlpha.asInt()));
			}
			event.shapes().outline(box, thickness, Colors.withAlpha(color, 235));
		}
	}
}
