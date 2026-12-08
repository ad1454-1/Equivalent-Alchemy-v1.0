package moze_intel.projecte.gameObjs;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Mind stone: original {@code MindStone} moves 50 XP per tick from the player while active, and each right click when the
 * stone is not active releases up to 50 stored XP. Sneaking toggles it so the two states stay reachable.
 */
public class MindStoneItem extends ToggleAccessoryItem implements AccessoryTickItem {

	public static final int TRANSFER_RATE = 50;

	public MindStoneItem(Properties properties) {
		super(properties, "Mind stone");
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
			ItemStack stack = player.getItemInHand(hand);
			// Original MindStone#use: only a non-ACTIVE stone releases stored XP; G changes ACTIVE.
			if (!stack.getOrDefault(PEDataComponents.ACTIVE, false)) {
				int stored = stack.getOrDefault(PEDataComponents.STORED_XP, 0);
				if (stored > 0) {
					int released = Math.min(TRANSFER_RATE, stored);
					player.giveExperiencePoints(released);
					stack.set(PEDataComponents.STORED_XP, stored - released);
					player.displayClientMessage(Component.literal("Released " + released + " XP"), true);
				}
			}
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public void inventoryTick(ItemStack stack, net.minecraft.server.level.ServerLevel level,
			net.minecraft.world.entity.Entity entity, net.minecraft.world.entity.EquipmentSlot slot) {
		if (!(entity instanceof ServerPlayer player) || !AccessoryAbilities.isInActiveSlot(player, stack)) {
			return;
		}
		super.inventoryTick(stack, level, entity, slot);
		if (stack.getOrDefault(PEDataComponents.ACTIVE, false)) {
			moveFromPlayer(player, stack);
		}
	}

	@Override
	public void onAccessoryTick(ServerPlayer player, ItemStack stack) {
		if (stack.getOrDefault(PEDataComponents.ACTIVE, false)) {
			moveFromPlayer(player, stack);
		}
	}

	private static int moveFromPlayer(ServerPlayer player, ItemStack stone) {
		int xp = Math.min(TRANSFER_RATE, Math.max(0, player.totalExperience));
		if (xp > 0) {
			player.giveExperiencePoints(-xp);
			long stored = (long) stone.getOrDefault(PEDataComponents.STORED_XP, 0) + xp;
			stone.set(PEDataComponents.STORED_XP, (int) Math.min(Integer.MAX_VALUE, stored));
		}
		return xp;
	}

	@Override
	protected void onActiveTick(ServerPlayer player) {
		// Every-tick moveFromPlayer already transfers 50 XP; an extra 20t store would double transfer.
	}

	public static int store(ServerPlayer player) {
		ItemStack stone = ItemStack.EMPTY;
		for (ItemStack candidate : AccessoryData.get(player)) {
			if (candidate.getItem() instanceof MindStoneItem && candidate.getOrDefault(PEDataComponents.ACTIVE, false)) {
				stone = candidate;
				break;
			}
		}
		for (int i = 0; i < player.getInventory().getContainerSize() && stone.isEmpty(); i++) {
			ItemStack candidate = player.getInventory().getItem(i);
			if (candidate.getItem() instanceof MindStoneItem && candidate.getOrDefault(PEDataComponents.ACTIVE, false)) {
				stone = candidate;
				break;
			}
		}
		if (stone.isEmpty()) {
			return 0;
		}
		int xp = Math.min(TRANSFER_RATE, Math.max(0, player.totalExperience));
		if (xp > 0) {
			player.giveExperiencePoints(-xp);
			long stored = (long) stone.getOrDefault(PEDataComponents.STORED_XP, 0) + xp;
			stone.set(PEDataComponents.STORED_XP, (int) Math.min(Integer.MAX_VALUE, stored));
		}
		return xp;
	}

	public static int collect(ServerPlayer player) {
		return store(player);
	}

	/**
	 * Original {@code MindStone#updateInPedestal}: gravitate experience orbs inside the pedestal bounds toward the
	 * pedestal and absorb the ones that reach it into the stored XP of the pedestal's stone.
	 */
	public static int pedestalEffect(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos,
			net.minecraft.world.phys.AABB bounds, ItemStack stone) {
		int sucked = 0;
		net.minecraft.world.phys.Vec3 target = net.minecraft.world.phys.Vec3.atCenterOf(pos);
		for (net.minecraft.world.entity.ExperienceOrb orb : level.getEntitiesOfClass(
				net.minecraft.world.entity.ExperienceOrb.class, bounds)) {
			net.minecraft.world.phys.Vec3 difference = target.subtract(orb.position());
			double velocity = 1.0D - difference.length() / 15.0D;
			if (velocity > 0.0D) {
				velocity *= velocity;
				orb.addDeltaMovement(difference.normalize().scale(velocity).multiply(0.1D, 0.2D, 0.1D));
			}
			if (orb.distanceToSqr(target) < 1.21D) {
				int stored = stone.getOrDefault(PEDataComponents.STORED_XP, 0);
				long updated = Math.min(Integer.MAX_VALUE, (long) stored + orb.getValue());
				stone.set(PEDataComponents.STORED_XP, (int) updated);
				orb.discard();
				sucked++;
			}
		}
		return sucked;
	}
}
