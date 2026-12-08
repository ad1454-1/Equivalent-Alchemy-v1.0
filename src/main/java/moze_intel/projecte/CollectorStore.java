package moze_intel.projecte;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * Very small "timestamp per collector block" store. A collector generates EMC from the time since the last collection (1 EMC per 10 ticks, capped at 3600 per
 * collection). This avoids a block entity for the first machine version while still surviving world reloads.
 */
public final class CollectorStore {

	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("projecte211/collectors.json");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final long TICKS_PER_EMC = 10L;
	private static final long MAX_PER_COLLECT = 3600L;
	private static Map<String, Long> timestamps;

	private CollectorStore() {
	}

	private static String key(Level level, BlockPos pos) {
		return level.dimension().identifier() + "|" + pos.getX() + "|" + pos.getY() + "|" + pos.getZ();
	}

	public static synchronized void ensure(Level level, BlockPos pos) {
		load();
		String key = key(level, pos);
		if (!timestamps.containsKey(key)) {
			timestamps.put(key, level.getGameTime());
			save();
		}
	}

	public static synchronized long collect(Level level, BlockPos pos) {
		load();
		String key = key(level, pos);
		long now = level.getGameTime();
		long last = timestamps.getOrDefault(key, now);
		long elapsed = Math.max(0L, now - last);
		long gained = Math.min(elapsed / TICKS_PER_EMC, MAX_PER_COLLECT);
		timestamps.put(key, now);
		save();
		return gained;
	}

	private static void load() {
		if (timestamps != null) {
			return;
		}
		timestamps = new HashMap<>();
		if (!Files.exists(FILE)) {
			return;
		}
		try {
			JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
			JsonObject entries = root.has("entries") ? root.getAsJsonObject("entries") : root;
			for (Map.Entry<String, JsonElement> entry : entries.entrySet()) {
				timestamps.put(entry.getKey(), entry.getValue().getAsLong());
			}
		} catch (RuntimeException | IOException e) {
			PE211.LOGGER.warn("Failed to load the collector store", e);
		}
	}

	private static void save() {
		try {
			Files.createDirectories(FILE.getParent());
			JsonObject root = new JsonObject();
			JsonObject entries = new JsonObject();
			for (Map.Entry<String, Long> entry : timestamps.entrySet()) {
				entries.addProperty(entry.getKey(), entry.getValue());
			}
			root.add("entries", entries);
			Files.writeString(FILE, GSON.toJson(root));
		} catch (RuntimeException | IOException e) {
			PE211.LOGGER.warn("Failed to save the collector store", e);
		}
	}
}
