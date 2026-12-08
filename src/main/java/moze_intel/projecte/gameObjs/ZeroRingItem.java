package moze_intel.projecte.gameObjs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Zero ring, following the original {@code Zero}: while active it freezes water into ice and layers snow around the player
 * every tick (1/128 chance per position), and a right click performs one full (non random) freeze in a larger box.
 */
public class ZeroRingItem extends Item {

	public ZeroRingItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {

		if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
			ItemStack stack = player.getItemInHand(hand);
			// original use(): one shot freeze, box radius 3 + charge
			int charge = stack.getOrDefault(PEDataComponents.CHARGE, 0);
			freezeAround(serverPlayer, player.getBoundingBox().inflate(3.0D + charge), false);
			PESounds.play(level, player.blockPosition(), "power", 1.0F, 1.0F);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public void inventoryTick(ItemStack stack, net.minecraft.server.level.ServerLevel level, Entity entity, EquipmentSlot slot) {
		super.inventoryTick(stack, level, entity, slot);
		if (entity instanceof ServerPlayer player && stack.getOrDefault(PEDataComponents.ACTIVE, false)) {
			freezeAround(player, player.getBoundingBox().inflate(3.0D), true);
		}
	}

	/** Original pedestal behaviour: freeze the whole bounds at once and put out any burning entity inside. */
	public static int pedestalEffect(net.minecraft.server.level.ServerLevel level, net.minecraft.world.phys.AABB bounds) {
		int changed = 0;
		for (net.minecraft.core.BlockPos cursor : net.minecraft.core.BlockPos.betweenClosed(
				net.minecraft.core.BlockPos.containing(bounds.minX, bounds.minY, bounds.minZ),
				net.minecraft.core.BlockPos.containing(bounds.maxX, bounds.maxY, bounds.maxZ))) {
			net.minecraft.core.BlockPos pos = cursor.immutable();
			net.minecraft.world.level.block.state.BlockState state = level.getBlockState(pos);if (state.is(Blocks.FIRE)) {	level.removeBlock(pos, false);	changed++;	continue;}
			if (state.is(net.minecraft.world.level.block.Blocks.WATER)) {
				level.setBlockAndUpdate(pos, net.minecraft.world.level.block.Blocks.ICE.defaultBlockState());
				changed++;
			}
		}
		for (net.minecraft.world.entity.Entity entity : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class,
				bounds, entity -> !entity.isSpectator() && entity.isOnFire())) {
			entity.clearFire();
			changed++;
		}
		return changed;
	}

	/** Original {@code WorldHelper.freezeInBoundingBox}: water becomes ice, and a snow layer grows on full block faces. */
	public static int freezeAround(ServerPlayer player, AABB box, boolean random) {
		Level level = player.level();
		int changed = 0;
		for (BlockPos cursor : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY, box.minZ),
				BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
			BlockPos pos = cursor.immutable();
			BlockState state = level.getBlockState(pos);
			if (state.is(Blocks.WATER) && (!random || level.random.nextInt(128) == 0)) {
				level.setBlockAndUpdate(pos, Blocks.ICE.defaultBlockState());
				changed++;
				continue;
			}
			if (!Block.isFaceFull(state.getCollisionShape(level, pos.below()), Direction.UP)) {
				continue;
			}
			BlockPos above = pos.above();
			BlockState aboveState = level.getBlockState(above);
			BlockState replacement = null;
			if (aboveState.isAir() && (!random || level.random.nextInt(128) == 0)) {
				replacement = Blocks.SNOW.defaultBlockState();
			} else if (aboveState.is(Blocks.SNOW) && aboveState.getValue(SnowLayerBlock.LAYERS) < SnowLayerBlock.MAX_HEIGHT
					&& level.random.nextInt(Block.UPDATE_LIMIT) == 0) {
				replacement = aboveState.setValue(SnowLayerBlock.LAYERS, aboveState.getValue(SnowLayerBlock.LAYERS) + 1);
			}
			if (replacement != null) {
				level.setBlockAndUpdate(above, replacement);
				changed++;
			}
		}
		return changed;
	}
}
