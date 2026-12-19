package sophisticated.building.create.foundation.utility;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.SlimeBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.material.FluidState;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.platform.Services;
import sophisticated.building.utilities.ConnectingBlocks;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

public class BlockHelper {
	private static final List<IntegerProperty> COUNT_STATES = Collections.unmodifiableList(Arrays.asList(
			BlockStateProperties.EGGS,
			BlockStateProperties.PICKLES
	));

	private static final List<Block> VINELIKE_BLOCKS = Collections.singletonList(
			Blocks.VINE
	);

	private static final List<BooleanProperty> VINELIKE_STATES = Collections.unmodifiableList(Arrays.asList(
			BlockStateProperties.UP,
			BlockStateProperties.NORTH,
			BlockStateProperties.EAST,
			BlockStateProperties.SOUTH,
			BlockStateProperties.WEST,
			BlockStateProperties.DOWN
	));

	public static BlockState setZeroAge(BlockState blockState) {
		if (blockState.hasProperty(BlockStateProperties.AGE_1))
			return blockState.setValue(BlockStateProperties.AGE_1, 0);
		if (blockState.hasProperty(BlockStateProperties.AGE_2))
			return blockState.setValue(BlockStateProperties.AGE_2, 0);
		if (blockState.hasProperty(BlockStateProperties.AGE_3))
			return blockState.setValue(BlockStateProperties.AGE_3, 0);
		if (blockState.hasProperty(BlockStateProperties.AGE_5))
			return blockState.setValue(BlockStateProperties.AGE_5, 0);
		if (blockState.hasProperty(BlockStateProperties.AGE_7))
			return blockState.setValue(BlockStateProperties.AGE_7, 0);
		if (blockState.hasProperty(BlockStateProperties.AGE_15))
			return blockState.setValue(BlockStateProperties.AGE_15, 0);
		if (blockState.hasProperty(BlockStateProperties.AGE_25))
			return blockState.setValue(BlockStateProperties.AGE_25, 0);
		if (blockState.hasProperty(BlockStateProperties.LEVEL_HONEY))
			return blockState.setValue(BlockStateProperties.LEVEL_HONEY, 0);
		if (blockState.hasProperty(BlockStateProperties.HATCH))
			return blockState.setValue(BlockStateProperties.HATCH, 0);
		if (blockState.hasProperty(BlockStateProperties.STAGE))
			return blockState.setValue(BlockStateProperties.STAGE, 0);
		if (blockState.is(Blocks.CAULDRON))
			return Blocks.CAULDRON.defaultBlockState();
		if (blockState.hasProperty(BlockStateProperties.LEVEL_COMPOSTER))
			return blockState.setValue(BlockStateProperties.LEVEL_COMPOSTER, 0);
		if (blockState.hasProperty(BlockStateProperties.EXTENDED))
			return blockState.setValue(BlockStateProperties.EXTENDED, false);
		return blockState;
	}

	public static ItemStack getRequiredItem(BlockState state) {
		ItemStack itemStack = new ItemStack(state.getBlock());
		Item item = itemStack.getItem();
		if (item == Items.FARMLAND || item == Items.GRASS_PATH)
			itemStack = new ItemStack(Items.DIRT);
		return itemStack;
	}

	public static void destroyBlock(Level world, BlockPos pos, float effectChance) {
		destroyBlock(world, pos, effectChance, stack -> Block.popResource(world, pos, stack));
	}

	public static void destroyBlock(Level world, BlockPos pos, float effectChance,
	                                Consumer<ItemStack> droppedItemCallback) {
		destroyBlockAs(world, pos, null, ItemStack.EMPTY, effectChance, droppedItemCallback);
	}

	public static boolean destroyBlockAs(Level world, BlockPos pos, @Nullable Player player, ItemStack usedTool,
	                                  float effectChance, Consumer<ItemStack> droppedItemCallback) {
		FluidState fluidState = world.getFluidState(pos);
		BlockState state = world.getBlockState(pos);

		if (state.isAir())
			return false;

		if (world.random.nextFloat() < effectChance)
			world.levelEvent(2001, pos, Block.getId(state));
		BlockEntity blockEntity = state.getBlock().isEntityBlock() ? world.getBlockEntity(pos) : null;

		if (player != null) {
			if (!Services.BLOCK_EVENTS.fireBlockBreakEvent(world, pos, state, player))
				return false;

			usedTool.mineBlock(world, state, pos, player);
			player.awardStat(Stats.BLOCK_MINED.get(state.getBlock()));
		}

		if (world instanceof ServerLevel && world.getGameRules()
				.getBoolean(GameRules.RULE_DOBLOCKDROPS) && !Services.BLOCK_EVENTS.isRestoringBlockSnapshots(world)
				&& (player == null || !player.isCreative())) {
			ServerLevel serverLevel = (ServerLevel) world;
			List<ItemStack> drops = Block.getDrops(state, serverLevel, pos, blockEntity, player, usedTool);
			if (player != null)
				Services.BLOCK_EVENTS.onBlockDropsCollected(serverLevel, pos, state, blockEntity, player, usedTool);
			for (ItemStack itemStack : drops)
				droppedItemCallback.accept(itemStack);

			if (state.getBlock() instanceof IceBlock && Services.BLOCK_EVENTS.doesBrokenIceTurnIntoWater(world, usedTool)) {
				//Like vanilla: the ice is gone either way, it only turns into water above something solid or liquid
				//(and never in the nether); the break succeeded, so it counts and can be undone
				BlockState blockstate = world.getBlockState(pos.below());
				boolean water = !world.dimensionType().ultraWarm() && (blockstate.getMaterial().blocksMotion() || blockstate.getMaterial().isLiquid());
				world.setBlockAndUpdate(pos, water ? Blocks.WATER.defaultBlockState() : fluidState.createLegacyBlock());
				if (player != null)
					Services.BLOCK_EVENTS.afterBlockBroken(world, pos, state, blockEntity, player);
				return true;
			}

			state.spawnAfterBreak((ServerLevel) world, pos, Services.BLOCK_EVENTS.getSpawnAfterBreakTool(usedTool));
		}

		world.setBlockAndUpdate(pos, fluidState.createLegacyBlock());
		if (player != null)
			Services.BLOCK_EVENTS.afterBlockBroken(world, pos, state, blockEntity, player);
		return true;
	}

	public static boolean isSolidWall(BlockGetter reader, BlockPos fromPos, Direction toDirection) {
		return hasBlockSolidSide(reader.getBlockState(fromPos.relative(toDirection)), reader,
				fromPos.relative(toDirection), toDirection.getOpposite());
	}

	public static boolean noCollisionInSpace(BlockGetter reader, BlockPos pos) {
		return reader.getBlockState(pos)
				.getCollisionShape(reader, pos)
				.isEmpty();
	}

	// Returns whether the rail changed the block at target
	private static boolean placeRailWithoutUpdate(Level world, BlockState state, BlockPos target) {
		LevelChunk chunk = world.getChunkAt(target);
		int idx = target.getY() >> 4;
		LevelChunkSection chunksection = chunk.getSections()[idx];
		if (chunksection == null) {
			chunksection = new LevelChunkSection(idx << 4);
			chunk.getSections()[idx] = chunksection;
		}
		BlockState old = chunksection.setBlockState(SectionPos.sectionRelative(target.getX()),
				SectionPos.sectionRelative(target.getY()), SectionPos.sectionRelative(target.getZ()), state);
		chunk.setUnsaved(true);
		Services.BLOCK_EVENTS.markAndNotifyBlock(world, target, chunk, old, state, 82);

		world.setBlock(target, state, 82);
		world.neighborChanged(target, world.getBlockState(target.below())
				.getBlock(), target.below());
		return old != state;
	}

	public static CompoundTag prepareBlockEntityData(BlockState blockState, BlockEntity blockEntity) {
		CompoundTag data = null;
		if (blockEntity == null)
			return null;
		if (blockEntity instanceof IPartialSafeNBT) {
			IPartialSafeNBT safeNbtBE = (IPartialSafeNBT) blockEntity;
			data = new CompoundTag();
			safeNbtBE.writeSafe(data);
		}

		return data;
	}

	public static void placeSchematicBlock(Level world, BlockState state, BlockPos target, ItemStack stack,
	                                       @Nullable CompoundTag data) {
		placeSchematicBlock(world, state, target, stack, data, null);
	}

	/**
	 * With a non-null {@code placer}, the stack's item data is applied to the placed block in the
	 * same order as vanilla {@code BlockItem.place} (BlockStateTag, BlockEntityTag)
	 * and {@code setPlacedBy} receives the placer. Without one, no item data is applied (only {@code setPlacedBy}
	 * sees the stack, which on 1.20.4 still names blocks such as chests).
	 *
	 * @return whether the block at {@code target} was set: false if the placement was refused (water in an ultra warm
	 * dimension, which is not dropped either: the caller did not pay for it) or the state was already there
	 */
	public static boolean placeSchematicBlock(Level world, BlockState state, BlockPos target, ItemStack stack,
	                                          @Nullable CompoundTag data, @Nullable Player placer) {
		BlockEntity existingBlockEntity = world.getBlockEntity(target);
		BlockState before = world.getBlockState(target);
		boolean alreadyPlaced = false;

		if (state.hasProperty(BlockStateProperties.EXTENDED))
			state = state.setValue(BlockStateProperties.EXTENDED, Boolean.FALSE);
		if (state.hasProperty(BlockStateProperties.WATERLOGGED))
			state = state.setValue(BlockStateProperties.WATERLOGGED, Boolean.FALSE);

		if (state.getBlock() == Blocks.COMPOSTER)
			state = Blocks.COMPOSTER.defaultBlockState();
		else if (state.getBlock() != Blocks.SEA_PICKLE && Services.BLOCK_EVENTS.placeSpecialPlantable(world, state, target, stack))
			alreadyPlaced = true;
		else if (state.is(Blocks.CAULDRON))
			state = Blocks.CAULDRON.defaultBlockState();

		if (world.dimensionType().ultraWarm() && state.getFluidState().is(FluidTags.WATER)) {
			int i = target.getX();
			int j = target.getY();
			int k = target.getZ();
			world.playSound(null, target, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F,
					2.6F + (world.random.nextFloat() - world.random.nextFloat()) * 0.8F);

			for (int l = 0; l < 8; ++l) {
				world.addParticle(ParticleTypes.LARGE_SMOKE, i + Math.random(), j + Math.random(), k + Math.random(),
						0.0D, 0.0D, 0.0D);
			}
			return false;
		}

		boolean placed;
		if (alreadyPlaced) {
			placed = world.getBlockState(target) != before;
		} else if (state.getBlock() instanceof BaseRailBlock) {
			placed = placeRailWithoutUpdate(world, state, target);
		} else {
			//No shape updates, to keep the planned state; panes, fences and walls connect to what is there now
			if (ConnectingBlocks.connects(state))
				state = Block.updateFromNeighbourShapes(state, world, target);
			placed = world.setBlock(target, state, 18);
		}
		if (!placed)
			return false;

		if (data != null) {
			BlockEntity blockEntity = world.getBlockEntity(target);
			if (blockEntity != null) {
				data.putInt("x", target.getX());
				data.putInt("y", target.getY());
				data.putInt("z", target.getZ());
				blockEntity.load(world.getBlockState(target), data);
			}
		}

		if (placer != null) {
			BlockState current = world.getBlockState(target);
			if (!current.is(state.getBlock()))
				return true;
			state = applyItemData(world, target, current, stack, placer);
		}

		try {
			state.getBlock().setPlacedBy(world, target, state, placer, stack);
		} catch (Exception e) {
		}
		return true;
	}

	// Data part of vanilla BlockItem.place (1.20.4): BlockStateTag, then BlockEntityTag. The custom name reaches the
	// block entity through setPlacedBy, as in vanilla. Returns the resulting block state
	private static BlockState applyItemData(Level world, BlockPos target, BlockState placed, ItemStack stack, Player placer) {
		try {
			CompoundTag tag = stack.getTag();
			if (tag != null) {
				CompoundTag stateTag = tag.getCompound("BlockStateTag");
				StateDefinition<Block, BlockState> stateDefinition = placed.getBlock().getStateDefinition();
				BlockState updated = placed;
				for (String key : stateTag.getAllKeys()) {
					Property<?> property = stateDefinition.getProperty(key);
					if (property != null) {
						updated = withPropertyValue(updated, property, stateTag.get(key).getAsString());
					}
				}
				if (updated != placed) {
					world.setBlock(target, updated, 2);
					placed = updated;
				}
			}

			BlockItem.updateCustomBlockEntityTag(world, placer, target, stack);
		} catch (Exception e) {
			SophisticatedBuilding.logger.warn("Failed to apply item data to the block placed at {}", target, e);
		}
		return placed;
	}

	private static <T extends Comparable<T>> BlockState withPropertyValue(BlockState state, Property<T> property, String value) {
		return property.getValue(value).map(parsed -> state.setValue(property, parsed)).orElse(state);
	}

	public static double getBounceMultiplier(Block block) {
		if (block instanceof SlimeBlock)
			return 0.8D;
		if (block instanceof BedBlock)
			return 0.66 * 0.8D;
		return 0;
	}

	public static boolean hasBlockSolidSide(BlockState p_220056_0_, BlockGetter p_220056_1_, BlockPos p_220056_2_,
	                                        Direction p_220056_3_) {
		return !p_220056_0_.is(BlockTags.LEAVES)
				&& Block.isFaceFull(p_220056_0_.getCollisionShape(p_220056_1_, p_220056_2_), p_220056_3_);
	}

	public static BlockState copyProperties(BlockState fromState, BlockState toState) {
		for (Property<?> property : fromState.getProperties()) {
			toState = copyProperty(property, fromState, toState);
		}
		return toState;
	}

	public static <T extends Comparable<T>> BlockState copyProperty(Property<T> property, BlockState fromState,
	                                                                BlockState toState) {
		if (fromState.hasProperty(property) && toState.hasProperty(property)) {
			return toState.setValue(property, fromState.getValue(property));
		}
		return toState;
	}
}
