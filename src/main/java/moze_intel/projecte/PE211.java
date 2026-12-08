package moze_intel.projecte;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.util.Unit;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;
import moze_intel.projecte.gameObjs.AlchemicalBagItem;
import moze_intel.projecte.gameObjs.AlchemicalBagMenu;
import moze_intel.projecte.gameObjs.AlchemicalChestBlock;
import moze_intel.projecte.gameObjs.AlchemicalChestBlockEntity;
import moze_intel.projecte.gameObjs.AlchemicalChestMenu;
import moze_intel.projecte.gameObjs.AccessoryAbilities;
import moze_intel.projecte.gameObjs.ArchangelSmiteItem;
import moze_intel.projecte.gameObjs.AreaShearsItem;
import moze_intel.projecte.gameObjs.AreaToolItem;
import moze_intel.projecte.gameObjs.IronBandItem;
import moze_intel.projecte.gameObjs.CatalyticLensItem;
import moze_intel.projecte.gameObjs.DestructionCatalystItem;
import moze_intel.projecte.gameObjs.DiviningRodItem;
import moze_intel.projecte.gameObjs.GemOfEternalDensityItem;
import moze_intel.projecte.gameObjs.HyperkineticLensItem;
import moze_intel.projecte.gameObjs.MercurialEyeItem;
import moze_intel.projecte.gameObjs.ArcanaRingItem;
import moze_intel.projecte.gameObjs.LifeStoneItem;
import moze_intel.projecte.gameObjs.MindStoneItem;
import moze_intel.projecte.gameObjs.VoidRingItem;
import moze_intel.projecte.gameObjs.BlackHoleBandItem;
import moze_intel.projecte.gameObjs.BodyStoneItem;
import moze_intel.projecte.gameObjs.SoulStoneItem;
import moze_intel.projecte.gameObjs.WatchOfFlowingTimeItem;
import moze_intel.projecte.gameObjs.ZeroRingItem;
import moze_intel.projecte.gameObjs.SwiftwolfRingItem;
import moze_intel.projecte.gameObjs.CondenserBlock;
import moze_intel.projecte.gameObjs.CondenserMK2Block;
import moze_intel.projecte.gameObjs.CondenserMK2BlockEntity;
import moze_intel.projecte.gameObjs.CondenserMK2Menu;
import moze_intel.projecte.gameObjs.CondenserBlockEntity;
import moze_intel.projecte.gameObjs.CondenserMenu;
import moze_intel.projecte.gameObjs.DarkMatterFurnaceBlock;
import moze_intel.projecte.gameObjs.DarkMatterFurnaceBlockEntity;
import moze_intel.projecte.gameObjs.DarkMatterFurnaceMenu;
import moze_intel.projecte.gameObjs.DarkMatterPedestalBlock;
import moze_intel.projecte.gameObjs.DarkMatterPedestalBlockEntity;
import moze_intel.projecte.gameObjs.DarkMatterPickaxeItem;
import moze_intel.projecte.gameObjs.DarkMatterSwordItem;
import moze_intel.projecte.gameObjs.EvertideAmuletItem;
import moze_intel.projecte.gameObjs.GemArmorAbilities;
import moze_intel.projecte.gameObjs.HammerItem;
import moze_intel.projecte.gameObjs.HarvestGoddessBandItem;
import moze_intel.projecte.gameObjs.IgnitionRingItem;
import moze_intel.projecte.gameObjs.InterdictionTorchBlock;
import moze_intel.projecte.gameObjs.InterdictionTorchBlockEntity;
import moze_intel.projecte.gameObjs.NovaPrimedEntity;
import moze_intel.projecte.gameObjs.NovaBlock;
import moze_intel.projecte.gameObjs.CovalenceRepairRecipe;
import moze_intel.projecte.gameObjs.KleinStarRecipe;
import moze_intel.projecte.gameObjs.PhiloStoneSmeltingRecipe;
import moze_intel.projecte.gameObjs.KatarItem;
import moze_intel.projecte.gameObjs.MorningStarItem;
import moze_intel.projecte.gameObjs.VolcaniteAmuletItem;
import moze_intel.projecte.gameObjs.EnergyCollectorBlock;
import moze_intel.projecte.gameObjs.EnergyCollectorBlockEntity;
import moze_intel.projecte.gameObjs.EnergyCollectorMenu;
import moze_intel.projecte.gameObjs.KleinStarItem;
import moze_intel.projecte.gameObjs.ToolHelper;
import moze_intel.projecte.gameObjs.PEDataComponents;
import moze_intel.projecte.gameObjs.HomingArrow;
import moze_intel.projecte.gameObjs.PhilosophersStoneItem;
import moze_intel.projecte.gameObjs.RedMatterPickaxeItem;
import moze_intel.projecte.gameObjs.RedMatterFurnaceBlock;
import moze_intel.projecte.gameObjs.RedMatterFurnaceBlockEntity;
import moze_intel.projecte.gameObjs.RedMatterSwordItem;
import moze_intel.projecte.gameObjs.RepairTalismanItem;
import moze_intel.projecte.gameObjs.RelayBlock;
import moze_intel.projecte.gameObjs.RelayBlockEntity;
import moze_intel.projecte.gameObjs.RelayMenu;
import moze_intel.projecte.gameObjs.TransmutationMenu;
import moze_intel.projecte.gameObjs.TransmutationTableBlock;
import moze_intel.projecte.gameObjs.TomeOfKnowledgeItem;
import moze_intel.projecte.gameObjs.TransmutationTabletItem;
import moze_intel.projecte.network.EmcSyncPayload;
import moze_intel.projecte.network.SearchPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.CreativeModeTab;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PE211 implements ModInitializer {

	/** Original EnumMatterType: dark matter attack 3 / efficiency 14, red matter attack 4 / efficiency 16.
	 *  Durability is non-zero because tools keep their UNBREAKABLE component, but 1.21.11 requires a positive max damage. */
	public static final net.minecraft.world.item.ToolMaterial MATTER_DARK = new net.minecraft.world.item.ToolMaterial(
			net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2048, 14.0F, 3.0F, 1,
			net.minecraft.tags.ItemTags.NETHERITE_TOOL_MATERIALS);
	public static final net.minecraft.world.item.ToolMaterial MATTER_RED = new net.minecraft.world.item.ToolMaterial(
			net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2048, 16.0F, 4.0F, 1,
			net.minecraft.tags.ItemTags.NETHERITE_TOOL_MATERIALS);

	/** Original PEArmorMaterials: toughness 2.0, knockback DM 0.1 / RM 0.2 / Gem 0.25, enchantment value 0. */
	public static final net.minecraft.world.item.equipment.ArmorMaterial MATTER_ARMOR_DM = matterArmor(0.1F, "dm_armor");
	public static final net.minecraft.world.item.equipment.ArmorMaterial MATTER_ARMOR_RM = matterArmor(0.2F, "rm_armor");
	public static final net.minecraft.world.item.equipment.ArmorMaterial MATTER_ARMOR_GEM = matterArmor(0.25F, "gem_armor");

	private static net.minecraft.world.item.equipment.ArmorMaterial matterArmor(float knockback, String assetName) {
		return new net.minecraft.world.item.equipment.ArmorMaterial(
				net.minecraft.world.item.equipment.ArmorMaterials.NETHERITE.durability(),
				net.minecraft.world.item.equipment.ArmorMaterials.NETHERITE.defense(),
				net.minecraft.world.item.equipment.ArmorMaterials.NETHERITE.enchantmentValue(),
				net.minecraft.world.item.equipment.ArmorMaterials.NETHERITE.equipSound(),
				2.0F,
				knockback,
				net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,
						Identifier.fromNamespaceAndPath(MODID, "matter_armor_repair")),
				net.minecraft.resources.ResourceKey.create(net.minecraft.world.item.equipment.EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(MODID, assetName)));
	}

	public static final String MODID = "projecte";
	public static net.minecraft.server.MinecraftServer SERVER;
	public static final ResourceKey<CreativeModeTab> PROJECTE_TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB,
			Identifier.fromNamespaceAndPath(MODID, "projecte"));
	public static final Logger LOGGER = LoggerFactory.getLogger("ProjectE");

	public static Block TRANSMUTATION_TABLE;
	public static Block INTERDICTION_TORCH;
	public static Block WALL_INTERDICTION_TORCH;
	public static Block NOVA_CATALYST;
	public static Block NOVA_CATACLYSM;
	public static net.minecraft.world.level.block.entity.BlockEntityType<InterdictionTorchBlockEntity> INTERDICTION_TORCH_BE;
	public static net.minecraft.world.entity.EntityType<NovaPrimedEntity> NOVA_PRIMED;
	public static net.minecraft.world.entity.EntityType<HomingArrow> HOMING_ARROW;
	public static net.minecraft.world.entity.EntityType<moze_intel.projecte.gameObjs.entity.FireProjectile> FIRE_PROJECTILE;
	public static net.minecraft.world.entity.EntityType<moze_intel.projecte.gameObjs.entity.LavaProjectile> LAVA_PROJECTILE;
	public static net.minecraft.world.entity.EntityType<moze_intel.projecte.gameObjs.entity.WaterProjectile> WATER_PROJECTILE;
	public static net.minecraft.world.entity.EntityType<moze_intel.projecte.gameObjs.entity.LensProjectile> LENS_PROJECTILE;
	public static net.minecraft.world.entity.EntityType<moze_intel.projecte.gameObjs.entity.SWRGProjectile> SWRG_PROJECTILE;
	public static net.minecraft.world.entity.EntityType<moze_intel.projecte.gameObjs.entity.MobRandomizer> MOB_RANDOMIZER;
	public static RecipeSerializer<CovalenceRepairRecipe> COVALENCE_REPAIR_SERIALIZER;
	public static RecipeSerializer<PhiloStoneSmeltingRecipe> PHILO_STONE_SMELTING_SERIALIZER;
	public static RecipeSerializer<KleinStarRecipe> KLEIN_STAR_SERIALIZER;
	public static Block ENERGY_COLLECTOR;
	public static Block COLLECTOR_MK2;
	public static Block COLLECTOR_MK3;
	public static Block RELAY_MK2;
	public static Block RELAY_MK3;
	public static Block CONDENSER;
	public static Block RELAY;
	public static Block DARK_MATTER_FURNACE;
	public static Item DARK_MATTER_SWORD;
	public static Item DARK_MATTER_PICKAXE;
	public static Item DARK_MATTER_HELMET;
	public static Item DARK_MATTER_CHESTPLATE;
	public static Item DARK_MATTER_LEGGINGS;
	public static Item DARK_MATTER_BOOTS;
	public static Item KLEIN_STAR_EIN;
	public static Item KLEIN_STAR_ZWEI;
	public static Item KLEIN_STAR_DREI;
	public static Item KLEIN_STAR_VIER;
	public static Item KLEIN_STAR_SPHERE;
	public static Item KLEIN_STAR_OMEGA;
	public static Item GEM_HELMET;
	public static Item GEM_CHESTPLATE;
	public static Item GEM_LEGGINGS;
	public static Item GEM_BOOTS;
	public static Item TOME_OF_KNOWLEDGE;
	public static Item REPAIR_TALISMAN;
	public static Item BLACK_HOLE_BAND;
	public static Item SWIFTWOLF_RING;
	public static Item ALCHEMICAL_COAL;
	public static Item IRON_BAND;
	public static Item LOW_COVALENCE_DUST;
	public static Item MEDIUM_COVALENCE_DUST;
	public static Item HIGH_COVALENCE_DUST;
	public static Item SOUL_STONE;
	public static Item BODY_STONE;
	public static Item WATCH_OF_FLOWING_TIME;
	public static Item MOBIUS_FUEL;
	public static Item AETERNALIS_FUEL;
	public static Item DARK_MATTER;
	public static Item RED_MATTER;
	public static Item RM_SWORD;
	public static Item RM_PICK;
	public static Item RM_HELMET;
	public static Item RM_CHESTPLATE;
	public static Item RM_LEGGINGS;
	public static Item RM_BOOTS;
	public static Item DM_HAMMER;
	public static Item RM_HAMMER;
	public static Item RM_KATAR;
	public static Item RM_MORNING_STAR;
	public static Item DM_AXE;
	public static Item DM_SHOVEL;
	public static Item DM_HOE;
	public static Item DM_SHEARS;
	public static Item RM_AXE;
	public static Item RM_SHOVEL;
	public static Item RM_HOE;
	public static Item RM_SHEARS;
	public static Item HARVEST_GODDESS_BAND;
	public static Item IGNITION_RING;
	public static Item ZERO_RING;
	public static Item DIVINING_ROD_1;
	public static Item DIVINING_ROD_2;
	public static Item DIVINING_ROD_3;
	public static Item CATALYTIC_LENS;
	public static Item HYPERKINETIC_LENS;
	public static Item DESTRUCTION_CATALYST;
	public static Item MERCURIAL_EYE;
	public static Item ARCHANGEL_SMITE;
	public static Item GEM_OF_ETERNAL_DENSITY;
	public static Item LIFE_STONE;
	public static Item MIND_STONE;
	public static Item ARCANA_RING;
	public static Item VOID_RING;
	public static Item EVERTIDE_AMULET;
	public static Item VOLCANITE_AMULET;
	public static Item TRANSMUTATION_TABLET;
	public static Item PHILOSOPHERS_STONE;
	public static MenuType<TransmutationMenu> TRANSMUTATION_MENU;
	public static MenuType<moze_intel.projecte.gameObjs.EternalDensityMenu> ETERNAL_DENSITY_MENU;
	public static MenuType<moze_intel.projecte.gameObjs.AccessoryMenu> ACCESSORY_MENU;
	public static MenuType<moze_intel.projecte.gameObjs.MercurialEyeMenu> MERCURIAL_EYE_MENU;
	public static MenuType<AlchemicalChestMenu> ALCHEMICAL_CHEST_MENU;
	public static Block ALCHEMICAL_CHEST;
	public static Block ALCHEMICAL_COAL_BLOCK;
	public static Block DARK_MATTER_BLOCK;
	public static Block RED_MATTER_BLOCK;
	public static Block MOBIUS_FUEL_BLOCK;
	public static Block AETERNALIS_FUEL_BLOCK;
	public static final Map<DyeColor, Item> ALCHEMICAL_BAGS = new EnumMap<>(DyeColor.class);
	public static MenuType<AlchemicalBagMenu> ALCHEMICAL_BAG_MENU;
	public static Block DARK_MATTER_PEDESTAL;
	public static net.minecraft.world.level.block.entity.BlockEntityType<EnergyCollectorBlockEntity> ENERGY_COLLECTOR_BE;
	public static MenuType<EnergyCollectorMenu> ENERGY_COLLECTOR_MENU;
	public static net.minecraft.world.level.block.entity.BlockEntityType<RelayBlockEntity> RELAY_BE;
	public static MenuType<RelayMenu> RELAY_MENU;
	public static net.minecraft.world.level.block.entity.BlockEntityType<CondenserBlockEntity> CONDENSER_BE;
	public static MenuType<CondenserMenu> CONDENSER_MENU;
	public static Block CONDENSER_MK2;
	public static net.minecraft.world.level.block.entity.BlockEntityType<CondenserMK2BlockEntity> CONDENSER_MK2_BE;
	public static MenuType<CondenserMK2Menu> CONDENSER_MK2_MENU;
	public static net.minecraft.world.level.block.entity.BlockEntityType<DarkMatterFurnaceBlockEntity> DARK_MATTER_FURNACE_BE;
	public static Block RED_MATTER_FURNACE;
	public static net.minecraft.world.level.block.entity.BlockEntityType<RedMatterFurnaceBlockEntity> RED_MATTER_FURNACE_BE;
	public static MenuType<DarkMatterFurnaceMenu> DARK_MATTER_FURNACE_MENU;
	public static net.minecraft.world.level.block.entity.BlockEntityType<AlchemicalChestBlockEntity> ALCHEMICAL_CHEST_BE;
	public static net.minecraft.world.level.block.entity.BlockEntityType<DarkMatterPedestalBlockEntity> DARK_MATTER_PEDESTAL_BE;

	private static ResourceKey<CreativeModeTab> key(String path) {
		return ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("minecraft", path));
	}

	@Override
	public void onInitialize() {
		moze_intel.projecte.gameObjs.AccessoryData.ensureRegistered();

		PEDataComponents.touch();
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.overworld().getGameTime() % 20L == 0L) {
				for (net.minecraft.server.level.ServerPlayer player : server.getPlayerList().getPlayers()) {
					BagStore.tickPlayer(player);
				}
			}
		});
		PayloadTypeRegistry.playS2C().register(moze_intel.projecte.network.EmcBalancePayload.TYPE, moze_intel.projecte.network.EmcBalancePayload.CODEC);
		PayloadTypeRegistry.playC2S().register(moze_intel.projecte.network.GemTogglePayload.TYPE, moze_intel.projecte.network.GemTogglePayload.CODEC);
		PayloadTypeRegistry.playC2S().register(moze_intel.projecte.network.OpenAccessoriesPayload.TYPE, moze_intel.projecte.network.OpenAccessoriesPayload.CODEC);

		PayloadTypeRegistry.playC2S().register(moze_intel.projecte.network.KeyActionPayload.TYPE,
				moze_intel.projecte.network.KeyActionPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(moze_intel.projecte.network.AirAttackPayload.TYPE,
				moze_intel.projecte.network.AirAttackPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(moze_intel.projecte.network.AirAttackPayload.TYPE,
				(payload, context) -> context.server()
						.execute(() -> moze_intel.projecte.gameObjs.ArchangelSmiteItem.onLeftClick(context.player())));
		ServerPlayNetworking.registerGlobalReceiver(moze_intel.projecte.network.KeyActionPayload.TYPE,
				(payload, context) -> context.server()
						.execute(() -> moze_intel.projecte.gameObjs.KeyActions.handle(context.player(), payload.action())));
		PayloadTypeRegistry.playC2S().register(moze_intel.projecte.network.ToolControlPayload.TYPE,
				moze_intel.projecte.network.ToolControlPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(moze_intel.projecte.network.ToolControlPayload.TYPE,
				(payload, context) -> context.server()
						.execute(() -> moze_intel.projecte.gameObjs.ToolControl.handle(context.player(), payload.action())));
		ServerPlayNetworking.registerGlobalReceiver(moze_intel.projecte.network.OpenAccessoriesPayload.TYPE, (payload, context) ->
				context.server().execute(() -> ProjectECommands.openAccessories(context.player())));
		ServerPlayNetworking.registerGlobalReceiver(moze_intel.projecte.network.GemTogglePayload.TYPE, (payload, context) ->
				context.server().execute(() -> {
					var helmet = context.player().getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD);
					if (helmet.is(moze_intel.projecte.PE211.GEM_HELMET)) {
						helmet.set(moze_intel.projecte.gameObjs.PEDataComponents.ACTIVE, payload.enabled());
						context.player().displayClientMessage(net.minecraft.network.chat.Component.literal("GEM 濠㈣埖绮忛～瀣熼垾宕囩: " + (payload.enabled() ? "on" : "off")), true);
					}
				}));
		// Original ArchangelSmite fires its ten-arrow volley on a left click (block, entity or empty air)
		net.fabricmc.fabric.api.event.player.AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
			if (hand == net.minecraft.world.InteractionHand.MAIN_HAND && ArchangelSmiteItem.onLeftClick(player)) {
				return net.minecraft.world.InteractionResult.SUCCESS;
			}
			return net.minecraft.world.InteractionResult.PASS;
		});
		net.fabricmc.fabric.api.event.player.AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			if (hand == net.minecraft.world.InteractionHand.MAIN_HAND && ArchangelSmiteItem.onLeftClick(player)) {
				return net.minecraft.world.InteractionResult.SUCCESS;
			}
			return net.minecraft.world.InteractionResult.PASS;
		});
		// Original PhilosophersStone#onItemUseFirst: fires before the block's own right-click handler.
		net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register((player, level, hand, hitResult) ->
				PhilosophersStoneItem.onUseBlock(player, level, hand, hitResult));
		// Armor mitigation is applied once by LivingEntityDamageMixin before the armour pipeline.
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> ProjectECommands.register(dispatcher));
		Identifier tableId = Identifier.fromNamespaceAndPath(MODID, "transmutation_table");
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, tableId);
		BlockBehaviour.Properties blockProperties = BlockBehaviour.Properties.of().strength(10.0F, 30.0F).setId(blockKey);
		TRANSMUTATION_TABLE = Registry.register(BuiltInRegistries.BLOCK, tableId, new TransmutationTableBlock(blockProperties));
		Item tableItem = Registry.register(BuiltInRegistries.ITEM, tableId,
				new BlockItem(TRANSMUTATION_TABLE, new Item.Properties().useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, tableId))));
		Identifier interdictionId = Identifier.fromNamespaceAndPath(MODID, "interdiction_torch");
		INTERDICTION_TORCH = Registry.register(BuiltInRegistries.BLOCK, interdictionId,
				new InterdictionTorchBlock(BlockBehaviour.Properties.of().strength(0.0F).noCollision().lightLevel(state -> 14)
						.setId(ResourceKey.create(Registries.BLOCK, interdictionId))));
		Registry.register(BuiltInRegistries.ITEM, interdictionId,
				new BlockItem(INTERDICTION_TORCH, new Item.Properties().useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, interdictionId))));
		Identifier wallId = Identifier.fromNamespaceAndPath(MODID, "wall_interdiction_torch");
		WALL_INTERDICTION_TORCH = Registry.register(BuiltInRegistries.BLOCK, wallId,
				new InterdictionTorchBlock(BlockBehaviour.Properties.of().strength(0.0F).noCollision().lightLevel(state -> 14)
						.setId(ResourceKey.create(Registries.BLOCK, wallId))));
		INTERDICTION_TORCH_BE = moze_intel.projecte.gameObjs.BlockEntityTypes.register("interdiction_torch",
				InterdictionTorchBlockEntity::new, INTERDICTION_TORCH, WALL_INTERDICTION_TORCH);
		InterdictionTorchBlockEntity.TYPE = INTERDICTION_TORCH_BE;
		Identifier novaCatalystId = Identifier.fromNamespaceAndPath(MODID, "nova_catalyst");
		NOVA_CATALYST = Registry.register(BuiltInRegistries.BLOCK, novaCatalystId,
				new NovaBlock(BlockBehaviour.Properties.of().strength(0.0F).instabreak().setId(ResourceKey.create(Registries.BLOCK, novaCatalystId)), 16.0F));
		Registry.register(BuiltInRegistries.ITEM, novaCatalystId,
				new BlockItem(NOVA_CATALYST, new Item.Properties().useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, novaCatalystId))));
		Identifier novaCataclysmId = Identifier.fromNamespaceAndPath(MODID, "nova_cataclysm");
		NOVA_CATACLYSM = Registry.register(BuiltInRegistries.BLOCK, novaCataclysmId,
				new NovaBlock(BlockBehaviour.Properties.of().strength(0.0F).instabreak().setId(ResourceKey.create(Registries.BLOCK, novaCataclysmId)), 48.0F));
		Registry.register(BuiltInRegistries.ITEM, novaCataclysmId,
				new BlockItem(NOVA_CATACLYSM, new Item.Properties().useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, novaCataclysmId))));
		//Vanilla TNT is flammable (ignite 15 / burn 100); nova blocks use the same odds so fire can ignite them
		if (net.minecraft.world.level.block.Blocks.FIRE instanceof net.minecraft.world.level.block.FireBlock fireBlock) {
			fireBlock.setFlammable(NOVA_CATALYST, 15, 100);
			fireBlock.setFlammable(NOVA_CATACLYSM, 15, 100);
		}
		Identifier novaPrimedId = Identifier.fromNamespaceAndPath(MODID, "nova_primed");
		NOVA_PRIMED = Registry.register(BuiltInRegistries.ENTITY_TYPE, novaPrimedId,
				net.minecraft.world.entity.EntityType.Builder.of(NovaPrimedEntity::new, net.minecraft.world.entity.MobCategory.MISC)
						.sized(0.98F, 0.98F).clientTrackingRange(10)
						.build(ResourceKey.create(Registries.ENTITY_TYPE, novaPrimedId)));
		Identifier homingId = Identifier.fromNamespaceAndPath(MODID, "homing_arrow");
		HOMING_ARROW = Registry.register(BuiltInRegistries.ENTITY_TYPE, homingId,
				net.minecraft.world.entity.EntityType.Builder.<HomingArrow>of(HomingArrow::new, net.minecraft.world.entity.MobCategory.MISC)
						.sized(0.5F, 0.5F).eyeHeight(0.13F).clientTrackingRange(4)
						.build(ResourceKey.create(Registries.ENTITY_TYPE, homingId)));
		FIRE_PROJECTILE = registerProjectileEntity("fire_projectile", moze_intel.projecte.gameObjs.entity.FireProjectile::new);
		LAVA_PROJECTILE = registerProjectileEntity("lava_projectile", moze_intel.projecte.gameObjs.entity.LavaProjectile::new);
		WATER_PROJECTILE = registerProjectileEntity("water_projectile", moze_intel.projecte.gameObjs.entity.WaterProjectile::new);
		LENS_PROJECTILE = registerProjectileEntity("lens_projectile", moze_intel.projecte.gameObjs.entity.LensProjectile::new);
		SWRG_PROJECTILE = registerProjectileEntity("swrg_projectile", moze_intel.projecte.gameObjs.entity.SWRGProjectile::new);
		MOB_RANDOMIZER = registerProjectileEntity("mob_randomizer", moze_intel.projecte.gameObjs.entity.MobRandomizer::new);
		ENERGY_COLLECTOR = registerCollectorBlock("collector_mk1", EnergyCollectorBlockEntity.Tier.MK1);
		COLLECTOR_MK2 = registerCollectorBlock("collector_mk2", EnergyCollectorBlockEntity.Tier.MK2);
		COLLECTOR_MK3 = registerCollectorBlock("collector_mk3", EnergyCollectorBlockEntity.Tier.MK3);
		ENERGY_COLLECTOR_BE = moze_intel.projecte.gameObjs.BlockEntityTypes.register("collector", EnergyCollectorBlockEntity::new,
				ENERGY_COLLECTOR, COLLECTOR_MK2, COLLECTOR_MK3);
		EnergyCollectorBlockEntity.TYPE = ENERGY_COLLECTOR_BE;
		ENERGY_COLLECTOR_MENU = Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath(MODID, "collector_mk1"),
				new ExtendedScreenHandlerType<EnergyCollectorMenu, BlockPos>(
						(id, inventory, pos) -> new EnergyCollectorMenu(id, inventory, pos), blockPosCodec()));
		Identifier condenserId = Identifier.fromNamespaceAndPath(MODID, "condenser_mk1");
		ResourceKey<Block> condenserKey = ResourceKey.create(Registries.BLOCK, condenserId);
		CONDENSER = Registry.register(BuiltInRegistries.BLOCK, condenserId,
				new CondenserBlock(BlockBehaviour.Properties.of().strength(10.0F, 3_600_000.F).setId(condenserKey)));
		Registry.register(BuiltInRegistries.ITEM, condenserId,
				new BlockItem(CONDENSER, new Item.Properties().useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, condenserId))));
		CONDENSER_BE = moze_intel.projecte.gameObjs.BlockEntityTypes.register("condenser_mk1", CondenserBlockEntity::new, CONDENSER);
		CondenserBlockEntity.TYPE = CONDENSER_BE;
		CONDENSER_MENU = Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath(MODID, "condenser_mk1"),
				new ExtendedScreenHandlerType<CondenserMenu, BlockPos>(
						(id, inventory, pos) -> new CondenserMenu(id, inventory, pos), blockPosCodec()));
		Identifier condenser2Id = Identifier.fromNamespaceAndPath(MODID, "condenser_mk2");
		ResourceKey<Block> condenser2Key = ResourceKey.create(Registries.BLOCK, condenser2Id);
		CONDENSER_MK2 = Registry.register(BuiltInRegistries.BLOCK, condenser2Id,
				new CondenserMK2Block(BlockBehaviour.Properties.of().strength(10.0F, 3_600_000.F).setId(condenser2Key)));
		Registry.register(BuiltInRegistries.ITEM, condenser2Id,
				new BlockItem(CONDENSER_MK2, new Item.Properties().useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, condenser2Id))));
		CONDENSER_MK2_BE = moze_intel.projecte.gameObjs.BlockEntityTypes.register("condenser_mk2", CondenserMK2BlockEntity::new, CONDENSER_MK2);
		CondenserMK2BlockEntity.TYPE = CONDENSER_MK2_BE;
		CONDENSER_MK2_MENU = Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath(MODID, "condenser_mk2"),
				new ExtendedScreenHandlerType<CondenserMK2Menu, BlockPos>(
						(id, inventory, pos) -> new CondenserMK2Menu(id, inventory, pos), blockPosCodec()));
		RELAY = registerRelayBlock("relay_mk1", RelayBlockEntity.Tier.MK1);
		RELAY_MK2 = registerRelayBlock("relay_mk2", RelayBlockEntity.Tier.MK2);
		RELAY_MK3 = registerRelayBlock("relay_mk3", RelayBlockEntity.Tier.MK3);
		RELAY_BE = moze_intel.projecte.gameObjs.BlockEntityTypes.register("relay", RelayBlockEntity::new,
				RELAY, RELAY_MK2, RELAY_MK3);
		RelayBlockEntity.TYPE = RELAY_BE;
		RELAY_MENU = Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath(MODID, "relay_mk1"),
				new ExtendedScreenHandlerType<RelayMenu, BlockPos>(
						(id, inventory, pos) -> new RelayMenu(id, inventory, pos), blockPosCodec()));
		Identifier furnaceId = Identifier.fromNamespaceAndPath(MODID, "dm_furnace");
		ResourceKey<Block> furnaceKey = ResourceKey.create(Registries.BLOCK, furnaceId);
		DARK_MATTER_FURNACE = Registry.register(BuiltInRegistries.BLOCK, furnaceId,
				new DarkMatterFurnaceBlock(BlockBehaviour.Properties.of().strength(1_000_000.F, 3_000_000.F).requiresCorrectToolForDrops().lightLevel(state -> 14).setId(furnaceKey)));
		Registry.register(BuiltInRegistries.ITEM, furnaceId,
				new BlockItem(DARK_MATTER_FURNACE, new Item.Properties().useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, furnaceId))));
		DARK_MATTER_FURNACE_BE = moze_intel.projecte.gameObjs.BlockEntityTypes.register("dm_furnace", DarkMatterFurnaceBlockEntity::new, DARK_MATTER_FURNACE);
		DarkMatterFurnaceBlockEntity.TYPE = DARK_MATTER_FURNACE_BE;
		Identifier rmFurnaceId = Identifier.fromNamespaceAndPath(MODID, "rm_furnace");
		ResourceKey<Block> rmFurnaceKey = ResourceKey.create(Registries.BLOCK, rmFurnaceId);
		RED_MATTER_FURNACE = Registry.register(BuiltInRegistries.BLOCK, rmFurnaceId,
				new RedMatterFurnaceBlock(BlockBehaviour.Properties.of().strength(2_000_000.F, 6_000_000.F).requiresCorrectToolForDrops().lightLevel(state -> 14).setId(rmFurnaceKey)));
		Registry.register(BuiltInRegistries.ITEM, rmFurnaceId,
				new BlockItem(RED_MATTER_FURNACE, new Item.Properties().useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, rmFurnaceId))));
		RED_MATTER_FURNACE_BE = moze_intel.projecte.gameObjs.BlockEntityTypes.register("rm_furnace", RedMatterFurnaceBlockEntity::new, RED_MATTER_FURNACE);
		RedMatterFurnaceBlockEntity.TYPE = RED_MATTER_FURNACE_BE;
		DARK_MATTER_FURNACE_MENU = Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath(MODID, "dm_furnace"),
				new ExtendedScreenHandlerType<DarkMatterFurnaceMenu, BlockPos>(
						(id, inventory, pos) -> new DarkMatterFurnaceMenu(id, inventory, pos), blockPosCodec()));
		TRANSMUTATION_TABLET = registerItem("transmutation_tablet", TransmutationTabletItem::new);
		PHILOSOPHERS_STONE = registerItem("philosophers_stone", PhilosophersStoneItem::new);
		DARK_MATTER_SWORD = registerItem("dm_sword", properties -> new DarkMatterSwordItem(properties.sword(MATTER_DARK, 9.0F, -2.4F)
				.component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null)
				.component(net.minecraft.core.component.DataComponents.TOOL, ToolHelper.peSwordTool(14.0F, ToolHelper.INCORRECT_FOR_DARK_MATTER_TOOL))));
		DARK_MATTER_PICKAXE = registerItem("dm_pick", properties -> new DarkMatterPickaxeItem(properties.pickaxe(MATTER_DARK, 4.0F, -2.8F)
				.component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null)
				.component(net.minecraft.core.component.DataComponents.TOOL, ToolHelper.matterTool(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE, 14.0F, ToolHelper.INCORRECT_FOR_DARK_MATTER_TOOL))));
		DARK_MATTER_HELMET = registerItem("dm_helmet", properties -> new moze_intel.projecte.gameObjs.ProjectEArmorItem(properties.humanoidArmor(MATTER_ARMOR_DM, ArmorType.HELMET).component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null), 0.80D));
		DARK_MATTER_CHESTPLATE = registerItem("dm_chestplate", properties -> new moze_intel.projecte.gameObjs.ProjectEArmorItem(properties.humanoidArmor(MATTER_ARMOR_DM, ArmorType.CHESTPLATE).component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null), 0.80D));
		DARK_MATTER_LEGGINGS = registerItem("dm_leggings", properties -> new moze_intel.projecte.gameObjs.ProjectEArmorItem(properties.humanoidArmor(MATTER_ARMOR_DM, ArmorType.LEGGINGS).component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null), 0.80D));
		DARK_MATTER_BOOTS = registerItem("dm_boots", properties -> new moze_intel.projecte.gameObjs.ProjectEArmorItem(properties.humanoidArmor(MATTER_ARMOR_DM, ArmorType.BOOTS).component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null), 0.80D));
		KLEIN_STAR_EIN = registerItem("klein_star_ein", properties -> new KleinStarItem(properties.stacksTo(1).durability(50_000)));
		KLEIN_STAR_ZWEI = registerItem("klein_star_zwei", properties -> new KleinStarItem(properties.stacksTo(1).durability(200_000)));
		KLEIN_STAR_DREI = registerItem("klein_star_drei", properties -> new KleinStarItem(properties.stacksTo(1).durability(800_000)));
		KLEIN_STAR_VIER = registerItem("klein_star_vier", properties -> new KleinStarItem(properties.stacksTo(1).durability(3_200_000)));
		KLEIN_STAR_SPHERE = registerItem("klein_star_sphere", properties -> new KleinStarItem(properties.stacksTo(1).durability(12_800_000)));
		KLEIN_STAR_OMEGA = registerItem("klein_star_omega", properties -> new KleinStarItem(properties.stacksTo(1).durability(51_200_000)));
		GEM_HELMET = registerItem("gem_helmet", properties -> new moze_intel.projecte.gameObjs.GemArmorItem(properties.humanoidArmor(MATTER_ARMOR_GEM, ArmorType.HELMET).component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null), net.minecraft.world.entity.EquipmentSlot.HEAD));
		GEM_CHESTPLATE = registerItem("gem_chestplate", properties -> new moze_intel.projecte.gameObjs.GemArmorItem(properties.humanoidArmor(MATTER_ARMOR_GEM, ArmorType.CHESTPLATE).component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null), net.minecraft.world.entity.EquipmentSlot.CHEST));
		GEM_LEGGINGS = registerItem("gem_leggings", properties -> new moze_intel.projecte.gameObjs.GemArmorItem(properties.humanoidArmor(MATTER_ARMOR_GEM, ArmorType.LEGGINGS).component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null), net.minecraft.world.entity.EquipmentSlot.LEGS));
		GEM_BOOTS = registerItem("gem_boots", properties -> new moze_intel.projecte.gameObjs.GemArmorItem(properties.humanoidArmor(MATTER_ARMOR_GEM, ArmorType.BOOTS).component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null), net.minecraft.world.entity.EquipmentSlot.FEET));
		TOME_OF_KNOWLEDGE = registerItem("tome", properties -> new TomeOfKnowledgeItem(properties.stacksTo(1)));
		REPAIR_TALISMAN = registerItem("repair_talisman", properties -> new RepairTalismanItem(properties.stacksTo(1)));
		BLACK_HOLE_BAND = registerItem("black_hole_band", properties -> new BlackHoleBandItem(properties.stacksTo(1)));
		SWIFTWOLF_RING = registerItem("swiftwolf_rending_gale", properties -> new SwiftwolfRingItem(properties.stacksTo(1)));
		IRON_BAND = registerItem("iron_band", properties -> new Item(properties.stacksTo(1)));
		LOW_COVALENCE_DUST = registerItem("low_covalence_dust", properties -> new Item(properties));
		MEDIUM_COVALENCE_DUST = registerItem("medium_covalence_dust", properties -> new Item(properties));
		HIGH_COVALENCE_DUST = registerItem("high_covalence_dust", properties -> new Item(properties));
		SOUL_STONE = registerItem("soul_stone", properties -> new SoulStoneItem(properties.stacksTo(1)));
		BODY_STONE = registerItem("body_stone", properties -> new BodyStoneItem(properties.stacksTo(1)));
		WATCH_OF_FLOWING_TIME = registerItem("watch_of_flowing_time", properties -> new WatchOfFlowingTimeItem(properties.stacksTo(1)));
		ALCHEMICAL_COAL = registerItem("alchemical_coal", properties -> new Item(properties));
		MOBIUS_FUEL = registerItem("mobius_fuel", properties -> new Item(properties));
		AETERNALIS_FUEL = registerItem("aeternalis_fuel", properties -> new Item(properties.rarity(Rarity.RARE)));
		DARK_MATTER = registerItem("dark_matter", properties -> new Item(properties));
		RED_MATTER = registerItem("red_matter", properties -> new Item(properties));
		RM_SWORD = registerItem("rm_sword", properties -> new RedMatterSwordItem(properties.sword(MATTER_RED, 12.0F, -2.4F)
				.component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null)
				.component(net.minecraft.core.component.DataComponents.TOOL, ToolHelper.peSwordTool(16.0F, ToolHelper.INCORRECT_FOR_RED_MATTER_TOOL))));
		RM_PICK = registerItem("rm_pick", properties -> new RedMatterPickaxeItem(properties.pickaxe(MATTER_RED, 4.0F, -2.8F)
				.component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null)
				.component(net.minecraft.core.component.DataComponents.TOOL, ToolHelper.matterTool(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE, 16.0F, ToolHelper.INCORRECT_FOR_RED_MATTER_TOOL))));
		RM_HELMET = registerItem("rm_helmet", properties -> new moze_intel.projecte.gameObjs.ProjectEArmorItem(properties.humanoidArmor(MATTER_ARMOR_RM, ArmorType.HELMET).component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null), 0.90D));
		RM_CHESTPLATE = registerItem("rm_chestplate", properties -> new moze_intel.projecte.gameObjs.ProjectEArmorItem(properties.humanoidArmor(MATTER_ARMOR_RM, ArmorType.CHESTPLATE).component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null), 0.90D));
		RM_LEGGINGS = registerItem("rm_leggings", properties -> new moze_intel.projecte.gameObjs.ProjectEArmorItem(properties.humanoidArmor(MATTER_ARMOR_RM, ArmorType.LEGGINGS).component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null), 0.90D));
		RM_BOOTS = registerItem("rm_boots", properties -> new moze_intel.projecte.gameObjs.ProjectEArmorItem(properties.humanoidArmor(MATTER_ARMOR_RM, ArmorType.BOOTS).component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null), 0.90D));
		DM_HAMMER = registerItem("dm_hammer", properties -> new HammerItem(properties.pickaxe(MATTER_DARK, 10.0F, -3.0F)
				.component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null)
				.component(net.minecraft.core.component.DataComponents.TOOL, ToolHelper.matterTool(ToolHelper.MINEABLE_WITH_PE_HAMMER, 14.0F, ToolHelper.INCORRECT_FOR_DARK_MATTER_TOOL)), 2, 0));
		RM_HAMMER = registerItem("rm_hammer", properties -> new HammerItem(properties.pickaxe(MATTER_RED, 10.0F, -3.0F)
				.component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null)
				.component(net.minecraft.core.component.DataComponents.TOOL, ToolHelper.matterTool(ToolHelper.MINEABLE_WITH_PE_HAMMER, 16.0F, ToolHelper.INCORRECT_FOR_RED_MATTER_TOOL)), 3, 1));
		RM_KATAR = registerItem("rm_katar", properties -> new KatarItem(properties.sword(MATTER_RED, 19.0F, -2.4F)
				.component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null)
				.component(net.minecraft.core.component.DataComponents.TOOL, ToolHelper.matterTool(ToolHelper.MINEABLE_WITH_PE_KATAR, 16.0F, ToolHelper.INCORRECT_FOR_RED_MATTER_TOOL))));
		RM_MORNING_STAR = registerItem("rm_morning_star", properties -> new MorningStarItem(properties.pickaxe(MATTER_RED, 16.0F, -3.0F)
				.component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null)
				.component(net.minecraft.core.component.DataComponents.TOOL, ToolHelper.matterTool(ToolHelper.MINEABLE_WITH_PE_MORNING_STAR, 16.0F, ToolHelper.INCORRECT_FOR_RED_MATTER_TOOL))));
		DM_AXE = registerItem("dm_axe", properties -> new AreaToolItem(properties.axe(MATTER_DARK, 5.0F, -3.0F)
				.component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null), AreaToolItem.Kind.AXE, 2, 0));
		DM_SHOVEL = registerItem("dm_shovel", properties -> new AreaToolItem(properties.shovel(MATTER_DARK, 2.0F, -3.0F)
				.component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null), AreaToolItem.Kind.SHOVEL, 2, 0));
		DM_HOE = registerItem("dm_hoe", properties -> new AreaToolItem(properties.hoe(MATTER_DARK, -3.0F, 0.0F)
				.component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null), AreaToolItem.Kind.HOE, 2, 0));
		DM_SHEARS = registerItem("dm_shears", properties -> new AreaShearsItem(properties
				.component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null)
				.component(net.minecraft.core.component.DataComponents.TOOL, ToolHelper.peShearsTool(14.0F, ToolHelper.INCORRECT_FOR_DARK_MATTER_TOOL)), 2, 0));
		RM_AXE = registerItem("rm_axe", properties -> new AreaToolItem(properties.axe(MATTER_RED, 5.0F, -3.0F)
				.component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null), AreaToolItem.Kind.AXE, 3, 1));
		RM_SHOVEL = registerItem("rm_shovel", properties -> new AreaToolItem(properties.shovel(MATTER_RED, 2.0F, -3.0F)
				.component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null), AreaToolItem.Kind.SHOVEL, 3, 1));
		RM_HOE = registerItem("rm_hoe", properties -> new AreaToolItem(properties.hoe(MATTER_RED, -4.0F, 1.0F)
				.component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null), AreaToolItem.Kind.HOE, 3, 1));
		RM_SHEARS = registerItem("rm_shears", properties -> new AreaShearsItem(properties
				.component(net.minecraft.core.component.DataComponents.ENCHANTABLE, null)
				.component(net.minecraft.core.component.DataComponents.TOOL, ToolHelper.peShearsTool(16.0F, ToolHelper.INCORRECT_FOR_RED_MATTER_TOOL)), 3, 1));
		HARVEST_GODDESS_BAND = registerItem("harvest_goddess_band", properties -> new HarvestGoddessBandItem(properties.stacksTo(1)));
		IGNITION_RING = registerItem("ignition_ring", properties -> new IgnitionRingItem(properties.stacksTo(1)));
		ZERO_RING = registerItem("zero_ring", properties -> new ZeroRingItem(properties.stacksTo(1)));
		DIVINING_ROD_1 = registerItem("divining_rod_1", properties -> new DiviningRodItem(properties.stacksTo(1), 1));
		DIVINING_ROD_2 = registerItem("divining_rod_2", properties -> new DiviningRodItem(properties.stacksTo(1), 2));
		DIVINING_ROD_3 = registerItem("divining_rod_3", properties -> new DiviningRodItem(properties.stacksTo(1), 3));
		CATALYTIC_LENS = registerItem("catalytic_lens", properties -> new CatalyticLensItem(properties.stacksTo(1)));
		HYPERKINETIC_LENS = registerItem("hyperkinetic_lens", properties -> new HyperkineticLensItem(properties.stacksTo(1)));
		DESTRUCTION_CATALYST = registerItem("destruction_catalyst", properties -> new DestructionCatalystItem(properties.stacksTo(1)));
		MERCURIAL_EYE = registerItem("mercurial_eye", properties -> new MercurialEyeItem(properties.stacksTo(1)));
		ARCHANGEL_SMITE = registerItem("archangel_smite", properties -> new ArchangelSmiteItem(properties.stacksTo(1)));
		GEM_OF_ETERNAL_DENSITY = registerItem("gem_of_eternal_density", properties -> new GemOfEternalDensityItem(properties.stacksTo(1)));
		LIFE_STONE = registerItem("life_stone", properties -> new LifeStoneItem(properties.stacksTo(1)));
		MIND_STONE = registerItem("mind_stone", properties -> new MindStoneItem(properties.stacksTo(1)));
		ARCANA_RING = registerItem("arcana_ring", properties -> new ArcanaRingItem(properties.stacksTo(1)));
		VOID_RING = registerItem("void_ring", properties -> new VoidRingItem(properties.stacksTo(1)));
		EVERTIDE_AMULET = registerItem("evertide_amulet", properties -> new EvertideAmuletItem(properties.stacksTo(1)));
		VOLCANITE_AMULET = registerItem("volcanite_amulet", properties -> new VolcaniteAmuletItem(properties.stacksTo(1)));
		EmcValues.registerCustom(Item.BY_BLOCK.get(TRANSMUTATION_TABLE), 10244L);
		EmcValues.registerCustom(TRANSMUTATION_TABLET, 11000L);
		EmcValues.registerCustom(Item.BY_BLOCK.get(INTERDICTION_TORCH), 30000L);
		EmcValues.registerCustom(Item.BY_BLOCK.get(NOVA_CATALYST), 5000L);
		EmcValues.registerCustom(Item.BY_BLOCK.get(NOVA_CATACLYSM), 20000L);
		EmcValues.registerCustom(PHILOSOPHERS_STONE, 9984L);
		EmcValues.registerCustom(Item.BY_BLOCK.get(ENERGY_COLLECTOR), 8000L);
		EmcValues.registerCustom(Item.BY_BLOCK.get(COLLECTOR_MK2), 24000L);
		EmcValues.registerCustom(Item.BY_BLOCK.get(COLLECTOR_MK3), 72000L);
		EmcValues.registerCustom(Item.BY_BLOCK.get(CONDENSER), 12000L);
		EmcValues.registerCustom(Item.BY_BLOCK.get(CONDENSER_MK2), 24000L);
		EmcValues.registerCustom(Item.BY_BLOCK.get(RELAY), 9000L);
		EmcValues.registerCustom(Item.BY_BLOCK.get(RELAY_MK2), 27000L);
		EmcValues.registerCustom(Item.BY_BLOCK.get(RELAY_MK3), 81000L);
		EmcValues.registerCustom(Item.BY_BLOCK.get(DARK_MATTER_FURNACE), 15000L);
		EmcValues.registerCustom(Item.BY_BLOCK.get(RED_MATTER_FURNACE), 60000L);
		EmcValues.registerCustom(DARK_MATTER_SWORD, 221184L);
		EmcValues.registerCustom(DARK_MATTER_PICKAXE, 335872L);
		EmcValues.registerCustom(DARK_MATTER_HELMET, 532480L);
		EmcValues.registerCustom(DARK_MATTER_CHESTPLATE, 851968L);
		EmcValues.registerCustom(DARK_MATTER_LEGGINGS, 745472L);
		EmcValues.registerCustom(DARK_MATTER_BOOTS, 425984L);
		EmcValues.registerCustom(KLEIN_STAR_EIN, 40000L);
		EmcValues.registerCustom(KLEIN_STAR_ZWEI, 80000L);
		EmcValues.registerCustom(KLEIN_STAR_DREI, 160000L);
		EmcValues.registerCustom(KLEIN_STAR_VIER, 320000L);
		EmcValues.registerCustom(KLEIN_STAR_SPHERE, 640000L);
		EmcValues.registerCustom(KLEIN_STAR_OMEGA, 1280000L);
		EmcValues.registerCustom(GEM_HELMET, 4463040L);
		EmcValues.registerCustom(GEM_CHESTPLATE, 5776026L);
		EmcValues.registerCustom(GEM_LEGGINGS, 5004360L);
		EmcValues.registerCustom(GEM_BOOTS, 3891200L);
		EmcValues.registerCustom(REPAIR_TALISMAN, 392L);
		EmcValues.registerCustom(BLACK_HOLE_BAND, 215944L);
		EmcValues.registerCustom(SWIFTWOLF_RING, 429056L);
		EmcValues.registerCustom(IRON_BAND, 2880L);
		EmcValues.registerCustom(LOW_COVALENCE_DUST, 8L);
		EmcValues.registerCustom(MEDIUM_COVALENCE_DUST, 32L);
		EmcValues.registerCustom(HIGH_COVALENCE_DUST, 128L);
		EmcValues.registerCustom(SOUL_STONE, 667584L);
		EmcValues.registerCustom(BODY_STONE, 665370L);
		EmcValues.registerCustom(WATCH_OF_FLOWING_TIME, 568512L);
		EmcValues.registerCustom(ALCHEMICAL_COAL, 512L);
		EmcValues.registerCustom(MOBIUS_FUEL, 2048L);
		EmcValues.registerCustom(AETERNALIS_FUEL, 8192L);
		DarkMatterFurnaceBlockEntity.registerFuel(ALCHEMICAL_COAL, 6400);
		DarkMatterFurnaceBlockEntity.registerFuel(MOBIUS_FUEL, 25600);
		DarkMatterFurnaceBlockEntity.registerFuel(AETERNALIS_FUEL, 102400);
		ALCHEMICAL_COAL_BLOCK = registerFuelBlock("alchemical_coal_block");
		DARK_MATTER_BLOCK = registerMatterBlock("dark_matter_block", 0, 1_000_000.0F, 3_000_000.0F);
		RED_MATTER_BLOCK = registerMatterBlock("red_matter_block", 1, 2_000_000.0F, 6_000_000.0F);
		MOBIUS_FUEL_BLOCK = registerFuelBlock("mobius_fuel_block");
		AETERNALIS_FUEL_BLOCK = registerFuelBlock("aeternalis_fuel_block");
		EmcValues.registerCustom(ALCHEMICAL_COAL_BLOCK.asItem(), 4608L);
		EmcValues.registerCustom(DARK_MATTER_BLOCK.asItem(), 958464L);
		EmcValues.registerCustom(RED_MATTER_BLOCK.asItem(), 2985984L);
		EmcValues.registerCustom(MOBIUS_FUEL_BLOCK.asItem(), 18432L);
		EmcValues.registerCustom(AETERNALIS_FUEL_BLOCK.asItem(), 73728L);
		DarkMatterFurnaceBlockEntity.registerFuel(ALCHEMICAL_COAL_BLOCK.asItem(), 57600);
		DarkMatterFurnaceBlockEntity.registerFuel(MOBIUS_FUEL_BLOCK.asItem(), 230400);
		DarkMatterFurnaceBlockEntity.registerFuel(AETERNALIS_FUEL_BLOCK.asItem(), 921600);
		// Special-recipe base EMC: the potion effects live in POTION_CONTENTS (handled by the component processors), so only the container base is registered here.
		EmcValues.registerCustom(net.minecraft.world.item.Items.SPLASH_POTION, EmcValues.value(net.minecraft.world.item.Items.GUNPOWDER));
		EmcValues.registerCustom(net.minecraft.world.item.Items.LINGERING_POTION,
				EmcValues.value(net.minecraft.world.item.Items.GUNPOWDER) + EmcValues.value(net.minecraft.world.item.Items.DRAGON_BREATH));
		EmcValues.registerCustom(net.minecraft.world.item.Items.TIPPED_ARROW, EmcValues.value(net.minecraft.world.item.Items.ARROW));
		// Register the special fuels with the vanilla furnace as well (matches the original furnace_fuels data map).
		net.fabricmc.fabric.api.registry.FuelRegistryEvents.BUILD.register((builder, context) -> {
			builder.add(ALCHEMICAL_COAL, 6400);
			builder.add(MOBIUS_FUEL, 25600);
			builder.add(AETERNALIS_FUEL, 102400);
			builder.add(ALCHEMICAL_COAL_BLOCK.asItem(), 57600);
			builder.add(MOBIUS_FUEL_BLOCK.asItem(), 230400);
			builder.add(AETERNALIS_FUEL_BLOCK.asItem(), 921600);
		});
		EmcValues.registerCustom(DARK_MATTER, 106496L);
		EmcValues.registerCustom(RED_MATTER, 331776L);
		EmcValues.registerCustom(RM_SWORD, 884736L);
		EmcValues.registerCustom(RM_PICK, 1667072L);
		EmcValues.registerCustom(RM_HELMET, 2191360L);
		EmcValues.registerCustom(RM_CHESTPLATE, 3506176L);
		EmcValues.registerCustom(RM_LEGGINGS, 3067904L);
		EmcValues.registerCustom(RM_BOOTS, 1753088L);
		EmcValues.registerCustom(DM_HAMMER, 434184L);
		EmcValues.registerCustom(RM_HAMMER, 983048L);
		EmcValues.registerCustom(RM_KATAR, 1216516L);
		EmcValues.registerCustom(RM_MORNING_STAR, 1429516L);
		EmcValues.registerCustom(DM_AXE, 330000L);
		EmcValues.registerCustom(DM_SHOVEL, 330000L);
		EmcValues.registerCustom(DM_HOE, 330000L);
		EmcValues.registerCustom(DM_SHEARS, 330000L);
		EmcValues.registerCustom(RM_AXE, 1500000L);
		EmcValues.registerCustom(RM_SHOVEL, 1500000L);
		EmcValues.registerCustom(RM_HOE, 1500000L);
		EmcValues.registerCustom(RM_SHEARS, 1500000L);
		EmcValues.registerCustom(HARVEST_GODDESS_BAND, 300000L);
		EmcValues.registerCustom(IGNITION_RING, 20000L);
		EmcValues.registerCustom(ZERO_RING, 30000L);
		EmcValues.registerCustom(DIVINING_ROD_1, 4000L);
		EmcValues.registerCustom(DIVINING_ROD_2, 12000L);
		EmcValues.registerCustom(DIVINING_ROD_3, 36000L);
		EmcValues.registerCustom(CATALYTIC_LENS, 50000L);
		EmcValues.registerCustom(HYPERKINETIC_LENS, 60000L);
		EmcValues.registerCustom(DESTRUCTION_CATALYST, 80000L);
		EmcValues.registerCustom(MERCURIAL_EYE, 90000L);
		EmcValues.registerCustom(ARCHANGEL_SMITE, 70000L);
		EmcValues.registerCustom(GEM_OF_ETERNAL_DENSITY, 100000L);
		EmcValues.registerCustom(LIFE_STONE, 40000L);
		EmcValues.registerCustom(MIND_STONE, 40000L);
		EmcValues.registerCustom(ARCANA_RING, 60000L);
		EmcValues.registerCustom(VOID_RING, 60000L);
		EmcValues.registerCustom(EVERTIDE_AMULET, 324096L);
		EmcValues.registerCustom(VOLCANITE_AMULET, 324480L);
		TRANSMUTATION_MENU = Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath(MODID, "transmutation"),
				new ExtendedScreenHandlerType<TransmutationMenu, BlockPos>(
						(id, inventory, pos) -> new TransmutationMenu(id, inventory, pos), blockPosCodec()));
		Identifier chestId = Identifier.fromNamespaceAndPath(MODID, "alchemical_chest");
		ResourceKey<Block> chestKey = ResourceKey.create(Registries.BLOCK, chestId);
		ALCHEMICAL_CHEST = Registry.register(BuiltInRegistries.BLOCK, chestId,
				new AlchemicalChestBlock(BlockBehaviour.Properties.of().strength(10.0F, 3_600_000.F).setId(chestKey)));
		Registry.register(BuiltInRegistries.ITEM, chestId,
				new BlockItem(ALCHEMICAL_CHEST, new Item.Properties().useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, chestId))));
		ALCHEMICAL_CHEST_BE = moze_intel.projecte.gameObjs.BlockEntityTypes.register("alchemical_chest", AlchemicalChestBlockEntity::new, ALCHEMICAL_CHEST);
		AlchemicalChestBlockEntity.TYPE = ALCHEMICAL_CHEST_BE;
		ALCHEMICAL_CHEST_MENU = Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath(MODID, "alchemical_chest"),
				new ExtendedScreenHandlerType<AlchemicalChestMenu, BlockPos>(
						(id, inventory, pos) -> new AlchemicalChestMenu(id, inventory, pos), blockPosCodec()));
		for (DyeColor color : DyeColor.values()) {
			ALCHEMICAL_BAGS.put(color, registerItem(color.getName() + "_alchemical_bag",
					properties -> new AlchemicalBagItem(properties.stacksTo(1), color)));
		}
		ALCHEMICAL_BAG_MENU = Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath(MODID, "alchemical_bag"),
				new ExtendedScreenHandlerType<AlchemicalBagMenu, BlockPos>(
						(id, inventory, pos) -> new AlchemicalBagMenu(id, inventory, pos), blockPosCodec()));
		ACCESSORY_MENU = Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath(MODID, "accessories"),
				new ExtendedScreenHandlerType<moze_intel.projecte.gameObjs.AccessoryMenu, Unit>(
						(id, inventory, unit) -> new moze_intel.projecte.gameObjs.AccessoryMenu(id, inventory), Unit.STREAM_CODEC));
		MERCURIAL_EYE_MENU = Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath(MODID, "mercurial_eye"),
				new ExtendedScreenHandlerType<moze_intel.projecte.gameObjs.MercurialEyeMenu, Unit>(
						(id, inventory, unit) -> new moze_intel.projecte.gameObjs.MercurialEyeMenu(id, inventory), Unit.STREAM_CODEC));
		ETERNAL_DENSITY_MENU = Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath(MODID, "eternal_density"),
				new ExtendedScreenHandlerType<moze_intel.projecte.gameObjs.EternalDensityMenu, Unit>(
						(id, inventory, unit) -> new moze_intel.projecte.gameObjs.EternalDensityMenu(id, inventory), Unit.STREAM_CODEC));
		Identifier pedestalId = Identifier.fromNamespaceAndPath(MODID, "dm_pedestal");
		ResourceKey<Block> pedestalKey = ResourceKey.create(Registries.BLOCK, pedestalId);
		DARK_MATTER_PEDESTAL = Registry.register(BuiltInRegistries.BLOCK, pedestalId,
				new DarkMatterPedestalBlock(BlockBehaviour.Properties.of().strength(1_000_000.F, 3_000_000.F).requiresCorrectToolForDrops().lightLevel(state -> 12).setId(pedestalKey)));
		Registry.register(BuiltInRegistries.ITEM, pedestalId,
				new BlockItem(DARK_MATTER_PEDESTAL, new Item.Properties().useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, pedestalId))));
		DARK_MATTER_PEDESTAL_BE = moze_intel.projecte.gameObjs.BlockEntityTypes.register("dm_pedestal", DarkMatterPedestalBlockEntity::new, DARK_MATTER_PEDESTAL);
		DarkMatterPedestalBlockEntity.TYPE = DARK_MATTER_PEDESTAL_BE;
		EmcValues.registerCustom(Item.BY_BLOCK.get(ALCHEMICAL_CHEST), 9000L);
		ALCHEMICAL_BAGS.values().forEach(item -> EmcValues.registerCustom(item, 5000L));
		EmcValues.registerCustom(Item.BY_BLOCK.get(DARK_MATTER_PEDESTAL), 14000L);
		PayloadTypeRegistry.playS2C().register(EmcSyncPayload.TYPE, EmcSyncPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(SearchPayload.TYPE, SearchPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(SearchPayload.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();
			if (player.containerMenu instanceof TransmutationMenu menu && menu.containerId == payload.containerId()) {
				menu.setSearch(payload.query());
			}
		});
		ServerLifecycleEvents.SERVER_STARTING.register(server -> {
			EmcStore.useWorld(server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT));
			BagStore.useWorld(server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT));
			// All block items now exist: re-read the bundled table so its block entries are not lost to load order.
			EmcValues.reloadBundledTable();
		});
		ServerLifecycleEvents.SERVER_STARTED.register(EmcCalculator::compute);
		ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, manager, success) ->
				moze_intel.projecte.gameObjs.WorldTransmutations.reload(manager));
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			SERVER = server;
			EmcConfig.load();
			moze_intel.projecte.config.ProjectEConfig.load();
		});
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				AccessoryAbilities.tick(player);
				moze_intel.projecte.gameObjs.ToolChargeAttribute.apply(player);
			}
		});
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			if (ServerPlayNetworking.canSend(handler.getPlayer(), EmcSyncPayload.TYPE)) {
				ServerPlayNetworking.send(handler.getPlayer(), new EmcSyncPayload(EmcValues.exportValues()));
			}
		});
				Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, PROJECTE_TAB, FabricItemGroup.builder()
				.title(Component.translatable("itemGroup.projecte"))
				.icon(() -> new ItemStack(PHILOSOPHERS_STONE))
				.displayItems((parameters, output) -> {
					for (Item item : BuiltInRegistries.ITEM) {
						if (item != Items.AIR && BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(MODID)) {
							output.accept(item);
						}
					}
				})
				.build());
		ItemGroupEvents.modifyEntriesEvent(key("building_blocks")).register(entries -> {
			entries.getDisplayStacks().add(new ItemStack(DARK_MATTER_BLOCK));
			entries.getDisplayStacks().add(new ItemStack(RED_MATTER_BLOCK));
			entries.getDisplayStacks().add(new ItemStack(ALCHEMICAL_COAL_BLOCK));
			entries.getDisplayStacks().add(new ItemStack(MOBIUS_FUEL_BLOCK));
			entries.getDisplayStacks().add(new ItemStack(AETERNALIS_FUEL_BLOCK));
		});
		ItemGroupEvents.modifyEntriesEvent(key("functional_blocks")).register(entries -> {
			entries.getDisplayStacks().add(new ItemStack(TRANSMUTATION_TABLE));
			entries.getDisplayStacks().add(new ItemStack(ALCHEMICAL_CHEST));
			entries.getDisplayStacks().add(new ItemStack(ENERGY_COLLECTOR));
			entries.getDisplayStacks().add(new ItemStack(COLLECTOR_MK2));
			entries.getDisplayStacks().add(new ItemStack(COLLECTOR_MK3));
			entries.getDisplayStacks().add(new ItemStack(RELAY));
			entries.getDisplayStacks().add(new ItemStack(RELAY_MK2));
			entries.getDisplayStacks().add(new ItemStack(RELAY_MK3));
			entries.getDisplayStacks().add(new ItemStack(CONDENSER));
			entries.getDisplayStacks().add(new ItemStack(CONDENSER_MK2));
			entries.getDisplayStacks().add(new ItemStack(DARK_MATTER_FURNACE));
			entries.getDisplayStacks().add(new ItemStack(RED_MATTER_FURNACE));
			entries.getDisplayStacks().add(new ItemStack(DARK_MATTER_PEDESTAL));
			entries.getDisplayStacks().add(new ItemStack(INTERDICTION_TORCH));
			entries.getDisplayStacks().add(new ItemStack(NOVA_CATALYST));
			entries.getDisplayStacks().add(new ItemStack(NOVA_CATACLYSM));
		});
		ItemGroupEvents.modifyEntriesEvent(key("tools_and_utilities")).register(entries -> {
			for (Item item : new Item[]{DARK_MATTER_PICKAXE, DARK_MATTER_SWORD, DM_AXE, DM_SHOVEL, DM_HOE, DM_HAMMER, DM_SHEARS,
					RM_PICK, RM_SWORD, RM_AXE, RM_SHOVEL, RM_HOE, RM_HAMMER, RM_SHEARS, RM_KATAR, RM_MORNING_STAR,
					PHILOSOPHERS_STONE, TRANSMUTATION_TABLET, TOME_OF_KNOWLEDGE}) {
				entries.getDisplayStacks().add(new ItemStack(item));
			}
			for (Item item : ALCHEMICAL_BAGS.values()) {
				entries.getDisplayStacks().add(new ItemStack(item));
			}
		});
		ItemGroupEvents.modifyEntriesEvent(key("combat")).register(entries -> {
			for (Item item : new Item[]{DARK_MATTER_HELMET, DARK_MATTER_CHESTPLATE, DARK_MATTER_LEGGINGS, DARK_MATTER_BOOTS,
					RM_HELMET, RM_CHESTPLATE, RM_LEGGINGS, RM_BOOTS, GEM_HELMET, GEM_CHESTPLATE, GEM_LEGGINGS, GEM_BOOTS,
					DARK_MATTER_SWORD, RM_SWORD, RM_KATAR, RM_MORNING_STAR, ARCHANGEL_SMITE}) {
				entries.getDisplayStacks().add(new ItemStack(item));
			}
		});
		ItemGroupEvents.modifyEntriesEvent(key("ingredients")).register(entries -> {
			for (Item item : new Item[]{DARK_MATTER, RED_MATTER, ALCHEMICAL_COAL, MOBIUS_FUEL, AETERNALIS_FUEL,
					LOW_COVALENCE_DUST, MEDIUM_COVALENCE_DUST, HIGH_COVALENCE_DUST, IRON_BAND,
					KLEIN_STAR_EIN, KLEIN_STAR_ZWEI, KLEIN_STAR_DREI, KLEIN_STAR_VIER, KLEIN_STAR_SPHERE, KLEIN_STAR_OMEGA,
					DIVINING_ROD_1, DIVINING_ROD_2, DIVINING_ROD_3, CATALYTIC_LENS, HYPERKINETIC_LENS,
					DESTRUCTION_CATALYST, MERCURIAL_EYE, GEM_OF_ETERNAL_DENSITY, LIFE_STONE, MIND_STONE,
					ARCANA_RING, VOID_RING, BLACK_HOLE_BAND, SWIFTWOLF_RING, EVERTIDE_AMULET, VOLCANITE_AMULET,
					REPAIR_TALISMAN, IGNITION_RING, ZERO_RING, HARVEST_GODDESS_BAND, BODY_STONE, SOUL_STONE,
					WATCH_OF_FLOWING_TIME}) {
				entries.getDisplayStacks().add(new ItemStack(item));
			}
		});
		COVALENCE_REPAIR_SERIALIZER = Registry.register(BuiltInRegistries.RECIPE_SERIALIZER,
				Identifier.fromNamespaceAndPath(MODID, "covalence_repair"),
				new RecipeSerializer<CovalenceRepairRecipe>() {
					private final MapCodec<CovalenceRepairRecipe> codec = MapCodec.unit(new CovalenceRepairRecipe());
					private final net.minecraft.network.codec.StreamCodec<RegistryFriendlyByteBuf, CovalenceRepairRecipe> stream =
							net.minecraft.network.codec.StreamCodec.unit(new CovalenceRepairRecipe());
					@Override public MapCodec<CovalenceRepairRecipe> codec() { return codec; }
					@Override public net.minecraft.network.codec.StreamCodec<RegistryFriendlyByteBuf, CovalenceRepairRecipe> streamCodec() { return stream; }
				});
		PHILO_STONE_SMELTING_SERIALIZER = Registry.register(BuiltInRegistries.RECIPE_SERIALIZER,
				Identifier.fromNamespaceAndPath(MODID, "philo_stone_smelting"),
				new RecipeSerializer<PhiloStoneSmeltingRecipe>() {
					private final MapCodec<PhiloStoneSmeltingRecipe> codec = MapCodec.unit(new PhiloStoneSmeltingRecipe());
					private final net.minecraft.network.codec.StreamCodec<RegistryFriendlyByteBuf, PhiloStoneSmeltingRecipe> stream =
							net.minecraft.network.codec.StreamCodec.unit(new PhiloStoneSmeltingRecipe());
					@Override public MapCodec<PhiloStoneSmeltingRecipe> codec() { return codec; }
					@Override public net.minecraft.network.codec.StreamCodec<RegistryFriendlyByteBuf, PhiloStoneSmeltingRecipe> streamCodec() { return stream; }
				});
		KLEIN_STAR_SERIALIZER = Registry.register(BuiltInRegistries.RECIPE_SERIALIZER,
				Identifier.fromNamespaceAndPath(MODID, "klein_star"),
				new RecipeSerializer<KleinStarRecipe>() {
					private final MapCodec<KleinStarRecipe> codec = MapCodec.unit(new KleinStarRecipe());
					private final net.minecraft.network.codec.StreamCodec<RegistryFriendlyByteBuf, KleinStarRecipe> stream =
							net.minecraft.network.codec.StreamCodec.unit(new KleinStarRecipe());
					@Override public MapCodec<KleinStarRecipe> codec() { return codec; }
					@Override public net.minecraft.network.codec.StreamCodec<RegistryFriendlyByteBuf, KleinStarRecipe> streamCodec() { return stream; }
				});
LOGGER.info("ProjectE 1.21.11 core: registered {} and the transmutation menu", tableItem);
		LOGGER.info("ProjectE 1.21.11 EMC catalog has {} items in {} pages", EmcValues.catalogSize(), EmcValues.pageCount());
		SelfTest.install();
	}

	private static Block registerCollectorBlock(String path, EnergyCollectorBlockEntity.Tier tier) {
		Identifier id = Identifier.fromNamespaceAndPath(MODID, path);
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, id);
		Block block = Registry.register(BuiltInRegistries.BLOCK, id,
				new EnergyCollectorBlock(BlockBehaviour.Properties.of().strength(0.3F, 0.9F).lightLevel(state -> tier.light).setId(key), tier));
		Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, id))));
		return block;
	}

	private static Block registerRelayBlock(String path, RelayBlockEntity.Tier tier) {
		Identifier id = Identifier.fromNamespaceAndPath(MODID, path);
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, id);
		Block block = Registry.register(BuiltInRegistries.BLOCK, id,
				new RelayBlock(BlockBehaviour.Properties.of().strength(10.0F, 30.0F).lightLevel(state -> tier.light).setId(key), tier));
		Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, id))));
		return block;
	}

	private static Block registerFuelBlock(String path) {
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(MODID, path));
		Block block = Registry.register(BuiltInRegistries.BLOCK, blockKey,
				new Block(BlockBehaviour.Properties.of().strength(0.5F, 1.5F).setId(blockKey)));
		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, path));
		Registry.register(BuiltInRegistries.ITEM, itemKey, new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(itemKey)));
		return block;
	}

	/** Original {@code MatterBlock}: 1M/3M hardness (dark) and 2M/6M (red), light 14, fire resistant drop. */
	private static Block registerMatterBlock(String path, int matterTier, float hardness, float resistance) {
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(MODID, path));
		Block block = Registry.register(BuiltInRegistries.BLOCK, blockKey,
				new moze_intel.projecte.gameObjs.MatterBlock(BlockBehaviour.Properties.of()
						.strength(hardness, resistance).requiresCorrectToolForDrops().lightLevel(state -> 14).setId(blockKey), matterTier));
		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, path));
		Registry.register(BuiltInRegistries.ITEM, itemKey, new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().fireResistant().setId(itemKey)));
		return block;
	}

	private static final java.util.Set<String> UNBREAKABLE_TOOLS = java.util.Set.of(
			"dm_pick", "dm_sword", "dm_axe", "dm_shovel", "dm_hoe", "dm_hammer", "dm_shears",
			"rm_pick", "rm_sword", "rm_axe", "rm_shovel", "rm_hoe", "rm_hammer", "rm_shears", "rm_katar", "rm_morning_star",
			"dm_helmet", "dm_chestplate", "dm_leggings", "dm_boots",
			"rm_helmet", "rm_chestplate", "rm_leggings", "rm_boots",
			"gem_helmet", "gem_chestplate", "gem_leggings", "gem_boots");

	private static Item registerItem(String path, Function<Item.Properties, Item> factory) {
		Identifier id = Identifier.fromNamespaceAndPath(MODID, path);
		Item.Properties properties = new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id));
		if (UNBREAKABLE_TOOLS.contains(path)) {
			// Original registerTool/registerNoStackFireImmune adds fireResistant() together with the no-durability tool
			// properties; keep both components so lava/fire cannot destroy ProjectE tools or armor.
			properties = properties
					.component(net.minecraft.core.component.DataComponents.UNBREAKABLE, net.minecraft.util.Unit.INSTANCE)
					.fireResistant();
		}
		if ("philosophers_stone".equals(path)) {
			// Original PEItems.registerNoStack: the stone is not stackable.
			properties = properties.stacksTo(1);
		}
		Item item = Registry.register(BuiltInRegistries.ITEM, id, factory.apply(properties));
		return item;
	}

	@SuppressWarnings("unchecked")
	private static StreamCodec<? super RegistryFriendlyByteBuf, BlockPos> blockPosCodec() {
		return (StreamCodec<? super RegistryFriendlyByteBuf, BlockPos>) (StreamCodec<?, BlockPos>) BlockPos.STREAM_CODEC;
	}

	private static <T extends net.minecraft.world.entity.Entity> net.minecraft.world.entity.EntityType<T> registerProjectileEntity(
			String path, net.minecraft.world.entity.EntityType.EntityFactory<T> factory) {
		Identifier id = Identifier.fromNamespaceAndPath(MODID, path);
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, id,
				net.minecraft.world.entity.EntityType.Builder.of(factory, net.minecraft.world.entity.MobCategory.MISC)
						.sized(0.5F, 0.5F).clientTrackingRange(10).updateInterval(10)
						.build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
	}
}


