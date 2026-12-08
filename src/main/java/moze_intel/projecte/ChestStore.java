package moze_intel.projecte;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Persists the contents of alchemical chests as JSON in {@code config/projecte211/chests.json}. Item stacks are stored with {@link ItemStack#CODEC}, so components
 * (enchantments, custom names, ...) survive a world reload.
 */
public final class ChestStore {

	public static final int SIZE = 27;
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("projecte211/chests.json");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static JsonObject data;

	private ChestStore() {
	}

	private static String key(Level level, BlockPos pos) {
		return level.dimension().identifier() + "|" + pos.getX() + "|" + pos.getY() + "|" + pos.getZ();
	}

	public static synchronized List<ItemStack> load(Level level, BlockPos pos) {
		loadFile();
		List<ItemStack> items = new ArrayList<>(SIZE);
		for (int i = 0; i < SIZE; i++) {
			items.add(ItemStack.EMPTY);
		}
		JsonElement element = data.get(key(level, pos));
		if (element == null || !element.isJsonArray()) {
			return items;
		}
		JsonArray array = element.getAsJsonArray();
		RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, level.registryAccess());
		for (int i = 0; i < SIZE && i < array.size(); i++) {
			String encoded = array.get(i).getAsString();
			if (encoded.isEmpty()) {
				continue;
			}
			int slot = i;
			ItemStack.OPTIONAL_CODEC.parse(ops, JsonParser.parseString(encoded)).result().ifPresent(stack -> items.set(slot, stack));
		}
		return items;
	}

	public static synchronized void save(Level level, BlockPos pos, Container container) {
		loadFile();
		RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, level.registryAccess());
		JsonArray array = new JsonArray();
		for (int i = 0; i < SIZE; i++) {
			ItemStack stack = container.getItem(i);
			if (stack.isEmpty()) {
				array.add("");
			} else {
				array.add(ItemStack.OPTIONAL_CODEC.encodeStart(ops, stack).result().map(JsonElement::toString).orElse(""));
			}
		}
		data.add(key(level, pos), array);
		saveFile();
	}

	private static void loadFile() {
		if (data != null) {
			return;
		}
		data = new JsonObject();
		if (!Files.exists(FILE)) {
			return;
		}
		try {
			JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
			if (root.has("entries")) {
				data = root.getAsJsonObject("entries");
			} else {
				data = root;
			}
		} catch (RuntimeException | IOException e) {
			PE211.LOGGER.warn("Failed to load the chest store", e);
		}
	}

	private static void saveFile() {
		try {
			Files.createDirectories(FILE.getParent());
			JsonObject root = new JsonObject();
			root.add("entries", data);
			Files.writeString(FILE, GSON.toJson(root));
		} catch (RuntimeException | IOException e) {
			PE211.LOGGER.warn("Failed to save the chest store", e);
		}
	}
}
