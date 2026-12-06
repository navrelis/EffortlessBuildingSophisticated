package sophisticated.building.network.message;

import net.minecraft.network.chat.TranslatableComponent;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import sophisticated.building.network.ModPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.config.ConfigEditing;
import sophisticated.building.config.ServerConfigEditor;

/**
 * The Server Settings screen changing one server config value ({@code /ebe config set} does the same). The key and the text
 * are capped while decoding; the server checks the permission, the key and the value like for the command, and the request
 * budget counts the packet.
 */
public final class SetServerConfigValuePacket implements ModPayload {
	private final String key;
	private final String value;

	public SetServerConfigValuePacket(String key, String value) {
		this.key = key;
		this.value = value;
	}

	public String key() {
		return key;
	}

	public String value() {
		return value;
	}

	@Override
	public boolean equals(Object other) {
		if (this == other) return true;
		if (!(other instanceof SetServerConfigValuePacket)) return false;
		SetServerConfigValuePacket o = (SetServerConfigValuePacket) other;
		return java.util.Objects.equals(key, o.key) && java.util.Objects.equals(value, o.value);
	}

	@Override
	public int hashCode() {
		return java.util.Objects.hash(key, value);
	}

	@Override
	public String toString() {
		return "SetServerConfigValuePacket[key=" + key + ", value=" + value + "]";
	}


	public static final ResourceLocation ID = SophisticatedBuilding.asResource("set_server_config_value");

	public SetServerConfigValuePacket(FriendlyByteBuf buf) {
		this(buf.readUtf(ConfigEditing.MAX_KEY_LENGTH), buf.readUtf(ConfigEditing.MAX_VALUE_LENGTH));
	}

	@Override
	public void write(FriendlyByteBuf buf) {
		buf.writeUtf(key, ConfigEditing.MAX_KEY_LENGTH);
		buf.writeUtf(value, ConfigEditing.MAX_VALUE_LENGTH);
	}

	@Override
	public ResourceLocation id() {
		return ID;
	}

	public static class Handler {
		public static void handle(final SetServerConfigValuePacket packet, final Player sender) {
			if (!(sender instanceof ServerPlayer) || !SophisticatedBuilding.SERVER_BLOCK_PLACER.acquireRequest((ServerPlayer) sender)) {
				return;
			}
			ServerPlayer player = (ServerPlayer) sender;
			ServerConfigEditor.Outcome outcome = ServerConfigEditor.set(player.server, player.createCommandSourceStack()::hasPermission, packet.key(), packet.value());
			if (!outcome.ok()) {
				player.sendMessage(new TranslatableComponent(outcome.key(), outcome.args()), net.minecraft.Util.NIL_UUID);
			}
		}
	}
}
