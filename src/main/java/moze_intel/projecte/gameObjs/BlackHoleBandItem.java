package moze_intel.projecte.gameObjs;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.sounds.SoundSource;

/**
 * Black hole band: right click toggles it active; while active it pulls item entities within 5 blocks into the player's inventory every 10 ticks.
 */
public class BlackHoleBandItem extends Item {

	/** Original {@code BlackHoleBand.inventoryTick}: {@code player.getBoundingBox().inflate(7)}. */
	public static final double RANGE = 7.0D;

	public BlackHoleBandItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
			if (pickupFluid(serverPlayer)) {
				return InteractionResult.SUCCESS;
			}
			ItemStack stack = player.getItemInHand(hand);
			boolean active = !stack.getOrDefault(PEDataComponents.ACTIVE, false);
			stack.set(PEDataComponents.ACTIVE, active);
			player.displayClientMessage(Component.literal(active ? "黑洞戒指: 开" : "黑洞戒指: 关"), true);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
		// Original PEToggleItem: once ACTIVE the band works from any inventory slot, not only the hotbar/offhand.
		if (entity instanceof ServerPlayer player
				&& stack.getOrDefault(PEDataComponents.ACTIVE, false)) {
			collect(player);
		}
	}

	public static boolean pickupFluid(ServerPlayer player) {
		BlockHitResult hit = getPlayerPOVHitResult(player.level(), player, ClipContext.Fluid.SOURCE_ONLY);
		if (hit.getType() != HitResult.Type.BLOCK) {
			return false;
		}
		return pickupFluidAt(player, hit.getBlockPos());
	}

	public static boolean pickupFluidAt(ServerPlayer player, net.minecraft.core.BlockPos pos) {
		if (!ToolHelper.hasBreakPermission(player, player.level(), pos)) {
			return false;
		}
		BlockState state = player.level().getBlockState(pos);
		if (!(state.getBlock() instanceof BucketPickup pickup)) {
			return false;
		}
		ItemStack picked = pickup.pickupBlock(player, player.level(), pos, state);
		if (picked.isEmpty()) {
			return false;
		}
		if (!player.getInventory().add(picked)) {
			player.drop(picked, false);
		}
		pickup.getPickupSound().ifPresent(sound -> player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F));
		return true;
	}

	/**
	 * Original {@code BlackHoleBand.inventoryTick} gravitates item entities inside {@code inflate(7)}. PE-022 once limited
	 * this to stacks the inventory could not hold, which made the band look dead while the inventory had space; the band is
	 * supposed to pull drops towards the player, so pull every live drop in range again.
	 */
	public static int collect(ServerPlayer player) {
		int collected = 0;
		for (ItemEntity itemEntity : player.level().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(RANGE))) {
			if (itemEntity.isRemoved()) {
				continue;
			}
			net.minecraft.world.phys.Vec3 difference = player.position().subtract(itemEntity.position());
			double velocity = 1.0D - difference.length() / 15.0D;
			if (velocity > 0.0D) {
				velocity *= velocity;
				itemEntity.addDeltaMovement(difference.normalize().scale(velocity).multiply(0.1D, 0.2D, 0.1D));
				itemEntity.hurtMarked = true;
				collected++;
			}
		}
		return collected;
	}

	/**
	 * Original {@code BlackHoleBand#updateInPedestal}: gravitate item entities toward the pedestal and push the ones
	 * that reach it into any adjacent container (the original targets neighbouring item handlers).
	 */
	public static int pedestalEffect(ServerLevel level, net.minecraft.core.BlockPos pos,
			net.minecraft.world.phys.AABB bounds) {
		net.minecraft.world.phys.Vec3 target = net.minecraft.world.phys.Vec3.atCenterOf(pos);
		int moved = 0;
		for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, bounds,
				entity -> !entity.isSpectator() && entity.isAlive())) {
			net.minecraft.world.phys.Vec3 difference = target.subtract(item.position());
			double velocity = 1.0D - difference.length() / 15.0D;
			if (velocity > 0.0D) {
				velocity *= velocity;
				item.addDeltaMovement(difference.normalize().scale(velocity).multiply(0.1D, 0.2D, 0.1D));
			}
			if (item.distanceToSqr(target) >= 1.21D) {
				continue;
			}
			ItemStack stack = item.getItem();
			for (net.minecraft.core.Direction direction : net.minecraft.core.Direction.values()) {
				if (level.getBlockEntity(pos.relative(direction)) instanceof net.minecraft.world.Container container) {
					int inserted = insertIntoContainer(container, stack);
					if (inserted > 0) {
						moved++;
						stack.shrink(inserted);
						if (stack.isEmpty()) {
							item.discard();
							break;
						}
					}
				}
			}
			item.setItem(stack);
		}
		return moved;
	}

	/** Inserts as much of {@code source} as fits, returning how many items the container accepted. */
	private static int insertIntoContainer(net.minecraft.world.Container container, ItemStack source) {
		int original = source.getCount();
		ItemStack remaining = source.copy();
		for (int i = 0; i < container.getContainerSize() && !remaining.isEmpty(); i++) {
			ItemStack existing = container.getItem(i);
			if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(existing, remaining)
					&& existing.getCount() < existing.getMaxStackSize()) {
				int move = Math.min(remaining.getCount(), existing.getMaxStackSize() - existing.getCount());
				existing.grow(move);
				remaining.shrink(move);
				container.setChanged();
			}
		}
		for (int i = 0; i < container.getContainerSize() && !remaining.isEmpty(); i++) {
			if (container.getItem(i).isEmpty()) {
				container.setItem(i, remaining.copy());
				remaining = ItemStack.EMPTY;
			}
		}
		return original - remaining.getCount();
	}

	/** Non destructive "does the whole stack fit" check over the main inventory (kept for callers/tests). */
	private static boolean fitsFully(ServerPlayer player, ItemStack stack) {
		int space = 0;
		for (ItemStack slot : player.getInventory().getNonEquipmentItems()) {
			if (slot.isEmpty()) {
				space += stack.getMaxStackSize();
			} else if (ItemStack.isSameItemSameComponents(slot, stack)) {
				space += Math.max(0, slot.getMaxStackSize() - slot.getCount());
			}
			if (space >= stack.getCount()) {
				return true;
			}
		}
		return false;
	}
}
