package moze_intel.projecte.network;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * S2C payload carrying the full EMC map (item id to value) computed on the server.
 */
public record EmcSyncPayload(Map<String, Long> values) implements CustomPacketPayload {

	public static final Type<EmcSyncPayload> TYPE = CustomPacketPayload.createType("emc_sync");
	public static final StreamCodec<RegistryFriendlyByteBuf, EmcSyncPayload> CODEC = StreamCodec.of(
			(buf, payload) -> {
				buf.writeVarInt(payload.values.size());
				for (Map.Entry<String, Long> entry : payload.values.entrySet()) {
					buf.writeUtf(entry.getKey());
					buf.writeVarLong(entry.getValue());
				}
			},
			buf -> {
				int size = buf.readVarInt();
				Map<String, Long> values = new HashMap<>(size);
				for (int i = 0; i < size; i++) {
					values.put(buf.readUtf(), buf.readVarLong());
				}
				return new EmcSyncPayload(values);
			}
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
