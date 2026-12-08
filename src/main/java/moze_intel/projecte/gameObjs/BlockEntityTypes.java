package moze_intel.projecte.gameObjs;

import java.lang.reflect.Constructor;
import java.lang.reflect.Proxy;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 1.21.11 still keeps the BlockEntityType constructor private (mods are expected to use an access widener). To stay buildable without Loom/access wideners this
 * helper creates the type through reflection with a dynamic proxy for the (package private) BlockEntitySupplier interface.
 */
public final class BlockEntityTypes {

	@FunctionalInterface
	public interface Factory<T extends BlockEntity> {

		T create(BlockPos pos, BlockState state);
	}

	private BlockEntityTypes() {
	}

	@SuppressWarnings("unchecked")
	public static <T extends BlockEntity> BlockEntityType<T> register(String path, Factory<T> factory, Block... blocks) {
		try {
			//The nested supplier interface is package private and its name is intermediary at runtime, so take it from the constructor signature.
			Constructor<?> constructor = BlockEntityType.class.getDeclaredConstructors()[0];
			Class<?> supplierType = constructor.getParameterTypes()[0];
			Object supplier = Proxy.newProxyInstance(supplierType.getClassLoader(), new Class<?>[]{supplierType},
					(proxy, method, args) -> factory.create((BlockPos) args[0], (BlockState) args[1]));
			constructor.setAccessible(true);
			BlockEntityType<?> type = (BlockEntityType<?>) constructor.newInstance(supplier, Set.of(blocks));
			return (BlockEntityType<T>) Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
					Identifier.fromNamespaceAndPath("projecte", path), type);
		} catch (ReflectiveOperationException e) {
			throw new RuntimeException("Failed to register the block entity type " + path, e);
		}
	}
}
