package moze_intel.projecte.gameObjs.entity;

import moze_intel.projecte.EmcValues;
import moze_intel.projecte.gameObjs.AccessoryData;
import moze_intel.projecte.gameObjs.EmcFuel;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/**
 * Original {@code NoGravityThrowableProjectile}: no gravity, ignored by explosions, 20 second lifetime, and every hit
 * broadcasts {@link EntityEvent#DEATH} before being discarded (subclasses use that event for particles/sounds).
 */
public abstract class NoGravityThrowableProjectile extends ThrowableProjectile implements ItemSupplier {

	protected NoGravityThrowableProjectile(EntityType<? extends ThrowableProjectile> type, Level level) {
		super(type, level);
		setNoGravity(true);
	}

	protected NoGravityThrowableProjectile(EntityType<? extends ThrowableProjectile> type, LivingEntity shooter, Level level) {
		this(type, level);
		setPos(shooter.getX(), shooter.getEyeY() - 0.1D, shooter.getZ());
		setOwner(shooter);
	}

	/** Icon used by the item renderer (original used a dedicated sprite renderer). */
	protected abstract Item icon();

	@Override
	public ItemStack getItem() {
		return new ItemStack(icon());
	}


	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
	}

	@Override
	public boolean ignoreExplosion(Explosion explosion) {
		return true;
	}

	@Override
	public void tick() {
		super.tick();
		if (!level().isClientSide() && (tickCount > 400 || !level().isLoaded(blockPosition()))) {
			discard();
		}
	}

	@Override
	protected void onHit(HitResult result) {
		super.onHit(result);
		if (!level().isClientSide()) {
			level().broadcastEntityEvent(this, EntityEvent.DEATH);
			discard();
		}
	}

	/** Original {@code PlayerHelper.findFirstItem}: first matching item in accessories or inventory. */
	protected static ItemStack findItem(net.minecraft.world.entity.player.Player player, Class<? extends Item> type) {
		for (ItemStack stack : AccessoryData.all(player)) {
			if (!stack.isEmpty() && type.isInstance(stack.getItem())) {
				return stack;
			}
		}
		return ItemStack.EMPTY;
	}

	protected static boolean payFrom(net.minecraft.world.entity.player.Player player, Class<? extends Item> type, long amount) {
		if (!(player instanceof ServerPlayer serverPlayer)) {
			return false;
		}
		ItemStack stack = findItem(player, type);
		return !stack.isEmpty() && EmcFuel.consume(serverPlayer, stack, amount);
	}

	protected static boolean payFuel(net.minecraft.world.entity.player.Player player, long amount) {
		return player instanceof ServerPlayer serverPlayer && EmcFuel.consumePlayerFuel(serverPlayer, amount) != -1L;
	}

	/** Original {@code WorldHelper.positionsAround(pos, radius)} uses a cube around the position. */
	protected static Iterable<net.minecraft.core.BlockPos> positionsAround(net.minecraft.core.BlockPos pos, int radius) {
		return net.minecraft.core.BlockPos.betweenClosed(pos.offset(-radius, -radius, -radius), pos.offset(radius, radius, radius));
	}

	protected void dropStack(ItemStack stack) {
		if (stack.isEmpty()) {
			return;
		}
		ItemEntity entity = new ItemEntity(level(), getX(), getY(), getZ(), stack.copy());
		entity.setDefaultPickUpDelay();
		level().addFreshEntity(entity);
	}

	protected static long emcValue(Item item) {
		return EmcValues.value(item);
	}
}
