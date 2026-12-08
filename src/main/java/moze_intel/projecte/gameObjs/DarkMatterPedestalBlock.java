package moze_intel.projecte.gameObjs;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Pedestal, following the original {@code Pedestal} block:
 * <ul>
 *   <li>right click with an item: insert it (only when the pedestal is empty, the first item is kept),</li>
 *   <li>right click with an empty hand: toggle the stored pedestal item's effect,</li>
 *   <li>left click / breaking: drop the stored item,</li>
 *   <li>a redstone rising edge also toggles the effect.</li>
 * </ul>
 */
public class DarkMatterPedestalBlock extends Block implements SimpleWaterloggedBlock, EntityBlock, IMatterBlock {

	private static final VoxelShape SHAPE = Shapes.or(Block.box(3, 0, 3, 13, 2, 13), Block.box(6, 2, 6, 10, 9, 10), Block.box(5, 9, 5, 11, 10, 11));

	public static final MapCodec<DarkMatterPedestalBlock> CODEC = simpleCodec(DarkMatterPedestalBlock::new);

	public DarkMatterPedestalBlock(BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(BlockStateProperties.WATERLOGGED, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(BlockStateProperties.WATERLOGGED);
	}

	@Override
	public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
		BlockState state = super.getStateForPlacement(context);
		return state == null ? null : state.setValue(BlockStateProperties.WATERLOGGED,
				context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER);
	}

	@Override
	protected FluidState getFluidState(BlockState state) {
		return state.getValue(BlockStateProperties.WATERLOGGED)
				? Fluids.WATER.getSource(false) : super.getFluidState(state);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks,
			BlockPos pos, net.minecraft.core.Direction direction, BlockPos neighborPos,
			BlockState neighborState, net.minecraft.util.RandomSource random) {
		if (state.getValue(BlockStateProperties.WATERLOGGED)) {
			ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		}
		return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
	}

	@Override
	protected VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected VoxelShape getCollisionShape(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public int getMatterTier() {
		return 0;
	}

	/** Original analog output: 0 empty, 5 non-pedestal item, 10 active pedestal item, 15 active effect. */
	@Override
	public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, net.minecraft.core.Direction direction) {
		if (level.getBlockEntity(pos) instanceof DarkMatterPedestalBlockEntity pedestal) {
			ItemStack stack = pedestal.getInventory().getItem(0);
			if (!stack.isEmpty()) {
				if (DarkMatterPedestalBlockEntity.hasEffect(stack)) {
					return pedestal.getActive() ? 15 : 10;
				}
				return 5;
			}
		}
		return 0;
	}

	@Override
	protected boolean hasAnalogOutputSignal(BlockState state) {
		return true;
	}

	@Override
	protected MapCodec<? extends Block> codec() {
		return CODEC;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new DarkMatterPedestalBlockEntity(pos, state);
	}

	/** Original {@code Pedestal#onRemove}: the stored item is thrown out when the pedestal is broken. */
	@Override
	protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean isMoving) {
		if (level.getBlockEntity(pos) instanceof DarkMatterPedestalBlockEntity pedestal) {
			dropItem(level, pos, pedestal);
		}
		super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
	}

	@SuppressWarnings("unchecked")
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide()) {
			return null;
		}
		return (BlockEntityTicker<T>) (BlockEntityTicker<DarkMatterPedestalBlockEntity>) (lvl, pos, blockState, pedestal) -> pedestal.tick();
	}

	/** Original {@code Pedestal#attack}: left clicking the pedestal pops the stored item out instead of taking it. */
	@Override
	protected void attack(BlockState state, Level level, BlockPos pos, Player player) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof DarkMatterPedestalBlockEntity pedestal) {
			dropItem(level, pos, pedestal);
		}
	}

	private static void dropItem(Level level, BlockPos pos, DarkMatterPedestalBlockEntity pedestal) {
		ItemStack stack = pedestal.getInventory().getItem(0);
		if (!stack.isEmpty()) {
			pedestal.getInventory().setItem(0, ItemStack.EMPTY);
			Block.popResource(level, pos.above(), stack);
		}
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
			InteractionHand hand, BlockHitResult hit) {
		if (stack.isEmpty()) {
			// Vanilla dispatches empty-hand clicks to useWithoutItem; returning SUCCESS here would swallow them.
			return useWithoutItem(state, level, pos, player, hit);
		}
		if (!level.isClientSide() && !stack.isEmpty() && level.getBlockEntity(pos) instanceof DarkMatterPedestalBlockEntity pedestal) {
			// Original: only fill an empty pedestal; an occupied pedestal keeps its item.
			if (pedestal.getInventory().getItem(0).isEmpty()) {
				pedestal.getInventory().setItem(0, stack.split(1));
				level.sendBlockUpdated(pos, state, state, Block.UPDATE_IMMEDIATE);
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof DarkMatterPedestalBlockEntity pedestal) {
			ItemStack stack = pedestal.getInventory().getItem(0);
			// Original: empty hand toggles the active state, but only for a genuine pedestal item.
			if (!stack.isEmpty() && DarkMatterPedestalBlockEntity.hasEffect(stack)) {
				pedestal.setActive(level, pos, !pedestal.getActive());
			}
		}
		return InteractionResult.SUCCESS;
	}

	/** Original {@code Pedestal#neighborChanged}: a redstone rising edge toggles the active state. */
	@Override
	protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, Orientation orientation, boolean movedByPiston) {
		if (level.isClientSide() || !(level.getBlockEntity(pos) instanceof DarkMatterPedestalBlockEntity pedestal)) {
			return;
		}
		boolean hasSignal = level.hasNeighborSignal(pos);
		if (pedestal.getPreviousRedstoneState() != hasSignal) {
			if (hasSignal) {
				ItemStack stack = pedestal.getInventory().getItem(0);
				if (!stack.isEmpty() && DarkMatterPedestalBlockEntity.hasEffect(stack)) {
					pedestal.setActive(level, pos, !pedestal.getActive());
				}
			}
			pedestal.setPreviousRedstoneState(hasSignal);
		}
	}
}
