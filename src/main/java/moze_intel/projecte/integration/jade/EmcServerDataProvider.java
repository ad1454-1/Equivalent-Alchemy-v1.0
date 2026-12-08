package moze_intel.projecte.integration.jade;

import moze_intel.projecte.gameObjs.EmcStorage;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

/**
 * Server side half of the Jade integration: pushes the machine's buffered EMC to the client. Since 1.21.6 Jade requires this to be a separate object from the
 * client-side component provider.
 */
public class EmcServerDataProvider implements IServerDataProvider<BlockAccessor> {

	public static final EmcServerDataProvider INSTANCE = new EmcServerDataProvider();

	static final String EMC = "projecte_emc";
	static final String MAX_EMC = "projecte_max_emc";

	@Override
	public Identifier getUid() {
		return EmcClientProvider.UID;
	}

	@Override
	public void appendServerData(CompoundTag tag, BlockAccessor accessor) {
		if (accessor.getBlockEntity() instanceof EmcStorage storage) {
			tag.putLong(EMC, storage.getEmc());
			tag.putLong(MAX_EMC, storage.getMaxEmc());
		}
	}

	@Override
	public boolean shouldRequestData(BlockAccessor accessor) {
		return accessor.getBlockEntity() instanceof EmcStorage;
	}
}
