package sophisticated.building.network.message;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import sophisticated.building.network.ModPayload;
import net.minecraft.world.entity.player.Player;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.SophisticatedBuildingClient;
import sophisticated.building.client.ClientBreakCountdown;

/**
 * The server's answer to a {@link BuildRequestPacket}: accepted with the number of blocks it took, refused, or refused
 * because the server computed other positions than the client's preview (then the client resends its modifiers).
 */
public final class BuildResultPacket implements ModPayload {
	private final Status status;
	private final boolean breaking;
	private final int count;

	public BuildResultPacket(Status status, boolean breaking, int count) {
		this.status = status;
		this.breaking = breaking;
		this.count = count;
	}

	public Status status() {
		return status;
	}

	public boolean breaking() {
		return breaking;
	}

	public int count() {
		return count;
	}

	@Override
	public boolean equals(Object other) {
		if (this == other) return true;
		if (!(other instanceof BuildResultPacket)) return false;
		BuildResultPacket o = (BuildResultPacket) other;
		return java.util.Objects.equals(status, o.status) && breaking == o.breaking && count == o.count;
	}

	@Override
	public int hashCode() {
		return java.util.Objects.hash(status, breaking, count);
	}

	@Override
	public String toString() {
		return "BuildResultPacket[status=" + status + ", breaking=" + breaking + ", count=" + count + "]";
	}


	public enum Status {ACCEPTED, REJECTED, MISMATCH}

	public static final ResourceLocation ID = SophisticatedBuilding.asResource("build_result");

	public BuildResultPacket(FriendlyByteBuf buf) {
		this(buf.readEnum(Status.class), buf.readBoolean(), buf.readVarInt());
	}

	public void write(FriendlyByteBuf buf) {
		buf.writeEnum(status);
		buf.writeBoolean(breaking);
		buf.writeVarInt(count);
	}

	@Override
	public ResourceLocation id() {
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
