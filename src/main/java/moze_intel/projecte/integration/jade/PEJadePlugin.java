package moze_intel.projecte.integration.jade;

import moze_intel.projecte.gameObjs.CondenserBlock;
import moze_intel.projecte.gameObjs.CondenserBlockEntity;
import moze_intel.projecte.gameObjs.CondenserMK2Block;
import moze_intel.projecte.gameObjs.CondenserMK2BlockEntity;
import moze_intel.projecte.gameObjs.DarkMatterPedestalBlock;
import moze_intel.projecte.gameObjs.DarkMatterPedestalBlockEntity;
import moze_intel.projecte.gameObjs.EnergyCollectorBlock;
import moze_intel.projecte.gameObjs.EnergyCollectorBlockEntity;
import moze_intel.projecte.gameObjs.RelayBlock;
import moze_intel.projecte.gameObjs.RelayBlockEntity;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;

/** Jade entry point, declared as the {@code jade} entrypoint in fabric.mod.json. Jade requires concrete block / block entity types. */
public class PEJadePlugin implements IWailaPlugin {

	@Override
	public void register(IWailaCommonRegistration registration) {
		registration.registerBlockDataProvider(EmcServerDataProvider.INSTANCE, EnergyCollectorBlockEntity.class);
		registration.registerBlockDataProvider(EmcServerDataProvider.INSTANCE, RelayBlockEntity.class);
		registration.registerBlockDataProvider(EmcServerDataProvider.INSTANCE, CondenserBlockEntity.class);
		registration.registerBlockDataProvider(EmcServerDataProvider.INSTANCE, CondenserMK2BlockEntity.class);
		registration.registerBlockDataProvider(EmcServerDataProvider.INSTANCE, DarkMatterPedestalBlockEntity.class);
	}

	@Override
	public void registerClient(IWailaClientRegistration registration) {
		registration.registerBlockComponent(EmcClientProvider.INSTANCE, EnergyCollectorBlock.class);
		registration.registerBlockComponent(EmcClientProvider.INSTANCE, RelayBlock.class);
		registration.registerBlockComponent(EmcClientProvider.INSTANCE, CondenserBlock.class);
		registration.registerBlockComponent(EmcClientProvider.INSTANCE, CondenserMK2Block.class);
		registration.registerBlockComponent(EmcClientProvider.INSTANCE, DarkMatterPedestalBlock.class);
	}
}
