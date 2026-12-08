package moze_intel.projecte.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** C2S request to enable/disable GEM helmet night vision. */
public record GemTogglePayload(boolean enabled) implements CustomPacketPayload {

	public static final Type<GemTogglePayload> TYPE = CustomPacketPayload.createType("gem_toggle");
	public static final StreamCodec<RegistryFriendlyByteBuf, GemTogglePayload> CODEC = StreamCodec.of(
			(buf, payload) -> buf.writeBoolean(payload.enabled),
			buf -> new GemTogglePayload(buf.readBoolean()));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
