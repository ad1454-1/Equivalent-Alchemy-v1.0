package moze_intel.projecte.gameObjs;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Central per-tick accessory abilities. Flight is granted by either the full gem armor set or an active Swiftwolf's Rending Gale; it is only removed when
 * neither source is present (and the player is not in creative/spectator).
 */
public final class AccessoryAbilities {

	private AccessoryAbilities() {
	}

	public static int darkMatterPieces(ServerPlayer player) {
		int pieces = 0;
		for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
			if (player.getItemBySlot(slot).is(moze_intel.projecte.PE211.DARK_MATTER_HELMET)
					|| player.getItemBySlot(slot).is(moze_intel.projecte.PE211.DARK_MATTER_CHESTPLATE)
					|| player.getItemBySlot(slot).is(moze_intel.projecte.PE211.DARK_MATTER_LEGGINGS)
					|| player.getItemBySlot(slot).is(moze_intel.projecte.PE211.DARK_MATTER_BOOTS)) {
				pieces++;
			}
		}
		return pieces;
	}

	public static int redMatterPieces(ServerPlayer player) {
		int pieces = 0;
		for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
			if (player.getItemBySlot(slot).is(moze_intel.projecte.PE211.RM_HELMET)
					|| player.getItemBySlot(slot).is(moze_intel.projecte.PE211.RM_CHESTPLATE)
					|| player.getItemBySlot(slot).is(moze_intel.projecte.PE211.RM_LEGGINGS)
					|| player.getItemBySlot(slot).is(moze_intel.projecte.PE211.RM_BOOTS)) {
				pieces++;
			}
		}
		return pieces;
	}

	public static boolean hasFullDarkMatter(ServerPlayer player) {
		return player.getItemBySlot(EquipmentSlot.HEAD).is(moze_intel.projecte.PE211.DARK_MATTER_HELMET)
				&& player.getItemBySlot(EquipmentSlot.CHEST).is(moze_intel.projecte.PE211.DARK_MATTER_CHESTPLATE)
				&& player.getItemBySlot(EquipmentSlot.LEGS).is(moze_intel.projecte.PE211.DARK_MATTER_LEGGINGS)
				&& player.getItemBySlot(EquipmentSlot.FEET).is(moze_intel.projecte.PE211.DARK_MATTER_BOOTS);
	}

	public static boolean hasFullRedMatter(ServerPlayer player) {
		return player.getItemBySlot(EquipmentSlot.HEAD).is(moze_intel.projecte.PE211.RM_HELMET)
				&& player.getItemBySlot(EquipmentSlot.CHEST).is(moze_intel.projecte.PE211.RM_CHESTPLATE)
				&& player.getItemBySlot(EquipmentSlot.LEGS).is(moze_intel.projecte.PE211.RM_LEGGINGS)
				&& player.getItemBySlot(EquipmentSlot.FEET).is(moze_intel.projecte.PE211.RM_BOOTS);
	}

	public static void tick(ServerPlayer player) {
		GemArmorAbilities.tick(player);
		tickAccessories(player);
		// Original InternalAbilities.shouldPlayerFly: carrying an arcana ring, or carrying a SWRG that has EMC, grants
		// creative flight. The SWRG mode is only a mirror of abilities.flying, it does not grant flight by itself.
		boolean ring = SwiftwolfRingItem.flightCapable(player) || carriesHotbarOrCurio(player, ArcanaRingItem.class);
		boolean gemFlight = GemArmorAbilities.gemFlightEnabled(player);
		if (ring || gemFlight) {
			if (!player.getAbilities().mayfly) {
				player.getAbilities().mayfly = true;
				player.onUpdateAbilities();
			}
			player.fallDistance = 0.0F;
		} else if (player.getAbilities().mayfly && !player.isCreative() && !player.isSpectator()) {
			player.getAbilities().mayfly = false;
			player.getAbilities().flying = false;
			player.onUpdateAbilities();
		}
		applyFluidWalking(player);
		if (AccessoryData.hasActive(player, ZeroRingItem.class)) {
			ZeroRingItem.freezeAround(player, player.getBoundingBox().inflate(3.0D), true);
		}
		// Original TickEvents: clearFire while on fire if any armor/hotbar/curio IFireProtector protects.
		if (player.isOnFire() && shouldResistFire(player)) {
			player.clearFire();
		}
	}

	/** Original {@code TickEvents.shouldPlayerResistFire}: armor + hotbar + offhand + curios, not the whole inventory. */
	public static boolean shouldResistFire(ServerPlayer player) {
		if (player.getItemBySlot(EquipmentSlot.CHEST).is(moze_intel.projecte.PE211.GEM_CHESTPLATE)) {
			return true;
		}
		for (ItemStack stack : AccessoryData.get(player)) {
			if (isFireProtector(stack)) {
				return true;
			}
		}
		for (int i = 0; i < net.minecraft.world.entity.player.Inventory.getSelectionSize(); i++) {
			if (isFireProtector(player.getInventory().getItem(i))) {
				return true;
			}
		}
		return isFireProtector(player.getOffhandItem());
	}

	private static boolean isFireProtector(ItemStack stack) {
		return stack.getItem() instanceof VolcaniteAmuletItem
				|| stack.getItem() instanceof IgnitionRingItem
				|| stack.getItem() instanceof ArcanaRingItem;
	}

	/** True when the player carries an instance of the given item in the accessories or the inventory. */
	private static final net.minecraft.resources.Identifier WATER_SPEED_ID =
			net.minecraft.resources.Identifier.fromNamespaceAndPath("projecte", "water_speed_boost");
	private static final net.minecraft.resources.Identifier LAVA_SPEED_ID =
			net.minecraft.resources.Identifier.fromNamespaceAndPath("projecte", "lava_speed_boost");

	private static void applyFluidWalking(ServerPlayer player) {
		boolean evertide = carriesHotbarOrCurio(player, EvertideAmuletItem.class);
		boolean volcanite = carriesHotbarOrCurio(player, VolcaniteAmuletItem.class);
		var below = player.level().getFluidState(player.getOnPos());
		boolean water = evertide && below.is(net.minecraft.tags.FluidTags.WATER);
		boolean lava = volcanite && below.is(net.minecraft.tags.FluidTags.LAVA);
		if ((water || lava) && player.getInBlockState().isAir() && !player.isShiftKeyDown()) {
			player.setDeltaMovement(player.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D));
			player.resetFallDistance();
			player.setOnGround(true);
		}
		applySpeed(player, WATER_SPEED_ID, water ? 0.15D : 0.0D);
		applySpeed(player, LAVA_SPEED_ID, lava ? 0.15D : 0.0D);
		if (evertide && player.isInWater()) {
			player.setAirSupply(player.getMaxAirSupply());
		}
	}

	private static void applySpeed(ServerPlayer player, net.minecraft.resources.Identifier id, double amount) {
		var attribute = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
		if (attribute == null) {
			return;
		}
		boolean present = attribute.getModifier(id) != null;
		if (amount == 0.0D) {
			if (present) {
				attribute.removeModifier(id);
			}
		} else if (!present) {
			attribute.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
					id, amount, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
		}
	}

	public static boolean carries(ServerPlayer player, Class<? extends Item> type) {
		for (ItemStack stack : AccessoryData.all(player)) {
			if (!stack.isEmpty() && type.isInstance(stack.getItem())) {
				return true;
			}
		}
		return false;
	}

	/** True when this exact stack is in the player's hotbar or offhand. */
	public static boolean isInActiveSlot(net.minecraft.world.entity.player.Player player, ItemStack stack) {
		if (player.getOffhandItem() == stack) {
			return true;
		}
		for (int i = 0; i < net.minecraft.world.entity.player.Inventory.getSelectionSize(); i++) {
			if (player.getInventory().getItem(i) == stack) {
				return true;
			}
		}
		return false;
	}

	/** Original player checks use hotbar/curios/offhand, not the main inventory. */
	public static boolean carriesHotbarOrCurio(ServerPlayer player, Class<? extends Item> type) {
		for (ItemStack stack : AccessoryData.get(player)) {
			if (!stack.isEmpty() && type.isInstance(stack.getItem())) {
				return true;
			}
		}
		for (int i = 0; i < net.minecraft.world.entity.player.Inventory.getSelectionSize(); i++) {
			ItemStack stack = player.getInventory().getItem(i);
			if (!stack.isEmpty() && type.isInstance(stack.getItem())) {
				return true;
			}
		}
		return type.isInstance(player.getOffhandItem().getItem());
	}

	private static void tickAccessories(ServerPlayer player) {
		for (ItemStack stack : AccessoryData.get(player)) {
			if (stack.isEmpty()) {
				continue;
			}
			Item item = stack.getItem();
			if (item instanceof AccessoryTickItem accessoryTick) {
				accessoryTick.onAccessoryTick(player, stack);
				continue;
			}
			// Curios call the item's own inventoryTick with the offhand slot. Reuse the exact same path for the
			// accessory slots instead of maintaining a second, faster/slower copy of every ring's logic.
			if (item instanceof BodyStoneItem || item instanceof SoulStoneItem
					|| item instanceof LifeStoneItem || item instanceof MindStoneItem
					|| item instanceof IgnitionRingItem || item instanceof SwiftwolfRingItem) {
				item.inventoryTick(stack, (net.minecraft.server.level.ServerLevel) player.level(), player,
						net.minecraft.world.entity.EquipmentSlot.OFFHAND);
				continue;
			}
			// Arcana is not a PEToggleItem in the original and ticks every tick through its own inventoryTick.
			if (item instanceof ArcanaRingItem) {
				if (stack.getOrDefault(PEDataComponents.ACTIVE, false)) {
					ArcanaRingItem.apply(player);
				}
				continue;
			}
			if (!stack.getOrDefault(PEDataComponents.ACTIVE, false)) {
				continue;
			}
			if (item instanceof GemOfEternalDensityItem) {
				// Original GemEternalDensity/ VoidRing tick every tick, not every 20t.
				GemOfEternalDensityItem.condenseInventory(player, stack);
				if (item instanceof VoidRingItem) {
					BlackHoleBandItem.collect(player);
				}
			} else if (item instanceof BlackHoleBandItem) {
				BlackHoleBandItem.collect(player);
			} else if (item instanceof RepairTalismanItem && player.level().getGameTime() % 20L == 0L) {
				RepairTalismanItem.repairInventory(player);
			}
		}
	}

	public static boolean hasActive(ServerPlayer player, Class<? extends Item> type) {
		if (AccessoryData.hasActive(player, type)) {
			return true;
		}
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			ItemStack stack = player.getInventory().getItem(i);
			if (!stack.isEmpty() && type.isInstance(stack.getItem()) && stack.getOrDefault(PEDataComponents.ACTIVE, false)) {
				return true;
			}
		}
		return false;
	}
}
