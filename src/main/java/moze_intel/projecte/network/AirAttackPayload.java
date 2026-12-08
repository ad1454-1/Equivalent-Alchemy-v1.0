package moze_intel.projecte.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** C2S: the client left-clicked empty air; the server fires the Archangel volley if applicable. */
public record AirAttackPayload() implements CustomPacketPayload {

	public static final Type<AirAttackPayload> TYPE = CustomPacketPayload.createType("air_attack");
	public static final StreamCodec<RegistryFriendlyByteBuf, AirAttackPayload> CODEC = StreamCodec.of(
			(buf, payload) -> {
			},
			buf -> new AirAttackPayload());

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
