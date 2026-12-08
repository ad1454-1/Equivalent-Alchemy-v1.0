package moze_intel.projecte.gameObjs;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Red matter furnace: 3 ticks per item, efficiency 4, 100% ore doubling.
 */
public class RedMatterFurnaceBlockEntity extends DarkMatterFurnaceBlockEntity {

	public static BlockEntityType<RedMatterFurnaceBlockEntity> TYPE;

	public RedMatterFurnaceBlockEntity(BlockPos pos, BlockState state) {
		super(TYPE, pos, state, 3, 4, 1.0F, RM_INPUT_SLOTS);
	}
}
