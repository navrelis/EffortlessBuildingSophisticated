package sophisticated.building.network.message;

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
public final class ServerSettingsPacket implements ModPayload {
	private final boolean canEdit;
	private final boolean canEditPermissionLevel;
	private final List<Value> values;

	public ServerSettingsPacket(boolean canEdit, boolean canEditPermissionLevel, List<Value> values) {
		this.canEdit = canEdit;
		this.canEditPermissionLevel = canEditPermissionLevel;
		this.values = values;
	}

	public boolean canEdit() {
		return canEdit;
	}

	public boolean canEditPermissionLevel() {
		return canEditPermissionLevel;
	}

	public List<Value> values() {
		return values;
	}

	@Override
	public boolean equals(Object other) {
		if (this == other) return true;
		if (!(other instanceof ServerSettingsPacket)) return false;
		ServerSettingsPacket o = (ServerSettingsPacket) other;
		return canEdit == o.canEdit && canEditPermissionLevel == o.canEditPermissionLevel && java.util.Objects.equals(values, o.values);
	}

	@Override
	public int hashCode() {
		return java.util.Objects.hash(canEdit, canEditPermissionLevel, values);
	}

	@Override
	public String toString() {
		return "ServerSettingsPacket[canEdit=" + canEdit + ", canEditPermissionLevel=" + canEditPermissionLevel + ", values=" + values + "]";
	}


	/** More values than the config has; the decoder refuses longer lists. */
	public static final int MAX_VALUES = 128;

	public static final class Value {
		private final String path;
		private final String value;

		public Value(String path, String value) {
			this.path = path;
			this.value = value;
		}

		public String path() {
			return path;
		}

		public String value() {
			return value;
		}

		@Override
		public boolean equals(Object other) {
			if (this == other) return true;
			if (!(other instanceof Value)) return false;
			Value o = (Value) other;
			return java.util.Objects.equals(path, o.path) && java.util.Objects.equals(value, o.value);
		}

		@Override
		public int hashCode() {
			return java.util.Objects.hash(path, value);
		}

		@Override
		public String toString() {
			return "Value[path=" + path + ", value=" + value + "]";
		}

	}

	public ServerSettingsPacket(FriendlyByteBuf buf) {
		this(buf.readBoolean(), buf.readBoolean(), readValues(buf));
	}

	private static List<Value> readValues(FriendlyByteBuf buf) {
		int size = buf.readVarInt();
		if (size > MAX_VALUES) throw new io.netty.handler.codec.DecoderException("Too many values: " + size);
		List<Value> values = new ArrayList<>(size);
		for (int i = 0; i < size; i++) {
			values.add(new Value(buf.readUtf(ConfigEditing.MAX_KEY_LENGTH), buf.readUtf(ConfigEditing.MAX_LIST_ENTRY_LENGTH)));
		}
		return values;
	}

	@Override
	public void write(FriendlyByteBuf buf) {
		buf.writeBoolean(canEdit);
		buf.writeBoolean(canEditPermissionLevel);
		buf.writeVarInt(values.size());
		for (Value value : values) {
			buf.writeUtf(value.path(), ConfigEditing.MAX_KEY_LENGTH);
			buf.writeUtf(value.value(), ConfigEditing.MAX_LIST_ENTRY_LENGTH);
		}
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
