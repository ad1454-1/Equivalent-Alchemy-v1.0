package moze_intel.projecte.integration.jade;

import moze_intel.projecte.gameObjs.EmcStorage;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Client side half of the Jade integration: shows the buffered EMC of a ProjectE machine. */
public class EmcClientProvider implements IBlockComponentProvider {

	public static final EmcClientProvider INSTANCE = new EmcClientProvider();
	public static final Identifier UID = Identifier.fromNamespaceAndPath("projecte", "emc");

	@Override
	public Identifier getUid() {
		return UID;
	}

	@Override
	public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
		CompoundTag data = accessor.getServerData();
		if (data.contains(EmcServerDataProvider.EMC)) {
			addEmc(tooltip, data.getLongOr(EmcServerDataProvider.EMC, 0L),
					data.getLongOr(EmcServerDataProvider.MAX_EMC, Long.MAX_VALUE));
			return;
		}
		BlockEntity blockEntity = accessor.getBlockEntity();
		if (blockEntity instanceof EmcStorage storage) {
			addEmc(tooltip, storage.getEmc(), storage.getMaxEmc());
		}
	}

	private static void addEmc(ITooltip tooltip, long emc, long maxEmc) {
		String text = maxEmc == Long.MAX_VALUE || maxEmc <= 0
				? String.format("EMC: %,d", emc)
				: String.format("EMC: %,d / %,d", emc, maxEmc);
		tooltip.add(Component.literal(text));
	}
}
