package moze_intel.projecte.gameObjs;

import moze_intel.projecte.gameObjs.entity.LensProjectile;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

/**
 * Hyperkinetic lens: fires an explosive lens projectile whose radius and EMC cost come from the charge level.
 */
public class HyperkineticLensItem extends Item {

	public HyperkineticLensItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(net.minecraft.world.level.Level level, Player player, net.minecraft.world.InteractionHand hand) {
		if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
			fire(serverPlayer, player.getItemInHand(hand));
		}
		return InteractionResult.SUCCESS;
	}

	/** Main-hand compatibility entry used by older callers/tests. */
	public static LensProjectile fire(ServerPlayer player) {
		return fire(player, player.getMainHandItem());
	}

	public static LensProjectile fire(ServerPlayer player, ItemStack lens) {
		int charge = Math.min(3, lens.getOrDefault(PEDataComponents.CHARGE, 0));
		ExplosiveLensCharge lensCharge = ExplosiveLensCharge.values()[charge];
		if (!EmcFuel.consume(player, lens, lensCharge.emcCost())) {
			player.displayClientMessage(net.minecraft.network.chat.Component.literal("需要 " + lensCharge.emcCost() + " EMC"), true);
			return null;
		}
		PESounds.play(player.level(), player.blockPosition(), "power", 1.0F, 1.0F);
		LensProjectile projectile = new LensProjectile(player, lensCharge);
		projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 1.0F);
		player.level().addFreshEntity(projectile);
		return projectile;
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (context.getPlayer() instanceof ServerPlayer player) {
			fire(player, context.getItemInHand());
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.SUCCESS;
	}

	/** Original {@code HyperkineticLens.ExplosiveLensCharge}: radius and EMC cost per charge level. */
	public enum ExplosiveLensCharge {
		UNCHARGED(4.0F, 384L),
		SINGLE_CHARGE(8.0F, 768L),
		DOUBLE_CHARGE(12.0F, 1_536L),
		MAX_CHARGE(16.0F, 2_304L);

		private final float radius;
		private final long emcCost;

		ExplosiveLensCharge(float radius, long emcCost) {
			this.radius = radius;
			this.emcCost = emcCost;
		}

		public float radius() {
			return radius;
		}

		public long emcCost() {
			return emcCost;
		}

		public static ExplosiveLensCharge byId(int id) {
			ExplosiveLensCharge[] values = values();
			return id < 0 || id >= values.length ? UNCHARGED : values[id];
		}
	}
}
