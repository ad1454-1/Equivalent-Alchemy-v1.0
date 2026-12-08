package moze_intel.projecte;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

/**
 * Player data: EMC plus the set of learned items (item ids).
 * <p>
 * Stored as {@code {"emc": {"<uuid>": 123}, "known": {"<uuid>": ["minecraft:diamond"]}}}. The old flat {@code {"<uuid>": 123}} format is still readable.
 */
public final class EmcStore {

	/** Largest EMC value kept exactly; avoids long overflow and keeps the two-int sync safe. */
	public static final long MAX_EMC = Long.MAX_VALUE;

	private static Path file = FabricLoader.getInstance().getConfigDir().resolve("projecte211/emc.json");
	private static Path loadedFile = file;
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static Map<String, Long> emc;
	private static Map<String, Set<String>> known;
	private static Set<String> fullKnowledge;

	private EmcStore() {
	}

	/** Switch to the current world's own EMC/knowledge file; each save is isolated. */
	public static synchronized void useWorld(Path worldRoot) {
		Path next = worldRoot.resolve("projecte211").resolve("emc.json");
		if (!next.equals(file)) {
			file = next;
			loadedFile = null;
			emc = null;
			known = null;
			fullKnowledge = null;
		}
	}

	public static synchronized Path currentFile() {
		return file;
	}

	public static synchronized long get(UUID player) {
		load();
		return emc.getOrDefault(player.toString(), 0L);
	}

	public static synchronized void set(UUID player, long value) {
		load();
		emc.put(player.toString(), Math.max(0L, Math.min(MAX_EMC, value)));
		save();
	}

	public static synchronized long add(UUID player, long delta) {
		long current = get(player);
		long value;
		if (delta > 0 && current > MAX_EMC - delta) {
			value = MAX_EMC;
		} else if (delta < 0 && current < -delta) {
			value = 0L;
		} else {
			value = current + delta;
		}
		set(player, value);
		return value;
	}

	public static synchronized boolean knows(UUID player, Item item) {
		load();
		return fullKnowledge.contains(player.toString()) || known.getOrDefault(player.toString(), Set.of()).contains(itemId(item));
	}

	public static synchronized boolean hasFullKnowledge(UUID player) {
		load();
		return fullKnowledge.contains(player.toString());
	}

	public static synchronized void grantFullKnowledge(UUID player) {
		load();
		fullKnowledge.add(player.toString());
		save();
	}

	public static synchronized void revokeFullKnowledge(UUID player) {
		load();
		if (fullKnowledge.remove(player.toString())) {
			save();
		}
	}

	public static synchronized void clearKnowledge(UUID player) {
		load();
		known.remove(player.toString());
		fullKnowledge.remove(player.toString());
			save();
	}

	public static synchronized void unlearn(UUID player, Item item) {
		load();
		String id = itemId(item);
		Set<String> set = known.get(player.toString());
		if (id != null && set != null && set.remove(id)) {
			save();
		}
	}
	public static synchronized boolean learn(UUID player, Item item) {
		load();
		String id = itemId(item);
		if (id == null) {
			return false;
		}
		boolean added = known.computeIfAbsent(player.toString(), k -> new LinkedHashSet<>()).add(id);
		if (added) {
			save();
		}
		return added;
	}

	private static String itemId(Item item) {
		if (item == null) {
			return null;
		}
		var id = BuiltInRegistries.ITEM.getKey(item);
		return id == null ? null : id.toString();
	}

	private static void load() {
		if (emc != null && file.equals(loadedFile)) {
			return;
		}
		loadedFile = file;
		emc = new HashMap<>();
		known = new HashMap<>();
		fullKnowledge = new HashSet<>();
		if (!Files.exists(file)) {
			return;
		}
		try {
			JsonObject root = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
			if (root.has("emc")) {
				for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("emc").entrySet()) {
					emc.put(entry.getKey(), entry.getValue().getAsLong());
				}
				if (root.has("full")) {
					for (JsonElement element : root.getAsJsonArray("full")) {
						fullKnowledge.add(element.getAsString());
					}
				}
				if (root.has("known")) {
					for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("known").entrySet()) {
						Set<String> items = new LinkedHashSet<>();
						JsonArray array = entry.getValue().getAsJsonArray();
						for (JsonElement element : array) {
							items.add(element.getAsString());
						}
						known.put(entry.getKey(), items);
					}
				}
			} else {
				for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
					emc.put(entry.getKey(), entry.getValue().getAsLong());
				}
			}
		} catch (RuntimeException | IOException e) {
			PE211.LOGGER.warn("Failed to load the EMC store", e);
		}
	}

	private static void save() {
		try {
			Files.createDirectories(file.getParent());
			JsonObject root = new JsonObject();
			JsonObject emcObject = new JsonObject();
			for (Map.Entry<String, Long> entry : emc.entrySet()) {
				emcObject.addProperty(entry.getKey(), entry.getValue());
			}
			JsonObject knownObject = new JsonObject();
			for (Map.Entry<String, Set<String>> entry : known.entrySet()) {
				JsonArray array = new JsonArray();
				entry.getValue().forEach(array::add);
				knownObject.add(entry.getKey(), array);
			}
			JsonArray fullArray = new JsonArray();
			fullKnowledge.forEach(fullArray::add);
			root.add("emc", emcObject);
			root.add("known", knownObject);
			root.add("full", fullArray);
			Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
			Files.writeString(tmp, GSON.toJson(root));
			try {
				Files.move(tmp, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
			} catch (IOException atomicFailure) {
				Files.move(tmp, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (RuntimeException | IOException e) {
			PE211.LOGGER.warn("Failed to save the EMC store", e);
		}
	}
}
