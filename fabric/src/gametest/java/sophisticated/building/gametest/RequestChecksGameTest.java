package sophisticated.building.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import sophisticated.building.systems.RequestChecks;
import sophisticated.building.utilities.BlockEntry;

import static sophisticated.building.gametest.GameTestSupport.*;

/** The server's block/item check accepts wall variants (placed by the item of their standing block) and refuses blocks without an item. */
public class RequestChecksGameTest implements FabricGameTest {

    private static final BlockPos REL = new BlockPos(3, 1, 3);

    @GameTest(template = EMPTY_STRUCTURE)
    public void wallVariantsAreAccepted(GameTestHelper helper) {
        ServerPlayer player = spawnPlayer(helper, GameType.SURVIVAL);
        try {
            expectAccepted(helper, player, Items.TORCH, Blocks.WALL_TORCH.defaultBlockState());
            expectAccepted(helper, player, Items.SOUL_TORCH, Blocks.SOUL_WALL_TORCH.defaultBlockState());
            expectAccepted(helper, player, Items.REDSTONE_TORCH, Blocks.REDSTONE_WALL_TORCH.defaultBlockState());
            expectAccepted(helper, player, Items.OAK_SIGN, Blocks.OAK_WALL_SIGN.defaultBlockState());
            expectAccepted(helper, player, Items.OAK_SIGN, Blocks.OAK_WALL_SIGN.defaultBlockState());
            expectAccepted(helper, player, Items.WHITE_BANNER, Blocks.WHITE_WALL_BANNER.defaultBlockState());
            expectAccepted(helper, player, Items.SKELETON_SKULL, Blocks.SKELETON_WALL_SKULL.defaultBlockState());
            expectAccepted(helper, player, Items.BRAIN_CORAL_FAN, Blocks.BRAIN_CORAL_WALL_FAN.defaultBlockState());
            //The standing variant still works
            expectAccepted(helper, player, Items.TORCH, Blocks.TORCH.defaultBlockState());
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void blocksWithoutAnItemAreRefused(GameTestHelper helper) {
        ServerPlayer player = spawnPlayer(helper, GameType.SURVIVAL);
        try {
            //A client sends whatever item it likes for them: the held dirt, or the bucket
            for (Block block : new Block[]{Blocks.LAVA, Blocks.WATER, Blocks.FIRE}) {
                expectRefused(helper, player, Items.DIRT, block.defaultBlockState());
                expectRefused(helper, player, Items.LAVA_BUCKET, block.defaultBlockState());
            }
            //A real state of another item
            expectRefused(helper, player, Items.DIRT, Blocks.DIAMOND_BLOCK.defaultBlockState());
            //A wall torch is not a wall sign's item
            expectRefused(helper, player, Items.OAK_SIGN, Blocks.WALL_TORCH.defaultBlockState());
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    private static String check(GameTestHelper helper, ServerPlayer player, Item item, BlockState state) {
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
        return RequestChecks.rejectPlacement(player, set(new BlockEntry(helper.absolutePos(REL), state, item)));
    }

    private static void expectAccepted(GameTestHelper helper, ServerPlayer player, Item item, BlockState state) {
        String rejected = check(helper, player, item, state);
        GameTestSupport.assertTrue(rejected == null, state.getBlock() + " with " + item + " should be accepted, got " + rejected);
    }

    private static void expectRefused(GameTestHelper helper, ServerPlayer player, Item item, BlockState state) {
        GameTestSupport.assertTrue(check(helper, player, item, state) != null, state.getBlock() + " with " + item + " should be refused");
    }
}
