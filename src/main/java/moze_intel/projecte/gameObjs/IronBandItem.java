package moze_intel.projecte.gameObjs;

import net.minecraft.world.item.Item;

/**
 * Iron band. Original {@code PEItems} registers this as a plain item with no magnet/attraction logic; it is only a
 * crafting/EMC component. Do not add passive pickup behavior here.
 */
public class IronBandItem extends Item {

	public IronBandItem(Properties properties) {
		super(properties);
	}
}
