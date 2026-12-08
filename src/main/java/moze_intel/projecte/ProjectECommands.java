package moze_intel.projecte;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import moze_intel.projecte.gameObjs.GemOfEternalDensityItem;
import moze_intel.projecte.gameObjs.PEDataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.util.Unit;
import moze_intel.projecte.gameObjs.AccessoryMenu;
import moze_intel.projecte.gameObjs.AccessoryContainer;

/**
 * /projecte commands: emc query/set and knowledge learn-all/forget.
 */
public final class ProjectECommands {

	private ProjectECommands() {
	}

	public static void openAccessories(ServerPlayer player) {
		player.openMenu(new AccessoryProvider());
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("projecte")
				.then(Commands.literal("help").executes(context -> {
					var sender = context.getSource();
					for (String line : new String[] {
							"/projecte emc get|reset|add <值>|remove <值>  查询与调整 EMC",
							"/projecte accessories                       打开饰品槽",
							"/projecte knowledge                         查看已学习物品数量",
							"/projecte help                              本帮助" }) {
						sender.sendSystemMessage(Component.literal(line));
					}
					return 1;
				}))
				.then(Commands.literal("emc")
						.executes(context -> {
							ServerPlayer player = context.getSource().getPlayerOrException();
							player.sendSystemMessage(Component.literal("EMC: " + EmcStore.get(player.getUUID())));
							return 1;
						})
						.then(Commands.literal("get")
								.executes(context -> {
									ServerPlayer player = context.getSource().getPlayerOrException();
									player.sendSystemMessage(Component.literal("EMC: " + EmcStore.get(player.getUUID())));
									return 1;
								}))
						.then(Commands.literal("reset")
								.executes(context -> {
									ServerPlayer player = context.getSource().getPlayerOrException();
									EmcStore.set(player.getUUID(), 0L);
									player.sendSystemMessage(Component.literal("EMC 已重置"));
									return 1;
								}))
						.then(Commands.literal("add")
								.then(Commands.argument("value", LongArgumentType.longArg(1))
										.executes(context -> {
											ServerPlayer player = context.getSource().getPlayerOrException();
											long value = LongArgumentType.getLong(context, "value");
											EmcStore.add(player.getUUID(), value);
											player.sendSystemMessage(Component.literal("EMC +" + value + " = " + EmcStore.get(player.getUUID())));
											return 1;
										})))
						.then(Commands.literal("remove")
								.then(Commands.argument("value", LongArgumentType.longArg(1))
										.executes(context -> {
											ServerPlayer player = context.getSource().getPlayerOrException();
											long value = LongArgumentType.getLong(context, "value");
											EmcStore.add(player.getUUID(), -Math.min(value, EmcStore.get(player.getUUID())));
											player.sendSystemMessage(Component.literal("EMC -" + value + " = " + EmcStore.get(player.getUUID())));
											return 1;
										})))
						.then(Commands.literal("set")
								.then(Commands.argument("value", LongArgumentType.longArg(0))
										.executes(context -> {
											ServerPlayer player = context.getSource().getPlayerOrException();
											long value = LongArgumentType.getLong(context, "value");
											EmcStore.set(player.getUUID(), value);
											player.sendSystemMessage(Component.literal("EMC 设为 " + value));
											return 1;
										}))))
				.then(Commands.literal("reload")
						.executes(context -> {
							int count = EmcConfig.load();
							context.getSource().sendSuccess(() -> Component.literal("已重载 " + count + " EMC overrides"), false);
							return count;
						}))
				.then(Commands.literal("accessories")
						.executes(context -> {
							ServerPlayer player = context.getSource().getPlayerOrException();
							openAccessories(player);
							return 1;
						}))
				.then(Commands.literal("bag")
						.executes(context -> {
							ServerPlayer player = context.getSource().getPlayerOrException();
							moze_intel.projecte.gameObjs.AlchemicalBagItem.open(player, net.minecraft.world.item.DyeColor.WHITE);
							return 1;
						}))
				.then(Commands.literal("density")
						.then(Commands.literal("blacklist")
								.then(Commands.argument("item", StringArgumentType.word())
										.executes(context -> setFilter(context, false))))
						.then(Commands.literal("whitelist")
								.then(Commands.argument("item", StringArgumentType.word())
										.executes(context -> setFilter(context, true))))
						.then(Commands.literal("clear")
								.executes(context -> {
									ServerPlayer player = context.getSource().getPlayerOrException();
									ItemStack gem = findGem(player);
									if (gem.isEmpty()) {
										player.sendSystemMessage(Component.literal("请手持永恒密度宝石"));
										return 0;
									}
									gem.set(net.minecraft.core.component.DataComponents.CONTAINER,
											net.minecraft.world.item.component.ItemContainerContents.EMPTY);
									player.sendSystemMessage(Component.literal("密度过滤已清空"));
									return 1;
								})))
				.then(Commands.literal("knowledge")
						.then(Commands.literal("learnall")
								.executes(context -> {
									ServerPlayer player = context.getSource().getPlayerOrException();
									EmcStore.grantFullKnowledge(player.getUUID());
									player.sendSystemMessage(Component.literal("已学会全部物品"));
									return 1;
								}))
						.then(Commands.literal("forget")
								.executes(context -> {
									ServerPlayer player = context.getSource().getPlayerOrException();
									EmcStore.clearKnowledge(player.getUUID());
									player.sendSystemMessage(Component.literal("已遗忘全部物品"));
									return 1;
								}))));
	}

	private static int setFilter(CommandContext<CommandSourceStack> context, boolean whitelist) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		ServerPlayer player = context.getSource().getPlayerOrException();
		ItemStack gem = findGem(player);
		if (gem.isEmpty()) {
			player.sendSystemMessage(Component.literal("请手持永恒密度宝石"));
			return 0;
		}
		String item = StringArgumentType.getString(context, "item");
		net.minecraft.resources.Identifier key = net.minecraft.resources.Identifier.tryParse(item);
		net.minecraft.world.item.Item resolved = key == null ? null
				: net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(key);
		if (resolved == null) {
			player.sendSystemMessage(Component.literal("未知物品: " + item));
			return 0;
		}
		java.util.List<ItemStack> filters = GemOfEternalDensityItem.filterStacks(gem);
		ItemStack entry = new ItemStack(resolved);
		if (!GemOfEternalDensityItem.filterMatches(filters, entry)) {
			filters.add(entry);
		}
		GemOfEternalDensityItem.setFilterStacks(gem, filters);
		gem.set(PEDataComponents.FILTER_MODE, whitelist);
		player.sendSystemMessage(Component.literal((whitelist ? "Whitelist: " : "Blacklist: ") + item));
		return 1;
	}

	private static ItemStack findGem(ServerPlayer player) {
		for (ItemStack stack : new ItemStack[]{player.getMainHandItem(), player.getOffhandItem()}) {
			if (stack.getItem() instanceof GemOfEternalDensityItem) {
				return stack;
			}
		}
		return ItemStack.EMPTY;
	}

	private record AccessoryProvider() implements net.minecraft.world.MenuProvider, ExtendedScreenHandlerFactory<Unit> {
		@Override
		public Component getDisplayName() {
			return Component.literal("饰品");
		}

		@Override
		public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id, net.minecraft.world.entity.player.Inventory inventory, net.minecraft.world.entity.player.Player player) {
			return new AccessoryMenu(id, inventory, new AccessoryContainer(player));
		}

		@Override
		public Unit getScreenOpeningData(ServerPlayer player) {
			return Unit.INSTANCE;
		}
	}
}
