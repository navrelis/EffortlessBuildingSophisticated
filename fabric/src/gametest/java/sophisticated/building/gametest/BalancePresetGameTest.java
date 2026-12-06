package sophisticated.building.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import sophisticated.building.CommonConfig;
import sophisticated.building.ServerConfig;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.item.WeightedRandomizerBagItem;

import java.util.ArrayList;
import java.util.List;

import static sophisticated.building.gametest.GameTestSupport.*;

/**
 * The 7.0.0 balance: the recipes of the reach upgrades 1 and 3 and the omega bag, the weights of the diamond bag, the
 * limits of the default (balanced) preset and survival replace being on by default.
 */
public class BalancePresetGameTest implements FabricGameTest {

    private static final Item AIR = Items.AIR;

    /** The item a 3 x 3 grid (row by row) crafts, or air. */
    private static Item craft(GameTestHelper helper, Item... grid) {
        List<ItemStack> stacks = new ArrayList<>();
        for (Item item : grid) stacks.add(new ItemStack(item));
        CraftingContainer input = new CraftingContainer(new AbstractContainerMenu(null, -1) {
            @Override
            public net.minecraft.world.item.ItemStack quickMoveStack(net.minecraft.world.entity.player.Player player, int index) {
                return net.minecraft.world.item.ItemStack.EMPTY;
            }

            @Override
            public boolean stillValid(net.minecraft.world.entity.player.Player player) {
                return true;
            }
        }, 3, 3);
        for (int i = 0; i < stacks.size(); i++) input.setItem(i, stacks.get(i));
        return helper.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel())
                .map(recipe -> recipe.assemble(input, helper.getLevel().registryAccess()).getItem())
                .orElse(AIR);
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void reachUpgrade1NeedsASpyglassAndIron(GameTestHelper helper) {
        Item iron = Items.IRON_INGOT;
        expectEquals(helper, "spyglass in a plus of iron", SophisticatedBuilding.REACH_UPGRADE_1_ITEM.get(),
                craft(helper, AIR, iron, AIR, iron, Items.SPYGLASS, iron, AIR, iron, AIR));
        expectEquals(helper, "the old recipe (ender pearl, slime balls)", AIR,
                craft(helper, AIR, Items.SLIME_BALL, AIR, Items.SLIME_BALL, Items.ENDER_PEARL, Items.SLIME_BALL, AIR, Items.SLIME_BALL, AIR));
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void reachUpgrade2IsUnchanged(GameTestHelper helper) {
        Item powder = Items.BLAZE_POWDER;
        expectEquals(helper, "ender pearl in a plus of blaze powder", SophisticatedBuilding.REACH_UPGRADE_2_ITEM.get(),
                craft(helper, AIR, powder, AIR, powder, Items.ENDER_PEARL, powder, AIR, powder, AIR));
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void reachUpgrade3NeedsAnEyeOfEnderDiamondsAndAmethyst(GameTestHelper helper) {
        Item diamond = Items.DIAMOND;
        Item amethyst = Items.AMETHYST_SHARD;
        expectEquals(helper, "eye of ender, diamonds, amethyst", SophisticatedBuilding.REACH_UPGRADE_3_ITEM.get(),
                craft(helper, amethyst, diamond, amethyst, diamond, Items.ENDER_EYE, diamond, amethyst, diamond, amethyst));
        expectEquals(helper, "the old recipe (end crystal, chorus fruit, ghast tears)", AIR,
                craft(helper, Items.GHAST_TEAR, Items.CHORUS_FRUIT, Items.GHAST_TEAR, Items.CHORUS_FRUIT, Items.END_CRYSTAL,
                        Items.CHORUS_FRUIT, Items.GHAST_TEAR, Items.CHORUS_FRUIT, Items.GHAST_TEAR));
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void omegaBagNeedsOneNetheriteIngotAndThreeDiamonds(GameTestHelper helper) {
        Item amethyst = Items.AMETHYST_SHARD;
        Item diamond = Items.DIAMOND;
        Item netherite = Items.NETHERITE_INGOT;
        expectEquals(helper, "1 netherite ingot, 3 diamonds", SophisticatedBuilding.OMEGA_RANDOMIZER_BAG_ITEM.get(),
                craft(helper, amethyst, netherite, amethyst, diamond, Items.LEATHER, diamond, amethyst, diamond, amethyst));
        expectEquals(helper, "the old recipe (4 netherite ingots)", AIR,
                craft(helper, amethyst, netherite, amethyst, netherite, Items.LEATHER, netherite, amethyst, netherite, amethyst));
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void diamondBagHasSlotWeights(GameTestHelper helper) {
        WeightedRandomizerBagItem diamondBag = SophisticatedBuilding.DIAMOND_RANDOMIZER_BAG_ITEM.get();
        ItemStack bag = new ItemStack(diamondBag);
        expectEquals(helper, "default weight", 1, diamondBag.getSlotWeight(bag, 0));
        diamondBag.setSlotWeight(bag, 0, 30);
        diamondBag.setSlotWeight(bag, 26, 5);
        diamondBag.setSlotWeight(bag, 27, 9); // the diamond bag has 27 slots
        expectEquals(helper, "slot 0", 30, diamondBag.getSlotWeight(bag, 0));
        expectEquals(helper, "slot 26", 5, diamondBag.getSlotWeight(bag, 26));
        expectEquals(helper, "slot 27 does not exist", 1, diamondBag.getSlotWeight(bag, 27));
        diamondBag.setSlotWeight(bag, 1, 500);
        expectEquals(helper, "weights are capped", 90, diamondBag.getSlotWeight(bag, 1));

        WeightedRandomizerBagItem omegaBag = SophisticatedBuilding.OMEGA_RANDOMIZER_BAG_ITEM.get();
        ItemStack omega = new ItemStack(omegaBag);
        omegaBag.setSlotWeight(omega, 53, 7);
        expectEquals(helper, "omega slot 53", 7, omegaBag.getSlotWeight(omega, 53));
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void defaultsAreTheBalancedPreset(GameTestHelper helper) {
        expectEquals(helper, "preset", "balanced", ServerConfig.preset.preset.getDefault());
        expectEquals(helper, "level 0 reach", 8, CommonConfig.reach.level0.getDefault());
        expectEquals(helper, "level 3 blocks", 2048, CommonConfig.maxBlocksPlacedAtOnce.level3.getDefault());
        expectEquals(helper, "level 0 per axis", 16, CommonConfig.maxBlocksPerAxis.level0.getDefault());
        expectEquals(helper, "level 3 mirror", 128, CommonConfig.maxMirrorRadius.level3.getDefault());
        expectEquals(helper, "durability multiplier", 1.5, ServerConfig.balancedBreaking.durabilityMultiplier.getDefault());
        expectEquals(helper, "exhaustion", 0.01, ServerConfig.balancedBreaking.exhaustionPerBlock.getDefault());
        expectEquals(helper, "min food", 6, ServerConfig.balancedBreaking.minFoodLevel.getDefault());
        expectEquals(helper, "survival replace", true, ServerConfig.survivalReplace.enabled.getDefault());
        helper.succeed();
    }

    /** No config scope: the shipped defaults must let a survival player replace a block. */
    @GameTest(template = EMPTY_STRUCTURE)
    public void survivalReplaceWorksWithoutAnyConfig(GameTestHelper helper) {
        BlockPos rel = new BlockPos(3, 1, 3);
        ServerPlayer player = spawnPlayer(helper, GameType.SURVIVAL);
        try {
            player.getInventory().setItem(0, new ItemStack(Items.DIRT, 4));
            player.getInventory().setItem(4, new ItemStack(Items.IRON_PICKAXE));
            helper.setBlock(rel, Blocks.STONE);

            SophisticatedBuilding.SERVER_BLOCK_PLACER.applyBlockSet(player,
                    set(place(helper.absolutePos(rel), Blocks.DIRT.defaultBlockState())));

            helper.assertBlockPresent(Blocks.DIRT, rel);
            expectEquals(helper, "cobblestone received", 1, count(player, Items.COBBLESTONE));
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }
}
