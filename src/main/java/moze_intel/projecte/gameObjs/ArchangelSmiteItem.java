package moze_intel.projecte.gameObjs;

import moze_intel.projecte.PE211;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * Original {@code ArchangelSmite}: right click fires one homing arrow, every left click fires a volley of ten, and while
 * ACTIVE it fires one arrow per tick. Each arrow costs one arrow's worth of EMC.
 */
public class ArchangelSmiteItem extends ToggleAccessoryItem {

	/** Original {@code fireArrow} speed. */
	private static final float ARROW_SPEED = 3.0F;
	/** Original volley inaccuracy. */
	private static final float VOLLEY_INACCURACY = 4.0F;

	public ArchangelSmiteItem(Properties properties) {
		super(properties, "Archangel's Smite");
	}

	/** Original {@code ArchangelSmite#use}: a single arrow with inaccuracy 1. */
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
			fireArrow(serverPlayer, player.getItemInHand(hand), 1.0F);
		}
		return InteractionResult.SUCCESS;
	}

	/** Original {@code fireVolley}: ten independent arrows, each paying its own EMC. */
	public static void fireVolley(ServerPlayer player) {
		ItemStack stack = player.getMainHandItem();
		for (int arrow = 0; arrow < 10; arrow++) {
			fireArrow(player, stack, VOLLEY_INACCURACY);
		}
	}

	private static void fireArrow(ServerPlayer player, ItemStack stack, float inaccuracy) {
		//The original charges one arrow's EMC through consumeFuel on the ring
		if (!EmcFuel.consume(player, stack, moze_intel.projecte.EmcValues.value(Items.ARROW))) {
			return;
		}
		//Original EntityHomingArrow: a real Arrow with 2.0 damage, speed 3.0
		HomingArrow arrow = new HomingArrow(player.level(), player, 2.0F);
		arrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 3.0F, inaccuracy);
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
				net.minecraft.sounds.SoundEvents.ARROW_SHOOT, net.minecraft.sounds.SoundSource.PLAYERS, 1.0F,
				1.0F / (player.level().random.nextFloat() * 0.4F + 1.2F));
		player.level().addFreshEntity(arrow);
	}

	/** Original ACTIVE tick: one arrow per tick, no cooldown. */
	@Override
	protected void onActiveTick(ServerPlayer player) {
		fireArrow(player, player.getMainHandItem(), 1.0F);
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
		if (entity instanceof ServerPlayer player && isActive(stack)) {
			fireArrow(player, stack, 1.0F);
		}
	}

	@Override
	public void onAccessoryTick(ServerPlayer player, ItemStack stack) {
		if (isActive(stack)) {
			fireArrow(player, stack, 1.0F);
		}
	}

	/**
	 * Original {@code ArchangelSmite#updateInPedestal}: while any mob is inside the pedestal bounds, fire three homing
	 * arrows straight up from the pedestal.
	 */
	public static int pedestalEffect(ServerLevel level, net.minecraft.world.phys.AABB bounds) {
		if (level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, bounds).isEmpty()) {
			return 0;
		}
		double x = bounds.getCenter().x;
		double y = bounds.minY + 0.5D;
		double z = bounds.getCenter().z;
		for (int i = 0; i < 3; i++) {
			HomingArrow arrow = new HomingArrow(PE211.HOMING_ARROW, level);
			arrow.setPos(x, y + 2.0D, z);
			arrow.setDeltaMovement(0.0D, 1.0D, 0.0D);
			arrow.playSound(net.minecraft.sounds.SoundEvents.ARROW_SHOOT, 1.0F,
					1.0F / (level.random.nextFloat() * 0.4F + 1.2F) + 0.5F);
			level.addFreshEntity(arrow);
		}
		return 3;
	}

	/** Left-click volley hook used by the attack callbacks. */
	public static boolean onLeftClick(Player player) {
		if (player instanceof ServerPlayer serverPlayer && player.getMainHandItem().getItem() instanceof ArchangelSmiteItem) {
			fireVolley(serverPlayer);
			return true;
		}
		return false;
	}
}
