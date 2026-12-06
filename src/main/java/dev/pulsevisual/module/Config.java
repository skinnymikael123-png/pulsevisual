package dev.pulsevisual.module;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Config {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Type TYPE = new TypeToken<Map<String, Boolean>>() {}.getType();
	private static boolean loading;

	private Config() {}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("pulsevisual.json");
	}

	public static void load() {
		Path f = file();
		if (!Files.exists(f)) {
			save();
			return;
		}
		loading = true;
		try {
			Map<String, Boolean> map = GSON.fromJson(Files.readString(f), TYPE);
			if (map != null) {
				for (Module m : Modules.ALL) {
					Boolean v = map.get(m.name);
					if (v != null) m.setSilently(v);
				}
			}
		} catch (Exception ignored) {
			// broken config -> keep defaults
		} finally {
			loading = false;
		}
	}

	public static void save() {
		if (loading) return;
		Map<String, Boolean> map = new LinkedHashMap<>();
		for (Module m : Modules.ALL) map.put(m.name, m.isEnabled());
		try {
			Files.writeString(file(), GSON.toJson(map));
		} catch (IOException ignored) {
		}
	}
}
