package moze_intel.projecte.gameObjs;

import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class AlchemicalChestBlock extends Block implements EntityBlock {

	private static final VoxelShape SHAPE = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 14.0D, 15.0D);

	@Override
	protected VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	public static final MapCodec<AlchemicalChestBlock> CODEC = simpleCodec(AlchemicalChestBlock::new);

	@Override
	public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, net.minecraft.core.Direction direction) {
		if (level.getBlockEntity(pos) instanceof AlchemicalChestBlockEntity chest) {
			int filled = 0;
			for (int i = 0; i < AlchemicalChestBlockEntity.SIZE; i++) {
				if (!chest.getInventory().getItem(i).isEmpty()) {
					filled++;
				}
			}
			return filled == 0 ? 0 : (int) Math.max(1L, Math.min(15L, (long) filled * 15L / AlchemicalChestBlockEntity.SIZE));
		}
		return 0;
	}

	@Override
	protected boolean hasAnalogOutputSignal(BlockState state) {
		return true;
	}

	public AlchemicalChestBlock(BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<? extends Block> codec() {
		return CODEC;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new AlchemicalChestBlockEntity(pos, state);
	}

	/** Original {@code BlockDirection#onRemove}: the 104 stored slots are thrown out when the chest is broken. */
	@Override
	protected void affectNeighborsAfterRemoval(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, boolean isMoving) {
		if (level.getBlockEntity(pos) instanceof AlchemicalChestBlockEntity chest) {
			chest.dropContents();
		}
		super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
	}

	@SuppressWarnings("unchecked")
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide()) {
			return null;
		}
		return (BlockEntityTicker<T>) (BlockEntityTicker<AlchemicalChestBlockEntity>) (lvl, pos, blockState, chest) -> chest.tick();
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
			open(serverPlayer, pos);
		}
		return InteractionResult.SUCCESS;
	}

	public static void open(ServerPlayer player, BlockPos pos) {
		player.openMenu(new Provider(pos));
	}

	private record Provider(BlockPos pos) implements MenuProvider, ExtendedScreenHandlerFactory<BlockPos> {

		@Override
		public Component getDisplayName() {
			return Component.translatable("block.projecte.alchemical_chest");
		}

		@Override
		public AbstractContainerMenu createMenu(int windowId, Inventory inventory, Player player) {
			return new AlchemicalChestMenu(windowId, inventory, player, pos);
		}

		@Override
		public BlockPos getScreenOpeningData(ServerPlayer player) {
			return pos;
		}
	}
}

