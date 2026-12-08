package moze_intel.projecte.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * C2S search query for the transmutation table.
 */
public record SearchPayload(int containerId, String query) implements CustomPacketPayload {

	public static final Type<SearchPayload> TYPE = CustomPacketPayload.createType("search");
	public static final StreamCodec<RegistryFriendlyByteBuf, SearchPayload> CODEC = StreamCodec.of(
			(buf, payload) -> {
				buf.writeVarInt(payload.containerId);
				buf.writeUtf(payload.query, 64);
			},
			buf -> new SearchPayload(buf.readVarInt(), buf.readUtf(64))
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
