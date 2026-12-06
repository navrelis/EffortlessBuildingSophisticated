package sophisticated.building.utilities;

import com.mojang.datafixers.util.Pair;
import io.netty.handler.codec.DecoderException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;
import sophisticated.building.ServerConfig;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.attachment.AttachmentHandler;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

//Common
public class BlockSet extends HashMap<BlockPos, BlockEntry> implements Iterable<BlockEntry> {
    public static boolean logging = false; // Disabled by default to prevent lag from spam
    private static int limitWarningCooldown = 0; // Cooldown to prevent log spam

    public BlockPos firstPos;
    public BlockPos lastPos;
    public boolean skipFirst;
    //Raised by the owner whenever it may change the set or its entries, so readers can cache values derived from them
    private int changeCount;
    //Only the client's own working set (BuilderChain) is cut to the local player's limit; sets the server builds never are
    private boolean clientLimited;
    //Any set can be cut to a fixed count (the server's copy of a request, like the client's working set)
    private int limit = Integer.MAX_VALUE;

    public int getChangeCount() {
        return changeCount;
    }

    public void markChanged() {
        changeCount++;
    }

    public BlockSet() {
        super();
    }

    public BlockSet(BlockSet blockSet) {
        super(blockSet);
        this.firstPos = blockSet.firstPos;
        this.lastPos = blockSet.lastPos;
        this.skipFirst = blockSet.skipFirst;
    }

    public BlockSet(List<BlockEntry> blockEntries, BlockPos firstPos, BlockPos lastPos, boolean skipFirst) {
        super();
        for (BlockEntry blockEntry : blockEntries) {
            add(blockEntry);
        }
        this.firstPos = firstPos;
        this.lastPos = lastPos;
        this.skipFirst = skipFirst;
    }

    /** Marks this as the client's working set: {@link #add} stops at the local player's blocks-at-once limit. */
    public BlockSet limitedToClientMax() {
        clientLimited = true;
        return this;
    }

    /** {@link #add} stops at {@code limit} entries, as the client's working set stops at the player's limit. */
    public BlockSet limitedTo(int limit) {
        this.limit = limit;
        return this;
    }

    public void setStartPos(BlockEntry startPos) {
        clear();
        add(startPos);
        firstPos = startPos.blockPos;
        lastPos = startPos.blockPos;
    }

    public void add(BlockEntry blockEntry) {
        if (!containsKey(blockEntry.blockPos)) {
            if ((!clientLimited || !ClientSide.isFull(this)) && size() < limit) {
                put(blockEntry.blockPos, blockEntry);
            }
        } else {
            if (logging) SophisticatedBuilding.log("BlockSet already contains block at " + blockEntry.blockPos);
        }
    }

    public HashSet<BlockPos> getCoordinates() {
        return new HashSet<>(keySet());
    }

    //The first position when skipFirst is set: vanilla places or mines that block itself, so the mod leaves it alone
    public boolean isSkipped(BlockEntry blockEntry) {
        return skipFirst && blockEntry.blockPos.equals(firstPos);
    }

    //Whether anything is left for the mod after the skipped first position
    public boolean hasUnskippedEntries() {
        for (BlockEntry blockEntry : this) {
            if (!isSkipped(blockEntry)) return true;
        }
        return false;
    }

    public BlockEntry getFirstBlockEntry() {
        return get(firstPos);
    }

    public BlockEntry getLastBlockEntry() {
        return get(lastPos);
    }

    @NotNull
    @Override
    public Iterator<BlockEntry> iterator() {
        return this.values().iterator();
    }

    public static void encode(FriendlyByteBuf buf, BlockSet block) {
        List<BlockEntry> entries = block.values().stream().filter(be -> !be.invalid).collect(Collectors.toList());

        // 1. Build Palette
        List<Pair<BlockState, Item>> palette = new ArrayList<>();
        Map<Pair<BlockState, Item>, Integer> paletteMap = new HashMap<>();

        for (BlockEntry entry : entries) {
            Pair<BlockState, Item> pair = Pair.of(entry.newBlockState, entry.item);
            if (!paletteMap.containsKey(pair)) {
                paletteMap.put(pair, palette.size());
                palette.add(pair);
            }
        }

        // 2. Write Palette
        buf.writeVarInt(palette.size());
        for (Pair<BlockState, Item> pair : palette) {
            // Nullable block state: a presence flag, then the state (FriendlyByteBuf#writeNullable does not exist in 1.18.2)
            BlockState state = pair.getFirst();
            buf.writeBoolean(state != null);
            if (state != null) buf.writeNbt(NbtUtils.writeBlockState(state));
            buf.writeVarInt(Item.getId(pair.getSecond()));
        }

        // 3. Write Blocks
        buf.writeVarInt(entries.size());
        BlockPos lastPos = BlockPos.ZERO;

        for (BlockEntry entry : entries) {
            // Delta compression for position
            BlockPos pos = entry.blockPos;
            buf.writeVarInt(pos.getX() - lastPos.getX());
            buf.writeVarInt(pos.getY() - lastPos.getY());
            buf.writeVarInt(pos.getZ() - lastPos.getZ());
            lastPos = pos;

            // Palette index
            Pair<BlockState, Item> pair = Pair.of(entry.newBlockState, entry.item);
            buf.writeVarInt(paletteMap.get(pair));
        }

        buf.writeBlockPos(block.firstPos);
        buf.writeBlockPos(block.lastPos);
        buf.writeBoolean(block.skipFirst);
    }

    /** Most distinct (state, item) pairs a request may carry: a plain block has a handful, a bag one per bag slot and state. */
    public static final int MAX_PALETTE = 1024;

    public static BlockSet decode(FriendlyByteBuf buf) {
        return decode(buf, ServerConfig.validation.maxBlocksPlacedAtOnce.get(), MAX_PALETTE);
    }

    /** Decodes a client request; counts above the limits are refused before anything is allocated for them. */
    public static BlockSet decode(FriendlyByteBuf buf, int maxBlocks, int maxPalette) {
        // 1. Read Palette
        int paletteSize = buf.readVarInt();
        if (paletteSize < 0 || paletteSize > maxPalette) {
            throw new DecoderException("Block set palette of " + paletteSize + " entries (max " + maxPalette + ")");
        }
        List<Pair<BlockState, Item>> palette = new ArrayList<>(Math.min(paletteSize, 1024));
        for (int i = 0; i < paletteSize; i++) {
            BlockState state = null;
            if (buf.readBoolean()) {
                CompoundTag nbt = buf.readNbt();
                state = nbt == null ? null : NbtUtils.readBlockState(nbt);
            }
            Item item = Item.byId(buf.readVarInt());
            palette.add(Pair.of(state, item));
        }

        // 2. Read Blocks
        int blockSize = buf.readVarInt();
        if (blockSize < 0 || blockSize > maxBlocks) {
            throw new DecoderException("Block set of " + blockSize + " blocks (max " + maxBlocks + ")");
        }
        List<BlockEntry> entries = new ArrayList<>(Math.min(blockSize, 1024));
        BlockPos lastPos = BlockPos.ZERO;

        for (int i = 0; i < blockSize; i++) {
            int dx = buf.readVarInt();
            int dy = buf.readVarInt();
            int dz = buf.readVarInt();
            BlockPos pos = lastPos.offset(dx, dy, dz);
            lastPos = pos;

            int paletteIndex = buf.readVarInt();
            if (paletteIndex < 0 || paletteIndex >= palette.size()) {
                throw new DecoderException("Block set palette index " + paletteIndex + " out of " + palette.size());
            }
            Pair<BlockState, Item> pair = palette.get(paletteIndex);

            BlockEntry entry = new BlockEntry(pos);
            entry.newBlockState = pair.getFirst();
            entry.item = pair.getSecond();
            entries.add(entry);
        }

        BlockPos firstPos = buf.readBlockPos();
        BlockPos lastPosMeta = buf.readBlockPos();
        boolean skipFirst = buf.readBoolean();

        return new BlockSet(entries, firstPos, lastPosMeta, skipFirst);
    }

    public static class ClientSide {
        private static int cachedLimit = -1;
        private static long lastLimitCheck = 0;
        
        public static boolean isFull(BlockSet blockSet) {
            //Limit number of blocks you can place
            //Cache the limit for 20 ticks to avoid repeated calls
            long currentTime = System.currentTimeMillis();
            if (cachedLimit < 0 || currentTime - lastLimitCheck > 1000) { // Refresh every second
                cachedLimit = AttachmentHandler.getMaxBlocksPlacedAtOnce(net.minecraft.client.Minecraft.getInstance().player, false);
                lastLimitCheck = currentTime;
            }
            
            if (blockSet.size() >= cachedLimit) {
                // Only log once per second to prevent spam
                if (logging && limitWarningCooldown <= 0) {
                    SophisticatedBuilding.log("BlockSet limit reached (" + cachedLimit + " blocks max).");
                    limitWarningCooldown = 20; // 20 ticks = 1 second
                }
                return true;
            }
            return false;
        }
        
        public static void tickCooldown() {
            if (limitWarningCooldown > 0) limitWarningCooldown--;
        }
        
        public static void invalidateCache() {
            cachedLimit = -1;
        }
    }
}

