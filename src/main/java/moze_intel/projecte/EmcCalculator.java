package moze_intel.projecte;

import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.util.context.ContextMap;

/**
 * Computes missing EMC values from the recipes that are actually loaded in the running 1.21.11 server.
 * <p>
 * Existing values (the bundled table plus custom item values) are treated as anchors; only items without a value are derived. Both crafting and cooking
 * (smelting/blasting/smoking) recipes are folded in. The solver repeatedly computes {@code ceil(sum(input values) / output count)} for every recipe until no new
 * value is added, which also keeps a recipe from ever producing more EMC than its ingredients (the original exploit/cycle guard).
 */
public final class EmcCalculator {

	private static ContextMap emptyContext;

	private EmcCalculator() {
	}

	public static int compute(MinecraftServer server) {
		RecipeManager recipeManager = server.getRecipeManager();
		Map<Item, Long> values = EmcValues.snapshotValues();
		Set<Item> anchors = new HashSet<>(values.keySet());
		int passes = 0;
		boolean changed;
		do {
			changed = false;
			passes++;
			for (RecipeHolder<?> holder : recipeManager.getRecipes()) {
				Recipe<?> recipe = holder.value();
				Candidate candidate = recipe instanceof AbstractCookingRecipe
						? cookingCandidate((AbstractCookingRecipe) recipe, values)
						: candidate(recipe, values);
				if (candidate == null || anchors.contains(candidate.item())) {
					continue;
				}
				Long current = values.get(candidate.item());
				if (current == null || candidate.value() < current) {
					values.put(candidate.item(), candidate.value());
					changed = true;
				}
			}
		} while (changed && passes < 12);
		EmcValues.applyComputed(values, anchors);
		PE211.LOGGER.info("EMC: refined {} values from {} recipes in {} pass(es)", EmcValues.computedCount(), recipeManager.getRecipes().size(), passes);
		return EmcValues.computedCount();
	}

	private static Candidate candidate(Recipe<?> recipe, Map<Item, Long> values) {
		try {
			if (recipe.isSpecial()) {
				return null;
			}
			PlacementInfo placement = recipe.placementInfo();
			List<Ingredient> ingredients = placement.ingredients();
			if (ingredients.isEmpty()) {
				return null;
			}
			List<RecipeDisplay> displays = recipe.display();
			if (displays.isEmpty()) {
				return null;
			}
			ItemStack result = displays.get(0).result().resolveForFirstStack(context());
			if (result.isEmpty() || result.getItem() == Items.AIR) {
				return null;
			}
			long cost = 0L;
			for (Ingredient ingredient : ingredients) {
				long min = Long.MAX_VALUE;
				var iterator = ingredient.items().iterator();
				while (iterator.hasNext()) {
					Holder<Item> holder = iterator.next();
					Long value = values.get(holder.value());
					if (value != null && value < min) {
						min = value;
					}
				}
				if (min == Long.MAX_VALUE) {
					return null;
				}
				cost += min;
			}
			int count = result.getCount();
			if (count <= 0) {
				return null;
			}
			return new Candidate(result.getItem(), Math.max(1L, cost / count));
		} catch (Throwable ignored) {
			return null;
		}
	}

	private static Candidate cookingCandidate(AbstractCookingRecipe recipe, Map<Item, Long> values) {
		try {
			Ingredient input = recipe.input();
			long min = Long.MAX_VALUE;
			var iterator = input.items().iterator();
			while (iterator.hasNext()) {
				Holder<Item> holder = iterator.next();
				Long value = values.get(holder.value());
				if (value != null && value < min) {
					min = value;
				}
			}
			if (min == Long.MAX_VALUE) {
				return null;
			}
			List<RecipeDisplay> displays = recipe.display();
			if (displays.isEmpty()) {
				return null;
			}
			ItemStack result = displays.get(0).result().resolveForFirstStack(context());
			if (result.isEmpty() || result.getItem() == Items.AIR) {
				return null;
			}
			int count = result.getCount();
			if (count <= 0) {
				return null;
			}
			return new Candidate(result.getItem(), Math.max(1L, min / count));
		} catch (Throwable ignored) {
			return null;
		}
	}

	private record Candidate(Item item, long value) {
	}

	private static synchronized ContextMap context() {
		if (emptyContext == null) {
			try {
				Constructor<ContextMap> constructor = ContextMap.class.getDeclaredConstructor(Map.class);
				constructor.setAccessible(true);
				emptyContext = constructor.newInstance(new HashMap<>());
			} catch (ReflectiveOperationException e) {
				throw new RuntimeException("Failed to create an empty ContextMap", e);
			}
		}
		return emptyContext;
	}
}
