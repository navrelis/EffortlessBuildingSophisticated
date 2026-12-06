package sophisticated.building.network.message;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.SophisticatedBuildingClient;
import sophisticated.building.client.ClientBreakCountdown;

/**
 * The server's answer to a {@link BuildRequestPacket}: accepted with the number of blocks it took, refused, or refused
 * because the server computed other positions than the client's preview (then the client resends its modifiers).
 */
public record BuildResultPacket(Status status, boolean breaking, int count) implements CustomPacketPayload {

	public enum Status {ACCEPTED, REJECTED, MISMATCH}

	public static final StreamCodec<FriendlyByteBuf, BuildResultPacket> CODEC = CustomPacketPayload.codec(
			BuildResultPacket::write,
			BuildResultPacket::new);
	public static final Type<BuildResultPacket> ID = new Type<>(SophisticatedBuilding.asResource("build_result"));

	public BuildResultPacket(FriendlyByteBuf buf) {
		this(buf.readEnum(Status.class), buf.readBoolean(), buf.readVarInt());
	}

	public void write(FriendlyByteBuf buf) {
		buf.writeEnum(status);
		buf.writeBoolean(breaking);
		buf.writeVarInt(count);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}

	public static class Handler {
		public static void handle(final BuildResultPacket packet, final Player player) {
			if (packet.status() == Status.ACCEPTED) return;
			//Nothing was queued: the outline waiting for the server's countdown goes now
			ClientBreakCountdown.dropPending(!packet.breaking());
			SophisticatedBuildingClient.BLOCK_PREVIEWS.cancelLast(packet.breaking());
			if (packet.status() == Status.MISMATCH) {
				SophisticatedBuilding.logger.info("Build request refused: the server computed other positions than the preview");
				SophisticatedBuilding.logTranslate(player, "", "effortlessbuildingexpanded.message.build_preview_outdated", "", true);
				SophisticatedBuildingClient.BUILD_MODIFIERS.save();
			}
		}
	}
}
