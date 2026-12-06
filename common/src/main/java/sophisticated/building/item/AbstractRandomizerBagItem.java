package sophisticated.building.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.inventory.IItemHandler;
import sophisticated.building.systems.ServerBuildState;
import sophisticated.building.utilities.BlockEntry;
import sophisticated.building.utilities.BlockSet;
import sophisticated.building.utilities.InventoryHelper;
import sophisticated.building.platform.Services;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Collection;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ThreadLocalRandom;

@ParametersAreNonnullByDefault
public abstract class AbstractRandomizerBagItem extends Item {

	// High-quality random generator for fresh picks - better distribution than Random
	private static final SplittableRandom HIGH_QUALITY_RANDOM = new SplittableRandom();

	public AbstractRandomizerBagItem() {
		super(new Item.Properties().stacksTo(1).tab(SophisticatedBuilding.CREATIVE_TAB));
	}

	public abstract int getInventorySize();

	public abstract MenuProvider getContainerProvider(ItemStack item);

	/**
	 * Get the inventory of a randomizer bag, backed by its {@code Items} tag (see
	 * {@link sophisticated.building.platform.services.IPlatformHelper#getBagInventory}).
	 */
	@Nullable
	public IItemHandler getBagInventory(ItemStack bag) {
		if (bag.isEmpty() || bag.getItem() != this) {
			return null;
		}
		return Services.PLATFORM.getBagInventory(bag, getInventorySize());
	}

	/**
	 * Get all unique block types (templates) in the bag.
	 */
	public List<ItemStack> getTemplates(IItemHandler bagInventory) {
		List<ItemStack> templates = new ArrayList<>();
		if (bagInventory == null) return templates;
		
		for (int i = 0; i < bagInventory.getSlots(); i++) {
			ItemStack stack = bagInventory.getStackInSlot(i);
			if (!stack.isEmpty()) {
				templates.add(stack.copy());
			}
		}
		return templates;
	}

	/**
	 * Pick a random template from the bag (equal weight for each slot).
	 * Returns a fresh random template; uses weighted selection for bags with slot weights.
	 */
	public ItemStack pickRandomTemplateFresh(IItemHandler bagInventory, @Nullable Player player) {
		if (bagInventory == null) return ItemStack.EMPTY;

		// Build list of non-empty slots that player has in inventory
		List<Integer> slots = new ArrayList<>();
		for (int i = 0; i < bagInventory.getSlots(); i++) {
			ItemStack stack = bagInventory.getStackInSlot(i);
			if (!stack.isEmpty()) {
				// Only include if player has this item (or player is null/creative)
				if (player == null || player.isCreative() || 
					InventoryHelper.findTotalItemsInInventory(player, stack.getItem()) > 0) {
					slots.add(i);
				}
			}
		}

		if (slots.isEmpty()) return ItemStack.EMPTY;

		// Use weighted selection for bags with slot weights
		if (this instanceof WeightedRandomizerBagItem && player != null) {
			ItemStack bagStack = player.getItemInHand(InteractionHand.MAIN_HAND);
			if (bagStack.getItem() instanceof WeightedRandomizerBagItem) { WeightedRandomizerBagItem omegaBag = (WeightedRandomizerBagItem) bagStack.getItem();
				int selectedSlot = pickWeightedSlot(slots, omegaBag, bagStack);
				return bagInventory.getStackInSlot(selectedSlot).copy();
			}
		}

		// Default: equal weight random selection using high-quality random
		int randomIndex = HIGH_QUALITY_RANDOM.nextInt(slots.size());
		return bagInventory.getStackInSlot(slots.get(randomIndex)).copy();
	}

	/**
	 * The template each position gets for a build with this bag ({@link BagPicks}): the bag's non-empty slots with their
	 * weights, limited to what the player has (all in creative). Positions left without a template are absent.
	 */
	public Map<BlockPos, ItemStack> pickForPositions(ItemStack bag, Collection<BlockPos> positions, long seed, Player player) {
		IItemHandler bagInventory = getBagInventory(bag);
		Map<BlockPos, ItemStack> result = new HashMap<>();
		if (bagInventory == null) return result;

		List<Integer> slots = new ArrayList<>();
		List<Item> keys = new ArrayList<>();
		for (int i = 0; i < bagInventory.getSlots(); i++) {
			ItemStack stack = bagInventory.getStackInSlot(i);
			if (stack.isEmpty()) continue;
			slots.add(i);
			keys.add(stack.getItem());
		}
		int[] weights = new int[slots.size()];
		for (int i = 0; i < slots.size(); i++) {
			weights[i] = this instanceof WeightedRandomizerBagItem ? ((WeightedRandomizerBagItem) this).getSlotWeight(bag, slots.get(i)) : 1;
		}
		Map<Item, Integer> remaining = null;
		if (!player.isCreative()) {
			remaining = new HashMap<>();
			for (Item item : keys) remaining.put(item, InventoryHelper.findTotalItemsInInventory(player, item));
		}

		for (Map.Entry<BlockPos, Integer> pick : BagPicks.pick(keys, weights, remaining, positions, seed).entrySet()) {
			result.put(pick.getKey(), bagInventory.getStackInSlot(slots.get(pick.getValue())).copy());
		}
		return result;
	}

	/**
	 * Pick a random template from the bag (equal weight for each slot).
	 * Templates are never consumed - they just define what blocks can be used.
	 * Only picks from templates available in player inventory.
	 */
	public ItemStack pickRandomTemplate(IItemHandler bagInventory, @Nullable Player player) {
		return pickRandomTemplateFresh(bagInventory, player);
	}

	/**
	 * Legacy method - picks random without position context. Builds use pickForPositions.
	 */
	public ItemStack pickRandomStackCached(IItemHandler bagInventory, ItemStack bagItem, @Nullable Player player) {
		// Without position context, just pick fresh
		return pickRandomTemplateFresh(bagInventory, player);
	}

	/**
	 * Pick a random template the player has in the inventory. Nothing is consumed here: the placement charges the item.
	 * Returns the picked template, or empty if none is available.
	 */
	public ItemStack pickFromInventory(IItemHandler bagInventory, Player player) {
		if (bagInventory == null) return ItemStack.EMPTY;

		// Build list of available templates that the player has in inventory
		List<ItemStack> availableTemplates = new ArrayList<>();
		for (int i = 0; i < bagInventory.getSlots(); i++) {
			ItemStack template = bagInventory.getStackInSlot(i);
			if (!template.isEmpty()) {
				// Check if player has this item in inventory
				if (player.isCreative() || InventoryHelper.findTotalItemsInInventory(player, template.getItem()) > 0) {
					availableTemplates.add(template);
				}
			}
		}

		if (availableTemplates.isEmpty()) {
			// No available blocks - notify player
			if (!player.level.isClientSide) {
				player.displayClientMessage(
					new TranslatableComponent("effortlessbuildingexpanded.message.randomizer_bag_missing_blocks").withStyle(ChatFormatting.RED),
					true
				);
			}
			return ItemStack.EMPTY;
		}

		// Pick random available template
		int randomIndex = ThreadLocalRandom.current().nextInt(availableTemplates.size());
		ItemStack template = availableTemplates.get(randomIndex);

		return template.copy();
	}

	/**
	 * Get items that are in the bag but missing from player inventory.
	 */
	public Set<Item> getMissingItems(IItemHandler bagInventory, Player player) {
		Set<Item> missing = new HashSet<>();
		if (bagInventory == null || player.isCreative()) return missing;

		for (int i = 0; i < bagInventory.getSlots(); i++) {
			ItemStack template = bagInventory.getStackInSlot(i);
			if (!template.isEmpty()) {
				if (InventoryHelper.findTotalItemsInInventory(player, template.getItem()) <= 0) {
					missing.add(template.getItem());
				}
			}
		}
		return missing;
	}

	public ItemStack findStack(IItemHandler bagInventory, Item item) {
		for (int i = 0; i < bagInventory.getSlots(); i++) {
			ItemStack stack = bagInventory.getStackInSlot(i);
			if (!stack.isEmpty() && stack.getItem() == item) {
				return stack;
			}
		}
		return ItemStack.EMPTY;
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Player player = ctx.getPlayer();
		Level world = ctx.getLevel();
		BlockPos pos = ctx.getClickedPos();
		Direction facing = ctx.getClickedFace();
		ItemStack item = ctx.getItemInHand();
		Vec3 hitVec = ctx.getClickLocation();

		if (player == null) return InteractionResult.FAIL;

		if (ctx.getPlayer() != null && ctx.getPlayer().isShiftKeyDown()) { //ctx.isPlacerSneaking()
			if (world.isClientSide) return InteractionResult.SUCCESS;
			//Open inventory
			player.openMenu(getContainerProvider(item));
		} else {
			if (world.isClientSide) return InteractionResult.SUCCESS;

			//---Only place manually if in normal vanilla mode---
			if (!ServerBuildState.isLikeVanilla(player)) {
				return InteractionResult.FAIL;
			}

			//Use item
			//Get bag inventory
			ItemStack bag = ctx.getItemInHand();
			IItemHandler bagInventory = getBagInventory(bag);
			if (bagInventory == null)
				return InteractionResult.FAIL;

			// Pick a random template the player has; the placement below charges it
			ItemStack toPlace = pickFromInventory(bagInventory, player);
			if (toPlace.isEmpty()) return InteractionResult.FAIL;

			BlockPlaceContext blockItemUseContext = new BlockPlaceContext(new UseOnContext(player, ctx.getHand(), new BlockHitResult(hitVec, facing, pos, false)));
			if (!world.getBlockState(pos).canBeReplaced(blockItemUseContext)) {
				pos = pos.relative(facing);
			}

			//No placeable state (pointed dripstone without support...): nothing is placed or charged
			BlockState blockState = Block.byItem(toPlace.getItem()).getStateForPlacement(blockItemUseContext);
			if (blockState == null) return InteractionResult.FAIL;

			BlockEntry blockEntry = new BlockEntry(pos, blockState, toPlace.getItem());
			BlockSet blockSet = new BlockSet(Collections.singletonList(blockEntry), pos, pos, false);
			SophisticatedBuilding.SERVER_BLOCK_PLACER.applyBlockSet(player, blockSet);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
		ItemStack bag = player.getItemInHand(hand);

		if (player.isShiftKeyDown()) {
			if (world.isClientSide) return new InteractionResultHolder<>(InteractionResult.SUCCESS, bag);
			//Open inventory
			player.openMenu(getContainerProvider(bag));
		} else {
			//Use item
			//Get bag inventory
			IItemHandler bagInventory = getBagInventory(bag);
			if (bagInventory == null)
				return new InteractionResultHolder<>(InteractionResult.FAIL, bag);

			ItemStack toUse = pickRandomTemplate(bagInventory, player);
			if (toUse.isEmpty()) return new InteractionResultHolder<>(InteractionResult.FAIL, bag);

			return toUse.use(world, player, hand);
		}
		return new InteractionResultHolder<>(InteractionResult.PASS, bag);
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 1;
	}
	//	@Nullable
//	@Override
//	public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
//		return new ItemHandlerCapabilityProvider(getInventorySize()); TODO: Re-enable itemhandler cap on randomizer bag item!
//	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag tooltipFlag) {
		tooltip.add(new TranslatableComponent("item.effortlessbuildingexpanded.randomizer_bag.tooltip.templates"));
		tooltip.add(new TranslatableComponent("item.effortlessbuildingexpanded.randomizer_bag.tooltip.consumed"));
		tooltip.add(TextComponent.EMPTY);
		tooltip.add(new TranslatableComponent("item.effortlessbuildingexpanded.randomizer_bag.tooltip.place"));
		tooltip.add(new TranslatableComponent("item.effortlessbuildingexpanded.randomizer_bag.tooltip.open"));
		
		// Add the tooltip for weighted bags
		if (this instanceof WeightedRandomizerBagItem) {
			tooltip.add(TextComponent.EMPTY);
			tooltip.add(new TranslatableComponent("item.effortlessbuildingexpanded.randomizer_bag.tooltip.weights"));
		}
	}
	
	/**
	 * Pick a weighted random slot from available slots using slot weights.
	 * Uses SplittableRandom for fresh randomization with better distribution.
	 */
	private int pickWeightedSlot(List<Integer> availableSlots, WeightedRandomizerBagItem omegaBag, ItemStack bagStack) {
		return pickWeightedSlotWithSplittableRandom(availableSlots, omegaBag, bagStack, HIGH_QUALITY_RANDOM);
	}
	
	/**
	 * Pick a weighted random slot from available slots using slot weights.
	 * Uses provided Random instance for position-based consistency.
	 * @deprecated Use pickWeightedSlotWithSplittableRandom for better distribution
	 */
	@Deprecated
	private int pickWeightedSlotWithRandom(List<Integer> availableSlots, WeightedRandomizerBagItem omegaBag, ItemStack bagStack, Random random) {
		// Calculate total weight
		int totalWeight = 0;
		for (int slot : availableSlots) {
			totalWeight += omegaBag.getSlotWeight(bagStack, slot);
		}
		
		if (totalWeight <= 0) {
			// Fallback to equal weight if no weights set
			return availableSlots.get(random.nextInt(availableSlots.size()));
		}
		
		// Pick random number between 0 and totalWeight
		int randomValue = random.nextInt(totalWeight);
		
		// Find which slot this falls into
		int cumulativeWeight = 0;
		for (int slot : availableSlots) {
			cumulativeWeight += omegaBag.getSlotWeight(bagStack, slot);
			if (randomValue < cumulativeWeight) {
				return slot;
			}
		}
		
		// Fallback (should never reach here)
		return availableSlots.get(availableSlots.size() - 1);
	}
	
	/**
	 * Pick a weighted random slot from available slots using slot weights.
	 * Uses SplittableRandom for better distribution.
	 */
	private int pickWeightedSlotWithSplittableRandom(List<Integer> availableSlots, WeightedRandomizerBagItem omegaBag, ItemStack bagStack, SplittableRandom random) {
		// Calculate total weight
		int totalWeight = 0;
		for (int slot : availableSlots) {
			totalWeight += omegaBag.getSlotWeight(bagStack, slot);
		}
		
		if (totalWeight <= 0) {
			// Fallback to equal weight if no weights set
			return availableSlots.get(random.nextInt(availableSlots.size()));
		}
		
		// Pick random number between 0 and totalWeight
		int randomValue = random.nextInt(totalWeight);
		
		// Find which slot this falls into
		int cumulativeWeight = 0;
		for (int slot : availableSlots) {
			cumulativeWeight += omegaBag.getSlotWeight(bagStack, slot);
			if (randomValue < cumulativeWeight) {
				return slot;
			}
		}
		
		// Fallback (should never reach here)
		return availableSlots.get(availableSlots.size() - 1);
	}
}
