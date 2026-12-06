package sophisticated.building.network.message;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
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
public record SetServerConfigValuePacket(String key, String value) implements CustomPacketPayload {
	public static final StreamCodec<FriendlyByteBuf, SetServerConfigValuePacket> CODEC = StreamCodec.composite(
			ByteBufCodecs.stringUtf8(ConfigEditing.MAX_KEY_LENGTH),
			SetServerConfigValuePacket::key,
			ByteBufCodecs.stringUtf8(ConfigEditing.MAX_VALUE_LENGTH),
			SetServerConfigValuePacket::value,
			SetServerConfigValuePacket::new);

	public static final Type<SetServerConfigValuePacket> ID = new Type<>(SophisticatedBuilding.asResource("set_server_config_value"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}

	public static class Handler {
		public static void handle(final SetServerConfigValuePacket packet, final Player sender) {
			if (!(sender instanceof ServerPlayer player) || !SophisticatedBuilding.SERVER_BLOCK_PLACER.acquireRequest(player)) {
				return;
			}
			var outcome = ServerConfigEditor.set(player.level().getServer(), ServerConfigEditor.levelCheck(player.permissions()), packet.key(), packet.value());
			if (!outcome.ok()) {
				player.sendSystemMessage(Component.translatable(outcome.key(), outcome.args()));
			}
		}
	}
}
