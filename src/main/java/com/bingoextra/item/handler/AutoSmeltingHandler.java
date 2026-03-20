package com.bingoextra.item.handler;

import com.bingoextra.component.ModDataComponentTypes;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.loot.context.LootWorldContext;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import static com.bingoextra.BingoExtra.LOGGER;

public class AutoSmeltingHandler {
    private static final Random random = new Random();


    public static void register() {
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
            if (world.isClient()) return true;

            ItemStack mainHandItem = player.getMainHandStack();

            if (Boolean.TRUE.equals(mainHandItem.getComponents().get(ModDataComponentTypes.AUTO_SMELTING))) {
                Identifier blockId = Registries.BLOCK.getId(state.getBlock());
                LOGGER.info("Player {} mined block: {}", player.getName().getString(), blockId);
                handleSmeltingPickaxeMining(world, player, pos, state, blockEntity);
                return false;
            }
            return true;
        });
    }

    private static final Map<Item, Item> SMELTING_MAP = Map.ofEntries(
            Map.entry(Items.RAW_COPPER_BLOCK, Items.COPPER_BLOCK),
            Map.entry(Items.RAW_IRON_BLOCK, Items.IRON_BLOCK),
            Map.entry(Items.RAW_GOLD_BLOCK, Items.GOLD_BLOCK),
            Map.entry(Items.RAW_COPPER, Items.COPPER_INGOT),
            Map.entry(Items.RAW_IRON, Items.IRON_INGOT),
            Map.entry(Items.RAW_GOLD, Items.GOLD_INGOT),
            Map.entry(Items.ANCIENT_DEBRIS, Items.NETHERITE_SCRAP)
                                                                     );

    private static final Map<Block, Integer> EXP_MAP = Map.ofEntries(
            Map.entry(Blocks.COPPER_ORE, 1),
            Map.entry(Blocks.DEEPSLATE_COAL_ORE, 1),
            Map.entry(Blocks.RAW_COPPER_BLOCK, 9),
            Map.entry(Blocks.IRON_ORE, 1),
            Map.entry(Blocks.DEEPSLATE_IRON_ORE, 1),
            Map.entry(Blocks.RAW_IRON_BLOCK, 9),
            Map.entry(Blocks.GOLD_ORE, 1),
            Map.entry(Blocks.DEEPSLATE_GOLD_ORE, 1),
            Map.entry(Blocks.RAW_GOLD_BLOCK, 9),
            Map.entry(Blocks.REDSTONE_ORE, 1),
            Map.entry(Blocks.DEEPSLATE_REDSTONE_ORE, 1),
            Map.entry(Blocks.DIAMOND_ORE, 1),
            Map.entry(Blocks.DEEPSLATE_DIAMOND_ORE, 1),
            Map.entry(Blocks.EMERALD_ORE, 1),
            Map.entry(Blocks.DEEPSLATE_EMERALD_ORE, 1),
            Map.entry(Blocks.LAPIS_ORE, 1),
            Map.entry(Blocks.DEEPSLATE_LAPIS_ORE, 1),
            Map.entry(Blocks.NETHER_GOLD_ORE, 1),
            Map.entry(Blocks.NETHER_QUARTZ_ORE, 1),
            Map.entry(Blocks.ANCIENT_DEBRIS, 2)
                                                                    );

    private static void handleSmeltingPickaxeMining(World world, PlayerEntity player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (world instanceof ServerWorld serverWorld) {
            ItemStack tool = player.getMainHandStack();

            world.removeBlock(pos, false);

            boolean requiresCorrectTool = state.isToolRequired();
            boolean isToolSuitable = tool.isSuitableFor(state);
            boolean canDrop = !requiresCorrectTool || isToolSuitable;

            if (canDrop) {
                serverWorld.spawnParticles(
                        ParticleTypes.SMALL_FLAME,
                        pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                        20, 0.1, 0.1, 0.1, 0.001
                                          );

                Optional<RegistryKey<LootTable>> lootTableKey = state.getBlock().getLootTableKey();
                if (lootTableKey.isPresent()) {
                    LootWorldContext worldContext = new LootWorldContext.Builder(serverWorld)
                            .add(LootContextParameters.ORIGIN, Vec3d.ofCenter(pos))
                            .add(LootContextParameters.TOOL, player.getMainHandStack())
                            .addOptional(LootContextParameters.THIS_ENTITY, player)
                            .addOptional(LootContextParameters.BLOCK_ENTITY, blockEntity)
                            .add(LootContextParameters.BLOCK_STATE, state)
                            .build(LootContextTypes.BLOCK);

                    LootTable lootTable = serverWorld.getServer().getReloadableRegistries().getLootTable(lootTableKey.get());
                    List<ItemStack> drops = lootTable.generateLoot(worldContext);

                    for (ItemStack drop : drops) {
                        if (SMELTING_MAP.containsKey(drop.getItem()))
                            drop = new ItemStack(SMELTING_MAP.get(drop.getItem()));
                        if (drop.getItem() == Items.GOLD_NUGGET) drop = new ItemStack(Items.GOLD_INGOT, 1);
                        else if (drop.getItem() == Items.COPPER_INGOT)
                            drop = new ItemStack(Items.COPPER_INGOT, random.nextInt(2, 6));
                        if (!player.getInventory().insertStack(drop)) player.dropItem(drop, false);
                    }
                }

                ExperienceOrbEntity.spawn(serverWorld, Vec3d.ofCenter(pos), EXP_MAP.getOrDefault(state.getBlock(), 0));
            }

            boolean unbreakable = tool.contains(DataComponentTypes.UNBREAKABLE);
            if (!unbreakable) tool.damage(1, player);
        }
    }

    public static void init() {
        register();
        LOGGER.info("item.handler.AutoSmeltingHandler init");
    }
}