package moze_intel.projecte.gameObjs.entity;

import moze_intel.projecte.PE211;
import moze_intel.projecte.gameObjs.VolcaniteAmuletItem;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

/** Original {@code EntityLavaProjectile}: 32 EMC per block/entity hit from the Volcanite amulet. */
public class LavaProjectile extends NoGravityThrowableProjectile {

	public LavaProjectile(EntityType<LavaProjectile> type, Level level) {
		super(type, level);
	}

	public LavaProjectile(Player shooter, Level level) {
		super(PE211.LAVA_PROJECTILE, shooter, level);
	}

	@Override
	protected Item icon() {
		return Items.LAVA_BUCKET;
	}

	@Override
	protected void onInsideBlock(BlockState state) {
		if (!level().isClientSide() && state.getFluidState().is(FluidTags.LAVA)) {
			discard();
		}
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide() || !isAlive()) {
			return;
		}
		if (getOwner() instanceof Player player) {
			for (BlockPos pos : positionsAround(blockPosition(), 3)) {
				if (!level().isLoaded(pos)) {
					continue;
				}
				BlockPos immutable = pos.immutable();
				BlockState state = level().getBlockState(immutable);
				if (state.getFluidState().is(FluidTags.WATER)) {
					level().setBlockAndUpdate(immutable, Blocks.AIR.defaultBlockState());
					level().playSound(null, immutable, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS,
							0.5F, 2.6F + (level().random.nextFloat() - level().random.nextFloat()) * 0.8F);
				}
			}
		}
		if (getY() > level().getMaxY() && level() instanceof ServerLevel serverLevel) {
			serverLevel.setWeatherParameters(6000, 0, false, false);
			discard();
		}
	}

	@Override
	protected void onHitBlock(BlockHitResult result) {
		super.onHitBlock(result);
		if (!level().isClientSide() && getOwner() instanceof Player player
				&& payFrom(player, VolcaniteAmuletItem.class, 32L)) {
			BlockPos pos = result.getBlockPos().relative(result.getDirection());
			if (level().getBlockState(pos).isAir()) {
				level().setBlockAndUpdate(pos, Blocks.LAVA.defaultBlockState());
			}
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		super.onHitEntity(result);
		if (!level().isClientSide() && getOwner() instanceof Player player
				&& payFrom(player, VolcaniteAmuletItem.class, 32L)) {
			Entity target = result.getEntity();
			target.hurt(level().damageSources().inFire(), 5.0F);
			target.igniteForSeconds(5.0F);
		}
	}
}
