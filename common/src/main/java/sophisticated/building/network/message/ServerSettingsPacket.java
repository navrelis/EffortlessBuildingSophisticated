package sophisticated.building.network.message;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.config.ConfigEditing;
import sophisticated.building.config.ServerConfigEditor;
import sophisticated.building.utilities.ServerSettingsState;

import java.util.ArrayList;
import java.util.List;

/**
 * The server's editable config values (all but lists, which stay server-side) and whether this player may change them,
 * sent on join and to everyone after each change. The Server Settings screen shows exactly this; the client's own copy of
 * the server config is not used for it. The server re-checks the permission on every change.
 */
public record ServerSettingsPacket(boolean canEdit, boolean canEditPermissionLevel, List<Value> values) implements CustomPacketPayload {

	/** More values than the config has; the decoder refuses longer lists. */
	public static final int MAX_VALUES = 128;

	public record Value(String path, String value) {
		public static final StreamCodec<FriendlyByteBuf, Value> CODEC = StreamCodec.composite(
				ByteBufCodecs.stringUtf8(ConfigEditing.MAX_KEY_LENGTH),
				Value::path,
				ByteBufCodecs.stringUtf8(ConfigEditing.MAX_LIST_ENTRY_LENGTH),
				Value::value,
				Value::new);
	}

	public static final StreamCodec<FriendlyByteBuf, ServerSettingsPacket> CODEC = StreamCodec.composite(
			ByteBufCodecs.BOOL,
			ServerSettingsPacket::canEdit,
			ByteBufCodecs.BOOL,
			ServerSettingsPacket::canEditPermissionLevel,
			Value.CODEC.apply(ByteBufCodecs.list(MAX_VALUES)),
			ServerSettingsPacket::values,
			ServerSettingsPacket::new);

	public static final Type<ServerSettingsPacket> ID = new Type<>(SophisticatedBuilding.asResource("server_settings"));

	/** What the server tells this player now. Nothing but the permission flags for a player who may not edit. */
	public static ServerSettingsPacket forPlayer(boolean canEdit, boolean canEditPermissionLevel) {
		List<Value> values = new ArrayList<>();
		if (canEdit) {
			for (ServerConfigEditor.Entry entry : ServerConfigEditor.entries()) {
				if (!ConfigEditing.isList(entry.value())) {
					values.add(new Value(entry.path(), ConfigEditing.format(entry.value().get())));
				}
			}
		}
		return new ServerSettingsPacket(canEdit, canEditPermissionLevel, values);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}

	public static class Handler {
		public static void handle(final ServerSettingsPacket packet, final Player player) {
			ServerSettingsState.apply(packet.canEdit(), packet.canEditPermissionLevel(), packet.values());
		}
	}
}
