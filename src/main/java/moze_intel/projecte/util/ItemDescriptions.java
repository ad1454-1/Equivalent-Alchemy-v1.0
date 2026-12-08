package moze_intel.projecte.util;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * Hover text for ProjectE items, following the original approach: every line is a translation key resolved through the
 * language files ({@code assets/projecte/lang/*.json}), so translators only touch JSON and the strings match the实际 behavior.
 */
public final class ItemDescriptions {

	private ItemDescriptions() {
	}

	/** Translation keys for the item, as [effect key, hint keys...]; empty when the item has nothing special. */
	private static String[] keys(String path) {
		if (path.endsWith("_alchemical_bag")) {
			return new String[] {"projecte.tooltip.bag"};
		}
		return switch (path) {
			case "dm_pick", "rm_pick" -> new String[] {"projecte.tooltip.pickaxe.effect",
					"projecte.tooltip.pickaxe.hint", "projecte.tooltip.pickaxe.note"};
			case "dm_hammer", "rm_hammer" -> new String[] {"projecte.tooltip.hammer.effect",
					"projecte.tooltip.hammer.hint"};
			case "dm_morning_star", "rm_morning_star" -> new String[] {"projecte.tooltip.morning_star.effect",
					"projecte.tooltip.mode_charge"};
			case "rm_katar" -> new String[] {"projecte.tooltip.katar.effect", "projecte.tooltip.katar.hint"};
			case "dm_axe", "rm_axe" -> new String[] {"projecte.tooltip.axe.effect", "projecte.tooltip.axe.hint"};
			case "dm_shovel", "rm_shovel" -> new String[] {"projecte.tooltip.shovel.effect",
					"projecte.tooltip.axe.hint"};
			case "dm_hoe", "rm_hoe" -> new String[] {"projecte.tooltip.hoe.effect", "projecte.tooltip.axe.hint"};
			case "dm_shears", "rm_shears" -> new String[] {"projecte.tooltip.shears.effect",
					"projecte.tooltip.shears.hint"};
			case "dm_sword", "rm_sword" -> new String[] {"projecte.tooltip.sword.effect"};
			case "gem_of_eternal_density" -> new String[] {"projecte.tooltip.gem.effect", "projecte.tooltip.gem.hint"};
			case "void_ring" -> new String[] {"projecte.tooltip.void_ring.effect", "projecte.tooltip.void_ring.hint"};
			case "ignition_ring" -> new String[] {"projecte.tooltip.ignition.effect", "projecte.tooltip.ignition.hint"};
			case "zero_ring" -> new String[] {"projecte.tooltip.zero.effect", "projecte.tooltip.zero.hint"};
			case "swiftwolf_rending_gale" -> new String[] {"projecte.tooltip.swrg.effect", "projecte.tooltip.swrg.hint"};
			case "black_hole_band" -> new String[] {"projecte.tooltip.black_hole.effect",
					"projecte.tooltip.toggle"};
			case "harvest_goddess_band" -> new String[] {"projecte.tooltip.harvest.effect",
					"projecte.tooltip.toggle_g"};
			case "watch_of_flowing_time" -> new String[] {"projecte.tooltip.watch.effect", "projecte.tooltip.watch.hint"};
			case "repair_talisman" -> new String[] {"projecte.tooltip.repair.effect", "projecte.tooltip.repair.hint"};
			case "mind_stone" -> new String[] {"projecte.tooltip.mind.effect", "projecte.tooltip.mind.hint"};
			case "life_stone" -> new String[] {"projecte.tooltip.life.effect", "projecte.tooltip.toggle_g"};
			case "body_stone" -> new String[] {"projecte.tooltip.body.effect", "projecte.tooltip.toggle_g"};
			case "soul_stone" -> new String[] {"projecte.tooltip.soul.effect", "projecte.tooltip.toggle_g"};
			case "arcana_ring" -> new String[] {"projecte.tooltip.arcana.effect", "projecte.tooltip.arcana.hint"};
			case "evertide_amulet" -> new String[] {"projecte.tooltip.evertide.effect", "projecte.tooltip.passive"};
			case "volcanite_amulet" -> new String[] {"projecte.tooltip.volcanite.effect", "projecte.tooltip.passive"};
			case "philosophers_stone" -> new String[] {"projecte.tooltip.philosophers_stone.effect",
					"projecte.tooltip.philosophers_stone.hint"};
			case "transmutation_tablet" -> new String[] {"projecte.tooltip.tablet"};
			default -> new String[0];
		};
	}

	/** Localized description lines for a stack, empty when the item has no special behavior. */
	public static List<Component> describe(ItemStack stack) {
		List<Component> lines = new ArrayList<>();
		if (stack.isEmpty()) {
			return lines;
		}
		Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
		if (id == null || !"projecte".equals(id.getNamespace())) {
			return lines;
		}
		if (stack.getItem() instanceof moze_intel.projecte.gameObjs.KleinStarItem klein) {
			long stored = moze_intel.projecte.gameObjs.KleinStarItem.stored(stack);
			long capacity = moze_intel.projecte.gameObjs.KleinStarItem.capacity(stack);
			lines.add(Component.literal("充能: " + EmcFormat.format(stored) + " / " + EmcFormat.format(capacity)
					+ " (" + EmcFormat.percent(stored, capacity) + "%)").withStyle(ChatFormatting.GRAY));
			return lines;
		}
		String[] keys = keys(id.getPath());
		for (int i = 0; i < keys.length; i++) {
			lines.add(Component.translatable(keys[i]).withStyle(i == 0 ? ChatFormatting.GRAY : ChatFormatting.DARK_GRAY));
		}
		return lines;
	}

	/** Appends the description to a tooltip list. */
	public static void appendHoverText(ItemStack stack, List<Component> lines) {
		lines.addAll(describe(stack));
	}

	/** All translation keys this class can emit, used by the self test to verify the language files cover them. */
	public static List<String> allKeys() {
		List<String> keys = new ArrayList<>();
		for (String path : new String[] {"dm_pick", "rm_pick", "dm_hammer", "rm_hammer", "dm_morning_star",
				"rm_morning_star", "rm_katar", "dm_axe", "rm_axe", "dm_shovel", "rm_shovel", "dm_hoe", "rm_hoe",
				"dm_shears", "rm_shears", "dm_sword", "rm_sword", "gem_of_eternal_density", "void_ring",
				"ignition_ring", "zero_ring", "swiftwolf_rending_gale", "black_hole_band", "harvest_goddess_band",
				"watch_of_flowing_time", "repair_talisman", "mind_stone", "life_stone", "body_stone",
				"soul_stone", "arcana_ring", "evertide_amulet", "volcanite_amulet", "philosophers_stone"}) {
			for (String key : keys(path)) {
				if (!keys.contains(key)) {
					keys.add(key);
				}
			}
		}
		return keys;
	}
}
