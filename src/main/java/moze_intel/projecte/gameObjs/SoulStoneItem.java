package moze_intel.projecte.gameObjs;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Soul stone: while ACTIVE and carried in the hotbar/offhand (or an accessory slot), keep 64 EMC in the stone and heal
 * the player on the configured heal cooldown. Original {@code SoulStone}: 2 health points per activation.
 */
public class SoulStoneItem extends Item implements AccessoryTickItem {

	public SoulStoneItem(Properties properties) {
		super(properties);
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
		if (!(entity instanceof ServerPlayer player)) {
			return;
		}
		boolean carried = player.getOffhandItem() == stack;
		for (int i = 0; !carried && i < net.minecraft.world.entity.player.Inventory.getSelectionSize(); i++) {
			carried = player.getInventory().getItem(i) == stack;
		}
		if (carried) {
			tickCarried(player, stack);
		}
	}

	@Override
	public void onAccessoryTick(ServerPlayer player, ItemStack stack) {
		tickCarried(player, stack);
	}

	private static void tickCarried(ServerPlayer player, ItemStack stack) {
		if (!stack.getOrDefault(PEDataComponents.ACTIVE, false)) {
			return;
		}
		//Original consumeFuel(player, stack, 64, false): top up the buffer every tick, spend it only on an activation.
		if (!EmcFuel.charge(player, stack, 64L)) {
			stack.set(PEDataComponents.ACTIVE, false);
			return;
		}
		if (GemArmorAbilities.checkHealCooldown(player)) {
			player.heal(2.0F);
			PESounds.play(player.level(), player.blockPosition(), "heal", 0.6F, 1.0F);
			ItemEmc.consume(stack, 64L);
		}
	}

	public static int collect(ServerPlayer player) {
		return heal(player);
	}

	/** Heals exactly {@code health} points; the pedestal version uses 1.0 (half a heart) like the original. */
	public static int healAmount(ServerPlayer player, float health) {
		if (player.getHealth() < player.getMaxHealth()) {
			player.heal(health);
			PESounds.play(player.level(), player.blockPosition(), "heal", 0.6F, 1.0F);
			return 1;
		}
		return 0;
	}

	public static int heal(ServerPlayer player) {
		return healAmount(player, 2.0F);
	}
}
