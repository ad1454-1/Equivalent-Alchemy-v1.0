package moze_intel.projecte.gameObjs;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Void ring: original {@code VoidRing extends GemEternalDensity}, so it shares the nine slot filter GUI but voids the
 * matching inventory stacks instead of condensing them. Sneak right click teleports.
 */
public class VoidRingItem extends GemOfEternalDensityItem {

	public VoidRingItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		// Original VoidRing has no right-click teleport; the C key does it, right click opens the filter GUI.
		return super.use(level, player, hand);
	}

	public static boolean teleport(ServerPlayer player) {
		// Original VoidRing: 10 tick cooldown (SharedConstants.TICKS_PER_SECOND / 2), checked before the raycast.
		if (player.getCooldowns().isOnCooldown(new ItemStack(moze_intel.projecte.PE211.VOID_RING))) {
			return false;
		}
		// Original VoidRing: raycast 64 blocks; on a miss teleport 32 blocks forward.
		HitResult hit = player.pick(64.0D, 0.0F, false);
		Vec3 target;
		if (hit.getType() == HitResult.Type.BLOCK) {
			BlockHitResult blockHit = (BlockHitResult) hit;
			target = Vec3.atBottomCenterOf(blockHit.getBlockPos());
		} else {
			net.minecraft.core.BlockPos dest = net.minecraft.core.BlockPos.containing(
					player.position().add(player.getLookAngle().scale(32.0D)));
			target = Vec3.atBottomCenterOf(dest);
		}
		player.stopRiding();
		player.teleportTo(target.x, target.y, target.z);
		player.resetFallDistance();
		player.getCooldowns().addCooldown(new ItemStack(moze_intel.projecte.PE211.VOID_RING), 10);
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
		player.displayClientMessage(Component.literal("虚空戒指传送"), true);
		return true;
	}

	@Override
	public void inventoryTick(ItemStack stack, net.minecraft.server.level.ServerLevel level,
			net.minecraft.world.entity.Entity entity, net.minecraft.world.entity.EquipmentSlot slot) {
		super.inventoryTick(stack, level, entity, slot);
		if (entity instanceof ServerPlayer player && AccessoryAbilities.isInActiveSlot(player, stack)
				&& stack.getOrDefault(PEDataComponents.ACTIVE, false)) {
			BlackHoleBandItem.collect(player);
		}
	}

	public static int clear(ServerPlayer player) {
		int removed = 0;
		for (ItemEntity itemEntity : player.level().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(5.0D))) {
			itemEntity.discard();
			removed++;
		}
		return removed;
	}
}
