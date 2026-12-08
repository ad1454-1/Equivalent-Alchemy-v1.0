package moze_intel.projecte.gameObjs.entity;

import moze_intel.projecte.PE211;
import moze_intel.projecte.gameObjs.EntityRandomizer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

/** Original {@code EntityMobRandomizer}: replaces a hit mob with a random mob, costs 384 EMC in inventory fuel. */
public class MobRandomizer extends NoGravityThrowableProjectile {

	public MobRandomizer(EntityType<MobRandomizer> type, Level level) {
		super(type, level);
	}

	public MobRandomizer(Player shooter, Level level) {
		super(PE211.MOB_RANDOMIZER, shooter, level);
	}

	@Override
	protected Item icon() {
		return Items.ENDER_EYE;
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id == EntityEvent.DEATH) {
			for (int i = 0; i < 8; i++) {
				level().addParticle(ParticleTypes.PORTAL, getX(), getY() + random.nextDouble() * 2.0D, getZ(),
						random.nextGaussian(), 0.0D, random.nextGaussian());
			}
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		super.onHitEntity(result);
		if (level().isClientSide() || !(result.getEntity() instanceof Mob mob)
				|| !(getOwner() instanceof Player player) || !(level() instanceof ServerLevel serverLevel)) {
			return;
		}
		boolean hostile = mob.getType().is(EntityRandomizer.HOSTILE);
		if (mob instanceof net.minecraft.world.entity.animal.rabbit.Rabbit rabbit
				&& rabbit.getVariant() == net.minecraft.world.entity.animal.rabbit.Rabbit.Variant.EVIL) {
			//Original EntityRandomizerHelper: killer rabbits are in both tags but count as hostile
			hostile = true;
		}
		EntityType<?> next = EntityRandomizer.pick(mob.getType(), serverLevel.getRandom(), hostile);
		if (next == null || !payFuel(player, 384L)) {
			return;
		}
		Entity created = next.create(serverLevel, EntitySpawnReason.CONVERSION);
		if (created instanceof Mob spawned) {
			spawned.snapTo(mob.position(), mob.getYRot(), mob.getXRot());
			net.minecraft.world.entity.SpawnGroupData data = null;
			if (hostile && created instanceof net.minecraft.world.entity.animal.rabbit.Rabbit) {
				//Original: pass RabbitGroupData(EVIL) so finalizeSpawn does not randomize the killer rabbit back
				data = new net.minecraft.world.entity.animal.rabbit.Rabbit.RabbitGroupData(
						net.minecraft.world.entity.animal.rabbit.Rabbit.Variant.EVIL);
			}
			spawned.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(mob.blockPosition()),
					EntitySpawnReason.CONVERSION, data);
			serverLevel.addFreshEntity(spawned);
			if (!spawned.isRemoved()) {
				spawned.spawnAnim();
				mob.discard();
			}
		}
	}
}
