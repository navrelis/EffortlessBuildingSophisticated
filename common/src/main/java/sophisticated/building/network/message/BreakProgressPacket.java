package sophisticated.building.network.message;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import sophisticated.building.network.ModPayload;
import net.minecraft.world.entity.player.Player;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.client.ClientBreakProgress;

/**
 * Progress of the player's running break job ({@code ProgressiveBreak}): sent when it starts, every
 * {@code BreakPacing.PROGRESS_INTERVAL_TICKS} ticks, when it pauses or goes on, and when it ends. {@code done} counts
 * the broken blocks of {@code total}; {@code placing} marks a survival replace job. The client counts
 * {@code ticksLeft} down between packets for the HUD bar.
 */
public final class BreakProgressPacket implements ModPayload {
	private final int total;
	private final int done;
	private final int ticksLeft;
	private final int state;
	private final boolean placing;

	public BreakProgressPacket(int total, int done, int ticksLeft, int state, boolean placing) {
		this.total = total;
		this.done = done;
		this.ticksLeft = ticksLeft;
		this.state = state;
		this.placing = placing;
	}

	public int total() {
		return total;
	}

	public int done() {
		return done;
	}

	public int ticksLeft() {
		return ticksLeft;
	}

	public int state() {
		return state;
	}

	public boolean placing() {
		return placing;
	}

	@Override
	public boolean equals(Object other) {
		if (this == other) return true;
		if (!(other instanceof BreakProgressPacket)) return false;
		BreakProgressPacket o = (BreakProgressPacket) other;
		return total == o.total && done == o.done && ticksLeft == o.ticksLeft && state == o.state && placing == o.placing;
	}

	@Override
	public int hashCode() {
		return java.util.Objects.hash(total, done, ticksLeft, state, placing);
	}

	@Override
	public String toString() {
		return "BreakProgressPacket[total=" + total + ", done=" + done + ", ticksLeft=" + ticksLeft + ", state=" + state + ", placing=" + placing + "]";
	}

	public static final int RUNNING = 0;
	public static final int PAUSED = 1;
	public static final int FINISHED = 2;
	public static final int CANCELLED = 3;
	public static final int STOPPED = 4;


	public static final ResourceLocation ID = SophisticatedBuilding.asResource("break_progress");

	public BreakProgressPacket(FriendlyByteBuf buf) {
		this(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readBoolean());
	}

	@Override
	public void write(FriendlyByteBuf buf) {
		buf.writeVarInt(total);
		buf.writeVarInt(done);
		buf.writeVarInt(ticksLeft);
		buf.writeVarInt(state);
		buf.writeBoolean(placing);
	}

	@Override
	public ResourceLocation id() {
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
