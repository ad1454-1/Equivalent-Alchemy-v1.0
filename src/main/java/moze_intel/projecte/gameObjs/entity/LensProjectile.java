package moze_intel.projecte.gameObjs.entity;

import moze_intel.projecte.PE211;
import moze_intel.projecte.gameObjs.HyperkineticLensItem.ExplosiveLensCharge;
import moze_intel.projecte.gameObjs.NovaExplosion;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.HitResult;

/** Original {@code EntityLensProjectile}: carries {@link ExplosiveLensCharge}, nova explosion on any hit. */
public class LensProjectile extends NoGravityThrowableProjectile {

	private ExplosiveLensCharge charge = ExplosiveLensCharge.UNCHARGED;

	public LensProjectile(EntityType<LensProjectile> type, Level level) {
		super(type, level);
	}

	public LensProjectile(Player shooter, ExplosiveLensCharge charge) {
		super(PE211.LENS_PROJECTILE, shooter, shooter.level());
		this.charge = charge;
	}

	@Override
	protected Item icon() {
		return Items.SPYGLASS;
	}

	@Override
	protected void onInsideBlock(BlockState state) {
		if (!level().isClientSide() && state.getFluidState().is(FluidTags.WATER)) {
			playSound(SoundEvents.GENERIC_BURN, 0.7F, 1.6F + (random.nextFloat() - random.nextFloat()) * 0.4F);
			if (level() instanceof ServerLevel serverLevel) {
				serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY(), getZ(), 2, 0, 0, 0, 0);
			}
			discard();
		}
	}

	@Override
	protected void onHit(HitResult result) {
		super.onHit(result);
		if (!level().isClientSide()) {
			NovaExplosion.create(level(), getOwner(), getX(), getY(), getZ(), charge.radius());
		}
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("charge", charge.ordinal());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		charge = ExplosiveLensCharge.byId(input.getIntOr("charge", 0));
	}
}
