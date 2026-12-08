package moze_intel.projecte.gameObjs.entity;

import moze_intel.projecte.PE211;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

/** Original {@code EntityWaterProjectile}: free, converts nearby lava, places water on block hit, extinguishes entities. */
public class WaterProjectile extends NoGravityThrowableProjectile {

	public WaterProjectile(EntityType<WaterProjectile> type, Level level) {
		super(type, level);
	}

	public WaterProjectile(Player shooter, Level level) {
		super(PE211.WATER_PROJECTILE, shooter, level);
	}

	@Override
	protected Item icon() {
		return Items.WATER_BUCKET;
	}

	@Override
	protected void onInsideBlock(BlockState state) {
		if (!level().isClientSide() && state.getFluidState().is(FluidTags.WATER)) {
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
				BlockState state = level().getBlockState(pos);
				FluidState fluid = state.getFluidState();
				if (fluid.is(FluidTags.LAVA)) {
					BlockPos immutable = pos.immutable();
					if (state.getBlock() instanceof LiquidBlock) {
						Block block = fluid.isSource() ? Blocks.OBSIDIAN : Blocks.COBBLESTONE;
						level().setBlockAndUpdate(immutable, block.defaultBlockState());
					} else if (!state.isAir()) {
						level().setBlockAndUpdate(immutable, Blocks.AIR.defaultBlockState());
					}
					level().playSound(null, immutable, SoundEvents.GENERIC_BURN, net.minecraft.sounds.SoundSource.BLOCKS,
							0.5F, 2.6F + (level().random.nextFloat() - level().random.nextFloat()) * 0.8F);
				}
			}
		}
		if (getY() > level().getMaxY() && level() instanceof ServerLevel serverLevel) {
			serverLevel.setWeatherParameters(6000, 0, true, false);
			discard();
		}
	}

	@Override
	protected void onHitBlock(BlockHitResult result) {
		super.onHitBlock(result);
		if (!level().isClientSide() && getOwner() instanceof Player) {
			BlockPos pos = result.getBlockPos().relative(result.getDirection());
			if (level().getBlockState(pos).canBeReplaced()) {
				level().setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
			}
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		super.onHitEntity(result);
		if (!level().isClientSide()) {
			Entity target = result.getEntity();
			if (target.isOnFire()) {
				target.clearFire();
			}
			target.push(getDeltaMovement().scale(2.0D));
		}
	}
}
