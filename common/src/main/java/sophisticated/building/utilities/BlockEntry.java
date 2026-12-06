package sophisticated.building.utilities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import sophisticated.building.SophisticatedBuilding;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

//Common
public class BlockEntry {
    //Blocks whose getStateForPlacement exception was already logged
    private static final Set<Block> BLOCKS_WITH_PLACEMENT_ERRORS = ConcurrentHashMap.newKeySet();

    public final BlockPos blockPos;
    public boolean mirrorX;
    public boolean mirrorY;
    public boolean mirrorZ;
    //Horizontal rotation
    public Rotation rotation = Rotation.NONE;
    //BlockState that is currently in the world
    public BlockState existingBlockState;
    public BlockState newBlockState;
    public Item item;
    //Invalid block entries will be marked red and won't be sent to server
    public boolean invalid = false;
    //Server only, creative only (survival drops the contents, restoring them would duplicate items): block entity data
    //of the block before the build (restored by undo) and before the undo (restored by redo). Never sent over the network.
    public net.minecraft.nbt.CompoundTag oldBlockEntityTag;
    public net.minecraft.nbt.CompoundTag newBlockEntityTag;

    public BlockEntry(BlockPos blockPos) {
        this.blockPos = blockPos;
    }

    public BlockEntry(BlockPos blockPos, BlockState blockState, Item item) {
        this.blockPos = blockPos;
        this.newBlockState = blockState;
        this.item = item;
    }

    public void copyRotationSettingsFrom(BlockEntry blockEntry) {
        mirrorX = blockEntry.mirrorX;
        mirrorY = blockEntry.mirrorY;
        mirrorZ = blockEntry.mirrorZ;
        rotation = blockEntry.rotation;
    }

    public void setItemAndFindNewBlockState(ItemStack itemStack, Level world, Player player, Direction originalDirection, Direction clickedFace, Vec3 relativeHitVec) {
        this.item = itemStack.getItem();

        //Find new blockstate with right direction
        Block block = Block.byItem(this.item);
        Direction direction = originalDirection;
        if (rotation != null) direction = rotation.rotate(direction);
        direction = applyMirror(direction);
        //TODO mirror and rotate relativeHitVec?
        MyPlaceContext blockPlaceContext = new MyPlaceContext(world, player, blockPos, direction, itemStack, clickedFace, relativeHitVec);
        try {
            newBlockState = block.getStateForPlacement(blockPlaceContext);
        } catch (RuntimeException e) {
            //Third-party blocks may not expect our placement context; skip this entry instead of crashing
            newBlockState = null;
            invalid = true;
            if (BLOCKS_WITH_PLACEMENT_ERRORS.add(block)) {
                SophisticatedBuilding.logger.warn("getStateForPlacement of {} threw an exception, marking the entry invalid",
                        Registry.BLOCK.getKey(block), e);
            }
            return;
        }
        applyMirrorToBlockState();
    }

    private Direction applyMirror(Direction direction) {
        if (mirrorX && direction.getAxis() == Direction.Axis.X) direction = direction.getOpposite();
        if (mirrorY && direction.getAxis() == Direction.Axis.Y) direction = direction.getOpposite();
        if (mirrorZ && direction.getAxis() == Direction.Axis.Z) direction = direction.getOpposite();
        return direction;
    }
    
    private void applyMirrorToBlockState() {
        if (mirrorY && newBlockState != null) newBlockState = BlockUtilities.getVerticalMirror(newBlockState);
    }

    public static void encode(FriendlyByteBuf buf, BlockEntry block) {
        buf.writeBlockPos(block.blockPos);
        // Nullable block state: a presence flag, then the state (FriendlyByteBuf#writeNullable does not exist in 1.18.2)
        buf.writeBoolean(block.newBlockState != null);
        if (block.newBlockState != null) buf.writeNbt(NbtUtils.writeBlockState(block.newBlockState));
        buf.writeInt(Item.getId(block.item));
    }

    public static BlockEntry decode(FriendlyByteBuf buf) {
        BlockEntry block = new BlockEntry(buf.readBlockPos());
        if (buf.readBoolean()) {
            CompoundTag nbt = buf.readNbt();
            block.newBlockState = nbt == null ? null : NbtUtils.readBlockState(nbt);
        }
        block.item = Item.byId(buf.readInt());
        return block;
    }
}
