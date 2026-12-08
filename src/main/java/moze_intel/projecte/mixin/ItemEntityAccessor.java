package moze_intel.projecte.mixin;

import java.util.UUID;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 1.21.11 removed ItemEntity#getTarget(); read the private target UUID for bag pickup ownership. */
@Mixin(ItemEntity.class)
public interface ItemEntityAccessor {

	@Accessor("field_41893")
	UUID projecte$getTarget();
}
