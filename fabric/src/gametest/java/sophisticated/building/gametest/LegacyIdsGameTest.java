package sophisticated.building.gametest;

import com.mojang.authlib.GameProfile;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.storage.LevelResource;
import sophisticated.building.LegacyIds;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.attachment.AttachmentHandler;
import sophisticated.building.attachment.PowerLevel;
import sophisticated.building.fabric.FabricPlayerData;
import sophisticated.building.platform.Services;
import sophisticated.building.systems.BalancedBreaking;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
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
public class LegacyIdsGameTest implements FabricGameTest {

    private static final List<Supplier<? extends Item>> ITEMS = List.of(SophisticatedBuilding.RANDOMIZER_BAG_ITEM,
            SophisticatedBuilding.GOLDEN_RANDOMIZER_BAG_ITEM, SophisticatedBuilding.DIAMOND_RANDOMIZER_BAG_ITEM,
            SophisticatedBuilding.OMEGA_RANDOMIZER_BAG_ITEM, SophisticatedBuilding.REACH_UPGRADE_1_ITEM, SophisticatedBuilding.REACH_UPGRADE_2_ITEM,
            SophisticatedBuilding.REACH_UPGRADE_3_ITEM, SophisticatedBuilding.COMPRESSED_DIRT, SophisticatedBuilding.COMPRESSED_COBBLESTONE,
            SophisticatedBuilding.COMPRESSED_SAND, SophisticatedBuilding.COMPRESSED_COBBLED_DEEPSLATE, SophisticatedBuilding.BUILDING_UPGRADE_1,
            SophisticatedBuilding.BUILDING_UPGRADE_2, SophisticatedBuilding.BUILDING_UPGRADE_3, SophisticatedBuilding.BUILDING_UPGRADE_4,
            SophisticatedBuilding.BUILDING_UPGRADE_OMEGA);

    //Registry lookups by the old name find the renamed item, every one of them
    @GameTest(template = EMPTY_STRUCTURE)
    public void oldItemIdsResolveToTheNewItems(GameTestHelper helper) {
        for (String old : LegacyIds.OLD_MODIDS) for (Supplier<? extends Item> supplier : ITEMS) {
            Item item = supplier.get();
            String path = BuiltInRegistries.ITEM.getKey(item).getPath();
            expectEquals(helper, "item of the old id " + path, item, BuiltInRegistries.ITEM.get(new ResourceLocation(old, path)));
            expectEquals(helper, "holder of the old id " + path, item, BuiltInRegistries.ITEM.getHolder(ResourceKey.create(Registries.ITEM, new ResourceLocation(old, path))).orElseThrow().value());
            helper.assertTrue(BuiltInRegistries.ITEM.containsKey(new ResourceLocation(old, path)), "the old id " + old + ":" + path + " is unknown");
        }
        helper.succeed();
    }

    //A chest saved by 5.2.0 keeps its content
    @GameTest(template = EMPTY_STRUCTURE)
    public void chestWithOldItemIdsKeepsItsItems(GameTestHelper helper) {
        for (String old : LegacyIds.OLD_MODIDS) {
            chestWithOldItemIds(helper, old);
        }
        helper.succeed();
    }

    private static void chestWithOldItemIds(GameTestHelper helper, String old) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, Blocks.CHEST);
        ChestBlockEntity chest = (ChestBlockEntity) helper.getBlockEntity(pos);
        ListTag items = new ListTag();
        items.add(oldStack(old, 0, "randomizer_bag", 1));
        items.add(oldStack(old, 1, "reach_upgrade2", 1));
        items.add(oldStack(old, 2, "compressed_sand", 16));
        CompoundTag saved = new CompoundTag();
        saved.put("Items", items);

        chest.load(saved);

        expectEquals(helper, old + " slot 0", SophisticatedBuilding.RANDOMIZER_BAG_ITEM.get(), chest.getItem(0).getItem());
        expectEquals(helper, old + " slot 1", SophisticatedBuilding.REACH_UPGRADE_2_ITEM.get(), chest.getItem(1).getItem());
        expectEquals(helper, old + " slot 2", SophisticatedBuilding.COMPRESSED_SAND.get(), chest.getItem(2).getItem());
        expectEquals(helper, old + " slot 2 count", 16, chest.getItem(2).getCount());
    }

    //A player file written by 5.2.0: mod data under the old player tag key, persistent data with old keys
    @GameTest(template = EMPTY_STRUCTURE)
    public void playerSavedByTheOldVersionMigratesAtLogin(GameTestHelper helper) {
        for (String old : LegacyIds.OLD_MODIDS) {
            playerSavedByOldVersion(helper, old);
        }
        helper.succeed();
    }

    private static void playerSavedByOldVersion(GameTestHelper helper, String old) {
        GameProfile profile = new GameProfile(UUID.randomUUID(), "sb-legacy");
        ServerPlayer template = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(), profile);
        CompoundTag saved = template.saveWithoutId(new CompoundTag());
        PowerLevel powerLevel = new PowerLevel();
        powerLevel.setPowerLevel(2);
        CompoundTag data = new CompoundTag();
        data.putLongArray(old + ":balanceCooldown", new long[]{1, 2});
        CompoundTag modTag = new CompoundTag();
        modTag.put("power_level", powerLevel.serializeNBT());
        modTag.put("data", data);
        saved.put(old, modTag);
        writePlayerFile(helper, profile.getId(), saved);

        ServerPlayer player = spawnPlayer(helper, GameType.SURVIVAL, profile);
        // spawnPlayer does not go through the player list on 1.19.x: load the saved file and run the login migration
        // (CommonEvents.onPlayerLoggedIn) here, as placeNewPlayer and the join event do in a real login
        helper.getLevel().getServer().getPlayerList().load(player);
        LegacyIds.renameKeys(Services.PLATFORM.getPersistentData(player));
        BalancedBreaking.dropLegacyData(player);
        try {
            expectEquals(helper, "power level", 2, AttachmentHandler.getPowerLevel(player));
            CompoundTag persistent = Services.PLATFORM.getPersistentData(player);
            //The cooldown of 5.x/6.x is gone after the login (progressive breaking has none), under every key
            GameTestSupport.assertFalse(helper, persistent.contains(BalancedBreaking.LEGACY_DATA_KEY), "the old balance cooldown is still there");
            GameTestSupport.assertFalse(helper, persistent.contains(old + ":balanceCooldown"), "the old balance cooldown key is still there");

            CompoundTag resaved = player.saveWithoutId(new CompoundTag());
            helper.assertTrue(resaved.contains(FabricPlayerData.TAG), "the player is not saved under the new key");
            GameTestSupport.assertFalse(helper, resaved.contains(old), "the player is still saved under the old key");
        } finally {
            removePlayer(player);
        }
    }

    private static CompoundTag oldStack(String old, int slot, String path, int count) {
        CompoundTag stack = new CompoundTag();
        stack.putByte("Slot", (byte) slot);
        stack.putString("id", old + ":" + path);
        stack.putByte("Count", (byte) count);
        return stack;
    }

    private static void writePlayerFile(GameTestHelper helper, UUID uuid, CompoundTag tag) {
        Path directory = helper.getLevel().getServer().getWorldPath(LevelResource.PLAYER_DATA_DIR);
        try {
            Files.createDirectories(directory);
            NbtIo.writeCompressed(tag, directory.resolve(uuid + ".dat").toFile());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
