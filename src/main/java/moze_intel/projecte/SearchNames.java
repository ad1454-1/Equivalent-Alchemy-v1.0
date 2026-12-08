package moze_intel.projecte;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.item.Item;

/** Chinese/English display-name aliases for transmutation table search. */
public final class SearchNames {

	private static final Map<String, String> ZH = new HashMap<>();
	private static boolean loaded;

	private SearchNames() {
	}

	public static synchronized String localized(Item item) {
		load();
		String key = item.getDescriptionId();
		String zh = ZH.get(key);
		return zh == null ? item.getName().getString() : zh;
	}

	private static void load() {
		if (loaded) {
			return;
		}
		loaded = true;
		read("/assets/projecte/lang/zh_cn.json");
		read("/assets/minecraft/lang/zh_cn.json");
	}

	private static void read(String path) {
		try (InputStream stream = SearchNames.class.getResourceAsStream(path)) {
			if (stream == null) {
				return;
			}
			Type type = new TypeToken<Map<String, String>>() {
			}.getType();
			Map<String, String> map = new Gson().fromJson(new InputStreamReader(stream, StandardCharsets.UTF_8), type);
			if (map != null) {
				ZH.putAll(map);
			}
		} catch (Exception ignored) {
		}
	}
}
