package com.leefty.modules.render;

import java.util.HashSet;
import java.util.Set;

import com.leefty.event.Render3DEvent;
import com.leefty.event.TickEvent;
import com.leefty.module.Category;
import com.leefty.module.Module;
import com.leefty.setting.BoolSetting;
import com.leefty.setting.ColorSetting;
import com.leefty.setting.NumberSetting;
import com.leefty.util.ChunkAnalyzer;
import com.leefty.util.ChunkAnalyzer.ChunkInfo;
import com.leefty.util.ChunkAnalyzer.Hit;
import com.leefty.util.ChunkAnalyzer.Kind;
import com.leefty.util.Colors;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;

/** Stash-Finder: markiert Truhen, Faesser, Spawner und Shulkerboxen in geladenen Chunks. */
public final class ChunkScannerModule extends Module {
	private static final int MAX_MARKERS = 600;

	private final NumberSetting range = add(new NumberSetting("Range (Chunks)", 8, 2, 16, 1));
	private final NumberSetting interval = add(new NumberSetting("Scan Interval (Ticks)", 40, 10, 200, 10));
	private final BoolSetting chests = add(new BoolSetting("Chests", true));
	private final BoolSetting barrels = add(new BoolSetting("Barrels", true));
	private final BoolSetting spawners = add(new BoolSetting("Spawners", true));
	private final BoolSetting shulkers = add(new BoolSetting("Shulkers", true));
	private final ColorSetting chestColor = add(new ColorSetting("Chest Color", Colors.GOLD));
	private final ColorSetting barrelColor = add(new ColorSetting("Barrel Color", 0xFFC98B4B));
	private final ColorSetting spawnerColor = add(new ColorSetting("Spawner Color", Colors.RED));
	private final ColorSetting shulkerColor = add(new ColorSetting("Shulker Color", 0xFFC77DFF));
	private final NumberSetting outlineWidth = add(new NumberSetting("Outline Width", 2, 1, 8, 0.5));
	private final NumberSetting fillAlpha = add(new NumberSetting("Fill Alpha", 40, 0, 120, 5));
	private final BoolSetting notify = add(new BoolSetting("Chat Notify", false));

	private final Set<Long> notified = new HashSet<>();
	private int found;

	public ChunkScannerModule() {
		super("ChunkScanner", "Findet Truhen, Faesser, Spawner und Shulker", Category.RENDER);
		listen(TickEvent.class, e -> tick());
		listen(Render3DEvent.class, this::render);
	}

	@Override
	protected void onEnable() {
		notified.clear();
	}

	@Override
	public String getInfo() {
		return found > 0 ? String.valueOf(found) : null;
	}

	private void tick() {
		if (mc.level == null || mc.player == null) {
			return;
		}
		ChunkAnalyzer.request(mc.level, mc.player, range.asInt(), interval.asInt());
		ChunkPos center = mc.player.chunkPosition();
		int count = 0;
		for (ChunkInfo info : ChunkAnalyzer.results()) {
			if (!inRange(info.pos, center)) {
				continue;
			}
			int local = 0;
			for (Hit hit : info.hits) {
				if (colorFor(hit.kind()) != 0) {
					local++;
				}
			}
			count += local;
			if (notify.on() && local > 0 && notified.add(info.pos.toLong())) {
				mc.player.displayClientMessage(Component.literal("§6[Leefty] §fFund in Chunk "
						+ info.pos.x + " / " + info.pos.z + ": " + local + " Markierungen"), false);
			}
		}
		found = count;
	}

	private boolean inRange(ChunkPos pos, ChunkPos center) {
		return Math.abs(pos.x - center.x) <= range.asInt() && Math.abs(pos.z - center.z) <= range.asInt();
	}

	private int colorFor(Kind kind) {
		return switch (kind) {
			case CHEST -> chests.on() ? chestColor.rgb() : 0;
			case BARREL -> barrels.on() ? barrelColor.rgb() : 0;
			case SPAWNER -> spawners.on() ? spawnerColor.rgb() : 0;
			case SHULKER -> shulkers.on() ? shulkerColor.rgb() : 0;
			case OTHER -> 0;
		};
	}

	private void render(Render3DEvent event) {
		if (mc.player == null) {
			return;
		}
		ChunkPos center = mc.player.chunkPosition();
		int drawn = 0;
		for (ChunkInfo info : ChunkAnalyzer.results()) {
			if (!inRange(info.pos, center)) {
				continue;
			}
			for (Hit hit : info.hits) {
				int color = colorFor(hit.kind());
				if (color == 0) {
					continue;
				}
				if (++drawn > MAX_MARKERS) {
					return;
				}
				AABB box = new AABB(hit.pos()).inflate(0.003);
				double dist = Math.sqrt(hit.pos().distToCenterSqr(event.camera()));
				double thickness = outlineWidth.get() * 0.01 * (1 + dist / 12);
				if (fillAlpha.asInt() > 0) {
					event.shapes().box(box, Colors.withAlpha(color, fillAlpha.asInt()));
				}
				event.shapes().outline(box, thickness, Colors.withAlpha(color, 240));
			}
		}
	}
}
