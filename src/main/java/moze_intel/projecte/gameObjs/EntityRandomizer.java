package moze_intel.projecte.gameObjs;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;

/** Original ProjectE mob randomizer, driven by the peaceful/hostile entity tags. */
public final class EntityRandomizer {

	public static final TagKey<EntityType<?>> PEACEFUL = TagKey.create(Registries.ENTITY_TYPE,
			Identifier.fromNamespaceAndPath("projecte", "randomizer/peaceful"));
	public static final TagKey<EntityType<?>> HOSTILE = TagKey.create(Registries.ENTITY_TYPE,
			Identifier.fromNamespaceAndPath("projecte", "randomizer/hostile"));

	private EntityRandomizer() {
	}

	public static EntityType<?> pick(EntityType<?> current, RandomSource random) {
		return pick(current, random, false);
	}

	/**
	 * @param forceHostile true when a killer rabbit is the source (it is in both tags but must count as hostile)
	 */
	public static EntityType<?> pick(EntityType<?> current, RandomSource random, boolean forceHostile) {
		boolean peaceful = !forceHostile && current.is(PEACEFUL);
		boolean hostile = forceHostile || current.is(HOSTILE);
		TagKey<EntityType<?>> tag = peaceful ? PEACEFUL : hostile ? HOSTILE : null;
		if (tag == null) {
			return null;
		}
		List<Holder<EntityType<?>>> entries = new ArrayList<>();
		for (Holder<EntityType<?>> holder : BuiltInRegistries.ENTITY_TYPE.getTagOrEmpty(tag)) {
			entries.add(holder);
		}
		if (entries.isEmpty()) {
			return null;
		}
		for (int attempt = 0; attempt < 32; attempt++) {
			EntityType<?> candidate = entries.get(random.nextInt(entries.size())).value();
			if (candidate != current) {
				return candidate;
			}
		}
		return null;
	}
}
