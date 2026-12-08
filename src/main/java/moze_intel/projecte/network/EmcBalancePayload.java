package moze_intel.projecte.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** S2C exact 64-bit EMC balance for the transmutation screen. */
public record EmcBalancePayload(long emc) implements CustomPacketPayload {

	public static final Type<EmcBalancePayload> TYPE = CustomPacketPayload.createType("emc_balance");
	public static final StreamCodec<RegistryFriendlyByteBuf, EmcBalancePayload> CODEC = StreamCodec.of(
			(buf, payload) -> buf.writeLong(payload.emc),
			buf -> new EmcBalancePayload(buf.readLong()));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
