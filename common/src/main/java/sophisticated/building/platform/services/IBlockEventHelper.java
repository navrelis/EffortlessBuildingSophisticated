package sophisticated.building.platform.services;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Block placing/breaking hooks whose behaviour depends on the loader: NeoForge fires its block
 * events and uses its block extension methods, Fabric uses plain vanilla behaviour (it fires no
 * events for these server-side operations).
 */
public interface IBlockEventHelper {

    /**
     * Places a block through {@code placement} on behalf of {@code player}. NeoForge captures the
     * block snapshots and fires the (multi) place event, reverting the placement when it is cancelled;
     * Fabric just runs the placement.
     *
     * @return false if a listener cancelled the placement (always true on Fabric, which has no such event); whether
     * the placement set a block at all is reported by the placement itself
     */
    boolean placeBlock(Player player, Level level, BlockPos pos, Runnable placement);

    /** Fires the loader's block break event for a build-mode break; false if a listener cancelled it. */
    boolean fireBlockBreakEvent(Level level, BlockPos pos, BlockState state, Player player);

    /** After a build-mode break removed the block: Fabric fires its player break AFTER event; nothing on NeoForge/Forge. */
    default void afterBlockBroken(Level level, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, Player player) {
    }

    /** True while the loader is restoring captured block snapshots (no drops may be produced). */
    boolean isRestoringBlockSnapshots(Level level);

    /**
     * Called after the drops of a player-broken block were collected; returns the drops to hand out.
     * NeoForge posts its block drops event with {@code drops} as a mutable list of item entities
     * (listeners may add or remove entries), pops the event's experience and returns the stacks that
     * survived; a cancelled event means no items and no experience. Forge pops the experience of its
     * break event, Fabric does nothing (experience comes from {@link BlockState#spawnAfterBreak}, see
     * {@link #getSpawnAfterBreakTool}); both return {@code drops} unchanged.
     */
    List<ItemStack> onBlockDropsCollected(ServerLevel level, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, Player player, ItemStack tool, List<ItemStack> drops);

    /**
     * The tool passed to {@link BlockState#spawnAfterBreak}. NeoForge passes an empty stack (its
     * drops event already handled the experience), Fabric the used tool.
     */
    ItemStack getSpawnAfterBreakTool(ItemStack tool);

    /**
     * Whether breaking ice with {@code tool} turns it into water like vanilla mining does. NeoForge:
     * without Silk Touch. Fabric: never (4.2.1 behaviour).
     */
    boolean doesBrokenIceTurnIntoWater(Level level, ItemStack tool);

    /** NeoForge's post-placement update when a rail is placed without updates; nothing on Fabric. */
    void markAndNotifyBlock(Level level, BlockPos pos, LevelChunk chunk, BlockState oldState, BlockState newState, int flags);

    /**
     * Places a NeoForge {@code SpecialPlantable} (e.g. a sapling-like plant with custom placement).
     *
     * @return true if the block is such a plantable and was handled; always false on Fabric
     */
    boolean placeSpecialPlantable(Level level, BlockState state, BlockPos pos, ItemStack stack);

    /** Whether the player can harvest the block (NeoForge fires its harvest check event). */
    boolean canHarvestBlock(Player player, BlockState state, Level level, BlockPos pos);

    /** The block's sound set (NeoForge's position/entity aware variant). */
    BlockSoundSet getSounds(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity);

    /** Rotates a block state (NeoForge's level/position aware variant). */
    BlockState rotate(BlockState state, LevelAccessor level, BlockPos pos, Rotation rotation);
}
