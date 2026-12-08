package moze_intel.projecte.gameObjs;

import java.util.function.Predicate;
import moze_intel.projecte.config.ProjectEConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Interdiction torch, ported from the original {@code InterdictionBlockEntity}:
 * <ul>
 *   <li>{@code server.effects.interdictionMode} (default true) limits repelling to hostile mobs and unlanded
 *       projectiles; when false every living mob is repelled,</li>
 *   <li>the {@code projecte:blacklist/interdiction} entity type tag is honoured,</li>
 *   <li>spectators are never repelled, and projectiles resting on the ground are ignored,</li>
 *   <li>the ticker runs on both sides (the original needs the client side so deflected projectiles render).</li>
 * </ul>
 */
public class InterdictionTorchBlockEntity extends BlockEntity {

	public static final double RANGE = 8.0D;
	public static final TagKey<EntityType<?>> BLACKLIST_INTERDICTION = TagKey.create(Registries.ENTITY_TYPE,
			Identifier.fromNamespaceAndPath("projecte", "blacklist/interdiction"));
	public static BlockEntityType<InterdictionTorchBlockEntity> TYPE;

	public InterdictionTorchBlockEntity(BlockPos pos, BlockState state) {
		super(TYPE, pos, state);
	}

	/** Original {@code WorldHelper.validRepelEntity(entity, PETags.Entities.BLACKLIST_INTERDICTION)}. */
	public static boolean validRepelEntity(Entity entity) {
		if (entity.isSpectator() || entity.getType().is(BLACKLIST_INTERDICTION)) {
			return false;
		}
		if (entity instanceof Projectile) {
			//Accept any projectile that is not on the ground
			return !entity.onGround();
		}
		return entity instanceof Mob;
	}

	/** Original {@code WorldHelper.repelEntity}: push away with 1 / (1.5 * (distance + 0.1)). */
	public static void repelEntity(Vec3 center, Entity entity) {
		double distance = center.distanceTo(entity.position()) + 0.1D;
		entity.push(entity.position().subtract(center).scale(1.0D / (1.5D * distance)));
	}

	public void tick() {
		Level level = this.level;
		if (level == null) {
			return;
		}
		Predicate<Entity> repel = validRepelEntityPredicate()
				.and(ProjectEConfig.Server.Effects.interdictionMode
						? entity -> entity instanceof Enemy || entity instanceof Projectile
						: entity -> true);
		Vec3 center = Vec3.atCenterOf(this.worldPosition);
		for (Entity entity : level.getEntitiesOfClass(Entity.class, new AABB(this.worldPosition).inflate(RANGE), repel)) {
			repelEntity(center, entity);
		}
	}

	private static Predicate<Entity> validRepelEntityPredicate() {
		return InterdictionTorchBlockEntity::validRepelEntity;
	}
}
