package moze_intel.projecte.gameObjs;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * EMC payment for carried items, matching the original {@code ItemPE.consumeFuel} + {@code EMCHelper.consumePlayerFuel}:
 * <ol>
 *     <li>the item's own {@code STORED_EMC} buffer pays first;</li>
 *     <li>otherwise fuel items ({@code #projecte:collector_fuel}) and Klein stars are burned from the inventory and the
 *     EMC is moved onto the item (this is the "keep fuel in your inventory to charge the ring" mechanic);</li>
 *     <li>extra EMC from the last fuel item stays on the item (original {@code consumeFuel} behaviour).</li>
 * </ol>
 * The player's transmutation EMC is intentionally NOT used here: the original only uses it for the transmutation table.
 */
public final class EmcFuel {

	/** Matches the original {@code getMaximumEmc} of non-star items (effectively unbounded). */
	public static final long MAX_ITEM_EMC = Long.MAX_VALUE;
	/** Original {@code PETags.Items.COLLECTOR_FUEL}. */
	private static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> FUEL_TAG =
			net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,
					net.minecraft.resources.Identifier.fromNamespaceAndPath("projecte", "collector_fuel"));

	private EmcFuel() {
	}

	/** @return true when {@code amount} EMC was paid (item buffer first, then fuel items/Klein stars). */
	public static boolean consume(ServerPlayer player, ItemStack stack, long amount) {
		if (amount <= 0L) {
			return true;
		}
		if (!ItemEmc.supports(stack)) {
			return false;
		}
		long current = ItemEmc.get(stack);
		if (current < amount) {
			long consumed = consumePlayerFuel(player, amount - current);
			if (consumed < 0L) {
				return false;
			}
			//Original consumeFuel moves the burned EMC onto the item before removing the cost
			ItemEmc.add(stack, consumed);
		}
		return ItemEmc.consume(stack, amount);
	}

	/**
	 * Original {@code ItemPE.hasEmc(amount, subUnitRemoval=true)}: any positive stored EMC on the item is enough,
	 * even below the nominal threshold; only when the item buffer is empty is the full player-fuel amount required.
	 * Used by SWRG / Ignition / HarvestGoddess, whose original code calls {@code hasEmc(64, true)}.
	 */
	public static boolean canPaySubUnit(ServerPlayer player, ItemStack stack, long amount) {
		if (ItemEmc.supports(stack) && ItemEmc.get(stack) > 0L) {
			return true;
		}
		return canPay(player, stack, amount);
	}

	/**
	 * Make sure the item holds at least {@code amount} EMC without spending it: fuel items/Klein stars are pulled into the
	 * item buffer. This mirrors the original {@code consumeFuel(player, stack, amount, false)} used by carried items.
	 */
	public static boolean charge(ServerPlayer player, ItemStack stack, long amount) {
		if (amount <= 0L) {
			return true;
		}
		if (!ItemEmc.supports(stack)) {
			return false;
		}
		long current = ItemEmc.get(stack);
		if (current >= amount) {
			return true;
		}
		long consumed = consumePlayerFuel(player, amount - current);
		if (consumed < 0L) {
			return false;
		}
		ItemEmc.add(stack, consumed);
		return ItemEmc.get(stack) >= amount;
	}

	/** Non destructive check used by items that disable themselves when they cannot pay. */
	public static boolean canPay(ServerPlayer player, ItemStack stack, long amount) {
		long stored = ItemEmc.supports(stack) ? ItemEmc.get(stack) : 0L;
		if (stored >= amount) {
			return true;
		}
		return availablePlayerFuel(player, amount - stored) >= amount - stored;
	}

	/**
	 * Fractional payment, matching the original {@code UNPROCESSED_EMC}: the remainder is kept on the stack so a 0.32 per
	 * tick cost stays exact instead of being rounded to "1 EMC every three ticks".
	 */
	public static boolean consumeFractional(ServerPlayer player, ItemStack stack, double amount) {
		if (amount <= 0.0D) {
			return true;
		}
		double pending = stack.getOrDefault(PEDataComponents.UNPROCESSED_EMC, 0.0D) + amount;
		long whole = (long) Math.floor(pending);
		if (whole > 0L) {
			if (!consume(player, stack, whole)) {
				// keep the remainder for the next attempt, nothing was paid this time
				stack.set(PEDataComponents.UNPROCESSED_EMC, pending - whole);
				return false;
			}
			pending -= whole;
		}
		stack.set(PEDataComponents.UNPROCESSED_EMC, pending);
		return true;
	}

	/**
	 * Original {@code EMCHelper.consumePlayerFuel}: Curios (our accessory slots) → main inventory/armor/offhand.
	 * Klein stars are used only when a single star can cover the whole requirement; fuel items are consumed whole.
	 *
	 * @return the EMC consumed (may exceed the requested amount because fuel items are whole), or -1 when not enough.
	 */
	public static long consumePlayerFuel(ServerPlayer player, long minFuel) {
		if (player.isCreative() || minFuel <= 0L) {
			return minFuel;
		}
		//Curios first (our 9 accessory slots)
		for (ItemStack stack : AccessoryData.get(player)) {
			if (stack.getItem() instanceof KleinStarItem && KleinStarItem.stored(stack) >= minFuel) {
				long took = KleinStarItem.removeStored(stack, minFuel);
				if (took >= minFuel) {
					return took;
				}
			}
		}
		var inventory = player.getInventory();
		int slots = inventory.getContainerSize();
		//Main inventory, armor, offhand (Inventory#getItem covers all of them in 1.21.11)
		for (int i = 0; i < slots; i++) {
			ItemStack stack = inventory.getItem(i);
			if (stack.isEmpty()) {
				continue;
			}
			if (stack.getItem() instanceof KleinStarItem && KleinStarItem.stored(stack) >= minFuel) {
				long took = KleinStarItem.removeStored(stack, minFuel);
				if (took >= minFuel) {
					inventory.setChanged();
					return took;
				}
			}
		}
		Map<Integer, Integer> toRemove = new LinkedHashMap<>();
		long consumed = 0L;
		boolean met = false;
		for (int i = 0; i < slots && !met; i++) {
			ItemStack stack = inventory.getItem(i);
			if (stack.isEmpty() || stack.getItem() instanceof KleinStarItem
					|| !stack.is(FUEL_TAG)) {
				continue;
			}
			long emc = moze_intel.projecte.EmcValues.value(stack.getItem());
			if (emc <= 0L) {
				continue;
			}
			long need = minFuel - consumed;
			long count = Math.min(stack.getCount(), (need + emc - 1L) / emc);
			if (count <= 0L) {
				continue;
			}
			toRemove.put(i, (int) count);
			consumed += emc * count;
			met = consumed >= minFuel;
		}
		if (!met) {
			return -1L;
		}
		for (Map.Entry<Integer, Integer> entry : toRemove.entrySet()) {
			inventory.removeItem(entry.getKey(), entry.getValue());
		}
		inventory.setChanged();
		return consumed;
	}

	/** Non destructive equivalent of {@link #consumePlayerFuel} for gating checks. */
	private static long availablePlayerFuel(ServerPlayer player, long minFuel) {
		if (player.isCreative()) {
			return minFuel;
		}
		long available = 0L;
		for (ItemStack stack : AccessoryData.get(player)) {
			if (stack.getItem() instanceof KleinStarItem && KleinStarItem.stored(stack) >= minFuel) {
				available += KleinStarItem.stored(stack);
			}
		}
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			ItemStack stack = player.getInventory().getItem(i);
			if (stack.isEmpty()) {
				continue;
			}
			if (stack.getItem() instanceof KleinStarItem) {
				if (KleinStarItem.stored(stack) >= minFuel) {
					available += KleinStarItem.stored(stack);
				}
			} else if (stack.is(FUEL_TAG)) {
				available += moze_intel.projecte.EmcValues.value(stack.getItem()) * stack.getCount();
			}
		}
		return available;
	}
}
