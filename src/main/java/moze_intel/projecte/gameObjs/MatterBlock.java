package moze_intel.projecte.gameObjs;

import net.minecraft.world.level.block.Block;

/**
 * Original {@code MatterBlock}: a block made of dark or red matter. Only a tool of the same or higher matter tier can
 * break it (and such tools break it instantly, see {@code ToolHelper.canMatterMine}).
 */
public class MatterBlock extends Block implements IMatterBlock {

	private final int matterTier;

	public MatterBlock(Properties properties, int matterTier) {
		super(properties);
		this.matterTier = matterTier;
	}

	@Override
	public int getMatterTier() {
		return matterTier;
	}
}
