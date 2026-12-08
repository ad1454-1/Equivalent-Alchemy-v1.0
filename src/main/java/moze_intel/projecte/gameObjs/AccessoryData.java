package moze_intel.projecte.gameObjs;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Nine persistent accessory slots per player. This is a self-contained replacement for the optional Curios integration:
 * accessories work from these slots (or from the normal inventory) without requiring another mod.
 */
public final class AccessoryData {

	public static final int SLOTS = 9;

	public static final AttachmentType<List<ItemStack>> ACCESSORIES = AttachmentRegistry.<List<ItemStack>>builder()
			.persistent(ItemStack.OPTIONAL_CODEC.listOf())
			.copyOnDeath()
			.buildAndRegister(Identifier.fromNamespaceAndPath("projecte", "accessories"));

	private AccessoryData() {
	}

	/** Force the attachment type to register during mod initialization, before player data loads. */
	public static void ensureRegistered() {
	}

	public static List<ItemStack> get(Player player) {
		AttachmentTarget target = (AttachmentTarget) player;
		List<ItemStack> list = target.getAttachedOrCreate(ACCESSORIES, (Supplier<List<ItemStack>>) AccessoryData::empty);
		if (list.size() < SLOTS) {
			list = new ArrayList<>(list);
			while (list.size() < SLOTS) {
				list.add(ItemStack.EMPTY);
			}
			target.setAttached(ACCESSORIES, list);
		}
		return list;
	}

	private static List<ItemStack> empty() {
		List<ItemStack> list = new ArrayList<>(SLOTS);
		for (int i = 0; i < SLOTS; i++) {
			list.add(ItemStack.EMPTY);
		}
		return list;
	}

	public static void save(Player player, List<ItemStack> items) {
		AttachmentTarget target = (AttachmentTarget) player;
		List<ItemStack> copy = new ArrayList<>(SLOTS);
		for (int i = 0; i < SLOTS; i++) {
			copy.add(i < items.size() ? items.get(i).copy() : ItemStack.EMPTY);
		}
		target.setAttached(ACCESSORIES, copy);
	}

	public static ItemStack get(Player player, int slot) {
		List<ItemStack> list = get(player);
		return slot >= 0 && slot < list.size() ? list.get(slot) : ItemStack.EMPTY;
	}

	public static boolean isAccessory(ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
		if (id == null || !"projecte".equals(id.getNamespace())) {
			return false;
		}
		String path = id.getPath();
		return path.contains("ring") || path.contains("amulet") || path.contains("stone") || path.contains("band")
				|| path.contains("watch") || path.contains("talisman") || path.contains("gem")
				|| path.contains("arcana") || path.contains("black_hole") || path.contains("swiftwolf")
				|| path.contains("evertide") || path.contains("volcanite") || path.contains("density");
	}

	public static boolean hasActive(Player player, Class<? extends Item> type) {
		for (ItemStack stack : all(player)) {
			if (!stack.isEmpty() && type.isInstance(stack.getItem()) && stack.getOrDefault(PEDataComponents.ACTIVE, false)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Accessory slots plus the player's inventory, matching the original mod's behaviour: without Curios, rings and amulets also work while merely carried.
	 * Passives (flight, step assist, fire immunity, ...) query this; per-tick effects stay slot-only so an item in the inventory is not ticked twice.
	 */
	public static Iterable<ItemStack> all(Player player) {
		List<ItemStack> items = new ArrayList<>(SLOTS + player.getInventory().getContainerSize());
		items.addAll(get(player));
		for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
			items.add(player.getInventory().getItem(slot));
		}
		return items;
	}
}
