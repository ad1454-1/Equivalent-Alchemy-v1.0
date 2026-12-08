package moze_intel.projecte.gameObjs;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import moze_intel.projecte.EmcStore;

/**
 * Harvest goddess band: toggle to harvest mature crops within 5 blocks and replant them.
 */
public class HarvestGoddessBandItem extends Item {

	public HarvestGoddessBandItem(Properties properties) {
		super(properties);
	}

	/** Original {@code PEToggleItem#changeMode}: G key toggles ACTIVE (no right-click-air toggle). */
	public static boolean toggle(ServerPlayer player, ItemStack stack) {
		boolean active = !stack.getOrDefault(PEDataComponents.ACTIVE, false);
		stack.set(PEDataComponents.ACTIVE, active);
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
				PESounds.get(active ? "heal" : "uncharge"), SoundSource.PLAYERS, 1.0F, 1.0F);
		return true;
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();
		if (player == null || !player.mayUseItemAt(context.getClickedPos(), context.getClickedFace(),
				context.getItemInHand())) {
			return InteractionResult.FAIL;
		}
		if (context.isSecondaryUseActive()) {
			return useBoneMeal(player, context.getClickedPos());
		}
		boolean planted = plantSeeds(player, context.getClickedPos());
		return planted ? InteractionResult.CONSUME : InteractionResult.FAIL;
	}

	private static InteractionResult useBoneMeal(Player player, BlockPos pos) {
		Level level = player.level();
		ItemStack boneMeal = ItemStack.EMPTY;
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			ItemStack stack = player.getInventory().getItem(i);
			if (stack.is(net.minecraft.world.item.Items.BONE_MEAL) && stack.getCount() >= 4) {
				boneMeal = stack;
				break;
			}
		}
		if (boneMeal.isEmpty()) {
			return InteractionResult.FAIL;
		}
		int successful = 0;
		for (BlockPos currentPos : BlockPos.betweenClosed(pos.offset(-15, 0, -15), pos.offset(15, 0, 15))) {
			BlockPos target = currentPos.immutable();
			BlockState state = level.getBlockState(target);
			if (!(state.getBlock() instanceof BonemealableBlock growable)
					|| !growable.isValidBonemealTarget(level, target, state)) {
				continue;
			}
			if (level instanceof ServerLevel serverLevel
					&& growable.isBonemealSuccess(level, level.random, target, state)) {
				growable.performBonemeal(serverLevel, level.random, target, state);
				successful++;
			}
		}
		if (successful > 0) {
			boneMeal.shrink(Math.min(4, successful));
			player.inventoryMenu.broadcastChanges();
			return InteractionResult.CONSUME;
		}
		return InteractionResult.FAIL;
	}

	private static boolean plantSeeds(Player player, BlockPos pos) {
		Level level = player.level();
		boolean plantedAny = false;
		for (BlockPos currentPos : BlockPos.betweenClosed(pos.offset(-8, 0, -8), pos.offset(8, 0, 8))) {
			BlockState state = level.getBlockState(currentPos);
			if (state.isAir()) {
				continue;
			}
			BlockPos plantPos = currentPos.above();
			for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
				ItemStack seeds = player.getInventory().getItem(i);
				if (seeds.isEmpty() || !seeds.is(ItemTags.VILLAGER_PLANTABLE_SEEDS)
						|| !(seeds.getItem() instanceof BlockItem blockItem)) {
					continue;
				}
				BlockPlaceContext placeContext = new BlockPlaceContext(player, InteractionHand.MAIN_HAND, seeds,
						new BlockHitResult(currentPos.getCenter().relative(Direction.UP, 0.5D),
								Direction.UP, currentPos, false));
				if (!placeContext.canPlace()) {
					continue;
				}
				BlockState plantState = blockItem.getBlock().getStateForPlacement(placeContext);
				if (plantState == null || !plantState.canSurvive(level, plantPos)) {
					continue;
				}
				level.setBlockAndUpdate(plantPos, plantState);
				seeds.shrink(1);
				player.inventoryMenu.broadcastChanges();
				plantedAny = true;
				break;
			}
		}
		return plantedAny;
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
		if (!(entity instanceof ServerPlayer player)) {
			return;
		}
		if (stack.getOrDefault(PEDataComponents.ACTIVE, false)) {
			if (!EmcFuel.canPaySubUnit(player, stack, 64L)) {
				stack.set(PEDataComponents.ACTIVE, false);
				return;
			}
			if (EmcFuel.consumeFractional(player, stack, 0.32D)) {
				growAndHarvest(player, true);
			}
		} else {
			growAndHarvest(player, false);
		}
	}

	public static int growAndHarvest(ServerPlayer player, boolean harvest) {
		Level level = player.level();
		int changed = 0;
		int chance = harvest ? 16 : 32;
		BlockPos center = player.blockPosition();
		boolean grewWater = false;
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-5, -3, -5), center.offset(5, 3, 5))) {
			BlockState state = level.getBlockState(pos);
			if (harvest && state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state)) {
				level.destroyBlock(pos, true, player);
				changed++;
				continue;
			}
			if (state.getBlock() instanceof BonemealableBlock bonemeal) {
				if (bonemeal.isValidBonemealTarget(level, pos, state)) {
					if (level.random.nextInt(chance) == 0
							&& bonemeal.isBonemealSuccess(level, level.random, pos, state)) {
						bonemeal.performBonemeal((ServerLevel) level, level.random, pos, state);
						level.levelEvent(net.minecraft.world.level.block.LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH,
								pos, 0);
						changed++;
					}
				}
				continue;
			}
			if (!grewWater && level.random.nextInt(net.minecraft.world.level.block.Block.UPDATE_LIMIT) == 0
					&& net.minecraft.world.item.BoneMealItem.growWaterPlant(ItemStack.EMPTY, level, pos, null)) {
				grewWater = true;
				changed++;
			}
		}
		return changed;
	}

	/** Original pedestal behaviour: randomly grow the crops inside the bounds. */
	public static int pedestalEffect(net.minecraft.server.level.ServerLevel level, net.minecraft.world.phys.AABB bounds) {
		int grown = 0;
		for (net.minecraft.core.BlockPos cursor : net.minecraft.core.BlockPos.betweenClosed(
				net.minecraft.core.BlockPos.containing(bounds.minX, bounds.minY, bounds.minZ),
				net.minecraft.core.BlockPos.containing(bounds.maxX, bounds.maxY, bounds.maxZ))) {
			net.minecraft.core.BlockPos pos = cursor.immutable();
			net.minecraft.world.level.block.state.BlockState state = level.getBlockState(pos);
			if (!state.isRandomlyTicking()) {
				continue;
			}
			for (int i = 0; i < 8; i++) {
				state.randomTick(level, pos, level.random);
			}
			grown++;
		}
		return grown;
	}

	public static int harvest(ServerPlayer player) {
		return growAndHarvest(player, true);
	}

}
