package moze_intel.projecte.gameObjs;

import moze_intel.projecte.EmcStore;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Repair talisman, following the original {@code RepairTalisman}: while carried it repairs one durability point per second on every repairable damaged item
 * in the player's inventory and accessory slots, skipping the item being swung. It is always on; the original has no toggle.
 */
public class RepairTalismanItem extends Item {

	public RepairTalismanItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		// Original RepairTalisman has no right-click toggle; it is always active while carried.
		return InteractionResult.PASS;
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
		if (entity instanceof ServerPlayer player && level.getGameTime() % 20L == 0L) {
			repairInventory(player);
		}
	}

	/** Repairs the player inventory plus the accessory slots, like the original inventory + Curios handler pass. */
	public static int repairInventory(ServerPlayer player) {
		int repaired = 0;
		ItemStack swinging = player.swinging ? player.getMainHandItem() : ItemStack.EMPTY;
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			if (repairOne(player.getInventory().getItem(i), swinging)) {
				repaired++;
			}
		}
		for (ItemStack stack : AccessoryData.get(player)) {
			if (repairOne(stack, swinging)) {
				repaired++;
			}
		}
		return repaired;
	}

	private static boolean repairOne(ItemStack stack, ItemStack swinging) {
		if (stack.isEmpty() || stack == swinging || stack.has(PEDataComponents.MODE)
				|| !stack.isDamageableItem() || stack.getDamageValue() <= 0) {
			// Original RepairTalisman skips items exposing the MODE_CHANGER capability (mode tools).
			return false;
		}
		stack.setDamageValue(stack.getDamageValue() - 1);
		return true;
	}

	public static int repairAll(ServerPlayer player) {
		return repairInventory(player);
	}
}
