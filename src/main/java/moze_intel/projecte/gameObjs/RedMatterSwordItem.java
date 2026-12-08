package moze_intel.projecte.gameObjs;

import net.minecraft.world.item.ItemStack;

/**
 * Original {@code RedMatterSword}: a dark matter sword with three charges and a SLAY_HOSTILE / SLAY_ALL mode.
 */
public class RedMatterSwordItem extends DarkMatterSwordItem {

	public RedMatterSwordItem(Properties properties) {
		super(properties, 3, 1);
	}

	/** Original {@code RedMatterSword#slayAll}: checks the mode component. */
	@Override
	public boolean slayAll(ItemStack stack) {
		return stack.getOrDefault(PEDataComponents.MODE, 0) == 1;
	}
}
