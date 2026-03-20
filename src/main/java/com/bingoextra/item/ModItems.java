package com.bingoextra.item;

import com.bingoextra.component.ModDataComponentTypes;
import com.bingoextra.item.equipment.ModArmorMaterials;
import net.minecraft.block.Block;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.*;
import net.minecraft.item.equipment.EquipmentType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.UnaryOperator;

import static com.bingoextra.BingoExtra.LOGGER;
import static com.bingoextra.BingoExtra.MOD_ID;

public class ModItems {
    public static final Item SMELTING_PICKAXE = register("smelting_pickaxe", new Item.Settings()
            .pickaxe(ToolMaterial.IRON, 1.0F, -2.8F)
            .component(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true)
            .component(ModDataComponentTypes.AUTO_SMELTING, true)
            .component(DataComponentTypes.LORE, new LoreComponent(List.of(Text.translatable("lore.bingoextra.smelting_pickaxe"))))
                                                        );
    public static final Item BREAKING_AXE = register("breaking_axe", settings -> new AxeItem(ToolMaterial.IRON, 6.0F, -3.1F, settings
            .component(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true)
            .component(ModDataComponentTypes.CHAINING_BREAKABLE, true)
            .component(DataComponentTypes.LORE, new LoreComponent(List.of(Text.translatable("lore.bingoextra.breaking_axe"))))
                                                        ));
    public static final Item CONVENIENT_PICKAXE = register("convenient_pickaxe", new Item.Settings()
            .pickaxe(ToolMaterial.DIAMOND, 1.0F, -2.8F)
            .component(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true)
            .component(DataComponentTypes.LORE, new LoreComponent(List.of(Text.translatable("lore.bingoextra.convenient_pickaxe"))))
                                                          );
    public static final Item LOOTING_SWORD = register("looting_sword", new Item.Settings().sword(ToolMaterial.IRON, 3.0F, -2.4F)
                .component(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true)
                .component(DataComponentTypes.LORE, new LoreComponent(List.of(Text.translatable("lore.bingoextra.looting_sword"))))
                                                     );
    public static final Item WORLD_PEARL = register("world_pearl", WorldPearlItem::new, new Item.Settings().maxCount(16).useCooldown(1.0F)
                .component(DataComponentTypes.LORE, new LoreComponent(List.of(Text.translatable("lore.bingoextra.world_pearl.1"), Text.translatable("lore.bingoextra.world_pearl.2"))))
            );
    public static final Item SNEAKERS = register("sneakers", new Item.Settings().armor(ModArmorMaterials.SNEAKERS, EquipmentType.BOOTS)
            .component(ModDataComponentTypes.EXPLORER, true)
            .component(ModDataComponentTypes.EXPLORED_BIOMES, List.of())
            .component(DataComponentTypes.LORE, new LoreComponent(List.of(
                    Text.translatable("lore.bingoextra.sneakers")
                                                                         )))
            );


    public static final Item BIOME_COMPASS = register("biome_compass", BiomeCompassItem::new, new Item.Settings()
                .component(DataComponentTypes.LORE, new LoreComponent(List.of(Text.translatable("lore.bingoextra.biome_compass"))))
            );
    public static final Item STRUCTURE_COMPASS = register("structure_compass", StructureCompassItem::new, new Item.Settings()
                .component(DataComponentTypes.LORE, new LoreComponent(List.of(Text.translatable("lore.bingoextra.structure_compass"))))
            );
    public static final Item COPPER_COMPASS = register("copper_compass", CompassItem::new, new Item.Settings()
                .component(DataComponentTypes.LORE, new LoreComponent(List.of(Text.translatable("lore.bingoextra.copper_compass"))))
            );

    public static final Item TEAM_SELECTOR = register("team_selector", TeamSelectorItem::new, new Item.Settings()
                .component(DataComponentTypes.LORE, new LoreComponent(List.of(Text.translatable("lore.bingoextra.team_selector"))))
            );

    private static RegistryKey<Item> keyOf(String id) {
        return RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, id));
    }

    private static RegistryKey<Item> keyOf(RegistryKey<Block> blockKey) {
        return RegistryKey.of(RegistryKeys.ITEM, blockKey.getValue());
    }

    public static Item register(Block block) {
        return register(block, BlockItem::new);
    }

    public static Item register(Block block, Item.Settings settings) {
        return register(block, BlockItem::new, settings);
    }

    public static Item register(Block block, UnaryOperator<Item.Settings> settingsOperator) {
        return register(block, (BiFunction<Block, Item.Settings, Item>)((blockx, settings) -> new BlockItem(blockx, (Item.Settings)settingsOperator.apply(settings))));
    }

    public static Item register(Block block, Block... blocks) {
        Item item = register(block);

        for (Block block2 : blocks) {
            Item.BLOCK_ITEMS.put(block2, item);
        }

        return item;
    }

    public static Item register(Block block, BiFunction<Block, Item.Settings, Item> factory) {
        return register(block, factory, new Item.Settings());
    }

    public static Item register(Block block, BiFunction<Block, Item.Settings, Item> factory, Item.Settings settings) {
        return register(
                keyOf(block.getRegistryEntry().registryKey()), itemSettings -> (Item)factory.apply(block, itemSettings), settings.useBlockPrefixedTranslationKey()
                       );
    }

    public static Item register(String id, Function<Item.Settings, Item> factory) {
        return register(keyOf(id), factory, new Item.Settings());
    }

    public static Item register(String id, Function<Item.Settings, Item> factory, Item.Settings settings) {
        return register(keyOf(id), factory, settings);
    }

    public static Item register(String id, Item.Settings settings) {
        return register(keyOf(id), Item::new, settings);
    }

    public static Item register(String id) {
        return register(keyOf(id), Item::new, new Item.Settings());
    }

    public static Item register(RegistryKey<Item> key, Function<Item.Settings, Item> factory) {
        return register(key, factory, new Item.Settings());
    }

    public static Item register(RegistryKey<Item> key, Function<Item.Settings, Item> factory, Item.Settings settings) {
        Item item = (Item)factory.apply(settings.registryKey(key));
        if (item instanceof BlockItem blockItem) {
            blockItem.appendBlocks(Item.BLOCK_ITEMS, item);
        }

        return Registry.register(Registries.ITEM, key, item);
    }

    public static void init() {
        LOGGER.info("item.ModItems init");
    }
}
