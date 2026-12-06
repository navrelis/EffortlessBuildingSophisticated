package sophisticated.building.network.message;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.client.ClientBalanceState;
import sophisticated.building.client.ClientBreakCountdown;

/**
 * The player's balanced breaking state (see {@code BalancedBreaking}): whether it is on for this server. Sent on login,
 * respawn and dimension change, after a refused balanced operation and when the server's effective setting changes.
 * {@code refused} is {@link #REFUSED_BREAK} or {@link #REFUSED_PLACEMENT} when this packet answers a refused request
 * (hunger): the client then drops the pending outline of that request at once instead of waiting for its timeout.
 */
public record BalanceStatePacket(boolean active, int refused) implements CustomPacketPayload {
	public static final int REFUSED_NONE = 0;
	public static final int REFUSED_BREAK = 1;
	public static final int REFUSED_PLACEMENT = 2;

	public static final StreamCodec<FriendlyByteBuf, BalanceStatePacket> CODEC = StreamCodec.composite(
			ByteBufCodecs.BOOL,
			BalanceStatePacket::active,
			ByteBufCodecs.VAR_INT,
			BalanceStatePacket::refused,
			BalanceStatePacket::new);

	public static final Type<BalanceStatePacket> ID = new Type<>(SophisticatedBuilding.asResource("balance_state"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}

	public static class Handler {
		public static void handle(final BalanceStatePacket packet, final Player player) {
			ClientBalanceState.set(packet.active());
			if (packet.refused() != REFUSED_NONE) {
				ClientBreakCountdown.dropPending(packet.refused() == REFUSED_PLACEMENT);
			}
		}
	}
}
