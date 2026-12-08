package moze_intel.projecte.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import moze_intel.projecte.PE211;

/**
 * Typed config split into client / common / server sections, backed by {@code config/projecte/projecte.json}. Mirrors the
 * original {@code ClientConfig}/{@code CommonConfig}/{@code ServerConfig} split in a Fabric-friendly, JSON-backed form.
 *
 * <p>The server section keeps the original TOML nesting so that the keys have the same names and defaults:
 * {@code server.items.*}, {@code server.difficulty.*} and {@code server.cooldown.player.*}.</p>
 */
public final class ProjectEConfig {

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private ProjectEConfig() {
	}

	/** Client-only settings (rendering). */
	public static final class Client {
		public static boolean emcTooltip = true;
		public static boolean pedestalItemSpin = true;

		private Client() {
		}
	}

	/** Shared settings, loaded on both sides. */
	public static final class Common {
		public static boolean tooltips = true;

		private Common() {
		}
	}

	/** Server-side settings. */
	public static final class Server {
		public static boolean infiniteEmc = false;
		public static boolean knowledgeOnDeath = true;

		private Server() {
		}

		/** Original {@code server.items}: radius mining switches. */
		public static final class Items {
			/** Original {@code pickaxeAoeVeinMining} (default false): right-click air mines every ore around the player. */
			public static boolean pickaxeAoeVeinMining = false;
			/** Original {@code disableAllRadiusMining} (default false): disables every AOE / vein / mass-clear action. */
			public static boolean disableAllRadiusMining = false;
			/** Original {@code enableTimeWatch}: when false the watch refuses mode changes and all effects. */
			public static boolean enableTimeWatch = true;
			/** Original {@code opEvertide}: allow Evertide to place water in ultra-warm (Nether) dimensions. */
			public static boolean opEvertide = true;

			private Items() {
			}
		}

		/** Original {@code server.effects}: interdiction mode and the pedestal time-watch tuning. */
		public static final class Effects {
			/** Original {@code interdictionMode} (default true): only hostile mobs and unlanded projectiles are repelled. */
			public static boolean interdictionMode = true;
			/** Original {@code timePedBonus} (default 18): extra random/block-entity ticks from a pedestal time watch. */
			public static int timePedBonus = 18;
			/** Original {@code timePedMobSlowness} (default 0.10): mob movement multiplier inside a pedestal time watch. */
			public static double timePedMobSlowness = 0.10D;

			private Effects() {
			}
		}

		/** Original {@code server.difficulty}: gem armour offence switches and the katar death aura damage. */
		public static final class Difficulty {
			/** Original {@code offensiveAbilities} (default false): gates the gem chestplate nova and helmet zap. */
			public static boolean offensiveAbilities = false;
			/** Original {@code katarDeathAura} (default 1000F): damage dealt by the katar C-key AOE. */
			public static float katarDeathAura = 1_000.0F;

			private Difficulty() {
			}
		}

		/** Original {@code server.cooldown.player}: item cooldowns in ticks (-1 disables, 0 means no cooldown). */
		public static final class CooldownPlayer {
			/** Original {@code heal} (gem helmet, shares the soul stone cooldown). */
			public static int heal = 20;
			/** Original {@code feed} (gem chestplate, shares the body stone cooldown). */
			public static int feed = 20;
			/** Original {@code gemChest} (gem chestplate nova). */
			public static int gemChest = 0;

			private CooldownPlayer() {
			}
		}
	}

	public static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("projecte").resolve("projecte.json");
	}

	public static void ensureFile() {
		Path path = path();
		if (Files.exists(path)) {
			return;
		}
		try {
			Files.createDirectories(path.getParent());
			JsonObject client = new JsonObject();
			client.addProperty("emcTooltip", Client.emcTooltip);
			client.addProperty("pedestalItemSpin", Client.pedestalItemSpin);
			JsonObject common = new JsonObject();
			common.addProperty("tooltips", Common.tooltips);
			JsonObject server = new JsonObject();
			server.addProperty("infiniteEmc", Server.infiniteEmc);
			server.addProperty("knowledgeOnDeath", Server.knowledgeOnDeath);
			server.add("items", itemsObject());
			server.add("effects", effectsObject());
			server.add("difficulty", difficultyObject());
			JsonObject cooldown = new JsonObject();
			cooldown.add("player", cooldownPlayerObject());
			server.add("cooldown", cooldown);
			JsonObject root = new JsonObject();
			root.add("client", client);
			root.add("common", common);
			root.add("server", server);
			try (Writer writer = Files.newBufferedWriter(path)) {
				GSON.toJson(root, writer);
			}
		} catch (IOException exception) {
			PE211.LOGGER.warn("Could not create ProjectE config", exception);
		}
	}

	private static JsonObject itemsObject() {
		JsonObject items = new JsonObject();
		items.addProperty("pickaxeAoeVeinMining", Server.Items.pickaxeAoeVeinMining);
		items.addProperty("disableAllRadiusMining", Server.Items.disableAllRadiusMining);
		items.addProperty("enableTimeWatch", Server.Items.enableTimeWatch);
		items.addProperty("opEvertide", Server.Items.opEvertide);
		return items;
	}

	private static JsonObject effectsObject() {
		JsonObject effects = new JsonObject();
		effects.addProperty("interdictionMode", Server.Effects.interdictionMode);
		effects.addProperty("timePedBonus", Server.Effects.timePedBonus);
		effects.addProperty("timePedMobSlowness", Server.Effects.timePedMobSlowness);
		return effects;
	}

	private static JsonObject difficultyObject() {
		JsonObject difficulty = new JsonObject();
		difficulty.addProperty("offensiveAbilities", Server.Difficulty.offensiveAbilities);
		difficulty.addProperty("katarDeathAura", Server.Difficulty.katarDeathAura);
		return difficulty;
	}

	private static JsonObject cooldownPlayerObject() {
		JsonObject player = new JsonObject();
		player.addProperty("heal", Server.CooldownPlayer.heal);
		player.addProperty("feed", Server.CooldownPlayer.feed);
		player.addProperty("gemChest", Server.CooldownPlayer.gemChest);
		return player;
	}

	public static void load() {
		ensureFile();
		try (Reader reader = Files.newBufferedReader(path())) {
			JsonObject root = GSON.fromJson(reader, JsonObject.class);
			if (root == null) {
				return;
			}
			JsonObject client = root.getAsJsonObject("client");
			JsonObject common = root.getAsJsonObject("common");
			JsonObject server = root.getAsJsonObject("server");
			if (client != null) {
				if (client.has("emcTooltip")) {
					Client.emcTooltip = client.get("emcTooltip").getAsBoolean();
				}
				if (client.has("pedestalItemSpin")) {
					Client.pedestalItemSpin = client.get("pedestalItemSpin").getAsBoolean();
				}
			}
			if (common != null && common.has("tooltips")) {
				Common.tooltips = common.get("tooltips").getAsBoolean();
			}
			if (server != null) {
				if (server.has("infiniteEmc")) {
					Server.infiniteEmc = server.get("infiniteEmc").getAsBoolean();
				}
				if (server.has("knowledgeOnDeath")) {
					Server.knowledgeOnDeath = server.get("knowledgeOnDeath").getAsBoolean();
				}
				JsonObject items = server.getAsJsonObject("items");
				if (items != null) {
					if (items.has("pickaxeAoeVeinMining")) {
						Server.Items.pickaxeAoeVeinMining = items.get("pickaxeAoeVeinMining").getAsBoolean();
					}
					if (items.has("disableAllRadiusMining")) {
						Server.Items.disableAllRadiusMining = items.get("disableAllRadiusMining").getAsBoolean();
					}
					if (items.has("enableTimeWatch")) {
						Server.Items.enableTimeWatch = items.get("enableTimeWatch").getAsBoolean();
					}
					if (items.has("opEvertide")) {
						Server.Items.opEvertide = items.get("opEvertide").getAsBoolean();
					}
				}
				JsonObject effects = server.getAsJsonObject("effects");
				if (effects != null) {
					if (effects.has("interdictionMode")) {
						Server.Effects.interdictionMode = effects.get("interdictionMode").getAsBoolean();
					}
					if (effects.has("timePedBonus")) {
						Server.Effects.timePedBonus = effects.get("timePedBonus").getAsInt();
					}
					if (effects.has("timePedMobSlowness")) {
						Server.Effects.timePedMobSlowness = effects.get("timePedMobSlowness").getAsDouble();
					}
				}
				JsonObject difficulty = server.getAsJsonObject("difficulty");
				if (difficulty != null) {
					if (difficulty.has("offensiveAbilities")) {
						Server.Difficulty.offensiveAbilities = difficulty.get("offensiveAbilities").getAsBoolean();
					}
					if (difficulty.has("katarDeathAura")) {
						Server.Difficulty.katarDeathAura = difficulty.get("katarDeathAura").getAsFloat();
					}
				}
				JsonObject cooldown = server.getAsJsonObject("cooldown");
				if (cooldown != null) {
					JsonObject playerCooldown = cooldown.getAsJsonObject("player");
					if (playerCooldown != null) {
						if (playerCooldown.has("heal")) {
							Server.CooldownPlayer.heal = playerCooldown.get("heal").getAsInt();
						}
						if (playerCooldown.has("feed")) {
							Server.CooldownPlayer.feed = playerCooldown.get("feed").getAsInt();
						}
						if (playerCooldown.has("gemChest")) {
							Server.CooldownPlayer.gemChest = playerCooldown.get("gemChest").getAsInt();
						}
					}
				}
			}
		} catch (Exception exception) {
			PE211.LOGGER.warn("Could not read ProjectE config", exception);
		}
	}
}
