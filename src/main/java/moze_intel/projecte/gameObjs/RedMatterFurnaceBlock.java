package moze_intel.projecte.gameObjs;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class RedMatterFurnaceBlock extends DarkMatterFurnaceBlock {

	public static final MapCodec<RedMatterFurnaceBlock> CODEC = simpleCodec(RedMatterFurnaceBlock::new);

	public RedMatterFurnaceBlock(BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	protected net.minecraft.network.chat.Component getDisplayName() {
		return net.minecraft.network.chat.Component.translatable("block.projecte.rm_furnace");
	}

	@Override
	public int getMatterTier() {
		return 1;
	}

	@Override
	protected MapCodec<? extends Block> codec() {
		return CODEC;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new RedMatterFurnaceBlockEntity(pos, state);
	}
}
