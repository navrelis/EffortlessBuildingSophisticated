package sophisticated.building.network.message;

import io.netty.handler.codec.DecoderException;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import sophisticated.building.network.ModPayload;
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
public record ServerSettingsPacket(boolean canEdit, boolean canEditPermissionLevel, List<Value> values) implements ModPayload {

	/** More values than the config has; the decoder refuses longer lists. */
	public static final int MAX_VALUES = 128;

	public record Value(String path, String value) {
		public Value(FriendlyByteBuf buf) {
			this(buf.readUtf(ConfigEditing.MAX_KEY_LENGTH), buf.readUtf(ConfigEditing.MAX_LIST_ENTRY_LENGTH));
		}

		public void write(FriendlyByteBuf buf) {
			buf.writeUtf(path, ConfigEditing.MAX_KEY_LENGTH);
			buf.writeUtf(value, ConfigEditing.MAX_LIST_ENTRY_LENGTH);
		}
	}


	public static final ResourceLocation ID = SophisticatedBuilding.asResource("server_settings");

	public ServerSettingsPacket(FriendlyByteBuf buf) {
		this(buf.readBoolean(), buf.readBoolean(), readValues(buf));
	}

	private static List<Value> readValues(FriendlyByteBuf buf) {
		int size = buf.readVarInt();
		if (size > MAX_VALUES) throw new DecoderException("Too many values: " + size);
		List<Value> values = new ArrayList<>(size);
		for (int i = 0; i < size; i++) values.add(new Value(buf));
		return values;
	}

	@Override
	public void write(FriendlyByteBuf buf) {
		buf.writeBoolean(canEdit);
		buf.writeBoolean(canEditPermissionLevel);
		buf.writeVarInt(values.size());
		for (Value value : values) value.write(buf);
	}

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
