package moze_intel.projecte.gameObjs;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * Body stone: while ACTIVE and carried in the hotbar/offhand (or an accessory slot), keep 64 EMC in the stone and feed
 * the player on the configured feed cooldown. Original {@code BodyStone}: 2 food points / 10 saturation per activation.
 */
public class BodyStoneItem extends Item implements AccessoryTickItem {

	public BodyStoneItem(Properties properties) {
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
		if (GemArmorAbilities.checkFeedCooldown(player)) {
			player.getFoodData().eat(2, 10.0F);
			player.gameEvent(GameEvent.EAT);
			PESounds.play(player.level(), player.blockPosition(), "heal", 0.6F, 1.0F);
			ItemEmc.consume(stack, 64L);
		}
	}

	public static void tick(ServerPlayer player) {
		if (player.getFoodData().getFoodLevel() < 20) {
			player.getFoodData().eat(2, 10.0F);
			PESounds.play(player.level(), player.blockPosition(), "heal", 0.6F, 1.0F);
		}
	}

	/** Original BodyStone pedestal: one food point and 1 saturation, not the held-item 2/10. */
	public static void pedestalFeed(ServerPlayer player) {
		if (player.getFoodData().getFoodLevel() < 20) {
			player.getFoodData().eat(1, 1.0F);
			PESounds.play(player.level(), player.blockPosition(), "heal", 0.6F, 1.0F);
		}
	}
}
