package moze_intel.projecte.gameObjs;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Original {@code ProjectETNT}: a TNT-like block (extends vanilla {@link TntBlock}, so all vanilla priming paths keep
 * working). Priming creates a {@link NovaPrimedEntity} with a 20 tick fuse and the block's power instead of vanilla TNT.
 *
 * <p>Vanilla fire only primes {@code TntBlock} instances and has already removed the block when {@code TntBlock#prime}
 * runs, so {@code FireBlockMixin} calls {@link #primeFromFire} before the block is consumed. Lava touching the nova is
 * handled in {@link #neighborChanged}.</p>
 */
public class NovaBlock extends TntBlock {

	private final float power;

	public NovaBlock(Properties properties, float power) {
		super(properties);
		this.power = power;
	}

	public float power() {
		return this.power;
	}

	/** Original {@code ProjectETNT#createAndAddEntity}: spawns a primed nova with a 20 tick fuse. */
	private void createAndAddEntity(Level level, BlockPos pos, LivingEntity igniter) {
		if (level.isClientSide()) {
			return;
		}
		NovaPrimedEntity primed = new NovaPrimedEntity(moze_intel.projecte.PE211.NOVA_PRIMED, level);
		primed.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
		primed.setPower(this.power);
		primed.setBlockState(defaultBlockState());
		primed.setFuse(20);
		level.addFreshEntity(primed);
		level.playSound(null, primed.getX(), primed.getY(), primed.getZ(),
				net.minecraft.sounds.SoundEvents.TNT_PRIMED, net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.0F);
		level.gameEvent(igniter, GameEvent.PRIME_FUSE, pos);
	}

	/** Called by {@code FireBlockMixin} when fire is about to burn this block. */
	public void primeFromFire(ServerLevel level, BlockPos pos) {
		createAndAddEntity(level, pos, null);
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
		if (!oldState.is(state.getBlock()) && level.hasNeighborSignal(pos)) {
			createAndAddEntity(level, pos, null);
			level.removeBlock(pos, false);
		}
	}

	@Override
	protected void neighborChanged(BlockState state, Level level, BlockPos pos, net.minecraft.world.level.block.Block sourceBlock,
			net.minecraft.world.level.redstone.Orientation orientation, boolean isMoving) {
		if (level.hasNeighborSignal(pos)) {
			createAndAddEntity(level, pos, null);
			level.removeBlock(pos, false);
			return;
		}
		//Original NeoForge ignitedByLava: a lava block touching the nova ignites it
		for (net.minecraft.core.Direction direction : net.minecraft.core.Direction.values()) {
			if (level.getBlockState(pos.relative(direction)).is(Blocks.LAVA)) {
				createAndAddEntity(level, pos, null);
				level.removeBlock(pos, false);
				return;
			}
		}
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
			InteractionHand hand, BlockHitResult hit) {
		if (stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE)) {
			createAndAddEntity(level, pos, player);
			level.setBlock(pos, Blocks.AIR.defaultBlockState(), net.minecraft.world.level.block.Block.UPDATE_ALL);
			if (!player.getAbilities().instabuild) {
				if (stack.is(Items.FLINT_AND_STEEL)) {
					stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
				} else {
					stack.shrink(1);
				}
			}
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	@Override
	protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
		if (!level.isClientSide() && projectile.isOnFire()) {
			BlockPos pos = hit.getBlockPos();
			createAndAddEntity(level, pos, projectile.getOwner() instanceof LivingEntity living ? living : null);
			level.removeBlock(pos, false);
		}
	}

	@Override
	public void wasExploded(ServerLevel level, BlockPos pos, net.minecraft.world.level.Explosion explosion) {
		NovaPrimedEntity primed = new NovaPrimedEntity(moze_intel.projecte.PE211.NOVA_PRIMED, level);
		primed.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
		primed.setPower(this.power);
		primed.setBlockState(defaultBlockState());
		//Original: fuse = random.nextInt(20 / 4) + 20 / 8 -> 2..6 ticks
		primed.setFuse(level.random.nextInt(5) + 2);
		level.addFreshEntity(primed);
	}

	/** Kept for the self test: detonate a nova block directly. */
	public static void explode(Level level, BlockPos pos, float power) {
		if (level instanceof ServerLevel serverLevel) {
			level.removeBlock(pos, false);
			NovaExplosion.create(serverLevel, null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, power);
		}
	}
}
