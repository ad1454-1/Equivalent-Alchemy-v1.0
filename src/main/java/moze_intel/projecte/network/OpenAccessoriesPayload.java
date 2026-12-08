package moze_intel.projecte.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** C2S request to open the nine accessory slots. */
public record OpenAccessoriesPayload(boolean unused) implements CustomPacketPayload {

	public static final Type<OpenAccessoriesPayload> TYPE = CustomPacketPayload.createType("open_accessories");
	public static final StreamCodec<RegistryFriendlyByteBuf, OpenAccessoriesPayload> CODEC = StreamCodec.of(
			(buf, payload) -> buf.writeBoolean(true),
			buf -> new OpenAccessoriesPayload(buf.readBoolean()));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
