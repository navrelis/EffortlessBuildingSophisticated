package sophisticated.building.network.message;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.systems.BuildRequests;

/**
 * The client's build protocol, sent on every join: the server takes build requests only from players whose client
 * speaks its protocol. Forge and NeoForge also refuse a mismatching client at login with the same number.
 */
public record HelloPacket(int protocol) implements CustomPacketPayload {

	/** Raised whenever the build packets change; 2: {@link BuildRequestPacket}. */
	public static final int PROTOCOL = 2;

	public static final StreamCodec<FriendlyByteBuf, HelloPacket> CODEC = CustomPacketPayload.codec(
			HelloPacket::write,
			HelloPacket::new);
	public static final Type<HelloPacket> ID = new Type<>(SophisticatedBuilding.asResource("hello"));

	public HelloPacket(FriendlyByteBuf buf) {
		this(buf.readVarInt());
	}

	public void write(FriendlyByteBuf buf) {
		buf.writeVarInt(protocol);
	}

	/** Not translated: an old client has no translation for it. */
	public static Component outdatedMessage() {
		return Component.literal("This server runs another version of Effortless Building Expanded: update the mod to the server's version to build here.");
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}

	public static class Handler {
		public static void handle(final HelloPacket packet, final Player sender) {
			if (sender instanceof ServerPlayer player) {
				BuildRequests.hello(player, packet.protocol());
			}
		}
	}
}
