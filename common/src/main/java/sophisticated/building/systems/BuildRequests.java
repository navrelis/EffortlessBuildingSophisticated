package sophisticated.building.systems;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.attachment.AttachmentHandler;
import sophisticated.building.buildmode.BaseBuildMode;
import sophisticated.building.buildmode.BuildModeEnum;
import sophisticated.building.buildmode.BuildParams;
import sophisticated.building.buildmode.ThreeClicksBuildMode;
import sophisticated.building.buildmode.TwoClicksBuildMode;
import sophisticated.building.buildmodifier.BuildModifiers;
import sophisticated.building.item.AbstractRandomizerBagItem;
import sophisticated.building.network.message.BuildRequestPacket;
import sophisticated.building.network.message.BuildResultPacket;
import sophisticated.building.network.message.BuildResultPacket.Status;
import sophisticated.building.network.message.HelloPacket;
import sophisticated.building.network.message.ModifierSettingsPacket;
import sophisticated.building.platform.Services;
import sophisticated.building.utilities.BlockEntry;
import sophisticated.building.utilities.BlockSet;
import sophisticated.building.utilities.BuildLimits;
import sophisticated.building.utilities.ModifierLimits;

import javax.annotation.Nullable;
import java.util.Iterator;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The server side of a {@link BuildRequestPacket}: checks the slot, delay, anchors and count, computes the positions
 * with the shared shape code and the server's stored modifiers, refuses a request whose positions differ from the
 * client's preview, then filters and sets the block states like the client and hands the blocks to the existing
 * placing and breaking ({@link ServerBlockPlacer}).
 */
public final class BuildRequests {

	private static final BuilderFilter FILTER = new BuilderFilter();
	//Players whose client sent this server's protocol (HelloPacket) since they joined
	private static final Set<UUID> GREETED = ConcurrentHashMap.newKeySet();

	private BuildRequests() {
	}

	public static void hello(ServerPlayer player, int protocol) {
		if (protocol == HelloPacket.PROTOCOL) {
			GREETED.add(player.getUUID());
		} else {
			GREETED.remove(player.getUUID());
			player.sendMessage(HelloPacket.outdatedMessage(null), net.minecraft.Util.NIL_UUID);
		}
	}

	public static void forget(Player player) {
		GREETED.remove(player.getUUID());
	}

	/**
	 * Handles the request and answers with a {@link BuildResultPacket}; null when it was dropped (no matching hello, or
	 * over the request budget).
	 */
	@Nullable
	public static Status handle(ServerPlayer player, BuildRequestPacket request) {
		if (!GREETED.contains(player.getUUID())) return null;
		ServerBlockPlacer placer = SophisticatedBuilding.SERVER_BLOCK_PLACER;
		if (!placer.acquireRequest(player)) return null;
		BlockSet blocks = new BlockSet();
		Status status = resolve(player, request, blocks);
		//The server's (capped) modifiers go back first, so the client's next preview matches
		if (status == Status.MISMATCH) Services.NETWORK.sendToPlayer(player, new ModifierSettingsPacket(player));
		Services.NETWORK.sendToPlayer(player, new BuildResultPacket(status, request.breaking(), blocks.size()));
		if (status != Status.ACCEPTED) return status;

		if (request.breaking()) {
			placer.breakBlocks(player, blocks);
		} else {
			placer.placeBlocksDelayed(player, blocks, player.level.getGameTime() + request.delay());
		}
		return status;
	}

	//Fills blocks with what the request places or breaks; anything but ACCEPTED leaves nothing to do
	private static Status resolve(ServerPlayer player, BuildRequestPacket request, BlockSet blocks) {
		BuildParams params = request.params();
		if (request.slot() != player.inventory.selected || request.delay() < 0 || request.delay() > ServerBlockPlacer.MAX_APPLY_DELAY_TICKS) {
			SophisticatedBuilding.logger.warn("Build request of {} refused: slot {} (selected {}), delay {}", player.getName().getString(),
					request.slot(), player.inventory.selected, request.delay());
			return Status.REJECTED;
		}
		if (params.anchors().size() != anchorCount(params.mode())) {
			SophisticatedBuilding.logger.warn("Build request of {} refused: {} anchors for {}", player.getName().getString(),
					params.anchors().size(), params.mode());
			return Status.REJECTED;
		}
		if (!withinBlock(params.hit().x) || !withinBlock(params.hit().y) || !withinBlock(params.hit().z)) {
			SophisticatedBuilding.logger.warn("Build request of {} refused: hit position {}", player.getName().getString(), params.hit());
			return Status.REJECTED;
		}
		ItemStack held = player.inventory.getItem(request.slot());
		if (!request.breaking() && !(held.getItem() instanceof BlockItem) && !(held.getItem() instanceof AbstractRandomizerBagItem)) {
			return Status.REJECTED;
		}

		//The first click within the start reach, every click within the reach of a request (the shape stays near them)
		double startReach = BuildLimits.startReach(AttachmentHandler.getPlacementReach(player, false), (player.isCreative() ? 5.0 : 4.5));
		BlockPos center = new BlockPos(player.getX(), player.getY(), player.getZ());
		boolean inReach = BuildLimits.startWithinReach(center.distSqr(params.anchors().get(0)), startReach);
		int maxDistance = ServerBlockPlacer.maxRequestDistance(player);
		for (BlockPos anchor : params.anchors()) {
			long distance = Math.max(Math.abs((long) anchor.getX() - center.getX()),
					Math.max(Math.abs((long) anchor.getY() - center.getY()), Math.abs((long) anchor.getZ() - center.getZ())));
			if (distance > maxDistance) inReach = false;
		}
		if (!inReach) {
			SophisticatedBuilding.message(player, true, "effortlessbuildingexpanded.message.request_out_of_reach");
			return Status.REJECTED;
		}

		int limit = AttachmentHandler.getMaxBlocksPlacedAtOnce(player, false);
		if (request.count() > limit) {
			SophisticatedBuilding.message(player, true, "effortlessbuildingexpanded.message.request_capped", limit);
			return Status.REJECTED;
		}

		BlockSet computed = positions(player, params);
		int hash = positionHash(computed.keySet());
		if (computed.size() != request.count() || hash != request.hash()) {
			SophisticatedBuilding.logger.info("Build request of {} refused: {} positions (hash {}), the client's preview had {} (hash {})",
					player.getName().getString(), computed.size(), hash, request.count(), request.hash());
			return Status.MISMATCH;
		}
		blocks.putAll(computed);
		blocks.firstPos = computed.firstPos;
		blocks.lastPos = computed.lastPos;
		blocks.skipFirst = request.skipFirst();

		//The world filters and block states, as the client's preview applies them
		FILTER.filterOnCoordinates(blocks, player);
		for (BlockEntry entry : blocks) {
			entry.existingBlockState = player.level.getBlockState(entry.blockPos);
		}
		BuildSettings.ReplaceMode replaceMode = AttachmentHandler.canReplaceBlocks(player) ? params.replaceMode() : BuildSettings.ReplaceMode.ONLY_AIR;
		BuilderFilter.filterOnExistingBlockStates(blocks, player, !request.breaking(), replaceMode, request.protectTileEntities());
		if (!request.breaking()) findNewBlockStates(player, held, params, request.seed(), request.protectTileEntities(), blocks);
		return Status.ACCEPTED;
	}

	//The held block or the bag's pick per position; entries without a placeable state are dropped
	private static void findNewBlockStates(Player player, ItemStack held, BuildParams params, long seed, boolean protectTileEntities,
										   BlockSet blocks) {
		Map<BlockPos, ItemStack> bagPicks = held.getItem() instanceof AbstractRandomizerBagItem
				? ((AbstractRandomizerBagItem) held.getItem()).pickForPositions(held, blocks.keySet(), seed, player) : null;
		Iterator<BlockEntry> iterator = blocks.values().iterator();
		while (iterator.hasNext()) {
			BlockEntry entry = iterator.next();
			ItemStack stack = bagPicks == null ? held : bagPicks.get(entry.blockPos);
			if (stack == null || stack.isEmpty()) {
				iterator.remove();
				continue;
			}
			entry.setItemAndFindNewBlockState(stack, player.level, player, params.facing(), params.face(), params.hit());
			if (BuilderFilter.filterOnNewBlockState(entry, player, true, protectTileEntities) || entry.newBlockState == null) iterator.remove();
		}
	}

	/** The clicks a request of this mode has: one for Disable and Single, two or three for the multi-click modes. */
	public static int anchorCount(BuildModeEnum mode) {
		if (mode.instance instanceof ThreeClicksBuildMode) return 3;
		if (mode.instance instanceof TwoClicksBuildMode) return 2;
		return 1;
	}

	//The hit position relative to the clicked block's corner lies in the block, with vanilla's tolerance (use item on)
	private static boolean withinBlock(double value) {
		return Double.isFinite(value) && value > -0.0000001 && value < 1.0000001;
	}

	/**
	 * The positions of a build for this player, before the world filters: the mode's blocks for the anchors, then the
	 * modifiers the server stored for the player (capped to the player's limits), cut at the player's blocks-at-once
	 * limit like the client's working set.
	 */
	public static BlockSet positions(Player player, BuildParams params) {
		int axisLimit = AttachmentHandler.getMaxBlocksPerAxis(player, false);
		BlockSet blocks = new BlockSet().limitedTo(AttachmentHandler.getMaxBlocksPlacedAtOnce(player, false));
		for (BlockPos pos : params.mode().instance.getBlocks(params.options(), params.anchors(), axisLimit)) {
			blocks.add(new BlockEntry(pos));
		}
		blocks.firstPos = params.anchors().get(0);
		//Limited like the shape: a click past the blocks per axis builds the shortened shape the preview showed
		blocks.lastPos = BaseBuildMode.limitToAxis(blocks.firstPos, params.anchors().get(params.anchors().size() - 1), axisLimit);

		BuildModifiers modifiers = new BuildModifiers();
		modifiers.deserializeNBT(ModifierLimits.sanitize(Services.PLATFORM.getPersistentData(player).getCompound(ModifierSettingsPacket.DATA_KEY),
				axisLimit, AttachmentHandler.getMaxMirrorRadius(player, false)));
		modifiers.findCoordinates(blocks, axisLimit);
		return blocks;
	}

	/** A 32 bit hash of a set of positions, independent of their order. */
	public static int positionHash(Collection<BlockPos> positions) {
		long sum = 0;
		for (BlockPos pos : positions) {
			long h = pos.asLong();
			h ^= h >>> 33;
			h *= 0xff51afd7ed558ccdL;
			h ^= h >>> 33;
			h *= 0xc4ceb9fe1a85ec53L;
			h ^= h >>> 33;
			sum += h;
		}
		return (int) (sum ^ (sum >>> 32));
	}
}
