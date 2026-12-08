package moze_intel.projecte.gameObjs;

import moze_intel.projecte.PE211;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/**
 * Server side dispatch for the ProjectE action keys, mirroring the original {@code KeyPressPKT} key set:
 * G mode, V charge (or gem armour toggle with an empty hand), C extra function, R fire projectile, X boots toggle,
 * SHIFT+X helmet toggle, K tablet.
 */
public final class KeyActions {

	private KeyActions() {
	}

	public static void handle(ServerPlayer player, int action) {
		if (player.isSpectator()) {
			return;
		}
		switch (action) {
			case moze_intel.projecte.network.KeyActionPayload.MODE -> {

				if (!ToolControl.cycleMode(player)) {
					ToolControl.toggleActive(player);
				}
			}
			case moze_intel.projecte.network.KeyActionPayload.CHARGE -> charge(player);
			case moze_intel.projecte.network.KeyActionPayload.EXTRA_FUNCTION -> extraFunction(player);
			case moze_intel.projecte.network.KeyActionPayload.FIRE_PROJECTILE -> fireProjectile(player);
			case moze_intel.projecte.network.KeyActionPayload.BOOTS_TOGGLE -> toggleBoots(player);
			case moze_intel.projecte.network.KeyActionPayload.HELMET_TOGGLE -> toggleHelmet(player);
			case moze_intel.projecte.network.KeyActionPayload.TRANSMUTATION_TABLET -> tablet(player);
			case moze_intel.projecte.network.KeyActionPayload.GEM_FLIGHT_TOGGLE -> toggleGemFlight(player);
			default -> {
			}
		}
	}

	/** Original {@code KeyPressPKT} iterates both hands looking for the capability. */
	private static void forEachHand(ServerPlayer player, java.util.function.Predicate<ItemStack> action) {
		for (InteractionHand hand : InteractionHand.values()) {
			if (action.test(player.getItemInHand(hand))) {
				return;
			}
		}
	}
	/** Original CHARGE handling: item charge first, then the gem armour offensive toggle with an empty hand. */
	private static void charge(ServerPlayer player) {
		for (InteractionHand hand : InteractionHand.values()) {
			ItemStack stack = player.getItemInHand(hand);
			if (ToolControl.numCharges(stack) > 0) {
				//changeCharge works on the stack in that hand; temporarily treat it as the main hand
				int max = ToolControl.numCharges(stack);
				int charge = stack.getOrDefault(PEDataComponents.CHARGE, 0);
				boolean sneaking = player.isSecondaryUseActive();
				int newCharge;
				if (sneaking) {
					if (charge <= 0) {
						return;
					}
					newCharge = charge - 1;
					playSound(player, "uncharge", newCharge, max);
				} else {
					if (charge >= max) {
						return;
					}
					newCharge = charge + 1;
					playSound(player, "charge", newCharge, max);
				}
				stack.set(PEDataComponents.CHARGE, newCharge);
				if (player.getMainHandItem() == stack) {
					return;
				}
				return;
			}
		}
		if (player.getMainHandItem().isEmpty() && GemArmorAbilities.hasAnyPiece(player)) {
			boolean state = GemArmorAbilities.toggleGemArmorState(player);
			player.displayClientMessage(Component.translatable(state ? "gem.projecte.activate" : "gem.projecte.deactivate"), true);
		}
	}

	private static void playSound(ServerPlayer player, String sound, int charge, int numCharges) {
		float pitch = 0.5F + (0.5F / numCharges) * charge;
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(), PESounds.get(sound),
				net.minecraft.sounds.SoundSource.PLAYERS, 0.5F, pitch);
	}

	/** Original EXTRA_FUNCTION: gem chestplate nova (empty hand + state) or the sword/katar AOE. */
	private static void extraFunction(ServerPlayer player) {
		ItemStack held = player.getMainHandItem();
		if (held.getItem() instanceof MercurialEyeItem) {
			MercurialEyeItem.openGui(player, InteractionHand.MAIN_HAND);
			return;
		}
		if (player.getOffhandItem().getItem() instanceof MercurialEyeItem) {
			MercurialEyeItem.openGui(player, InteractionHand.OFF_HAND);
			return;
		}
		if (held.getItem() instanceof PhilosophersStoneItem) {
			PhilosophersStoneItem.openCrafting(player);
			return;
		}
		if (held.getItem() instanceof ArcanaRingItem && ArcanaRingItem.extraFunction(player, held)) {
			return;
		}
		if (held.getItem() instanceof KatarItem) {
			KatarItem.extraFunction(player);
			return;
		}
		if (held.getItem() instanceof DarkMatterSwordItem) {
			DarkMatterSwordItem.extraFunction(player);
			return;
		}
		if (held.getItem() instanceof VoidRingItem) {
			VoidRingItem.teleport(player);
			return;
		}
		if (held.isEmpty() && GemArmorAbilities.gemArmorState(player)) {
			ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
			if (chest.is(PE211.GEM_CHESTPLATE)) {
				GemArmorAbilities.explode(player);
			}
		}
	}

	/** Original FIRE_PROJECTILE: the held item's shooter, otherwise the gem helmet zap. */
	private static void fireProjectile(ServerPlayer player) {
		ItemStack held = player.getMainHandItem();
		if (!held.isEmpty() && shootProjectile(player, held)) {
			player.swing(InteractionHand.MAIN_HAND, true);
			return;
		}
		if (held.isEmpty() && GemArmorAbilities.gemArmorState(player)
				&& player.getItemBySlot(EquipmentSlot.HEAD).is(PE211.GEM_HELMET)) {
			GemArmorAbilities.zap(player);
		}
	}

	private static void shoot(ServerPlayer player, net.minecraft.world.entity.projectile.Projectile projectile) {
		projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 1.0F);
		player.level().addFreshEntity(projectile);
	}
	private static boolean shootProjectile(ServerPlayer player, ItemStack held) {
		if (held.getItem() instanceof PhilosophersStoneItem) {
			//Original PhilosophersStone#shootProjectile: the mob randomizer orb
			player.level().playSound(null, player.getX(), player.getY(), player.getZ(), PESounds.get("transmute"),
					net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 1.0F);
			shoot(player, new moze_intel.projecte.gameObjs.entity.MobRandomizer(player, player.level()));
			return true;
		}
		if (held.getItem() instanceof ArcanaRingItem) {
			return ArcanaRingItem.fireProjectile(player, held);
		}
		if (held.getItem() instanceof IgnitionRingItem) {
			shoot(player, new moze_intel.projecte.gameObjs.entity.FireProjectile(player, false, player.level()));
			return true;
		}
		if (held.getItem() instanceof EvertideAmuletItem) {
			if (!moze_intel.projecte.config.ProjectEConfig.Server.Items.opEvertide
					&& player.level().dimension() == net.minecraft.world.level.Level.NETHER) {
				return false;
			}
			shoot(player, new moze_intel.projecte.gameObjs.entity.WaterProjectile(player, player.level()));
			return true;
		}
		if (held.getItem() instanceof VolcaniteAmuletItem) {
			shoot(player, new moze_intel.projecte.gameObjs.entity.LavaProjectile(player, player.level()));
			return true;
		}
		if (held.getItem() instanceof SwiftwolfRingItem) {
			//Original SWRG#shootProjectile: a no-gravity storm projectile (1.5 speed, inaccuracy 1)
			shoot(player, new moze_intel.projecte.gameObjs.entity.SWRGProjectile(player, false, player.level()));
			return true;
		}
		if (held.getItem() instanceof ArchangelSmiteItem) {
			ArchangelSmiteItem.fireVolley(player);
			return true;
		}
		return false;
	}

	/** Original {@code GemFeet.toggleStepAssist}. */
	private static void toggleBoots(ServerPlayer player) {
		ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
		if (!boots.is(PE211.GEM_BOOTS)) {
			return;
		}
		boolean enabled = !boots.getOrDefault(PEDataComponents.STEP_ASSIST, false);
		boots.set(PEDataComponents.STEP_ASSIST, enabled);
		player.displayClientMessage(Component.translatable("gem.projecte.step_assist",
				Component.translatable(enabled ? "gem.projecte.enabled" : "gem.projecte.disabled")), true);
	}

	/** Gem boots double-jump: grant/remove creative-style flight (wiki behavior; not in 1.21.1 source). */
	private static void toggleGemFlight(ServerPlayer player) {
		if (player.isCreative() || player.isSpectator()) {
			return;
		}
		boolean enabled = GemArmorAbilities.toggleGemFlight(player);
		player.displayClientMessage(Component.literal(enabled ? "宝石靴子飞行: 开" : "宝石靴子飞行: 关"), true);
	}

	/** Original {@code GemHelmet.toggleNightVision}. */
	private static void toggleHelmet(ServerPlayer player) {
		ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
		if (!helmet.is(PE211.GEM_HELMET)) {
			return;
		}
		boolean enabled = !helmet.getOrDefault(PEDataComponents.NIGHT_VISION, false);
		helmet.set(PEDataComponents.NIGHT_VISION, enabled);
		player.displayClientMessage(Component.translatable("gem.projecte.night_vision",
				Component.translatable(enabled ? "gem.projecte.enabled" : "gem.projecte.disabled")), true);
	}

	private static void tablet(ServerPlayer player) {
		// Original KeyPressPKT checks Curios first; our accessory slots are the equivalent.
		for (ItemStack stack : AccessoryData.get(player)) {
			if (stack.getItem() instanceof TransmutationTabletItem) {
				TransmutationTabletItem.open(player);
				return;
			}
		}
		ItemStack held = player.getMainHandItem();
		if (held.getItem() instanceof TransmutationTabletItem) {
			TransmutationTabletItem.open(player, InteractionHand.MAIN_HAND);
			return;
		}
		if (player.getOffhandItem().getItem() instanceof TransmutationTabletItem) {
			TransmutationTabletItem.open(player, InteractionHand.OFF_HAND);
		}
	}
}
