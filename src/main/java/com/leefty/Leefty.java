package com.leefty;

import java.nio.file.Path;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Leefty {
	public static final String ID = "leefty";
	public static final String NAME = "Leefty";
	public static final String VERSION = "1.0.0";
	public static final Logger LOGGER = LoggerFactory.getLogger(NAME);

	private Leefty() {
	}

	public static Path configDir() {
		return FabricLoader.getInstance().getConfigDir().resolve(ID);
	}
}
