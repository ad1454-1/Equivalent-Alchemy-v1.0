package moze_intel.projecte.integration.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeRegistration;
import moze_intel.projecte.EmcValues;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * JEI entry point, declared as the {@code jei_mod_plugin} entrypoint in fabric.mod.json. JEI already lists the mod's vanilla-type crafting recipes; this plugin
 * adds the EMC value of every ProjectE item as an ingredient info page.
 */
@JeiPlugin
public class PEJeiPlugin implements IModPlugin {

	private static final Identifier UID = Identifier.fromNamespaceAndPath("projecte", "jei");

	@Override
	public Identifier getPluginUid() {
		return UID;
	}

	@Override
	public void registerRecipes(IRecipeRegistration registration) {
		for (int index = 0; index < EmcValues.catalogSize(); index++) {
			EmcValues.Entry entry = EmcValues.entry(index);
			long emc = entry.emc();
			if (emc <= 0) {
				continue;
			}
			Identifier id = BuiltInRegistries.ITEM.getKey(entry.item());
			if (!"projecte".equals(id.getNamespace())) {
				continue;
			}
			registration.addItemStackInfo(new ItemStack(entry.item()),
					Component.literal("EMC: " + String.format("%,d", emc)));
		}
	}
}
