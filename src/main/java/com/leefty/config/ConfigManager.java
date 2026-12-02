package com.leefty.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.leefty.Leefty;
import com.leefty.module.Module;
import com.leefty.module.ModuleManager;

/** Speichert und laedt Profile als JSON unter config/leefty/profiles. */
public final class ConfigManager {
	public static final String DEFAULT_PROFILE = "default";
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static String current = DEFAULT_PROFILE;

	private ConfigManager() {
	}

	private static Path profilesDir() {
		return Leefty.configDir().resolve("profiles");
	}

	/** Entfernt alles ausser Buchstaben, Ziffern, Bindestrich und Unterstrich. */
	public static String sanitize(String name) {
		String cleaned = name == null ? "" : name.trim().replaceAll("[^A-Za-z0-9_-]", "");
		if (cleaned.length() > 32) {
			cleaned = cleaned.substring(0, 32);
		}
		return cleaned;
	}

	public static String current() {
		return current;
	}

	public static List<String> list() {
		List<String> names = new ArrayList<>();
		Path dir = profilesDir();
		if (!Files.isDirectory(dir)) {
			return names;
		}
		try (Stream<Path> files = Files.list(dir)) {
			files.map(p -> p.getFileName().toString())
					.filter(n -> n.endsWith(".json"))
					.map(n -> n.substring(0, n.length() - 5))
					.sorted(String.CASE_INSENSITIVE_ORDER)
					.forEach(names::add);
		} catch (IOException e) {
			Leefty.LOGGER.error("Profile konnten nicht aufgelistet werden", e);
		}
		return names;
	}

	public static boolean exists(String name) {
		return Files.isRegularFile(profilesDir().resolve(sanitize(name) + ".json"));
	}

	public static boolean save(String name) {
		String safe = sanitize(name);
		if (safe.isEmpty()) {
			return false;
		}
		JsonObject root = new JsonObject();
		root.addProperty("version", Leefty.VERSION);
		JsonObject modules = new JsonObject();
		for (Module module : ModuleManager.all()) {
			modules.add(module.getName(), module.save());
		}
		root.add("modules", modules);
		try {
			Files.createDirectories(profilesDir());
			Files.writeString(profilesDir().resolve(safe + ".json"), GSON.toJson(root), StandardCharsets.UTF_8);
			current = safe;
			return true;
		} catch (IOException e) {
			Leefty.LOGGER.error("Profil {} konnte nicht gespeichert werden", safe, e);
			return false;
		}
	}

	public static boolean load(String name) {
		String safe = sanitize(name);
		Path file = profilesDir().resolve(safe + ".json");
		if (safe.isEmpty() || !Files.isRegularFile(file)) {
			return false;
		}
		try {
			JsonObject root = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
			JsonObject modules = root.getAsJsonObject("modules");
			for (Module module : ModuleManager.all()) {
				if (modules.has(module.getName()) && modules.get(module.getName()).isJsonObject()) {
					module.load(modules.getAsJsonObject(module.getName()));
				}
			}
			current = safe;
			return true;
		} catch (Exception e) {
			Leefty.LOGGER.error("Profil {} konnte nicht geladen werden", safe, e);
			return false;
		}
	}

	public static boolean delete(String name) {
		try {
			return Files.deleteIfExists(profilesDir().resolve(sanitize(name) + ".json"));
		} catch (IOException e) {
			Leefty.LOGGER.error("Profil {} konnte nicht geloescht werden", name, e);
			return false;
		}
	}
}
