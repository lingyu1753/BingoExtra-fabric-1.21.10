package com.bingoextra.item.handler;

import com.bingoextra.component.ModDataComponentTypes;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static com.bingoextra.BingoExtra.MOD_ID;
import static com.bingoextra.BingoExtra.VANILLA_ID;

public class ChainingBreakableHandler {
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static Set<Block> LOG_BLOCKS = null;

    private static final int MAX_CHAIN_SAFETY = 500;

    public static void register() {
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
            if (world.isClient()) return true;

            ItemStack tool = player.getMainHandStack();

            if (Boolean.TRUE.equals(tool.getComponents().get(ModDataComponentTypes.CHAINING_BREAKABLE)) && isLogBlock(world, state)) {
                startTreeFelling((ServerWorld) world, player, pos, tool);
                return false;
            }
            return true;
        });
    }

    private static Set<Block> getLogBlocks(World world) {
        if (LOG_BLOCKS == null) {
            TagKey<Block> logTag = TagKey.of(RegistryKeys.BLOCK, Identifier.of(VANILLA_ID, "logs"));
            Optional<RegistryEntryList.Named<Block>> optional = world.getRegistryManager().getOrThrow(RegistryKeys.BLOCK).getOptional(logTag);
            if (optional.isPresent()) {
                Set<Block> blocks = new HashSet<>();
                for (RegistryEntry<Block> entry : optional.get()) blocks.add(entry.value());
                LOG_BLOCKS = Set.copyOf(blocks);
            } else LOG_BLOCKS = Set.of();
        }
        return LOG_BLOCKS;
    }

    private static boolean isLogBlock(World world, BlockState state) {
        return getLogBlocks(world).contains(state.getBlock());
    }

    private static void startTreeFelling(ServerWorld world, PlayerEntity player, BlockPos startPos, ItemStack tool) {
        boolean unbreakable = tool.contains(DataComponentTypes.UNBREAKABLE);

        if (!unbreakable && tool.getDamage() >= tool.getMaxDamage()) return;

        Queue<FellingTask> taskQueue = new LinkedList<>();
        Set<BlockPos> processed = new HashSet<>();
        int processedCount = 0;
        taskQueue.offer(new FellingTask(startPos, 0));
        processed.add(startPos);
        processedCount++;
        scheduleNextTask(world, player, tool, taskQueue, processed, processedCount, unbreakable, startPos);
    }

    private static void scheduleNextTask(ServerWorld world, PlayerEntity player, ItemStack tool,
                                         Queue<FellingTask> taskQueue, Set<BlockPos> processed,
                                         int processedCount, boolean unbreakable, BlockPos startPos) {
        if (taskQueue.isEmpty()) return;

        FellingTask task = taskQueue.poll();
        BlockPos currentPos = task.pos();

        BlockState currentState = world.getBlockState(currentPos);
        if (!isLogBlock(world, currentState)) {
            scheduleNextTask(world, player, tool, taskQueue, processed, processedCount, unbreakable, startPos);
            return;
        }

        world.spawnParticles(
                new BlockStateParticleEffect(ParticleTypes.BLOCK, currentState),
                currentPos.getX() + 0.5, currentPos.getY() + 0.5, currentPos.getZ() + 0.5,
                10, 0.2, 0.2, 0.2, 0.1
                            );

        if (currentState.getBlock() == Blocks.CHERRY_LOG)
            world.playSound(null, currentPos, SoundEvents.BLOCK_CHERRY_WOOD_BREAK, SoundCategory.BLOCKS, 1.0f, 1.0f);
        else if (currentState.getBlock() == Blocks.CRIMSON_STEM || currentState.getBlock() == Blocks.WARPED_STEM)
            world.playSound(null, currentPos, SoundEvents.BLOCK_NETHER_WOOD_BREAK, SoundCategory.BLOCKS, 1.0f, 1.0f);
        else world.playSound(null, currentPos, SoundEvents.BLOCK_WOOD_BREAK, SoundCategory.BLOCKS, 1.0f, 1.0f);

        BlockEntity blockEntity = world.getBlockEntity(currentPos);
        world.removeBlock(currentPos, false);
        Block.dropStacks(currentState, world, currentPos, blockEntity, player, tool);

        if (!unbreakable) {
            int currentDamage = tool.getDamage();
            int maxDamage = tool.getMaxDamage();
            if (currentDamage >= maxDamage) return;
            tool.damage(1, player);
        }

        if (processedCount >= MAX_CHAIN_SAFETY) return;

        Direction[] directions = { Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST };

        for (Direction dir : directions) {
            BlockPos neighborPos = currentPos.offset(dir);

            if (processed.contains(neighborPos)) continue;

            BlockPos offset = neighborPos.subtract(startPos);
            int dx = Math.abs(offset.getX());
            int dz = Math.abs(offset.getZ());
            int dy = offset.getY();

            if (dx > 3 || dz > 3 || dy > 7 || dy < 0) continue;

            BlockState neighborState = world.getBlockState(neighborPos);
            if (!isLogBlock(world, neighborState)) continue;

            processed.add(neighborPos);
            processedCount++;

            taskQueue.offer(new FellingTask(neighborPos, task.delay() + 4));

            if (processedCount >= MAX_CHAIN_SAFETY) break;
        }

        if (!taskQueue.isEmpty()) {
            FellingTask nextTask = taskQueue.peek();
            int nextDelay = nextTask.delay() - task.delay();
            int finalProcessedCount = processedCount;

            CompletableFuture.delayedExecutor(nextDelay * 50L, TimeUnit.MILLISECONDS, Util.getMainWorkerExecutor()).execute(() -> world.getServer().execute(() -> scheduleNextTask(world, player, tool, taskQueue, processed, finalProcessedCount, unbreakable, startPos)));
        }
    }

    private record FellingTask(BlockPos pos, int delay) {}

    public static void init() {
        register();
        LOGGER.info("item.handler.ChainingBreakableHandler init");
    }
}