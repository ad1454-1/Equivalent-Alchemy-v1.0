package moze_intel.projecte.gameObjs;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import moze_intel.projecte.EmcValues;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;

/**
 * Original {@code MercurialEye}: six building modes, powered exclusively by the Klein star stored in the eye's own slot 0
 * (the GUI, opened with the extra-function key, holds the star and the target block).
 *
 * <p>The EXTENSION / TRANSMUTATION modes use the original face-plane 3D BFS (at most {@code side*side*4} attempts),
 * instead of a cube. Target blocks keep their placed block state and the EMC difference is computed from the same
 * values as the shop (no more {@code max(1, value)}).</p>
 */
public class MercurialEyeItem extends Item {

	/** Slot 0 of the original {@code EYE_INVENTORY}: the Klein star that pays for the blocks. */
	public static final int KLEIN_SLOT = 0;
	/** Slot 1 of the original {@code EYE_INVENTORY}: the target block. */
	public static final int TARGET_SLOT = 1;
	/** Original {@code ItemMode} numCharges for the eye. */
	private static final int NUM_CHARGES = 4;

	public MercurialEyeItem(Properties properties) {
		super(properties);
	}

	/**
	 * Reads the item's two slot container (star + target), matching the original {@code EYE_INVENTORY} component.
	 * The original {@code EyeItemHandler} always exposes exactly two slots; {@code ItemContainerContents} may
	 * compress empty slots in {@code nonEmptyItemsCopy()}, so read through a fixed-size {@link NonNullList} instead.
	 */
	public static List<ItemStack> eyeSlots(ItemStack eye) {
		net.minecraft.core.NonNullList<ItemStack> list =
				net.minecraft.core.NonNullList.withSize(2, ItemStack.EMPTY);
		net.minecraft.world.item.component.ItemContainerContents contents =
				eye.get(net.minecraft.core.component.DataComponents.CONTAINER);
		if (contents != null) {
			contents.copyInto(list);
		}
		return List.of(list.get(0), list.get(1));
	}

	public static ItemStack eyeSlot(ItemStack eye, int slot) {
		return eyeSlots(eye).get(slot);
	}

	/** Writes one slot back into the component (the stack size is always 1, like the original handler). */
	public static void setEyeSlot(ItemStack eye, int slot, ItemStack value) {
		net.minecraft.core.NonNullList<ItemStack> list =
				net.minecraft.core.NonNullList.withSize(2, ItemStack.EMPTY);
		net.minecraft.world.item.component.ItemContainerContents contents =
				eye.get(net.minecraft.core.component.DataComponents.CONTAINER);
		if (contents != null) {
			contents.copyInto(list);
		}
		list.set(slot, value.isEmpty() ? ItemStack.EMPTY : value.copyWithCount(1));
		eye.set(net.minecraft.core.component.DataComponents.CONTAINER,
				net.minecraft.world.item.component.ItemContainerContents.fromItems(list));
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (stack.getOrDefault(PEDataComponents.MODE, 0) != 0) {
			//Original: only CREATION mode does anything on a right click in the air
			return InteractionResult.PASS;
		}
		if (!(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.SUCCESS;
		}
		Vec3 look = serverPlayer.getEyePosition().add(serverPlayer.getLookAngle().scale(2.0D));
		BlockPos target = BlockPos.containing(look);
		return formBlocks(serverPlayer, stack, hand, level, target, null) > 0
				? InteractionResult.SUCCESS : InteractionResult.PASS;
	}

	/** Original {@code MercurialEye#useOn}: always form blocks with the current mode. */
	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (!(context.getPlayer() instanceof ServerPlayer player)) {
			return InteractionResult.SUCCESS;
		}
		ItemStack stack = context.getItemInHand();
		if (targetBlock(stack) == Blocks.AIR && !isExtension(stack)) {
			return InteractionResult.PASS;
		}
		int changed = formBlocks(player, stack, context.getHand(), context.getLevel(), context.getClickedPos(),
				context.getClickedFace());
		return changed > 0 ? InteractionResult.SUCCESS : InteractionResult.PASS;
	}

	/** Public helper used by the selftest: transmutes a 3x3 panel (kept for compatibility). */
	public static int transmute(ServerPlayer player, BlockPos pos) {
		return PhilosophersStoneItem.transmuteArea(player, pos, true, 1);
	}

	public static void openGui(ServerPlayer player) {
		openGui(player, InteractionHand.MAIN_HAND);
	}

	public static void openGui(ServerPlayer player, InteractionHand hand) {
		player.openMenu(new Provider(hand));
	}

	private record Provider(InteractionHand hand) implements MenuProvider, ExtendedScreenHandlerFactory<Unit> {
		@Override
		public Component getDisplayName() {
			return Component.translatable("item.projecte.mercurial_eye");
		}

		@Override
		public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
			return new MercurialEyeMenu(id, inventory, hand);
		}

		@Override
		public Unit getScreenOpeningData(ServerPlayer player) {
			return Unit.INSTANCE;
		}
	}

	private static boolean isExtension(ItemStack eye) {
		int mode = eye.getOrDefault(PEDataComponents.MODE, 0);
		return mode == 1 || mode == 2;
	}

	/** Original target: the block item stored in slot 1 of the eye. */
	private static Block targetBlock(ItemStack eye) {
		ItemStack target = eyeSlot(eye, TARGET_SLOT);
		if (target.isEmpty()) {
			return Blocks.AIR;
		}
		return Block.byItem(target.getItem());
	}

	/**
	 * Original {@code MercurialEye#formBlocks}. Returns the number of changed blocks.
	 *
	 * @param startingPos the clicked block (or the block in front of the player when {@code facing} is null)
	 * @param facing      the clicked face, or null for a right click in the air
	 */
	public static int formBlocks(ServerPlayer player, ItemStack eye, InteractionHand hand, Level level,
			BlockPos startingPos, Direction facing) {
		ItemStack klein = eyeSlot(eye, KLEIN_SLOT);
		if (!(klein.getItem() instanceof KleinStarItem)) {
			playNoEmcSound(player);
			return 0;
		}
		BlockState startingState = level.getBlockState(startingPos);
		long startingBlockEmc = EmcValues.value(startingState.getBlock().asItem());
		ItemStack target = eyeSlot(eye, TARGET_SLOT);
		BlockState newState;
		long newBlockEmc;
		int mode = eye.getOrDefault(PEDataComponents.MODE, 0);
		BlockPlaceContext context;
		BlockHitResult hitResult;
		if (facing == null) {
			hitResult = new BlockHitResult(startingPos.getCenter(), Direction.UP, startingPos, true);
		} else {
			hitResult = new BlockHitResult(startingPos.relative(facing).getCenter(), facing, startingPos, false);
		}
		if (!target.isEmpty()) {
			context = new BlockPlaceContext(player, hand, target.copy(), hitResult);
			newState = stackToState(target, context);
			newBlockEmc = EmcValues.value(target.getItem());
			if (newBlockEmc == 0) {
				//If the target no longer has an EMC value fail
				return 0;
			}
		} else if (startingBlockEmc != 0 && isExtension(eye)) {
			//If there is no item key, attempt to determine it for extension mode
			newState = startingState;
			newBlockEmc = startingBlockEmc;
			context = new BlockPlaceContext(player, hand, new ItemStack(newState.getBlock()), hitResult);
		} else {
			return 0;
		}
		if (newState == null || newState.isAir()) {
			return 0;
		}

		List<ItemStack> drops = new ArrayList<>();
		int charge = Math.min(NUM_CHARGES, eye.getOrDefault(PEDataComponents.CHARGE, 0));
		int hitTargets = 0;
		if (mode == 0) {
			//CREATION
			if (facing != null && (!context.replacingClickedOnBlock()
					|| context.isSecondaryUseActive() && !startingState.isAir())) {
				BlockPos offsetPos = startingPos.relative(facing);
				BlockState offsetState = level.getBlockState(offsetPos);
				if (!offsetState.canBeReplaced(context)) {
					return 0;
				}
				long offsetBlockEmc = EmcValues.value(offsetState.getBlock().asItem());
				//Just in case it is not air but is a replaceable block like tall grass, get the proper EMC instead of just 0
				if (doBlockPlace(player, level, offsetState, offsetPos, newState, eye, offsetBlockEmc, newBlockEmc, drops, context)) {
					hitTargets++;
				}
			} else if (doBlockPlace(player, level, startingState, startingPos, newState, eye, startingBlockEmc,
					newBlockEmc, drops, context)) {
				hitTargets++;
			}
		} else if (mode == 5) {
			//PILLAR: fills replaceable blocks in up to a 3x3x3/6/9/12/15 area
			if (facing == null) {
				return 0;
			}
			net.minecraft.world.phys.AABB bounds = ToolHelper.getBroadDeepBox(startingPos, facing, 1, 3 * charge + 2);
			hitTargets += fillGaps(player, level, context, startingState, newState, newBlockEmc, bounds, eye, drops);
		} else if (mode == 2) {
			//EXTENSION_CLASSIC: fills in the gaps in up to a 9x9x1 area
			if (facing == null) {
				return 0;
			}
			net.minecraft.world.phys.AABB bounds = ToolHelper.getBroadDeepBox(startingPos, facing, charge, 0);
			hitTargets += fillGaps(player, level, context, startingState, newState, newBlockEmc, bounds, eye, drops);
		} else if (mode == 4) {
			//TRANSMUTATION_CLASSIC: if state is same as the start state replace it in an up to 9x9x1 area
			if (facing == null) {
				return 0;
			}
			net.minecraft.world.phys.AABB bounds = ToolHelper.getBroadDeepBox(startingPos, facing, charge, 0);
			for (BlockPos pos : ToolHelper.getPositionsInBox(bounds)) {
				BlockState placedState = level.getBlockState(pos);
				//Ensure we are immutable so that removal/placing doesn't act weird
				if (placedState == startingState && doBlockPlace(player, level, placedState, pos.immutable(), newState,
						eye, startingBlockEmc, newBlockEmc, drops, context)) {
					hitTargets++;
				}
			}
		} else {
			//EXTENSION / TRANSMUTATION: original 3D BFS along the clicked face.
			if (startingState.isAir() || facing == null) {
				return 0;
			}
			LinkedList<BlockPos> possibleBlocks = new LinkedList<>();
			Set<BlockPos> visited = new HashSet<>();
			possibleBlocks.add(startingPos);
			visited.add(startingPos);
			int side = 2 * charge + 1;
			int size = side * side;
			int totalTries = size * 4;
			for (int attemptedTargets = 0; attemptedTargets < totalTries && !possibleBlocks.isEmpty(); attemptedTargets++) {
				BlockPos pos = possibleBlocks.poll();
				BlockState checkState = level.getBlockState(pos);
				if (startingState != checkState) {
					continue;
				}
				BlockPos offsetPos = pos.relative(facing);
				BlockState offsetState = level.getBlockState(offsetPos);
				if (!offsetState.isFaceSturdy(level, offsetPos, facing)) {
					boolean hit = false;
					if (mode == 1) {
						VoxelShape cbBox = startingState.getCollisionShape(level, offsetPos);
						if (level.isUnobstructed(null, cbBox)) {
							long offsetBlockEmc = EmcValues.value(offsetState.getBlock().asItem());
							hit = doBlockPlace(player, level, offsetState, offsetPos, newState, eye, offsetBlockEmc,
									newBlockEmc, drops, context);
						}
					} else if (mode == 3) {
						hit = doBlockPlace(player, level, checkState, pos, newState, eye, startingBlockEmc,
								newBlockEmc, drops, context);
					}
					if (hit) {
						hitTargets++;
						if (hitTargets >= size) {
							break;
						}
						for (Direction direction : Direction.values()) {
							if (facing.getAxis() != direction.getAxis()) {
								BlockPos offset = pos.relative(direction);
								if (visited.add(offset)) {
									possibleBlocks.offer(offset);
								}
								BlockPos offsetOpposite = pos.relative(direction.getOpposite());
								if (visited.add(offsetOpposite)) {
									possibleBlocks.offer(offsetOpposite);
								}
							}
						}
					}
				}
			}
		}

		if (hitTargets > 0) {
			float pitch = 2.0F / ((float) charge / NUM_CHARGES + 2.0F);
			PESounds.play(level, startingPos, "power", 0.8F, pitch);
			//Make all the drops fall together
			ToolHelper.createLootDrop(drops, level, startingPos);
		}
		return hitTargets;
	}

	private static void playNoEmcSound(Player player) {
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(), PESounds.get("uncharge"),
				net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 1.0F);
	}

	private static BlockState stackToState(ItemStack stack, BlockPlaceContext context) {
		if (stack.getItem() instanceof BlockItem blockItem) {
			return blockItem.getBlock().getStateForPlacement(context);
		}
		return null;
	}

	private static boolean doBlockPlace(ServerPlayer player, Level level, BlockState oldState, BlockPos placePos,
			BlockState newState, ItemStack eye, long oldEmc, long newEmc, List<ItemStack> drops,
			BlockPlaceContext context) {
		if (oldState.hasBlockEntity()) {
			return false;
		} else if (!newState.getValues().isEmpty()) {
			//If the block has multiple states, make sure we update the state based on where we are placing it
			BlockPlaceContext adjustedContext = new ForcedReplaceContext(
					BlockPlaceContext.at(context, placePos, context.getClickedFace()));
			newState = newState.getBlock().getStateForPlacement(adjustedContext);
			if (newState == null) {
				return false;
			}
		}
		return doBlockPlace(player, level, oldState, placePos, newState, eye, oldEmc, newEmc, drops);
	}

	private static boolean doBlockPlace(ServerPlayer player, Level level, BlockState oldState, BlockPos placePos,
			BlockState newState, ItemStack eye, long oldEmc, long newEmc, List<ItemStack> drops) {
		if (oldState == newState || oldState.hasBlockEntity()) {
			return false;
		}
		ItemStack klein = eyeSlot(eye, KLEIN_SLOT);
		if (!(klein.getItem() instanceof KleinStarItem) || KleinStarItem.stored(klein) < newEmc - oldEmc) {
			playNoEmcSound(player);
			return false;
		}
		if (oldEmc == 0 && oldState.getDestroySpeed(level, placePos) == Block.INDESTRUCTIBLE) {
			//Don't allow replacing unbreakable blocks (unless they have an EMC value)
			return false;
		}
		if (!ToolHelper.hasBreakPermission(player, level, placePos)) {
			return false;
		}
		ItemStack replacement = klein.copy();
		if (oldEmc > newEmc) {
			KleinStarItem.addStored(replacement, oldEmc - newEmc);
		} else if (oldEmc != newEmc) {
			if (oldEmc == 0) {
				//Drop the block because it doesn't have an emc value
				drops.addAll(Block.getDrops(oldState, (net.minecraft.server.level.ServerLevel) level, placePos, null, player, eye));
			}
			KleinStarItem.removeStored(replacement, newEmc - oldEmc);
		}
		level.setBlockAndUpdate(placePos, newState);
		setEyeSlot(eye, KLEIN_SLOT, replacement);
		return true;
	}

	/** {@code BlockPlaceContext#replaceClicked} is protected in 1.21.11; the original sets it for multi-state placement. */
	private static final class ForcedReplaceContext extends BlockPlaceContext {

		private ForcedReplaceContext(BlockPlaceContext context) {
			super(context);
			//Ensure that the context returns the actual spot and knows we are replacing the existing state
			this.replaceClicked = true;
		}
	}

	private static int fillGaps(ServerPlayer player, Level level, BlockPlaceContext context, BlockState startingState,
			BlockState newState, long newBlockEmc, net.minecraft.world.phys.AABB bounds, ItemStack eye, List<ItemStack> drops) {
		int hitTargets = 0;
		for (BlockPos pos : ToolHelper.getPositionsInBox(bounds)) {
			VoxelShape shape = startingState.getCollisionShape(level, pos);
			if (!level.isUnobstructed(null, shape)) {
				continue;
			}
			BlockPlaceContext adjustedContext = BlockPlaceContext.at(context, pos, context.getClickedFace());
			if (!adjustedContext.replacingClickedOnBlock()) {
				continue;
			}
			BlockState placeState = level.getBlockState(pos);
			long placeBlockEmc = EmcValues.value(placeState.getBlock().asItem());
			if (!newState.getValues().isEmpty() && newState.getBlock().getStateForPlacement(adjustedContext) == null) {
				continue;
			}
			if (doBlockPlace(player, level, placeState, pos.immutable(), newState, eye, placeBlockEmc, newBlockEmc,
					drops, adjustedContext)) {
				hitTargets++;
			}
		}
		return hitTargets;
	}
}
