package moze_intel.projecte.gameObjs;

import java.util.Comparator;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3d;
import org.joml.Vector3d;

/**
 * Original {@code EntityHomingArrow}: a real arrow (gravity, arrow hit rules) that homes onto the nearest mob within
 * 8 blocks, turning at most 90 degrees per tick, and clears the victim's hurt invulnerability so a volley all connects.
 *
 * <p>Vanilla 1.21.11 has no direct equivalent; this is a genuine {@code Arrow} subclass, so the entity type must be
 * registered and a renderer supplied (see {@code PE211} / {@code PE211Client}).</p>
 */
public class HomingArrow extends Arrow {

	private static final EntityDataAccessor<Integer> DW_TARGET_ID =
			SynchedEntityData.defineId(HomingArrow.class, EntityDataSerializers.INT);
	//Dividing by higher numbers kills accuracy
	private static final double MAX_MAGNITUDE = Math.PI / 2;
	private static final int NO_TARGET = -1;

	private int newTargetCooldown;

	public HomingArrow(EntityType<HomingArrow> type, Level level) {
		super(type, level);
		this.pickup = Pickup.DISALLOWED;
	}

	public HomingArrow(Level level, LivingEntity shooter, float damage) {
		super(moze_intel.projecte.PE211.HOMING_ARROW, level);
		setPos(shooter.getX(), shooter.getEyeY() - 0.1D, shooter.getZ());
		setOwner(shooter);
		setBaseDamage(damage);
		this.pickup = Pickup.DISALLOWED;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DW_TARGET_ID, NO_TARGET);
	}

	@Override
	protected void doPostHurtEffects(LivingEntity living) {
		super.doPostHurtEffects(living);
		//Strip damage vulnerability so ten arrows all connect
		living.invulnerableTime = 0;
	}

	@Override
	public void tick() {
		if (tickCount > 3) {
			if (!level().isClientSide()) {
				Entity target = getTarget();
				if (target != null && (!target.isAlive() || isInGround())) {
					entityData.set(DW_TARGET_ID, NO_TARGET);
					target = null;
				}
				if (target == null && !isInGround() && newTargetCooldown <= 0) {
					findNewTarget();
				} else {
					newTargetCooldown--;
				}
			}

			Entity target = getTarget();
			if (target != null && !isInGround()) {
				Vec3 arrowMotion = getDeltaMovement();
				Vec3 particlePos = position().add(arrowMotion.scale(0.25D));
				Vec3 particleSpeed = arrowMotion.scale(-0.5D).add(0.0D, 0.2D, 0.0D);
				level().addParticle(ParticleTypes.FLAME, particlePos.x(), particlePos.y(), particlePos.z(),
						particleSpeed.x(), particleSpeed.y(), particleSpeed.z());
				level().addParticle(ParticleTypes.FLAME, particlePos.x(), particlePos.y(), particlePos.z(),
						particleSpeed.x(), particleSpeed.y(), particleSpeed.z());

				Vec3 targetLoc = target.position().add(0.0D, target.getBbHeight() / 2.0D, 0.0D);
				Vec3 lookVec = targetLoc.subtract(position());
				Vector3d adjustedLookVec = transform(arrowMotion, lookVec);
				shoot(adjustedLookVec.x, adjustedLookVec.y, adjustedLookVec.z, 1.0F, 0.0F);
			}
		}
		super.tick();
	}

	private Vector3d transform(Vec3 arrowMotion, Vec3 lookVec) {
		Vector3d normal = new Vector3d(arrowMotion.x, arrowMotion.y, arrowMotion.z);
		Vec3 axis = arrowMotion.cross(lookVec).normalize();
		if (axis == Vec3.ZERO) {
			return normal;
		}
		Vector3d look = new Vector3d(lookVec.x, lookVec.y, lookVec.z);
		double angle = Mth.clamp(normal.angle(look), -MAX_MAGNITUDE, MAX_MAGNITUDE);
		return new Matrix3d().rotation(angle, axis.x, axis.y, axis.z).transform(normal);
	}

	private void findNewTarget() {
		List<Mob> candidates = level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(8.0D));
		if (!candidates.isEmpty()) {
			candidates.sort(Comparator.comparingDouble(this::distanceToSqr));
			entityData.set(DW_TARGET_ID, candidates.getFirst().getId());
		}
		newTargetCooldown = 5;
	}

	private Entity getTarget() {
		return level().getEntity(entityData.get(DW_TARGET_ID));
	}

	@Override
	public boolean ignoreExplosion(Explosion explosion) {
		return true;
	}
}
