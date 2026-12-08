package moze_intel.projecte.gameObjs;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Swiftwolf's Rending Gale, following the original {@code SWRG}: four modes OFF / FLIGHT / SHIELD / SHIELDED_FLIGHT,
 * right click cycles the shield part, and the flight part follows whether the player is actually flying.
 */
public class SwiftwolfRingItem extends Item implements AccessoryTickItem {

	public static final int MODE_OFF = 0;
	public static final int MODE_FLIGHT = 1;
	public static final int MODE_SHIELD = 2;
	public static final int MODE_SHIELDED_FLIGHT = 3;
	/** EMC required before the ring keeps working (original hasEmc(stack, 64, true)). */
	public static final long MIN_EMC = 64L;
	/** 0.32 EMC per tick is approximated by 1 EMC every 3 ticks. */
	public static final int TICKS_PER_EMC = 3;

	public SwiftwolfRingItem(Properties properties) {
		super(properties);
	}

	public static int mode(ItemStack stack) {
		return stack.getOrDefault(PEDataComponents.MODE, MODE_OFF);
	}

	public static boolean hasFlight(ItemStack stack) {
		int mode = mode(stack);
		return mode == MODE_FLIGHT || mode == MODE_SHIELDED_FLIGHT;
	}

	public static boolean hasShield(ItemStack stack) {
		int mode = mode(stack);
		return mode == MODE_SHIELD || mode == MODE_SHIELDED_FLIGHT;
	}

	/** Original {@code SWRGMode.next}: toggles the shield half without touching the flight half. */
	public static int nextMode(int mode) {
		return switch (mode) {
			case MODE_OFF -> MODE_SHIELD;
			case MODE_SHIELD -> MODE_OFF;
			case MODE_FLIGHT -> MODE_SHIELDED_FLIGHT;
			case MODE_SHIELDED_FLIGHT -> MODE_FLIGHT;
			default -> MODE_OFF;
		};
	}

	/** Original {@code SWRGMode.toggleFlight}: flips only the flight bit. */
	public static int toggleFlight(int mode) {
		return switch (mode) {
			case MODE_OFF -> MODE_FLIGHT;
			case MODE_FLIGHT -> MODE_OFF;
			case MODE_SHIELD -> MODE_SHIELDED_FLIGHT;
			case MODE_SHIELDED_FLIGHT -> MODE_SHIELD;
			default -> MODE_OFF;
		};
	}

	/** Original {@code InternalAbilities.shouldPlayerFly}: carrying the ring with EMC is enough (sub-unit counts). */
	public static boolean flightCapable(ServerPlayer player) {
		for (ItemStack stack : carried(player)) {
			//hasEmc(64, true): any stored EMC passes, otherwise the player pool must cover 64
			if (ItemEmc.get(stack) > 0L || EmcFuel.canPay(player, stack, MIN_EMC)) {
				return true;
			}
		}
		return false;
	}

	/** True when any carried SWRG has its shield bit set. */
	public static boolean hasShieldCarried(ServerPlayer player) {
		for (ItemStack stack : carried(player)) {
			if (hasShield(stack)) {
				return true;
			}
		}
		return false;
	}


	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
			ItemStack stack = player.getItemInHand(hand);
			int oldMode = mode(stack);
			int mode = nextMode(oldMode);
			stack.set(PEDataComponents.MODE, mode);
			//Original changeMode sound feedback: at least one half deactivated / activated
			if (mode == MODE_OFF || oldMode == MODE_SHIELDED_FLIGHT) {
				player.level().playSound(null, player.getX(), player.getY(), player.getZ(), PESounds.get("uncharge"),
						net.minecraft.sounds.SoundSource.PLAYERS, 0.8F, 1.0F);
			} else if (oldMode == MODE_OFF || mode == MODE_SHIELDED_FLIGHT) {
				player.level().playSound(null, player.getX(), player.getY(), player.getZ(), PESounds.get("heal"),
						net.minecraft.sounds.SoundSource.PLAYERS, 0.8F, 1.0F);
			}
			player.displayClientMessage(Component.literal("迅羽戒指: " + switch (mode) {
				case MODE_FLIGHT -> "飞行";
				case MODE_SHIELD -> "护盾";
				case MODE_SHIELDED_FLIGHT -> "护盾 + 飞行";
				default -> "关闭";
			}), true);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public void inventoryTick(ItemStack stack, net.minecraft.server.level.ServerLevel level, Entity entity, EquipmentSlot slot) {
		super.inventoryTick(stack, level, entity, slot);
		if (!(entity instanceof ServerPlayer player) || !AccessoryAbilities.isInActiveSlot(player, stack)) {
			return;
		}
		tickCarried(player, stack);
	}

	@Override
	public void onAccessoryTick(ServerPlayer player, ItemStack stack) {
		tickCarried(player, stack);
	}

	private static void tickCarried(ServerPlayer player, ItemStack stack) {
		if (hasShield(stack)) {
			repel(player);
		}
		if (mode(stack) == MODE_OFF) {
			return;
		}
		if (!EmcFuel.canPaySubUnit(player, stack, MIN_EMC)) {
			stack.set(PEDataComponents.MODE, MODE_OFF);
			return;
		}
		//Original SWRG flight bit mirrors abilities.flying instead of granting flight itself
		int mode = mode(stack);
		if (player.getAbilities().flying && !hasFlight(stack)) {
			stack.set(PEDataComponents.MODE, toggleFlight(mode));
		} else if (!player.getAbilities().flying && hasFlight(stack)) {
			stack.set(PEDataComponents.MODE, toggleFlight(mode));
		}
		// original charges 0.32 per tick for the shield and another 0.32 while flying
		double cost = hasShield(stack) ? 0.32D : 0.0D;
		if (hasFlight(stack) && player.getAbilities().flying) {
			cost += 0.32D;
		}
		EmcFuel.consumeFractional(player, stack, cost);
	}

	/** Original pedestal behaviour: lightning on every untamed mob inside the bounds. */
	public static int pedestalEffect(net.minecraft.server.level.ServerLevel level, net.minecraft.world.phys.AABB bounds) {
		int strikes = 0;
		for (net.minecraft.world.entity.Mob mob : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, bounds,
				mob -> !mob.isSpectator()
						&& (!(mob instanceof net.minecraft.world.entity.TamableAnimal tame) || !tame.isTame()))) {
			net.minecraft.world.entity.LightningBolt bolt = net.minecraft.world.entity.EntityType.LIGHTNING_BOLT
					.create(level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
			if (bolt != null) {
				bolt.setPos(mob.getX(), mob.getY(), mob.getZ());
				level.addFreshEntity(bolt);
				strikes++;
			}
		}
		return strikes;
	}

	/** Original pedestal behaviour: lightning on every untamed mob inside the bounds. */
	public static int repel(ServerPlayer player) {
		net.minecraft.world.phys.AABB bounds = player.getBoundingBox().inflate(5.0D);
		net.minecraft.world.phys.Vec3 playerVec = player.position();
		int repelled = 0;
		for (Entity entity : player.level().getEntities(player, bounds, candidate -> isValidRepelTarget(player, candidate))) {
			double distance = playerVec.distanceTo(entity.position()) + 0.1D;
			entity.push(entity.position().subtract(playerVec).scale(1.0D / (1.5D * distance)));
			repelled++;
		}
		return repelled;
	}

	private static boolean isValidRepelTarget(ServerPlayer player, Entity entity) {
		if (entity.isSpectator() || entity.getType().is(BLACKLIST_SWRG)) {
			return false;
		}
		if (entity instanceof net.minecraft.world.entity.projectile.Projectile projectile) {
			if (projectile.onGround()) {
				return false;
			}
			Entity owner = projectile.getOwner();
			if (owner != null && owner.getUUID().equals(player.getUUID())) {
				return false;
			}
			//The client does not know the owner of e.g. ender pearls; keep those unrepelled so they render properly
			return !(player.level().isClientSide() && owner == null);
		}
		return entity instanceof net.minecraft.world.entity.Mob;
	}

	/** Original {@code projecte:blacklist/swrg}. */
	private static final net.minecraft.tags.TagKey<net.minecraft.world.entity.EntityType<?>> BLACKLIST_SWRG =
			net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,
					net.minecraft.resources.Identifier.fromNamespaceAndPath("projecte", "blacklist/swrg"));

	/** Any mode other than OFF. */
	public static boolean hasActive(ServerPlayer player) {
		for (ItemStack stack : carried(player)) {
			if (mode(stack) != MODE_OFF) {
				return true;
			}
		}
		return false;
	}

	/** Only the modes that actually grant flight (OFF and SHIELD do not). */
	public static boolean hasFlightActive(ServerPlayer player) {
		for (ItemStack stack : carried(player)) {
			if (hasFlight(stack)) {
				return true;
			}
		}
		return false;
	}

	private static java.util.List<ItemStack> carried(ServerPlayer player) {
		java.util.List<ItemStack> stacks = new java.util.ArrayList<>();
		for (ItemStack stack : AccessoryData.get(player)) {
			if (stack.getItem() instanceof SwiftwolfRingItem) {
				stacks.add(stack);
			}
		}
		// Original InternalAbilities.shouldPlayerFly only checks the hotbar and curios/offhand, not the main inventory.
		for (int i = 0; i < net.minecraft.world.entity.player.Inventory.getSelectionSize(); i++) {
			ItemStack stack = player.getInventory().getItem(i);
			if (stack.getItem() instanceof SwiftwolfRingItem) {
				stacks.add(stack);
			}
		}
		if (player.getOffhandItem().getItem() instanceof SwiftwolfRingItem) {
			stacks.add(player.getOffhandItem());
		}
		return stacks;
	}
}
