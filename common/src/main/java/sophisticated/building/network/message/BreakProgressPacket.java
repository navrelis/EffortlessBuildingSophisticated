package sophisticated.building.network.message;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.client.ClientBreakProgress;

/**
 * Progress of the player's running break job ({@code ProgressiveBreak}): sent when it starts, every
 * {@code BreakPacing.PROGRESS_INTERVAL_TICKS} ticks, when it pauses or goes on, and when it ends. {@code done} counts
 * the broken blocks of {@code total}; {@code placing} marks a survival replace job. The client counts
 * {@code ticksLeft} down between packets for the HUD bar.
 */
public record BreakProgressPacket(int total, int done, int ticksLeft, int state, boolean placing) implements CustomPacketPayload {
	public static final int RUNNING = 0;
	public static final int PAUSED = 1;
	public static final int FINISHED = 2;
	public static final int CANCELLED = 3;
	public static final int STOPPED = 4;

	public static final StreamCodec<FriendlyByteBuf, BreakProgressPacket> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT,
			BreakProgressPacket::total,
			ByteBufCodecs.VAR_INT,
			BreakProgressPacket::done,
			ByteBufCodecs.VAR_INT,
			BreakProgressPacket::ticksLeft,
			ByteBufCodecs.VAR_INT,
			BreakProgressPacket::state,
			ByteBufCodecs.BOOL,
			BreakProgressPacket::placing,
			BreakProgressPacket::new);

	public static final Type<BreakProgressPacket> ID = new Type<>(SophisticatedBuilding.asResource("break_progress"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}

	public boolean running() {
		return state == RUNNING || state == PAUSED;
	}

	public static class Handler {
		public static void handle(final BreakProgressPacket packet, final Player player) {
			ClientBreakProgress.onPacket(packet);
		}
	}
}
