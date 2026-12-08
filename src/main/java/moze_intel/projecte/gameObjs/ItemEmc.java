package moze_intel.projecte.gameObjs;

import moze_intel.projecte.PE211;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Stored EMC for ProjectE chargeable items (rings/stones), backed by the projecte:stored_emc component.
 */
public final class ItemEmc {

	public static final long MAX = Long.MAX_VALUE;

	private ItemEmc() {
	}

	/**
	 * Items that carry their own EMC buffer, matching the original mod's IItemEmc set: the three stones, the rings/talismans/amulets, the philosopher's stone,
	 * the rods, the lens and the mercurial eye.
	 */
	public static boolean supports(ItemStack stack) {
		Item item = stack.getItem();
		return item instanceof BodyStoneItem || item instanceof SoulStoneItem || item instanceof LifeStoneItem
				|| item == PE211.REPAIR_TALISMAN || item == PE211.BLACK_HOLE_BAND || item == PE211.WATCH_OF_FLOWING_TIME
				|| item == PE211.HARVEST_GODDESS_BAND || item == PE211.IGNITION_RING || item == PE211.ZERO_RING
				|| item == PE211.VOID_RING || item == PE211.EVERTIDE_AMULET || item == PE211.VOLCANITE_AMULET
				|| item == PE211.PHILOSOPHERS_STONE || item == PE211.GEM_OF_ETERNAL_DENSITY
				|| item == PE211.DIVINING_ROD_1 || item == PE211.DIVINING_ROD_2 || item == PE211.DIVINING_ROD_3
				|| item == PE211.CATALYTIC_LENS || item == PE211.MERCURIAL_EYE
				//Original ItemPE subclasses all carry STORED_EMC and are used by consumeFuel
				|| item == PE211.SWIFTWOLF_RING || item == PE211.ARCANA_RING
				|| item == PE211.ARCHANGEL_SMITE || item == PE211.HYPERKINETIC_LENS
				|| item == PE211.DESTRUCTION_CATALYST;
	}

	public static long get(ItemStack stack) {
		return stack.getOrDefault(PEDataComponents.STORED_EMC, 0L);
	}

	/**
	 * Full EMC value of a stack, mirroring the original component processors: base EMC scaled by damage, plus enchantment,
	 * firework, container and stored-EMC contributions.
	 */
	public static long stackEmc(ItemStack stack) {
		if (stack.isEmpty()) {
			return 0L;
		}
		long value = moze_intel.projecte.EmcValues.value(stack.getItem());
		int maxDamage = stack.getMaxDamage();
		if (maxDamage > 0) {
			value = value * Math.max(0, maxDamage - stack.getDamageValue()) / maxDamage;
		}
		value += fireworkEmc(stack);
		value += miscEmc(stack);
		var container = stack.get(net.minecraft.core.component.DataComponents.CONTAINER);
		if (container != null) {
			for (ItemStack inner : container.nonEmptyItems()) {
				value += stackEmc(inner) * inner.getCount();
			}
		}
		if (stack.getItem() instanceof KleinStarItem) {
			value += KleinStarItem.stored(stack);
		} else if (supports(stack)) {
			value += get(stack);
		}
		return value;
	}

	/** EMC contributed by enchantments (and stored enchantments on books), scaled by level cost. */
	private static long enchantmentEmc(ItemStack stack) {
		long emc = 0L;
		net.minecraft.world.item.enchantment.ItemEnchantments ench = stack.getEnchantments();
		for (var entry : ench.entrySet()) {
			int level = entry.getIntValue();
			net.minecraft.world.item.enchantment.Enchantment enchantment = entry.getKey().value();
			long cost = enchantment.getMinCost(level) + enchantment.getMaxCost(level);
			emc += cost * 64L;
		}
		var stored = stack.get(net.minecraft.core.component.DataComponents.STORED_ENCHANTMENTS);
		if (stored != null) {
			for (var entry : stored.entrySet()) {
				int level = entry.getIntValue();
				net.minecraft.world.item.enchantment.Enchantment enchantment = entry.getKey().value();
				long cost = enchantment.getMinCost(level) + enchantment.getMaxCost(level);
				emc += cost * 64L;
			}
		}
		return emc;
	}

	/** EMC contributed by firework stars (each explosion) and rockets (sum of their explosions). */
	private static long fireworkEmc(ItemStack stack) {
		long emc = 0L;
		var explosion = stack.get(net.minecraft.core.component.DataComponents.FIREWORK_EXPLOSION);
		if (explosion != null) {
			return explosionEmc(explosion);
		}
		var fireworks = stack.get(net.minecraft.core.component.DataComponents.FIREWORKS);
		if (fireworks != null) {
			for (var e : fireworks.explosions()) {
				emc += explosionEmc(e);
			}
		}
		return emc;
	}

	private static long explosionEmc(net.minecraft.world.item.component.FireworkExplosion explosion) {
		long emc = 64L; // gunpowder base
		emc += explosion.shape() == net.minecraft.world.item.component.FireworkExplosion.Shape.LARGE_BALL ? 128L : 64L;
		emc += (long) explosion.colors().size() * 16L;
		return emc;
	}

	/** EMC contributed by banner patterns and decorated-pot sherds (books and potions do not participate, matching the original processors). */
	private static long miscEmc(ItemStack stack) {
		long emc = 0L;
		var banner = stack.get(net.minecraft.core.component.DataComponents.BANNER_PATTERNS);
		if (banner != null) {
			emc += (long) banner.layers().size() * 64L;
		}
		var pot = stack.get(net.minecraft.core.component.DataComponents.POT_DECORATIONS);
		if (pot != null) {
			for (Item sherd : pot.ordered()) {
				emc += moze_intel.projecte.EmcValues.value(sherd);
			}
		}
		return emc;
	}

	public static long add(ItemStack stack, long amount) {
		if (amount <= 0 || !supports(stack)) {
			return 0L;
		}
		long moved = Math.min(amount, MAX - get(stack));
		if (moved > 0) {
			stack.set(PEDataComponents.STORED_EMC, get(stack) + moved);
		}
		return moved;
	}

	public static boolean consume(ItemStack stack, long amount) {
		long stored = get(stack);
		if (stored < amount) {
			return false;
		}
		stack.set(PEDataComponents.STORED_EMC, stored - amount);
		return true;
	}

	public static ItemStack findActive(ServerPlayer player, Class<? extends Item> type) {
		for (ItemStack stack : AccessoryData.get(player)) {
			if (type.isInstance(stack.getItem()) && stack.getOrDefault(PEDataComponents.ACTIVE, false)) {
				return stack;
			}
		}
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			ItemStack stack = player.getInventory().getItem(i);
			if (type.isInstance(stack.getItem()) && stack.getOrDefault(PEDataComponents.ACTIVE, false)) {
				return stack;
			}
		}
		return ItemStack.EMPTY;
	}
}
