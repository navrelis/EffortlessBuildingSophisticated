package sophisticated.building.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import sophisticated.building.network.message.BackpackItemCountPacket;
import sophisticated.building.network.message.BackpackToolsPacket;
import sophisticated.building.network.message.BalanceStatePacket;
import sophisticated.building.network.message.BuildRequestPacket;
import sophisticated.building.network.message.BuildResultPacket;
import sophisticated.building.network.message.HelloPacket;
import sophisticated.building.network.message.BreakCountdownPacket;
import sophisticated.building.network.message.BreakProgressPacket;
import sophisticated.building.network.message.CancelBreakPacket;
import sophisticated.building.network.message.BuildingUpgradeStatePacket;
import sophisticated.building.network.message.CommonConfigSyncPacket;
import sophisticated.building.network.message.IsQuickReplacingPacket;
import sophisticated.building.network.message.IsUsingBuildModePacket;
import sophisticated.building.network.message.ModifierSettingsPacket;
import sophisticated.building.network.message.OmegaBagWeightPacket;
import sophisticated.building.network.message.PerformRedoPacket;
import sophisticated.building.network.message.PerformUndoPacket;
import sophisticated.building.network.message.PowerLevelPacket;
import sophisticated.building.network.message.ServerSettingsPacket;
import sophisticated.building.network.message.SetServerConfigValuePacket;
import sophisticated.building.network.message.TranslatedLogPacket;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * The mod's payloads, their readers and handlers. The loader projects register every entry with their
 * networking API and run the handler on the main thread with the context player (the sender on the
 * server, the local player on the client). A payload type in both lists is bidirectional.
 */
public final class PacketHandler {

	public static final List<Payload<?>> SERVERBOUND = Collections.unmodifiableList(Arrays.asList(
			new Payload<>(HelloPacket.ID, HelloPacket::new, HelloPacket.Handler::handle, "hello"),
			new Payload<>(IsUsingBuildModePacket.ID, IsUsingBuildModePacket::new, IsUsingBuildModePacket.Handler::handle, "is_using_build_mode"),
			new Payload<>(IsQuickReplacingPacket.ID, IsQuickReplacingPacket::new, IsQuickReplacingPacket.Handler::handle, "is_quick_replacing"),
			new Payload<>(BuildRequestPacket.ID, BuildRequestPacket::new, BuildRequestPacket.Handler::handle, "build_request"),
			new Payload<>(PerformUndoPacket.ID, PerformUndoPacket::new, PerformUndoPacket.Handler::handle, "perform_undo"),
			// Shares the undo failure key, as in 4.2.1
			new Payload<>(PerformRedoPacket.ID, PerformRedoPacket::new, PerformRedoPacket.Handler::handle, "perform_undo"),
			new Payload<>(CancelBreakPacket.ID, CancelBreakPacket::new, CancelBreakPacket.Handler::handle, "cancel_break"),
			new Payload<>(OmegaBagWeightPacket.ID, OmegaBagWeightPacket::new, OmegaBagWeightPacket.Handler::handle, null),
			new Payload<>(ModifierSettingsPacket.ID, ModifierSettingsPacket::new, ModifierSettingsPacket.ServerHandler::handleServer, "modifier_settings"),
			new Payload<>(SetServerConfigValuePacket.ID, SetServerConfigValuePacket::new, SetServerConfigValuePacket.Handler::handle, "set_server_config_value")
	));

	public static final List<Payload<?>> CLIENTBOUND = Collections.unmodifiableList(Arrays.asList(
			new Payload<>(BackpackItemCountPacket.ID, BackpackItemCountPacket::new, BackpackItemCountPacket.Handler::handle, null),
			new Payload<>(ModifierSettingsPacket.ID, ModifierSettingsPacket::new, ModifierSettingsPacket.ClientHandler::handleClient, "modifier_settings"),
			new Payload<>(PowerLevelPacket.ID, PowerLevelPacket::new, PowerLevelPacket.Handler::handle, "power_level"),
			new Payload<>(TranslatedLogPacket.ID, TranslatedLogPacket::new, TranslatedLogPacket.Handler::handle, "translated_log"),
			new Payload<>(BuildingUpgradeStatePacket.ID, BuildingUpgradeStatePacket::new, BuildingUpgradeStatePacket.Handler::handle, "building_upgrade_state"),
			new Payload<>(BackpackToolsPacket.ID, BackpackToolsPacket::new, BackpackToolsPacket.Handler::handle, "backpack_tools"),
			new Payload<>(BreakCountdownPacket.ID, BreakCountdownPacket::new, BreakCountdownPacket.Handler::handle, "break_countdown"),
			new Payload<>(BreakProgressPacket.ID, BreakProgressPacket::new, BreakProgressPacket.Handler::handle, "break_progress"),
			new Payload<>(CommonConfigSyncPacket.ID, CommonConfigSyncPacket::new, CommonConfigSyncPacket.Handler::handle, "common_config_sync"),
			new Payload<>(BalanceStatePacket.ID, BalanceStatePacket::new, BalanceStatePacket.Handler::handle, "balance_state"),
			new Payload<>(ServerSettingsPacket.ID, ServerSettingsPacket::new, ServerSettingsPacket.Handler::handle, "server_settings"),
			new Payload<>(BuildResultPacket.ID, BuildResultPacket::new, BuildResultPacket.Handler::handle, "build_result")
	));

	private PacketHandler() {
	}

	/**
	 * One payload type in one direction.
	 *
	 * @param failureKey Forge disconnects with the translation key
	 *                   {@code effortlessbuildingexpanded.networking.<failureKey>.failed} when the handler throws;
	 *                   null to only drop the failure. On Fabric the game's task queue logs it.
	 */
	public static final class Payload<T extends ModPayload> {
		private final ResourceLocation id;
		private final Function<FriendlyByteBuf, T> reader;
		private final BiConsumer<T, Player> handler;
		private final String failureKey;

		public Payload(ResourceLocation id, Function<FriendlyByteBuf, T> reader, BiConsumer<T, Player> handler, @Nullable String failureKey) {
			this.id = id;
			this.reader = reader;
			this.handler = handler;
			this.failureKey = failureKey;
		}

		public ResourceLocation id() {
			return id;
		}

		public Function<FriendlyByteBuf, T> reader() {
			return reader;
		}

		public BiConsumer<T, Player> handler() {
			return handler;
		}

		@Nullable
		public String failureKey() {
			return failureKey;
		}
	}
}
