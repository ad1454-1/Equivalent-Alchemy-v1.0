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
import java.util.UUID;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.DyeColor;
import moze_intel.projecte.gameObjs.RepairTalismanItem;
import moze_intel.projecte.gameObjs.BlackHoleBandItem;
import moze_intel.projecte.gameObjs.GemOfEternalDensityItem;
import moze_intel.projecte.gameObjs.PEDataComponents;

/**
 * Persistent 104-slot inventory for the alchemical bag, keyed by player UUID. Stacks use ItemStack.OPTIONAL_CODEC so components survive.
 */
public final class BagStore {

	public static final int SIZE = 104;
	private static Path file = FabricLoader.getInstance().getConfigDir().resolve("projecte211/bags.json");
	private static Path loadedFile = file;
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static JsonObject data;

	private BagStore() {
	}

	/** Switch to the current world's own bag file. */
	public static synchronized void useWorld(Path worldRoot) {
		Path next = worldRoot.resolve("projecte211").resolve("bags.json");
		if (!next.equals(file)) {
			file = next;
			loadedFile = null;
			data = null;
		}
	}

	public static synchronized List<ItemStack> load(Level level, UUID player, String color) {
		loadFile();
		List<ItemStack> items = new ArrayList<>(SIZE);
		for (int i = 0; i < SIZE; i++) {
			items.add(ItemStack.EMPTY);
		}
		JsonElement element = data.get(player.toString() + "|" + color);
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

	public static synchronized void save(Level level, UUID player, String color, Container container) {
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
		data.add(player.toString() + "|" + color, array);
		saveFile();
	}

	public static void tickPlayer(ServerPlayer player) {
		tickPlayerNow(player);
	}

	public static void tickPlayerNow(ServerPlayer player) {
		java.util.EnumSet<DyeColor> carried = java.util.EnumSet.noneOf(DyeColor.class);
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			if (player.getInventory().getItem(i).getItem() instanceof moze_intel.projecte.gameObjs.AlchemicalBagItem bag) {
				carried.add(bag.color());
			}
		}
		for (DyeColor color : carried) {
			String name = color.getName();
			List<ItemStack> items = load(player.level(), player.getUUID(), name);
			SimpleContainer container = new SimpleContainer(SIZE);
			for (int i = 0; i < SIZE; i++) {
				container.setItem(i, items.get(i));
			}
			boolean changed = false;
			boolean repair = false;
			boolean suction = false;
			ItemStack density = ItemStack.EMPTY;
			for (int i = 0; i < SIZE; i++) {
				ItemStack stack = container.getItem(i);
				if (stack.getItem() instanceof RepairTalismanItem) repair = true;
				else if (isSuctionItem(stack)) suction = true;
				else if (stack.getItem() instanceof GemOfEternalDensityItem) density = stack;
			}
			if (repair) {
				for (int i = 0; i < SIZE; i++) {
					ItemStack stack = container.getItem(i);
					if (stack.isDamageableItem() && stack.getDamageValue() > 0) {
						stack.setDamageValue(stack.getDamageValue() - 1);
						changed = true;
					}
				}
			}
			if (!density.isEmpty()) {
				changed |= GemOfEternalDensityItem.condenseContainer(container, density) > 0;
			}
			if (suction) {
				// Original AlchemicalBag#getFirstBagWithSuctionItem redirects a normal item pickup into the bag. Only
				// items that are actually touching the player (the vanilla pickup box), without a pickup delay and not
				// reserved for another player, are eligible.
				for (ItemEntity item : player.level().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(1.0D))) {
					if (item.isRemoved() || item.getItem().isEmpty() || item.hasPickUpDelay()) {
						continue;
					}
					java.util.UUID reserved = ((moze_intel.projecte.mixin.ItemEntityAccessor) item).projecte$getTarget();
					if (reserved != null && !reserved.equals(player.getUUID())) {
						continue;
					}
					if (!item.getBoundingBox().intersects(player.getBoundingBox().inflate(1.0D))) {
						continue;
					}
					int moved = insertIntoContainer(container, item.getItem());
					if (moved > 0) {
						item.getItem().shrink(moved);
						changed = true;
						if (item.getItem().isEmpty()) {
							item.discard();
						}
					}
				}
			}
			if (changed) {
				save(player.level(), player.getUUID(), name, container);
			}
		}
	}

	/** Original suction sources: an ACTIVE black hole band or an ACTIVE void ring stored in the bag. */
	private static boolean isSuctionItem(ItemStack stack) {
		if (stack.getItem() instanceof BlackHoleBandItem
				|| stack.getItem() instanceof moze_intel.projecte.gameObjs.VoidRingItem) {
			return stack.getOrDefault(PEDataComponents.ACTIVE, false);
		}
		return false;
	}

	/**
	 * Inserts as much of {@code source} as fits into the bag, returning how many items were actually accepted.
	 * The bag is never modified for items that do not fit (no duplication on a partial insert).
	 */
	private static int insertIntoContainer(Container container, ItemStack source) {
		int original = source.getCount();
		ItemStack remaining = source.copy();
		for (int i = 0; i < SIZE && !remaining.isEmpty(); i++) {
			ItemStack existing = container.getItem(i);
			if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(existing, remaining)
					&& existing.getCount() < existing.getMaxStackSize()) {
				int moved = Math.min(remaining.getCount(), existing.getMaxStackSize() - existing.getCount());
				existing.grow(moved);
				remaining.shrink(moved);
			}
		}
		for (int i = 0; i < SIZE && !remaining.isEmpty(); i++) {
			if (container.getItem(i).isEmpty()) {
				container.setItem(i, remaining.copy());
				remaining = ItemStack.EMPTY;
			}
		}
		return original - remaining.getCount();
	}

	private static void loadFile() {
		if (data != null && file.equals(loadedFile)) {
			return;
		}
		loadedFile = file;
		data = new JsonObject();
		if (!Files.exists(file)) {
			return;
		}
		try {
			JsonObject root = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
			data = root.has("entries") ? root.getAsJsonObject("entries") : root;
		} catch (RuntimeException | IOException e) {
			PE211.LOGGER.warn("Failed to load the bag store", e);
		}
	}

	private static void saveFile() {
		try {
			Files.createDirectories(file.getParent());
			JsonObject root = new JsonObject();
			root.add("entries", data);
			Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
			Files.writeString(tmp, GSON.toJson(root));
			try {
				Files.move(tmp, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
			} catch (IOException atomicFailure) {
				Files.move(tmp, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (RuntimeException | IOException e) {
			PE211.LOGGER.warn("Failed to save the bag store", e);
		}
	}
}
