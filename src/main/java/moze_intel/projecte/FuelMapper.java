package moze_intel.projecte;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * Fuel upgrade chain for the energy collector, built from the collector fuel items sorted by EMC (original {@code FuelMapper}).
 */
public final class FuelMapper {

	private static List<Item> chain;

	private FuelMapper() {
	}

	public static List<Item> fuelChain() {
		if (chain == null) {
			List<Item> items = new ArrayList<>();
			// Original collector_fuel tag: 15 fuels (charcoal, redstone, coal, redstone block, gunpowder, glowstone dust,
			// blaze powder, glowstone, coal block, alchemical coal + block, mobius fuel + block, aeternalis fuel + block).
			items.add(Items.CHARCOAL);
			items.add(Items.REDSTONE);
			items.add(Items.COAL);
			items.add(Items.REDSTONE_BLOCK);
			items.add(Items.GUNPOWDER);
			items.add(Items.GLOWSTONE_DUST);
			items.add(Items.BLAZE_POWDER);
			items.add(Items.GLOWSTONE);
			items.add(Items.COAL_BLOCK);
			items.add(moze_intel.projecte.PE211.ALCHEMICAL_COAL);
			items.add(moze_intel.projecte.PE211.ALCHEMICAL_COAL_BLOCK.asItem());
			items.add(moze_intel.projecte.PE211.MOBIUS_FUEL);
			items.add(moze_intel.projecte.PE211.MOBIUS_FUEL_BLOCK.asItem());
			items.add(moze_intel.projecte.PE211.AETERNALIS_FUEL);
			items.add(moze_intel.projecte.PE211.AETERNALIS_FUEL_BLOCK.asItem());
			items.sort(Comparator.comparingLong(item -> EmcValues.value(item)));
			chain = List.copyOf(items);
		}
		return chain;
	}

	/** The next fuel in the chain, or {@code null} when the item is already the highest tier. */
	public static Item getFuelUpgrade(Item item) {
		List<Item> chain = fuelChain();
		for (int i = 0; i < chain.size(); i++) {
			if (chain.get(i) == item) {
				return i + 1 < chain.size() ? chain.get(i + 1) : null;
			}
		}
		return null;
	}

	public static boolean isFuel(Item item) {
		return fuelChain().contains(item);
	}
}
