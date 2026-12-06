package sophisticated.building.network.message;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.client.ClientBalanceState;
import sophisticated.building.client.ClientBreakCountdown;
import sophisticated.building.network.ModPayload;

/**
 * The player's balanced breaking state (see {@code BalancedBreaking}): whether it is on for this server. Sent on login,
 * respawn and dimension change, after a refused balanced operation and when the server's effective setting changes.
 * {@code refused} is {@link #REFUSED_BREAK} or {@link #REFUSED_PLACEMENT} when this packet answers a refused request
 * (hunger): the client then drops the pending outline of that request at once instead of waiting for its timeout.
 */
public final class BalanceStatePacket implements ModPayload {
	private final boolean active;
	private final int refused;

	public BalanceStatePacket(boolean active, int refused) {
		this.active = active;
		this.refused = refused;
	}

	public boolean active() {
		return active;
	}

	public int refused() {
		return refused;
	}

	@Override
	public boolean equals(Object other) {
		if (this == other) return true;
		if (!(other instanceof BalanceStatePacket)) return false;
		BalanceStatePacket o = (BalanceStatePacket) other;
		return active == o.active && refused == o.refused;
	}

	@Override
	public int hashCode() {
		return java.util.Objects.hash(active, refused);
	}

	@Override
	public String toString() {
		return "BalanceStatePacket[active=" + active + ", refused=" + refused + "]";
	}

	public static final int REFUSED_NONE = 0;
	public static final int REFUSED_BREAK = 1;
	public static final int REFUSED_PLACEMENT = 2;

	public static final ResourceLocation ID = SophisticatedBuilding.asResource("balance_state");

	public BalanceStatePacket(FriendlyByteBuf buf) {
		this(buf.readBoolean(), buf.readVarInt());
	}

	@Override
	public void write(FriendlyByteBuf buf) {
		buf.writeBoolean(active);
		buf.writeVarInt(refused);
	}

	@Override
	public ResourceLocation id() {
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
