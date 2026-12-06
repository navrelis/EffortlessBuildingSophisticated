package sophisticated.building.network.message;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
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
		static Value read(FriendlyByteBuf buf) {
			return new Value(buf.readUtf(ConfigEditing.MAX_KEY_LENGTH), buf.readUtf(ConfigEditing.MAX_LIST_ENTRY_LENGTH));
		}

		void write(FriendlyByteBuf buf) {
			buf.writeUtf(path, ConfigEditing.MAX_KEY_LENGTH);
			buf.writeUtf(value, ConfigEditing.MAX_LIST_ENTRY_LENGTH);
		}
	}

	public ServerSettingsPacket(FriendlyByteBuf buf) {
		this(buf.readBoolean(), buf.readBoolean(), readValues(buf));
	}

	private static List<Value> readValues(FriendlyByteBuf buf) {
		int count = buf.readVarInt();
		if (count > MAX_VALUES) {
			throw new io.netty.handler.codec.DecoderException("Too many config values: " + count);
		}
		List<Value> list = new ArrayList<>(count);
		for (int i = 0; i < count; i++) {
			list.add(Value.read(buf));
		}
		return list;
	}

	@Override
	public void write(FriendlyByteBuf buf) {
		buf.writeBoolean(canEdit);
		buf.writeBoolean(canEditPermissionLevel);
		buf.writeCollection(values, (b, v) -> v.write(b));
	}

	public static final ResourceLocation ID = SophisticatedBuilding.asResource("server_settings");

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
	public ResourceLocation id() {
		return ID;
	}

	public static class Handler {
		public static void handle(final ServerSettingsPacket packet, final Player player) {
			ServerSettingsState.apply(packet.canEdit(), packet.canEditPermissionLevel(), packet.values());
		}
	}
}
