package com.leefty.modules.hud;

import java.util.HashMap;
import java.util.Map;

import com.leefty.gui.Gfx;
import com.leefty.module.HudModule;
import com.leefty.setting.BoolSetting;
import com.leefty.setting.NumberSetting;
import com.leefty.util.ChunkAnalyzer;
import com.leefty.util.ChunkAnalyzer.ChunkInfo;
import com.leefty.util.Colors;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.status.ChunkStatus;

/**
 * Zeigt die Region-Datei (32 x 32 Chunks = 512 x 512 Bloecke), in der du dich befindest, als Raster:
 * geladene Chunks, Container-Funde und deine Position.
 */
public final class RegionMapModule extends HudModule {
	private static final int REGION = 32;

	private final NumberSetting cell = add(new NumberSetting("Cell Size", 4, 3, 6, 1));
	private final BoolSetting finds = add(new BoolSetting("Show Storage Finds", true));
	private final NumberSetting susScore = add(new NumberSetting("Sus Score", 14, 4, 60, 1))
			.visibleIf(() -> finds.on());

	public RegionMapModule() {
		super("RegionMap", "Region (r.X.Z) und Chunk-Raster", 6, 80, true);
	}

	@Override
	protected void render(GuiGraphics g, int x, int y, float partialTick) {
		if (mc.player == null || mc.level == null) {
			return;
		}
		ChunkPos here = mc.player.chunkPosition();
		int regionX = Math.floorDiv(here.x, REGION);
		int regionZ = Math.floorDiv(here.z, REGION);
		int size = cell.asInt();
		int grid = REGION * size;
		int pad = 6;
		int header = 26;
		int w = Math.max(grid + pad * 2, 112);
		int h = header + grid + pad + 2;

		Map<Long, ChunkInfo> found = new HashMap<>();
		if (finds.on()) {
			ChunkAnalyzer.request(mc.level, mc.player, 16, 40);
			for (ChunkInfo info : ChunkAnalyzer.results()) {
				found.put(info.pos.toLong(), info);
			}
		}

		Gfx.fillRound(g, x, y, w, h, 7, Colors.mulAlpha(Colors.PANEL, 0.94f));
		Gfx.strokeRound(g, x, y, w, h, 7, Colors.BORDER);
		Gfx.text(g, "Region r." + regionX + "." + regionZ, x + pad, y + 5, Colors.GOLD);
		int localX = Math.floorMod(here.x, REGION);
		int localZ = Math.floorMod(here.z, REGION);
		Gfx.text(g, "Chunk " + localX + ", " + localZ, x + pad, y + 15, Colors.TEXT_DIM);

		int gx = x + (w - grid) / 2;
		int gy = y + header;
		g.fill(gx - 1, gy - 1, gx + grid + 1, gy + grid + 1, Colors.FIELD);

		int baseX = regionX * REGION;
		int baseZ = regionZ * REGION;
		for (int cz = 0; cz < REGION; cz++) {
			for (int cx = 0; cx < REGION; cx++) {
				int chunkX = baseX + cx;
				int chunkZ = baseZ + cz;
				int color = 0;
				ChunkInfo info = found.get(ChunkPos.asLong(chunkX, chunkZ));
				if (info != null) {
					color = info.score >= susScore.asInt() ? Colors.RED : Colors.GOLD;
				} else if (mc.level.getChunk(chunkX, chunkZ, ChunkStatus.FULL, false) != null) {
					color = Colors.withAlpha(Colors.GREEN, 150);
				}
				if (color != 0) {
					g.fill(gx + cx * size, gy + cz * size, gx + (cx + 1) * size - 1, gy + (cz + 1) * size - 1, color);
				}
			}
		}

		// Chunk-Mitte als dezentes Kreuz alle 8 Chunks
		int line = Colors.withAlpha(Colors.TEXT_DIM, 40);
		for (int i = 8; i < REGION; i += 8) {
			g.fill(gx + i * size - 1, gy, gx + i * size, gy + grid, line);
			g.fill(gx, gy + i * size - 1, gx + grid, gy + i * size, line);
		}

		// Spielerposition (feiner als Chunk-Aufloesung)
		double fx = (mc.player.getX() - baseX * 16.0) / (REGION * 16.0);
		double fz = (mc.player.getZ() - baseZ * 16.0) / (REGION * 16.0);
		int px = gx + (int) Math.round(fx * grid);
		int pz = gy + (int) Math.round(fz * grid);
		g.fill(px - 2, pz - 2, px + 3, pz + 3, 0xFF000000);
		g.fill(px - 1, pz - 1, px + 2, pz + 2, Colors.ORANGE);

		size(w, h);
	}
}
