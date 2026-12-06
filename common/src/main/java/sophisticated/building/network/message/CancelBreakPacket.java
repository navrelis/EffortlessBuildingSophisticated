package sophisticated.building.network.message;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import sophisticated.building.SophisticatedBuilding;

/** The break key was pressed while the player's break job runs: stop it (costs one request, like a break request). */
public record CancelBreakPacket() implements CustomPacketPayload {

	public static final ResourceLocation ID = SophisticatedBuilding.asResource("cancel_break");

	public CancelBreakPacket(FriendlyByteBuf buf) {
		this();
	}

	@Override
	public void write(FriendlyByteBuf buf) {}

	@Override
	public ResourceLocation id() {
		return ID;
	}

	public static class Handler {
		public static void handle(final CancelBreakPacket packet, final Player sender) {
			if (sender instanceof ServerPlayer player && SophisticatedBuilding.SERVER_BLOCK_PLACER.acquireRequest(player)) {
				SophisticatedBuilding.SERVER_BLOCK_PLACER.progressiveBreak().cancel(player);
			}
		}
	}
}
