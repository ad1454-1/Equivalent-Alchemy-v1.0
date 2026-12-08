package moze_intel.projecte.gameObjs;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Catalytic lens: the original is a {@code DestructionCatalyst} with 7 charge levels and a deeper box
 * ({@code 8 + 8*charge} layers), which also fires a lens projectile. Reproduced here: right-click a block destroys a
 * deep box, right-click air fires the lens projectile.
 */
public class CatalyticLensItem extends DestructionCatalystItem {

	public CatalyticLensItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
			fire(serverPlayer);
		}
		return InteractionResult.SUCCESS;
	}

	public static moze_intel.projecte.gameObjs.entity.LensProjectile fire(ServerPlayer player) {
		// Original CataliticLens.shootProjectile delegates to HyperkineticLens (charge 0..3 lens explosion).
		return HyperkineticLensItem.fire(player);
	}

	/** Original {@code CataliticLens.calculateDepthFromCharge}: 1 row at charge 0, otherwise {@code 8 + 8*charge}. */
	@Override
	protected int depthForCharge(int charge) {
		return charge <= 0 ? 1 : 8 + 8 * charge;
	}

	/** Original {@code CataliticLens.getNumCharges}: 7. */
	@Override
	public int numCharges() {
		return 7;
	}
}
