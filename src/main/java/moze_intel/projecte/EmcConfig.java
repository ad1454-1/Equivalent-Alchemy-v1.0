package moze_intel.projecte;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

/**
 * Optional EMC overrides: config/projecte/emc.json { "overrides": { "minecraft:dirt": 123 } }.
 */
public final class EmcConfig {

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private EmcConfig() {
	}

	public static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("projecte").resolve("emc.json");
	}

	public static void ensureFile() {
		Path path = path();
		if (Files.exists(path)) {
			return;
		}
		try {
			Files.createDirectories(path.getParent());
			JsonObject root = new JsonObject();
			root.add("overrides", new JsonObject());
			try (Writer writer = Files.newBufferedWriter(path)) {
				GSON.toJson(root, writer);
			}
		} catch (IOException exception) {
			PE211.LOGGER.warn("Could not create EMC config", exception);
		}
	}

	public static int load() {
		Path path = path();
		if (!Files.exists(path)) {
			ensureFile();
			return 0;
		}
		try (Reader reader = Files.newBufferedReader(path)) {
			JsonObject root = GSON.fromJson(reader, JsonObject.class);
			if (root == null || !root.has("overrides") || !root.get("overrides").isJsonObject()) {
				return 0;
			}
			int applied = 0;
			for (Map.Entry<String, com.google.gson.JsonElement> entry : root.getAsJsonObject("overrides").entrySet()) {
				long value = entry.getValue().getAsLong();
				Identifier id = Identifier.tryParse(entry.getKey());
				if (id == null || value <= 0) {
					continue;
				}
				Item item = BuiltInRegistries.ITEM.getValue(id);
				if (item == null || item == net.minecraft.world.item.Items.AIR) {
					continue;
				}
				EmcValues.overrideValue(item, value);
				applied++;
			}
			PE211.LOGGER.info("EMC config: applied {} overrides", applied);
			return applied;
		} catch (Exception exception) {
			PE211.LOGGER.warn("Could not read EMC config", exception);
			return 0;
		}
	}
}
