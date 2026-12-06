package sophisticated.building.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import sophisticated.building.SophisticatedBuilding;

import static sophisticated.building.gametest.GameTestSupport.*;

/** B5: a new build clears the redo stack. B6: creative undo/redo keep block entity data, survival never duplicates it. */
public class UndoHistoryGameTest {

    private static final BlockPos REL_A = new BlockPos(2, 1, 3);
    private static final BlockPos REL_B = new BlockPos(4, 1, 3);
    private static final BlockPos CHEST = new BlockPos(3, 1, 3);

    @GameTest(environment = "effortlessbuildingexpanded-gametest:undo_history")
    public void newBuildClearsRedoStack(GameTestHelper helper) {
        ServerPlayer player = spawnPlayer(helper, GameType.CREATIVE);
        try (var config = ConfigScope.baseline()) {
            var undo = SophisticatedBuilding.UNDO_REDO;
            var placer = SophisticatedBuilding.SERVER_BLOCK_PLACER;
            placer.applyBlockSet(player, set(place(helper.absolutePos(REL_A), Blocks.STONE.defaultBlockState())));
            expectTrue(helper, undo.undo(player), "undo() should find the first build");
            helper.assertBlockPresent(Blocks.AIR, REL_A);
            expectTrue(helper, !undo.redoStacks.get(player.getUUID()).isEmpty(), "The undone build should be on the redo stack");

            placer.applyBlockSet(player, set(place(helper.absolutePos(REL_B), Blocks.DIRT.defaultBlockState())));
            expectTrue(helper, undo.redoStacks.get(player.getUUID()).isEmpty(), "A new build should clear the redo stack");
            expectTrue(helper, !undo.redo(player), "redo() should find nothing after a new build");
            helper.assertBlockPresent(Blocks.AIR, REL_A);

            //A redo itself must not clear what is still left to redo
            placer.applyBlockSet(player, set(place(helper.absolutePos(REL_A), Blocks.STONE.defaultBlockState())));
            undo.undo(player);
            undo.undo(player);
            expectTrue(helper, undo.redo(player), "first redo");
            expectTrue(helper, !undo.redoStacks.get(player.getUUID()).isEmpty(), "A redo should keep the rest of the redo stack");
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    @GameTest(environment = "effortlessbuildingexpanded-gametest:undo_history")
    public void creativeChestKeepsContentsThroughUndoAndRedo(GameTestHelper helper) {
        ServerPlayer player = spawnPlayer(helper, GameType.CREATIVE);
        try (var config = ConfigScope.baseline()) {
            var undo = SophisticatedBuilding.UNDO_REDO;
            helper.setBlock(CHEST, Blocks.CHEST);
            ((ChestBlockEntity) helper.getBlockEntity(CHEST, ChestBlockEntity.class)).setItem(3, new ItemStack(Items.DIAMOND, 5));

            SophisticatedBuilding.SERVER_BLOCK_PLACER.applyBlockSet(player, set(breaking(helper.absolutePos(CHEST))));
            helper.assertBlockPresent(Blocks.AIR, CHEST);

            expectTrue(helper, undo.undo(player), "undo()");
            helper.assertBlockPresent(Blocks.CHEST, CHEST);
            expectEquals(helper, "diamonds in the restored chest", 5, ((ChestBlockEntity) helper.getBlockEntity(CHEST, ChestBlockEntity.class)).getItem(3).getCount());

            expectTrue(helper, undo.redo(player), "redo()");
            helper.assertBlockPresent(Blocks.AIR, CHEST);
            expectTrue(helper, undo.undo(player), "second undo()");
            expectEquals(helper, "diamonds after redo and undo again", 5, ((ChestBlockEntity) helper.getBlockEntity(CHEST, ChestBlockEntity.class)).getItem(3).getCount());
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    //Breaking a chest in survival drops its contents to the player; undo must not put them back as well
    @GameTest(environment = "effortlessbuildingexpanded-gametest:undo_survival_chest", maxTicks = 200)
    public void survivalUndoDoesNotDuplicateChestContents(GameTestHelper helper) {
        ServerPlayer player = spawnPlayer(helper, GameType.SURVIVAL);
        var config = ConfigScope.baseline();
        player.getInventory().setItem(4, new ItemStack(Items.IRON_AXE));
        helper.setBlock(CHEST, Blocks.CHEST);
        ((ChestBlockEntity) helper.getBlockEntity(CHEST, ChestBlockEntity.class)).setItem(3, new ItemStack(Items.DIAMOND, 5));

        SophisticatedBuilding.SERVER_BLOCK_PLACER.applyBlockSet(player, set(breaking(helper.absolutePos(CHEST))));
        helper.assertBlockPresent(Blocks.AIR, CHEST);
        int diamondsAfterBreak = count(player, Items.DIAMOND);

        expectTrue(helper, SophisticatedBuilding.UNDO_REDO.undo(player), "undo()");
        helper.assertBlockPresent(Blocks.CHEST, CHEST);
        var chest = (ChestBlockEntity) helper.getBlockEntity(CHEST, ChestBlockEntity.class);
        for (int i = 0; i < chest.getContainerSize(); i++) {
            expectTrue(helper, chest.getItem(i).isEmpty(), "The restored survival chest must be empty (slot " + i + ")");
        }
        expectEquals(helper, "diamonds the player holds", diamondsAfterBreak, count(player, Items.DIAMOND));
        config.close();
        removePlayer(player);
        helper.succeed();
    }
}
