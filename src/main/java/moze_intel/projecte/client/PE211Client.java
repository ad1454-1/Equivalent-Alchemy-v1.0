package moze_intel.projecte.client;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import moze_intel.projecte.EmcValues;
import moze_intel.projecte.PE211;
import moze_intel.projecte.network.EmcSyncPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;
import moze_intel.projecte.gameObjs.AccessoryMenu;
import moze_intel.projecte.gameObjs.AlchemicalBagMenu;
import moze_intel.projecte.gameObjs.AlchemicalChestMenu;
import moze_intel.projecte.gameObjs.CondenserMK2Menu;
import moze_intel.projecte.gameObjs.CondenserMenu;
import moze_intel.projecte.gameObjs.DarkMatterFurnaceMenu;
import moze_intel.projecte.gameObjs.EnergyCollectorMenu;
import moze_intel.projecte.gameObjs.RelayMenu;
import moze_intel.projecte.gameObjs.TransmutationMenu;
import moze_intel.projecte.gameObjs.EternalDensityMenu;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import moze_intel.projecte.EmcValues;
import net.minecraft.client.renderer.entity.TntRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public class PE211Client implements ClientModInitializer {
	static {
		net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
			int max = moze_intel.projecte.gameObjs.ToolControl.numCharges(stack);
			if (max > 0) {
				int charge = moze_intel.projecte.gameObjs.ToolHelper.getCharge(stack);
				lines.add(net.minecraft.network.chat.Component.translatable("tooltip.projecte.charge", charge, max)
						.withStyle(net.minecraft.ChatFormatting.YELLOW));
				lines.add(net.minecraft.network.chat.Component.translatable("tooltip.projecte.charge.hint")
						.withStyle(net.minecraft.ChatFormatting.GRAY));
				if (stack.getItem() instanceof moze_intel.projecte.gameObjs.HammerItem
						|| stack.getItem() instanceof moze_intel.projecte.gameObjs.MorningStarItem) {
					int side = 2 * charge + 1;
					lines.add(net.minecraft.network.chat.Component.translatable("tooltip.projecte.charge.area", side)
							.withStyle(net.minecraft.ChatFormatting.GRAY));
				}
			}
			if (moze_intel.projecte.gameObjs.ToolControl.modeCap(stack) > 1) {
				int mode = stack.getOrDefault(moze_intel.projecte.gameObjs.PEDataComponents.MODE, 0);
				lines.add(net.minecraft.network.chat.Component.translatable("mode.projecte.current",
						moze_intel.projecte.gameObjs.ToolControl.modeDisplayName(stack, mode))
						.withStyle(net.minecraft.ChatFormatting.AQUA));
			}
		});
	}

	private static String lastScreen = "";
	private static boolean airAttackWasDown;

	/** 1.21.11/Fabric has no attack-air callback; detect the empty-air left click on the client edge. */
	private static void airAttackTick(net.minecraft.client.Minecraft client) {
		if (client.player == null || client.screen != null) {
			airAttackWasDown = false;
			return;
		}
		boolean down = client.options.keyAttack.isDown();
		boolean edge = down && !airAttackWasDown;
		airAttackWasDown = down;
		if (!edge || !(client.player.getMainHandItem().getItem() instanceof moze_intel.projecte.gameObjs.ArchangelSmiteItem)) {
			return;
		}
		if (client.hitResult == null || client.hitResult.getType() == net.minecraft.world.phys.HitResult.Type.MISS) {
			ClientPlayNetworking.send(new moze_intel.projecte.network.AirAttackPayload());
		}
	}

	@Override
	public void onInitializeClient() {
		ClientTickEvents.END_CLIENT_TICK.register(client -> GuiLayout.updateForWidth(client.getWindow().getGuiScaledWidth()));

		ClientPlayNetworking.registerGlobalReceiver(EmcSyncPayload.TYPE,
				(payload, context) -> context.client().execute(() -> EmcValues.applySynced(payload.values())));
		ClientPlayNetworking.registerGlobalReceiver(moze_intel.projecte.network.EmcBalancePayload.TYPE,
				(payload, context) -> context.client().execute(() -> ClientEmc.set(payload.emc())));
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK
				.register(PE211Client::gemBootsMovement);
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK
				.register(PE211Client::airAttackTick);
		KeyMapping modeKey = projecteKey("key.projecte.mode", GLFW.GLFW_KEY_G);
		KeyMapping chargeKey = projecteKey("key.projecte.charge", GLFW.GLFW_KEY_V);
		KeyMapping extraKey = projecteKey("key.projecte.extra_function", GLFW.GLFW_KEY_C);
		KeyMapping projectileKey = projecteKey("key.projecte.fire_projectile", GLFW.GLFW_KEY_R);
		KeyMapping toggleKey = projecteKey("key.projecte.boots_toggle", GLFW.GLFW_KEY_X);
		KeyMapping tabletKey = projecteKey("key.projecte.transmutation_tablet", GLFW.GLFW_KEY_K);
		KeyMapping accessoriesKey = projecteKey("key.projecte.accessories", GLFW.GLFW_KEY_I);
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player == null) {
				return;
			}
			while (modeKey.consumeClick()) {
				sendKeyAction(moze_intel.projecte.network.KeyActionPayload.MODE);
			}
			while (chargeKey.consumeClick()) {
				sendKeyAction(moze_intel.projecte.network.KeyActionPayload.CHARGE);
			}
			while (extraKey.consumeClick()) {
				sendKeyAction(moze_intel.projecte.network.KeyActionPayload.EXTRA_FUNCTION);
			}
			while (projectileKey.consumeClick()) {
				sendKeyAction(moze_intel.projecte.network.KeyActionPayload.FIRE_PROJECTILE);
			}
			while (toggleKey.consumeClick()) {
				sendKeyAction(net.minecraft.client.Minecraft.getInstance().options.keyShift.isDown()
						? moze_intel.projecte.network.KeyActionPayload.HELMET_TOGGLE
						: moze_intel.projecte.network.KeyActionPayload.BOOTS_TOGGLE);
			}
			while (tabletKey.consumeClick()) {
				sendKeyAction(moze_intel.projecte.network.KeyActionPayload.TRANSMUTATION_TABLET);
			}
			while (accessoriesKey.consumeClick()) {
				ClientPlayNetworking.send(new moze_intel.projecte.network.OpenAccessoriesPayload(true));
			}
		});
		registerScreens();
		ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
			if (stack.getItem() instanceof moze_intel.projecte.gameObjs.DarkMatterPickaxeItem
					|| stack.getItem() instanceof moze_intel.projecte.gameObjs.RedMatterPickaxeItem
					|| stack.getItem() instanceof moze_intel.projecte.gameObjs.AreaToolItem
					|| stack.getItem() instanceof moze_intel.projecte.gameObjs.KatarItem
					|| stack.getItem() instanceof moze_intel.projecte.gameObjs.MorningStarItem
					|| stack.getItem() instanceof moze_intel.projecte.gameObjs.AreaShearsItem) {
				lines.removeIf(line -> line.getString().equals(
						net.minecraft.network.chat.Component.translatable("item.unbreakable").getString()));
			}
			if (moze_intel.projecte.config.ProjectEConfig.Common.tooltips) {
				if (moze_intel.projecte.config.ProjectEConfig.Client.emcTooltip) {
					long emc = EmcValues.value(stack.getItem());
					if (emc > 0) {
						lines.add(Component.literal("EMC: " + moze_intel.projecte.util.EmcFormat.format(emc)).withStyle(ChatFormatting.DARK_PURPLE));
					}
				}
				//Original ToolTipEvent: any item with a stored EMC buffer shows it (rings/stones/talismans/amulets...)
				long storedEmc = stack.getOrDefault(moze_intel.projecte.gameObjs.PEDataComponents.STORED_EMC, 0L);
				if (storedEmc > 0) {
					lines.add(Component.translatable("emc.projecte.stored",
							moze_intel.projecte.util.EmcFormat.format(storedEmc)).withStyle(ChatFormatting.YELLOW));
				}
				moze_intel.projecte.util.ItemDescriptions.appendHoverText(stack, lines);
			}
		});
		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(PE211.ALCHEMICAL_CHEST_BE,
				context -> new ProjectEChestRenderer<moze_intel.projecte.gameObjs.AlchemicalChestBlockEntity>(context,
						net.minecraft.resources.Identifier.fromNamespaceAndPath("projecte", "textures/block/alchemical_chest.png")));
		// Condensers now use a real block model (projecte:block/condenser_mk*_chest) so the block renders even if the
		// block-entity renderer is skipped; the chest renderer stays for the alchemical chest only.
		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(PE211.DARK_MATTER_PEDESTAL_BE, PedestalRenderer::new);
		EntityRendererRegistry.register(PE211.NOVA_PRIMED, context -> (net.minecraft.client.renderer.entity.EntityRenderer<moze_intel.projecte.gameObjs.NovaPrimedEntity, ?>) (Object) new TntRenderer(context));
		EntityRendererRegistry.register(PE211.WATER_PROJECTILE, context -> new SpriteEntityRenderer<>(context, net.minecraft.resources.Identifier.fromNamespaceAndPath("projecte", "textures/entity/water_orb.png")));
		EntityRendererRegistry.register(PE211.LAVA_PROJECTILE, context -> new SpriteEntityRenderer<>(context, net.minecraft.resources.Identifier.fromNamespaceAndPath("projecte", "textures/entity/lava_orb.png")));
		EntityRendererRegistry.register(PE211.FIRE_PROJECTILE, context -> new SpriteEntityRenderer<>(context, net.minecraft.resources.Identifier.fromNamespaceAndPath("projecte", "textures/entity/fireball.png")));
		EntityRendererRegistry.register(PE211.LENS_PROJECTILE, context -> new SpriteEntityRenderer<>(context, net.minecraft.resources.Identifier.fromNamespaceAndPath("projecte", "textures/entity/lens_explosive.png")));
		EntityRendererRegistry.register(PE211.SWRG_PROJECTILE, context -> new SpriteEntityRenderer<>(context, net.minecraft.resources.Identifier.fromNamespaceAndPath("projecte", "textures/entity/lightning.png")));
		EntityRendererRegistry.register(PE211.MOB_RANDOMIZER, context -> new SpriteEntityRenderer<>(context, net.minecraft.resources.Identifier.fromNamespaceAndPath("projecte", "textures/entity/randomizer.png")));
		EntityRendererRegistry.register(PE211.HOMING_ARROW, context -> (net.minecraft.client.renderer.entity.EntityRenderer<moze_intel.projecte.gameObjs.HomingArrow, ?>) (Object)
				new net.minecraft.client.renderer.entity.ArrowRenderer<moze_intel.projecte.gameObjs.HomingArrow,
						net.minecraft.client.renderer.entity.state.ArrowRenderState>(context) {
					@Override
					public net.minecraft.client.renderer.entity.state.ArrowRenderState createRenderState() {
						return new net.minecraft.client.renderer.entity.state.ArrowRenderState();
					}

					@Override
					protected net.minecraft.resources.Identifier getTextureLocation(
							net.minecraft.client.renderer.entity.state.ArrowRenderState state) {
						return net.minecraft.resources.Identifier.withDefaultNamespace("textures/entity/projectiles/arrow.png");
					}
				});
		if ("creative".equals(System.getProperty("projecte211.uitest"))) {
			final boolean[] selected = {false};
			ClientTickEvents.END_CLIENT_TICK.register(client -> {
				if (client.player != null && client.screen == null && client.player.tickCount == 20) {
					client.setScreen(new CreativeModeInventoryScreen(client.player, client.player.connection.enabledFeatures(), false));
				}
				if (!selected[0] && client.screen instanceof CreativeModeInventoryScreen screen) {
					CreativeModeTab tab = BuiltInRegistries.CREATIVE_MODE_TAB.getValue(PE211.PROJECTE_TAB);
					try {
						for (java.lang.reflect.Field field : screen.getClass().getDeclaredFields()) {
							if (java.lang.reflect.Modifier.isStatic(field.getModifiers()) && field.getType() == CreativeModeTab.class) {
								field.setAccessible(true);
								field.set(null, tab);
							}
						}
						screen.resize(client.getWindow().getGuiScaledWidth(), client.getWindow().getGuiScaledHeight());
						selected[0] = true;
						PE211.LOGGER.info("[SELFTEST-CLIENT] selected creative tab {}", tab);

					} catch (Throwable throwable) {
						PE211.LOGGER.warn("Could not select creative tab", throwable);
					}
				}
			});
		}
		if ("screens".equals(System.getProperty("projecte211.uitest"))) {
			final int[] index = {0};
			final int[] delay = {0};
			final int[] grab = {-1};
			ClientTickEvents.END_CLIENT_TICK.register(client -> {
				if (client.player == null) {
					return;
				}
				if (grab[0] >= 0) {
					if (grab[0]-- == 0) {
						net.minecraft.client.Screenshot.grab(client.gameDirectory, "pe_ui_" + (index[0] - 1),
								client.getMainRenderTarget(), 1,
								message -> PE211.LOGGER.info("[SELFTEST-CLIENT] {}", message.getString()));
					}
					return;
				}
				if (delay[0]++ < 40) {
					return;
				}
				delay[0] = 0;
				if (index[0] >= 11) {
					client.setScreen(null);
					return;
				}
				Inventory inventory = client.player.getInventory();
				AbstractContainerMenu menu = switch (index[0]) {
					case 0 -> new TransmutationMenu(1, inventory, BlockPos.ZERO);
					case 1 -> new AlchemicalChestMenu(2, inventory, BlockPos.ZERO);
					case 2 -> new AlchemicalBagMenu(3, inventory, BlockPos.ZERO);
					case 3 -> {
						// place a top tier block so the MK3 layout (190/233 wide, 4 column input grid) is what gets captured
						BlockPos previewPos = client.player.blockPosition().offset(3, 0, 3);
						client.player.level().setBlockAndUpdate(previewPos, PE211.COLLECTOR_MK3.defaultBlockState());
						yield new EnergyCollectorMenu(4, inventory, previewPos);
					}
					case 4 -> {
						BlockPos previewPos = client.player.blockPosition().offset(3, 0, 4);
						client.player.level().setBlockAndUpdate(previewPos, PE211.RELAY_MK3.defaultBlockState());
						yield new RelayMenu(5, inventory, previewPos);
					}
					case 5 -> new CondenserMenu(6, inventory, BlockPos.ZERO);
					case 6 -> new CondenserMK2Menu(7, inventory, BlockPos.ZERO);
					case 7 -> new DarkMatterFurnaceMenu(8, inventory, BlockPos.ZERO);
					case 8 -> new EternalDensityMenu(9, inventory);
					case 9 -> new AccessoryMenu(10, inventory);
					default -> new moze_intel.projecte.gameObjs.MercurialEyeMenu(11, inventory);
				};
				fillPreviewSlots(menu);
				Screen preview = createScreenFor(menu, inventory, Component.literal("ProjectE 预览"));
				PE211.LOGGER.info("[SELFTEST-CLIENT] ui-screen={} menu={}", preview == null ? "NULL" : preview.getClass().getName(), menu.getClass().getSimpleName());
				if (preview != null) {
					client.setScreen(preview);
					grab[0] = 4;
				}
				index[0]++;
			});
		}
		if (Boolean.getBoolean("projecte211.selftest")) {
			ClientTickEvents.END_CLIENT_TICK.register(client -> {
				Screen screen = client.screen;
				String name = screen == null ? "null" : screen.getClass().getName();
				if (!name.equals(lastScreen)) {
					lastScreen = name;
					PE211.LOGGER.info("[SELFTEST-CLIENT] screen={}", name);
				}
			});
			PE211.LOGGER.info("[SELFTEST-CLIENT] screen logger installed");
		}
	}

	/**
	 * Vanilla's {@code MenuScreens.register} and {@code ScreenConstructor} are not public, so they are reached through reflection with a dynamic proxy. The class and
	 * method names are looked up structurally instead of by name, because at runtime Minecraft is in intermediary names (the remapper does not rewrite strings).
	 */
	private static void registerScreens() {
		try {
			Method register = null;
			Class<?> constructorType = null;
			for (Method method : MenuScreens.class.getDeclaredMethods()) {
				Class<?>[] parameters = method.getParameterTypes();
				if (parameters.length == 2 && parameters[0] == MenuType.class && parameters[1].isInterface()) {
					register = method;
					constructorType = parameters[1];
					break;
				}
			}
			if (register == null) {
				throw new IllegalStateException("Could not find MenuScreens.register");
			}
			register.setAccessible(true);
			register.invoke(null, PE211.TRANSMUTATION_MENU, screenConstructor(constructorType));
			register.invoke(null, PE211.ALCHEMICAL_CHEST_MENU, screenConstructor(constructorType));
			register.invoke(null, PE211.ALCHEMICAL_BAG_MENU, screenConstructor(constructorType));
			register.invoke(null, PE211.ENERGY_COLLECTOR_MENU, screenConstructor(constructorType));
			register.invoke(null, PE211.RELAY_MENU, screenConstructor(constructorType));
			register.invoke(null, PE211.CONDENSER_MENU, screenConstructor(constructorType));
			register.invoke(null, PE211.CONDENSER_MK2_MENU, screenConstructor(constructorType));
			register.invoke(null, PE211.DARK_MATTER_FURNACE_MENU, screenConstructor(constructorType));
			register.invoke(null, PE211.ETERNAL_DENSITY_MENU, screenConstructor(constructorType));
			register.invoke(null, PE211.ACCESSORY_MENU, screenConstructor(constructorType));
			register.invoke(null, PE211.MERCURIAL_EYE_MENU, screenConstructor(constructorType));
			PE211.LOGGER.info("Registered the ProjectE screens ({})", constructorType.getName());
		} catch (Throwable throwable) {
			PE211.LOGGER.error("Failed to register the ProjectE screens", throwable);
		}
	}

	public static Screen createScreenFor(AbstractContainerMenu menu, Inventory inventory, Component title) {
		return ScreenConstructorHandler.createScreen(menu, inventory, title);
	}

	/** UI preview helper: every slot holds the same stack so slot/background alignment is trivial to eyeball and count. */
	private static void fillPreviewSlots(AbstractContainerMenu menu) {
		net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND);
		for (int i = 0; i < menu.slots.size(); i++) {
			menu.slots.get(i).set(stack.copy());
		}
	}

	private static Object screenConstructor(Class<?> constructorType) {
		return Proxy.newProxyInstance(constructorType.getClassLoader(), new Class<?>[]{constructorType}, new ScreenConstructorHandler());
	}

	private static final class ScreenConstructorHandler implements InvocationHandler {

		@Override
		public Object invoke(Object proxy, Method method, Object[] args) {
			Class<?>[] parameters = method.getParameterTypes();
			if (parameters.length == 3 && parameters[0] == AbstractContainerMenu.class && args[0] instanceof AbstractContainerMenu menu) {
				return createScreen(menu, (Inventory) args[1], (Component) args[2]);
			}
			if (parameters.length == 4 && parameters[1] == MenuType.class) {
				Component title = (Component) args[0];
				MenuType<?> type = (MenuType<?>) args[1];
				Minecraft minecraft = (Minecraft) args[2];
				int windowId = (Integer) args[3];
				AbstractContainerMenu menu = type.create(windowId, minecraft.player.getInventory());
				Screen screen = createScreen(menu, minecraft.player.getInventory(), title);
				if (screen != null) {
					minecraft.setScreen(screen);
				}
				return null;
			}
			switch (method.getName()) {
				case "toString":
					return "projecte:screen_constructor";
				case "hashCode":
					return System.identityHashCode(proxy);
				case "equals":
					return proxy == args[0];
				default:
					return null;
			}
		}

		private static Screen createScreen(AbstractContainerMenu menu, Inventory inventory, Component title) {
			if (menu instanceof TransmutationMenu transmutationMenu) {
				return new TransmutationScreen(transmutationMenu, inventory, title);
			}
			if (menu instanceof AlchemicalChestMenu chestMenu) {
				return new AlchemicalChestScreen(chestMenu, inventory, title);
			}
			if (menu instanceof AlchemicalBagMenu bagMenu) {
				return new AlchemicalBagScreen(bagMenu, inventory, title);
			}
			if (menu instanceof EnergyCollectorMenu collectorMenu) {
				return new EnergyCollectorScreen(collectorMenu, inventory, title);
			}
			if (menu instanceof RelayMenu relayMenu) {
				return new RelayScreen(relayMenu, inventory, title);
			}
			if (menu instanceof CondenserMenu condenserMenu) {
				return new CondenserScreen(condenserMenu, inventory, title);
			}
			if (menu instanceof CondenserMK2Menu condenserMenu) {
				return new CondenserMK2Screen(condenserMenu, inventory, title);
			}
			if (menu instanceof DarkMatterFurnaceMenu furnaceMenu) {
				return new DarkMatterFurnaceScreen(furnaceMenu, inventory, title);
			}
			if (menu instanceof EternalDensityMenu densityMenu) {
				return new EternalDensityScreen(densityMenu, inventory, title);
			}
			if (menu instanceof AccessoryMenu accessoryMenu) {
				return new AccessoryScreen(accessoryMenu, inventory, title);
			}
			if (menu instanceof moze_intel.projecte.gameObjs.MercurialEyeMenu eyeMenu) {
				return new MercurialEyeScreen(eyeMenu, inventory, title);
			}
			return null;
		}
	}

	private static KeyMapping projecteKey(String id, int code) {
		return KeyBindingHelper.registerKeyBinding(new KeyMapping(id, InputConstants.Type.KEYSYM, code,
				net.minecraft.client.KeyMapping.Category.MISC));
	}

	private static void sendKeyAction(int action) {
		ClientPlayNetworking.send(new moze_intel.projecte.network.KeyActionPayload(action));
	}
	private static boolean lastJumpDown;
	private static int lastJumpTick = -100;

	private static void gemBootsMovement(net.minecraft.client.Minecraft client) {
		if (client.player == null) {
			return;
		}
		var player = client.player;
		moze_intel.projecte.gameObjs.GemArmorAbilities.walkOnFluids(player);
		if (!player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET).is(
				moze_intel.projecte.PE211.GEM_BOOTS)) {
			return;
		}
		player.resetFallDistance();
		boolean jumpDown = client.options.keyJump.isDown();
		if (jumpDown && !lastJumpDown && player.tickCount - lastJumpTick <= 8) {
			// Double-tap space with gem boots: toggle creative-style flight server-side.
			sendKeyAction(moze_intel.projecte.network.KeyActionPayload.GEM_FLIGHT_TOGGLE);
		}
		if (jumpDown && !lastJumpDown) {
			lastJumpTick = player.tickCount;
		}
		lastJumpDown = jumpDown;
		boolean flying = player.getAbilities().flying;
		if (!flying && player.input != null && player.input.keyPresses.jump()) {
			//Original GemFeet: holding jump while not in creative flight adds +0.1 vertical movement every tick
			player.addDeltaMovement(new net.minecraft.world.phys.Vec3(0.0D, 0.1D, 0.0D));
		}
		if (!player.onGround()) {
			net.minecraft.world.phys.Vec3 delta = player.getDeltaMovement();
			if (delta.y <= 0.0D) {
				delta = delta.multiply(1.0D, 0.9D, 1.0D);
				player.setDeltaMovement(delta);
			}
			if (!flying) {
				if (player.zza < 0.0F) {
					player.setDeltaMovement(delta.multiply(0.9D, 1.0D, 0.9D));
				} else if (player.zza > 0.0F && delta.lengthSqr() < 3.0D) {
					player.setDeltaMovement(delta.multiply(1.1D, 1.0D, 1.1D));
				}
			}
			if (!player.onGround()) {
				player.fallDistance = 0.0F;
			}
		}
	}
}