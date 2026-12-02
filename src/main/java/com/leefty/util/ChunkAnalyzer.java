package com.leefty.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BedBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;

/**
 * Durchsucht geladene Chunks nach Block-Entities (kein Block-Scan, daher guenstig) und
 * bewertet jeden Chunk. Wird von Chunk-Scanner und SUS-Chunks gemeinsam genutzt.
 */
public final class ChunkAnalyzer {
	public enum Kind {
		CHEST, BARREL, SPAWNER, SHULKER, OTHER
	}

	public record Hit(BlockPos pos, Kind kind) {
	}

	public static final class ChunkInfo {
		public final ChunkPos pos;
		public final List<Hit> hits = new ArrayList<>();
		public int score;
		public int minY = Integer.MAX_VALUE;
		public int maxY = Integer.MIN_VALUE;

		ChunkInfo(ChunkPos pos) {
			this.pos = pos;
		}

		public int count(Kind kind) {
			int n = 0;
			for (Hit hit : hits) {
				if (hit.kind == kind) {
					n++;
				}
			}
			return n;
		}
	}

	private static final Map<ChunkPos, ChunkInfo> RESULTS = new HashMap<>();
	private static ClientLevel lastLevel;
	private static long lastScan = -1;
	private static int lastRange;
	private static int pendingRange;

	private ChunkAnalyzer() {
	}

	public static Collection<ChunkInfo> results() {
		return RESULTS.values();
	}

	/** Fuehrt hoechstens alle {@code interval} Ticks einen Scan aus. */
	public static void request(ClientLevel level, Player player, int rangeChunks, int interval) {
		if (level != lastLevel) {
			RESULTS.clear();
			lastLevel = level;
			lastScan = -1;
			lastRange = 0;
			pendingRange = 0;
		}
		// Mehrere Module fragen mit unterschiedlicher Reichweite an: Es wird mit dem Maximum gescannt.
		pendingRange = Math.max(pendingRange, rangeChunks);
		long now = level.getGameTime();
		boolean due = lastScan < 0 || now - lastScan >= interval;
		if (!due && rangeChunks <= lastRange) {
			return;
		}
		int range = due ? pendingRange : rangeChunks;
		lastScan = now;
		lastRange = range;
		pendingRange = 0;
		scan(level, player.chunkPosition(), range);
	}

	private static void scan(ClientLevel level, ChunkPos center, int range) {
		RESULTS.clear();
		for (int cx = center.x - range; cx <= center.x + range; cx++) {
			for (int cz = center.z - range; cz <= center.z + range; cz++) {
				ChunkAccess chunk = level.getChunk(cx, cz, ChunkStatus.FULL, false);
				if (chunk == null) {
					continue;
				}
				ChunkInfo info = null;
				for (BlockEntity be : new ArrayList<>(chunk.getBlockEntities().values())) {
					int points = points(be);
					if (points == 0) {
						continue;
					}
					if (info == null) {
						info = new ChunkInfo(new ChunkPos(cx, cz));
					}
					BlockPos pos = be.getBlockPos();
					info.hits.add(new Hit(pos, kind(be)));
					info.score += points;
					info.minY = Math.min(info.minY, pos.getY());
					info.maxY = Math.max(info.maxY, pos.getY());
				}
				if (info != null) {
					RESULTS.put(info.pos, info);
				}
			}
		}
	}

	private static Kind kind(BlockEntity be) {
		if (be instanceof ChestBlockEntity) {
			return Kind.CHEST;
		}
		if (be instanceof BarrelBlockEntity) {
			return Kind.BARREL;
		}
		if (be instanceof SpawnerBlockEntity) {
			return Kind.SPAWNER;
		}
		if (be instanceof ShulkerBoxBlockEntity) {
			return Kind.SHULKER;
		}
		return Kind.OTHER;
	}

	/** Gewichtung: Container zaehlen stark, Dekoration schwach. */
	private static int points(BlockEntity be) {
		if (be instanceof ShulkerBoxBlockEntity) {
			return 5;
		}
		if (be instanceof ChestBlockEntity || be instanceof BarrelBlockEntity) {
			return 2;
		}
		if (be instanceof SpawnerBlockEntity) {
			return 3;
		}
		if (be instanceof HopperBlockEntity || be instanceof DispenserBlockEntity
				|| be instanceof AbstractFurnaceBlockEntity || be instanceof BrewingStandBlockEntity
				|| be instanceof EnderChestBlockEntity || be instanceof BeaconBlockEntity
				|| be instanceof EnchantingTableBlockEntity || be instanceof JukeboxBlockEntity
				|| be instanceof LecternBlockEntity || be instanceof BedBlockEntity
				|| be instanceof BannerBlockEntity || be instanceof SignBlockEntity) {
			return 1;
		}
		return 0;
	}
}
