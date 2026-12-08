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
 * Per-block condenser data: the target item id and the EMC progress towards it. Persisted in {@code config/projecte211/condensers.json} so condensers keep working
 * across world reloads without a block entity.
 */
public final class CondenserStore {

	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("projecte211/condensers.json");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static Map<String, Entry> entries;

	private record Entry(String target, long progress) {
	}

	private CondenserStore() {
	}

	private static String key(Level level, BlockPos pos) {
		return level.dimension().identifier() + "|" + pos.getX() + "|" + pos.getY() + "|" + pos.getZ();
	}

	public static synchronized String target(Level level, BlockPos pos) {
		load();
		Entry entry = entries.get(key(level, pos));
		return entry == null ? null : entry.target();
	}

	public static synchronized void setTarget(Level level, BlockPos pos, String target) {
		load();
		Entry old = entries.get(key(level, pos));
		entries.put(key(level, pos), new Entry(target, old == null ? 0L : old.progress()));
		save();
	}

	public static synchronized long progress(Level level, BlockPos pos) {
		load();
		Entry entry = entries.get(key(level, pos));
		return entry == null ? 0L : entry.progress();
	}

	public static synchronized long add(Level level, BlockPos pos, long value) {
		load();
		String key = key(level, pos);
		Entry old = entries.getOrDefault(key, new Entry(null, 0L));
		long updated = old.progress() + value;
		entries.put(key, new Entry(old.target(), updated));
		save();
		return updated;
	}

	public static synchronized void subtract(Level level, BlockPos pos, long value) {
		load();
		String key = key(level, pos);
		Entry old = entries.getOrDefault(key, new Entry(null, 0L));
		entries.put(key, new Entry(old.target(), Math.max(0L, old.progress() - value)));
		save();
	}

	private static void load() {
		if (entries != null) {
			return;
		}
		entries = new HashMap<>();
		if (!Files.exists(FILE)) {
			return;
		}
		try {
			JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
			JsonObject data = root.has("entries") ? root.getAsJsonObject("entries") : root;
			for (Map.Entry<String, JsonElement> entry : data.entrySet()) {
				JsonObject object = entry.getValue().getAsJsonObject();
				entries.put(entry.getKey(), new Entry(object.get("target").isJsonNull() ? null : object.get("target").getAsString(),
						object.get("progress").getAsLong()));
			}
		} catch (RuntimeException | IOException e) {
			PE211.LOGGER.warn("Failed to load the condenser store", e);
		}
	}

	private static void save() {
		try {
			Files.createDirectories(FILE.getParent());
			JsonObject data = new JsonObject();
			for (Map.Entry<String, Entry> entry : entries.entrySet()) {
				JsonObject object = new JsonObject();
				if (entry.getValue().target() == null) {
					object.add("target", null);
				} else {
					object.addProperty("target", entry.getValue().target());
				}
				object.addProperty("progress", entry.getValue().progress());
				data.add(entry.getKey(), object);
			}
			JsonObject root = new JsonObject();
			root.add("entries", data);
			Files.writeString(FILE, GSON.toJson(root));
		} catch (RuntimeException | IOException e) {
			PE211.LOGGER.warn("Failed to save the condenser store", e);
		}
	}
}
