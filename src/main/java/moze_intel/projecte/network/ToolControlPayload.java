package moze_intel.projecte.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** C2S request: 0 cycles the held tool's mode, 1 cycles its charge. */
public record ToolControlPayload(int action) implements CustomPacketPayload {

	public static final int ACTION_MODE = 0;
	public static final int ACTION_CHARGE = 1;

	public static final Type<ToolControlPayload> TYPE = CustomPacketPayload.createType("tool_control");
	public static final StreamCodec<RegistryFriendlyByteBuf, ToolControlPayload> CODEC = StreamCodec.of(
			(buf, payload) -> buf.writeVarInt(payload.action()),
			buf -> new ToolControlPayload(buf.readVarInt()));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
