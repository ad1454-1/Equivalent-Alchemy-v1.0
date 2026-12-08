package moze_intel.projecte.gameObjs;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Original {@code Arcana}: four-in-one ring. {@code ACTIVE} is toggled by right click, the mode (ZERO / IGNITION /
 * HARVEST / SWRG) is cycled with the mode key (G), and flight is granted by merely carrying the ring (handled in
 * {@link AccessoryAbilities}). All of its own effects are free.
 */
public class ArcanaRingItem extends ToggleAccessoryItem {

	public static final int MODE_ZERO = 0;
	public static final int MODE_IGNITION = 1;
	public static final int MODE_HARVEST = 2;
	public static final int MODE_SWRG = 3;

	public ArcanaRingItem(Properties properties) {
		super(properties, "Arcana ring");
	}

	/** Original {@code Arcana#use}: right click only flips ACTIVE. */
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		return super.use(level, player, hand);
	}

	/** Original Arcana ticks its active mode every tick while in the hotbar/offhand (not every 20t). */
	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
		if (!(entity instanceof ServerPlayer player) || !isActive(stack)) {
			return;
		}
		boolean carried = player.getOffhandItem() == stack;
		for (int i = 0; !carried && i < net.minecraft.world.entity.player.Inventory.getSelectionSize(); i++) {
			carried = player.getInventory().getItem(i) == stack;
		}
		if (carried) {
			apply(player, stack);
		}
	}

	@Override
	protected void onActiveTick(ServerPlayer player) {
		apply(player);
	}

	/** Original {@code Arcana.igniteNear}: fills a 30x5x3 box in front of the player with fire (no random chance). */
	public static void igniteDirectional(ServerPlayer player) {
		Level level = player.level();
		boolean alongZ = player.getDirection().getAxis() == net.minecraft.core.Direction.Axis.Z;
		int dx = alongZ ? 30 : 3;
		int dz = alongZ ? 3 : 30;
		BlockPos base = player.blockPosition();
		for (BlockPos cursor : BlockPos.betweenClosed(
				base.offset(-dx, -5, -dz), base.offset(dx, 5, dz))) {
			BlockPos pos = cursor.immutable();
			if (level.isEmptyBlock(pos)) {
				level.setBlockAndUpdate(pos, net.minecraft.world.level.block.Blocks.FIRE.defaultBlockState());
			}
		}
	}

	public static void apply(ServerPlayer player) {
		apply(player, ItemStack.EMPTY);
	}

	public static void apply(ServerPlayer player, ItemStack source) {
		int mode = modeOf(source, player);
		switch (mode) {
			case MODE_IGNITION -> igniteNearby(player);
			case MODE_HARVEST -> HarvestGoddessBandItem.harvest(player);
			case MODE_SWRG -> SwiftwolfRingItem.repel(player);
			default -> ZeroRingItem.freezeAround(player, player.getBoundingBox().inflate(5.0D), true);
		}
	}

	private static void igniteNearby(ServerPlayer player) {
		net.minecraft.world.level.Level level = player.level();
		for (BlockPos pos : BlockPos.betweenClosed(player.blockPosition().offset(-8, -5, -8),
				player.blockPosition().offset(8, 5, 8))) {
			if (level.random.nextInt(128) == 0 && level.isEmptyBlock(pos)) {
				level.setBlockAndUpdate(pos.immutable(),
						net.minecraft.world.level.block.BaseFireBlock.getState(level, pos));
			}
		}
	}

	private static int modeOf(ItemStack source, ServerPlayer player) {
		if (source.getItem() instanceof ArcanaRingItem) {
			return source.getOrDefault(PEDataComponents.MODE, 0);
		}
		for (ItemStack stack : AccessoryData.all(player)) {
			if (stack.getItem() instanceof ArcanaRingItem && stack.getOrDefault(PEDataComponents.ACTIVE, false)) {
				return stack.getOrDefault(PEDataComponents.MODE, 0);
			}
		}
		return 0;
	}

	/**
	 * Original {@code Arcana#shootProjectile}: ZERO throws a snowball, IGNITION a fire projectile, SWRG a lightning
	 * projectile; HARVEST does nothing.
	 *
	 * @return whether a projectile was fired
	 */
	public static boolean fireProjectile(ServerPlayer player, ItemStack stack) {
		return switch (stack.getOrDefault(PEDataComponents.MODE, 0)) {
			case MODE_ZERO -> {
				net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball snowball =
						new net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball(player.level(), player, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SNOWBALL));
				shoot(player, snowball);
				player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
						net.minecraft.sounds.SoundEvents.SNOWBALL_THROW, net.minecraft.sounds.SoundSource.PLAYERS,
						0.5F, 0.4F / (player.level().random.nextFloat() * 0.4F + 0.8F));
				yield true;
			}
			case MODE_IGNITION -> {
				moze_intel.projecte.gameObjs.entity.FireProjectile fire =
						new moze_intel.projecte.gameObjs.entity.FireProjectile(player, true, player.level());
				shoot(player, fire);
				yield true;
			}
			case MODE_SWRG -> {
				moze_intel.projecte.gameObjs.entity.SWRGProjectile projectile =
						new moze_intel.projecte.gameObjs.entity.SWRGProjectile(player, true, player.level());
				shoot(player, projectile);
				yield true;
			}
			default -> false;
		};
	}

	private static void shoot(ServerPlayer player, net.minecraft.world.entity.projectile.Projectile projectile) {
		projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 1.0F);
		player.level().addFreshEntity(projectile);
	}

	/** Original {@code Arcana#doExtraFunction}: the IGNITION mode lays down the fire wall on the C key. */
	public static boolean extraFunction(ServerPlayer player, ItemStack stack) {
		if (stack.getOrDefault(PEDataComponents.MODE, 0) != MODE_IGNITION) {
			return false;
		}
		igniteDirectional(player);
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
				PESounds.get("power"), net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 1.0F);
		return true;
	}
}
