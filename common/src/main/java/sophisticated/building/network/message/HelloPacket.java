package sophisticated.building.network.message;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.resources.ResourceLocation;
import sophisticated.building.network.ModPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.systems.BuildRequests;

import javax.annotation.Nullable;

/**
 * The client's build protocol, sent on every join: the server takes build requests only from players whose client
 * speaks its protocol. Forge and NeoForge also refuse a mismatching client at login with the same number.
 */
public final class HelloPacket implements ModPayload {
	private final int protocol;

	public HelloPacket(int protocol) {
		this.protocol = protocol;
	}

	public int protocol() {
		return protocol;
	}

	@Override
	public boolean equals(Object other) {
		if (this == other) return true;
		if (!(other instanceof HelloPacket)) return false;
		HelloPacket o = (HelloPacket) other;
		return protocol == o.protocol;
	}

	@Override
	public int hashCode() {
		return java.util.Objects.hash(protocol);
	}

	@Override
	public String toString() {
		return "HelloPacket[protocol=" + protocol + "]";
	}


	/** Raised whenever the build packets change; 2: {@link BuildRequestPacket}. */
	public static final int PROTOCOL = 2;

	public static final ResourceLocation ID = SophisticatedBuilding.asResource("hello");

	public HelloPacket(FriendlyByteBuf buf) {
		this(buf.readVarInt());
	}

	public void write(FriendlyByteBuf buf) {
		buf.writeVarInt(protocol);
	}

	/** Not translated: an old client, or one without the mod, has no translation for it. Version null: not known here. */
	public static Component outdatedMessage(@Nullable String serverVersion) {
		return new TextComponent("This server uses " + (serverVersion == null ? "another version of Effortless Building Expanded"
				: "Effortless Building Expanded " + serverVersion) + ": install or update it to use its build modes.");
	}

	@Override
	public ResourceLocation id() {
		return ID;
	}

	public static class Handler {
		public static void handle(final HelloPacket packet, final Player sender) {
			if (sender instanceof ServerPlayer) {
				ServerPlayer player = (ServerPlayer) sender;
				BuildRequests.hello(player, packet.protocol());
			}
		}
	}
}
