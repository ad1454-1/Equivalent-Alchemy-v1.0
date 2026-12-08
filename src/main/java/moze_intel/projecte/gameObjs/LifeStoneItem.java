package moze_intel.projecte.gameObjs;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * Life stone: heals 2 HP every active tick.
 */
public class LifeStoneItem extends ToggleAccessoryItem {

	public LifeStoneItem(Properties properties) {
		super(properties, "Life stone");
	}

	@Override
	protected void onActiveTick(ServerPlayer player) {
		ItemStack stack = ItemEmc.findActive(player, LifeStoneItem.class);
		if (stack.isEmpty() || !EmcFuel.consume(player, stack, 128L)) {
			if (!stack.isEmpty()) {
				stack.set(PEDataComponents.ACTIVE, false);
			}
			return;
		}
		heal(player);
	}

	/** Heals {@code health} and feeds {@code food}; the pedestal version uses 1.0 / 1 like the original. */
	public static void healAmount(ServerPlayer player, float health, int food) {
		if (player.getHealth() < player.getMaxHealth()) {
			player.heal(health);
		}
		if (player.getFoodData().getFoodLevel() < 20) {
			player.getFoodData().eat(food, 10.0F);
		}
	}

	public static void heal(ServerPlayer player) {
		healAmount(player, 2.0F, 2);
	}


}
