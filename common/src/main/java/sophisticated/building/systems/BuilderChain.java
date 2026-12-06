package sophisticated.building.systems;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import sophisticated.building.ClientConfig;
import sophisticated.building.ClientEvents;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.SophisticatedBuildingClient;
import sophisticated.building.attachment.AttachmentHandler;
import sophisticated.building.buildmode.BuildParams;
import sophisticated.building.buildmode.BuildModeEnum;
import sophisticated.building.buildmode.ModeOptions;
import sophisticated.building.client.ClientBreakCountdown;
import sophisticated.building.client.ClientBreakProgress;
import sophisticated.building.network.message.CancelBreakPacket;
import sophisticated.building.compatibility.CompatHelper;
import sophisticated.building.item.AbstractRandomizerBagItem;
import sophisticated.building.network.message.BuildRequestPacket;
import sophisticated.building.utilities.BlockEntry;
import sophisticated.building.utilities.BlockSet;
import sophisticated.building.utilities.BlockUtilities;
import sophisticated.building.utilities.BreakToolHelper;
import sophisticated.building.utilities.ClientBlockUtilities;
import sophisticated.building.utilities.ReplaceRules;
import sophisticated.building.utilities.SurvivalHelper;
import sophisticated.building.platform.Services;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

// Receives block placed events, then finds additional blocks we want to place through various systems,
// and then sends them to the server to be placed
// Uses chain of responsibility pattern
public class BuilderChain {

    private final BlockSet blocks = new BlockSet().limitedToClientMax();
    private net.minecraft.world.item.Item previousHeldItem;
    //The randomizer bag picks of the preview and the build (BagPicks); a new one after each build
    private long bagSeed = ThreadLocalRandom.current().nextLong();
    //The positions after mode and modifiers, before the world filters, which the server checks its own computation against
    private int requestCount;
    private int requestHash;
    private int soundTime = 0;
    private BlockEntry startPosForPlacing;
    private BlockPos startPosForBreaking;
    private BlockHitResult lookingAtNear;
    //Can be near or far depending on abilities
    //Only updated when we are in IDLE state
    private BlockHitResult lookingAt;
    
    // Caching for performance optimization
    private Vec3 lastPlayerPos;
    private Vec3 lastPlayerLook;
    private int ticksSinceLastFullUpdate = 0;
    private static final int MIN_TICKS_BETWEEN_UPDATES = 1; // Update at most every N ticks when idle
    private boolean forceUpdate = true;

    public enum BuildingState {
        IDLE,
        PLACING,
        BREAKING
    }

    //What we are currently doing
    private BuildingState buildingState = BuildingState.IDLE;

    public enum AbilitiesState {
        CAN_PLACE_AND_BREAK,
        CAN_BREAK,
        NONE
    }

    //Whether we can place or break blocks, determined by what we are looking at and what we are holding
    private AbilitiesState abilitiesState = AbilitiesState.CAN_PLACE_AND_BREAK;

    //Survival break plan for the current tick's blocks (null when not breaking, or in creative)
    @Nullable
    private BreakToolHelper.BreakPlan lastBreakPlan;

    public void onRightClick() {
        forceUpdate = true;
        blocks.markChanged();
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        ClientLevel world = mc.level;
        if (player == null || world == null) return;

        if (ClientBlockUtilities.determineIfLookingAtInteractiveObject(mc, world) && !player.isShiftKeyDown()) {
            cancel();
            return;
        }

        if (abilitiesState != AbilitiesState.CAN_PLACE_AND_BREAK || buildingState == BuildingState.BREAKING) {
            cancel();
            return;
        }

        if (buildingState == BuildingState.IDLE) {
            buildingState = BuildingState.PLACING;
        }

        BuildModeEnum buildMode = SophisticatedBuildingClient.BUILD_MODES.getBuildMode();

        //Find out if we should place blocks now
        if (buildMode.instance.onClick(blocks)) {
            buildingState = BuildingState.IDLE;

            if (!blocks.isEmpty()) {
                //Vanilla places the first block itself; nothing to send if that is the only one
                blocks.skipFirst = vanillaHandlesFirst(buildMode);
                if (!blocks.hasUnskippedEntries()) return;
                if (!hasAllClicks(player, buildMode)) return;

                //Survival replace: the server first mines the blocks in the way, so the appear animation waits for it
                Set<BlockPos> minedPositions = new HashSet<>();
                if (!player.isCreative() && SophisticatedBuildingClient.BUILD_SETTINGS.isQuickReplacing()) {
                    for (BlockEntry entry : findMinedEntries()) minedPositions.add(entry.blockPos);
                }
                if (minedPositions.isEmpty()) {
                    SophisticatedBuildingClient.BLOCK_PREVIEWS.onBlocksPlaced(blocks);
                } else {
                    ClientBreakCountdown.addPendingPlacement(new BlockSet(blocks), minedPositions);
                }
                ClientBlockUtilities.playSoundIfFurtherThanNormal(player, blocks.getLastBlockEntry(), false);
                player.swing(InteractionHand.MAIN_HAND);

                int delay = blocks.size() > 1 ? Math.min(ClientConfig.visuals.appearAnimationLength.get(), ServerBlockPlacer.MAX_APPLY_DELAY_TICKS) : 0;
                Services.NETWORK.sendToServer(request(player, false, delay));
                bagSeed = ThreadLocalRandom.current().nextLong();
            }
        }
    }

    public void onLeftClick() {
        forceUpdate = true;
        blocks.markChanged();

        if (abilitiesState == AbilitiesState.NONE || buildingState == BuildingState.PLACING) {
            cancel();
            return;
        }

        //A break job runs (ClientBreakProgress): the break key stops it instead of starting another
        if (ClientBreakProgress.isRunning() && buildingState == BuildingState.IDLE) {
            Services.NETWORK.sendToServer(new CancelBreakPacket());
            return;
        }

        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        if (!AttachmentHandler.canBreakFar(player)) return;

        if (buildingState == BuildingState.IDLE){
            buildingState = BuildingState.BREAKING;

            //Use new start position for breaking, because we assumed the player was gonna place
            blocks.setStartPos(new BlockEntry(startPosForBreaking));
            SophisticatedBuildingClient.BUILD_MODIFIERS.findCoordinates(blocks, AttachmentHandler.getMaxBlocksPerAxis(player, false));
            rememberRequestPositions();
            SophisticatedBuildingClient.BUILDER_FILTER.filterOnCoordinates(blocks, player);
            findExistingBlockStates(player.level);
            SophisticatedBuildingClient.BUILDER_FILTER.filterOnExistingBlockStates(blocks, player);
        }

        BuildModeEnum buildMode = SophisticatedBuildingClient.BUILD_MODES.getBuildMode();

        //Find out if we should break blocks now
        if (buildMode.instance.onClick(blocks)) {
            buildingState = BuildingState.IDLE;

            if (!blocks.isEmpty()) {
                //Vanilla mines the first block itself; nothing to send if that is the only one.
                //Set for this send before anything reads it (setStartPos/clear never reset it).
                blocks.skipFirst = vanillaHandlesFirst(buildMode);
                if (!blocks.hasUnskippedEntries()) return;
                if (!hasAllClicks(player, buildMode)) return;

                if (!player.isCreative()) {
                    BlockPos skipPos = blocks.skipFirst ? blocks.firstPos : null;

                    //The set may have changed since the last onTick plan; re-plan against the final set.
                    lastBreakPlan = BreakToolHelper.planClient(player, blocks, skipPos);
                    int invalidCount = countInvalid(blocks);
                    int validCount = 0;
                    for (BlockEntry entry : blocks) {
                        if (entry.invalid) continue;
                        if (blocks.isSkipped(entry)) continue;
                        validCount++;
                    }
                    if (validCount <= 0) {
                        SophisticatedBuilding.logTranslate(player, "", "effortlessbuildingexpanded.message.survival_break_nothing", "", true);
                        cancel();
                        return;
                    }
                    if (invalidCount > 0) {
                        SophisticatedBuilding.logTranslate(player, invalidCount + " ", "effortlessbuildingexpanded.message.survival_break_partial", "", true);
                    }
                }

                ClientBlockUtilities.playSoundIfFurtherThanNormal(player, blocks.getLastBlockEntry(), true);
                player.swing(InteractionHand.MAIN_HAND);

                if (player.isCreative()) {
                    // Creative breaking is instant server-side; keep the immediate dissolve animation.
                    SophisticatedBuildingClient.BLOCK_PREVIEWS.onBlocksBroken(blocks);
                } else {
                    // Survival breaking is delayed server-side; defer the dissolve animation until
                    // the matching BreakCountdownPacket's countdown reaches 0 (T-S10). The red
                    // selection outline stays visible on these blocks via BlockPreviews' "pending"
                    // cluster in the meantime.
                    ClientBreakCountdown.addPending(new BlockSet(blocks));
                }

                Services.NETWORK.sendToServer(request(player, true, 0));
            }
        }
    }

    private void rememberRequestPositions() {
        requestCount = blocks.size();
        requestHash = BuildRequests.positionHash(blocks.keySet());
    }

    //A multi-click mode whose last click found no position (looking at the sky): the server would refuse the request
    private boolean hasAllClicks(Player player, BuildModeEnum buildMode) {
        return currentParams(player).anchors().size() == BuildRequests.anchorCount(buildMode);
    }

    //What the server needs to compute this build itself (BuildRequests)
    private BuildRequestPacket request(Player player, boolean breaking, int delay) {
        return new BuildRequestPacket(breaking, blocks.skipFirst, SophisticatedBuildingClient.BUILD_SETTINGS.shouldProtectTileEntities(),
                currentParams(player), player.inventory.selected, bagSeed, delay, requestCount, requestHash);
    }

    //Vanilla places or mines the first block itself only in Disable mode without Quick Replace (the server cancels it
    //otherwise), so only then the server must skip it
    private static boolean vanillaHandlesFirst(BuildModeEnum buildMode) {
        return ReplaceRules.vanillaHandlesFirst(buildMode == BuildModeEnum.DISABLED,
                SophisticatedBuildingClient.BUILD_SETTINGS.isQuickReplacing());
    }

    private static int countInvalid(BlockSet blocks) {
        int count = 0;
        for (BlockEntry entry : blocks) {
            if (entry.invalid) count++;
        }
        return count;
    }

    public void onTick() {
        // Tick the BlockSet cooldown for rate-limited logging
        BlockSet.ClientSide.tickCooldown();

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        ClientLevel world = mc.level;

        //Same inputs as the last computation and nothing changed in the world: the preview is still right
        long timingStart = PREVIEW_TIMING ? System.nanoTime() : 0;
        if (ClientConfig.performance.enableUpdateThrottling.get() && !forceUpdate
                && !previewCache.shouldRecompute(previewInputs(mc, player)) && (++worldCheckTicks % WORLD_CHECK_INTERVAL != 0 || !worldChanged(world))) {
            if (PREVIEW_TIMING) logTiming(System.nanoTime() - timingStart, false);
            return;
        }
        blocks.markChanged();
        try {
            computePreview(mc, player, world);
        } finally {
            if (PREVIEW_TIMING) logTiming(System.nanoTime() - timingStart, true);
        }
    }

    //Dev measurement: -Deffortlessbuildingexpanded.previewTiming=true logs the tick time of the preview every 100 ticks
    private static final boolean PREVIEW_TIMING = Boolean.getBoolean("effortlessbuildingexpanded.previewTiming");
    private long timingTotal;
    private long timingRecomputeTotal;
    private int timingTicks;
    private int timingRecomputes;

    private void logTiming(long nanos, boolean recomputed) {
        timingTotal += nanos;
        timingTicks++;
        if (recomputed) {
            timingRecomputeTotal += nanos;
            timingRecomputes++;
        }
        if (timingTicks >= 100) {
            SophisticatedBuilding.logger.info("Preview timing: {} blocks, avg {} us/tick over {} ticks, {} recomputes (avg {} us each)",
                    blocks.size(), timingTotal / timingTicks / 1000, timingTicks, timingRecomputes,
                    timingRecomputes == 0 ? 0 : timingRecomputeTotal / timingRecomputes / 1000);
            timingTotal = 0;
            timingRecomputeTotal = 0;
            timingTicks = 0;
            timingRecomputes = 0;
        }
    }

    private final PreviewCache previewCache = new PreviewCache();
    //Scanning every previewed block for changes costs about as much as the inputs, so it runs every few ticks
    private static final int WORLD_CHECK_INTERVAL = 5;
    private int worldCheckTicks;

    //Everything the preview is computed from (compared with equals); inventory counts are rechecked by PreviewCache's age
    private Object[] previewInputs(Minecraft mc, Player player) {
        ItemStack held = player.getItemInHand(InteractionHand.MAIN_HAND);
        ItemStack offHand = player.getItemInHand(InteractionHand.OFF_HAND);
        HitResult hit = mc.hitResult;
        ArrayList<Object> options = new ArrayList<Object>();
        for (sophisticated.building.buildmode.ModeOptions.OptionEnum option : sophisticated.building.buildmode.ModeOptions.OptionEnum.values()) {
            options.add(sophisticated.building.buildmode.ModeOptions.getOptionSetting(option));
        }
        sophisticated.building.systems.BuildSettings settings = SophisticatedBuildingClient.BUILD_SETTINGS;
        return new Object[]{
                player.position(), player.getLookAngle(), player.isCreative(), player.isShiftKeyDown(),
                hit == null ? null : hit.getType(),
                hit instanceof BlockHitResult ? ((BlockHitResult) hit).getBlockPos() : null,
                hit instanceof BlockHitResult ? ((BlockHitResult) hit).getDirection() : null,
                hit == null ? null : hit.getLocation(),
                held.getItem(), held.getCount(), held.getTag(),
                offHand.getItem(), offHand.getCount(), offHand.getTag(),
                SophisticatedBuildingClient.BUILD_MODES.getBuildMode(), buildingState, options,
                settings.getReplaceMode(), settings.shouldProtectTileEntities(),
                SophisticatedBuildingClient.BUILD_MODIFIERS.serializeNBT()
        };
    }

    //A block in the preview changed in the world since it was computed
    private boolean worldChanged(Level world) {
        for (BlockEntry blockEntry : blocks) {
            if (blockEntry.existingBlockState != null && world.getBlockState(blockEntry.blockPos) != blockEntry.existingBlockState) return true;
        }
        return false;
    }

    private void computePreview(Minecraft mc, Player player, Level world) {

        forceUpdate = false;
        // Check if we need a full update based on player movement/look changes
        Vec3 currentPos = player.position();
        Vec3 currentLook = player.getLookAngle();
        
        boolean playerMoved = lastPlayerPos == null || 
            currentPos.distanceToSqr(lastPlayerPos) > 0.001 ||
            currentLook.distanceToSqr(lastPlayerLook) > 0.0001;
        
        ticksSinceLastFullUpdate++;
        
        // Skip expensive calculations if player hasn't moved much and we're idle
        // This can be disabled via config if users experience update issues
        boolean throttlingEnabled = ClientConfig.performance.enableUpdateThrottling.get();
        if (throttlingEnabled && !forceUpdate && !playerMoved && buildingState == BuildingState.IDLE && 
            ticksSinceLastFullUpdate < MIN_TICKS_BETWEEN_UPDATES) {
            return;
        }

        HashSet<BlockPos> previousCoordinates = blocks.getCoordinates(); //already a copy
        blocks.clear();
        startPosForPlacing = null;
        startPosForBreaking = null;
        lookingAtNear = null;

        abilitiesState = determineAbilities(mc, player, world);
        if (abilitiesState == AbilitiesState.NONE) {
            lastPlayerPos = currentPos;
            lastPlayerLook = currentLook;
            return;
        }

        BuildModeEnum buildMode = SophisticatedBuildingClient.BUILD_MODES.getBuildMode();

        if (buildingState == BuildingState.IDLE) {
            //Find start position
            BlockEntry startEntry = findStartPosition(player, buildMode);
            if (startEntry != null) {
                blocks.setStartPos(startEntry);
            } else {
                //We aren't placing or breaking blocks, and we have no start position
                abilitiesState = AbilitiesState.NONE;
                return;
            }
        }

        SophisticatedBuildingClient.BUILD_MODES.findCoordinates(blocks, player);
        SophisticatedBuildingClient.BUILD_MODIFIERS.findCoordinates(blocks, AttachmentHandler.getMaxBlocksPerAxis(player, false));
        rememberRequestPositions();
        SophisticatedBuildingClient.BUILDER_FILTER.filterOnCoordinates(blocks, player);

        //Vanilla alone handles a single block in Disable mode (with Quick Replace the mod replaces it instead)
        boolean vanillaHandlesFirst = vanillaHandlesFirst(buildMode);
        if (vanillaHandlesFirst && blocks.size() <= 1) {
            abilitiesState = AbilitiesState.NONE;
            return;
        }

        findExistingBlockStates(world);
        SophisticatedBuildingClient.BUILDER_FILTER.filterOnExistingBlockStates(blocks, player);

        if (getPretendBuildingState() == BuildingState.BREAKING && !player.isCreative()) {
            BlockPos skipPos = vanillaHandlesFirst ? blocks.firstPos : null;
            lastBreakPlan = BreakToolHelper.planClient(player, blocks, skipPos);
        } else {
            lastBreakPlan = null;
        }

        ItemStack heldItem = player.getItemInHand(InteractionHand.MAIN_HAND);
        findNewBlockStates(player, heldItem); //includes filtering on new blockstates

        //Check if any changes are made
        if (previousHeldItem != heldItem.getItem() || !previousCoordinates.equals(blocks.keySet())) {
            onBlocksChanged(player);
        }

        previousHeldItem = heldItem.getItem();
        
        // Update cache tracking
        lastPlayerPos = currentPos;
        lastPlayerLook = currentLook;
        ticksSinceLastFullUpdate = 0;
        forceUpdate = false;
    }
    
    // Call this when something changes that requires a full recalculation
    public void requestUpdate() {
        forceUpdate = true;
    }

    //Whether we can place or break blocks, determined by what we are looking at and what we are holding
    private AbilitiesState determineAbilities(Minecraft mc, Player player, Level world) {

        HitResult hitResult = Minecraft.getInstance().hitResult;
        if (hitResult != null && hitResult.getType() == HitResult.Type.BLOCK) {
            lookingAtNear = (BlockHitResult) hitResult;
        }

        ItemStack itemStack = player.getItemInHand(InteractionHand.MAIN_HAND);
        boolean blockInHand = CompatHelper.isItemBlockProxy(itemStack);
        boolean lookingAtInteractiveObject = ClientBlockUtilities.determineIfLookingAtInteractiveObject(mc, world);
        boolean isShiftKeyDown = player.isShiftKeyDown();

        if (lookingAtInteractiveObject && !isShiftKeyDown)
            return AbilitiesState.NONE;

        if (!blockInHand)
            return AbilitiesState.CAN_BREAK;

        return AbilitiesState.CAN_PLACE_AND_BREAK;
    }

    private BlockEntry findStartPosition(Player player, BuildModeEnum buildMode) {

        int maxReach = AttachmentHandler.getPlacementReach(player, false);

        //Determine if we should look far or nearby
        boolean shouldLookAtNear = buildMode == BuildModeEnum.DISABLED || maxReach < 3;
        if (shouldLookAtNear) {
            lookingAt = lookingAtNear;
        } else {
            lookingAt = ClientBlockUtilities.getLookingAtFar(player);
        }
        if (lookingAt == null || lookingAt.getType() == HitResult.Type.MISS) return null;

        BlockPos startPos = lookingAt.getBlockPos();

        //Check if out of reach
        if (!shouldLookAtNear && player.blockPosition().distSqr(startPos) > maxReach * maxReach) return null;

        startPosForBreaking = startPos;

        if (abilitiesState == AbilitiesState.CAN_PLACE_AND_BREAK) {
            //Calculate start position for placing

            //Offset in direction of sidehit if not quickreplace and not replaceable
            boolean shouldOffsetStartPosition = SophisticatedBuildingClient.BUILD_SETTINGS.shouldOffsetStartPosition();
            boolean replaceable = player.level.getBlockState(startPos).getMaterial().isReplaceable();
            boolean becomesDoubleSlab = SurvivalHelper.doesBecomeDoubleSlab(player, startPos);
            if (!shouldOffsetStartPosition && !replaceable && !becomesDoubleSlab) {
                startPos = startPos.relative(lookingAt.getDirection());
            }

        } else {
            //We can only break

            //Do not break far if we are not allowed to
            if (!shouldLookAtNear && !AttachmentHandler.canBreakFar(player)) return null;
        }

        BlockEntry blockEntry = new BlockEntry(startPos);
        startPosForPlacing = blockEntry;
        return blockEntry;
    }

    private void findExistingBlockStates(Level world) {
        for (BlockEntry blockEntry : blocks) {
            blockEntry.existingBlockState = world.getBlockState(blockEntry.blockPos);
        }
    }

    private void findNewBlockStates(Player player, ItemStack heldItem) {
        if (buildingState == BuildingState.BREAKING) return;

        BuildParams params = currentParams(player);

        //Keep track of itemstack usage
        SophisticatedBuildingClient.ITEM_USAGE_TRACKER.initialize();

        Map<BlockPos, ItemStack> bagPicks = heldItem.getItem() instanceof AbstractRandomizerBagItem
                ? ((AbstractRandomizerBagItem) heldItem.getItem()).pickForPositions(heldItem, blocks.keySet(), bagSeed, player) : null;

        Iterator<java.util.Map.Entry<BlockPos, BlockEntry>> iter = blocks.entrySet().iterator();
        while (iter.hasNext()) {
            BlockEntry blockEntry = iter.next().getValue();

            //Determine itemstack: the held block, or the bag's pick for this position
            ItemStack itemStack = determineItemStack(heldItem, bagPicks, blockEntry.blockPos);
            if (itemStack == null || itemStack.isEmpty()) {
                iter.remove();
                continue;
            }

            //Find new blockstate
            blockEntry.invalid = false;
            blockEntry.setItemAndFindNewBlockState(itemStack, player.level, player, params.facing(), params.face(), params.hit());

            //Filter on new blockstate
            if (SophisticatedBuildingClient.BUILDER_FILTER.filterOnNewBlockState(blockEntry, player)) {
                iter.remove();
                continue;
            }

            //No placeable state (e.g. getStateForPlacement failed): keep it invalid and uncounted
            if (blockEntry.newBlockState == null) {
                blockEntry.invalid = true;
            }
        }

        if (!player.isCreative()) {
            //Survival places the same block only as a merge (slab to double slab, one more candle...), the server skips the rest
            for (BlockEntry blockEntry : blocks) {
                if (blockEntry.invalid || blockEntry.newBlockState == null) continue;
                if (!BlockUtilities.needsMining(blockEntry.existingBlockState)) continue;
                if (!blockEntry.existingBlockState.is(blockEntry.newBlockState.getBlock())) continue;
                if (!BlockUtilities.isOneStepMerge(blockEntry.existingBlockState, blockEntry.newBlockState)) blockEntry.invalid = true;
            }

            //Survival replace: blocks in the way get mined; the ones no available tool can mine are marked invalid
            if (SophisticatedBuildingClient.BUILD_SETTINGS.isQuickReplacing()) {
                BreakToolHelper.planClient(player, findMinedEntries(), null);
            }
        }

        //Increase itemstack usage if not filtered out or invalid
        //Mark invalid if the player does not have enough of that item
        for (BlockEntry blockEntry : blocks) {
            if (blockEntry.invalid) continue;
            blockEntry.invalid = !SophisticatedBuildingClient.ITEM_USAGE_TRACKER.increaseUsageCount(blockEntry.item,
                    BlockUtilities.placementCost(blockEntry.existingBlockState, blockEntry.newBlockState), player);
        }

        SophisticatedBuildingClient.ITEM_USAGE_TRACKER.calculateMissingItems(player);
    }

    //Valid entries that would replace a block that has to be mined first (merges into the same block are not mined)
    private List<BlockEntry> findMinedEntries() {
        List<BlockEntry> mined = new ArrayList<>();
        for (BlockEntry blockEntry : blocks) {
            if (blockEntry.invalid || blockEntry.newBlockState == null) continue;
            if (!BlockUtilities.needsMining(blockEntry.existingBlockState)) continue;
            if (blockEntry.existingBlockState.is(blockEntry.newBlockState.getBlock())) continue;
            mined.add(blockEntry);
        }
        return mined;
    }

    //What the player did for the current build: the mode with its options, the anchors of the last preview (the start
    //block when the mode has none), the facing, the face and hit position of the first click, and the replace mode
    private BuildParams currentParams(Player player) {
        BuildModeEnum mode = SophisticatedBuildingClient.BUILD_MODES.getBuildMode();
        List<BlockPos> anchors = mode.instance.getAnchors();
        if (anchors.isEmpty()) anchors = blocks.firstPos == null ? Collections.<BlockPos>emptyList() : Collections.singletonList(blocks.firstPos);
        Vec3 hit = lookingAt.getLocation().subtract(Vec3.atLowerCornerOf(lookingAt.getBlockPos()));
        return new BuildParams(mode, ModeOptions.current(), anchors, player.getDirection(), lookingAt.getDirection(), hit,
                SophisticatedBuildingClient.BUILD_SETTINGS.getReplaceMode());
    }

    @Nullable
    private static ItemStack determineItemStack(ItemStack heldItem, @Nullable Map<BlockPos, ItemStack> bagPicks, BlockPos blockPos) {
        if (heldItem.getItem() instanceof BlockItem) return heldItem;
        return bagPicks == null ? null : bagPicks.get(blockPos);
    }

    private void onBlocksChanged(Player player) {

        //Play sound (max once every tick)
        if (blocks.size() > 1 && soundTime < ClientEvents.ticksInGame) {
            soundTime = ClientEvents.ticksInGame;

            if (blocks.getLastBlockEntry() != null && blocks.getLastBlockEntry().newBlockState != null) {
                BlockState lastBlockState = blocks.getLastBlockEntry().newBlockState;
                SoundType soundType = Services.BLOCK_EVENTS.getSoundType(lastBlockState, player.level, blocks.lastPos, player);
                SoundEvent soundEvent = buildingState == BuildingState.BREAKING ? soundType.getBreakSound() : soundType.getPlaceSound();
                player.level.playSound(player, player.blockPosition(), soundEvent, SoundSource.BLOCKS, 0.3f, 0.8f);
            }
        }
    }

    public void cancel() {
        forceUpdate = true;
        if (buildingState == BuildingState.IDLE) return;
        buildingState = BuildingState.IDLE;
        SophisticatedBuildingClient.BUILD_MODES.onCancel();
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            player.playSound(SoundEvents.UI_TOAST_OUT, 4, 1);
        }
    }

    public BlockSet getBlocks() {
        return blocks;
    }

    public BuildingState getBuildingState() {
        return buildingState;
    }

    public AbilitiesState getAbilitiesState() {
        return abilitiesState;
    }

    public BuildingState getPretendBuildingState() {
        if (buildingState != BuildingState.IDLE) return buildingState;
        if (abilitiesState == AbilitiesState.CAN_PLACE_AND_BREAK) return BuildingState.PLACING;
        if (abilitiesState == AbilitiesState.CAN_BREAK) return BuildingState.BREAKING;
        return BuildingState.IDLE;
    }

    public BlockEntry getStartPosForPlacing() {
        return startPosForPlacing;
    }

    public BlockPos getStartPosForBreaking() {
        return startPosForBreaking;
    }

    public BlockEntry getStartPos() {
        if (getPretendBuildingState() == BuildingState.BREAKING) return new BlockEntry(getStartPosForBreaking());
        return getStartPosForPlacing();
    }

    public BlockHitResult getLookingAtNear() {
        return lookingAtNear;
    }

    @Nullable
    public BreakToolHelper.BreakPlan getBreakPlan() {
        return lastBreakPlan;
    }
}

