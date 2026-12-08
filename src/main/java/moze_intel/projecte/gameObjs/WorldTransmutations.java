package moze_intel.projecte.gameObjs;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import moze_intel.projecte.PE211;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

/**
 * Loads the reference data-pack world transmutations (colors/defaults/oxidization/wood) plus the legacy single-file overrides.
 */
public final class WorldTransmutations {

	private static final List<String> FILES = List.of(
			"/data/projecte/pe_world_transmutations/colors.json",
			"/data/projecte/pe_world_transmutations/defaults.json",
			"/data/projecte/pe_world_transmutations/oxidization.json",
			"/data/projecte/pe_world_transmutations/wood.json"
	);
	private static final Map<Block, Block> MAP = new HashMap<>();
	private static final Map<Block, Block> ALT_MAP = new HashMap<>();

	static {
		loadBundled();
	}

	private static void put(JsonElement originElement, JsonElement resultElement) {
		String origin = idOf(originElement);
		String result = idOf(resultElement);
		if (origin == null || result == null) {
			return;
		}
		Identifier sourceId = Identifier.tryParse(origin);
		Identifier targetId = Identifier.tryParse(result);
		if (sourceId == null || targetId == null) {
			return;
		}
		Block source = BuiltInRegistries.BLOCK.getValue(sourceId);
		Block target = BuiltInRegistries.BLOCK.getValue(targetId);
		if (source != null && target != null) {
			MAP.put(source, target);
		}
	}

	private static void putAlt(JsonElement originElement, JsonElement resultElement) {
		String origin = idOf(originElement);
		String result = idOf(resultElement);
		if (origin == null || result == null) {
			return;
		}
		Identifier sourceId = Identifier.tryParse(origin);
		Identifier targetId = Identifier.tryParse(result);
		if (sourceId == null || targetId == null) {
			return;
		}
		Block source = BuiltInRegistries.BLOCK.getValue(sourceId);
		Block target = BuiltInRegistries.BLOCK.getValue(targetId);
		if (source != null && target != null) {
			ALT_MAP.put(source, target);
		}
	}

	private static String idOf(JsonElement element) {
		if (element == null || element.isJsonNull()) {
			return null;
		}
		if (element.isJsonPrimitive()) {
			return element.getAsString();
		}
		if (element.isJsonObject()) {
			JsonObject object = element.getAsJsonObject();
			if (object.has("Name")) {
				return object.get("Name").getAsString();
			}
			if (object.has("id")) {
				return object.get("id").getAsString();
			}
		}
		return null;
	}

	private WorldTransmutations() {
	}

	/** Reloads the world transmutation maps from the data packs (which also include the mod's own bundled files). */
	public static void reload(net.minecraft.server.packs.resources.ResourceManager manager) {
		MAP.clear();
		ALT_MAP.clear();
		loadBundled();
		Map<Identifier, net.minecraft.server.packs.resources.Resource> resources = manager.listResources(
				"pe_world_transmutations", path -> path.getPath().endsWith(".json"));
		for (Map.Entry<Identifier, net.minecraft.server.packs.resources.Resource> entry : resources.entrySet()) {
			try (InputStream stream = entry.getValue().open()) {
				parseStream(stream);
			} catch (Exception exception) {
				PE211.LOGGER.warn("Failed to load world transmutation {}", entry.getKey(), exception);
			}
		}
	}

	private static void loadBundled() {
		for (String file : FILES) {
			try (InputStream stream = WorldTransmutations.class.getResourceAsStream(file)) {
				if (stream != null) {
					parseStream(stream);
				}
			} catch (Exception exception) {
				PE211.LOGGER.warn("Failed to load world transmutations {}", file, exception);
			}
		}
		try (InputStream stream = WorldTransmutations.class.getResourceAsStream("/data/projecte/world_transmutations.json")) {
			if (stream != null) {
				JsonObject root = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
				for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
					put(new com.google.gson.JsonPrimitive(entry.getKey()), entry.getValue());
				}
			}
		} catch (Exception exception) {
			PE211.LOGGER.warn("Failed to load legacy world transmutations", exception);
		}
	}

	private static void parseStream(InputStream stream) {
		JsonObject root = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
		if (root.has("transmutations") && root.get("transmutations").isJsonArray()) {
			for (JsonElement element : root.getAsJsonArray("transmutations")) {
				if (!element.isJsonObject()) {
					continue;
				}
				JsonObject entry = element.getAsJsonObject();
				put(entry.get("origin"), entry.get("result"));
				if (entry.has("alt_result")) {
					putAlt(entry.get("origin"), entry.get("alt_result"));
				}
			}
		}
	}

	public static Block target(Block source) {
		return MAP.get(source);
	}

	public static Block target(Block source, boolean alt) {
		if (alt) {
			Block value = ALT_MAP.get(source);
			if (value != null) {
				return value;
			}
		}
		return MAP.get(source);
	}

	public static int size() {
		return MAP.size();
	}
}
