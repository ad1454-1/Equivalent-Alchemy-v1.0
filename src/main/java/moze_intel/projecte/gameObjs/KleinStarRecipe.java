package moze_intel.projecte.gameObjs;

import moze_intel.projecte.PE211;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * Klein star upgrade: four identical stars of one tier combine into the next tier, merging their stored EMC (original
 * {@code RecipeShapelessKleinStar}).
 */
public class KleinStarRecipe extends CustomRecipe {

	public KleinStarRecipe() {
		super(CraftingBookCategory.MISC);
	}

	private static Item nextTier(Item item) {
		if (item == PE211.KLEIN_STAR_EIN) return PE211.KLEIN_STAR_ZWEI;
		if (item == PE211.KLEIN_STAR_ZWEI) return PE211.KLEIN_STAR_DREI;
		if (item == PE211.KLEIN_STAR_DREI) return PE211.KLEIN_STAR_VIER;
		if (item == PE211.KLEIN_STAR_VIER) return PE211.KLEIN_STAR_SPHERE;
		if (item == PE211.KLEIN_STAR_SPHERE) return PE211.KLEIN_STAR_OMEGA;
		return null;
	}

	@Override
	public boolean matches(CraftingInput input, Level level) {
		Item tier = null;
		int count = 0;
		for (ItemStack stack : input.items()) {
			if (stack.isEmpty()) {
				continue;
			}
			if (nextTier(stack.getItem()) == null) {
				return false;
			}
			if (tier == null) {
				tier = stack.getItem();
			} else if (tier != stack.getItem()) {
				return false;
			}
			count++;
		}
		return count == 4 && tier != null;
	}

	@Override
	public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
		Item tier = null;
		long stored = 0L;
		for (ItemStack stack : input.items()) {
			if (stack.isEmpty()) {
				continue;
			}
			if (tier == null) {
				tier = stack.getItem();
			}
			stored += KleinStarItem.stored(stack);
		}
		Item next = nextTier(tier);
		if (next == null) {
			return ItemStack.EMPTY;
		}
		ItemStack result = new ItemStack(next);
		KleinStarItem.addStored(result, stored);
		return result;
	}

	@Override
	public RecipeSerializer<? extends CustomRecipe> getSerializer() {
		return PE211.KLEIN_STAR_SERIALIZER;
	}
}
