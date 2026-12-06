package sophisticated.building.network.message;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import sophisticated.building.network.ModPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import sophisticated.building.SophisticatedBuilding;

/** The break key was pressed while the player's break job runs: stop it (costs one request, like a break request). */
public final class CancelBreakPacket implements ModPayload {

	public CancelBreakPacket() {
	}

	@Override
	public boolean equals(Object other) {
		if (this == other) return true;
		if (!(other instanceof CancelBreakPacket)) return false;
		CancelBreakPacket o = (CancelBreakPacket) other;
		return true;
	}

	@Override
	public int hashCode() {
		return 0;
	}

	@Override
	public String toString() {
		return "CancelBreakPacket[]";
	}


	public static final ResourceLocation ID = SophisticatedBuilding.asResource("cancel_break");

	public CancelBreakPacket(FriendlyByteBuf buf) {
		this();
	}

	public void write(FriendlyByteBuf buf) {}

	@Override
	public ResourceLocation id() {
		return ID;
	}

	public static class Handler {
		public static void handle(final CancelBreakPacket packet, final Player sender) {
			if (sender instanceof ServerPlayer && SophisticatedBuilding.SERVER_BLOCK_PLACER.acquireRequest((ServerPlayer) sender)) {
				ServerPlayer player = (ServerPlayer) sender;
				SophisticatedBuilding.SERVER_BLOCK_PLACER.progressiveBreak().cancel(player);
			}
		}
	}
}
