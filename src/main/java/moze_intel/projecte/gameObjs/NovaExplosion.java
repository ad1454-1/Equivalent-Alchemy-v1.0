package moze_intel.projecte.gameObjs;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Original {@code moze_intel.projecte.utils.NovaExplosion}: a normal explosion that does not create fire, whose block
 * drops are collected and spawned as a single compact pile at the explosion centre instead of being scattered per block.
 *
 * <p>Minecraft 1.21.11 replaced the old {@code Explosion} class with the {@code Explosion} interface plus
 * {@code ServerExplosion}; {@code ServerExplosion.interactWithBlocks} is private, so this class reimplements the same
 * algorithm and keeps the drop collection hook that the original {@code finalizeExplosion()} override provided.</p>
 */
public final class NovaExplosion implements Explosion {

	private final ServerLevel level;
	private final Entity source;
	private final net.minecraft.world.damagesource.DamageSource damageSource;
	private final ExplosionDamageCalculator damageCalculator;
	private final Vec3 center;
	private final float radius;
	private final BlockInteraction blockInteraction;
	private final boolean fire;

	public NovaExplosion(ServerLevel level, Entity source, double x, double y, double z, float radius, BlockInteraction blockInteraction) {
		this.level = level;
		this.source = source;
		this.damageSource = level.damageSources().explosion(source, source);
		this.damageCalculator = new ExplosionDamageCalculator();
		this.center = new Vec3(x, y, z);
		this.radius = radius;
		this.blockInteraction = blockInteraction;
		//Nova explosions never create fire
		this.fire = false;
	}

	public static BlockInteraction defaultInteraction(Level level) {
		return level instanceof ServerLevel serverLevel
				&& serverLevel.getGameRules().get(GameRules.TNT_EXPLOSION_DROP_DECAY)
				? BlockInteraction.DESTROY_WITH_DECAY : BlockInteraction.DESTROY;
	}

	/** Original {@code WorldHelper.createNovaExplosion}. */
	public static void create(Level level, Entity exploder, double x, double y, double z, float power) {
		if (level instanceof ServerLevel serverLevel) {
			new NovaExplosion(serverLevel, exploder, x, y, z, power, defaultInteraction(level)).explode();
		}
	}

	/** @return the number of destroyed blocks, mirroring the vanilla explosion return value */
	public int explode() {
		List<BlockPos> toBlow = calculateExplodedPositions();
		hurtEntities();
		List<BlockPos> particlePositions = new ArrayList<>();
		List<ItemStack> allDrops = new ArrayList<>();
		if (interactsWithBlocks()) {
			for (BlockPos pos : toBlow) {
				BlockState state = level.getBlockState(pos);
				if (!state.isAir()) {
					particlePositions.add(pos);
				}
				state.onExplosionHit(level, pos, this, (stack, position) -> allDrops.add(stack));
			}
			LivingEntity placer = getIndirectSourceEntity();
			ToolHelper.createLootDrop(allDrops, level, placer == null ? center : placer.position());
		}
		playParticlesAndSound(particlePositions);
		return toBlow.size();
	}

	private void playParticlesAndSound(List<BlockPos> positions) {
		for (BlockPos pos : positions) {
			Vec3 adjusted = Vec3.atLowerCornerWithOffset(pos, level.random.nextFloat(), level.random.nextFloat(), level.random.nextFloat());
			Vec3 difference = adjusted.subtract(center);
			double d7 = 0.5D / (difference.length() / radius + 0.1D);
			d7 *= level.random.nextFloat() * level.random.nextFloat() + 0.3F;
			difference = difference.normalize().scale(d7);
			Vec3 adjustedPoof = adjusted.add(center).scale(0.5);
			level.sendParticles(ParticleTypes.POOF, adjustedPoof.x, adjustedPoof.y, adjustedPoof.z, 1,
					difference.x, difference.y, difference.z, 0.0D);
			level.sendParticles(ParticleTypes.SMOKE, adjusted.x, adjusted.y, adjusted.z, 1,
					difference.x, difference.y, difference.z, 0.0D);
		}
		Holder<net.minecraft.sounds.SoundEvent> sound = net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE;
		level.playSound(null, center.x, center.y, center.z, sound, SoundSource.BLOCKS, 4.0F,
				(1.0F + (level.random.nextFloat() - level.random.nextFloat()) * 0.2F) * 0.7F);
	}

	private List<BlockPos> calculateExplodedPositions() {
		Set<BlockPos> set = new HashSet<>();
		for (int j = 0; j < 16; j++) {
			for (int k = 0; k < 16; k++) {
				for (int l = 0; l < 16; l++) {
					if (j == 0 || j == 15 || k == 0 || k == 15 || l == 0 || l == 15) {
						double d0 = (float) j / 15.0F * 2.0F - 1.0F;
						double d1 = (float) k / 15.0F * 2.0F - 1.0F;
						double d2 = (float) l / 15.0F * 2.0F - 1.0F;
						double d3 = Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
						d0 /= d3;
						d1 /= d3;
						d2 /= d3;
						float f = radius * (0.7F + level.random.nextFloat() * 0.6F);
						double d4 = center.x;
						double d5 = center.y;
						double d6 = center.z;
						for (float f1 = 0.3F; f > 0.0F; f -= 0.22500001F) {
							BlockPos blockpos = BlockPos.containing(d4, d5, d6);
							if (!level.isInWorldBounds(blockpos)) {
								break;
							}
							BlockState blockstate = level.getBlockState(blockpos);
							FluidState fluidstate = level.getFluidState(blockpos);
							Optional<Float> optional = damageCalculator.getBlockExplosionResistance(this, level, blockpos, blockstate, fluidstate);
							if (optional.isPresent()) {
								f -= (optional.get() + 0.3F) * 0.3F;
							}
							if (f > 0.0F && damageCalculator.shouldBlockExplode(this, level, blockpos, blockstate, f)) {
								set.add(blockpos);
							}
							d4 += d0 * 0.3F;
							d5 += d1 * 0.3F;
							d6 += d2 * 0.3F;
						}
					}
				}
			}
		}
		return new ArrayList<>(set);
	}

	private void hurtEntities() {
		float f = radius * 2.0F;
		int i = (int) Math.floor(center.x - f - 1.0D);
		int j = (int) Math.floor(center.x + f + 1.0D);
		int k = (int) Math.floor(center.y - f - 1.0D);
		int l = (int) Math.floor(center.y + f + 1.0D);
		int i1 = (int) Math.floor(center.z - f - 1.0D);
		int j1 = (int) Math.floor(center.z + f + 1.0D);
		for (Entity entity : level.getEntities(source, new AABB(i, k, i1, j, l, j1))) {
			if (entity.ignoreExplosion(this)) {
				continue;
			}
			double d0 = Math.sqrt(entity.distanceToSqr(center)) / f;
			if (d0 > 1.0D) {
				continue;
			}
			double d1 = entity.getX() - center.x;
			double d2 = (entity instanceof net.minecraft.world.entity.item.PrimedTnt ? entity.getY() : entity.getEyeY()) - center.y;
			double d3 = entity.getZ() - center.z;
			double d4 = Math.sqrt(d1 * d1 + d2 * d2 + d3 * d3);
			if (d4 == 0.0D) {
				continue;
			}
			d1 /= d4;
			d2 /= d4;
			d3 /= d4;
			double d5 = ServerExplosion.getSeenPercent(center, entity);
			double d6 = (1.0D - d0) * d5;
			if (damageCalculator.shouldDamageEntity(this, entity)) {
				float base = (float) ((d6 * d6 + d6) / 2.0D * 7.0D * radius + 1.0D);
				entity.hurtServer(level, damageSource, damageCalculator.getEntityDamageAmount(this, entity, base));
			}
			double d7 = entity instanceof LivingEntity ? damageCalculator.getKnockbackMultiplier(entity) : 1.0D;
			if (d7 > 0.0D) {
				entity.push(d1 * d6 * d7, d2 * d6 * d7, d3 * d6 * d7);
			}
		}
	}

	private boolean interactsWithBlocks() {
		return blockInteraction != BlockInteraction.KEEP && shouldAffectBlocklikeEntities();
	}

	@Override
	public ServerLevel level() {
		return level;
	}

	@Override
	public BlockInteraction getBlockInteraction() {
		return blockInteraction;
	}

	@Override
	public LivingEntity getIndirectSourceEntity() {
		return Explosion.getIndirectSourceEntity(source);
	}

	@Override
	public Entity getDirectSourceEntity() {
		return source;
	}

	@Override
	public float radius() {
		return radius;
	}

	@Override
	public Vec3 center() {
		return center;
	}

	@Override
	public boolean canTriggerBlocks() {
		return blockInteraction == BlockInteraction.TRIGGER_BLOCK;
	}

	@Override
	public boolean shouldAffectBlocklikeEntities() {
		return blockInteraction.shouldAffectBlocklikeEntities();
	}

	/** Kept for parity with the old class; the explosion itself never sets fire. */
	public boolean createsFire() {
		return fire;
	}

	/** Unused helper matching {@code Block#dropFromExplosion} semantics for custom callers. */
	public static boolean dropFromExplosion(Block block, Explosion explosion) {
		return block.dropFromExplosion(explosion);
	}
}
