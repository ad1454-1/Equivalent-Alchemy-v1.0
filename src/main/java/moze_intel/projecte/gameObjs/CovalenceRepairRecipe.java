package moze_intel.projecte.gameObjs;

import moze_intel.projecte.PE211;

import java.util.ArrayList;
import java.util.List;
import moze_intel.projecte.EmcValues;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * Covalence dust repair: one damaged item plus any covalence dust in a crafting grid repairs durability using the dust EMC.
 */
public class CovalenceRepairRecipe extends CustomRecipe {

	public CovalenceRepairRecipe() {
		super(CraftingBookCategory.MISC);
	}

	private static ItemStack findTool(CraftingInput input) {
		ItemStack tool = ItemStack.EMPTY;
		for (ItemStack stack : input.items()) {
			if (stack.isEmpty() || isDust(stack)) {
				continue;
			}
			if (!stack.isDamageableItem() || stack.getDamageValue() <= 0 || !tool.isEmpty()) {
				return ItemStack.EMPTY;
			}
			tool = stack;
		}
		return tool;
	}

	private static boolean isDust(ItemStack stack) {
		return stack.is(PE211.LOW_COVALENCE_DUST) || stack.is(PE211.MEDIUM_COVALENCE_DUST) || stack.is(PE211.HIGH_COVALENCE_DUST);
	}

	private static long dustEmc(CraftingInput input) {
		long value = 0L;
		for (ItemStack stack : input.items()) {
			if (isDust(stack)) {
				value += EmcValues.value(stack.getItem()) * stack.getCount();
			}
		}
		return value;
	}

	@Override
	public boolean matches(CraftingInput input, Level level) {
		ItemStack tool = findTool(input);
		return !tool.isEmpty() && dustEmc(input) > 0L;
	}

	@Override
	public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
		ItemStack tool = findTool(input);
		if (tool.isEmpty()) {
			return ItemStack.EMPTY;
		}
		long dust = dustEmc(input);
		long perDurability = Math.max(1L, EmcValues.value(tool.getItem()) / Math.max(1, tool.getMaxDamage()));
		int repair = (int) Math.min(tool.getDamageValue(), dust / perDurability);
		ItemStack output = tool.copy();
		output.setDamageValue(output.getDamageValue() - repair);
		return output;
	}

	@Override
	public RecipeSerializer<? extends CustomRecipe> getSerializer() {
		return PE211.COVALENCE_REPAIR_SERIALIZER;
	}
}
