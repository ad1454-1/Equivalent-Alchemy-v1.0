package moze_intel.projecte.gameObjs;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Mode / charge cycling shared by the keybinds. Mirrors the original {@code IItemMode}/{@code IItemCharge}:
 * <ul>
 *     <li>{@code G} cycles the mode, printing the original "Set target to: ..." chat line.</li>
 *     <li>{@code V} adds one charge, {@code Shift+V} removes one, playing the charge/uncharge sound at a pitch that
 *     scales with the charge level (no chat message).</li>
 * </ul>
 */
public final class ToolControl {

	private ToolControl() {
	}

	public static boolean handle(ServerPlayer player, int action) {
		return action == moze_intel.projecte.network.ToolControlPayload.ACTION_MODE
				? cycleMode(player) : cycleCharge(player);
	}

	/** Original {@code IItemMode#changeMode}: no EMC cost, no cooldown, only the component write and the chat line. */
	public static boolean cycleMode(ServerPlayer player) {
		ItemStack stack = player.getMainHandItem();
		if (stack.getItem() instanceof SwiftwolfRingItem) {
			int oldMode = SwiftwolfRingItem.mode(stack);
			int mode = SwiftwolfRingItem.nextMode(oldMode);
			stack.set(PEDataComponents.MODE, mode);
			player.displayClientMessage(Component.translatable("misc.projecte.mode_switch", modeName(stack, mode)), true);
			if (mode == SwiftwolfRingItem.MODE_OFF || oldMode == SwiftwolfRingItem.MODE_SHIELDED_FLIGHT) {
				player.level().playSound(null, player.getX(), player.getY(), player.getZ(), PESounds.get("uncharge"),
						net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 1.0F);
			} else {
				player.level().playSound(null, player.getX(), player.getY(), player.getZ(), PESounds.get("heal"),
						net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 1.0F);
			}
			return true;
		}
		int cap = modeCap(stack);
		if (cap <= 1) {
			return false;
		}
		int mode = (stack.getOrDefault(PEDataComponents.MODE, 0) + 1) % cap;
		stack.set(PEDataComponents.MODE, mode);
		player.displayClientMessage(Component.translatable("misc.projecte.mode_switch", modeName(stack, mode)), true);
		return true;
	}

	/**
	 * Original {@code PEToggleItem#changeMode}: G toggles the ACTIVE flag of every toggle item. This also covers the
	 * ARCANA ring, which is not a {@code PEToggleItem} in the original and cycles its mode instead.
	 */
	public static boolean toggleActive(ServerPlayer player) {
		ItemStack stack = player.getMainHandItem();
		if (stack.getItem() instanceof WatchOfFlowingTimeItem) {
			boolean active = !stack.getOrDefault(PEDataComponents.ACTIVE, false);
			player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
					PESounds.get(active ? "heal" : "uncharge"), SoundSource.PLAYERS, 1.0F, 1.0F);
			if (active) {
				stack.set(PEDataComponents.ACTIVE, true);
			} else {
				stack.remove(PEDataComponents.ACTIVE);
			}
			return true;
		}
		if (stack.getItem() instanceof IgnitionRingItem) {
			return IgnitionRingItem.toggle(player, stack);
		}
		if (stack.getItem() instanceof HarvestGoddessBandItem) {
			return HarvestGoddessBandItem.toggle(player, stack);
		}
		if (stack.getItem() instanceof BodyStoneItem || stack.getItem() instanceof SoulStoneItem
				|| stack.getItem() instanceof ZeroRingItem) {
			boolean active = !stack.getOrDefault(PEDataComponents.ACTIVE, false);
			stack.set(PEDataComponents.ACTIVE, active);
			player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
					PESounds.get(active ? "heal" : "uncharge"), net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 1.0F);
			return true;
		}
		if (!(stack.getItem() instanceof ToggleAccessoryItem) || stack.getItem() instanceof ArcanaRingItem) {
			return false;
		}
		boolean active = !stack.getOrDefault(PEDataComponents.ACTIVE, false);
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
				PESounds.get(active ? "heal" : "uncharge"), SoundSource.PLAYERS, 1.0F, 1.0F);
		stack.set(PEDataComponents.ACTIVE, active);
		return true;
	}

	/** Original {@code IItemCharge#changeCharge}: increment on V, decrement on sneak+V, bounded to 0..numCharges. */
	public static boolean cycleCharge(ServerPlayer player) {
		ItemStack stack = player.getMainHandItem();
		int max = numCharges(stack);
		if (max <= 0) {
			return false;
		}
		int charge = stack.getOrDefault(PEDataComponents.CHARGE, 0);
		int newCharge;
		if (player.isSecondaryUseActive()) {
			if (charge <= 0) {
				return false;
			}
			newCharge = charge - 1;
			playChargeSound(player, charge, max, "uncharge");
		} else {
			if (charge >= max) {
				return false;
			}
			newCharge = charge + 1;
			playChargeSound(player, charge, max, "charge");
		}
		stack.set(PEDataComponents.CHARGE, newCharge);
		return true;
	}

	private static void playChargeSound(ServerPlayer player, int charge, int numCharges, String sound) {
		float pitch = 0.5F + (0.5F / numCharges) * charge;
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(), PESounds.get(sound),
				SoundSource.PLAYERS, 1.0F, pitch);
	}

	/** Current-mode display name for tooltips. */
	public static Component modeDisplayName(ItemStack stack, int mode) {
		return modeName(stack, mode);
	}
	private static Component modeName(ItemStack stack, int mode) {
		Item item = stack.getItem();
		if (item instanceof MorningStarItem || item instanceof DarkMatterPickaxeItem) {
			return Component.translatable("mode.projecte.pick." + (mode + 1));
		}
		if (item instanceof KatarItem || item instanceof RedMatterSwordItem) {
			return Component.translatable("mode.projecte.katar." + (mode + 1));
		}
		if (item instanceof ArcanaRingItem) {
			return Component.translatable("mode.projecte.arcana." + (mode + 1));
		}
		if (item instanceof PhilosophersStoneItem) {
			return Component.translatable("mode.projecte.philosopher." + (mode + 1));
		}
		if (item instanceof MercurialEyeItem) {
			return Component.translatable("mode.projecte.mercurial_eye." + (mode + 1));
		}
		if (item instanceof DiviningRodItem) {
			return Component.translatable(switch (mode) {
				case 0 -> "divining_rod.projecte.range.3";
				case 1 -> "divining_rod.projecte.range.16";
				default -> "divining_rod.projecte.range.64";
			});
		}
		if (item instanceof SwiftwolfRingItem) {
			return Component.literal(switch (mode) {
				case 0 -> "SWRG: off";
				case 1 -> "SWRG: flight";
				case 2 -> "SWRG: shield";
				default -> "SWRG: shield + flight";
			});
		}
		if (item instanceof GemOfEternalDensityItem) {
			return Component.literal(switch (mode) {
				case 0 -> "Gem: iron";
				case 1 -> "Gem: gold";
				case 2 -> "Gem: diamond";
				case 3 -> "Gem: dark matter";
				default -> "Gem: red matter";
			});
		}
		return Component.literal(Integer.toString(mode + 1));
	}

	/** Number of distinct modes an item can be in, 0 when it has none. */
	public static int modeCap(ItemStack stack) {
		Item item = stack.getItem();
		if (item instanceof MorningStarItem || item instanceof DarkMatterPickaxeItem) {
			return 4;
		}
		if (item instanceof KatarItem || item instanceof RedMatterSwordItem) {
			return 2;
		}
		if (item instanceof ArcanaRingItem) {
			return 4;
		}
		if (item instanceof PhilosophersStoneItem) {
			return 3;
		}
		if (item instanceof MercurialEyeItem) {
			return 6;
		}
		if (item instanceof DiviningRodItem rod) {
			return rod.modeCap();
		}
		if (item instanceof SwiftwolfRingItem) {
			return 4;
		}
		if (item instanceof GemOfEternalDensityItem) {
			return 5;
		}
		return 0;
	}
	/** Maximum charge level (0..numCharges inclusive), 0 when the item has no charge. */
	public static int numCharges(ItemStack stack) {
		Item item = stack.getItem();
		//Katar and Morning Star extend the sword/pickaxe classes, so they must be checked first.
		if (item instanceof MorningStarItem) {
			return 4;
		}
		if (item instanceof KatarItem) {
			return 4;
		}
		if (item instanceof DarkMatterPickaxeItem pickaxe) {
			return pickaxe.numCharges();
		}
		if (item instanceof DarkMatterSwordItem sword) {
			return sword.numCharges();
		}
		if (item instanceof HammerItem hammer) {
			return hammer.numCharges();
		}
		if (item instanceof AreaToolItem areaTool) {
			return areaTool.numCharges();
		}
		if (item instanceof AreaShearsItem shears) {
			return shears.numCharges();
		}
		if (item instanceof DestructionCatalystItem catalyst) {
			return catalyst.numCharges();
		}
		if (item instanceof PhilosophersStoneItem || item instanceof ZeroRingItem || item instanceof MercurialEyeItem) {
			return 4;
		}
		if (item instanceof WatchOfFlowingTimeItem) {
			return 2;
		}
		if (item instanceof HyperkineticLensItem) {
			return 3;
		}
		return 0;
	}
}

