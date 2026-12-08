package moze_intel.projecte.gameObjs;

import moze_intel.projecte.PE211;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;

/**
 * Philosopher's stone smelting: 1 philosopher's stone + 1 coal + 7 identical smeltable items -> 7 smelting results.
 */
public class PhiloStoneSmeltingRecipe extends CustomRecipe {

	public PhiloStoneSmeltingRecipe() {
		super(CraftingBookCategory.MISC);
	}

	private static ItemStack findInput(CraftingInput inventory, Level level) {
		List<ItemStack> items = new ArrayList<>();
		boolean stone = false;
		boolean coal = false;
		for (ItemStack stack : inventory.items()) {
			if (stack.isEmpty()) {
				continue;
			}
			if (stack.is(PE211.PHILOSOPHERS_STONE)) {
				if (stone) {
					return ItemStack.EMPTY;
				}
				stone = true;
			} else if (stack.is(net.minecraft.tags.ItemTags.COALS)) {
				if (coal) {
					return ItemStack.EMPTY;
				}
				coal = true;
			} else {
				items.add(stack);
			}
		}
		if (!stone || !coal || items.size() != 7) {
			return ItemStack.EMPTY;
		}
		ItemStack first = items.get(0);
		for (ItemStack stack : items) {
			if (!ItemStack.isSameItemSameComponents(stack, first)) {
				return ItemStack.EMPTY;
			}
		}
		net.minecraft.server.MinecraftServer server = level.getServer();
		if (server == null) {
			return ItemStack.EMPTY;
		}
		SingleRecipeInput input = new SingleRecipeInput(first);
		return server.getRecipeManager().getRecipeFor(RecipeType.SMELTING, input, level).isPresent() ? first : ItemStack.EMPTY;
	}

	@Override
	public boolean matches(CraftingInput input, Level level) {
		return !findInput(input, level).isEmpty();
	}

	@Override
	public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
		Level level = PE211.SERVER == null ? null : PE211.SERVER.overworld();
		if (level == null) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = findInput(input, level);
		if (stack.isEmpty()) {
			return ItemStack.EMPTY;
		}
		SingleRecipeInput single = new SingleRecipeInput(stack);
		return level.getServer().getRecipeManager().getRecipeFor(RecipeType.SMELTING, single, level)
				.map(holder -> holder.value().assemble(new SingleRecipeInput(stack), registries).copyWithCount(7))
				.orElse(ItemStack.EMPTY);
	}

	@Override
	public RecipeSerializer<? extends CustomRecipe> getSerializer() {
		return PE211.PHILO_STONE_SMELTING_SERIALIZER;
	}
}
