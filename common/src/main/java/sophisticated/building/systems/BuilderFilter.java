package sophisticated.building.systems;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import sophisticated.building.SophisticatedBuildingClient;
import sophisticated.building.compatibility.CompatHelper;
import sophisticated.building.utilities.BlockEntry;
import sophisticated.building.utilities.BlockSet;
import sophisticated.building.utilities.PlaceChecker;
import java.util.Iterator;
import java.util.Map;

public class BuilderFilter {
    public void filterOnCoordinates(BlockSet blocks, Player player) {
        Level world = player.level;
        Iterator<Map.Entry<BlockPos, BlockEntry>> iter = blocks.entrySet().iterator();
        while (iter.hasNext()) {
            BlockPos pos = iter.next().getValue().blockPos;
            boolean remove = false;

            if (!world.isLoaded(pos)) remove = true;
            if (!world.getWorldBorder().isWithinBounds(pos)) remove = true;

            if (remove) iter.remove();
        }
    }

    public void filterOnExistingBlockStates(BlockSet blocks, Player player) {
        sophisticated.building.systems.BuildSettings buildSettings = SophisticatedBuildingClient.BUILD_SETTINGS;
        boolean placing = SophisticatedBuildingClient.BUILDER_CHAIN.getPretendBuildingState() == BuilderChain.BuildingState.PLACING;
        filterOnExistingBlockStates(blocks, player, placing, buildSettings.getReplaceMode(), buildSettings.shouldProtectTileEntities());
    }

    //Without client state: the server filters a request with the replace mode and settings it carries
    public static void filterOnExistingBlockStates(BlockSet blocks, Player player, boolean placing, BuildSettings.ReplaceMode replaceMode,
                                                   boolean protectTileEntities) {
        boolean replaceAir = replaceMode == BuildSettings.ReplaceMode.ONLY_AIR || replaceMode == BuildSettings.ReplaceMode.BLOCKS_AND_AIR;
        boolean replaceBlocks = replaceMode == BuildSettings.ReplaceMode.ONLY_BLOCKS || replaceMode == BuildSettings.ReplaceMode.BLOCKS_AND_AIR;
        boolean replaceFiltered = replaceMode == BuildSettings.ReplaceMode.FILTERED_BY_OFFHAND;

        Iterator<java.util.Map.Entry<BlockPos, BlockEntry>> iter = blocks.entrySet().iterator();
        while (iter.hasNext()) {
            BlockEntry blockEntry = iter.next().getValue();
            BlockState blockState = blockEntry.existingBlockState;
            boolean remove = false;

            if (protectTileEntities && blockState.getBlock().isEntityBlock()) remove = true;

            if (placing && !replaceFiltered) {
                if (!replaceAir && blockState.isAir()) remove = true;
                boolean isReplaceable = blockState.getMaterial().isReplaceable();
                if (!replaceBlocks && !isReplaceable) remove = true;
            }

            if (replaceFiltered) {
                ItemStack offhandItem = player.getOffhandItem();
                if (!CompatHelper.containsBlock(offhandItem, blockState.getBlock())) remove = true;
            }

            if (remove) iter.remove();
        }
    }

    //Returns true if we should remove the entry
    public boolean filterOnNewBlockState(BlockEntry blockEntry, Player player) {
        return filterOnNewBlockState(blockEntry, player,
                SophisticatedBuildingClient.BUILDER_CHAIN.getPretendBuildingState() == BuilderChain.BuildingState.PLACING,
                SophisticatedBuildingClient.BUILD_SETTINGS.shouldProtectTileEntities());
    }

    //Returns true if we should remove the entry; without client state
    public static boolean filterOnNewBlockState(BlockEntry blockEntry, Player player, boolean placing, boolean protectTileEntities) {
        boolean remove = false;

        if (placing && !PlaceChecker.shouldPlaceBlock(player.level, blockEntry, protectTileEntities)) remove = true;

        return remove;
    }
}

