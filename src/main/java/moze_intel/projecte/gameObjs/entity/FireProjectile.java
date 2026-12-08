package moze_intel.projecte.gameObjs.entity;

import moze_intel.projecte.PE211;
import moze_intel.projecte.gameObjs.ArcanaRingItem;
import moze_intel.projecte.gameObjs.IgnitionRingItem;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

/** Original {@code EntityFireProjectile}: free block transformation, 32 EMC on entity hit. */
public class FireProjectile extends NoGravityThrowableProjectile {

	private boolean fromArcana;

	public FireProjectile(EntityType<FireProjectile> type, Level level) {
		super(type, level);
	}

	public FireProjectile(Player shooter, boolean fromArcana, Level level) {
		super(PE211.FIRE_PROJECTILE, shooter, level);
		this.fromArcana = fromArcana;
	}

	@Override
	protected Item icon() {
		return Items.FIRE_CHARGE;
	}

	@Override
	protected void onHitBlock(BlockHitResult result) {
		super.onHitBlock(result);
		if (level().isClientSide() || !(getOwner() instanceof Player)) {
			return;
		}
		BlockPos pos = result.getBlockPos();
		BlockState state = level().getBlockState(pos);
		if (state.is(Blocks.OBSIDIAN)) {
			level().setBlockAndUpdate(pos, Blocks.LAVA.defaultBlockState());
		} else if (state.is(BlockTags.SAND)) {
			placeAOE(pos, 2, Blocks.GLASS.defaultBlockState(), s -> s.is(BlockTags.SAND));
		} else {
			placeAOE(pos, 1, Blocks.FIRE.defaultBlockState(), BlockState::isAir);
		}
	}

	private void placeAOE(BlockPos center, int radius, BlockState newState, java.util.function.Predicate<BlockState> targetCheck) {
		for (BlockPos pos : positionsAround(center, radius)) {
			BlockPos immutable = pos.immutable();
			if (targetCheck.test(level().getBlockState(immutable))) {
				level().setBlockAndUpdate(immutable, newState);
			}
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		super.onHitEntity(result);
		if (level().isClientSide() || !(getOwner() instanceof Player player)) {
			return;
		}
		Class<? extends Item> ring = fromArcana ? ArcanaRingItem.class : IgnitionRingItem.class;
		if (payFrom(player, ring, 32L)) {
			Entity target = result.getEntity();
			target.hurt(level().damageSources().inFire(), 5.0F);
			target.igniteForSeconds(5.0F);
		}
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putBoolean("fromArcana", fromArcana);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		fromArcana = input.getBooleanOr("fromArcana", false);
	}
}
