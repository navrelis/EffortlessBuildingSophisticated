package sophisticated.building.network.message;

import io.netty.handler.codec.DecoderException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import sophisticated.building.network.ModPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.buildmode.BuildModeEnum;
import sophisticated.building.buildmode.BuildParams;
import sophisticated.building.buildmode.buildmodes.TerrainMound;
import sophisticated.building.systems.BuildRequests;
import sophisticated.building.systems.BuildSettings;

import java.util.ArrayList;
import java.util.List;

/**
 * What the player did for one place or break, in a few dozen bytes whatever the size: the server computes the blocks
 * itself with the shared shape code ({@link BuildRequests}). Nothing about block states, items or counts is trusted:
 * {@code count} and {@code hash} are the client's positions after mode and modifiers (before the world filters), so a
 * preview that differs from the server's computation is refused instead of building something else.
 *
 * @param slot  the hotbar slot of the held item; the item is read from the server's inventory
 * @param seed  the randomizer bag seed of the preview ({@link sophisticated.building.item.BagPicks})
 * @param delay ticks until the blocks are placed (the client's appear animation), at most 40
 */
public final class BuildRequestPacket implements ModPayload {
	private final boolean breaking;
	private final boolean skipFirst;
	private final boolean protectTileEntities;
	private final BuildParams params;
	private final int slot;
	private final long seed;
	private final int delay;
	private final int count;
	private final int hash;

	public BuildRequestPacket(boolean breaking, boolean skipFirst, boolean protectTileEntities, BuildParams params, int slot, long seed, int delay, int count, int hash) {
		this.breaking = breaking;
		this.skipFirst = skipFirst;
		this.protectTileEntities = protectTileEntities;
		this.params = params;
		this.slot = slot;
		this.seed = seed;
		this.delay = delay;
		this.count = count;
		this.hash = hash;
	}

	public boolean breaking() {
		return breaking;
	}

	public boolean skipFirst() {
		return skipFirst;
	}

	public boolean protectTileEntities() {
		return protectTileEntities;
	}

	public BuildParams params() {
		return params;
	}

	public int slot() {
		return slot;
	}

	public long seed() {
		return seed;
	}

	public int delay() {
		return delay;
	}

	public int count() {
		return count;
	}

	public int hash() {
		return hash;
	}

	@Override
	public boolean equals(Object other) {
		if (this == other) return true;
		if (!(other instanceof BuildRequestPacket)) return false;
		BuildRequestPacket o = (BuildRequestPacket) other;
		return breaking == o.breaking && skipFirst == o.skipFirst && protectTileEntities == o.protectTileEntities && java.util.Objects.equals(params, o.params) && slot == o.slot && seed == o.seed && delay == o.delay && count == o.count && hash == o.hash;
	}

	@Override
	public int hashCode() {
		return java.util.Objects.hash(breaking, skipFirst, protectTileEntities, params, slot, seed, delay, count, hash);
	}

	@Override
	public String toString() {
		return "BuildRequestPacket[breaking=" + breaking + ", skipFirst=" + skipFirst + ", protectTileEntities=" + protectTileEntities + ", params=" + params + ", slot=" + slot + ", seed=" + seed + ", delay=" + delay + ", count=" + count + ", hash=" + hash + "]";
	}


	public static final ResourceLocation ID = SophisticatedBuilding.asResource("build_request");

	public BuildRequestPacket(FriendlyByteBuf buf) {
		this(buf.readByte(), buf);
	}

	private BuildRequestPacket(byte flags, FriendlyByteBuf buf) {
		this((flags & 1) != 0, (flags & 2) != 0, (flags & 4) != 0, readParams(buf), buf.readUnsignedByte(), buf.readLong(),
				buf.readVarInt(), buf.readVarInt(), buf.readInt());
	}

	public void write(FriendlyByteBuf buf) {
		buf.writeByte((breaking ? 1 : 0) | (skipFirst ? 2 : 0) | (protectTileEntities ? 4 : 0));
		buf.writeByte(params.mode().ordinal());
		buf.writeVarInt(packOptions(params.options()));
		buf.writeByte(params.replaceMode().ordinal());
		List<BlockPos> anchors = params.anchors();
		buf.writeByte(anchors.size());
		BlockPos first = anchors.get(0);
		buf.writeLong(first.asLong());
		for (int i = 1; i < anchors.size(); i++) {
			buf.writeVarInt(zigZag(anchors.get(i).getX() - first.getX()));
			buf.writeVarInt(zigZag(anchors.get(i).getY() - first.getY()));
			buf.writeVarInt(zigZag(anchors.get(i).getZ() - first.getZ()));
		}
		buf.writeByte(params.facing().get3DDataValue() * 6 + params.face().get3DDataValue());
		buf.writeFloat((float) params.hit().x);
		buf.writeFloat((float) params.hit().y);
		buf.writeFloat((float) params.hit().z);
		buf.writeByte(slot);
		buf.writeLong(seed);
		buf.writeVarInt(delay);
		buf.writeVarInt(count);
		buf.writeInt(hash);
	}

	private static BuildParams readParams(FriendlyByteBuf buf) {
		BuildModeEnum mode = byOrdinal(BuildModeEnum.values(), buf.readUnsignedByte(), "build mode");
		BuildParams.Options options = unpackOptions(buf.readVarInt());
		BuildSettings.ReplaceMode replaceMode = byOrdinal(BuildSettings.ReplaceMode.values(), buf.readUnsignedByte(), "replace mode");
		int anchorCount = buf.readUnsignedByte();
		if (anchorCount < 1 || anchorCount > 3) throw new DecoderException("Anchor count " + anchorCount);
		List<BlockPos> anchors = new ArrayList<>();
		BlockPos first = BlockPos.of(buf.readLong());
		anchors.add(first);
		for (int i = 1; i < anchorCount; i++) {
			anchors.add(first.offset(unZigZag(buf.readVarInt()), unZigZag(buf.readVarInt()), unZigZag(buf.readVarInt())));
		}
		int faces = buf.readUnsignedByte();
		if (faces >= 36) throw new DecoderException("Facing " + faces);
		Vec3 hit = new Vec3(buf.readFloat(), buf.readFloat(), buf.readFloat());
		return new BuildParams(mode, options, anchors, Direction.from3DDataValue(faces / 6), Direction.from3DDataValue(faces % 6), hit, replaceMode);
	}

	//Bits 0-4: fill hollow, short edge, circle from corner, terrain noise, caps closed; 5-6 cube fill; 7-9 terrain type;
	//10-13 thickness (1, 3 or 5, as the radial menu offers)
	static int packOptions(BuildParams.Options options) {
		return (options.hollow() ? 1 : 0) | (options.shortEdge() ? 2 : 0) | (options.circleCorner() ? 4 : 0)
				| (options.terrainNoise() ? 8 : 0) | (options.capsClosed() ? 16 : 0) | options.cubeFill().ordinal() << 5
				| options.terrainType().ordinal() << 7 | options.thickness() << 10;
	}

	static BuildParams.Options unpackOptions(int bits) {
		int thickness = bits >> 10 & 15;
		if (bits >>> 14 != 0 || (thickness != 1 && thickness != 3 && thickness != 5)) throw new DecoderException("Options " + bits);
		return new BuildParams.Options((bits & 1) != 0, byOrdinal(BuildParams.CubeFill.values(), bits >> 5 & 3, "cube fill"),
				(bits & 2) != 0, thickness, (bits & 4) != 0, (bits & 8) != 0,
				byOrdinal(TerrainMound.Type.values(), bits >> 7 & 7, "terrain type"), (bits & 16) != 0);
	}

	private static <E> E byOrdinal(E[] values, int ordinal, String what) {
		if (ordinal >= values.length) throw new DecoderException("Unknown " + what + " " + ordinal);
		return values[ordinal];
	}

	private static int zigZag(int value) {
		return (value << 1) ^ (value >> 31);
	}

	private static int unZigZag(int value) {
		return (value >>> 1) ^ -(value & 1);
	}

	@Override
	public ResourceLocation id() {
		return ID;
	}

	public static class Handler {
		public static void handle(final BuildRequestPacket packet, final Player sender) {
			if (sender instanceof ServerPlayer) {
				ServerPlayer player = (ServerPlayer) sender;
				BuildRequests.handle(player, packet);
			}
		}
	}
}
