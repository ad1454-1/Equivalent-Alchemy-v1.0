package moze_intel.projecte.gameObjs;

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
 * Shared base for toggle accessories: right click toggles ACTIVE, and every 20 ticks calls {@link #onActiveTick(ServerPlayer)} while active.
 */
public abstract class ToggleAccessoryItem extends Item {

	private final String displayName;

	protected ToggleAccessoryItem(Properties properties, String displayName) {
		super(properties);
		this.displayName = displayName;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!level.isClientSide() && player instanceof ServerPlayer) {
			ItemStack stack = player.getItemInHand(hand);
			boolean active = !isActive(stack);
			stack.set(PEDataComponents.ACTIVE, active);
			player.displayClientMessage(Component.literal(this.displayName + (active ? ": on" : ": off")), true);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
		if (entity instanceof ServerPlayer player && isActive(stack) && level.getGameTime() % 20L == 0L) {
			onActiveTick(player);
		}
	}

	protected abstract void onActiveTick(ServerPlayer player);

	public void onAccessoryTick(ServerPlayer player, ItemStack stack) {
		if (isActive(stack)) {
			onActiveTick(player);
		}
	}

	public static boolean isActive(ItemStack stack) {
		return stack.getOrDefault(PEDataComponents.ACTIVE, false);
	}
}
