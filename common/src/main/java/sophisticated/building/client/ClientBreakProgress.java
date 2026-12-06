package sophisticated.building.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import sophisticated.building.network.message.BreakProgressPacket;

import java.util.HashSet;
import java.util.Set;

/**
 * The player's running break job ({@code ProgressiveBreak} on the server), from {@code BreakProgressPacket}: the HUD
 * bar's numbers, counted down locally between packets, and the outline of the blocks still to break. The job takes the
 * oldest pending break outline of {@link ClientBreakCountdown} when it starts; the outline shrinks as the blocks vanish.
 * No loader imports - callable from common client code on either loader.
 */
public class ClientBreakProgress {

	private static boolean running = false;
	private static boolean paused = false;
	private static boolean placing = false;
	private static int total = 0;
	private static int done = 0;
	private static int ticksLeft = 0;
	private static Set<BlockPos> outline = new HashSet<>();

	private ClientBreakProgress() {
	}

	public static void onPacket(BreakProgressPacket packet) {
		if (packet.running() && !running) {
			outline = ClientBreakCountdown.takePending(packet.placing());
		}
		running = packet.running();
		paused = packet.state() == BreakProgressPacket.PAUSED;
		placing = packet.placing();
		total = packet.total();
		done = packet.done();
		ticksLeft = packet.ticksLeft();
		if (!running) outline = new HashSet<>();
	}

	/** Once per client tick. */
	public static void tick() {
		if (running && !paused && ticksLeft > 0) ticksLeft--;
	}

	public static void clear() {
		running = false;
		paused = false;
		total = 0;
		done = 0;
		ticksLeft = 0;
		outline = new HashSet<>();
	}

	/** Whether a break job of this player runs (the break key then stops it). */
	public static boolean isRunning() {
		return running;
	}

	public static boolean isPaused() {
		return paused;
	}

	public static boolean isPlacing() {
		return placing;
	}

	public static int total() {
		return total;
	}

	public static int done() {
		return done;
	}

	public static int ticksLeft() {
		return ticksLeft;
	}

	/** The job's blocks that are still there (a replace job shows none: its blocks are replaced, not removed). */
	public static Set<BlockPos> remainingOutline() {
		Set<BlockPos> remaining = new HashSet<>();
		net.minecraft.client.multiplayer.ClientLevel level = Minecraft.getInstance().level;
		if (!running || placing || level == null) return remaining;
		for (BlockPos pos : outline) {
			if (!level.getBlockState(pos).isAir()) remaining.add(pos);
		}
		return remaining;
	}
}
