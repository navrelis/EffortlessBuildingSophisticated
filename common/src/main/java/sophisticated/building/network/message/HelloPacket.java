package sophisticated.building.network.message;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.systems.BuildRequests;

import javax.annotation.Nullable;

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

	/** Not translated: an old client, or one without the mod, has no translation for it. Version null: not known here. */
	public static Component outdatedMessage(@Nullable String serverVersion) {
		return Component.literal("This server uses " + (serverVersion == null ? "another version of Effortless Building Expanded"
				: "Effortless Building Expanded " + serverVersion) + ": install or update it to use its build modes.");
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
