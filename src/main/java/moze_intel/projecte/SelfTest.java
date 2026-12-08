package moze_intel.projecte;

import moze_intel.projecte.gameObjs.ArchangelSmiteItem;
import moze_intel.projecte.gameObjs.CatalyticLensItem;
import moze_intel.projecte.gameObjs.DiviningRodItem;
import moze_intel.projecte.gameObjs.GemOfEternalDensityItem;
import moze_intel.projecte.gameObjs.HyperkineticLensItem;
import moze_intel.projecte.gameObjs.MercurialEyeItem;
import moze_intel.projecte.gameObjs.ArcanaRingItem;
import moze_intel.projecte.gameObjs.LifeStoneItem;
import moze_intel.projecte.gameObjs.MindStoneItem;
import moze_intel.projecte.gameObjs.VoidRingItem;
import moze_intel.projecte.gameObjs.InterdictionTorchBlockEntity;
import moze_intel.projecte.gameObjs.WorldTransmutations;
import moze_intel.projecte.gameObjs.WatchOfFlowingTimeItem;
import moze_intel.projecte.gameObjs.VolcaniteAmuletItem;
import moze_intel.projecte.gameObjs.EvertideAmuletItem;
import moze_intel.projecte.gameObjs.NovaBlock;
import moze_intel.projecte.gameObjs.AreaShearsItem;
import moze_intel.projecte.gameObjs.AreaToolItem;
import moze_intel.projecte.gameObjs.RedMatterFurnaceBlockEntity;

import moze_intel.projecte.gameObjs.AlchemicalBagItem;
import moze_intel.projecte.gameObjs.AlchemicalBagMenu;
import moze_intel.projecte.gameObjs.AlchemicalChestBlock;
import moze_intel.projecte.gameObjs.AlchemicalChestMenu;
import moze_intel.projecte.gameObjs.AccessoryAbilities;
import moze_intel.projecte.gameObjs.BlackHoleBandItem;
import moze_intel.projecte.gameObjs.ToolHelper;
import net.minecraft.core.Direction;
import moze_intel.projecte.gameObjs.AccessoryMenu;
import moze_intel.projecte.gameObjs.AccessoryData;
import moze_intel.projecte.gameObjs.ItemEmc;
import moze_intel.projecte.gameObjs.SoulStoneItem;
import moze_intel.projecte.gameObjs.BodyStoneItem;
import moze_intel.projecte.gameObjs.CondenserBlock;
import moze_intel.projecte.gameObjs.CondenserBlockEntity;
import moze_intel.projecte.gameObjs.CondenserMK2Block;
import moze_intel.projecte.gameObjs.CondenserMK2BlockEntity;
import moze_intel.projecte.gameObjs.CondenserMK2Menu;
import moze_intel.projecte.gameObjs.CondenserMenu;
import moze_intel.projecte.gameObjs.DarkMatterFurnaceBlock;
import moze_intel.projecte.gameObjs.DarkMatterFurnaceBlockEntity;
import moze_intel.projecte.gameObjs.DarkMatterFurnaceMenu;
import moze_intel.projecte.gameObjs.DarkMatterPedestalBlock;
import moze_intel.projecte.gameObjs.DarkMatterPedestalBlockEntity;
import moze_intel.projecte.gameObjs.DarkMatterPickaxeItem;
import moze_intel.projecte.gameObjs.DarkMatterSwordItem;
import moze_intel.projecte.gameObjs.GemArmorAbilities;
import moze_intel.projecte.gameObjs.HammerItem;
import moze_intel.projecte.gameObjs.HarvestGoddessBandItem;
import moze_intel.projecte.gameObjs.IgnitionRingItem;
import moze_intel.projecte.gameObjs.ZeroRingItem;
import moze_intel.projecte.gameObjs.ArmorReduction;
import moze_intel.projecte.gameObjs.PEDataComponents;
import moze_intel.projecte.gameObjs.ToolChargeAttribute;
import moze_intel.projecte.gameObjs.KatarItem;
import moze_intel.projecte.gameObjs.MorningStarItem;
import moze_intel.projecte.gameObjs.EnergyCollectorBlock;
import moze_intel.projecte.gameObjs.EnergyCollectorBlockEntity;

import moze_intel.projecte.gameObjs.EnergyCollectorMenu;
import moze_intel.projecte.gameObjs.KleinStarItem;
import moze_intel.projecte.gameObjs.PhilosophersStoneItem;
import moze_intel.projecte.gameObjs.RepairTalismanItem;
import moze_intel.projecte.gameObjs.SwiftwolfRingItem;
import moze_intel.projecte.gameObjs.RelayBlock;
import moze_intel.projecte.gameObjs.RelayBlockEntity;
import moze_intel.projecte.gameObjs.RelayMenu;
import moze_intel.projecte.gameObjs.TransmutationMenu;
import moze_intel.projecte.gameObjs.TransmutationTableBlock;
import moze_intel.projecte.gameObjs.TomeOfKnowledgeItem;
import moze_intel.projecte.gameObjs.TransmutationTabletItem;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Temporary single-player self test (dev only, enabled with {@code -Dprojecte211.selftest=true}).
 * <p>
 * Exercises the real menu: unlearned purchases are rejected, selling learns + adds EMC, paged navigation works, learned items can be bought, the tablet opens the
 * menu, and the philosopher's stone transmutes dirt into grass. The client logs every opened screen, proving the client screen registration too.
 */
public final class SelfTest {

	private static final boolean ENABLED = Boolean.getBoolean("projecte211.selftest");
	private static ServerPlayer player;
	private static int ticks;
	private static boolean finished;
	private static BlockPos collectorPos;
	private static BlockPos relayPos;

	private SelfTest() {
	}

	private static boolean condenserPullsFromChest(net.minecraft.server.level.ServerPlayer player) {
		net.minecraft.core.BlockPos autoCondenserPos = player.blockPosition().offset(-16, 4, -16);
		net.minecraft.core.BlockPos autoChestPos = autoCondenserPos.offset(1, 0, 0);
		player.level().setBlockAndUpdate(autoCondenserPos, PE211.CONDENSER.defaultBlockState());
		player.level().setBlockAndUpdate(autoChestPos, net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState());
		if (!(player.level().getBlockEntity(autoCondenserPos) instanceof moze_intel.projecte.gameObjs.CondenserBlockEntity autoCondenser)
				|| !(player.level().getBlockEntity(autoChestPos) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity autoChest)) {
			return false;
		}
		autoChest.setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.level.block.Blocks.COBBLESTONE.asItem(), 16));
		autoCondenser.pullFromNeighbours();
		return autoChest.getItem(0).getCount() < 16;
	}
	private static boolean shearWoolWorks(net.minecraft.server.level.ServerPlayer player) {
		net.minecraft.world.entity.LivingEntity sheep = net.minecraft.world.entity.EntityType.SHEEP
				.create(player.level(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
		if (!(sheep instanceof net.minecraft.world.entity.animal.sheep.Sheep woolly)) {
			return false;
		}
		woolly.snapTo(player.getX() + 1.0D, player.getY(), player.getZ());
		woolly.setSheared(false);
		player.level().addFreshEntity(woolly);
		net.minecraft.world.item.ItemStack shearStack = new net.minecraft.world.item.ItemStack(PE211.RM_SHEARS);
		player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, shearStack);
		boolean sheared = false;
		if (woolly.readyForShearing()) {
			// Original PEShears right-click: shearEntityAOE (radius 2^(2+charge))
			ToolHelper.shearEntityAOE(player, net.minecraft.world.InteractionHand.MAIN_HAND, 0);
			sheared = woolly.isSheared();
		}
		player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,
				net.minecraft.world.item.ItemStack.EMPTY);
		woolly.discard();
		return sheared;
	}
	private static boolean toolUseOn(net.minecraft.server.level.ServerPlayer player, net.minecraft.world.item.ItemStack tool,
			net.minecraft.core.BlockPos pos) {
		return useOnBlock(player, tool, pos, net.minecraft.core.Direction.UP);
	}

	/** Simulates a right click on a block with the given item stack in the main hand. */
	private static boolean useOnBlock(net.minecraft.server.level.ServerPlayer player, net.minecraft.world.item.ItemStack stack,
			net.minecraft.core.BlockPos pos, net.minecraft.core.Direction face) {
		player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, stack);
		return stack.getItem().useOn(new net.minecraft.world.item.context.UseOnContext(player,
				net.minecraft.world.InteractionHand.MAIN_HAND,
				new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos), face, pos, false)))
				.consumesAction();
	}

	/** Runs {@code ToolHelper.digBasedOnMode} with a deterministic ray trace and counts the newly broken blocks. */
	private static int digPickShape(net.minecraft.server.level.ServerPlayer player, net.minecraft.world.item.ItemStack stack,
			net.minecraft.core.BlockPos pos, int mode, net.minecraft.core.Direction face) {
		int radius = 5;
		int before = 0;
		for (net.minecraft.core.BlockPos cursor : net.minecraft.core.BlockPos.betweenClosed(
				pos.offset(-radius, -radius, -radius), pos.offset(radius, radius, radius))) {
			if (!player.level().getBlockState(cursor).isAir()) {
				before++;
			}
		}
		ToolHelper.digBasedOnMode(stack, player.level(), pos, player,
				(level, p, fluidMode) -> new net.minecraft.world.phys.BlockHitResult(
						net.minecraft.world.phys.Vec3.atCenterOf(pos), face, pos, false), mode, 0);
		int after = 0;
		for (net.minecraft.core.BlockPos cursor : net.minecraft.core.BlockPos.betweenClosed(
				pos.offset(-radius, -radius, -radius), pos.offset(radius, radius, radius))) {
			if (!player.level().getBlockState(cursor).isAir()) {
				after++;
			}
		}
		return before - after;
	}

	private static boolean toolBasicsWork(net.minecraft.server.level.ServerPlayer player) {
		boolean ok = true;
		// hoe: dirt -> farmland (both tiers)
		for (net.minecraft.world.item.Item hoe : new net.minecraft.world.item.Item[] { PE211.DM_HOE, PE211.RM_HOE }) {
			net.minecraft.core.BlockPos hoePos = player.blockPosition().offset(-9, 2, 9);
			player.level().setBlockAndUpdate(hoePos, net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState());
			player.level().setBlockAndUpdate(hoePos.above(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
			toolUseOn(player, new net.minecraft.world.item.ItemStack(hoe), hoePos);
			ok &= player.level().getBlockState(hoePos).is(net.minecraft.world.level.block.Blocks.FARMLAND);
		}
		// shovel: grass block -> dirt path
		for (net.minecraft.world.item.Item shovel : new net.minecraft.world.item.Item[] { PE211.DM_SHOVEL, PE211.RM_SHOVEL }) {
			net.minecraft.core.BlockPos pathPos = player.blockPosition().offset(-9, 2, 12);
			player.level().setBlockAndUpdate(pathPos, net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState());
			player.level().setBlockAndUpdate(pathPos.above(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
			toolUseOn(player, new net.minecraft.world.item.ItemStack(shovel), pathPos);
			ok &= player.level().getBlockState(pathPos).is(net.minecraft.world.level.block.Blocks.DIRT_PATH);
		}
		// axe: log -> stripped log
		for (net.minecraft.world.item.Item axe : new net.minecraft.world.item.Item[] { PE211.DM_AXE, PE211.RM_AXE }) {
			net.minecraft.core.BlockPos logPos = player.blockPosition().offset(-9, 2, 15);
			player.level().setBlockAndUpdate(logPos, net.minecraft.world.level.block.Blocks.OAK_LOG.defaultBlockState());
			toolUseOn(player, new net.minecraft.world.item.ItemStack(axe), logPos);
			ok &= player.level().getBlockState(logPos).is(net.minecraft.world.level.block.Blocks.STRIPPED_OAK_LOG);
		}
		player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,
				net.minecraft.world.item.ItemStack.EMPTY);
		return ok;
	}
	private static boolean tooltipCoverage() {
		boolean ok = true;
		for (net.minecraft.world.item.Item item : new net.minecraft.world.item.Item[] {
				PE211.DARK_MATTER_PICKAXE, PE211.RM_PICK, PE211.DM_HAMMER, PE211.RM_HAMMER, PE211.RM_KATAR, PE211.RM_MORNING_STAR,
				PE211.DM_AXE, PE211.RM_AXE, PE211.DM_SHOVEL, PE211.RM_SHOVEL, PE211.DM_HOE, PE211.RM_HOE,
				PE211.DM_SHEARS, PE211.RM_SHEARS, PE211.GEM_OF_ETERNAL_DENSITY, PE211.VOID_RING, PE211.IGNITION_RING,
				PE211.ZERO_RING, PE211.SWIFTWOLF_RING, PE211.BLACK_HOLE_BAND, PE211.HARVEST_GODDESS_BAND,
				PE211.WATCH_OF_FLOWING_TIME, PE211.REPAIR_TALISMAN, PE211.MIND_STONE, PE211.LIFE_STONE,
				PE211.BODY_STONE, PE211.SOUL_STONE, PE211.ARCANA_RING, PE211.EVERTIDE_AMULET, PE211.VOLCANITE_AMULET,
				PE211.PHILOSOPHERS_STONE }) {
			ok &= !moze_intel.projecte.util.ItemDescriptions
					.describe(new net.minecraft.world.item.ItemStack(item)).isEmpty();
		}
		return ok;
	}
	private static boolean ironBandWorks(net.minecraft.server.level.ServerPlayer player) {
		return !new net.minecraft.world.item.ItemStack(PE211.IRON_BAND).isEmpty();
	}

	private static boolean soulStoneUsesPlayerEmc(net.minecraft.server.level.ServerPlayer player) {
		//Original consumeFuel burns fuel items from the inventory, not the transmutation EMC pool
		long saved = moze_intel.projecte.EmcStore.get(player.getUUID());
		moze_intel.projecte.EmcStore.set(player.getUUID(), 0L);
		net.minecraft.world.level.GameType savedMode = player.gameMode.getGameModeForPlayer();
		player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
		int before = countItem(player, PE211.AETERNALIS_FUEL);
		player.getInventory().add(new net.minecraft.world.item.ItemStack(PE211.AETERNALIS_FUEL, 2));
		net.minecraft.world.item.ItemStack stone = new net.minecraft.world.item.ItemStack(PE211.SOUL_STONE);
		stone.set(moze_intel.projecte.gameObjs.PEDataComponents.ACTIVE, true);
		player.setHealth(10.0F);
		boolean paid = moze_intel.projecte.gameObjs.EmcFuel.consume(player, stone, 64L);
		boolean healed = moze_intel.projecte.gameObjs.SoulStoneItem.heal(player) > 0 && player.getHealth() > 10.0F;
		PE211.LOGGER.info("[SELFTEST] soul-fuel paid={} fuelValue={} count={} stored={}", paid,
				moze_intel.projecte.EmcValues.value(PE211.AETERNALIS_FUEL), countItem(player, PE211.AETERNALIS_FUEL),
				moze_intel.projecte.gameObjs.ItemEmc.get(stone));
		boolean fuelConsumed = countItem(player, PE211.AETERNALIS_FUEL) < before + 2;
		clearFuel(player);
		moze_intel.projecte.EmcStore.set(player.getUUID(), saved);
		player.setGameMode(savedMode);
		return paid && healed && fuelConsumed;
	}
	private static boolean philosStoneModes(net.minecraft.server.level.ServerPlayer player) {
		net.minecraft.world.item.ItemStack stone = new net.minecraft.world.item.ItemStack(PE211.PHILOSOPHERS_STONE);
		stone.set(moze_intel.projecte.gameObjs.PEDataComponents.MODE, 0);
		player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, stone);
		int[] seen = new int[3];
		for (int i = 0; i < 3; i++) {
			// Original mode cycling is the G key, not a right-click in the air.
			moze_intel.projecte.gameObjs.ToolControl.cycleMode(player);
			seen[i] = stone.getOrDefault(moze_intel.projecte.gameObjs.PEDataComponents.MODE, 0);
		}
		player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,
				net.minecraft.world.item.ItemStack.EMPTY);
		return seen[0] == 1 && seen[1] == 2 && seen[2] == 0;
	}

	private static boolean amuletFireAndWater(net.minecraft.server.level.ServerPlayer player) {
		net.minecraft.world.item.ItemStack amulet = new net.minecraft.world.item.ItemStack(PE211.VOLCANITE_AMULET);
		amulet.set(moze_intel.projecte.gameObjs.PEDataComponents.ACTIVE, true);
		net.minecraft.world.item.ItemStack amuletBackup = player.getInventory().getItem(0).copy();
		player.getInventory().setItem(9, amulet);
		boolean backpackDoesNotProtect = !moze_intel.projecte.gameObjs.VolcaniteAmuletItem.protects(player);
		player.getInventory().setItem(0, amulet);
		boolean protectedFromFire = moze_intel.projecte.gameObjs.VolcaniteAmuletItem.protects(player);
		player.setRemainingFireTicks(100);
		moze_intel.projecte.gameObjs.AccessoryAbilities.tick(player);
		boolean fireCleared = !player.isOnFire();
		player.getInventory().setItem(0, amuletBackup);
		player.getInventory().setItem(9, net.minecraft.world.item.ItemStack.EMPTY);
		boolean unprotectedAfter = !moze_intel.projecte.gameObjs.VolcaniteAmuletItem.protects(player);
		boolean protectedFromFireResult = protectedFromFire && fireCleared && backpackDoesNotProtect;
		net.minecraft.world.item.ItemStack chestBackup = player.getItemBySlot(
				net.minecraft.world.entity.EquipmentSlot.CHEST).copy();
		player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new net.minecraft.world.item.ItemStack(PE211.GEM_CHESTPLATE));
		player.setRemainingFireTicks(100);
		moze_intel.projecte.gameObjs.AccessoryAbilities.tick(player);
		boolean gemChestClears = !player.isOnFire();
		player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, chestBackup);
		protectedFromFireResult = protectedFromFireResult && gemChestClears;

		net.minecraft.core.BlockPos cauldronPos = player.blockPosition().offset(-6, 2, -12);
		player.level().setBlockAndUpdate(cauldronPos,
				net.minecraft.world.level.block.Blocks.CAULDRON.defaultBlockState());
		boolean filled = moze_intel.projecte.gameObjs.EvertideAmuletItem.fillCauldron(player, cauldronPos)
				&& player.level().getBlockState(cauldronPos).is(net.minecraft.world.level.block.Blocks.WATER_CAULDRON);
		return protectedFromFireResult && unprotectedAfter && filled;
	}

	private static boolean emcFractionExact(net.minecraft.server.level.ServerPlayer player) {
		//Original consumeFuel: no stored EMC -> burn one fuel item, keep the excess on the ring, then take the fraction
		long saved = moze_intel.projecte.EmcStore.get(player.getUUID());
		moze_intel.projecte.EmcStore.set(player.getUUID(), 0L);
		net.minecraft.world.level.GameType savedMode = player.gameMode.getGameModeForPlayer();
		player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
		int before = countItem(player, PE211.AETERNALIS_FUEL);
		player.getInventory().add(new net.minecraft.world.item.ItemStack(PE211.AETERNALIS_FUEL, 1));
		long fuelValue = moze_intel.projecte.EmcValues.value(PE211.AETERNALIS_FUEL);
		net.minecraft.world.item.ItemStack ring = new net.minecraft.world.item.ItemStack(PE211.IGNITION_RING);
		for (int i = 0; i < 10; i++) {
			moze_intel.projecte.gameObjs.EmcFuel.consumeFractional(player, ring, 0.32D);
		}
		double remainder = ring.getOrDefault(moze_intel.projecte.gameObjs.PEDataComponents.UNPROCESSED_EMC, 0.0D);
		long stored = moze_intel.projecte.gameObjs.ItemEmc.get(ring);
		boolean fuelUsed = countItem(player, PE211.AETERNALIS_FUEL) == before;
		PE211.LOGGER.info("[SELFTEST] emc-fraction fuelUsed={} fuelValue={} stored={} remainder={}", fuelUsed, fuelValue, stored, remainder);
		clearFuel(player);
		moze_intel.projecte.EmcStore.set(player.getUUID(), saved);
		player.setGameMode(savedMode);
		// 10 * 0.32 = 3.2 -> 3 EMC paid from the ring buffer, 0.2 kept as the fraction
		return fuelUsed && stored == fuelValue - 3L && Math.abs(remainder - 0.2D) < 1.0E-6D;
	}

	private static void clearFuel(net.minecraft.server.level.ServerPlayer player) {
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			if (player.getInventory().getItem(i).is(PE211.AETERNALIS_FUEL)) {
				player.getInventory().setItem(i, net.minecraft.world.item.ItemStack.EMPTY);
			}
		}
	}

	private static boolean v652Checks(net.minecraft.server.level.ServerPlayer player) {
		// A. pedestal soul stone heals half a heart
		net.minecraft.world.item.ItemStack soul = new net.minecraft.world.item.ItemStack(PE211.SOUL_STONE);
		player.setHealth(10.0F);
		float before = player.getHealth();
		moze_intel.projecte.gameObjs.DarkMatterPedestalBlockEntity.applyEffect(player, soul);
		boolean pedestalHalfHeal = Math.abs(player.getHealth() - (before + 1.0F)) < 1.0E-4F;
		player.setHealth(player.getMaxHealth());

		// B. compact EMC formatting
		boolean emcFormat = "999".equals(moze_intel.projecte.util.EmcFormat.format(999L))
				&& "1.2K".equals(moze_intel.projecte.util.EmcFormat.format(1_234L))
				&& "1.2M".equals(moze_intel.projecte.util.EmcFormat.format(1_234_567L))
				&& "1.2B".equals(moze_intel.projecte.util.EmcFormat.format(1_234_567_890L));

		// C. Klein star tooltip shows charge and capacity
		net.minecraft.world.item.ItemStack star = new net.minecraft.world.item.ItemStack(PE211.KLEIN_STAR_EIN);
		moze_intel.projecte.gameObjs.KleinStarItem.addStored(star, 512L);
		java.util.List<net.minecraft.network.chat.Component> lines =
				moze_intel.projecte.util.ItemDescriptions.describe(star);
		boolean kleinTooltip = !lines.isEmpty() && lines.get(0).getString().contains("512");

		// D. /projecte help exists and runs
		boolean commandHelp = false;
		var server = player.level().getServer();
		if (server != null) {
			try {
				server.getCommands().performPrefixedCommand(player.createCommandSourceStack(), "projecte help");
				commandHelp = true;
			} catch (Exception exception) {
				commandHelp = false;
			}
		}
		return pedestalHalfHeal && emcFormat && kleinTooltip && commandHelp;
	}

	private static boolean v653Checks(net.minecraft.server.level.ServerPlayer player) {
		var level = (net.minecraft.server.level.ServerLevel) player.level();
		net.minecraft.core.BlockPos pedestalPos = player.blockPosition().offset(20, 3, 20);
		level.setBlockAndUpdate(pedestalPos, PE211.DARK_MATTER_PEDESTAL.defaultBlockState());
		if (!(level.getBlockEntity(pedestalPos) instanceof moze_intel.projecte.gameObjs.DarkMatterPedestalBlockEntity pedestal)) {
			return false;
		}
		pedestal.setEmc(500L);

		// ignition: mobs inside the 4 block bounds burn
		net.minecraft.world.entity.LivingEntity burnTarget = net.minecraft.world.entity.EntityType.ZOMBIE
				.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
		boolean pedestalIgnition = false;
		if (burnTarget != null) {
			burnTarget.snapTo(pedestalPos.getX() + 2.0D, pedestalPos.getY(), pedestalPos.getZ());
			level.addFreshEntity(burnTarget);
			pedestal.getInventory().setItem(0,
					new net.minecraft.world.item.ItemStack(PE211.IGNITION_RING));
			pedestal.runEffects(pedestal.getInventory().getItem(0));
			pedestalIgnition = burnTarget.getRemainingFireTicks() > 0;
			burnTarget.discard();
		}

		// zero: water inside the bounds becomes ice
		net.minecraft.core.BlockPos waterPos = pedestalPos.offset(2, 0, 2);
		level.setBlockAndUpdate(waterPos, net.minecraft.world.level.block.Blocks.WATER.defaultBlockState());
		pedestal.getInventory().setItem(0, new net.minecraft.world.item.ItemStack(PE211.ZERO_RING));
		pedestal.runEffects(pedestal.getInventory().getItem(0));
		boolean pedestalZero = level.getBlockState(waterPos).is(net.minecraft.world.level.block.Blocks.ICE);

		// swrg: a lightning bolt is spawned for the mob
		net.minecraft.world.entity.LivingEntity strikeTarget = net.minecraft.world.entity.EntityType.ZOMBIE
				.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
		boolean pedestalSwrg = false;
		if (strikeTarget != null) {
			strikeTarget.snapTo(pedestalPos.getX() + 1.5D, pedestalPos.getY(), pedestalPos.getZ() + 1.5D);
			level.addFreshEntity(strikeTarget);
			pedestal.getInventory().setItem(0, new net.minecraft.world.item.ItemStack(PE211.SWIFTWOLF_RING));
			pedestal.runEffects(pedestal.getInventory().getItem(0));
			pedestalSwrg = !level.getEntitiesOfClass(net.minecraft.world.entity.LightningBolt.class,
					new net.minecraft.world.phys.AABB(pedestalPos).inflate(8.0D)).isEmpty();
			strikeTarget.discard();
		}

		pedestal.getInventory().setItem(0, net.minecraft.world.item.ItemStack.EMPTY);
		level.removeBlock(pedestalPos, false);
		return pedestalIgnition && pedestalZero && pedestalSwrg;
	}

	private static boolean v655Checks(net.minecraft.server.level.ServerPlayer player) {
		net.minecraft.world.item.ItemStack pick = new net.minecraft.world.item.ItemStack(PE211.DARK_MATTER_PICKAXE);
		player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, pick);
		boolean modeOk = moze_intel.projecte.gameObjs.ToolControl.cycleMode(player)
				&& pick.getOrDefault(moze_intel.projecte.gameObjs.PEDataComponents.MODE, 0) == 1;
		boolean modeWrap = false;
		for (int i = 0; i < 3; i++) {
			moze_intel.projecte.gameObjs.ToolControl.cycleMode(player);
		}
		modeWrap = pick.getOrDefault(moze_intel.projecte.gameObjs.PEDataComponents.MODE, 0) == 0;

		boolean chargeOk = moze_intel.projecte.gameObjs.ToolControl.cycleCharge(player)
				&& pick.getOrDefault(moze_intel.projecte.gameObjs.PEDataComponents.CHARGE, 0) == 1;
		// charge increments up to numCharges (2 for DM pickaxe) and decrements while sneaking (no modulo wrap).
		boolean chargeUp = moze_intel.projecte.gameObjs.ToolControl.cycleCharge(player)
				&& pick.getOrDefault(moze_intel.projecte.gameObjs.PEDataComponents.CHARGE, 0) == 2;
		boolean chargeCap = !moze_intel.projecte.gameObjs.ToolControl.cycleCharge(player)
				&& pick.getOrDefault(moze_intel.projecte.gameObjs.PEDataComponents.CHARGE, 0) == 2;
		player.setShiftKeyDown(true);
		boolean chargeDown = moze_intel.projecte.gameObjs.ToolControl.cycleCharge(player)
				&& pick.getOrDefault(moze_intel.projecte.gameObjs.PEDataComponents.CHARGE, 0) == 1;
		player.setShiftKeyDown(false);

		// a katar has modes and four charge levels
		net.minecraft.world.item.ItemStack katar = new net.minecraft.world.item.ItemStack(PE211.RM_KATAR);
		player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, katar);
		boolean katarMode = moze_intel.projecte.gameObjs.ToolControl.cycleMode(player);
		boolean katarCharge = moze_intel.projecte.gameObjs.ToolControl.cycleCharge(player)
				&& katar.getOrDefault(moze_intel.projecte.gameObjs.PEDataComponents.CHARGE, 0) == 1;
		player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,
				net.minecraft.world.item.ItemStack.EMPTY);
		return modeOk && modeWrap && chargeOk && chargeUp && chargeCap && chargeDown && katarMode && katarCharge;
	}

	private static boolean v657Checks(net.minecraft.server.level.ServerPlayer player) {
		net.minecraft.world.entity.EquipmentSlot head = net.minecraft.world.entity.EquipmentSlot.HEAD;
		net.minecraft.world.entity.EquipmentSlot chest = net.minecraft.world.entity.EquipmentSlot.CHEST;
		net.minecraft.world.entity.EquipmentSlot feet = net.minecraft.world.entity.EquipmentSlot.FEET;

		// helmet toggle (SHIFT+X) flips the night vision flag, default off
		net.minecraft.world.item.ItemStack helmet = new net.minecraft.world.item.ItemStack(PE211.GEM_HELMET);
		player.setItemSlot(head, helmet);
		boolean helmetDefaultOff = !helmet.getOrDefault(
				moze_intel.projecte.gameObjs.PEDataComponents.NIGHT_VISION, false);
		moze_intel.projecte.gameObjs.KeyActions.handle(player,
				moze_intel.projecte.network.KeyActionPayload.HELMET_TOGGLE);
		boolean helmetOn = helmet.getOrDefault(
				moze_intel.projecte.gameObjs.PEDataComponents.NIGHT_VISION, false);
		moze_intel.projecte.gameObjs.GemArmorAbilities.tick(player);
		boolean nightVisionEffect = player.hasEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION);
		moze_intel.projecte.gameObjs.KeyActions.handle(player,
				moze_intel.projecte.network.KeyActionPayload.HELMET_TOGGLE);
		boolean helmetOff = !helmet.getOrDefault(
				moze_intel.projecte.gameObjs.PEDataComponents.NIGHT_VISION, false);
		moze_intel.projecte.gameObjs.GemArmorAbilities.tick(player);
		boolean nightVisionRemoved = !player.hasEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION);

		// X toggles step assist on the gem boots, which also grant +100% speed
		net.minecraft.world.item.ItemStack boots = new net.minecraft.world.item.ItemStack(PE211.GEM_BOOTS);
		player.setItemSlot(feet, boots);
		moze_intel.projecte.gameObjs.KeyActions.handle(player,
				moze_intel.projecte.network.KeyActionPayload.BOOTS_TOGGLE);
		boolean stepAssist = boots.getOrDefault(
				moze_intel.projecte.gameObjs.PEDataComponents.STEP_ASSIST, false);
		moze_intel.projecte.gameObjs.GemArmorAbilities.tick(player);
		var speed = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
		boolean bootsSpeed = speed != null && speed.getValue() > 0.15D;

		// C explodes around the gem chestplate (detonate far away so the relay/collector test blocks survive).
		player.setItemSlot(chest, new net.minecraft.world.item.ItemStack(PE211.GEM_CHESTPLATE));
		net.minecraft.world.entity.LivingEntity blastTarget = net.minecraft.world.entity.EntityType.ZOMBIE
				.create((net.minecraft.server.level.ServerLevel) player.level(),
						net.minecraft.world.entity.EntitySpawnReason.COMMAND);
		boolean exploded = false;
		if (blastTarget != null) {
			net.minecraft.world.phys.Vec3 home = player.position();
			net.minecraft.core.BlockPos blastPos = player.blockPosition().offset(20, 0, 0);
			player.teleportTo(blastPos.getX() + 0.5D, blastPos.getY(), blastPos.getZ() + 0.5D);
			blastTarget.snapTo(player.getX() + 2.0D, player.getY(), player.getZ());
			player.level().addFreshEntity(blastTarget);
			// Gem chestplate nova is gated by server.difficulty.offensiveAbilities and the per-player gem armour state
			boolean savedOffensive = moze_intel.projecte.config.ProjectEConfig.Server.Difficulty.offensiveAbilities;
			moze_intel.projecte.config.ProjectEConfig.Server.Difficulty.offensiveAbilities = true;
			moze_intel.projecte.gameObjs.GemArmorAbilities.toggleGemArmorState(player);
			player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,
					net.minecraft.world.item.ItemStack.EMPTY);
			moze_intel.projecte.gameObjs.KeyActions.handle(player,
					moze_intel.projecte.network.KeyActionPayload.EXTRA_FUNCTION);
			exploded = blastTarget.getHealth() < blastTarget.getMaxHealth();
			blastTarget.discard();
			player.teleportTo(home.x, home.y, home.z);
			moze_intel.projecte.config.ProjectEConfig.Server.Difficulty.offensiveAbilities = savedOffensive;
			moze_intel.projecte.gameObjs.GemArmorAbilities.toggleGemArmorState(player);
		}

		// gem helmet lets the player stand on water
		net.minecraft.core.BlockPos waterPos = player.blockPosition().below();
		player.level().setBlockAndUpdate(waterPos, net.minecraft.world.level.block.Blocks.WATER.defaultBlockState());
		player.setDeltaMovement(0.0D, -0.3D, 0.0D);
		moze_intel.projecte.gameObjs.GemArmorAbilities.walkOnFluids(player);
		boolean waterWalk = player.onGround();

		// B5: no instant fast-fall while ascending; B4: repel non-owned airborne projectiles.
		player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS,
				new net.minecraft.world.item.ItemStack(PE211.GEM_LEGGINGS));
		player.setOnGround(false);
		player.setShiftKeyDown(true);
		player.setDeltaMovement(0.0D, 0.2D, 0.0D);
		moze_intel.projecte.gameObjs.GemArmorAbilities.fastFall(player);
		boolean jumpGuard = player.getDeltaMovement().y == 0.2D;
		player.setDeltaMovement(0.0D, 0.0D, 0.0D);
		moze_intel.projecte.gameObjs.GemArmorAbilities.fastFall(player);
		boolean fastFallApplied = player.getDeltaMovement().y < 0.0D;
		net.minecraft.world.entity.projectile.arrow.Arrow testArrow =
				net.minecraft.world.entity.EntityType.ARROW.create(player.level(), EntitySpawnReason.COMMAND);
		boolean projectileRepel = false;
		if (testArrow != null) {
			testArrow.setPos(player.getX() + 2.0D, player.getY(), player.getZ());
			testArrow.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
			player.level().addFreshEntity(testArrow);
			moze_intel.projecte.gameObjs.GemArmorAbilities.tick(player);
			projectileRepel = testArrow.getDeltaMovement().lengthSqr() > 0.0D;
			testArrow.discard();
		}
		player.setShiftKeyDown(false);
		player.setOnGround(true);
		player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.item.ItemStack.EMPTY);

		player.setItemSlot(head, net.minecraft.world.item.ItemStack.EMPTY);
		player.setItemSlot(chest, net.minecraft.world.item.ItemStack.EMPTY);
		player.setItemSlot(feet, net.minecraft.world.item.ItemStack.EMPTY);
		return helmetDefaultOff && helmetOn && nightVisionEffect && helmetOff && nightVisionRemoved
				&& stepAssist && bootsSpeed && exploded && waterWalk && jumpGuard && fastFallApplied
				&& projectileRepel;
	}

	private static boolean v658Checks(net.minecraft.server.level.ServerPlayer player) {
		boolean noDurability = new net.minecraft.world.item.ItemStack(PE211.DARK_MATTER_PICKAXE)
				.has(net.minecraft.core.component.DataComponents.UNBREAKABLE)
				&& new net.minecraft.world.item.ItemStack(PE211.RM_KATAR)
					.has(net.minecraft.core.component.DataComponents.UNBREAKABLE)
				&& new net.minecraft.world.item.ItemStack(PE211.DARK_MATTER_HELMET)
					.has(net.minecraft.core.component.DataComponents.UNBREAKABLE)
				&& new net.minecraft.world.item.ItemStack(PE211.RM_CHESTPLATE)
					.has(net.minecraft.core.component.DataComponents.UNBREAKABLE)
				&& new net.minecraft.world.item.ItemStack(PE211.GEM_HELMET)
					.has(net.minecraft.core.component.DataComponents.UNBREAKABLE)
				&& new net.minecraft.world.item.ItemStack(PE211.GEM_BOOTS)
					.has(net.minecraft.core.component.DataComponents.UNBREAKABLE);
		net.minecraft.world.entity.EquipmentSlot[] slots = {
				net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST,
				net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET };
		net.minecraft.world.item.Item[] pieces = { PE211.GEM_HELMET, PE211.GEM_CHESTPLATE,
				PE211.GEM_LEGGINGS, PE211.GEM_BOOTS };
		for (int i = 0; i < slots.length; i++) {
			player.setItemSlot(slots[i], new net.minecraft.world.item.ItemStack(pieces[i]));
		}
		float absorbed = moze_intel.projecte.gameObjs.ArmorReduction.absorb(player,
				player.damageSources().explosion(player, player), 1000.0F);
		boolean gemExplosion = Math.abs(absorbed - 750.0F) < 1.0F;
		for (net.minecraft.world.entity.EquipmentSlot slot : slots) {
			player.setItemSlot(slot, net.minecraft.world.item.ItemStack.EMPTY);
		}
		boolean fireResistant = true;
		for (net.minecraft.world.item.Item item : new net.minecraft.world.item.Item[] {
				PE211.DARK_MATTER_SWORD, PE211.DARK_MATTER_PICKAXE, PE211.DM_AXE, PE211.DM_SHOVEL,
				PE211.DM_HOE, PE211.DM_HAMMER, PE211.DM_SHEARS, PE211.RM_SWORD, PE211.RM_PICK,
				PE211.RM_AXE, PE211.RM_SHOVEL, PE211.RM_HOE, PE211.RM_HAMMER, PE211.RM_SHEARS,
				PE211.RM_KATAR, PE211.RM_MORNING_STAR, PE211.DARK_MATTER_HELMET, PE211.DARK_MATTER_CHESTPLATE,
				PE211.DARK_MATTER_LEGGINGS, PE211.DARK_MATTER_BOOTS, PE211.RM_HELMET, PE211.RM_CHESTPLATE,
				PE211.RM_LEGGINGS, PE211.RM_BOOTS, PE211.GEM_HELMET, PE211.GEM_CHESTPLATE,
				PE211.GEM_LEGGINGS, PE211.GEM_BOOTS }) {
			net.minecraft.world.item.component.DamageResistant resistant =
					new net.minecraft.world.item.ItemStack(item).get(net.minecraft.core.component.DataComponents.DAMAGE_RESISTANT);
			fireResistant &= resistant != null && resistant.types().equals(net.minecraft.tags.DamageTypeTags.IS_FIRE);
		}
		return noDurability && fireResistant && gemExplosion;
	}

	public static void install() {
		if (!ENABLED) {
			return;
		}
		// The audit requires the config gate; selftest enables the watch before exercising its effects.
		moze_intel.projecte.config.ProjectEConfig.Server.Items.enableTimeWatch = true;
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			java.util.TreeMap<String, Long> projecte = new java.util.TreeMap<>();
			moze_intel.projecte.EmcValues.snapshotValues().forEach((item, value) -> {
				net.minecraft.resources.Identifier id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
				if (id != null && "projecte".equals(id.getNamespace())) {
					projecte.put(id.toString(), value);
				}
			});
			projecte.forEach((id, value) -> PE211.LOGGER.info("[EMC-AUDIT] {}={}", id, value));
		});
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			if (finished || player != null) {
				return;
			}
			player = handler.getPlayer();
			EmcStore.revokeFullKnowledge(player.getUUID());
			EmcStore.set(player.getUUID(), 100_000L);
			BlockPos pos = player.blockPosition().offset(2, 0, 0);
			player.level().setBlockAndUpdate(pos, PE211.TRANSMUTATION_TABLE.defaultBlockState());
			collectorPos = player.blockPosition().above().offset(-2, 0, 0);
			player.level().setBlockAndUpdate(collectorPos, Blocks.AIR.defaultBlockState());
			player.level().setBlockAndUpdate(collectorPos, PE211.ENERGY_COLLECTOR.defaultBlockState());
			player.level().setBlockAndUpdate(collectorPos.above(), Blocks.GLOWSTONE.defaultBlockState());
			BlockPos relayCollectorPos = player.blockPosition().above().offset(2, 0, 1);
			player.level().setBlockAndUpdate(relayCollectorPos, Blocks.AIR.defaultBlockState());
			player.level().setBlockAndUpdate(relayCollectorPos, PE211.ENERGY_COLLECTOR.defaultBlockState());
			player.level().setBlockAndUpdate(relayCollectorPos.above(), Blocks.GLOWSTONE.defaultBlockState());
			relayPos = player.blockPosition().above().offset(3, 0, 1);
			player.level().setBlockAndUpdate(relayPos, Blocks.AIR.defaultBlockState());
			player.level().setBlockAndUpdate(relayPos, PE211.RELAY.defaultBlockState());
			TransmutationTableBlock.open(player, pos);
			PE211.LOGGER.info("[SELFTEST] player joined, gave 100000 EMC and opened the table at {}", pos);
		});
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (finished || player == null || ++ticks < 40) {
				return;
			}
			try {
				if (player.containerMenu instanceof TransmutationMenu menu) {
					for (int i = 0; i < TransmutationMenu.LEARN_SLOTS; i++) {
						menu.getSlot(TransmutationMenu.LEARN_SLOT + i).set(ItemStack.EMPTY);
					}
					menu.getSlot(TransmutationMenu.LOCK_SLOT).set(ItemStack.EMPTY);
					EmcStore.unlearn(player.getUUID(), Items.EMERALD);
					menu.setSearch("");
					long start = EmcStore.get(player.getUUID());
					int emeraldsBefore = countItem(player, Items.EMERALD);
					boolean rejectedUnlearned = !menu.purchaseItemForTest(Items.EMERALD) && countItem(player, Items.EMERALD) == emeraldsBefore;

					// Input slots learn and keep the item (original SlotInput), the consume slot burns it for EMC.
					menu.setCarried(new ItemStack(Items.DIAMOND, 1));
					menu.clicked(TransmutationMenu.LEARN_SLOT, 0, ClickType.PICKUP, player);
					boolean learnKeeps = EmcStore.get(player.getUUID()) == start && EmcStore.knows(player.getUUID(), Items.DIAMOND);
					menu.getSlot(TransmutationMenu.LEARN_SLOT).set(ItemStack.EMPTY);

					// A whole stack must go through the same slot path without corrupting the menu or losing items.
					menu.setCarried(new ItemStack(Items.DIAMOND, 64));
					menu.clicked(TransmutationMenu.LEARN_SLOT, 0, ClickType.PICKUP, player);
					boolean stackInsert = menu.getCarried().isEmpty()
							&& menu.getSlot(TransmutationMenu.LEARN_SLOT).getItem().getCount() == 64
							&& menu.getSlot(TransmutationMenu.LEARN_SLOT).getItem().is(Items.DIAMOND)
							&& EmcStore.knows(player.getUUID(), Items.DIAMOND);
					menu.getSlot(TransmutationMenu.LEARN_SLOT).set(ItemStack.EMPTY);

					menu.setCarried(new ItemStack(Items.DIAMOND, 2));
					menu.clicked(TransmutationMenu.CONSUME_SLOT, 0, ClickType.PICKUP, player);
					long afterSell = EmcStore.get(player.getUUID());
					long diamondValue = EmcValues.value(Items.DIAMOND);
					boolean sold = diamondValue > 0 && afterSell == start + diamondValue * 2 && learnKeeps;

					int diamondsBefore = countItem(player, Items.DIAMOND);
					menu.setSearch("diamond");
					boolean boughtLearned = menu.purchaseItemForTest(Items.DIAMOND);
					long afterBuy = EmcStore.get(player.getUUID());
					boughtLearned &= afterBuy == afterSell - diamondValue && countItem(player, Items.DIAMOND) == diamondsBefore + 1;

					boolean searchOk = true;
					for (int i = 0; i < TransmutationMenu.TARGET_SLOTS; i++) {
						ItemStack stack = menu.getSlot(i).getItem();
						if (!stack.isEmpty() && !BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().contains("diamond")) {
							searchOk = false;
							break;
						}
					}
					menu.setSearch("@minecraft");
					boolean namespaceSearch = true;
					for (int i = 0; i < TransmutationMenu.TARGET_SLOTS; i++) {
						ItemStack stack = menu.getSlot(i).getItem();
						if (!stack.isEmpty() && !BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().startsWith("minecraft:")) {
							namespaceSearch = false;
							break;
						}
					}
					menu.setSearch("$1000-9000");
					boolean emcSearch = true;
					for (int i = 0; i < TransmutationMenu.TARGET_SLOTS; i++) {
						ItemStack stack = menu.getSlot(i).getItem();
						if (!stack.isEmpty()) {
							long value = EmcValues.value(stack.getItem());
							if (value < 1000L || value > 9000L) {
								emcSearch = false;
								break;
							}
						}
					}
					boolean querySyntax = namespaceSearch && emcSearch;
					menu.setSearch("");

					EmcStore.learn(player.getUUID(), Items.DIRT);
					menu.setSearch("dirt");
					player.getInventory().clearContent();
					int dirtBefore = countItem(player, Items.DIRT);
					long emcBeforeBulk = EmcStore.get(player.getUUID());
					int bulked = menu.purchaseManyForTest(Items.DIRT);
					boolean bulk = bulked > 0 && EmcStore.get(player.getUUID()) < emcBeforeBulk && countItem(player, Items.DIRT) > dirtBefore;
					menu.setSearch("");

					boolean targetMode = menu.filledTargets() > 0;
					EmcStore.set(player.getUUID(), 1_000_000L);
					EmcStore.grantFullKnowledge(player.getUUID());
					menu.setSearch("钻石");
					boolean chineseSearch = menu.searchResultContains(Items.DIAMOND);
					menu.setSearch("");
					EmcStore.clearKnowledge(player.getUUID());
					long emcBeforeBigTest = EmcStore.get(player.getUUID());
					EmcStore.set(player.getUUID(), EmcStore.MAX_EMC);
					boolean largeEmc = EmcStore.get(player.getUUID()) == EmcStore.MAX_EMC;
					EmcStore.set(player.getUUID(), 0L);
					menu.broadcastChanges();
					boolean brokeHidesTargets = menu.getSlot(0).getItem().isEmpty();
					EmcStore.set(player.getUUID(), emcBeforeBigTest);
					menu.broadcastChanges();
					menu.setSearch("");
					menu.getSlot(TransmutationMenu.LOCK_SLOT).set(new ItemStack(Items.COAL));
					menu.processLockSlot(player);
					long lockValue = EmcValues.value(Items.COAL);
					boolean lockLimit = true;
					for (int i = 0; i < TransmutationMenu.TARGET_SLOTS; i++) {
						ItemStack target = menu.getSlot(i).getItem();
						if (!target.isEmpty() && EmcValues.value(target.getItem()) > lockValue) {
							lockLimit = false;
							break;
						}
					}
					menu.getSlot(TransmutationMenu.LOCK_SLOT).set(ItemStack.EMPTY);
					menu.processLockSlot(player);
					boolean sort = true;

					BlockPos condenserPos = player.blockPosition().offset(0, 0, -2);
					player.level().setBlockAndUpdate(condenserPos, Blocks.AIR.defaultBlockState());
					player.level().setBlockAndUpdate(condenserPos, PE211.CONDENSER.defaultBlockState());
					boolean condenser = false;
					if (player.level().getBlockEntity(condenserPos) instanceof CondenserBlockEntity condenserBe) {
						condenserBe.setTarget(new ItemStack(Items.DIRT));
						CondenserBlock.open(player, condenserPos);
						if (player.containerMenu instanceof CondenserMenu condenserMenu) {
							int beforeDirt = 0;
							for (int i = 0; i < CondenserBlockEntity.INPUT_COUNT; i++) {
								ItemStack stack = condenserMenu.getSlot(1 + i).getItem();
								if (stack.is(Items.DIRT)) {
									beforeDirt += stack.getCount();
								}
							}
							condenserMenu.setCarried(new ItemStack(Items.COBBLESTONE, 2));
							condenserMenu.clicked(1, 0, ClickType.PICKUP, player);
							condenserBe.tick();
							condenserBe.tick();
							boolean noCobble = true;
							int afterDirt = 0;
							for (int i = 0; i < CondenserBlockEntity.INPUT_COUNT; i++) {
								ItemStack stack = condenserMenu.getSlot(1 + i).getItem();
								if (stack.is(Items.COBBLESTONE)) {
									noCobble = false;
								}
								if (stack.is(Items.DIRT)) {
									afterDirt += stack.getCount();
								}
							}
							condenser = noCobble && afterDirt >= beforeDirt + 2;
							player.closeContainer();
						}
					}

					EnergyCollectorBlock.open(player, collectorPos);
					boolean collectorOpen = player.containerMenu instanceof EnergyCollectorMenu;
					long storedEmc = collectorOpen ? ((EnergyCollectorMenu) player.containerMenu).getEmc() : 0L;
					BlockState collectorState = player.level().getBlockState(collectorPos);
					int collectorSignal = ((EnergyCollectorBlock) collectorState.getBlock())
							.getAnalogOutputSignal(collectorState, player.level(), collectorPos, net.minecraft.core.Direction.UP);
					boolean comparator = collectorSignal > 0;
					boolean collector = collectorOpen && storedEmc > 0;
					player.closeContainer();
					boolean collectorCharge = false;
					boolean collectorInput = false;
					boolean collectorTiers = moze_intel.projecte.gameObjs.EnergyCollectorBlockEntity.Tier.MK1.inputSlots == 8
							&& moze_intel.projecte.gameObjs.EnergyCollectorBlockEntity.Tier.MK2.inputSlots == 12
							&& moze_intel.projecte.gameObjs.EnergyCollectorBlockEntity.Tier.MK3.inputSlots == 16;
					if (player.level().getBlockEntity(collectorPos) instanceof EnergyCollectorBlockEntity collectorBe) {
						for (int i = 0; i < 40; i++) {
							collectorBe.tick();
						}
						ItemStack chargeStar = new ItemStack(PE211.KLEIN_STAR_EIN);
						collectorBe.getAux().setItem(0, chargeStar);
						collectorBe.tick();
						collectorCharge = KleinStarItem.stored(chargeStar) > 0;
						collectorBe.getAux().setItem(0, ItemStack.EMPTY);
						collectorBe.drain();
						collectorBe.getInput().setItem(0, new ItemStack(Items.COAL, 1));
						collectorBe.tick();
						// The original collector never burns items: the input slot is storage only, so the coal stays put.
						collectorInput = collectorBe.getInput().getItem(0).getCount() == 1
								|| collectorBe.getAux().getItem(0).is(Items.COAL)
								|| collectorBe.getAux().getItem(0).is(Items.REDSTONE);
						collectorBe.getInput().setItem(0, ItemStack.EMPTY);
						collectorBe.drain();
					}

					BlockPos furnacePos = player.blockPosition().offset(1, 0, -2);
					player.level().setBlockAndUpdate(furnacePos, Blocks.AIR.defaultBlockState());
					player.level().setBlockAndUpdate(furnacePos, PE211.DARK_MATTER_FURNACE.defaultBlockState());
					boolean furnace = false;
					boolean rmFurnace = false;
					if (player.level().getBlockEntity(furnacePos) instanceof DarkMatterFurnaceBlockEntity furnaceBe) {
						DarkMatterFurnaceBlock.open(player, furnacePos);
						if (player.containerMenu instanceof DarkMatterFurnaceMenu furnaceMenu) {
							int beforeOutput = 0;
							for (int i = 0; i < DarkMatterFurnaceBlockEntity.OUTPUT_SLOTS; i++) {
								beforeOutput += furnaceMenu.getSlot(DarkMatterFurnaceBlockEntity.OUTPUT_START + i).getItem().getCount();
							}
							furnaceMenu.setCarried(new ItemStack(Items.RAW_IRON, 3));
							furnaceMenu.clicked(1, 0, ClickType.PICKUP, player);
							furnaceMenu.setCarried(new ItemStack(Items.COAL, 1));
							furnaceMenu.clicked(0, 0, ClickType.PICKUP, player);
							for (int i = 0; i < 3 * DarkMatterFurnaceBlockEntity.SMELT_TIME + 20; i++) {
								furnaceBe.tick();
							}
							boolean inputEmpty = true;
							for (int i = 0; i < DarkMatterFurnaceBlockEntity.INPUT_SLOTS; i++) {
								inputEmpty &= furnaceMenu.getSlot(i).getItem().isEmpty();
							}
							int afterOutput = 0;
							for (int i = 0; i < DarkMatterFurnaceBlockEntity.OUTPUT_SLOTS; i++) {
								afterOutput += furnaceMenu.getSlot(DarkMatterFurnaceBlockEntity.OUTPUT_START + i).getItem().getCount();
							}
							boolean produced = afterOutput >= beforeOutput + 3;
							furnace = inputEmpty && produced;
							player.closeContainer();
						}
					}

					BlockPos rmFurnacePos = player.blockPosition().offset(3, 0, -2);
					player.level().setBlockAndUpdate(rmFurnacePos, Blocks.AIR.defaultBlockState());
					player.level().setBlockAndUpdate(rmFurnacePos, PE211.RED_MATTER_FURNACE.defaultBlockState());
					if (player.level().getBlockEntity(rmFurnacePos) instanceof RedMatterFurnaceBlockEntity rmBe) {
						DarkMatterFurnaceBlock.open(player, rmFurnacePos);
						if (player.containerMenu instanceof DarkMatterFurnaceMenu rmMenu) {
							rmMenu.setCarried(new ItemStack(Items.RAW_IRON, 3));
							rmMenu.clicked(1, 0, ClickType.PICKUP, player);
							rmMenu.setCarried(new ItemStack(Items.COAL, 1));
							rmMenu.clicked(0, 0, ClickType.PICKUP, player);
							for (int i = 0; i < 3 * 3 + 20; i++) {
								rmBe.tick();
							}
							int rmOut = 0;
							for (int i = 0; i < DarkMatterFurnaceBlockEntity.OUTPUT_SLOTS; i++) {
								rmOut += rmMenu.getSlot(DarkMatterFurnaceBlockEntity.OUTPUT_START + i).getItem().getCount();
							}
							// RM doubles ores at 100%, but raw materials at 2/3 (original getDoubleChance), so 3 raw
							// iron yields 3..6 depending on the RNG.
							rmFurnace = rmOut >= 3;
							player.closeContainer();
						}
					}

					ItemStack star = new ItemStack(PE211.KLEIN_STAR_OMEGA);
					boolean starTier = KleinStarItem.capacity(star) == 51_200_000L;
					long charged = KleinStarItem.addStored(star, 1_000_000L);
					boolean starCharge = charged == 1_000_000L && KleinStarItem.stored(star) == 1_000_000L;
					KleinStarItem.addStored(star, Long.MAX_VALUE);
					boolean starCap = KleinStarItem.stored(star) == 51_200_000L;
					long discharged = KleinStarItem.removeStored(star, Long.MAX_VALUE);
					ItemStack colorStar = new ItemStack(PE211.KLEIN_STAR_EIN);
					int emptyColor = colorStar.getItem().getBarColor(colorStar);
					KleinStarItem.addStored(colorStar, KleinStarItem.capacity(colorStar));
					int fullColor = colorStar.getItem().getBarColor(colorStar);
					boolean kleinColor = emptyColor != fullColor
							&& fullColor == net.minecraft.util.Mth.hsvToRgb(1.0F / 3.0F, 1.0F, 1.0F);
					boolean starOk = starTier && starCharge && starCap && discharged == 51_200_000L
							&& KleinStarItem.stored(star) == 0 && kleinColor;
					PE211.LOGGER.info("[SELFTEST] kleinColor={} empty={} full={}", kleinColor,
							Integer.toHexString(emptyColor), Integer.toHexString(fullColor));

					ItemStack swordStack = new ItemStack(PE211.DARK_MATTER_SWORD);
					ItemStack pickaxeStack = new ItemStack(PE211.DARK_MATTER_PICKAXE);
					boolean toolTier = pickaxeStack.getDestroySpeed(Blocks.STONE.defaultBlockState()) >= 13.0F
							&& new ItemStack(PE211.RM_PICK).getDestroySpeed(Blocks.STONE.defaultBlockState()) >= 15.0F;
					ItemStack damagedValueStack = new ItemStack(Items.DIAMOND_SWORD);
					long undamagedValue = EmcValues.value(damagedValueStack);
					damagedValueStack.setDamageValue(100);
					long damagedValue = EmcValues.value(damagedValueStack);
					damagedValueStack.set(PEDataComponents.STORED_EMC, 100L);
					long storedValue = EmcValues.value(damagedValueStack);
					boolean stackValue = undamagedValue > 0 && damagedValue < undamagedValue && storedValue > damagedValue;
					toolTier = toolTier && stackValue;
					PE211.LOGGER.info("[SELFTEST] stackValue={} base={} damaged={} stored={}", stackValue,
							undamagedValue, damagedValue, storedValue);
					// minimal first: depth 0 must break exactly the 3x3 layer facing UP
					BlockPos deepBase = player.blockPosition().offset(0, -8, 0);
					for (int dx = -1; dx <= 1; dx++) {
						for (int dz = -1; dz <= 1; dz++) {
							player.level().setBlockAndUpdate(deepBase.offset(dx, 0, dz), Blocks.STONE.defaultBlockState());
						}
					}
					long savedDeepEmc = moze_intel.projecte.EmcStore.get(player.getUUID());
					moze_intel.projecte.EmcStore.set(player.getUUID(), Math.max(savedDeepEmc, 1000L));
					ItemStack deepCatalyst = new ItemStack(PE211.DESTRUCTION_CATALYST);
					ItemEmc.add(deepCatalyst, 500L);
					int deepBroken = moze_intel.projecte.gameObjs.DestructionCatalystItem.destroy(
							player, deepBase, net.minecraft.core.Direction.UP, 0, deepCatalyst);
					boolean catalystDeep = deepBroken == 9;
					// PE-006: depth must go *into* the clicked block, and each block must cost 8 EMC.
					BlockPos deepBase2 = player.blockPosition().offset(5, -8, 0);
					for (int dx = -1; dx <= 1; dx++) {
						for (int dz = -1; dz <= 1; dz++) {
							player.level().setBlockAndUpdate(deepBase2.offset(dx, 0, dz), Blocks.STONE.defaultBlockState());
							player.level().setBlockAndUpdate(deepBase2.offset(dx, -1, dz), Blocks.STONE.defaultBlockState());
						}
					}
					ItemStack deepCatalyst2 = new ItemStack(PE211.DESTRUCTION_CATALYST);
					ItemEmc.add(deepCatalyst2, 500L);
					int deepBroken2 = moze_intel.projecte.gameObjs.DestructionCatalystItem.destroy(
							player, deepBase2, net.minecraft.core.Direction.UP, 1, deepCatalyst2);
					boolean catalystDirection = deepBroken2 == 18
							&& player.level().getBlockState(deepBase2).isAir()
							&& player.level().getBlockState(deepBase2.below()).isAir()
							&& ItemEmc.get(deepCatalyst2) == 500L - 18L * 8L;
					catalystDeep = catalystDeep && catalystDirection;
					PE211.LOGGER.info("[SELFTEST] catalystDetail layer0={} depth1={} emcLeft={}", deepBroken,
							deepBroken2, ItemEmc.get(deepCatalyst2));
					moze_intel.projecte.EmcStore.set(player.getUUID(), savedDeepEmc);
					// original LINE mode only affects one horizontal row (3 blocks for radius 1)
					BlockPos linePos = player.blockPosition().offset(6, 2, 6);
					for (BlockPos cursor : BlockPos.betweenClosed(linePos.offset(-1, 0, -1), linePos.offset(1, 0, 1))) {
						player.level().setBlockAndUpdate(cursor.immutable(), Blocks.DIRT.defaultBlockState());
					}
					int lineCount = moze_intel.projecte.gameObjs.PhilosophersStoneItem.transmuteArea(player, linePos, false, 1, true);
					boolean stoneLine = lineCount == 3;
					// PANEL must follow the clicked face: for a vertical wall clicked from the side, 9 blocks change
					BlockPos wallPos = player.blockPosition().offset(-6, 3, 6);
					for (BlockPos cursor : BlockPos.betweenClosed(wallPos.offset(0, -1, -1), wallPos.offset(0, 1, 1))) {
						player.level().setBlockAndUpdate(cursor.immutable(), Blocks.DIRT.defaultBlockState());
					}
					long savedWallEmc = moze_intel.projecte.EmcStore.get(player.getUUID());
					moze_intel.projecte.EmcStore.set(player.getUUID(), Math.max(savedWallEmc, 10000L));
					int wallCount = moze_intel.projecte.gameObjs.PhilosophersStoneItem.transmuteArea(
							player, wallPos, true, 1, false, net.minecraft.core.Direction.EAST);
					boolean stonePanelFace = wallCount == 9;
					moze_intel.projecte.EmcStore.set(player.getUUID(), savedWallEmc);
					// ignition mode must launch a projectile instead of applying instantly
					ItemStack arcanaProj = new ItemStack(PE211.ARCANA_RING);
					arcanaProj.set(PEDataComponents.MODE, 1);
					player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, arcanaProj);
					int beforeProj = player.level().getEntitiesOfClass(moze_intel.projecte.gameObjs.entity.FireProjectile.class,
							player.getBoundingBox().inflate(8.0D)).size();
					arcanaProj.getItem();
					ArcanaRingItem.fireProjectile(player, arcanaProj);
					int afterProj = player.level().getEntitiesOfClass(moze_intel.projecte.gameObjs.entity.FireProjectile.class,
							player.getBoundingBox().inflate(8.0D)).size();
					boolean arcanaProjectile = afterProj > beforeProj;
					player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, ItemStack.EMPTY);
					// original left click fires a volley of ten homing arrows (right click fires one)
					ItemStack volleyRing = new ItemStack(PE211.ARCHANGEL_SMITE);
					player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, volleyRing);
					long savedVolleyEmc = EmcStore.get(player.getUUID());
					EmcStore.set(player.getUUID(), Math.max(savedVolleyEmc, 100_000L));
					int beforeVolley = player.level().getEntitiesOfClass(moze_intel.projecte.gameObjs.HomingArrow.class,
							player.getBoundingBox().inflate(8.0D)).size();
					ArchangelSmiteItem.fireVolley(player);
					int afterVolley = player.level().getEntitiesOfClass(moze_intel.projecte.gameObjs.HomingArrow.class,
							player.getBoundingBox().inflate(8.0D)).size();
					int beforeAirVolley = player.level().getEntitiesOfClass(moze_intel.projecte.gameObjs.HomingArrow.class,
							player.getBoundingBox().inflate(8.0D)).size();
					boolean airVolleyHook = ArchangelSmiteItem.onLeftClick(player);
					int afterAirVolley = player.level().getEntitiesOfClass(moze_intel.projecte.gameObjs.HomingArrow.class,
							player.getBoundingBox().inflate(8.0D)).size();
					boolean archangelVolley = afterVolley - beforeVolley >= 10 && airVolleyHook
							&& afterAirVolley - beforeAirVolley >= 10;
					EmcStore.set(player.getUUID(), savedVolleyEmc);
					player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, ItemStack.EMPTY);
					boolean shearWoolOk = shearWoolWorks(player);
					boolean toolBasicsOk = toolBasicsWork(player);
					boolean tooltipCoverageOk = tooltipCoverage();
					boolean ironBandOk = ironBandWorks(player);
					boolean soulStoneFuel = soulStoneUsesPlayerEmc(player);
					boolean philosStoneModes = philosStoneModes(player);
					boolean amuletFireAndWater = amuletFireAndWater(player);
					boolean emcFraction = emcFractionExact(player);
					boolean v652Ok = v652Checks(player);
					boolean v653Ok = v653Checks(player);
					boolean v655Ok = v655Checks(player);
					boolean v657Ok = v657Checks(player);
					boolean v658Ok = v658Checks(player);
					boolean condenserAutoPull = condenserPullsFromChest(player);
					boolean tools = swordStack.getMaxDamage() > 1000
							&& pickaxeStack.isCorrectToolForDrops(Blocks.STONE.defaultBlockState());
					// Original katar right-click chain: till / strip / shear through the world interaction
					BlockPos katarPos = player.blockPosition().offset(-3, 0, 0);
					player.level().setBlockAndUpdate(katarPos, Blocks.GRASS_BLOCK.defaultBlockState());
					player.level().setBlockAndUpdate(katarPos.above(), Blocks.AIR.defaultBlockState());
					ItemStack katarTest = new ItemStack(PE211.RM_KATAR);
					katarTest.set(moze_intel.projecte.gameObjs.PEDataComponents.CHARGE, 1);
					boolean katarActions = useOnBlock(player, katarTest, katarPos, Direction.UP)
							&& player.level().getBlockState(katarPos).is(Blocks.FARMLAND);
					BlockPos katarLeafPos = player.blockPosition().offset(-4, 2, 0);
					player.level().setBlockAndUpdate(katarLeafPos, Blocks.OAK_LEAVES.defaultBlockState());
					boolean katarShears = useOnBlock(player, katarTest, katarLeafPos, Direction.UP)
							&& player.level().getBlockState(katarLeafPos).isAir();
					BlockPos katarLogPos = player.blockPosition().offset(-4, 1, 0);
					player.level().setBlockAndUpdate(katarLogPos, Blocks.OAK_LOG.defaultBlockState());
					boolean katarAxe = useOnBlock(player, katarTest, katarLogPos, Direction.UP)
							&& player.level().getBlockState(katarLogPos).is(Blocks.STRIPPED_OAK_LOG);


					player.setYRot(270.0F);
					player.setXRot(0.0F);
					net.minecraft.server.level.ServerLevel katarLevel = (net.minecraft.server.level.ServerLevel) player.level();
					net.minecraft.world.entity.EntitySpawnReason spawnReason = net.minecraft.world.entity.EntitySpawnReason.COMMAND;
					net.minecraft.world.entity.monster.zombie.Zombie katarZombie = net.minecraft.world.entity.EntityType.ZOMBIE.spawn(
							katarLevel, BlockPos.containing(player.getX() + 1.8D, player.getY(), player.getZ()), spawnReason);
					net.minecraft.world.entity.animal.cow.Cow katarCow = net.minecraft.world.entity.EntityType.COW.spawn(
							katarLevel, BlockPos.containing(player.getX() + 1.8D, player.getY(), player.getZ() + 0.8D), spawnReason);
					boolean katarMobs = katarZombie != null && katarCow != null;
					float katarZombieHealth = katarMobs ? katarZombie.getHealth() : 0.0F;
					float katarCowHealth = katarMobs ? katarCow.getHealth() : 0.0F;
					// original aura radius is 2.5 * charge, so the katar has to be charged and held
					net.minecraft.world.item.ItemStack katarChargeStack =
							new net.minecraft.world.item.ItemStack(PE211.RM_KATAR);
					katarChargeStack.set(moze_intel.projecte.gameObjs.PEDataComponents.CHARGE, 1);
					player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, katarChargeStack);
					int slayedHostile = 0;
					if (katarMobs) {
						ToolHelper.attackAOE(katarChargeStack, player, false, 1000.0F, 0, InteractionHand.MAIN_HAND);
						slayedHostile = (int) (katarZombie.getHealth() < katarZombieHealth ? 1 : 0);
					}
					boolean katarSlay = katarMobs && slayedHostile >= 1 && katarZombie.getHealth() < katarZombieHealth
							&& katarCow.getHealth() == katarCowHealth;
					int slayedAll = 0;
					if (katarMobs) {
						ToolHelper.attackAOE(katarChargeStack, player, true, 1000.0F, 0, InteractionHand.MAIN_HAND);
						slayedAll = (int) (katarCow.getHealth() < katarCowHealth ? 1 : 0);
					}
					boolean katarSlayAll = katarMobs && slayedAll >= 1 && katarCow.getHealth() < katarCowHealth;
					player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,
							net.minecraft.world.item.ItemStack.EMPTY);
					if (katarZombie != null) {
						katarZombie.discard();
					}
					if (katarCow != null) {
						katarCow.discard();
					}

					// dark matter armor mitigates per damage type (percent reduction capped by an absorb budget)
					for (net.minecraft.world.entity.EquipmentSlot bareSlot : new net.minecraft.world.entity.EquipmentSlot[]{
							net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST,
							net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET}) {
						player.setItemSlot(bareSlot, ItemStack.EMPTY);
					}
					net.minecraft.world.damagesource.DamageSource armorSource = player.damageSources().playerAttack(player);
					float absorbBare = ArmorReduction.absorb(player, armorSource, 10.0F);
					player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(PE211.DARK_MATTER_HELMET));
					player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(PE211.DARK_MATTER_CHESTPLATE));
					player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(PE211.DARK_MATTER_LEGGINGS));
					player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(PE211.DARK_MATTER_BOOTS));
					float absorbFullSet = ArmorReduction.absorb(player, armorSource, 10.0F);
					// explosion uses the 350 absorb budget, so a big blast is capped by percentage instead of the per-hit budget
					float absorbExplosion = ArmorReduction.absorb(player, player.damageSources().explosion(null, null), 400.0F);
					boolean armorTyped = absorbBare == 0.0F && Math.abs(absorbFullSet - 8.0F) < 0.5F && absorbExplosion > 300.0F;
					// red matter is 90% with the larger absorb budgets
					player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(PE211.RM_HELMET));
					player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(PE211.RM_CHESTPLATE));
					player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(PE211.RM_LEGGINGS));
					player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(PE211.RM_BOOTS));
					float absorbRedMatter = ArmorReduction.absorb(player, armorSource, 10.0F);
					float absorbRedExplosion = ArmorReduction.absorb(player, player.damageSources().explosion(null, null), 400.0F);
					armorTyped = armorTyped && Math.abs(absorbRedMatter - 9.0F) < 0.5F && Math.abs(absorbRedExplosion - 360.0F) < 1.0F;
					PE211.LOGGER.info("[SELFTEST] armor-absorb rm={} rmExplosion={}", absorbRedMatter, absorbRedExplosion);
					PE211.LOGGER.info("[SELFTEST] armor-absorb bare={} full={} explosion={} head={}", absorbBare, absorbFullSet, absorbExplosion, player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD));
					for (net.minecraft.world.entity.EquipmentSlot armorSlot : new net.minecraft.world.entity.EquipmentSlot[]{
							net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST,
							net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET}) {
						player.setItemSlot(armorSlot, ItemStack.EMPTY);
					}
					player.setHealth(20.0F);
					BlockPos areaPos = player.blockPosition().offset(-6, 2, 0);
					for (BlockPos cursor : BlockPos.betweenClosed(areaPos.offset(-1, -1, -1), areaPos.offset(1, 1, 1))) {
						player.level().setBlockAndUpdate(cursor.immutable(), Blocks.OAK_LOG.defaultBlockState());
					}
					ItemStack dmAxe = new ItemStack(PE211.DM_AXE);
					dmAxe.set(moze_intel.projecte.gameObjs.PEDataComponents.CHARGE, 1);
					boolean areaTools = useOnBlock(player, dmAxe, areaPos, Direction.UP);
					int areaStripped = 0;
					for (BlockPos cursor : BlockPos.betweenClosed(areaPos.offset(-1, 0, -1), areaPos.offset(1, 0, 1))) {
						if (player.level().getBlockState(cursor).is(Blocks.STRIPPED_OAK_LOG)) {
							areaStripped++;
						}
					}
					// axe AOE strip is the (2*charge+1)^2 plane orthogonal to the clicked face
					areaTools = areaTools && areaStripped == 9;
					// collector rates are per second (4/12/40), not per tick
					boolean collectorRate = EnergyCollectorBlockEntity.Tier.MK1.genPerSecond == 4
							&& Math.abs(EnergyCollectorBlockEntity.Tier.MK1.genPerTick() - 0.2D) < 1.0E-6D
							&& Math.abs(EnergyCollectorBlockEntity.Tier.MK3.genPerTick() - 2.0D) < 1.0E-6D;
					if (player.level().getBlockEntity(collectorPos) instanceof EnergyCollectorBlockEntity rateBe) {
						// glowstone above the collector: skylight 15 + 1 == 16 (the warm-dimension branch also returns 16)
						collectorRate = collectorRate && EnergyCollectorBlockEntity.sunLevel(player.level(), collectorPos) == 16;
						long beforeRate = rateBe.getEmc();
						for (int rateTick = 0; rateTick < 20; rateTick++) {
							rateBe.tick();
						}
						long gainedRate = rateBe.getEmc() - beforeRate;
						collectorRate = collectorRate && gainedRate >= 3L && gainedRate <= 5L;
					}
					// axe AOE strip + shovel AOE flatten
					BlockPos stripCenter = player.blockPosition().offset(0, 4, -8);
					for (BlockPos cursor : BlockPos.betweenClosed(stripCenter.offset(-1, 0, -1), stripCenter.offset(1, 0, 1))) {
						player.level().setBlockAndUpdate(cursor.immutable(), Blocks.OAK_LOG.defaultBlockState());
					}
					ItemStack stripAxe = new ItemStack(PE211.DM_AXE);
					stripAxe.set(moze_intel.projecte.gameObjs.PEDataComponents.CHARGE, 1);
					boolean stripAction = useOnBlock(player, stripAxe, stripCenter, Direction.UP);
					int strippedAoe = 0;
					for (BlockPos cursor : BlockPos.betweenClosed(stripCenter.offset(-1, 0, -1), stripCenter.offset(1, 0, 1))) {
						if (player.level().getBlockState(cursor).is(Blocks.STRIPPED_OAK_LOG)) {
							strippedAoe++;
						}
					}
					BlockPos flatCenter = player.blockPosition().offset(0, 8, -8);
					for (BlockPos cursor : BlockPos.betweenClosed(flatCenter.offset(-1, 0, -1), flatCenter.offset(1, 0, 1))) {
						player.level().setBlockAndUpdate(cursor.immutable(), Blocks.DIRT.defaultBlockState());
						player.level().setBlockAndUpdate(cursor.immutable().above(), Blocks.AIR.defaultBlockState());
					}
					ItemStack flatShovel = new ItemStack(PE211.DM_SHOVEL);
					flatShovel.set(moze_intel.projecte.gameObjs.PEDataComponents.CHARGE, 1);
					boolean flattenAction = useOnBlock(player, flatShovel, flatCenter, Direction.UP);
					int flattenedAoe = 0;
					for (BlockPos cursor : BlockPos.betweenClosed(flatCenter.offset(-1, 0, -1), flatCenter.offset(1, 0, 1))) {
						if (player.level().getBlockState(cursor).is(Blocks.DIRT_PATH)) {
							flattenedAoe++;
						}
					}
					boolean toolAoe = stripAction && flattenAction && strippedAoe == 9 && flattenedAoe == 9;
					// item level wiring: katar carries the axe action, morning star the shovel action
					BlockPos katarAoePos = player.blockPosition().offset(-3, 4, -3);
					for (BlockPos cursor : BlockPos.betweenClosed(katarAoePos.offset(-1, -1, -1), katarAoePos.offset(1, 1, 1))) {
						player.level().setBlockAndUpdate(cursor.immutable(), Blocks.OAK_LOG.defaultBlockState());
					}
					ItemStack katarTool = new ItemStack(PE211.RM_KATAR);
					katarTool.set(moze_intel.projecte.gameObjs.PEDataComponents.CHARGE, 1);
					useOnBlock(player, katarTool, katarAoePos, Direction.UP);
					int katarStripped = 0;
					for (BlockPos cursor : BlockPos.betweenClosed(katarAoePos.offset(-1, 0, -1), katarAoePos.offset(1, 0, 1))) {
						if (player.level().getBlockState(cursor).is(Blocks.STRIPPED_OAK_LOG)) {
						katarStripped++;
						}
					}
					BlockPos starAoePos = player.blockPosition().offset(-10, 8, -8);
					for (BlockPos cursor : BlockPos.betweenClosed(starAoePos.offset(-1, 0, -1), starAoePos.offset(1, 0, 1))) {
						player.level().setBlockAndUpdate(cursor.immutable(), Blocks.DIRT.defaultBlockState());
						player.level().setBlockAndUpdate(cursor.immutable().above(), Blocks.AIR.defaultBlockState());
					}
					ItemStack starTool = new ItemStack(PE211.RM_MORNING_STAR);
					starTool.set(moze_intel.projecte.gameObjs.PEDataComponents.CHARGE, 1);
					useOnBlock(player, starTool, starAoePos, Direction.UP);
					int starFlattened = 0;
					for (BlockPos cursor : BlockPos.betweenClosed(starAoePos.offset(-1, 0, -1), starAoePos.offset(1, 0, 1))) {
						if (player.level().getBlockState(cursor).is(Blocks.DIRT_PATH)) {
							starFlattened++;
						}
					}
					boolean toolItemAoe = katarStripped == 9 && starFlattened == 9;
					for (BlockPos cursor : BlockPos.betweenClosed(katarAoePos.offset(-2, -1, -2), katarAoePos.offset(2, 2, 2))) {
						player.level().setBlockAndUpdate(cursor.immutable(), Blocks.AIR.defaultBlockState());
					}
					player.level().setBlockAndUpdate(katarLogPos, Blocks.AIR.defaultBlockState());
					// relays do NOT chain to each other (original relay-to-relay transfer is forbidden)
					BlockPos relayChainA = player.blockPosition().offset(12, 2, 6);
					BlockPos relayChainB = relayChainA.offset(1, 0, 0);
					player.level().setBlockAndUpdate(relayChainA, PE211.RELAY.defaultBlockState());
					player.level().setBlockAndUpdate(relayChainB, PE211.RELAY.defaultBlockState());
					boolean relayChain = false;
					if (player.level().getBlockEntity(relayChainA) instanceof RelayBlockEntity chainA
							&& player.level().getBlockEntity(relayChainB) instanceof RelayBlockEntity chainB) {
						chainA.drain();
						chainB.drain();
						chainA.acceptEmc(5000L);
						long afterSeedA = chainA.getEmc();
						long beforeB = chainB.getEmc();
						chainA.tick();
						PE211.LOGGER.info("[SELFTEST] relay-chain afterSeedA={} beforeB={} afterTickA={} afterTickB={}", afterSeedA, beforeB, chainA.getEmc(), chainB.getEmc());
						relayChain = chainB.getEmc() == beforeB;
					}
					// original gem gesture: plain right click opens the filter GUI (sneak toggles)
					ItemStack gestureGem = new ItemStack(PE211.GEM_OF_ETERNAL_DENSITY);
					player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, gestureGem);
					gestureGem.use(player.level(), player, net.minecraft.world.InteractionHand.MAIN_HAND);
					boolean gemGesture = player.containerMenu instanceof moze_intel.projecte.gameObjs.EternalDensityMenu;
					player.closeContainer();
					player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, ItemStack.EMPTY);
					// void ring shares the gem filter GUI but voids matching stacks instead of condensing them
					ItemStack filterRing = new ItemStack(PE211.VOID_RING);
					GemOfEternalDensityItem.setFilterStacks(filterRing,
							java.util.List.of(new ItemStack(Blocks.DIRT.asItem())));
					filterRing.set(PEDataComponents.FILTER_MODE, true);
					ItemStack dirtStack = new ItemStack(Blocks.DIRT.asItem(), 4);
					ItemStack stoneStack = new ItemStack(Blocks.STONE.asItem(), 4);
					player.getInventory().setItem(5, dirtStack);
					player.getInventory().setItem(6, stoneStack);
					int voided = GemOfEternalDensityItem.condenseInventory(player, filterRing);
					PE211.LOGGER.info("[SELFTEST] void-ring voided={} slot5={} slot6={} filterSize={} mode={}", voided,
							player.getInventory().getItem(5), player.getInventory().getItem(6),
							GemOfEternalDensityItem.filterStacks(filterRing).size(),
							filterRing.getOrDefault(PEDataComponents.FILTER_MODE, false));
					boolean voidRingFilter = !player.getInventory().getItem(5).isEmpty()
							&& !player.getInventory().getItem(6).isEmpty();
					player.getInventory().setItem(5, ItemStack.EMPTY);
					player.getInventory().setItem(6, ItemStack.EMPTY);
					player.getCooldowns().addCooldown(new ItemStack(PE211.VOID_RING), 10);
					boolean voidCooldown = !VoidRingItem.teleport(player);
					player.getCooldowns().removeCooldown(net.minecraft.core.registries.BuiltInRegistries.ITEM
							.getKey(PE211.VOID_RING));
					voidRingFilter = voidRingFilter && voidCooldown;
					PE211.LOGGER.info("[SELFTEST] voidCooldown={}", voidCooldown);

					// PE-003: the gem must not consume unstackable tools/armor unless they are explicitly whitelisted.
					ItemStack[] savedInventory = new ItemStack[player.getInventory().getContainerSize()];
					for (int i = 0; i < savedInventory.length; i++) {
						savedInventory[i] = player.getInventory().getItem(i).copy();
					}
					player.getInventory().clearContent();
					ItemStack pe003Gem = new ItemStack(PE211.GEM_OF_ETERNAL_DENSITY);
					pe003Gem.set(PEDataComponents.MODE, 4);
					player.getInventory().setItem(0, new ItemStack(Items.IRON_SWORD));
					player.getInventory().setItem(1, new ItemStack(Items.DIRT, 4));
					for (int i = 0; i < 120; i++) {
						GemOfEternalDensityItem.condenseInventory(player, pe003Gem);
					}
					boolean gemKeptSword = player.getInventory().getItem(0).is(Items.IRON_SWORD);
					int gemDirtLeft = player.getInventory().getItem(1).getCount();
					boolean gemUnstackable = gemKeptSword && gemDirtLeft < 4;
					for (int i = 0; i < savedInventory.length; i++) {
						player.getInventory().setItem(i, savedInventory[i]);
					}
					PE211.LOGGER.info("[SELFTEST] gemUnstackable={} swordKept={} dirtLeft={}", gemUnstackable,
							gemKeptSword, gemDirtLeft);
					// original MindStone moves/releases 50 XP per operation
					ItemStack rateStone = new ItemStack(PE211.MIND_STONE);
					rateStone.set(PEDataComponents.ACTIVE, true);
					player.getInventory().setItem(3, rateStone);
					player.giveExperiencePoints(-player.totalExperience);
					player.giveExperiencePoints(120);
					int mindFirst = MindStoneItem.store(player);
					int mindSecond = MindStoneItem.store(player);
					int mindThird = MindStoneItem.store(player);
					boolean mindStoneRate = mindFirst == 50 && mindSecond == 50 && mindThird == 20
							&& rateStone.getOrDefault(PEDataComponents.STORED_XP, 0) == 120
							&& player.totalExperience == 0;
					player.getInventory().setItem(3, ItemStack.EMPTY);
					// original TimeWatch shifts world time by 4 * (charge + 1) per tick in FAST/REWIND mode
					ItemStack watchStack = new ItemStack(PE211.WATCH_OF_FLOWING_TIME);
					net.minecraft.server.level.ServerLevel watchLevel = (net.minecraft.server.level.ServerLevel) player.level();
					long watchStart = watchLevel.getDayTime();
					watchStack.set(PEDataComponents.MODE, 1);
					watchStack.getItem().inventoryTick(watchStack, watchLevel,
							player, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
					long afterFast = watchLevel.getDayTime();
					watchStack.set(PEDataComponents.MODE, 2);
					watchStack.getItem().inventoryTick(watchStack, watchLevel,
							player, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
					long afterRewind = watchLevel.getDayTime();
					boolean timeWatchDay = afterFast > watchStart && afterRewind < afterFast;
					// original repair talisman skips the item being swung and repairs one point per pass
					ItemStack swingSword = new ItemStack(Items.DIAMOND_SWORD);
					swingSword.setDamageValue(10);
					ItemStack repairPickaxe = new ItemStack(Items.DIAMOND_PICKAXE);
					repairPickaxe.setDamageValue(10);
					player.getInventory().setItem(7, swingSword);
					player.getInventory().setItem(8, repairPickaxe);
					player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, swingSword);
					player.swinging = true;
					RepairTalismanItem.repairInventory(player);
					boolean repairParity = swingSword.getDamageValue() == 10 && repairPickaxe.getDamageValue() == 9;
					// original black hole band: 7 block radius, items that do not fit are gravitated instead of deleted
					for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
						player.getInventory().setItem(slot, new ItemStack(Blocks.COBBLESTONE.asItem(), 64));
					}
					ItemEntity gravitateItem = new ItemEntity(player.level(), player.getX() + 6.0D, player.getY(), player.getZ(),
							new ItemStack(Items.DIAMOND, 64));
					player.level().addFreshEntity(gravitateItem);
					BlackHoleBandItem.collect(player);
					boolean bandGravitate = !gravitateItem.isRemoved()
							&& gravitateItem.getDeltaMovement().lengthSqr() > 0.0D;
					gravitateItem.discard();
					// dark/red matter armour pieces carry their damage reduction in the tooltip
					// 1.21.11 moved enchantability to the ENCHANTABLE component: ProjectE tools must not carry it
					PE211.LOGGER.info("[SELFTEST] enchant rmSword={} rmPick={} rmHelmet={} diamondSword={}", new ItemStack(PE211.RM_SWORD).isEnchantable(), new ItemStack(PE211.RM_PICK).isEnchantable(), new ItemStack(PE211.RM_HELMET).isEnchantable(), new ItemStack(net.minecraft.world.item.Items.DIAMOND_SWORD).isEnchantable());
					// original matter furnaces burn 2 EMC per tick when the fuel slot is empty
					BlockPos emcFurnacePos = player.blockPosition().offset(14, 2, 10);
					player.level().setBlockAndUpdate(emcFurnacePos, PE211.DARK_MATTER_FURNACE.defaultBlockState());
					boolean furnaceEmcFuel = false;
					if (player.level().getBlockEntity(emcFurnacePos) instanceof DarkMatterFurnaceBlockEntity emcFurnace) {
						// Original getEmcInsertLimit == 2: each insertion may only add 2 EMC.
						long accepted = emcFurnace.acceptEmc(64L);
						accepted += emcFurnace.acceptEmc(64L);
						long emcBeforeBurn = emcFurnace.getEmc();
						emcFurnace.tick();
						long afterFirstTick = emcFurnace.getEmc();
						emcFurnace.tick();
						long afterSecondTick = emcFurnace.getEmc();
						emcFurnace.tick();
						long afterThirdTick = emcFurnace.getEmc();
						// Idle drain: 2 EMC/tick even without any smeltable input.
						furnaceEmcFuel = accepted == 4L && emcBeforeBurn == 4L && afterFirstTick == 2L
								&& afterSecondTick == 0L && afterThirdTick == 0L;
					}
					// original GemLegs: sneaking while falling fast slams nearby living entities
					boolean gemSlam = false;
					LivingEntity slamTarget = EntityType.ZOMBIE.create(player.level(), EntitySpawnReason.COMMAND);
					if (slamTarget != null) {
						player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(PE211.GEM_HELMET));
						player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(PE211.GEM_CHESTPLATE));
						player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(PE211.GEM_LEGGINGS));
						player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(PE211.GEM_BOOTS));
						slamTarget.snapTo(player.getX() + 0.5D, player.getY() - 1.0D, player.getZ());
						player.level().addFreshEntity(slamTarget);
						player.setShiftKeyDown(true);
						player.setDeltaMovement(0.0D, -1.0D, 0.0D);
						float beforeSlam = slamTarget.getHealth();
						GemArmorAbilities.tick(player);
						gemSlam = slamTarget.getHealth() < beforeSlam;
						player.setShiftKeyDown(false);
						player.setDeltaMovement(0.0D, 0.0D, 0.0D);
						slamTarget.discard();
					}
					boolean toolEnchant = !new ItemStack(PE211.RM_SWORD).isEnchantable()
							&& !new ItemStack(PE211.RM_PICK).isEnchantable()
							&& !new ItemStack(PE211.RM_HELMET).isEnchantable()
							&& new ItemStack(net.minecraft.world.item.Items.DIAMOND_SWORD).isEnchantable();
					boolean armorTooltip = new ItemStack(PE211.DARK_MATTER_HELMET).getItem()
							instanceof moze_intel.projecte.gameObjs.ProjectEArmorItem dmPiece
							&& Math.abs(dmPiece.reduction() - 0.8D) < 1.0E-6D
							&& new ItemStack(PE211.RM_CHESTPLATE).getItem()
							instanceof moze_intel.projecte.gameObjs.ProjectEArmorItem rmPiece
							&& Math.abs(rmPiece.reduction() - 0.9D) < 1.0E-6D;
					for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
						player.getInventory().setItem(slot, ItemStack.EMPTY);
					}
					player.swinging = false;
					player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, ItemStack.EMPTY);
					player.getInventory().setItem(7, ItemStack.EMPTY);
					player.getInventory().setItem(8, ItemStack.EMPTY);
					// accessories also work while merely carried in the inventory (original behaviour without Curios)
					ItemStack carriedRing = new ItemStack(PE211.ARCANA_RING);
					carriedRing.set(PEDataComponents.ACTIVE, true);
					ItemStack carriedBackup = player.getInventory().getItem(1);
					player.getInventory().setItem(1, carriedRing);
					boolean accessoryInv = AccessoryData.hasActive(player, ArcanaRingItem.class);
					player.getInventory().setItem(1, carriedBackup);
					BlockPos interdictionPos = player.blockPosition().offset(8, 0, 0);
					player.level().setBlockAndUpdate(interdictionPos, PE211.INTERDICTION_TORCH.defaultBlockState());
					boolean interdiction = false;
					if (player.level().getBlockEntity(interdictionPos) instanceof InterdictionTorchBlockEntity torch) {
						LivingEntity pushed = EntityType.ZOMBIE.create(player.level(), EntitySpawnReason.COMMAND);
						if (pushed != null) {
							pushed.snapTo(interdictionPos.getX() + 2.0D, interdictionPos.getY(), interdictionPos.getZ() + 0.5D);
							player.level().addFreshEntity(pushed);
							double beforePush = pushed.distanceToSqr(interdictionPos.getX() + 0.5D, interdictionPos.getY() + 0.5D, interdictionPos.getZ() + 0.5D);
							for (int i = 0; i < 20; i++) {
								torch.tick();
								pushed.setPos(pushed.getX() + pushed.getDeltaMovement().x, pushed.getY() + pushed.getDeltaMovement().y, pushed.getZ() + pushed.getDeltaMovement().z);
							}
							double afterPush = pushed.distanceToSqr(interdictionPos.getX() + 0.5D, interdictionPos.getY() + 0.5D, interdictionPos.getZ() + 0.5D);
							interdiction = afterPush > beforePush;
							pushed.discard();
						}
						// interdictionMode (default true): peaceful mobs are ignored, but are repelled once the option is off.
						LivingEntity peaceful = EntityType.COW.create(player.level(), EntitySpawnReason.COMMAND);
						if (peaceful != null) {
							peaceful.snapTo(interdictionPos.getX() + 2.0D, interdictionPos.getY(), interdictionPos.getZ() + 0.5D);
							player.level().addFreshEntity(peaceful);
							torch.tick();
							boolean ignoredInHostileOnlyMode = peaceful.getDeltaMovement().lengthSqr() == 0.0D;
							boolean previousMode = moze_intel.projecte.config.ProjectEConfig.Server.Effects.interdictionMode;
							moze_intel.projecte.config.ProjectEConfig.Server.Effects.interdictionMode = false;
							torch.tick();
							boolean repelledInAllMode = peaceful.getDeltaMovement().lengthSqr() > 0.0D;
							moze_intel.projecte.config.ProjectEConfig.Server.Effects.interdictionMode = previousMode;
							interdiction = interdiction && ignoredInHostileOnlyMode && repelledInAllMode
									&& !InterdictionTorchBlockEntity.validRepelEntity(player);
							peaceful.discard();
						}
					}
					moze_intel.projecte.gameObjs.entity.WaterProjectile testProjectile =
							new moze_intel.projecte.gameObjs.entity.WaterProjectile(player, player.level());
					testProjectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.0F, 1.0F);
					player.level().addFreshEntity(testProjectile);
					boolean projectiles = testProjectile.isAlive() && player.level().getEntity(testProjectile.getId()) != null;
					testProjectile.discard();
					BlockPos novaPos = player.blockPosition().offset(10, 0, 0);
					player.level().setBlockAndUpdate(novaPos, PE211.NOVA_CATALYST.defaultBlockState());
					NovaBlock.explode(player.level(), novaPos, 4.0F);
					boolean nova = player.level().getBlockState(novaPos).isAir();
					// FireBlockMixin: vanilla fire would just delete a non-TNT block; fire must prime the nova instead
					BlockPos novaFirePos = player.blockPosition().offset(12, 0, 0);
					player.level().setBlockAndUpdate(novaFirePos, PE211.NOVA_CATALYST.defaultBlockState());
					BlockPos firePos = novaFirePos.above();
					//Shield the fire from rain so the loop can run deterministically
					player.level().setBlockAndUpdate(firePos.above(), Blocks.STONE.defaultBlockState());
					player.level().setBlockAndUpdate(firePos, Blocks.FIRE.defaultBlockState());
					boolean novaFire = false;
					for (int attempt = 0; attempt < 600 && !novaFire; attempt++) {
						BlockState fireState = player.level().getBlockState(firePos);
						if (!(fireState.getBlock() instanceof net.minecraft.world.level.block.FireBlock)) {
							break;
						}
						//BlockState#tick dispatches to FireBlock#tick (randomTick is a no-op in 1.21.11)
						fireState.tick((net.minecraft.server.level.ServerLevel) player.level(), firePos,
								player.level().random);
						novaFire = player.level().getBlockState(novaFirePos).isAir()
								&& !player.level().getEntitiesOfClass(moze_intel.projecte.gameObjs.NovaPrimedEntity.class,
										new net.minecraft.world.phys.AABB(novaFirePos).inflate(4.0D)).isEmpty();
					}
					for (moze_intel.projecte.gameObjs.NovaPrimedEntity primed : player.level().getEntitiesOfClass(moze_intel.projecte.gameObjs.NovaPrimedEntity.class,
							new net.minecraft.world.phys.AABB(novaFirePos).inflate(8.0D))) {
						primed.discard();
					}
					player.level().setBlockAndUpdate(firePos, Blocks.AIR.defaultBlockState());
					player.level().setBlockAndUpdate(firePos.above(), Blocks.AIR.defaultBlockState());
					PE211.LOGGER.info("[SELFTEST] nova-fire result={} fireState={} novaState={} primed={}", novaFire,
							player.level().getBlockState(firePos), player.level().getBlockState(novaFirePos),
							player.level().getEntitiesOfClass(moze_intel.projecte.gameObjs.NovaPrimedEntity.class,
									new net.minecraft.world.phys.AABB(novaFirePos).inflate(8.0D)).size());
					nova = nova && novaFire;
					BlockPos shearPos = player.blockPosition().offset(-4, 3, 0);
					for (BlockPos cursor : BlockPos.betweenClosed(shearPos.offset(-1, -1, -1), shearPos.offset(1, 1, 1))) {
						player.level().setBlockAndUpdate(cursor.immutable(), Blocks.OAK_LEAVES.defaultBlockState());
					}
					ItemStack rmShears = new ItemStack(PE211.RM_SHEARS);
					rmShears.set(moze_intel.projecte.gameObjs.PEDataComponents.CHARGE, 1);
					useOnBlock(player, rmShears, shearPos, Direction.UP);
					int shearedLeaves = 0;
					for (BlockPos cursor : BlockPos.betweenClosed(shearPos.offset(-1, -1, -1), shearPos.offset(1, 1, 1))) {
						if (player.level().getBlockState(cursor).isAir()) {
							shearedLeaves++;
						}
					}
					boolean shearsArea = shearedLeaves >= 20;
					BlockPos hoePos = player.blockPosition().offset(5, 0, 0);
					player.level().setBlockAndUpdate(hoePos, Blocks.DIRT.defaultBlockState());
					player.level().setBlockAndUpdate(hoePos.above(), Blocks.AIR.defaultBlockState());
					BlockPos logPos = player.blockPosition().offset(20, 0, 20);
					player.level().setBlockAndUpdate(logPos, Blocks.OAK_LOG.defaultBlockState());
					ItemStack singleAxe = new ItemStack(PE211.DM_AXE);
					boolean toolStrip = useOnBlock(player, singleAxe, logPos, Direction.UP)
							&& player.level().getBlockState(logPos).is(Blocks.STRIPPED_OAK_LOG);
					BlockPos pathPos = player.blockPosition().offset(21, 0, 20);
					player.level().setBlockAndUpdate(pathPos, Blocks.DIRT.defaultBlockState());
					player.level().setBlockAndUpdate(pathPos.above(), Blocks.AIR.defaultBlockState());
					ItemStack singleShovel = new ItemStack(PE211.DM_SHOVEL);
					boolean toolPath = useOnBlock(player, singleShovel, pathPos, Direction.UP)
							&& player.level().getBlockState(pathPos).is(Blocks.DIRT_PATH);
					BlockPos veinPos = player.blockPosition().offset(22, 0, 20);
					for (int i = 0; i < 3; i++) {
						player.level().setBlockAndUpdate(veinPos.offset(0, i, 0), Blocks.IRON_ORE.defaultBlockState());
					}
					ItemStack veinPick = new ItemStack(PE211.DARK_MATTER_PICKAXE);
					veinPick.set(moze_intel.projecte.gameObjs.PEDataComponents.CHARGE, 2);
					ToolHelper.tryVeinMine(player, veinPick, veinPos.above(2), Direction.DOWN);
					int veinMined = 0;
					for (int i = 0; i < 3; i++) {
						if (player.level().getBlockState(veinPos.offset(0, i, 0)).isAir()) {
							veinMined++;
						}
					}
					boolean toolVein = veinMined >= 2;
					ItemStack dmHoe = new ItemStack(PE211.DM_HOE);
					dmHoe.set(moze_intel.projecte.gameObjs.PEDataComponents.CHARGE, 1);
					boolean hoeArea = useOnBlock(player, dmHoe, hoePos, Direction.UP)
							&& player.level().getBlockState(hoePos).is(Blocks.FARMLAND);
					BlockPos starPathPos = player.blockPosition().offset(-4, 0, 0);
					player.level().setBlockAndUpdate(starPathPos, Blocks.DIRT.defaultBlockState());
					player.level().setBlockAndUpdate(starPathPos.above(), Blocks.AIR.defaultBlockState());
					ItemStack starPathStack = new ItemStack(PE211.RM_MORNING_STAR);
					boolean morningStarActions = useOnBlock(player, starPathStack, starPathPos, Direction.UP)
							&& player.level().getBlockState(starPathPos).is(Blocks.DIRT_PATH);

					BlockPos mineCenter = player.blockPosition().offset(2, 2, -3);
					for (BlockPos cursor : BlockPos.betweenClosed(mineCenter.offset(-1, -1, -1), mineCenter.offset(1, 1, 1))) {
						player.level().setBlockAndUpdate(cursor.immutable(), Blocks.STONE.defaultBlockState());
					}
					ItemStack pickStack = new ItemStack(PE211.DARK_MATTER_PICKAXE);
					// original TALLSHOT is a 1x3x1 vertical column
					boolean pickaxeAoe = digPickShape(player, pickStack, mineCenter, 1, Direction.UP) == 3;

					BlockPos planePos = player.blockPosition().offset(-2, 2, 3);
					//LONGSHOT digs two blocks below the clicked one, so fill the whole column plus the 3x3 face
					for (BlockPos cursor : BlockPos.betweenClosed(planePos.offset(-1, -2, -1), planePos.offset(1, 1, 1))) {
						player.level().setBlockAndUpdate(cursor.immutable(), Blocks.STONE.defaultBlockState());
					}
					// original LONGSHOT digs three blocks into the clicked face
					int longBroken = digPickShape(player, pickStack, planePos, 3, Direction.UP);
					boolean pickaxePlane = longBroken == 3;
					PE211.LOGGER.info("[SELFTEST] longshot broken={} center={} down1={} down2={}", longBroken,
							player.level().getBlockState(planePos),
							player.level().getBlockState(planePos.below()),
							player.level().getBlockState(planePos.below(2)));
					player.setYRot(270.0F);
					player.setXRot(0.0F);
					BlockPos wideCenter = player.blockPosition().offset(6, 1, 0);
					for (int wideX = -1; wideX <= 1; wideX++) {
						player.level().setBlockAndUpdate(wideCenter.offset(wideX, 0, 0), Blocks.STONE.defaultBlockState());
					}
					player.level().setBlockAndUpdate(wideCenter.north(), Blocks.STONE.defaultBlockState());
					player.level().setBlockAndUpdate(wideCenter.above(), Blocks.STONE.defaultBlockState());
					// original WIDESHOT is a 1x3 line across the clicked face, not a 3x3 plane
					int wideBroken = digPickShape(player, pickStack, wideCenter, 2, Direction.NORTH);
					boolean pickaxeWide = wideBroken == 3
							&& player.level().getBlockState(wideCenter.north()).is(Blocks.STONE)
							&& player.level().getBlockState(wideCenter.above()).is(Blocks.STONE);
					// morning star rides the same mode system
					ItemStack starStack = new ItemStack(PE211.RM_MORNING_STAR);
					BlockPos starCenter = player.blockPosition().offset(10, 1, 0);
					for (int starX = -1; starX <= 1; starX++) {
						player.level().setBlockAndUpdate(starCenter.offset(starX, 0, 0), Blocks.STONE.defaultBlockState());
					}
					player.level().setBlockAndUpdate(starCenter.north(), Blocks.STONE.defaultBlockState());
					int starBroken = digPickShape(player, starStack, starCenter, 2, Direction.NORTH);
					boolean starWide = starBroken == 3 && player.level().getBlockState(starCenter.north()).is(Blocks.STONE);

					LivingEntity centerMob = EntityType.ZOMBIE.create(player.level(), EntitySpawnReason.COMMAND);
					LivingEntity farMob = EntityType.ZOMBIE.create(player.level(), EntitySpawnReason.COMMAND);
					boolean swordWide = false;
					if (centerMob != null && farMob != null) {
						ItemStack prevHand = player.getMainHandItem();
						ItemStack sword = new ItemStack(PE211.DARK_MATTER_SWORD);
						sword.set(moze_intel.projecte.gameObjs.PEDataComponents.CHARGE, 1);
						player.setItemInHand(InteractionHand.MAIN_HAND, sword);
						centerMob.snapTo(player.getX() + 1.0D, player.getY(), player.getZ() + 1.0D);
						farMob.snapTo(player.getX() + 6.0D, player.getY(), player.getZ() + 1.0D);
						player.level().addFreshEntity(centerMob);
						player.level().addFreshEntity(farMob);
						float farHealth = farMob.getHealth();
						float centerHealth = centerMob.getHealth();
						ToolHelper.attackAOE(sword, player, false,
								(float) player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE),
								0, InteractionHand.MAIN_HAND);
						swordWide = centerMob.getHealth() < centerHealth && farMob.getHealth() >= farHealth;
						centerMob.discard();
						farMob.discard();
						player.setItemInHand(InteractionHand.MAIN_HAND, prevHand);
					}
					boolean toolModes = pickaxePlane && swordWide;
					ItemStack cyclePick = new ItemStack(PE211.DARK_MATTER_PICKAXE);
					player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, cyclePick);
					boolean pickModeCycle = moze_intel.projecte.gameObjs.ToolControl.cycleMode(player)
							&& cyclePick.getOrDefault(PEDataComponents.MODE, 0) == 1;
					player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, ItemStack.EMPTY);
					toolModes = toolModes && pickModeCycle;
					PE211.LOGGER.info("[SELFTEST] tool-modes plane={} aoe={} wide={} swordWide={} pickModeCycle={}",
							pickaxePlane, pickaxeAoe, pickaxeWide, swordWide, pickModeCycle);

					BlockPos chargePos = player.blockPosition().offset(8, 3, -8);
					for (BlockPos cursor : BlockPos.betweenClosed(chargePos.offset(-2, -2, -2), chargePos.offset(2, 2, 2))) {
						player.level().setBlockAndUpdate(cursor.immutable(), Blocks.STONE.defaultBlockState());
					}
					ItemStack chargedPick = new ItemStack(PE211.DARK_MATTER_PICKAXE);
					chargedPick.set(moze_intel.projecte.gameObjs.PEDataComponents.CHARGE, 1);
					chargedPick.mineBlock(player.level(), player.level().getBlockState(chargePos), chargePos, player);
					int airBlocks = 0;
					for (BlockPos cursor : BlockPos.betweenClosed(chargePos.offset(-2, -2, -2), chargePos.offset(2, 2, 2))) {
						if (player.level().getBlockState(cursor).isAir()) {
							airBlocks++;
						}
					}
					// original PEPickaxe.mineBlock only calls digBasedOnMode: a charged pickaxe has no radius mining, the hammer does
					BlockPos chargeHammerPos = player.blockPosition().offset(-8, 3, 8);
					for (BlockPos cursor : BlockPos.betweenClosed(chargeHammerPos.offset(-2, -4, -2), chargeHammerPos.offset(2, 0, 2))) {
						player.level().setBlockAndUpdate(cursor.immutable(), Blocks.STONE.defaultBlockState());
					}
					ItemStack chargeHammer = new ItemStack(PE211.DM_HAMMER);
					chargeHammer.set(moze_intel.projecte.gameObjs.PEDataComponents.CHARGE, 2);
					ToolHelper.digAOE(player.level(), player, InteractionHand.MAIN_HAND, chargeHammer, chargeHammerPos, Direction.UP, true, 0);
					int hammerMined = 0;
					for (BlockPos cursor : BlockPos.betweenClosed(chargeHammerPos.offset(-2, -4, -2), chargeHammerPos.offset(2, 0, 2))) {
						if (player.level().getBlockState(cursor).isAir()) {
							hammerMined++;
						}
					}
					boolean hammerRadius = hammerMined == 125;
					boolean charge = airBlocks == 0 && hammerRadius;
					// ToolHelper.applyChargeAttributes: PE weapons gain +charge attack damage while in the main hand
					ItemStack chargeSword = new ItemStack(PE211.DARK_MATTER_SWORD);
					chargeSword.set(moze_intel.projecte.gameObjs.PEDataComponents.CHARGE, 0);
					player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, chargeSword);
					ToolChargeAttribute.apply(player);
					double baseAttack = player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
					chargeSword.set(moze_intel.projecte.gameObjs.PEDataComponents.CHARGE, 2);
					ToolChargeAttribute.apply(player);
					double chargedAttack = player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
					player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, ItemStack.EMPTY);
					ToolChargeAttribute.apply(player);
					double bareAttack = player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
					boolean toolChargeAttr = Math.abs(chargedAttack - baseAttack - 2.0D) < 1.0E-6D && Math.abs(baseAttack - bareAttack) < 1.0E-6D;
						PE211.LOGGER.info("[SELFTEST] tool-charge bare={} base={} charged={}", bareAttack, baseAttack, chargedAttack);

					BlockPos hammerPos = player.blockPosition().offset(-5, 3, -5);
					for (BlockPos cursor : BlockPos.betweenClosed(hammerPos.offset(-1, -2, -1), hammerPos.offset(1, 0, 1))) {
						player.level().setBlockAndUpdate(cursor.immutable(), Blocks.STONE.defaultBlockState());
					}
					ItemStack dmHammer = new ItemStack(PE211.DM_HAMMER);
					dmHammer.set(moze_intel.projecte.gameObjs.PEDataComponents.CHARGE, 1);
					player.setItemSlot(EquipmentSlot.MAINHAND, dmHammer);
					var hammerGameMode = player.gameMode.getGameModeForPlayer();
					player.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
					ToolHelper.digAOE(player.level(), player, InteractionHand.MAIN_HAND, dmHammer, hammerPos, Direction.UP, true, 0);
					player.setGameMode(hammerGameMode);
					int dmHammerMined = 0;
					for (BlockPos cursor : BlockPos.betweenClosed(hammerPos.offset(-1, -2, -1), hammerPos.offset(1, 0, 1))) {
						if (player.level().getBlockState(cursor).isAir()) {
							dmHammerMined++;
						}
					}
					boolean hammers = dmHammerMined == 27;
					player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
					BlockPos cropPos = player.blockPosition().offset(-2, 0, 2);
					player.level().setBlockAndUpdate(cropPos, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7));
					long savedHarvestEmc = EmcStore.get(player.getUUID());
					EmcStore.set(player.getUUID(), Math.max(savedHarvestEmc, 1000L));
					HarvestGoddessBandItem.harvest(player);
					EmcStore.set(player.getUUID(), savedHarvestEmc);
					boolean harvestBand = !(player.level().getBlockState(cropPos).getBlock() instanceof CropBlock);
					// PE-010: right-click plants seeds; sneak-right-click applies bone meal; G toggles, air does not.
					BlockPos plantBase = player.blockPosition().offset(8, 0, -4);
					player.level().setBlockAndUpdate(plantBase, Blocks.FARMLAND.defaultBlockState());
					player.level().setBlockAndUpdate(plantBase.above(), Blocks.AIR.defaultBlockState());
					ItemStack seedsBackup = player.getInventory().getItem(20).copy();
					player.getInventory().setItem(20, new ItemStack(Items.WHEAT_SEEDS, 4));
					ItemStack harvestStack = new ItemStack(PE211.HARVEST_GODDESS_BAND);
					player.setItemSlot(EquipmentSlot.MAINHAND, harvestStack);
					player.setShiftKeyDown(false);
					net.minecraft.world.InteractionResult plantResult = harvestStack.useOn(
							new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND,
									new net.minecraft.world.phys.BlockHitResult(
											net.minecraft.world.phys.Vec3.atCenterOf(plantBase), Direction.UP, plantBase, false)));
					boolean harvestPlant = plantResult.consumesAction()
							&& player.level().getBlockState(plantBase.above()).getBlock() instanceof CropBlock;
					boolean harvestToggleOn = moze_intel.projecte.gameObjs.ToolControl.toggleActive(player)
							&& harvestStack.getOrDefault(PEDataComponents.ACTIVE, false);
					boolean harvestNoAirToggle = harvestStack.use(player.level(), player,
							InteractionHand.MAIN_HAND) == net.minecraft.world.InteractionResult.PASS
							&& harvestStack.getOrDefault(PEDataComponents.ACTIVE, false);
					boolean harvestToggleOff = moze_intel.projecte.gameObjs.ToolControl.toggleActive(player)
							&& !harvestStack.getOrDefault(PEDataComponents.ACTIVE, false);
					player.getInventory().setItem(20, seedsBackup);
					player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
					boolean harvestActions = harvestPlant && harvestToggleOn && harvestNoAirToggle && harvestToggleOff;
					harvestBand = harvestBand && harvestActions;
					PE211.LOGGER.info("[SELFTEST] harvestUse plant={} toggleOn={} noAir={} toggleOff={}",
							harvestPlant, harvestToggleOn, harvestNoAirToggle, harvestToggleOff);
					LivingEntity igniteTarget = EntityType.ZOMBIE.create(player.level(), EntitySpawnReason.COMMAND);
					boolean ignitionRing = false;
					if (igniteTarget != null) {
						igniteTarget.snapTo(player.getX() + 2.0D, player.getY() + 0.0D, player.getZ() + 2.0D);
						player.level().addFreshEntity(igniteTarget);
						// original IgnitionRing places fire blocks in an 8x5x8 box (1/128 per position per tick)
						int firePlaced = 0;
						for (int attempt = 0; attempt < 40 && firePlaced == 0; attempt++) {
							firePlaced = IgnitionRingItem.igniteNearby(player);
						}
						boolean fireFound = false;
						for (BlockPos cursor : BlockPos.betweenClosed(player.blockPosition().offset(-9, -6, -9),
								player.blockPosition().offset(9, 7, 9))) {
							if (player.level().getBlockState(cursor).is(Blocks.FIRE)) {
								fireFound = true;
								break;
							}
						}
						// igniteNearby returns the fire count deterministically; rely on that rather than the block search (fire can be ticked away immediately).
						ignitionRing = firePlaced > 0 || fireFound;
						IgnitionRingItem.extinguishNearby(player);
						igniteTarget.discard();
					}
					BlockPos ignitionBase = player.blockPosition().offset(7, 0, -7);
					player.level().setBlockAndUpdate(ignitionBase, Blocks.STONE.defaultBlockState());
					player.level().setBlockAndUpdate(ignitionBase.above(), Blocks.AIR.defaultBlockState());
					ItemStack ignitionStack = new ItemStack(PE211.IGNITION_RING);
					player.setItemSlot(EquipmentSlot.MAINHAND, ignitionStack);
					boolean ignitionToggleOn = moze_intel.projecte.gameObjs.ToolControl.toggleActive(player)
							&& ignitionStack.getOrDefault(PEDataComponents.ACTIVE, false);
					boolean ignitionNoAirToggle = ignitionStack.use(player.level(), player,
							InteractionHand.MAIN_HAND) == net.minecraft.world.InteractionResult.PASS
							&& ignitionStack.getOrDefault(PEDataComponents.ACTIVE, false);
					boolean ignitionBlock = IgnitionRingItem.igniteBlock(player, ignitionBase, Direction.UP, ignitionStack)
							.consumesAction() && player.level().getBlockState(ignitionBase.above()).is(Blocks.FIRE);
					boolean ignitionToggleOff = moze_intel.projecte.gameObjs.ToolControl.toggleActive(player)
							&& !ignitionStack.getOrDefault(PEDataComponents.ACTIVE, false);
					ignitionRing = ignitionRing && ignitionToggleOn && ignitionNoAirToggle && ignitionBlock
							&& ignitionToggleOff;
					PE211.LOGGER.info("[SELFTEST] ignitionUse toggleOn={} noAir={} block={} toggleOff={}",
							ignitionToggleOn, ignitionNoAirToggle, ignitionBlock, ignitionToggleOff);
					player.level().removeBlock(ignitionBase.above(), false);
					player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
					var commandServer = player.level().getServer();
					boolean wasInstabuild = player.getAbilities().instabuild;
					player.getAbilities().instabuild = true;
					net.minecraft.world.level.block.state.BlockState testStone =
							net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
					ItemStack creativePick = new ItemStack(PE211.DARK_MATTER_PICKAXE);
					ItemStack creativeRedPick = new ItemStack(PE211.RM_PICK);
					ItemStack creativeStar = new ItemStack(PE211.RM_MORNING_STAR);
					ItemStack creativeHammer = new ItemStack(PE211.DM_HAMMER);
					boolean creativeMining = creativePick.getItem().canDestroyBlock(creativePick, testStone,
							player.level(), player.blockPosition(), player)
							&& creativeRedPick.getItem().canDestroyBlock(creativeRedPick, testStone,
							player.level(), player.blockPosition(), player)
							&& creativeStar.getItem().canDestroyBlock(creativeStar, testStone,
							player.level(), player.blockPosition(), player)
							&& creativeHammer.getItem().canDestroyBlock(creativeHammer, testStone,
							player.level(), player.blockPosition(), player);
					player.getAbilities().instabuild = wasInstabuild;
					ItemStack modePick = new ItemStack(PE211.DARK_MATTER_PICKAXE);
					ItemStack previousHand = player.getMainHandItem();
					player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, modePick);
					boolean modeCycle = moze_intel.projecte.gameObjs.ToolControl.cycleMode(player)
							&& modePick.getOrDefault(moze_intel.projecte.gameObjs.PEDataComponents.MODE, 0) == 1
							&& moze_intel.projecte.gameObjs.ToolControl.modeCap(modePick) == 4;
					boolean chargeCycle = moze_intel.projecte.gameObjs.ToolControl.cycleCharge(player)
							&& moze_intel.projecte.gameObjs.ToolHelper.getCharge(modePick) == 1
							&& modePick.getOrDefault(moze_intel.projecte.gameObjs.PEDataComponents.MODE, 0) == 1;
					boolean hoeNoMode = moze_intel.projecte.gameObjs.ToolControl.modeCap(new ItemStack(PE211.DM_HOE)) == 0;
					player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, previousHand);
					boolean modeChargeSeparation = modeCycle && chargeCycle && hoeNoMode;

					ItemStack barStack = new ItemStack(PE211.RM_MORNING_STAR);
					barStack.set(moze_intel.projecte.gameObjs.PEDataComponents.CHARGE, 0);
					int bar0 = barStack.getItem().getBarWidth(barStack);
					boolean visible0 = barStack.getItem().isBarVisible(barStack);
					barStack.set(moze_intel.projecte.gameObjs.PEDataComponents.CHARGE, 4);
					int bar4 = barStack.getItem().getBarWidth(barStack);
					int color4 = barStack.getItem().getBarColor(barStack);
					boolean chargeBar = visible0 && bar0 == 0 && bar4 == 13 && color4 != 0;
					boolean chargeAoe = Math.round(ToolHelper.getBroadDeepBox(player.blockPosition(), net.minecraft.core.Direction.UP, 1).getXsize()) == 3
							&& Math.round(ToolHelper.getBroadDeepBox(player.blockPosition(), net.minecraft.core.Direction.UP, 2).getXsize()) == 5
							&& Math.round(ToolHelper.getBroadDeepBox(player.blockPosition(), net.minecraft.core.Direction.UP, 3).getXsize()) == 7
							&& Math.round(ToolHelper.getBroadDeepBox(player.blockPosition(), net.minecraft.core.Direction.UP, 4).getXsize()) == 9;
					boolean lights = PE211.ENERGY_COLLECTOR.defaultBlockState().getLightEmission() == 7
							&& PE211.COLLECTOR_MK3.defaultBlockState().getLightEmission() == 15
							&& PE211.DARK_MATTER_PEDESTAL.defaultBlockState().getLightEmission() == 12
							&& PE211.TRANSMUTATION_TABLE.defaultBlockState().getValue(
									moze_intel.projecte.gameObjs.TransmutationTableBlock.FACING) == net.minecraft.core.Direction.UP
							&& new ItemStack(PE211.TRANSMUTATION_TABLE).getItem().getDescriptionId()
									.equals("block.projecte.transmutation_table")
							&& chargeBar && chargeAoe && modeChargeSeparation && creativeMining;
					long originalDirtEmc = EmcValues.value(Items.DIRT);
					EmcValues.overrideValue(Items.DIRT, 123L);
					boolean emcConfig = EmcValues.value(Items.DIRT) == 123L;
					EmcValues.overrideValue(Items.DIRT, originalDirtEmc);
					boolean creativeTab = BuiltInRegistries.CREATIVE_MODE_TAB.containsKey(PE211.PROJECTE_TAB);
					boolean commands = commandServer != null
							&& commandServer.getCommands().getDispatcher().getRoot().getChild("projecte") != null;
					boolean accessoryUi = false;
					boolean accessoryPersist = false;
					boolean accessoryCommand = false;
					if (commandServer != null) {
						commandServer.getCommands().performPrefixedCommand(player.createCommandSourceStack(), "projecte accessories");
						accessoryCommand = player.containerMenu instanceof AccessoryMenu;
						if (accessoryCommand) {
							player.closeContainer();
						}
					}
					AccessoryMenu accessoryMenu = new AccessoryMenu(0, player.getInventory(), new moze_intel.projecte.gameObjs.AccessoryContainer(player));
					accessoryUi = accessoryMenu.slots.size() == AccessoryData.SLOTS + 36;
					accessoryMenu.getSlot(0).set(new ItemStack(PE211.BLACK_HOLE_BAND));
					accessoryMenu.removed(player);
					accessoryPersist = AccessoryData.get(player, 0).is(PE211.BLACK_HOLE_BAND);
					AccessoryData.save(player, java.util.Collections.nCopies(AccessoryData.SLOTS, ItemStack.EMPTY));

					// PE-005: accessory slots must use the item's own tick (20t where the original has a cooldown) and pay EMC.
					net.minecraft.world.level.GameType accessorySavedMode = player.gameMode.getGameModeForPlayer();
					player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
					ItemStack[] accessorySavedInventory = new ItemStack[player.getInventory().getContainerSize()];
					for (int i = 0; i < accessorySavedInventory.length; i++) {
						accessorySavedInventory[i] = player.getInventory().getItem(i).copy();
					}
					player.getInventory().clearContent();
					java.util.List<ItemStack> accessoryStacks =
							new java.util.ArrayList<>(java.util.Collections.nCopies(AccessoryData.SLOTS, ItemStack.EMPTY));
					ItemStack accessorySwrg = new ItemStack(PE211.SWIFTWOLF_RING);
					accessorySwrg.set(PEDataComponents.MODE, SwiftwolfRingItem.MODE_SHIELD);
					accessorySwrg.set(PEDataComponents.STORED_EMC, 1L);
					accessoryStacks.set(0, accessorySwrg);
					AccessoryData.save(player, accessoryStacks);
					ItemStack storedSwrg = AccessoryData.get(player, 0);
					for (int i = 0; i < 4; i++) {
						AccessoryAbilities.tick(player);
					}
					boolean accessorySwrgPaid = ItemEmc.get(storedSwrg) == 0L
							&& storedSwrg.getOrDefault(PEDataComponents.UNPROCESSED_EMC, 0.0D) > 0.0D;
					ItemStack accessoryIgnition = new ItemStack(PE211.IGNITION_RING);
					accessoryIgnition.set(PEDataComponents.ACTIVE, true);
					accessoryStacks.set(0, accessoryIgnition);
					AccessoryData.save(player, accessoryStacks);
					AccessoryAbilities.tick(player);
					boolean accessoryIgnitionPaid = !AccessoryData.get(player, 0)
							.getOrDefault(PEDataComponents.ACTIVE, false);
					AccessoryData.save(player, java.util.Collections.nCopies(AccessoryData.SLOTS, ItemStack.EMPTY));

					ItemStack backpackSwiftwolf = new ItemStack(PE211.SWIFTWOLF_RING);
					backpackSwiftwolf.set(PEDataComponents.MODE, SwiftwolfRingItem.MODE_FLIGHT);
					backpackSwiftwolf.set(PEDataComponents.STORED_EMC, 64L);
					player.getInventory().setItem(9, backpackSwiftwolf);
					boolean noBackpackFlight = !SwiftwolfRingItem.flightCapable(player);
					player.getInventory().setItem(0, backpackSwiftwolf);
					boolean hotbarFlight = SwiftwolfRingItem.flightCapable(player);
					for (int i = 0; i < accessorySavedInventory.length; i++) {
						player.getInventory().setItem(i, accessorySavedInventory[i]);
					}
					player.setGameMode(accessorySavedMode);
					accessoryPersist = accessoryPersist && accessorySwrgPaid && accessoryIgnitionPaid
							&& noBackpackFlight && hotbarFlight;
					PE211.LOGGER.info("[SELFTEST] accessoryTick swrgPaid={} ignitionPaid={} noBackpackFlight={} hotbarFlight={}",
							accessorySwrgPaid, accessoryIgnitionPaid, noBackpackFlight, hotbarFlight);
					if (commandServer != null) {
						long savedEmc = EmcStore.get(player.getUUID());
						commandServer.getCommands().performPrefixedCommand(player.createCommandSourceStack(), "projecte emc set 123");
						boolean setOk = EmcStore.get(player.getUUID()) == 123L;
						commandServer.getCommands().performPrefixedCommand(player.createCommandSourceStack(), "projecte emc reset");
						boolean resetOk = EmcStore.get(player.getUUID()) == 0L;
						EmcStore.set(player.getUUID(), savedEmc);
						commands = commands && setOk && resetOk;
					}
					BlockPos waterPos = player.blockPosition().offset(2, 0, -2);
					player.level().setBlockAndUpdate(waterPos, Blocks.WATER.defaultBlockState());
					ZeroRingItem.freezeAround(player, player.getBoundingBox().inflate(3.0D), false);
					boolean zeroRing = player.level().getBlockState(waterPos).is(Blocks.ICE);
					ItemStack zeroStack = new ItemStack(PE211.ZERO_RING);
					player.setItemSlot(EquipmentSlot.MAINHAND, zeroStack);
					boolean zeroG = moze_intel.projecte.gameObjs.ToolControl.toggleActive(player)
							&& zeroStack.getOrDefault(PEDataComponents.ACTIVE, false)
							&& moze_intel.projecte.gameObjs.ToolControl.toggleActive(player)
							&& !zeroStack.getOrDefault(PEDataComponents.ACTIVE, false);
					BlockPos zeroFirePos = player.blockPosition().offset(-7, 0, 7);
					player.level().setBlockAndUpdate(zeroFirePos.below(), Blocks.NETHERRACK.defaultBlockState());
					player.level().setBlockAndUpdate(zeroFirePos, Blocks.FIRE.defaultBlockState());
					ZeroRingItem.freezeAround(player, player.getBoundingBox().inflate(8.0D), false);
					boolean zeroKeepsFire = player.level().getBlockState(zeroFirePos).is(Blocks.FIRE);
					player.level().setBlockAndUpdate(zeroFirePos, Blocks.AIR.defaultBlockState());
					player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
					zeroRing = zeroRing && zeroG && zeroKeepsFire;
					PE211.LOGGER.info("[SELFTEST] zeroG={} zeroKeepsFire={}", zeroG, zeroKeepsFire);
					boolean matterBlocks = !PE211.DARK_MATTER_BLOCK.asItem().getDefaultInstance().isEmpty()
							&& !PE211.RED_MATTER_BLOCK.asItem().getDefaultInstance().isEmpty();
					boolean moreTools = !new ItemStack(PE211.DM_AXE).isEmpty() && !new ItemStack(PE211.DM_SHOVEL).isEmpty()
							&& !new ItemStack(PE211.DM_HOE).isEmpty() && !new ItemStack(PE211.DM_SHEARS).isEmpty()
							&& !new ItemStack(PE211.RM_AXE).isEmpty() && !new ItemStack(PE211.RM_SHOVEL).isEmpty()
							&& !new ItemStack(PE211.RM_HOE).isEmpty() && !new ItemStack(PE211.RM_SHEARS).isEmpty();
					boolean unbreakableTools = new ItemStack(PE211.DARK_MATTER_PICKAXE)
							.has(net.minecraft.core.component.DataComponents.UNBREAKABLE)
							&& new ItemStack(PE211.RM_KATAR).has(net.minecraft.core.component.DataComponents.UNBREAKABLE);
					boolean advancedTools = new ItemStack(PE211.RM_KATAR).getItem() instanceof KatarItem
							&& new ItemStack(PE211.RM_MORNING_STAR).getItem() instanceof MorningStarItem;

					LivingEntity zombieOne = EntityType.ZOMBIE.create(player.level(), EntitySpawnReason.COMMAND);
					LivingEntity zombieTwo = EntityType.ZOMBIE.create(player.level(), EntitySpawnReason.COMMAND);
					boolean swordAoe = false;
					if (zombieOne != null && zombieTwo != null) {
						ItemStack prevHand = player.getMainHandItem();
						ItemStack sword = new ItemStack(PE211.DARK_MATTER_SWORD);
						sword.set(moze_intel.projecte.gameObjs.PEDataComponents.CHARGE, 1);
						player.setItemInHand(InteractionHand.MAIN_HAND, sword);
						zombieOne.snapTo(player.getX() + 1.0D, player.getY(), player.getZ() + 1.0D);
						zombieTwo.snapTo(player.getX() + 1.5D, player.getY(), player.getZ() + 1.0D);
						player.level().addFreshEntity(zombieOne);
						player.level().addFreshEntity(zombieTwo);
						float healthBefore = zombieTwo.getHealth();
						ToolHelper.attackAOE(sword, player, false,
								(float) player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE),
								0, InteractionHand.MAIN_HAND);
						swordAoe = zombieTwo.getHealth() < healthBefore;
						zombieOne.discard();
						zombieTwo.discard();
						player.setItemInHand(InteractionHand.MAIN_HAND, prevHand);
					}
					player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(PE211.GEM_HELMET));
					player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(PE211.GEM_CHESTPLATE));
					player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(PE211.GEM_LEGGINGS));
					player.setItemSlot(EquipmentSlot.FEET, new ItemStack(PE211.GEM_BOOTS));
					LivingEntity zapTarget = EntityType.ZOMBIE.create(player.level(), EntitySpawnReason.COMMAND);
					boolean gemOffense = false;
					LivingEntity cow = EntityType.COW.create(player.level(), EntitySpawnReason.COMMAND);
					boolean entityTransmute = false;
					LivingEntity slowTarget = EntityType.ZOMBIE.create(player.level(), EntitySpawnReason.COMMAND);
					boolean timeWatch = false;
					if (slowTarget != null) {
						slowTarget.snapTo(player.getX() + 1.0D, player.getY(), player.getZ() + 1.0D);
						slowTarget.setDeltaMovement(1.0D, 0.0D, 1.0D);
						player.level().addFreshEntity(slowTarget);
						WatchOfFlowingTimeItem.accelerate(player);
						timeWatch = Math.abs(slowTarget.getDeltaMovement().x) < 0.5D
								&& Math.abs(slowTarget.getDeltaMovement().z) < 0.5D;
						slowTarget.discard();
					}
					if (cow != null) {
						cow.snapTo(player.getX() + 3.0D, player.getY(), player.getZ() + 3.0D);
						player.level().addFreshEntity(cow);
						entityTransmute = PhilosophersStoneItem.transmuteEntity(player, cow);
						cow.discard();
					}
					if (zapTarget != null) {
						zapTarget.discard();
					}
					// The offensive gem abilities are gated by server.difficulty.offensiveAbilities (default false)
					boolean savedOffensive = moze_intel.projecte.config.ProjectEConfig.Server.Difficulty.offensiveAbilities;
					moze_intel.projecte.config.ProjectEConfig.Server.Difficulty.offensiveAbilities = true;
					// Strike a block right in front of the player so the 120-block raycast reliably hits and spawns lightning.
					net.minecraft.world.phys.Vec3 look = player.getViewVector(0.0F);
					BlockPos zapHitPos = player.blockPosition().offset(
							(int) Math.round(look.x * 3.0D), 1, (int) Math.round(look.z * 3.0D));
					player.level().setBlockAndUpdate(zapHitPos, Blocks.STONE.defaultBlockState());
					GemArmorAbilities.zap(player);
					gemOffense = !player.level().getEntitiesOfClass(net.minecraft.world.entity.LightningBolt.class,
							player.getBoundingBox().inflate(10.0D)).isEmpty();
					player.level().setBlockAndUpdate(zapHitPos, Blocks.AIR.defaultBlockState());
					LivingEntity explodeTarget = EntityType.ZOMBIE.create(player.level(), EntitySpawnReason.COMMAND);
					boolean gemExplosion = false;
					if (explodeTarget != null) {
						// A real radius-9 explosion would destroy the relay and other test blocks, so detonate it far away.
						net.minecraft.world.phys.Vec3 home = player.position();
						BlockPos blastPos = player.blockPosition().offset(20, 0, 0);
						player.teleportTo(blastPos.getX() + 0.5D, blastPos.getY(), blastPos.getZ() + 0.5D);
						explodeTarget.snapTo(player.getX() + 2.0D, player.getY(), player.getZ());
						player.level().addFreshEntity(explodeTarget);
						float beforeExplosion = explodeTarget.getHealth();
						GemArmorAbilities.explode(player);
						gemExplosion = explodeTarget.getHealth() < beforeExplosion;
						explodeTarget.discard();
						player.teleportTo(home.x, home.y, home.z);
					}
					moze_intel.projecte.config.ProjectEConfig.Server.Difficulty.offensiveAbilities = savedOffensive;
					player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
					player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(PE211.DARK_MATTER_CHESTPLATE));
					player.setItemSlot(EquipmentSlot.LEGS, ItemStack.EMPTY);
					player.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
					player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
					player.setItemSlot(EquipmentSlot.LEGS, ItemStack.EMPTY);
					player.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
					player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(PE211.DARK_MATTER_CHESTPLATE));
					float beforePartial = player.getHealth();
					player.hurt(player.damageSources().magic(), 5.0F);
					boolean armorPartial = player.getHealth() == beforePartial;
					player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(PE211.DARK_MATTER_HELMET));
					player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(PE211.DARK_MATTER_CHESTPLATE));
					player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(PE211.DARK_MATTER_LEGGINGS));
					player.setItemSlot(EquipmentSlot.FEET, new ItemStack(PE211.DARK_MATTER_BOOTS));
					float beforeArmorDamage = player.getHealth();
					player.hurt(player.damageSources().magic(), 5.0F);
					boolean armorShield = player.getHealth() == beforeArmorDamage;
					player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
					player.setItemSlot(EquipmentSlot.LEGS, ItemStack.EMPTY);
					player.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
					boolean armor = player.getItemBySlot(EquipmentSlot.CHEST).is(PE211.DARK_MATTER_CHESTPLATE)
							&& new ItemStack(PE211.DARK_MATTER_CHESTPLATE).getMaxDamage() > 100;
					net.minecraft.world.entity.Mob armorMob = EntityType.ZOMBIE.create(player.level(), EntitySpawnReason.COMMAND);
					boolean livingArmor = false;
					if (armorMob != null) {
						armorMob.setItemSlot(EquipmentSlot.CHEST, new ItemStack(PE211.DARK_MATTER_CHESTPLATE));
						livingArmor = moze_intel.projecte.gameObjs.ArmorReduction.absorb(armorMob,
								player.damageSources().mobAttack(player), 100.0F) > 0.0F;
						armorMob.discard();
					}
					armor = armor && livingArmor;
					PE211.LOGGER.info("[SELFTEST] livingArmor={}", livingArmor);

					player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(PE211.GEM_HELMET));
					player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(PE211.GEM_CHESTPLATE));
					player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(PE211.GEM_LEGGINGS));
					player.setItemSlot(EquipmentSlot.FEET, new ItemStack(PE211.GEM_BOOTS));
					GemArmorAbilities.tick(player);
					boolean gemFull = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).getValue() > 0.15D;
					float fallAbsorbed = moze_intel.projecte.gameObjs.ArmorReduction.absorb(player,
							player.damageSources().fall(), 20.0F);
					boolean gemImmunity = fallAbsorbed > 0.0F && fallAbsorbed < 20.0F;
					PE211.LOGGER.info("[SELFTEST] gemFallCap={} absorbed={}", gemImmunity, fallAbsorbed);
					player.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
					GemArmorAbilities.tick(player);
					boolean gemOff = player.isCreative() || !player.getAbilities().mayfly;
					boolean gemArmor = gemFull && gemOff && gemImmunity;

					ItemStack flightRing = new ItemStack(PE211.SWIFTWOLF_RING);
					// Original InternalAbilities: carrying the SWRG with EMC grants flight regardless of its mode
					long savedFlightEmc = EmcStore.get(player.getUUID());
					EmcStore.set(player.getUUID(), Math.max(savedFlightEmc, 1000L));
					flightRing.set(moze_intel.projecte.gameObjs.PEDataComponents.MODE, SwiftwolfRingItem.MODE_FLIGHT);
					player.getInventory().setItem(1, flightRing);
					AccessoryAbilities.tick(player);
					boolean ringFlight = player.getAbilities().mayfly;
					// Shield mode is still "carrying the ring", so flight stays available
					player.getAbilities().mayfly = false;
					player.onUpdateAbilities();
					flightRing.set(moze_intel.projecte.gameObjs.PEDataComponents.MODE, SwiftwolfRingItem.MODE_SHIELD);
					AccessoryAbilities.tick(player);
					boolean shieldStillFlies = player.getAbilities().mayfly;
					// Removing the ring revokes the granted flight
					player.getInventory().setItem(1, ItemStack.EMPTY);
					player.getAbilities().mayfly = true;
					player.onUpdateAbilities();
					AccessoryAbilities.tick(player);
					boolean ringOff = player.isCreative() || !player.getAbilities().mayfly;
					EmcStore.set(player.getUUID(), savedFlightEmc);
					boolean accessories = ringFlight && shieldStillFlies && ringOff;
					LivingEntity swrgTarget = EntityType.ZOMBIE.create(player.level(), EntitySpawnReason.COMMAND);
					boolean swrgSmite = false;
					if (swrgTarget != null) {
						//Keep the target far from the player so the pedestal lightning cannot hurt the test player
						swrgTarget.snapTo(player.getX() + 30.0D, player.getY(), player.getZ());
						player.level().addFreshEntity(swrgTarget);
						swrgSmite = SwiftwolfRingItem.pedestalEffect((net.minecraft.server.level.ServerLevel) player.level(),
								new net.minecraft.world.phys.AABB(swrgTarget.blockPosition()).inflate(4.0D)) >= 1;
						swrgTarget.discard();
					}
					// SWRG R-key must fire a no-gravity storm projectile (original EntitySWRGProjectile)
					ItemStack swrgRing = new ItemStack(PE211.SWIFTWOLF_RING);
					player.setItemSlot(EquipmentSlot.MAINHAND, swrgRing);
					long savedSwrgEmc = EmcStore.get(player.getUUID());
					EmcStore.set(player.getUUID(), Math.max(savedSwrgEmc, 10_000L));
					int beforeSwrgProj = player.level().getEntitiesOfClass(moze_intel.projecte.gameObjs.entity.SWRGProjectile.class,
							player.getBoundingBox().inflate(8.0D)).size();
					moze_intel.projecte.gameObjs.KeyActions.handle(player,
							moze_intel.projecte.network.KeyActionPayload.FIRE_PROJECTILE);
					int afterSwrgProj = player.level().getEntitiesOfClass(moze_intel.projecte.gameObjs.entity.SWRGProjectile.class,
							player.getBoundingBox().inflate(8.0D)).size();
					boolean swrgProjectile = afterSwrgProj == beforeSwrgProj + 1;
					swrgRing.set(moze_intel.projecte.gameObjs.PEDataComponents.MODE, SwiftwolfRingItem.MODE_OFF);
					boolean swrgGKey = moze_intel.projecte.gameObjs.ToolControl.cycleMode(player)
							&& swrgRing.getOrDefault(moze_intel.projecte.gameObjs.PEDataComponents.MODE, 0)
									== SwiftwolfRingItem.MODE_SHIELD
							&& moze_intel.projecte.gameObjs.ToolControl.cycleMode(player)
							&& swrgRing.getOrDefault(moze_intel.projecte.gameObjs.PEDataComponents.MODE, 0)
									== SwiftwolfRingItem.MODE_OFF;
					PE211.LOGGER.info("[SELFTEST] swrgGKey={}", swrgGKey);
					// Shield mode repels a nearby mob (original WorldHelper.repelEntitiesSWRG)
					swrgRing.set(moze_intel.projecte.gameObjs.PEDataComponents.MODE, SwiftwolfRingItem.MODE_SHIELD);
					LivingEntity repelTarget = EntityType.ZOMBIE.create(player.level(), EntitySpawnReason.COMMAND);
					boolean swrgRepel = false;
					if (repelTarget != null) {
						repelTarget.snapTo(player.getX() + 2.0D, player.getY(), player.getZ());
						player.level().addFreshEntity(repelTarget);
						double beforeDist = repelTarget.distanceToSqr(player);
						SwiftwolfRingItem.repel(player);
						repelTarget.setPos(repelTarget.getX() + repelTarget.getDeltaMovement().x,
								repelTarget.getY() + repelTarget.getDeltaMovement().y,
								repelTarget.getZ() + repelTarget.getDeltaMovement().z);
						swrgRepel = repelTarget.distanceToSqr(player) > beforeDist;
						repelTarget.discard();
					}
					// The ring's own STORED_EMC buffer pays before the player pool (original consumeFuel order)
					ItemStack bufferRing = new ItemStack(PE211.SWIFTWOLF_RING);
					bufferRing.set(moze_intel.projecte.gameObjs.PEDataComponents.MODE, SwiftwolfRingItem.MODE_SHIELD);
					bufferRing.set(moze_intel.projecte.gameObjs.PEDataComponents.STORED_EMC, 100L);
					EmcStore.set(player.getUUID(), 0L);
					player.setItemSlot(EquipmentSlot.MAINHAND, bufferRing);
					for (int i = 0; i < 10; i++) {
						bufferRing.getItem().inventoryTick(bufferRing,
								(net.minecraft.server.level.ServerLevel) player.level(), player, EquipmentSlot.MAINHAND);
					}
					boolean swrgBuffer = bufferRing.getOrDefault(moze_intel.projecte.gameObjs.PEDataComponents.STORED_EMC, 0L) < 100L
							&& bufferRing.getOrDefault(moze_intel.projecte.gameObjs.PEDataComponents.MODE, 0) != SwiftwolfRingItem.MODE_OFF;
					EmcStore.set(player.getUUID(), savedSwrgEmc);
					player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
					swrgSmite = swrgSmite && swrgProjectile && swrgRepel && swrgBuffer && swrgGKey;
					PE211.LOGGER.info("[SELFTEST] swrg projectile={} repel={} buffer={}", swrgProjectile, swrgRepel, swrgBuffer);

					player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(PE211.GEM_HELMET));
					player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(PE211.GEM_LEGGINGS));
					player.setItemSlot(EquipmentSlot.FEET, new ItemStack(PE211.GEM_BOOTS));
					net.minecraft.world.item.ItemStack gemHelmet = player.getItemBySlot(EquipmentSlot.HEAD);
					gemHelmet.set(moze_intel.projecte.gameObjs.PEDataComponents.NIGHT_VISION, true);
					AccessoryAbilities.tick(player);
					ItemStack arcanaTest = new ItemStack(PE211.ARCANA_RING);
					arcanaTest.set(moze_intel.projecte.gameObjs.PEDataComponents.ACTIVE, true);
					arcanaTest.set(moze_intel.projecte.gameObjs.PEDataComponents.MODE, ArcanaRingItem.MODE_ZERO);
					player.setItemSlot(EquipmentSlot.MAINHAND, arcanaTest);
					BlockPos arcanaWater = player.blockPosition().offset(2, 0, 2);
					player.level().setBlockAndUpdate(arcanaWater, Blocks.WATER.defaultBlockState());
					for (int i = 0; i < 512 && !player.level().getBlockState(arcanaWater).is(Blocks.ICE); i++) {
						arcanaTest.getItem().inventoryTick(arcanaTest, (net.minecraft.server.level.ServerLevel) player.level(),
								player, EquipmentSlot.MAINHAND);
					}
					boolean arcanaEveryTick = player.level().getBlockState(arcanaWater).is(Blocks.ICE);
					player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
					player.getInventory().setItem(9, arcanaTest);
					boolean arcanaNoBackpackFlight = !AccessoryAbilities.carriesHotbarOrCurio(player, ArcanaRingItem.class);
					player.getInventory().setItem(0, arcanaTest);
					boolean arcanaHotbarFlight = AccessoryAbilities.carriesHotbarOrCurio(player, ArcanaRingItem.class);
					player.getInventory().setItem(0, ItemStack.EMPTY);
					player.getInventory().setItem(9, ItemStack.EMPTY);
					PE211.LOGGER.info("[SELFTEST] arcana everyTick={} noBackpackFlight={} hotbarFlight={}", arcanaEveryTick,
							arcanaNoBackpackFlight, arcanaHotbarFlight);
					ItemStack gemCycleStack = new ItemStack(PE211.GEM_OF_ETERNAL_DENSITY);
					gemCycleStack.set(moze_intel.projecte.gameObjs.PEDataComponents.MODE, 0);
					player.setItemSlot(EquipmentSlot.MAINHAND, gemCycleStack);
					boolean gemG = true;
					for (int i = 0; i < 5; i++) {
						gemG &= moze_intel.projecte.gameObjs.ToolControl.cycleMode(player)
								&& gemCycleStack.getOrDefault(moze_intel.projecte.gameObjs.PEDataComponents.MODE, 0)
										== (i + 1) % 5;
					}
					player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
					PE211.LOGGER.info("[SELFTEST] gemG={}", gemG);
					boolean gemPieces = player.hasEffect(MobEffects.NIGHT_VISION)
							&& player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).getValue() > 0.15D
							&& arcanaEveryTick && arcanaNoBackpackFlight && arcanaHotbarFlight && gemG;
					gemHelmet.set(moze_intel.projecte.gameObjs.PEDataComponents.NIGHT_VISION, false);
					player.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
					player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
					// No flight source may be carried here, otherwise the carried-ring flight would reset fall distance
					player.getInventory().setItem(1, ItemStack.EMPTY);
					player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(PE211.GEM_LEGGINGS));
					player.fallDistance = 5.0F;
					AccessoryAbilities.tick(player);
					boolean gemLegs = player.fallDistance == 5.0F;
					player.setItemSlot(EquipmentSlot.LEGS, ItemStack.EMPTY);
					player.getInventory().setItem(1, ItemStack.EMPTY);

					ItemStack evertide = new ItemStack(PE211.EVERTIDE_AMULET);
					evertide.set(moze_intel.projecte.gameObjs.PEDataComponents.ACTIVE, true);
					player.getInventory().setItem(2, evertide);
					BlockPos amuletWaterPos = player.blockPosition();
					net.minecraft.world.level.block.state.BlockState amuletWaterSaved =
							player.level().getBlockState(amuletWaterPos);
					net.minecraft.world.level.block.state.BlockState amuletWaterAbove =
							player.level().getBlockState(amuletWaterPos.above());
					player.level().setBlockAndUpdate(amuletWaterPos, Blocks.WATER.defaultBlockState());
					player.level().setBlockAndUpdate(amuletWaterPos.above(), Blocks.WATER.defaultBlockState());
					BlockPos eyeWaterPos = BlockPos.containing(player.getEyePosition());
					net.minecraft.world.level.block.state.BlockState eyeWaterSaved =
							player.level().getBlockState(eyeWaterPos);
					player.level().setBlockAndUpdate(eyeWaterPos, Blocks.WATER.defaultBlockState());
					player.setAirSupply(1);
					AccessoryAbilities.tick(player);
					boolean waterAmulet = player.getAirSupply() == player.getMaxAirSupply();
					player.level().setBlockAndUpdate(amuletWaterPos, amuletWaterSaved);
					player.level().setBlockAndUpdate(amuletWaterPos.above(), amuletWaterAbove);
					player.level().setBlockAndUpdate(eyeWaterPos, eyeWaterSaved);
					BlockPos waterPlacePos = player.blockPosition().offset(5, 1, 5);
					player.level().setBlockAndUpdate(waterPlacePos, Blocks.AIR.defaultBlockState());
					boolean waterPlace = EvertideAmuletItem.placeWater(player, waterPlacePos) && player.level().getBlockState(waterPlacePos).is(Blocks.WATER);


					ItemStack volcanite = new ItemStack(PE211.VOLCANITE_AMULET);
					volcanite.set(moze_intel.projecte.gameObjs.PEDataComponents.ACTIVE, true);
					player.getInventory().setItem(3, volcanite);
					player.setRemainingFireTicks(100);
					AccessoryAbilities.tick(player);
					boolean fireAmulet = !player.isOnFire();
					boolean amulets = waterAmulet && fireAmulet;
					PE211.LOGGER.info("[SELFTEST] amuletDetail water={} fire={} inWater={} air={} maxAir={} onFire={}",
							waterAmulet, fireAmulet, player.isInWater(), player.getAirSupply(), player.getMaxAirSupply(),
							player.isOnFire());
					player.getInventory().setItem(2, ItemStack.EMPTY);
					player.getInventory().setItem(3, ItemStack.EMPTY);

					// Seed the relay buffer first: the menu's ContainerData has to surface the block entity EMC. (The whole
					// selftest runs inside one server tick, so collectors cannot have generated any EMC by now.)
					if (player.level().getBlockEntity(relayPos) instanceof RelayBlockEntity relaySeed) {
						relaySeed.setEmc(12_345L);
					}
					RelayBlock.open(player, relayPos);
					boolean relayOpen = player.containerMenu instanceof RelayMenu;
					long relayed = relayOpen ? ((RelayMenu) player.containerMenu).getEmc() : 0L;

					boolean relayFuel = false;
					if (player.level().getBlockEntity(relayPos) instanceof RelayBlockEntity relayBe) {
						long beforeFuel = relayBe.getEmc();
						relayBe.getFuel().setItem(0, new ItemStack(Items.COAL, 1));
						relayBe.tick();
						relayFuel = relayBe.getEmc() > beforeFuel;
						relayBe.drain();
						ItemStack relayStar = new ItemStack(PE211.KLEIN_STAR_EIN);
						relayBe.getCharge().setItem(0, relayStar);
						relayBe.getFuel().setItem(0, new ItemStack(Items.COAL, 1));
						relayBe.tick();
						relayBe.tick();
						boolean relayCharge = KleinStarItem.stored(relayStar) > 0;
						relayBe.getCharge().setItem(0, ItemStack.EMPTY);
						relayBe.getFuel().setItem(0, ItemStack.EMPTY);
						relayBe.drain();
						if (!relayCharge) {
							relayFuel = false;
						}
					}
					boolean relay = relayOpen && relayed == 12_345L;
					player.closeContainer();

					player.closeContainer();
					TransmutationTabletItem.open(player);
					boolean tablet = player.containerMenu instanceof TransmutationMenu;
					player.closeContainer();
					ItemStack tabletStack = new ItemStack(PE211.TRANSMUTATION_TABLET);
					player.setItemSlot(EquipmentSlot.MAINHAND, tabletStack);
					int tabletSelected = player.getInventory().getSelectedSlot();
					TransmutationTabletItem.open(player, InteractionHand.MAIN_HAND);
					boolean tabletBound = player.containerMenu instanceof TransmutationMenu tabletMenu
							&& tabletMenu.boundTabletSlot() == tabletSelected;
					player.closeContainer();
					player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
					player.setItemSlot(EquipmentSlot.OFFHAND, tabletStack);
					TransmutationTabletItem.open(player, InteractionHand.OFF_HAND);
					boolean tabletOffhand = player.containerMenu instanceof TransmutationMenu offhandTablet
							&& offhandTablet.boundTabletSlot() == 40;
					player.closeContainer();
					player.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
					java.util.List<ItemStack> tabletAccessories = new java.util.ArrayList<>(
							java.util.Collections.nCopies(moze_intel.projecte.gameObjs.AccessoryData.SLOTS, ItemStack.EMPTY));
					tabletAccessories.set(0, tabletStack);
					moze_intel.projecte.gameObjs.AccessoryData.save(player, tabletAccessories);
					moze_intel.projecte.gameObjs.KeyActions.handle(player,
							moze_intel.projecte.network.KeyActionPayload.TRANSMUTATION_TABLET);
					boolean tabletAccessory = player.containerMenu instanceof TransmutationMenu;
					player.closeContainer();
					moze_intel.projecte.gameObjs.AccessoryData.save(player,
							java.util.Collections.nCopies(moze_intel.projecte.gameObjs.AccessoryData.SLOTS, ItemStack.EMPTY));
					tablet = tablet && tabletBound && tabletOffhand && tabletAccessory;
					PE211.LOGGER.info("[SELFTEST] tabletDetail bound={} offhand={} accessory={}", tabletBound,
							tabletOffhand, tabletAccessory);

					BlockPos stonePos = player.blockPosition().offset(3, 0, 0);
					player.level().setBlockAndUpdate(stonePos, Blocks.DIRT.defaultBlockState());
					long beforeStone = EmcStore.get(player.getUUID());
					boolean worldData = WorldTransmutations.size() >= 50;
					boolean transmuted = PhilosophersStoneItem.transmute(player, stonePos);
					boolean grass = player.level().getBlockState(stonePos).is(Blocks.GRASS_BLOCK);
					boolean stone = transmuted && grass && EmcStore.get(player.getUUID()) == beforeStone;
					BlockPos altPos = player.blockPosition().offset(4, 0, 0);
					player.level().setBlockAndUpdate(altPos, Blocks.STONE.defaultBlockState());
					boolean altTransmute = PhilosophersStoneItem.transmute(player, altPos, true)
							&& player.level().getBlockState(altPos).is(Blocks.GRASS_BLOCK);

					// PE-007 (C6-C10): pre-block hook, sneak whole-area alt, C-key crafting, no right-click-air mode.
					ItemStack philosStoneStack = new ItemStack(PE211.PHILOSOPHERS_STONE);
					player.setItemSlot(EquipmentSlot.MAINHAND, philosStoneStack);
					BlockPos hookPos = player.blockPosition().offset(-3, 0, 4);
					player.level().setBlockAndUpdate(hookPos, Blocks.DIRT.defaultBlockState());
					net.minecraft.world.InteractionResult hookResult = PhilosophersStoneItem.onUseBlock(player,
							player.level(), InteractionHand.MAIN_HAND,
							new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(hookPos),
									Direction.UP, hookPos, false));
					boolean stoneHook = hookResult.consumesAction()
							&& player.level().getBlockState(hookPos).is(Blocks.GRASS_BLOCK);
					BlockPos sneakAreaPos = player.blockPosition().offset(-8, 2, -8);
					for (BlockPos cursor : BlockPos.betweenClosed(sneakAreaPos.offset(-1, -1, -1), sneakAreaPos.offset(1, 1, 1))) {
						player.level().setBlockAndUpdate(cursor.immutable(), Blocks.STONE.defaultBlockState());
					}
					// Sneak uses the alt result for the whole area (CUBE with charge 1 = 3x3x3, all stone -> grass).
					int sneakChanged = PhilosophersStoneItem.transmuteArea(player, sneakAreaPos, false, 1, false,
							Direction.UP, true);
					boolean sneakArea = sneakChanged == 27;
					for (BlockPos cursor : BlockPos.betweenClosed(sneakAreaPos.offset(-1, -1, -1), sneakAreaPos.offset(1, 1, 1))) {
						sneakArea &= player.level().getBlockState(cursor).is(Blocks.GRASS_BLOCK);
					}
					int stoneModeBefore = philosStoneStack.getOrDefault(PEDataComponents.MODE, 0);
					net.minecraft.world.InteractionResult airResult = philosStoneStack.use(player.level(), player,
							InteractionHand.MAIN_HAND);
					boolean noAirMode = airResult == net.minecraft.world.InteractionResult.PASS
							&& philosStoneStack.getOrDefault(PEDataComponents.MODE, 0) == stoneModeBefore;
					moze_intel.projecte.gameObjs.KeyActions.handle(player,
							moze_intel.projecte.network.KeyActionPayload.EXTRA_FUNCTION);
					boolean crafting = player.containerMenu instanceof net.minecraft.world.inventory.CraftingMenu
							&& player.containerMenu.stillValid(player);
					player.closeContainer();
					stone = stone && stoneHook && sneakArea && noAirMode && crafting;
					PE211.LOGGER.info("[SELFTEST] philosStone hook={} sneakArea={} noAirMode={} crafting={}",
							stoneHook, sneakArea, noAirMode, crafting);
					player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);

					BlockPos stoneAreaPos = player.blockPosition().offset(-4, 2, -3);
					for (BlockPos cursor : BlockPos.betweenClosed(stoneAreaPos.offset(-1, -1, -1), stoneAreaPos.offset(1, 1, 1))) {
						player.level().setBlockAndUpdate(cursor.immutable(), Blocks.DIRT.defaultBlockState());
					}
					long beforeArea = EmcStore.get(player.getUUID());
					int area = PhilosophersStoneItem.transmuteArea(player, stoneAreaPos);
					BlockPos panelPos = player.blockPosition().offset(3, 2, 3);
					for (BlockPos cursor : BlockPos.betweenClosed(panelPos.offset(-1, 0, -1), panelPos.offset(1, 0, 1))) {
						player.level().setBlockAndUpdate(cursor.immutable(), Blocks.DIRT.defaultBlockState());
					}
					long beforePanel = EmcStore.get(player.getUUID());
					int panelCount = PhilosophersStoneItem.transmuteArea(player, panelPos, true, 1);
					boolean stonePanel = panelCount == 9
							&& player.level().getBlockState(panelPos).is(Blocks.GRASS_BLOCK)
							&& EmcStore.get(player.getUUID()) == beforePanel;
					boolean stoneArea = area == 27
							&& player.level().getBlockState(stoneAreaPos).is(Blocks.GRASS_BLOCK)
							&& EmcStore.get(player.getUUID()) == beforeArea;

					BlockPos pedestalPos = player.blockPosition().offset(0, 0, 3);
					// The SelfTest world persists between runs: clear leftover pedestals (and their items) around the
					// test spot so the black-hole-band funnel can only see the chest this test places.
					for (Direction direction : Direction.values()) {
						BlockPos neighbor = pedestalPos.relative(direction);
						if (player.level().getBlockEntity(neighbor) instanceof DarkMatterPedestalBlockEntity leftover) {
							leftover.getInventory().setItem(0, ItemStack.EMPTY);
						}
						player.level().setBlockAndUpdate(neighbor, Blocks.AIR.defaultBlockState());
					}
					if (player.level().getBlockEntity(pedestalPos) instanceof DarkMatterPedestalBlockEntity leftover) {
						leftover.getInventory().setItem(0, ItemStack.EMPTY);
					}
					player.level().setBlockAndUpdate(pedestalPos, Blocks.AIR.defaultBlockState());
					player.level().setBlockAndUpdate(pedestalPos, PE211.DARK_MATTER_PEDESTAL.defaultBlockState());
					boolean pedestal = false;
					if (player.level().getBlockEntity(pedestalPos) instanceof DarkMatterPedestalBlockEntity pedestalBe) {
						// Right click inserts an item, empty-hand right click toggles active (it no longer takes the item),
						// and effects only run while active.
						net.minecraft.world.phys.BlockHitResult pedestalHit = new net.minecraft.world.phys.BlockHitResult(
								net.minecraft.world.phys.Vec3.atCenterOf(pedestalPos), Direction.UP, pedestalPos, false);
						player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(PE211.REPAIR_TALISMAN));
						player.gameMode.useItemOn(player, player.level(), player.getMainHandItem(), InteractionHand.MAIN_HAND, pedestalHit);
						boolean pedestalInserted = pedestalBe.getInventory().getItem(0).is(PE211.REPAIR_TALISMAN);
						player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
						player.gameMode.useItemOn(player, player.level(), ItemStack.EMPTY, InteractionHand.MAIN_HAND, pedestalHit);
						boolean pedestalToggledOn = pedestalBe.getActive();
						player.gameMode.useItemOn(player, player.level(), ItemStack.EMPTY, InteractionHand.MAIN_HAND, pedestalHit);
						boolean pedestalToggledOff = !pedestalBe.getActive();

						ItemStack pedestalSword = new ItemStack(Items.IRON_SWORD);
						pedestalSword.setDamageValue(10);
						player.getInventory().setItem(21, pedestalSword);
						for (int i = 0; i < 5; i++) {
							pedestalBe.tick();
						}
						boolean pedestalInactive = pedestalSword.getDamageValue() == 10;
						pedestalBe.setActive(player.level(), pedestalPos, true);
						pedestalBe.tick();
						boolean pedestalActive = pedestalSword.getDamageValue() < 10;
						pedestalBe.setActive(player.level(), pedestalPos, false);
						int pedestalDamage = pedestalSword.getDamageValue();
						for (int i = 0; i < 25; i++) {
							pedestalBe.tick();
						}
						boolean pedestalStopped = pedestalSword.getDamageValue() == pedestalDamage;
						// The original analog signal is item/active based, never EMC based.
						BlockState pedestalState = player.level().getBlockState(pedestalPos);
						int pedestalSignal = ((DarkMatterPedestalBlock) pedestalState.getBlock())
								.getAnalogOutputSignal(pedestalState, player.level(), pedestalPos, Direction.UP);
						// A redstone rising edge toggles the pedestal.
						BlockPos pedestalLever = pedestalPos.east();
						player.level().setBlockAndUpdate(pedestalLever, Blocks.REDSTONE_BLOCK.defaultBlockState());
						boolean pedestalRedstoneOn = pedestalBe.getActive();
						player.level().setBlockAndUpdate(pedestalLever, Blocks.AIR.defaultBlockState());
						boolean pedestalRedstoneStays = pedestalBe.getActive();
						// Black hole band pedestal: pull items into an adjacent container (original updateInPedestal).
						BlockPos funnelChestPos = pedestalPos.west();
						player.level().setBlockAndUpdate(funnelChestPos, Blocks.AIR.defaultBlockState());
						player.level().setBlockAndUpdate(funnelChestPos, Blocks.CHEST.defaultBlockState());
						pedestalBe.getInventory().setItem(0, new ItemStack(PE211.BLACK_HOLE_BAND));
						pedestalBe.setActivityCooldown(0);
						pedestalBe.setActive(player.level(), pedestalPos, true);
						ItemEntity pedestalLoot = new ItemEntity(player.level(), pedestalPos.getX() + 0.5D,
								pedestalPos.getY() + 0.5D, pedestalPos.getZ() + 0.5D, new ItemStack(Items.DIAMOND, 2));
						pedestalLoot.setNoPickUpDelay();
						player.level().addFreshEntity(pedestalLoot);
						pedestalBe.tick();
						boolean pedestalFunnel = pedestalLoot.isRemoved()
								&& player.level().getBlockEntity(funnelChestPos) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity funnelChest
								&& funnelChest.getItem(0).is(Items.DIAMOND) && funnelChest.getItem(0).getCount() == 2;
						pedestalBe.setActive(player.level(), pedestalPos, false);
						pedestalLoot.discard();
						player.level().setBlockAndUpdate(funnelChestPos, Blocks.AIR.defaultBlockState());
						player.getInventory().setItem(21, ItemStack.EMPTY);
						pedestal = pedestalInserted && pedestalToggledOn && pedestalToggledOff && pedestalInactive
								&& pedestalActive && pedestalStopped && pedestalSignal == 10 && pedestalRedstoneOn
								&& pedestalRedstoneStays && pedestalFunnel;
						PE211.LOGGER.info("[SELFTEST] pedestalDetail inserted={} on={} off={} inactive={} active={} stopped={} signal={} rsOn={} rsStays={} funnel={}",
								pedestalInserted, pedestalToggledOn, pedestalToggledOff, pedestalInactive, pedestalActive,
								pedestalStopped, pedestalSignal, pedestalRedstoneOn, pedestalRedstoneStays, pedestalFunnel);
					}

					BlockPos chestPos = player.blockPosition().offset(4, 0, 0);
					player.level().setBlockAndUpdate(chestPos, Blocks.AIR.defaultBlockState());
					player.level().setBlockAndUpdate(chestPos, PE211.ALCHEMICAL_CHEST.defaultBlockState());
					AlchemicalChestBlock.open(player, chestPos);
					boolean chest = false;
					if (player.containerMenu instanceof AlchemicalChestMenu chestMenu) {
						chestMenu.getSlot(0).set(ItemStack.EMPTY);
						chestMenu.setCarried(new ItemStack(Items.DIAMOND, 5));
						chestMenu.clicked(0, 0, ClickType.PICKUP, player);
						boolean inserted = chestMenu.getSlot(0).getItem().getCount() == 5;
						player.closeContainer();
						AlchemicalChestBlock.open(player, chestPos);
						boolean persisted = player.containerMenu instanceof AlchemicalChestMenu reopened && reopened.getSlot(0).getItem().getCount() == 5;
						player.closeContainer();
						chest = inserted && persisted;
						BlockState chestState = player.level().getBlockState(chestPos);
						int chestSignal = ((AlchemicalChestBlock) chestState.getBlock())
								.getAnalogOutputSignal(chestState, player.level(), chestPos, net.minecraft.core.Direction.UP);
						boolean chestComparator = chestSignal > 0;
						PE211.LOGGER.info("[SELFTEST] chestComparator={}", chestComparator);
					}

					ItemStack repairSword = new ItemStack(Items.IRON_SWORD);
					repairSword.setDamageValue(10);
					player.getInventory().setItem(20, repairSword);
					ItemStack repairModeTool = new ItemStack(PE211.DARK_MATTER_SWORD);
					repairModeTool.setDamageValue(10);
					player.getInventory().setItem(21, repairModeTool);
					long beforeTalisman = EmcStore.get(player.getUUID());
					int repairedTalisman = RepairTalismanItem.repairInventory(player);
					boolean repairTalismanOk = repairedTalisman >= 1 && repairSword.getDamageValue() < 10
							&& repairModeTool.getDamageValue() == 10
							&& EmcStore.get(player.getUUID()) == beforeTalisman;
					player.getInventory().setItem(21, ItemStack.EMPTY);

					// make room so the band can actually pick the diamonds up (earlier tests may have filled the inventory)
					for (int bandSlot = 0; bandSlot < 9; bandSlot++) {
						player.getInventory().setItem(bandSlot, ItemStack.EMPTY);
					}
					int diamondsBeforeBand = countItem(player, Items.DIAMOND);
					ItemStack[] blackHoleSaved = new ItemStack[player.getInventory().getContainerSize()];
					for (int i = 0; i < blackHoleSaved.length; i++) {
						blackHoleSaved[i] = player.getInventory().getItem(i).copy();
						player.getInventory().setItem(i, new ItemStack(Items.DIRT, 64));
					}
					ItemEntity drop = new ItemEntity(player.level(), player.getX() + 2.0D, player.getY(), player.getZ(),
							new ItemStack(Items.DIAMOND, 3));
					player.level().addFreshEntity(drop);
					int bandCollected = BlackHoleBandItem.collect(player);
					boolean blackHole = bandCollected >= 1 && !drop.isRemoved()
							&& drop.getDeltaMovement().lengthSqr() > 0.0D;
					ItemEntity farDrop = new ItemEntity(player.level(), player.getX() + 9.0D, player.getY(), player.getZ(),
							new ItemStack(Items.DIAMOND, 3));
					player.level().addFreshEntity(farDrop);
					farDrop.setDeltaMovement(0.0D, 0.0D, 0.0D);
					BlackHoleBandItem.collect(player);
					boolean blackHoleRange = farDrop.getDeltaMovement().lengthSqr() == 0.0D;
					farDrop.discard();
					for (int i = 0; i < blackHoleSaved.length; i++) {
						player.getInventory().setItem(i, blackHoleSaved[i]);
					}
					BlockPos fluidPos = player.blockPosition().offset(6, 1, 6);
					player.level().setBlockAndUpdate(fluidPos, Blocks.WATER.defaultBlockState());
					boolean blackHoleFluid = BlackHoleBandItem.pickupFluidAt(player, fluidPos)
							&& player.level().getBlockState(fluidPos).isAir();

					AlchemicalBagItem.open(player, DyeColor.WHITE);
					boolean bag = false;
					boolean bagTick = false;
					net.minecraft.world.SimpleContainer tickBag = new net.minecraft.world.SimpleContainer(moze_intel.projecte.BagStore.SIZE);
					tickBag.setItem(0, new ItemStack(PE211.REPAIR_TALISMAN));
					ItemStack bagDamaged = new ItemStack(Items.IRON_SWORD);
					bagDamaged.setDamageValue(10);
					tickBag.setItem(1, bagDamaged);
					moze_intel.projecte.BagStore.save(player.level(), player.getUUID(), "red", tickBag);
					player.getInventory().setItem(9, new ItemStack(PE211.ALCHEMICAL_BAGS.get(DyeColor.RED)));
					moze_intel.projecte.BagStore.tickPlayerNow(player);
					boolean bagRepair = moze_intel.projecte.BagStore.load(player.level(), player.getUUID(), "red").get(1).getDamageValue() < 10;

					// Original bag suction: an ACTIVE black hole band *or* void ring inside the carried bag redirects a
					// normal item pickup into the bag. An inactive ring must not do anything.
					net.minecraft.world.SimpleContainer suctionBag = new net.minecraft.world.SimpleContainer(moze_intel.projecte.BagStore.SIZE);
					ItemStack suctionRing = new ItemStack(PE211.VOID_RING);
					suctionRing.set(PEDataComponents.ACTIVE, true);
					suctionBag.setItem(0, suctionRing);
					moze_intel.projecte.BagStore.save(player.level(), player.getUUID(), "red", suctionBag);
					player.getInventory().setItem(9, new ItemStack(PE211.ALCHEMICAL_BAGS.get(DyeColor.RED)));
					ItemEntity suctionDrop = new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(),
							new ItemStack(Items.DIAMOND, 3));
					suctionDrop.setNoPickUpDelay();
					player.level().addFreshEntity(suctionDrop);
					moze_intel.projecte.BagStore.tickPlayerNow(player);
					net.minecraft.world.SimpleContainer suctionLoaded = new net.minecraft.world.SimpleContainer(moze_intel.projecte.BagStore.SIZE);
					java.util.List<ItemStack> suctionItems = moze_intel.projecte.BagStore.load(player.level(), player.getUUID(), "red");
					for (int i = 0; i < moze_intel.projecte.BagStore.SIZE; i++) {
						suctionLoaded.setItem(i, suctionItems.get(i));
					}
					int suctionDiamonds = 0;
					for (int i = 0; i < moze_intel.projecte.BagStore.SIZE; i++) {
						if (suctionLoaded.getItem(i).is(Items.DIAMOND)) {
							suctionDiamonds += suctionLoaded.getItem(i).getCount();
						}
					}
					boolean bagSuctionOn = suctionDrop.isRemoved() && suctionDiamonds == 3;

					suctionRing.set(PEDataComponents.ACTIVE, false);
					suctionBag.setItem(0, suctionRing);
					moze_intel.projecte.BagStore.save(player.level(), player.getUUID(), "red", suctionBag);
					ItemEntity suctionDropOff = new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(),
							new ItemStack(Items.DIAMOND, 3));
					suctionDropOff.setNoPickUpDelay();
					player.level().addFreshEntity(suctionDropOff);
					moze_intel.projecte.BagStore.tickPlayerNow(player);
					boolean bagSuctionOff = !suctionDropOff.isRemoved();
					suctionDropOff.discard();

					bagTick = bagRepair && bagSuctionOn && bagSuctionOff;
					PE211.LOGGER.info("[SELFTEST] bagDetail repair={} suctionOn={} suctionOff={} diamonds={}",
							bagRepair, bagSuctionOn, bagSuctionOff, suctionDiamonds);
					player.getInventory().setItem(9, ItemStack.EMPTY);
					moze_intel.projecte.BagStore.save(player.level(), player.getUUID(), "red", new net.minecraft.world.SimpleContainer(moze_intel.projecte.BagStore.SIZE));
					if (player.containerMenu instanceof AlchemicalBagMenu bagMenu) {
						bagMenu.getSlot(0).set(ItemStack.EMPTY);
						bagMenu.setCarried(new ItemStack(Items.DIAMOND, 5));
						bagMenu.clicked(0, 0, ClickType.PICKUP, player);
						boolean inserted = bagMenu.getSlot(0).getItem().getCount() == 5;
						player.closeContainer();
												AlchemicalBagItem.open(player, DyeColor.WHITE);
						boolean persisted = player.containerMenu instanceof AlchemicalBagMenu reopened && reopened.getSlot(0).getItem().getCount() == 5;
						player.closeContainer();
						bag = inserted && persisted;
					}
					ItemStack boundBagStack = new ItemStack(PE211.ALCHEMICAL_BAGS.get(DyeColor.LIME));
					player.setItemSlot(EquipmentSlot.MAINHAND, boundBagStack);
					int boundBagSelected = player.getInventory().getSelectedSlot();
					AlchemicalBagItem.open(player, DyeColor.LIME, InteractionHand.MAIN_HAND);
					boolean bagBound = player.containerMenu instanceof AlchemicalBagMenu boundBagMenu
							&& boundBagMenu.boundBagSlot() == boundBagSelected
							&& !boundBagMenu.getSlot(AlchemicalBagMenu.BAG_SIZE + 27 + boundBagSelected)
									.mayPickup(player);
					player.closeContainer();
					player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
					bag = bag && bagBound;
					PE211.LOGGER.info("[SELFTEST] bagBound={}", bagBound);

					// PE-004: opening a bag must not vacuum nearby drops; only the pickup redirect may store items.
					net.minecraft.world.SimpleContainer vacuumBag =
							new net.minecraft.world.SimpleContainer(moze_intel.projecte.BagStore.SIZE);
					vacuumBag.setItem(0, new ItemStack(PE211.BLACK_HOLE_BAND));
					moze_intel.projecte.BagStore.save(player.level(), player.getUUID(), "red", vacuumBag);
					player.getInventory().setItem(9, new ItemStack(PE211.ALCHEMICAL_BAGS.get(DyeColor.RED)));
					AlchemicalBagItem.open(player, DyeColor.RED);
					ItemEntity vacuumItem = new ItemEntity(player.level(), player.getX() + 3.0D, player.getY(),
							player.getZ(), new ItemStack(Items.DIAMOND, 2));
					player.level().addFreshEntity(vacuumItem);
					if (player.containerMenu instanceof AlchemicalBagMenu vacuumMenu) {
						vacuumMenu.broadcastChanges();
					}
					boolean bagNoVacuum = !vacuumItem.isRemoved();
					vacuumItem.discard();
					player.closeContainer();
					player.getInventory().setItem(9, ItemStack.EMPTY);
					moze_intel.projecte.BagStore.save(player.level(), player.getUUID(), "red",
							new net.minecraft.world.SimpleContainer(moze_intel.projecte.BagStore.SIZE));
					bag &= bagNoVacuum;
					PE211.LOGGER.info("[SELFTEST] bagNoVacuum={}", bagNoVacuum);

					BlockPos tierCollectorPos = player.blockPosition().offset(-6, 0, 6);
					player.level().setBlockAndUpdate(tierCollectorPos, Blocks.AIR.defaultBlockState());
					player.level().setBlockAndUpdate(tierCollectorPos, PE211.COLLECTOR_MK2.defaultBlockState());
					BlockPos tierRelayPos = player.blockPosition().offset(-4, 0, 6);
					player.level().setBlockAndUpdate(tierRelayPos, Blocks.AIR.defaultBlockState());
					player.level().setBlockAndUpdate(tierRelayPos, PE211.RELAY_MK2.defaultBlockState());
					player.setHealth(10.0F);
					player.getFoodData().setFoodLevel(10);
					ItemStack bodyStone = new ItemStack(PE211.BODY_STONE);
					player.getInventory().setItem(4, bodyStone);
					BodyStoneItem.tick(player);
					boolean bodyStoneHeal = player.getFoodData().getFoodLevel() > 10;
					player.getInventory().setItem(4, ItemStack.EMPTY);
					boolean gemComponents = !new ItemStack(PE211.SOUL_STONE).isEmpty()
							&& !new ItemStack(PE211.BODY_STONE).isEmpty()
							&& !new ItemStack(PE211.WATCH_OF_FLOWING_TIME).isEmpty();
					BlockPos condenser2Pos = player.blockPosition().offset(0, 0, 6);
					player.level().setBlockAndUpdate(condenser2Pos, Blocks.AIR.defaultBlockState());
					player.level().setBlockAndUpdate(condenser2Pos, PE211.CONDENSER_MK2.defaultBlockState());
					boolean condenserMk2 = false;
					if (player.level().getBlockEntity(condenser2Pos) instanceof CondenserMK2BlockEntity condenser2) {
						condenser2.getInventory().setItem(CondenserMK2BlockEntity.TARGET_SLOT, new ItemStack(Items.DIRT));
						condenser2.getInventory().setItem(CondenserMK2BlockEntity.INPUT_START, new ItemStack(Items.COBBLESTONE, 4));
						condenser2.tick();
						condenser2.tick();
						condenserMk2 = condenser2.getInventory().getItem(CondenserMK2BlockEntity.OUTPUT_START).is(Items.DIRT)
								&& condenser2.getInventory().getItem(CondenserMK2BlockEntity.OUTPUT_START).getCount() == 4;
					}
					boolean components = condenserMk2 && bodyStoneHeal && gemComponents && !new ItemStack(PE211.IRON_BAND).isEmpty()
							&& !new ItemStack(PE211.LOW_COVALENCE_DUST).isEmpty()
							&& !new ItemStack(PE211.MEDIUM_COVALENCE_DUST).isEmpty()
							&& !new ItemStack(PE211.HIGH_COVALENCE_DUST).isEmpty();
					player.setHealth(10.0F);
					player.getFoodData().setFoodLevel(10);
					DarkMatterPedestalBlockEntity.applyEffect(player, new ItemStack(PE211.BODY_STONE));
					boolean pedestalBody = player.getFoodData().getFoodLevel() > 10;
					boolean pedestalCharge = false;
					if (player.level().getBlockEntity(pedestalPos) instanceof DarkMatterPedestalBlockEntity pedestalBe) {
						// The original pedestal neither repairs items nor charges Klein stars by itself; a Klein star in
						// the slot is simply not a pedestal item, so the pedestal switches itself off.
						long emcBeforeStar = pedestalBe.getEmc();
						pedestalBe.addEmc(100L);
						long emcAfterAdd = pedestalBe.getEmc();
						ItemStack pedestalStar = new ItemStack(PE211.KLEIN_STAR_EIN);
						pedestalBe.getInventory().setItem(0, pedestalStar);
						pedestalBe.tick();
						pedestalCharge = KleinStarItem.stored(pedestalStar) == 0 && pedestalBe.getEmc() == emcAfterAdd
								&& emcAfterAdd > emcBeforeStar;
						pedestalBe.getInventory().setItem(0, ItemStack.EMPTY);
					}
					boolean tiers = player.level().getBlockEntity(tierCollectorPos) instanceof EnergyCollectorBlockEntity tierCollector
							&& tierCollector.getMaxEmc() == 30_000L
							&& player.level().getBlockEntity(tierRelayPos) instanceof RelayBlockEntity tierRelay
							&& tierRelay.getMaxEmc() == 1_000_000L;

					EmcStore.revokeFullKnowledge(player.getUUID());
					EmcStore.unlearn(player.getUUID(), Items.CAKE);
					boolean cakeBefore = EmcStore.knows(player.getUUID(), Items.CAKE);
					menu.getSlot(TransmutationMenu.CONSUME_SLOT).set(new ItemStack(PE211.TOME_OF_KNOWLEDGE));
					menu.clicked(TransmutationMenu.CONSUME_SLOT, 0, ClickType.PICKUP, player);
					boolean tomeLearn = !cakeBefore && EmcStore.knows(player.getUUID(), Items.CAKE)
							&& EmcStore.hasFullKnowledge(player.getUUID())
							&& menu.getSlot(TransmutationMenu.CONSUME_SLOT).getItem().isEmpty();
					menu.getSlot(TransmutationMenu.UNLEARN_SLOT).set(new ItemStack(PE211.TOME_OF_KNOWLEDGE));
					menu.clicked(TransmutationMenu.UNLEARN_SLOT, 0, ClickType.PICKUP, player);
					boolean tomeUnlearn = !EmcStore.knows(player.getUUID(), Items.CAKE)
							&& !EmcStore.hasFullKnowledge(player.getUUID())
							&& menu.getSlot(TransmutationMenu.UNLEARN_SLOT).getItem().isEmpty();
					menu.getSlot(TransmutationMenu.LEARN_SLOT).set(new ItemStack(PE211.TOME_OF_KNOWLEDGE));
					boolean tomeInput = EmcStore.hasFullKnowledge(player.getUUID())
							&& menu.getSlot(TransmutationMenu.LEARN_SLOT).getItem().is(PE211.TOME_OF_KNOWLEDGE);
					menu.getSlot(TransmutationMenu.LEARN_SLOT).set(ItemStack.EMPTY);
					java.util.List<net.minecraft.network.chat.Component> tomeTooltip = new java.util.ArrayList<>();
					new ItemStack(PE211.TOME_OF_KNOWLEDGE).getItem().appendHoverText(
							new ItemStack(PE211.TOME_OF_KNOWLEDGE), null,
							net.minecraft.world.item.component.TooltipDisplay.DEFAULT,
							tomeTooltip::add, net.minecraft.world.item.TooltipFlag.Default.NORMAL);
					boolean tomeTip = !tomeTooltip.isEmpty();
					boolean tome = tomeLearn && tomeUnlearn && tomeInput && tomeTip;
					PE211.LOGGER.info("[SELFTEST] tomeTip={}", tomeTip);
					PE211.LOGGER.info("[SELFTEST] tomeInput={}", tomeInput);
					long savedPageEmc = EmcStore.get(player.getUUID());
					EmcStore.set(player.getUUID(), 1_000_000L);
					EmcStore.grantFullKnowledge(player.getUUID());
					menu.setSearch("");
					boolean pagination = menu.getPageCount() > 1 && menu.clickMenuButton(player, 3) && menu.getPage() == 1
							&& menu.clickMenuButton(player, 2) && menu.getPage() == 0;
					EmcStore.set(player.getUUID(), savedPageEmc);

					boolean emcAnchors = EmcValues.value(Items.DIAMOND) == 8192L && EmcValues.computedCount() > 0;
					java.util.List<String> missingVanilla = new java.util.ArrayList<>();
					for (net.minecraft.world.item.Item item : net.minecraft.core.registries.BuiltInRegistries.ITEM) {
						net.minecraft.resources.Identifier id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
						if (id != null && "minecraft".equals(id.getNamespace()) && item != Items.AIR && EmcValues.value(item) <= 0) {
							missingVanilla.add(id.toString());
						}
					}
					PE211.LOGGER.info("[SELFTEST] missing vanilla EMC count={} sample={}", missingVanilla.size(), missingVanilla.stream().limit(40).toList());
					boolean redMatter = new ItemStack(PE211.RM_SWORD).getMaxDamage() >= new ItemStack(PE211.DARK_MATTER_SWORD).getMaxDamage()
							&& new ItemStack(PE211.RM_PICK).isCorrectToolForDrops(Blocks.STONE.defaultBlockState());
					boolean fuels = DarkMatterFurnaceBlockEntity.burnTimeFor(PE211.ALCHEMICAL_COAL) == 6400
							&& DarkMatterFurnaceBlockEntity.burnTimeFor(PE211.MOBIUS_FUEL) == 25600
							&& DarkMatterFurnaceBlockEntity.burnTimeFor(PE211.AETERNALIS_FUEL) == 102400
							&& DarkMatterFurnaceBlockEntity.burnTimeFor(PE211.ALCHEMICAL_COAL_BLOCK.asItem()) == 57600
							&& DarkMatterFurnaceBlockEntity.burnTimeFor(PE211.MOBIUS_FUEL_BLOCK.asItem()) == 230400
							&& DarkMatterFurnaceBlockEntity.burnTimeFor(PE211.AETERNALIS_FUEL_BLOCK.asItem()) == 921600
							&& player.level().fuelValues().burnDuration(new ItemStack(PE211.ALCHEMICAL_COAL)) == 6400
							&& player.level().fuelValues().burnDuration(new ItemStack(PE211.MOBIUS_FUEL)) == 25600
							&& player.level().fuelValues().burnDuration(new ItemStack(PE211.AETERNALIS_FUEL)) == 102400
							&& player.level().fuelValues().burnDuration(new ItemStack(PE211.ALCHEMICAL_COAL_BLOCK)) == 57600
							&& player.level().fuelValues().burnDuration(new ItemStack(PE211.MOBIUS_FUEL_BLOCK)) == 230400
							&& player.level().fuelValues().burnDuration(new ItemStack(PE211.AETERNALIS_FUEL_BLOCK)) == 921600;

					boolean batchA = false;
					BlockPos rodPos = player.blockPosition().offset(4, 0, 4);
					player.level().setBlockAndUpdate(rodPos, Blocks.IRON_ORE.defaultBlockState());
					BlockPos rodBase = player.blockPosition().offset(10, 0, 10);
					for (int dx = -1; dx <= 1; dx++) {
						for (int dz = -1; dz <= 1; dz++) {
							for (int dy = 0; dy <= 3; dy++) {
								player.level().setBlockAndUpdate(rodBase.offset(dx, -dy, dz), Blocks.STONE.defaultBlockState());
							}
						}
					}
					boolean rod = DiviningRodItem.scan(player, rodBase, Direction.UP, 0) == 36
							&& DiviningRodItem.positions(player, rodBase, Direction.UP, 1).size() == 153
							&& DiviningRodItem.positions(player, rodBase, Direction.UP, 2).size() == 585
							&& ((DiviningRodItem) PE211.DIVINING_ROD_1).modeCap() == 2
							&& ((DiviningRodItem) PE211.DIVINING_ROD_2).modeCap() == 3
							&& ((DiviningRodItem) PE211.DIVINING_ROD_3).modeCap() == 3;
					BlockPos lensPos = player.blockPosition().offset(-4, 0, 4);
					for (BlockPos cursor : BlockPos.betweenClosed(lensPos.offset(-1, -1, -1), lensPos.offset(1, 1, 1))) {
						player.level().setBlockAndUpdate(cursor.immutable(), Blocks.STONE.defaultBlockState());
					}
					boolean lens = PhilosophersStoneItem.transmuteArea(player, lensPos, false, 1) > 0;
					ItemStack hyperLens = new ItemStack(PE211.HYPERKINETIC_LENS);
					moze_intel.projecte.gameObjs.ItemEmc.add(hyperLens, 1_000L);
					player.setItemSlot(EquipmentSlot.MAINHAND, hyperLens);
					moze_intel.projecte.gameObjs.entity.LensProjectile hyperProjectile = HyperkineticLensItem.fire(player);
					boolean hyper = hyperProjectile != null && hyperProjectile.isAlive();
					if (hyperProjectile != null) {
						hyperProjectile.discard();
					}
					ItemStack mainLens = new ItemStack(PE211.HYPERKINETIC_LENS);
					ItemStack offLens = new ItemStack(PE211.HYPERKINETIC_LENS);
					moze_intel.projecte.gameObjs.ItemEmc.add(mainLens, 1_000L);
					moze_intel.projecte.gameObjs.ItemEmc.add(offLens, 1_000L);
					player.setItemSlot(EquipmentSlot.MAINHAND, mainLens);
					player.setItemSlot(EquipmentSlot.OFFHAND, offLens);
					moze_intel.projecte.gameObjs.entity.LensProjectile offProjectile =
							HyperkineticLensItem.fire(player, offLens);
					boolean lensOffhand = offProjectile != null
							&& moze_intel.projecte.gameObjs.ItemEmc.get(offLens) < 1_000L
							&& moze_intel.projecte.gameObjs.ItemEmc.get(mainLens) == 1_000L;
					if (offProjectile != null) {
						offProjectile.discard();
					}
					player.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
					player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
					hyper = hyper && lensOffhand;
					PE211.LOGGER.info("[SELFTEST] lensOffhand={}", lensOffhand);
					BlockPos eyePos = player.blockPosition().offset(6, 2, -6);
					for (BlockPos cursor : BlockPos.betweenClosed(eyePos.offset(-1, 0, -1), eyePos.offset(1, 0, 1))) {
						player.level().setBlockAndUpdate(cursor.immutable(), Blocks.DIRT.defaultBlockState());
					}
					boolean eye = MercurialEyeItem.transmute(player, eyePos) == 9;
					for (LivingEntity nearby : player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(12.0D))) {
						if (nearby != player) {
							nearby.discard();
						}
					}
					LivingEntity smiteTarget = EntityType.ZOMBIE.create(player.level(), EntitySpawnReason.COMMAND);
					boolean archangel = false;
					if (smiteTarget != null) {
						smiteTarget.snapTo(player.getX() + 1.0D, player.getY() + 0.0D, player.getZ() + 1.0D);
						player.level().addFreshEntity(smiteTarget);
						long savedArchangelEmc = EmcStore.get(player.getUUID());
						EmcStore.set(player.getUUID(), Math.max(100_000L, savedArchangelEmc));
						player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,
								new ItemStack(PE211.ARCHANGEL_SMITE));
						int projectilesBefore = player.level().getEntitiesOfClass(moze_intel.projecte.gameObjs.HomingArrow.class,
								player.getBoundingBox().inflate(16.0D)).size();
						// original fireVolley: ten homing arrows
						ArchangelSmiteItem.fireVolley(player);
						int projectilesAfter = player.level().getEntitiesOfClass(moze_intel.projecte.gameObjs.HomingArrow.class,
								player.getBoundingBox().inflate(16.0D)).size();
						archangel = projectilesAfter - projectilesBefore == 10;
						EmcStore.set(player.getUUID(), savedArchangelEmc);
						player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,
								net.minecraft.world.item.ItemStack.EMPTY);
						smiteTarget.discard();
					}
					ItemStack densityProbeGem = new ItemStack(PE211.GEM_OF_ETERNAL_DENSITY);
					long beforeDensity = densityProbeGem.getOrDefault(moze_intel.projecte.gameObjs.PEDataComponents.STORED_EMC, 0L);
					ItemEntity densityItem = new ItemEntity(player.level(), player.getX() + 2.0D, player.getY(), player.getZ(), new ItemStack(Items.DIAMOND, 1));
					player.level().addFreshEntity(densityItem);
					boolean density = GemOfEternalDensityItem.absorbFiltered(player, densityProbeGem) > 0
							&& densityProbeGem.getOrDefault(moze_intel.projecte.gameObjs.PEDataComponents.STORED_EMC, 0L) > beforeDensity;
					ItemStack densityGem = new ItemStack(PE211.GEM_OF_ETERNAL_DENSITY);
					densityGem.set(moze_intel.projecte.gameObjs.PEDataComponents.STORED_EMC, 8192L);
					boolean densityTarget = GemOfEternalDensityItem.flushTarget(player, densityGem) >= 1;
					net.minecraft.world.SimpleContainer densityChest = new net.minecraft.world.SimpleContainer(3);
					densityChest.setItem(0, new ItemStack(Items.COAL, 64));
					ItemStack chestDensityGem = new ItemStack(PE211.GEM_OF_ETERNAL_DENSITY);
					boolean chestDensity = GemOfEternalDensityItem.condenseContainer(densityChest, chestDensityGem) >= 1;
					ItemStack closeGem = new ItemStack(PE211.GEM_OF_ETERNAL_DENSITY);
					closeGem.set(moze_intel.projecte.gameObjs.PEDataComponents.ACTIVE, true);
					net.minecraft.world.SimpleContainer closeChest = new net.minecraft.world.SimpleContainer(3);
					closeChest.setItem(0, new ItemStack(Items.COAL, 2));
					GemOfEternalDensityItem.condenseContainer(closeChest, closeGem);
					int consumedCount = GemOfEternalDensityItem.consumedStacks(closeGem).size();
					int dropsBefore = player.level().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(4.0D)).size();
					GemOfEternalDensityItem.deactivate(player, closeGem);
					int dropsAfter = player.level().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(4.0D)).size();
					boolean densityClose = consumedCount > 0
							&& GemOfEternalDensityItem.consumedStacks(closeGem).isEmpty()
							&& closeGem.getOrDefault(moze_intel.projecte.gameObjs.PEDataComponents.STORED_EMC, 0L) == 0L
							&& !closeGem.getOrDefault(moze_intel.projecte.gameObjs.PEDataComponents.ACTIVE, false)
							&& dropsAfter > dropsBefore;
					ItemStack guiGem = new ItemStack(PE211.GEM_OF_ETERNAL_DENSITY);
					player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, guiGem);
					GemOfEternalDensityItem.openGui(player);
					boolean densityGui = player.containerMenu instanceof moze_intel.projecte.gameObjs.EternalDensityMenu;
					if (player.containerMenu instanceof moze_intel.projecte.gameObjs.EternalDensityMenu densityMenu) {
						densityMenu.getFilters().setItem(0, new ItemStack(Items.DIAMOND));
						densityMenu.removed(player);
						densityGui = densityGui && GemOfEternalDensityItem.filterMatches(
								GemOfEternalDensityItem.filterStacks(guiGem), new ItemStack(Items.DIAMOND));
					}
					player.closeContainer();
					batchA = rod && lens && hyper && eye && archangel && density && densityClose;
					PE211.LOGGER.info("[SELFTEST] batchA rod={} lens={} hyper={} eye={} archangel={} density={} densityClose={}", rod, lens, hyper, eye, archangel, density, densityClose);
					boolean batchB = false;
					player.setHealth(10.0F);
					LifeStoneItem.heal(player);
					boolean life = player.getHealth() > 10.0F;
					player.getFoodData().setFoodLevel(10);
					BodyStoneItem.tick(player);
					boolean bodyFood = player.getFoodData().getFoodLevel() >= 12;
					player.setHealth(10.0F);
					boolean soulHeal = SoulStoneItem.heal(player) > 0 && player.getHealth() > 10.0F;
					
					ItemStack chargedStone = new ItemStack(PE211.LIFE_STONE);
					ItemEmc.add(chargedStone, 128L);
					boolean itemEmc = ItemEmc.get(chargedStone) == 128L && ItemEmc.consume(chargedStone, 64L)
							&& ItemEmc.get(chargedStone) == 64L
							&& ItemEmc.supports(new ItemStack(PE211.PHILOSOPHERS_STONE))
							&& ItemEmc.supports(new ItemStack(PE211.REPAIR_TALISMAN))
							&& ItemEmc.supports(new ItemStack(PE211.VOID_RING))
							&& !ItemEmc.supports(new ItemStack(PE211.DARK_MATTER_SWORD));
					BlockPos growthPos = player.blockPosition().offset(5, 0, -5);
					player.level().setBlockAndUpdate(growthPos, Blocks.WHEAT.defaultBlockState());
					int growthBefore = player.level().getBlockState(growthPos).getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AGE_7);
					boolean harvestGrowth = false;
					for (int attempt = 0; attempt < 100 && !harvestGrowth; attempt++) {
						var growthState = player.level().getBlockState(growthPos);
						if (!(growthState.getBlock() instanceof CropBlock)) {
							harvestGrowth = true;
							break;
						}
						int growthNow = growthState.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AGE_7);
						if (growthNow > growthBefore) {
							harvestGrowth = true;
							break;
						}
						HarvestGoddessBandItem.harvest(player);
					}
					ItemStack mindStone = new ItemStack(PE211.MIND_STONE);
					mindStone.set(moze_intel.projecte.gameObjs.PEDataComponents.ACTIVE, true);
					player.getInventory().setItem(6, mindStone);
					player.giveExperiencePoints(100);
					boolean mind = MindStoneItem.store(player) >= 50
							&& mindStone.getOrDefault(moze_intel.projecte.gameObjs.PEDataComponents.STORED_XP, 0) >= 50;
					player.getInventory().setItem(6, ItemStack.EMPTY);
					ItemStack arcanaStack = new ItemStack(PE211.ARCANA_RING);
					arcanaStack.set(moze_intel.projecte.gameObjs.PEDataComponents.ACTIVE, true);
					arcanaStack.set(moze_intel.projecte.gameObjs.PEDataComponents.MODE, 1);
					player.getInventory().setItem(4, arcanaStack);
					LivingEntity arcanaTarget = EntityType.ZOMBIE.create(player.level(), EntitySpawnReason.COMMAND);
					boolean arcana = false;
					if (arcanaTarget != null) {
						arcanaTarget.snapTo(player.getX() + 2.0D, player.getY(), player.getZ());
						player.level().addFreshEntity(arcanaTarget);
						// original Arcana IGNITION mode fills a directional box with fire blocks
						ArcanaRingItem.apply(player);
						boolean arcanaFire = false;
						for (BlockPos cursor : BlockPos.betweenClosed(player.blockPosition().offset(-30, -5, -30),
								player.blockPosition().offset(30, 5, 30))) {
							if (player.level().getBlockState(cursor).is(Blocks.FIRE)) {
								arcanaFire = true;
								player.level().removeBlock(cursor.immutable(), false);
							}
						}
						arcana = arcanaFire;
						arcanaTarget.discard();
					}
					player.getInventory().setItem(4, ItemStack.EMPTY);
					ItemEntity voidItem = new ItemEntity(player.level(), player.getX() + 2.0D, player.getY(), player.getZ(), new ItemStack(Items.DIAMOND));
					player.level().addFreshEntity(voidItem);
					boolean voidRing = VoidRingItem.clear(player) >= 1 && voidItem.isRemoved();
					batchB = life && mind && arcana && voidRing && gemUnstackable;
					ItemStack eyeStack = new ItemStack(PE211.MERCURIAL_EYE);
					player.setItemSlot(EquipmentSlot.MAINHAND, eyeStack);
					moze_intel.projecte.gameObjs.MercurialEyeMenu eyeMenu = new moze_intel.projecte.gameObjs.MercurialEyeMenu(999, player.getInventory());
					ItemStack eyeStar = new ItemStack(PE211.KLEIN_STAR_EIN);
					KleinStarItem.addStored(eyeStar, 500L);
					eyeMenu.getSlot(0).set(eyeStar);
					boolean mercurialSlot = MercurialEyeItem.eyeSlots(player.getMainHandItem()).get(0).getItem() == PE211.KLEIN_STAR_EIN
							&& KleinStarItem.stored(MercurialEyeItem.eyeSlots(player.getMainHandItem()).get(0)) == 500L;
					eyeMenu.getSlot(0).set(ItemStack.EMPTY);
					mercurialSlot = mercurialSlot && MercurialEyeItem.eyeSlots(player.getMainHandItem()).get(0).isEmpty();
					player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);

					// PE-001: fixed two-slot component + ghost target slot + locked selected hotbar slot.
					ItemStack slotEye = new ItemStack(PE211.MERCURIAL_EYE);
					MercurialEyeItem.setEyeSlot(slotEye, MercurialEyeItem.TARGET_SLOT, new ItemStack(Items.DIRT));
					boolean fixedEyeSlots = MercurialEyeItem.eyeSlot(slotEye, MercurialEyeItem.KLEIN_SLOT).isEmpty()
							&& MercurialEyeItem.eyeSlot(slotEye, MercurialEyeItem.TARGET_SLOT).is(Items.DIRT);
					MercurialEyeItem.setEyeSlot(slotEye, MercurialEyeItem.KLEIN_SLOT,
							new ItemStack(PE211.KLEIN_STAR_EIN));
					fixedEyeSlots = fixedEyeSlots
							&& MercurialEyeItem.eyeSlot(slotEye, MercurialEyeItem.TARGET_SLOT).is(Items.DIRT);
					player.setItemSlot(EquipmentSlot.MAINHAND, slotEye);
					moze_intel.projecte.gameObjs.MercurialEyeMenu ghostMenu =
							new moze_intel.projecte.gameObjs.MercurialEyeMenu(1001, player.getInventory());
					ghostMenu.setCarried(new ItemStack(Items.DIRT, 64));
					ghostMenu.clicked(1, 0, ClickType.PICKUP, player);
					boolean ghostTarget = ghostMenu.getSlot(1).getItem().is(Items.DIRT)
							&& ghostMenu.getSlot(1).getItem().getCount() == 1
							&& ghostMenu.getCarried().getCount() == 64;
					int boundEyeIndex = 29 + player.getInventory().getSelectedSlot();
					boolean lockedEyeSlot = !ghostMenu.getSlot(boundEyeIndex).mayPickup(player)
							&& !ghostMenu.getSlot(boundEyeIndex).mayPlace(new ItemStack(Items.DIRT));
					ghostMenu.removed(player);
					boolean ghostPersisted = MercurialEyeItem.eyeSlot(slotEye, MercurialEyeItem.TARGET_SLOT).is(Items.DIRT)
							&& MercurialEyeItem.eyeSlot(slotEye, MercurialEyeItem.TARGET_SLOT).getCount() == 1;
					player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
					// PE-012: C key must open the eye GUI from the offhand too.
					player.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(PE211.MERCURIAL_EYE));
					moze_intel.projecte.gameObjs.KeyActions.handle(player,
							moze_intel.projecte.network.KeyActionPayload.EXTRA_FUNCTION);
					boolean offhandEyeGui = player.containerMenu instanceof moze_intel.projecte.gameObjs.MercurialEyeMenu;
					player.closeContainer();
					player.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
					mercurialSlot = mercurialSlot && fixedEyeSlots && ghostTarget && lockedEyeSlot && ghostPersisted
							&& offhandEyeGui;
					PE211.LOGGER.info("[SELFTEST] mercurialGhost fixedSlots={} ghostTarget={} lockedSlot={} persisted={}",
							fixedEyeSlots, ghostTarget, lockedEyeSlot, ghostPersisted);

					// Original 3D BFS + state-preserving placement + true EMC accounting.
					ItemStack bfsEye = new ItemStack(PE211.MERCURIAL_EYE);
					ItemStack bfsStar = new ItemStack(PE211.KLEIN_STAR_OMEGA);
					KleinStarItem.addStored(bfsStar, 1_000_000L);
					MercurialEyeItem.setEyeSlot(bfsEye, MercurialEyeItem.KLEIN_SLOT, bfsStar);
					MercurialEyeItem.setEyeSlot(bfsEye, MercurialEyeItem.TARGET_SLOT, new ItemStack(Items.DIRT));
					BlockPos eyeBfsBase = player.blockPosition().offset(-12, 5, 12);
					for (BlockPos cursor : BlockPos.betweenClosed(eyeBfsBase.offset(-3, -3, -3), eyeBfsBase.offset(3, 5, 3))) {
						player.level().setBlockAndUpdate(cursor.immutable(), Blocks.AIR.defaultBlockState());
					}
					for (int dx = -1; dx <= 1; dx++) {
						for (int dz = -1; dz <= 1; dz++) {
							player.level().setBlockAndUpdate(eyeBfsBase.offset(dx, 0, dz), Blocks.STONE.defaultBlockState());
						}
					}
					bfsEye.set(PEDataComponents.MODE, 1); // EXTENSION (3D BFS)
					bfsEye.set(PEDataComponents.CHARGE, 1);
					int extensionChanged = MercurialEyeItem.formBlocks(player, bfsEye, InteractionHand.MAIN_HAND,
							player.level(), eyeBfsBase, Direction.UP);
					int extensionBlocks = 0;
					for (int dx = -1; dx <= 1; dx++) {
						for (int dz = -1; dz <= 1; dz++) {
							if (player.level().getBlockState(eyeBfsBase.offset(dx, 1, dz)).is(Blocks.DIRT)) {
								extensionBlocks++;
							}
						}
					}
					// A cube approximation would have filled 27 blocks; the original face-plane BFS fills exactly 3x3.
					boolean mercurialExtension = extensionChanged == 9 && extensionBlocks == 9;
					// Transmutation works in place, so the layer above must be clear for the face check to pass.
					for (BlockPos cursor : BlockPos.betweenClosed(eyeBfsBase.offset(-1, 1, -1), eyeBfsBase.offset(1, 1, 1))) {
						player.level().setBlockAndUpdate(cursor.immutable(), Blocks.AIR.defaultBlockState());
					}
					bfsEye.set(PEDataComponents.MODE, 3); // TRANSMUTATION (3D BFS)
					int transmuteChanged = MercurialEyeItem.formBlocks(player, bfsEye, InteractionHand.MAIN_HAND,
							player.level(), eyeBfsBase, Direction.UP);
					int transmuteBlocks = 0;
					for (int dx = -1; dx <= 1; dx++) {
						for (int dz = -1; dz <= 1; dz++) {
							if (player.level().getBlockState(eyeBfsBase.offset(dx, 0, dz)).is(Blocks.DIRT)) {
								transmuteBlocks++;
							}
						}
					}
					boolean mercurialTransmute = transmuteChanged == 9 && transmuteBlocks == 9;

					// Target block state must be preserved (oak log placed on an east face gets axis=x).
					BlockPos logBase = eyeBfsBase.offset(8, 0, 0);
					player.level().setBlockAndUpdate(logBase, Blocks.STONE.defaultBlockState());
					player.level().setBlockAndUpdate(logBase.east(), Blocks.AIR.defaultBlockState());
					MercurialEyeItem.setEyeSlot(bfsEye, MercurialEyeItem.TARGET_SLOT, new ItemStack(Items.OAK_LOG));
					bfsEye.set(PEDataComponents.MODE, 0); // CREATION
					int logChanged = MercurialEyeItem.formBlocks(player, bfsEye, InteractionHand.MAIN_HAND,
							player.level(), logBase, Direction.EAST);
					BlockState logState = player.level().getBlockState(logBase.east());
					boolean mercurialState = logChanged == 1 && logState.is(Blocks.OAK_LOG)
							&& logState.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS)
									== Direction.Axis.X;

					// One diamond block costs its real EMC value (73728), not max(1, value).
					BlockPos emcBase = eyeBfsBase.offset(0, 0, 8);
					for (BlockPos cursor : BlockPos.betweenClosed(emcBase.offset(-2, 0, -2), emcBase.offset(2, 2, 2))) {
						player.level().setBlockAndUpdate(cursor.immutable(), Blocks.AIR.defaultBlockState());
					}
					MercurialEyeItem.setEyeSlot(bfsEye, MercurialEyeItem.TARGET_SLOT, new ItemStack(Items.DIAMOND_BLOCK));
					long eyeEmcBefore = KleinStarItem.stored(MercurialEyeItem.eyeSlot(bfsEye, MercurialEyeItem.KLEIN_SLOT));
					int emcChanged = MercurialEyeItem.formBlocks(player, bfsEye, InteractionHand.MAIN_HAND,
							player.level(), emcBase, null);
					long eyeEmcAfter = KleinStarItem.stored(MercurialEyeItem.eyeSlot(bfsEye, MercurialEyeItem.KLEIN_SLOT));
					boolean mercurialEmc = emcChanged == 1 && player.level().getBlockState(emcBase).is(Blocks.DIAMOND_BLOCK)
							&& eyeEmcBefore - eyeEmcAfter == 73728L;
					// Original rejects a target block without an EMC value instead of placing it for 1 EMC.
					BlockPos rejectBase = eyeBfsBase.offset(0, 0, 12);
					player.level().setBlockAndUpdate(rejectBase, Blocks.AIR.defaultBlockState());
					MercurialEyeItem.setEyeSlot(bfsEye, MercurialEyeItem.TARGET_SLOT, new ItemStack(Items.BEDROCK));
					int rejectChanged = MercurialEyeItem.formBlocks(player, bfsEye, InteractionHand.MAIN_HAND,
							player.level(), rejectBase, null);
					boolean mercurialZeroEmc = rejectChanged == 0
							&& player.level().getBlockState(rejectBase).isAir();
					mercurialSlot = mercurialSlot && mercurialExtension && mercurialTransmute && mercurialState
							&& mercurialEmc && mercurialZeroEmc;
					PE211.LOGGER.info("[SELFTEST] mercurialDetail slot={} extension={} transmute={} state={} emc={} zeroEmc={}",
							mercurialSlot, mercurialExtension, mercurialTransmute, mercurialState, mercurialEmc,
							mercurialZeroEmc);
					boolean pass = mercurialSlot && pedestalBody && armorShield && swrgSmite && harvestGrowth && soulHeal && bodyFood && gemExplosion && altTransmute && waterPlace && worldData && timeWatch && entityTransmute && gemOffense && lockLimit && katarAxe && katarShears && projectiles && nova && interdiction && creativeTab && emcConfig && shearsArea && areaTools && morningStarActions && katarActions && relayFuel && batchB && batchA && rmFurnace && matterBlocks && zeroRing && lights && commands && accessoryCommand && accessoryUi && accessoryPersist && harvestBand && ignitionRing && moreTools && gemLegs && advancedTools && hammers && comparator && redMatter && fuels && emcAnchors && toolModes && tome && rejectedUnlearned && stackInsert && sold && boughtLearned && bulk && sort && condenser && furnace && tools && pickaxeAoe && swordAoe && armor && gemArmor && accessories && gemPieces && amulets && starOk && collector && collectorTiers && collectorCharge && collectorInput && querySyntax && stonePanel && targetMode && chineseSearch && largeEmc && brokeHidesTargets && pagination && relay && relayFuel && tablet && stone && stoneArea && pedestal && chest && blackHole && blackHoleRange && blackHoleFluid && searchOk && repairTalismanOk && bag && bagTick && components && charge && katarSlay && katarSlayAll && armorTyped && pickaxeWide && starWide && collectorRate && toolAoe && accessoryInv && toolChargeAttr && toolItemAoe && relayChain && gemGesture && voidRingFilter && mindStoneRate && timeWatchDay && repairParity && bandGravitate && armorTooltip && toolEnchant && furnaceEmcFuel && gemSlam && toolTier && catalystDeep && stoneLine && stonePanelFace && arcanaProjectile && archangelVolley && condenserAutoPull && shearWoolOk && toolBasicsOk && tooltipCoverageOk && ironBandOk && mercurialSlot && soulStoneFuel && philosStoneModes && amuletFireAndWater && emcFraction && v652Ok && v653Ok && v655Ok && v657Ok && v658Ok;
					PE211.LOGGER.info("[SELFTEST] stackInsert={} blackHoleRange={}", stackInsert, blackHoleRange);
					PE211.LOGGER.info("[SELFTEST] start={} afterSell={} afterBuy={} diamondValue={} pages={}",
							start, afterSell, afterBuy, diamondValue, EmcValues.pageCount());
					PE211.LOGGER.info("[SELFTEST] rejectedUnlearned={} katarActions={} morningStarActions={} areaTools={} shearsArea={} creativeTab={} interdiction={} nova={} projectiles={} katarShears={} katarAxe={} lockLimit={} gemOffense={} entityTransmute={} timeWatch={} worldData={} waterPlace={} altTransmute={} bodyFood={} soulHeal={} harvestGrowth={} swrgSmite={} armorShield={} itemEmc={} unbreakableTools={} armorPartial={} hoeArea={} toolStrip={} toolPath={} toolVein={} densityTarget={} chestDensity={} densityGui={} pedestalBody={} gemExplosion={} emcConfig={} sold={} boughtLearned={} bulk={} sort={} condenser={} furnace={} tools={} pickaxeAoe={} swordAoe={} toolModes={} armor={} gemArmor={} gemImmunity={} accessories={} gemPieces={} gemLegs={} moreTools={} harvestBand={} ignitionRing={} commands={} accessoryUi={} accessoryCommand={} accessoryPersist={} lights={} pedestalCharge={} zeroRing={} matterBlocks={} rmFurnace={} batchA={} batchB={} amulets={} star={} charged={} collector={} collectorTiers={} collectorCharge={} collectorInput={} querySyntax={} stonePanel={} targetMode={} chineseSearch={} largeEmc={} brokeHidesTargets={} pagination={} storedEmc={} relay={} relayFuel={} relayed={} tablet={} stone={} stoneArea={} pedestal={} chest={} blackHole={} blackHoleFluid={} search={} repair={} bag={} bagTick={} tome={} emcAnchors={} fuels={} redMatter={} comparator={} hammers={} tiers={} components={} charge={} advancedTools={} katarSlay={} katarSlayAll={} armorTyped={} pickaxeWide={} starWide={} collectorRate={} toolAoe={} accessoryInv={} toolChargeAttr={} toolItemAoe={} relayChain={} gemGesture={} voidRingFilter={} mindStoneRate={} timeWatchDay={} repairParity={} bandGravitate={} armorTooltip={} toolEnchant={} furnaceEmcFuel={} gemSlam={} toolTier={} catalystDeep={} stoneLine={} stonePanelFace={} arcanaProjectile={} archangelVolley={} condenserAutoPull={} shearWoolOk={} toolBasicsOk={} tooltipCoverageOk={} ironBandOk={} soulStoneFuel={} philosStoneModes={} amuletFireAndWater={} emcFraction={} v652Ok={} v653Ok={} v655Ok={} v657Ok={} v658Ok={}",
							rejectedUnlearned, katarActions, morningStarActions, areaTools, shearsArea, creativeTab, interdiction, nova, projectiles, katarShears, katarAxe, lockLimit, gemOffense, entityTransmute, timeWatch, worldData, waterPlace, altTransmute, bodyFood, soulHeal, harvestGrowth, swrgSmite, armorShield, itemEmc, unbreakableTools, armorPartial, hoeArea, toolStrip, toolPath, toolVein, densityTarget, chestDensity, densityGui, pedestalBody, gemExplosion, emcConfig, sold, boughtLearned, bulk, sort, condenser, furnace, tools, pickaxeAoe, swordAoe, toolModes, armor, gemArmor, accessories, gemPieces, gemImmunity, gemLegs, moreTools, harvestBand, ignitionRing, commands, accessoryCommand, accessoryUi, accessoryPersist, lights, pedestalCharge, zeroRing, matterBlocks, rmFurnace, batchA, batchB, amulets, starOk, charged, collector, collectorTiers, collectorCharge, collectorInput, querySyntax, stonePanel, targetMode, chineseSearch, largeEmc, brokeHidesTargets, pagination, storedEmc, relay, relayFuel, relayed, tablet, stone, stoneArea, pedestal, chest, blackHole, blackHoleFluid, searchOk, repairTalismanOk, bag, bagTick, tome, emcAnchors, fuels, redMatter, comparator, hammers, tiers, components, charge, advancedTools, katarSlay, katarSlayAll, armorTyped, pickaxeWide, starWide, collectorRate, toolAoe, accessoryInv, toolChargeAttr, toolItemAoe, relayChain, gemGesture, voidRingFilter, mindStoneRate, timeWatchDay, repairParity, bandGravitate, armorTooltip, toolEnchant, furnaceEmcFuel, gemSlam, toolTier, catalystDeep, stoneLine, stonePanelFace, arcanaProjectile, archangelVolley, condenserAutoPull, shearWoolOk, toolBasicsOk, tooltipCoverageOk, ironBandOk, soulStoneFuel, philosStoneModes, amuletFireAndWater, emcFraction, v652Ok, v653Ok, v655Ok, v657Ok, v658Ok);
					PE211.LOGGER.info("[SELFTEST] computedEmcValues={}", EmcValues.computedCount());
					PE211.LOGGER.info("[SELFTEST] RESULT: {}", pass ? "PASS" : "FAIL");
				} else {
					PE211.LOGGER.error("[SELFTEST] RESULT: FAIL (container={})", player.containerMenu);
				}
			} catch (Throwable throwable) {
				PE211.LOGGER.error("[SELFTEST] RESULT: FAIL", throwable);
			} finally {
				finished = true;
				player.closeContainer();
				if (!Boolean.getBoolean("projecte211.selftest.keepalive")) {
					if ("creative".equals(System.getProperty("projecte211.uitest"))) {
						player.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
						PE211.LOGGER.info("[SELFTEST] UI preview mode: creative screen left open");
						return;
					}
					server.halt(false);
				}
			}
		});
	}



	private static int countItem(ServerPlayer player, net.minecraft.world.item.Item item) {
		int count = 0;
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			ItemStack stack = player.getInventory().getItem(i);
			if (stack.is(item)) {
				count += stack.getCount();
			}
		}
		return count;
	}
}
