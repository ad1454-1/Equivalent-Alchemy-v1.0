package moze_intel.projecte.gameObjs;

import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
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

	public class CondenserBlock extends Block implements EntityBlock {

	private static final VoxelShape SHAPE = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 14.0D, 15.0D);

	@Override
	protected VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, net.minecraft.core.Direction direction) {
		if (level.getBlockEntity(pos) instanceof CondenserBlockEntity condenser && condenser.getEmc() > 0) {
			return (int) Math.max(1L, Math.min(15L, 1L + condenser.getEmc() / 64L));
		}
		return 0;
	}

	@Override
	protected boolean hasAnalogOutputSignal(BlockState state) {
		return true;
	}

	public static final MapCodec<CondenserBlock> CODEC = simpleCodec(CondenserBlock::new);

	public CondenserBlock(BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<? extends Block> codec() {
		return CODEC;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new CondenserBlockEntity(pos, state);
	}

	@Override
	protected void affectNeighborsAfterRemoval(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, boolean isMoving) {
		if (level.getBlockEntity(pos) instanceof CondenserBlockEntity condenser) {
			condenser.dropContents();
		}
		super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
	}

	@SuppressWarnings("unchecked")
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide()) {
			return null;
		}
		return (BlockEntityTicker<T>) (BlockEntityTicker<CondenserBlockEntity>) (lvl, pos, blockState, condenser) -> condenser.tick();
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
			open(serverPlayer, pos);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		if (!(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.PASS;
		}
		if (stack.isEmpty()) {
			open(serverPlayer, pos);
			return InteractionResult.SUCCESS;
		}
		BlockEntity blockEntity = level.getBlockEntity(pos);
		if (blockEntity instanceof CondenserBlockEntity condenser && player.isShiftKeyDown()) {
			condenser.setTarget(stack);
			player.displayClientMessage(Component.literal("鍑濊仛鍣ㄧ洰鏍? " + stack.getHoverName().getString()), true);
			return InteractionResult.SUCCESS;
		}
		open(serverPlayer, pos);
		return InteractionResult.SUCCESS;
	}

	public static void open(ServerPlayer player, BlockPos pos) {
		player.openMenu(new Provider(pos));
	}

	private record Provider(BlockPos pos) implements MenuProvider, ExtendedScreenHandlerFactory<BlockPos> {

		@Override
		public Component getDisplayName() {
			return Component.translatable("block.projecte.condenser");
		}

		@Override
		public AbstractContainerMenu createMenu(int windowId, Inventory inventory, Player player) {
			return new CondenserMenu(windowId, inventory, player, pos);
		}

		@Override
		public BlockPos getScreenOpeningData(ServerPlayer player) {
			return pos;
		}
	}
}

