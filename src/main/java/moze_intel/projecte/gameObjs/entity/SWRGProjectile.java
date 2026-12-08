package moze_intel.projecte.gameObjs.entity;

import moze_intel.projecte.PE211;
import moze_intel.projecte.gameObjs.ArcanaRingItem;
import moze_intel.projecte.gameObjs.SwiftwolfRingItem;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

/** Original {@code EntitySWRGProjectile}: constant speed, lightning on block hit, launch on entity hit. */
public class SWRGProjectile extends NoGravityThrowableProjectile {

	private boolean fromArcana;

	public SWRGProjectile(EntityType<SWRGProjectile> type, Level level) {
		super(type, level);
	}

	public SWRGProjectile(Player shooter, boolean fromArcana, Level level) {
		super(PE211.SWRG_PROJECTILE, shooter, level);
		this.fromArcana = fromArcana;
	}

	@Override
	protected Item icon() {
		return Items.FEATHER;
	}

	@Override
	public void tick() {
		super.tick();
		if (!isAlive() || isRemoved()) {
			return;
		}
		//Undo the 0.99 (0.8 in water) drag applied by the throwable base so the speed stays constant
		double inverse = 1.0D / (isInWater() ? 0.8D : 0.99D);
		setDeltaMovement(getDeltaMovement().scale(inverse));
		if (!level().isClientSide() && getY() > level().getMaxY() && level().isRaining()
				&& level() instanceof ServerLevel serverLevel) {
			serverLevel.setWeatherParameters(0, 6000, true, true);
			discard();
		}
	}

	@Override
	protected void onHitBlock(BlockHitResult result) {
		super.onHitBlock(result);
		if (level().isClientSide() || !(getOwner() instanceof ServerPlayer player)) {
			return;
		}
		Class<? extends Item> ring = fromArcana ? ArcanaRingItem.class : SwiftwolfRingItem.class;
		if (!payFrom(player, ring, 768L)) {
			return;
		}
		BlockPos pos = result.getBlockPos();
		strikeLightning(player, pos);
		if (level().isThundering()) {
			for (int i = 0; i < 3; i++) {
				BlockPos bonus = BlockPos.containing(pos.getX() + 0.5D + level().random.nextGaussian(),
						pos.getY() + 0.5D + level().random.nextGaussian(),
						pos.getZ() + 0.5D + level().random.nextGaussian());
				strikeLightning(player, bonus);
			}
		}
	}

	private void strikeLightning(ServerPlayer player, BlockPos pos) {
		LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level(),
				net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
		if (bolt != null) {
			bolt.snapTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
			bolt.setCause(player);
			level().addFreshEntity(bolt);
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		super.onHitEntity(result);
		if (level().isClientSide() || !(result.getEntity() instanceof LivingEntity living)
				|| !(getOwner() instanceof Player player)) {
			return;
		}
		Class<? extends Item> ring = fromArcana ? ArcanaRingItem.class : SwiftwolfRingItem.class;
		if (!payFrom(player, ring, 64L)) {
			return;
		}
		living.hurt(level().damageSources().playerAttack(player), 1.0F);
		boolean oldOnGround = living.onGround();
		living.setOnGround(true);
		living.knockback(5.0F, -getDeltaMovement().x * 0.25D, -getDeltaMovement().z * 0.25D);
		living.setOnGround(oldOnGround);
		living.setDeltaMovement(living.getDeltaMovement().multiply(1.0D, 3.0D, 1.0D));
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
