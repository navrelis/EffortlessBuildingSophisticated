package sophisticated.building.neoforge;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/** Client-only access to the current client player; only loaded when a client-bound payload is handled. */
final class NeoForgeClientPlayer {

	private NeoForgeClientPlayer() {
	}

	static Player get() {
		return Minecraft.getInstance().player;
	}
}
