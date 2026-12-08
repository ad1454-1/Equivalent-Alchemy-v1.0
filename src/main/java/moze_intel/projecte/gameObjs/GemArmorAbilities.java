package moze_intel.projecte.gameObjs;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import moze_intel.projecte.PE211;
import moze_intel.projecte.config.ProjectEConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;

/**
 * Gem armour abilities. The offensive toggle mirrors the original {@code PEAttachmentTypes.GEM_ARMOR_STATE}: a single
 * per-player flag, default {@code false}, toggled with {@code V} while the main hand is empty and any gem piece is worn.
 */
public final class GemArmorAbilities {

	/** Original {@code GEM_ARMOR_STATE} (default false, survives death). */
	private static final Map<UUID, Boolean> GEM_ARMOR_STATE = new ConcurrentHashMap<>();
	/** Gem-boots double-jump flight state; this is a separate source of mayfly from SWRG/Arcana. */
	private static final Map<UUID, Boolean> GEM_FLIGHT_STATE = new ConcurrentHashMap<>();

	private static final net.minecraft.resources.Identifier SPEED_ID =
			net.minecraft.resources.Identifier.fromNamespaceAndPath("projecte", "gem_boots_speed");
	private static final net.minecraft.resources.Identifier STEP_ID =
			net.minecraft.resources.Identifier.fromNamespaceAndPath("projecte", "gem_boots_step");

	private GemArmorAbilities() {
	}

	public static boolean hasFullSet(ServerPlayer player) {
		return player.getItemBySlot(EquipmentSlot.HEAD).is(PE211.GEM_HELMET)
				&& player.getItemBySlot(EquipmentSlot.CHEST).is(PE211.GEM_CHESTPLATE)
				&& player.getItemBySlot(EquipmentSlot.LEGS).is(PE211.GEM_LEGGINGS)
				&& player.getItemBySlot(EquipmentSlot.FEET).is(PE211.GEM_BOOTS);
	}

	/** Original {@code GemArmorBase.hasAnyPiece}. */
	public static boolean hasAnyPiece(ServerPlayer player) {
		return player.getItemBySlot(EquipmentSlot.HEAD).is(PE211.GEM_HELMET)
				|| player.getItemBySlot(EquipmentSlot.CHEST).is(PE211.GEM_CHESTPLATE)
				|| player.getItemBySlot(EquipmentSlot.LEGS).is(PE211.GEM_LEGGINGS)
				|| player.getItemBySlot(EquipmentSlot.FEET).is(PE211.GEM_BOOTS);
	}

	public static boolean gemArmorState(ServerPlayer player) {
		return GEM_ARMOR_STATE.getOrDefault(player.getUUID(), false);
	}

	/** @return the new state */
	public static boolean toggleGemArmorState(ServerPlayer player) {
		boolean state = !gemArmorState(player);
		GEM_ARMOR_STATE.put(player.getUUID(), state);
		return state;
	}

	public static boolean gemFlightEnabled(ServerPlayer player) {
		return GEM_FLIGHT_STATE.getOrDefault(player.getUUID(), false)
				&& player.getItemBySlot(EquipmentSlot.FEET).is(PE211.GEM_BOOTS);
	}

	/** Toggle gem-boots double-jump flight; returns the new state. */
	public static boolean toggleGemFlight(ServerPlayer player) {
		boolean state = !gemFlightEnabled(player);
		if (state && !player.getItemBySlot(EquipmentSlot.FEET).is(PE211.GEM_BOOTS)) {
			return false;
		}
		GEM_FLIGHT_STATE.put(player.getUUID(), state);
		player.getAbilities().mayfly = state;
		player.getAbilities().flying = state;
		player.onUpdateAbilities();
		return state;
	}

	/**
	 * Original {@code PlayerHelper.checkCooldown}: {@code -1} disables the ability, {@code 0} means no cooldown, otherwise
	 * the given item cooldown group is checked and started. The gem helmet shares the soul stone cooldown and the gem
	 * chestplate shares the body stone cooldown, exactly like the reference implementation.
	 */
	public static boolean checkCooldown(ServerPlayer player, Item item, int cooldownTicks) {
		ItemCooldowns cooldowns = player.getCooldowns();
		ItemStack stack = new ItemStack(item);
		if (cooldowns.isOnCooldown(stack)) {
			return false;
		}
		if (cooldownTicks == -1) {
			return false;
		} else if (cooldownTicks > 0) {
			Identifier group = BuiltInRegistries.ITEM.getKey(item);
			cooldowns.addCooldown(group, cooldownTicks);
		}
		return true;
	}

	public static boolean checkHealCooldown(ServerPlayer player) {
		return player.getHealth() < player.getMaxHealth()
				&& checkCooldown(player, PE211.SOUL_STONE, ProjectEConfig.Server.CooldownPlayer.heal);
	}

	public static boolean checkFeedCooldown(ServerPlayer player) {
		return player.getFoodData().needsFood()
				&& checkCooldown(player, PE211.BODY_STONE, ProjectEConfig.Server.CooldownPlayer.feed);
	}

	/** Original {@code GemChest.doExplode}: a radius 9 nova explosion with concentrated drops, no fire. */
	public static void explode(ServerPlayer player) {
		if (!ProjectEConfig.Server.Difficulty.offensiveAbilities) {
			return;
		}
		if (!player.getItemBySlot(EquipmentSlot.CHEST).is(PE211.GEM_CHESTPLATE)) {
			return;
		}
		if (!checkCooldown(player, PE211.GEM_CHESTPLATE, ProjectEConfig.Server.CooldownPlayer.gemChest)) {
			return;
		}
		NovaExplosion.create(player.level(), player, player.getX(), player.getY(), player.getZ(), 9.0F);
	}

	/** Original {@code GemHelmet.doZap}: strike the block the player looks at (up to 120 blocks) with lightning. */
	public static void zap(ServerPlayer player) {
		if (!ProjectEConfig.Server.Difficulty.offensiveAbilities) {
			return;
		}
		net.minecraft.world.phys.HitResult hit = player.pick(120.0D, 0.0F, false);
		if (hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK && player.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
			net.minecraft.core.BlockPos pos = ((net.minecraft.world.phys.BlockHitResult) hit).getBlockPos();
			net.minecraft.world.entity.Entity bolt = net.minecraft.world.entity.EntityType.LIGHTNING_BOLT.create(serverLevel,
					net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
			if (bolt != null) {
				bolt.snapTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
				if (bolt instanceof net.minecraft.world.entity.LightningBolt lightning) {
					lightning.setCause(player);
				}
				serverLevel.addFreshEntity(bolt);
			}
		}
	}

	/** Gem helmet: refresh night vision while enabled, remove it immediately when disabled. */
	public static void nightVision(ServerPlayer player) {
		ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
		if (helmet.is(PE211.GEM_HELMET)) {
			if (helmet.getOrDefault(PEDataComponents.NIGHT_VISION, false)) {
				player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
						net.minecraft.world.effect.MobEffects.NIGHT_VISION, 220, 0, true, false, false));
			} else {
				player.removeEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION);
			}
		}
	}

	/** Gem helmet makes water walkable, gem chestplate makes lava walkable (original InternalAbilities). */
	public static void walkOnFluids(net.minecraft.world.entity.player.Player player) {
		// Original InternalAbilities: water walking also refreshes the air supply, even while diving (Shift).
		if (player.getItemBySlot(EquipmentSlot.HEAD).is(PE211.GEM_HELMET) && player.isInWater()) {
			player.setAirSupply(player.getMaxAirSupply());
		}
		if (player.getAbilities().flying || player.isShiftKeyDown() || player.getDeltaMovement().y > 0.0D) {
			return;
		}
		// Prefer the block the feet are inside; only look one block down when the feet are in air above the fluid.
		// Using below() unconditionally put the surface one block too low and left the body half-submerged.
		net.minecraft.core.BlockPos fluidPos = player.blockPosition();
		net.minecraft.world.level.material.FluidState fluid = player.level().getFluidState(fluidPos);
		if (fluid.isEmpty()) {
			fluidPos = fluidPos.below();
			fluid = player.level().getFluidState(fluidPos);
		}
		ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
		ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
		boolean water = fluid.is(net.minecraft.tags.FluidTags.WATER) && helmet.is(PE211.GEM_HELMET);
		boolean lava = fluid.is(net.minecraft.tags.FluidTags.LAVA) && chest.is(PE211.GEM_CHESTPLATE);
		if (water || lava) {
			// The walkable surface is the block top, not the (slightly lower) rendered fluid height.
			double surface = fluidPos.getY() + 1.0D;
			// Too far above the surface: let gravity bring the player down first.
			if (player.getY() > surface + 0.10D) {
				return;
			}
			// Snap feet onto the surface (also lifts a submerged player unless Shift is held).
			if (Math.abs(player.getY() - surface) > 0.01D) {
				player.setPos(player.getX(), surface, player.getZ());
			}
			player.setDeltaMovement(player.getDeltaMovement().x, 0.0D, player.getDeltaMovement().z);
			player.setOnGround(true);
			player.fallDistance = 0.0F;
		}
	}

	/** Gem boots: +100% movement speed always, step assist while toggled on. */
	public static void bootsAbilities(ServerPlayer player) {
		ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
		if (!boots.is(PE211.GEM_BOOTS)) {
			var oldSpeed = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
			if (oldSpeed != null && oldSpeed.getModifier(SPEED_ID) != null) {
				oldSpeed.removeModifier(SPEED_ID);
			}
			var oldStep = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT);
			if (oldStep != null && oldStep.getModifier(STEP_ID) != null) {
				oldStep.removeModifier(STEP_ID);
			}
			return;
		}
		// Original GemFeet server tick resets fall distance; fall damage still goes through the 15-damage armor cap.
		player.resetFallDistance();
		var speed = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
		if (speed != null && speed.getModifier(SPEED_ID) == null) {
			speed.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
					SPEED_ID, 1.0D, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
		}
		var step = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT);
		boolean enabled = boots.getOrDefault(PEDataComponents.STEP_ASSIST, false);
		if (step != null) {
			boolean present = step.getModifier(STEP_ID) != null;
			if (enabled && !present) {
				step.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
						STEP_ID, 0.4D, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
			} else if (!enabled && present) {
				step.removeModifier(STEP_ID);
			}
		}
	}

	/** Gem leggings: sneaking in the air drops the player quickly. */
	public static void fastFall(net.minecraft.world.entity.player.Player player) {
		// Original jumpedRecently(5t): don't slam immediately after jumping. While ascending there is no reason to
		// accelerate downward either, so treat positive vertical motion as the jump guard.
		if (player.isSecondaryUseActive() && !player.onGround() && !player.getAbilities().flying
				&& player.getDeltaMovement().y <= 0.0D
				&& player.getDeltaMovement().y > -8.0D && player.getItemBySlot(EquipmentSlot.LEGS).is(PE211.GEM_LEGGINGS)) {
			player.addDeltaMovement(new net.minecraft.world.phys.Vec3(0.0D, -0.32D, 0.0D));
		}
	}

	public static void tick(ServerPlayer player) {
		bootsAbilities(player);
		nightVision(player);
		walkOnFluids(player);
		fastFall(player);
		if (player.getItemBySlot(EquipmentSlot.HEAD).is(PE211.GEM_HELMET) && checkHealCooldown(player)) {
			player.heal(2.0F);
		}
		if (player.getItemBySlot(EquipmentSlot.CHEST).is(PE211.GEM_CHESTPLATE) && checkFeedCooldown(player)) {
			player.getFoodData().eat(2, 10.0F);
			player.gameEvent(net.minecraft.world.level.gameevent.GameEvent.EAT);
		}
		//Gem leggings: sneaking repels nearby mobs/projectiles, and a fast fall slams nearby living entities (original GemLegs).
		if (player.getItemBySlot(EquipmentSlot.LEGS).is(PE211.GEM_LEGGINGS) && player.isSecondaryUseActive()) {
			net.minecraft.tags.TagKey<net.minecraft.world.entity.EntityType<?>> blacklist =
					net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,
							net.minecraft.resources.Identifier.fromNamespaceAndPath("projecte", "blacklist/swrg"));
			for (net.minecraft.world.entity.Entity entity : player.level().getEntitiesOfClass(
					net.minecraft.world.entity.Entity.class, player.getBoundingBox().inflate(3.5D),
					e -> !e.isSpectator() && !e.getType().is(blacklist)
							&& (e instanceof net.minecraft.world.entity.projectile.Projectile ? !e.onGround()
									: e instanceof net.minecraft.world.entity.Mob))) {
				if (entity instanceof net.minecraft.world.entity.projectile.Projectile projectile) {
					net.minecraft.world.entity.Entity owner = projectile.getOwner();
					if (owner != null && owner.getUUID().equals(player.getUUID())) {
						continue;
					}
				}
				if (entity.isAlive()) {
					double repelDistance = player.position().distanceTo(entity.position()) + 0.1D;
					entity.push(entity.position().subtract(player.position()).scale(1.0D / (1.5D * repelDistance)));
					entity.hurtMarked = true;
				}
			}
			double fallSpeed = player.getDeltaMovement().y;
			if (fallSpeed < -0.08D) {
				float slam = (float) -fallSpeed * 6.0F;
				for (LivingEntity target : player.level().getEntitiesOfClass(
						LivingEntity.class, player.getBoundingBox().move(player.getDeltaMovement()).inflate(2.0D),
						entity -> entity != player && entity.isAlive() && entity.isPickable())) {
					target.hurtServer((net.minecraft.server.level.ServerLevel) player.level(),
							player.damageSources().playerAttack(player), slam);
				}
			}
		}
	}
}
