package moze_intel.projecte.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** C2S key press for the ProjectE action keys. */
public record KeyActionPayload(int action) implements CustomPacketPayload {

	public static final int MODE = 0;
	public static final int CHARGE = 1;
	public static final int EXTRA_FUNCTION = 2;
	public static final int FIRE_PROJECTILE = 3;
	public static final int BOOTS_TOGGLE = 4;
	public static final int HELMET_TOGGLE = 5;
	public static final int TRANSMUTATION_TABLET = 6;
	public static final int CHESTPLATE_TOGGLE = 7;
	public static final int GEM_FLIGHT_TOGGLE = 8;

	public static final Type<KeyActionPayload> TYPE = CustomPacketPayload.createType("key_action");
	public static final StreamCodec<RegistryFriendlyByteBuf, KeyActionPayload> CODEC = StreamCodec.of(
			(buf, payload) -> buf.writeVarInt(payload.action()),
			buf -> new KeyActionPayload(buf.readVarInt()));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
