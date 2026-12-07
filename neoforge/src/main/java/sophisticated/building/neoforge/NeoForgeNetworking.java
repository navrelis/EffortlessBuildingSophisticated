package sophisticated.building.neoforge;

import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.PlayPayloadContext;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlerEvent;
import net.neoforged.neoforge.network.handling.IPlayPayloadHandler;
import net.neoforged.neoforge.network.registration.IPayloadRegistrar;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.network.PacketHandler;
import sophisticated.building.network.message.HelloPacket;

import java.util.Optional;

/**
 * Registers the payloads of {@link PacketHandler}: types in both lists with a server and a client
 * handler. The handlers run on the main thread with the context player; when one throws, the
 * connection is closed with the payload's failure message (if it has one).
 */
public final class NeoForgeNetworking {

	private NeoForgeNetworking() {
	}

	public static void setupPackets(final RegisterPayloadHandlerEvent event) {
		//NeoForge refuses a client with another version at login
		final IPayloadRegistrar registrar = event.registrar(SophisticatedBuilding.MODID).versioned(String.valueOf(HelloPacket.PROTOCOL));

		for (PacketHandler.Payload<?> serverbound : PacketHandler.SERVERBOUND) {
			Optional<PacketHandler.Payload<?>> clientbound = find(PacketHandler.CLIENTBOUND, serverbound.id());
			if (clientbound.isPresent()) {
				registerBidirectional(registrar, serverbound, clientbound.get());
			} else {
				registerToServer(registrar, serverbound);
			}
		}
		for (PacketHandler.Payload<?> clientbound : PacketHandler.CLIENTBOUND) {
			if (find(PacketHandler.SERVERBOUND, clientbound.id()).isEmpty()) {
				registerToClient(registrar, clientbound);
			}
		}
	}

	private static Optional<PacketHandler.Payload<?>> find(Iterable<PacketHandler.Payload<?>> payloads, ResourceLocation id) {
		for (PacketHandler.Payload<?> payload : payloads) {
			if (payload.id().equals(id)) {
				return Optional.of(payload);
			}
		}
		return Optional.empty();
	}

	private static <T extends CustomPacketPayload> void registerToServer(IPayloadRegistrar registrar, PacketHandler.Payload<T> payload) {
		registrar.play(payload.id(), payload.reader(), handlers -> handlers.server(handler(payload)));
	}

	private static <T extends CustomPacketPayload> void registerToClient(IPayloadRegistrar registrar, PacketHandler.Payload<T> payload) {
		registrar.play(payload.id(), payload.reader(), handlers -> handlers.client(handler(payload)));
	}

	@SuppressWarnings("unchecked")
	private static <T extends CustomPacketPayload> void registerBidirectional(IPayloadRegistrar registrar, PacketHandler.Payload<T> serverbound, PacketHandler.Payload<?> clientbound) {
		PacketHandler.Payload<T> toClient = (PacketHandler.Payload<T>) clientbound;
		registrar.play(serverbound.id(), serverbound.reader(), handlers -> handlers.server(handler(serverbound)).client(handler(toClient)));
	}

	private static <T extends CustomPacketPayload> IPlayPayloadHandler<T> handler(PacketHandler.Payload<T> payload) {
		return (packet, context) -> context.workHandler().submitAsync(() -> payload.handler().accept(packet, player(context)))
				.exceptionally(e -> {
					if (payload.failureKey() != null) {
						context.packetHandler().disconnect(Component.translatable("effortlessbuildingexpanded.networking." + payload.failureKey() + ".failed", e.getMessage()));
					}
					return null;
				});
	}

	/**
	 * The player a handler acts on. On 20.4 the context captures the client player when the packet arrives on the
	 * network thread, so a packet sent right after a respawn would still name the old, removed player (the power level
	 * would land on it and the new player would show 0 until a relog). Client-bound handlers therefore take the
	 * current client player on the main thread.
	 */
	private static Player player(PlayPayloadContext context) {
		if (context.flow() == PacketFlow.CLIENTBOUND) {
			return NeoForgeClientPlayer.get();
		}
		return context.player().orElse(null);
	}
}
