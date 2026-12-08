package moze_intel.projecte;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import moze_intel.projecte.gameObjs.PEDataComponents;

/**
 * EMC table loaded from a bundled resource generated from the 1.21.1 runtime dump (only ids that exist in 1.21.11 are kept). The catalog is sorted by item id for a
 * stable shop order.
 */
public final class EmcValues {

	public record Entry(Item item, long emc) {
	}

	private static final Map<Item, Long> VALUES = new LinkedHashMap<>();
	private static final Map<Item, Long> CUSTOM = new LinkedHashMap<>();
	private static final Map<Item, Long> OVERRIDES = new LinkedHashMap<>();
	private static final Map<net.minecraft.world.level.material.Fluid, Long> FLUID_VALUES = new LinkedHashMap<>();
	private static List<Entry> catalog;
	private static int computedCount;

	static {
		// Original NSS fluid values: water is free, lava matches obsidian (milk is tag-only, handled via bucket EMC).
		FLUID_VALUES.put(net.minecraft.world.level.material.Fluids.WATER, 0L);
		FLUID_VALUES.put(net.minecraft.world.level.material.Fluids.LAVA, 64L);
		loadRealTable();
	}

	private EmcValues() {
	}

	private static String itemId(Item item) {
		Identifier id = BuiltInRegistries.ITEM.getKey(item);
		return id == null ? "" : id.toString();
	}

	private static void loadRealTable() {
		try (InputStream stream = EmcValues.class.getResourceAsStream("/data/projecte/emc_items.json")) {
			if (stream == null) {
				PE211.LOGGER.warn("EMC resource is missing");
				return;
			}
			Type type = new TypeToken<Map<String, Long>>() {
			}.getType();
			Map<String, Long> raw = new Gson().fromJson(new InputStreamReader(stream, StandardCharsets.UTF_8), type);
			if (raw == null) {
				return;
			}
			for (Map.Entry<String, Long> entry : raw.entrySet()) {
				Identifier id = Identifier.tryParse(entry.getKey());
				if (id == null) {
					continue;
				}
				Item item = BuiltInRegistries.ITEM.getValue(id);
				if (item != Items.AIR && entry.getValue() > 0) {
					VALUES.put(item, entry.getValue());
				}
			}
			PE211.LOGGER.info("Loaded {} EMC values from the bundled table", VALUES.size());
		} catch (Exception e) {
			PE211.LOGGER.warn("Failed to load the bundled EMC table", e);
		}
	}

	public static long value(Item item) {
		return VALUES.getOrDefault(item, 0L);
	}

	/**
	 * Extension point for mods whose ItemStack value depends on components (enchantments, custom data, ...).
	 * Return {@code 0} when the provider does not handle the stack.
	 */
	private static final List<java.util.function.ToLongFunction<ItemStack>> STACK_PROVIDERS =
			new java.util.concurrent.CopyOnWriteArrayList<>();

	public static void registerStackProvider(java.util.function.ToLongFunction<ItemStack> provider) {
		if (provider != null) {
			STACK_PROVIDERS.add(provider);
		}
	}

	/** Component-aware stack value: custom providers, then stored EMC and durability, then the item's base value. */
	public static long value(ItemStack stack) {
		if (stack.isEmpty()) {
			return 0L;
		}
		for (java.util.function.ToLongFunction<ItemStack> provider : STACK_PROVIDERS) {
			try {
				long custom = provider.applyAsLong(stack);
				if (custom > 0L) {
					return custom;
				}
			} catch (RuntimeException ignored) {
				//A broken third-party provider must not break the EMC table
			}
		}
		long base = value(stack.getItem());
		if (base <= 0L) {
			return 0L;
		}
		base = safeAdd(base, stack.getOrDefault(PEDataComponents.STORED_EMC, 0L));
		if (base <= 0L || !stack.isDamageableItem() || !stack.isDamaged()) {
			return base;
		}
		int max = stack.getMaxDamage();
		int remaining = max - stack.getDamageValue();
		if (remaining <= 0) {
			return 0L;
		}
		try {
			return remaining == 1 ? base / max : Math.multiplyExact(base, remaining) / max;
		} catch (ArithmeticException overflow) {
			return 0L;
		}
	}

	private static long safeAdd(long left, long right) {
		try {
			return Math.addExact(left, right);
		} catch (ArithmeticException overflow) {
			return Long.MAX_VALUE;
		}
	}

	public static synchronized Map<Item, Long> snapshotValues() {
		return new LinkedHashMap<>(VALUES);
	}

	public static synchronized void applyComputed(Map<Item, Long> computed, java.util.Set<Item> anchors) {
		int changed = 0;
		for (Map.Entry<Item, Long> entry : computed.entrySet()) {
			Item item = entry.getKey();
			long value = entry.getValue();
			if (item == null || value <= 0 || anchors.contains(item)) {
				continue;
			}
			Long current = VALUES.get(item);
			if (current == null || value < current) {
				VALUES.put(item, value);
				changed++;
			}
		}
		computedCount = changed;
		if (changed > 0) {
			catalog = null;
		}
	}

	public static int computedCount() {
		return computedCount;
	}

	public static synchronized Map<String, Long> exportValues() {
		Map<String, Long> result = new LinkedHashMap<>(VALUES.size());
		VALUES.forEach((item, value) -> result.put(itemId(item), value));
		return result;
	}

	public static synchronized int applySynced(Map<String, Long> synced) {
		int added = 0;
		for (Map.Entry<String, Long> entry : synced.entrySet()) {
			Identifier id = Identifier.tryParse(entry.getKey());
			if (id == null || entry.getValue() <= 0) {
				continue;
			}
			Item item = BuiltInRegistries.ITEM.getValue(id);
			if (item != Items.AIR && !VALUES.containsKey(item)) {
				VALUES.put(item, entry.getValue());
				added++;
			}
		}
		if (added > 0) {
			catalog = null;
		}
		PE211.LOGGER.info("EMC: synced {} values from the server", added);
		return added;
	}

	private static synchronized void ensureCatalog() {
		if (catalog != null) {
			return;
		}
		List<Entry> entries = new ArrayList<>(VALUES.size());
		VALUES.forEach((item, value) -> entries.add(new Entry(item, value)));
		entries.sort(Comparator.comparing(entry -> itemId(entry.item())));
		catalog = List.copyOf(entries);
	}

	public static synchronized void registerCustom(Item item, long value) {
		if (item == null || item == Items.AIR || value <= 0) {
			return;
		}
		CUSTOM.put(item, value);
		// The bundled 1.21.1 runtime table is authoritative. Custom registrations are only a fallback for items the
		// table does not know about (the original mod derives these from recipes; a hard-coded value must never
		// override a table value or the shop/economy disagrees with the original).
		if (VALUES.containsKey(item)) {
			return;
		}
		VALUES.put(item, value);
		catalog = null;
	}

	/**
	 * Re-read the bundled table after all blocks/items are registered. The initial static load can run before the last
	 * block items exist, which used to drop their JSON values and leave the classic custom fallbacks in place (for
	 * example fuel blocks 4,608 while the fuel item was 10,496).
	 */
	public static synchronized void reloadBundledTable() {
		VALUES.clear();
		loadRealTable();
		CUSTOM.forEach(VALUES::putIfAbsent);
		OVERRIDES.forEach(VALUES::put);
		catalog = null;
	}

	/**
	 * Hard override used by the user-facing {@code config/projecte/emc.json}: unlike {@link #registerCustom}, a config
	 * override is allowed to replace a value from the bundled table.
	 */
	public static synchronized void overrideValue(Item item, long value) {
		if (item == null || item == Items.AIR || value <= 0) {
			return;
		}
		OVERRIDES.put(item, value);
		VALUES.put(item, value);
		catalog = null;
	}

	/** EMC of a fluid, following the original NSS fluid values (water 0, lava 64, milk 16). */
	public static long fluidValue(net.minecraft.world.level.material.Fluid fluid) {
		return FLUID_VALUES.getOrDefault(fluid, 0L);
	}

	public static synchronized int catalogSize() {
		ensureCatalog();
		return catalog.size();
	}

	/** @return the entry, or {@code null} when the catalog was rebuilt and the index is stale (client sync can race the menu). */
	public static synchronized Entry entry(int index) {
		ensureCatalog();
		return index >= 0 && index < catalog.size() ? catalog.get(index) : null;
	}

	public static synchronized int indexOf(Item item) {
		ensureCatalog();
		for (int i = 0; i < catalog.size(); i++) {
			if (catalog.get(i).item() == item) {
				return i;
			}
		}
		return -1;
	}

	public static int pageCount() {
		return Math.max(1, (catalogSize() + 44) / 45);
	}

	public static synchronized ItemStack stack(int index) {
		ensureCatalog();
		return index >= 0 && index < catalog.size() ? new ItemStack(catalog.get(index).item()) : ItemStack.EMPTY;
	}
}
