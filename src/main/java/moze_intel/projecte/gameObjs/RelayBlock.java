package moze_intel.projecte.gameObjs;

import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

	public class RelayBlock extends Block implements EntityBlock {

	@Override
	public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, net.minecraft.core.Direction direction) {
		if (level.getBlockEntity(pos) instanceof RelayBlockEntity relay && relay.getEmc() > 0) {
			return (int) Math.max(1L, Math.min(15L, relay.getEmc() * 15L / relay.getMaxEmc()));
		}
		return 0;
	}

	@Override
	protected boolean hasAnalogOutputSignal(BlockState state) {
		return true;
	}

	public static final MapCodec<RelayBlock> CODEC = simpleCodec(RelayBlock::new);

	private final RelayBlockEntity.Tier tier;

	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

	public RelayBlock(BlockBehaviour.Properties properties) {
		this(properties, RelayBlockEntity.Tier.MK1);
	}

	public RelayBlock(BlockBehaviour.Properties properties, RelayBlockEntity.Tier tier) {
		super(properties);
		this.tier = tier;
	}

	public RelayBlockEntity.Tier tier() {
		return this.tier;
	}

	@Override
	protected MapCodec<? extends Block> codec() {
		return CODEC;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new RelayBlockEntity(pos, state);
	}

	@Override
	protected void affectNeighborsAfterRemoval(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, boolean isMoving) {
		if (level.getBlockEntity(pos) instanceof RelayBlockEntity relay) {
			relay.dropContents();
		}
		super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
	}

	@SuppressWarnings("unchecked")
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide()) {
			return null;
		}
		return (BlockEntityTicker<T>) (BlockEntityTicker<RelayBlockEntity>) (lvl, pos, blockState, relay) -> relay.tick();
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
			open(serverPlayer, pos);
		}
		return InteractionResult.SUCCESS;
	}

	public static void open(ServerPlayer player, BlockPos pos) {
		RelayBlockEntity.Tier tier = player.level().getBlockState(pos).getBlock() instanceof RelayBlock relay
				? relay.tier() : RelayBlockEntity.Tier.MK1;
		player.openMenu(new Provider(pos, tier));
	}

	private record Provider(BlockPos pos, RelayBlockEntity.Tier tier) implements MenuProvider, ExtendedScreenHandlerFactory<BlockPos> {

		@Override
		public Component getDisplayName() {
			return Component.translatable("block.projecte.relay");
		}

		@Override
		public AbstractContainerMenu createMenu(int windowId, Inventory inventory, Player player) {
			return new RelayMenu(windowId, inventory, player, pos);
		}

		@Override
		public BlockPos getScreenOpeningData(ServerPlayer player) {
			return pos;
		}
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	protected BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	protected BlockState mirror(BlockState state, Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}
}

