package sophisticated.building.gametest;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import sophisticated.building.LegacyIds;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.attachment.AttachmentHandler;
import sophisticated.building.attachment.PowerLevel;
import sophisticated.building.fabric.FabricPlayerData;
import sophisticated.building.platform.Services;
import sophisticated.building.smoketest.servertest.ServerTest;
import sophisticated.building.smoketest.servertest.ServerTestHelper;
import sophisticated.building.systems.BalancedBreaking;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

import static sophisticated.building.gametest.GameTestSupport.*;

/**
 * Worlds of the old mod id (Sophisticated Building up to 5.2.0) load with the new one: items saved as
 * {@code sophisticatedbuilding:<item>} come back as the renamed items, and a player saved by 5.2.0 gets back its power
 * level and persistent data under the new keys when it logs in.
 */
public class LegacyIdsGameTest {

    private static final List<Supplier<? extends Item>> ITEMS = Arrays.asList(SophisticatedBuilding.RANDOMIZER_BAG_ITEM,
            SophisticatedBuilding.GOLDEN_RANDOMIZER_BAG_ITEM, SophisticatedBuilding.DIAMOND_RANDOMIZER_BAG_ITEM,
            SophisticatedBuilding.OMEGA_RANDOMIZER_BAG_ITEM, SophisticatedBuilding.REACH_UPGRADE_1_ITEM, SophisticatedBuilding.REACH_UPGRADE_2_ITEM,
            SophisticatedBuilding.REACH_UPGRADE_3_ITEM, SophisticatedBuilding.COMPRESSED_DIRT, SophisticatedBuilding.COMPRESSED_COBBLESTONE,
            SophisticatedBuilding.COMPRESSED_SAND, SophisticatedBuilding.COMPRESSED_COBBLED_DEEPSLATE, SophisticatedBuilding.BUILDING_UPGRADE_1,
            SophisticatedBuilding.BUILDING_UPGRADE_2, SophisticatedBuilding.BUILDING_UPGRADE_3, SophisticatedBuilding.BUILDING_UPGRADE_4,
            SophisticatedBuilding.BUILDING_UPGRADE_OMEGA);

    //Registry lookups by the old name find the renamed item, every one of them
    @ServerTest(batch = "legacy_ids")
    public void oldItemIdsResolveToTheNewItems(ServerTestHelper helper) {
        for (Supplier<? extends Item> supplier : ITEMS) {
            Item item = supplier.get();
            String path = Registry.ITEM.getKey(item).getPath();
            expectEquals(helper, "item of the old id " + path, item, Registry.ITEM.get(LegacyIds.oldId(path)));
            ResourceKey<Item> oldKey = ResourceKey.create(Registry.ITEM_REGISTRY, LegacyIds.oldId(path));
            expectEquals(helper, "item of the old key " + path, item, Registry.ITEM.get(oldKey));
            // Not containsKey: NoSuchMethodError on DefaultedRegistry in this dev runtime (1.16.5)
            assertTrue(Registry.ITEM.getOptional(LegacyIds.oldId(path)).isPresent(), "the old id " + path + " is unknown");
        }
        helper.succeed();
    }

    //A chest saved by 5.2.0 keeps its content
    @ServerTest(batch = "legacy_ids")
    public void chestWithOldItemIdsKeepsItsItems(ServerTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, Blocks.CHEST);
        ChestBlockEntity chest = (ChestBlockEntity) helper.getBlockEntity(pos);
        ListTag items = new ListTag();
        items.add(oldStack(0, "randomizer_bag", 1));
        items.add(oldStack(1, "reach_upgrade2", 1));
        items.add(oldStack(2, "compressed_sand", 16));
        CompoundTag saved = new CompoundTag();
        saved.put("Items", items);

        chest.load(helper.getBlockState(pos), saved);

        expectEquals(helper, "slot 0", SophisticatedBuilding.RANDOMIZER_BAG_ITEM.get(), chest.getItem(0).getItem());
        expectEquals(helper, "slot 1", SophisticatedBuilding.REACH_UPGRADE_2_ITEM.get(), chest.getItem(1).getItem());
        expectEquals(helper, "slot 2", SophisticatedBuilding.COMPRESSED_SAND.get(), chest.getItem(2).getItem());
        expectEquals(helper, "slot 2 count", 16, chest.getItem(2).getCount());
        helper.succeed();
    }

    //A player saved by 5.2.0: mod data under the old player tag key, persistent data with old keys
    @ServerTest(batch = "legacy_ids")
    public void playerSavedByTheOldVersionMigratesAtLogin(ServerTestHelper helper) {
        GameProfile profile = new GameProfile(UUID.randomUUID(), "sb-legacy");
        CompoundTag saved = newPlayer(helper.getLevel(), profile).saveWithoutId(new CompoundTag());
        PowerLevel powerLevel = new PowerLevel();
        powerLevel.setPowerLevel(2);
        CompoundTag data = new CompoundTag();
        data.putLongArray(LegacyIds.OLD_MODID + ":balanceCooldown", new long[]{1, 2});
        CompoundTag modTag = new CompoundTag();
        modTag.put("power_level", powerLevel.serializeNBT());
        modTag.put("data", data);
        saved.put(LegacyIds.OLD_MODID, modTag);

        ServerPlayer player = newPlayer(helper.getLevel(), profile);
        //What the server does with the saved player file, then what the login does (CommonEvents.onPlayerLoggedIn)
        player.load(saved);
        LegacyIds.renameKeys(Services.PLATFORM.getPersistentData(player));

        expectEquals(helper, "power level", 2, AttachmentHandler.getPowerLevel(player));
        CompoundTag persistent = Services.PLATFORM.getPersistentData(player);
        expectEquals(helper, "balance cooldown under the new key", "[1, 2]", Arrays.toString(persistent.getLongArray(BalancedBreaking.DATA_KEY)));
        assertTrue(!persistent.contains(LegacyIds.OLD_MODID + ":balanceCooldown"), "the old balance cooldown key is still there");

        CompoundTag resaved = player.saveWithoutId(new CompoundTag());
        assertTrue(resaved.contains(FabricPlayerData.TAG), "the player is not saved under the new key");
        assertTrue(!resaved.contains(LegacyIds.OLD_MODID), "the player is still saved under the old key");
        helper.succeed();
    }

    /** A player object that is not in the world. */
    private static ServerPlayer newPlayer(ServerLevel level, GameProfile profile) {
        return new ServerPlayer(level.getServer(), level, profile, new ServerPlayerGameMode(level));
    }

    private static CompoundTag oldStack(int slot, String path, int count) {
        CompoundTag stack = new CompoundTag();
        stack.putByte("Slot", (byte) slot);
        stack.putString("id", LegacyIds.OLD_MODID + ":" + path);
        stack.putByte("Count", (byte) count);
        return stack;
    }
}
