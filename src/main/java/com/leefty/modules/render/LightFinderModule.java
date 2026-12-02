package com.leefty.modules.render;

import java.util.ArrayList;
import java.util.List;

import com.leefty.event.Render3DEvent;
import com.leefty.event.TickEvent;
import com.leefty.module.Category;
import com.leefty.module.Module;
import com.leefty.setting.ColorSetting;
import com.leefty.setting.NumberSetting;
import com.leefty.util.Colors;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Markiert Bloecke, auf denen Monster spawnen koennten (Blocklicht 0, begehbarer Boden,
 * zwei Bloecke Platz). Gedacht zum Absichern von Bauprojekten.
 */
public final class LightFinderModule extends Module {
	private static final int MAX_MARKERS = 1800;

	private final NumberSetting range = add(new NumberSetting("Range", 10, 4, 20, 1));
	private final NumberSetting vertical = add(new NumberSetting("Vertical Range", 5, 2, 12, 1));
	private final NumberSetting maxSky = add(new NumberSetting("Max Sky Light", 7, 0, 15, 1));
	private final NumberSetting interval = add(new NumberSetting("Scan Interval (Ticks)", 20, 5, 100, 5));
	private final ColorSetting color = add(new ColorSetting("Color", Colors.RED));
	private final NumberSetting alpha = add(new NumberSetting("Alpha", 100, 20, 200, 10));

	private final List<BlockPos> spots = new ArrayList<>();
	private long lastScan = -1;

	public LightFinderModule() {
		super("LightFinder", "Zeigt Spots, auf denen Monster spawnen koennen", Category.RENDER);
		listen(TickEvent.class, e -> tick());
		listen(Render3DEvent.class, this::render);
	}

	@Override
	protected void onEnable() {
		lastScan = -1;
	}

	@Override
	protected void onDisable() {
		spots.clear();
	}

	@Override
	public String getInfo() {
		return spots.isEmpty() ? null : String.valueOf(spots.size());
	}

	private void tick() {
		if (mc.level == null || mc.player == null) {
			return;
		}
		long now = mc.level.getGameTime();
		if (lastScan >= 0 && now - lastScan < interval.asInt()) {
			return;
		}
		lastScan = now;
		scan(mc.level, mc.player.blockPosition());
	}

	private void scan(ClientLevel level, BlockPos origin) {
		spots.clear();
		int r = range.asInt();
		int v = vertical.asInt();
		int skyLimit = maxSky.asInt();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		BlockPos.MutableBlockPos below = new BlockPos.MutableBlockPos();
		BlockPos.MutableBlockPos above = new BlockPos.MutableBlockPos();

		for (int dy = -v; dy <= v; dy++) {
			for (int dx = -r; dx <= r; dx++) {
				for (int dz = -r; dz <= r; dz++) {
					pos.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
					BlockState state = level.getBlockState(pos);
					if (!state.getCollisionShape(level, pos).isEmpty() || !state.getFluidState().isEmpty()) {
						continue;
					}
					below.set(pos.getX(), pos.getY() - 1, pos.getZ());
					if (!level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) {
						continue;
					}
					above.set(pos.getX(), pos.getY() + 1, pos.getZ());
					BlockState headroom = level.getBlockState(above);
					if (!headroom.getCollisionShape(level, above).isEmpty() || !headroom.getFluidState().isEmpty()) {
						continue;
					}
					if (level.getBrightness(LightLayer.BLOCK, pos) > 0
							|| level.getBrightness(LightLayer.SKY, pos) > skyLimit) {
						continue;
					}
					spots.add(pos.immutable());
					if (spots.size() >= MAX_MARKERS) {
						return;
					}
				}
			}
		}
	}

	private void render(Render3DEvent event) {
		int fill = color.withAlpha(alpha.asInt());
		for (BlockPos spot : spots) {
			event.shapes().box(spot.getX() + 0.12, spot.getY() + 0.01, spot.getZ() + 0.12,
					spot.getX() + 0.88, spot.getY() + 0.04, spot.getZ() + 0.88, fill);
		}
	}
}
