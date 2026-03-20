package com.bingoextra.item;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.Map;

import static com.bingoextra.BingoExtra.LOGGER;
import static com.bingoextra.BingoExtra.MOD_ID;

public class ModItemGroups {
    public static void acceptEnchantedItem(ItemGroup.DisplayContext context, ItemGroup.Entries entries,
                                           Item item, Map<RegistryKey<Enchantment>, Integer> enchantments) {
        context.lookup().getOptional(RegistryKeys.ENCHANTMENT).ifPresent(registryLookup -> {
            ItemStack stack = new ItemStack(item);
            enchantments.forEach((enchantmentKey, level) -> registryLookup.getOptional(enchantmentKey).ifPresent(enchant -> stack.addEnchantment(enchant, level)));
            entries.add(stack);
        });
    }

    public static final ItemGroup BINGO_EXTRA = Registry.register(
            Registries.ITEM_GROUP,
            Identifier.of(MOD_ID, "bingo_extra"),
            ItemGroup.create(null, -1).
                     displayName(Text.translatable("itemGroup.bingoextra.bingo_extra")).
                     icon(() -> new ItemStack(ModItems.SMELTING_PICKAXE)).
                     entries((displaycontext, entries) -> {
                         acceptEnchantedItem(displaycontext, entries, ModItems.SMELTING_PICKAXE, Map.of(Enchantments.EFFICIENCY, 1));
                         entries.add(ModItems.BREAKING_AXE);
                         acceptEnchantedItem(displaycontext, entries, ModItems.CONVENIENT_PICKAXE, Map.of(Enchantments.EFFICIENCY, 1));
                         acceptEnchantedItem(displaycontext, entries, ModItems.LOOTING_SWORD, Map.of(Enchantments.SMITE, 3, Enchantments.BANE_OF_ARTHROPODS, 3, Enchantments.LOOTING, 4));
                         entries.add(ModItems.WORLD_PEARL);
                         entries.add(ModItems.SNEAKERS);
                         entries.add(ModItems.BIOME_COMPASS);
                         entries.add(ModItems.STRUCTURE_COMPASS);
                         entries.add(ModItems.COPPER_COMPASS);
                         entries.add(ModItems.TEAM_SELECTOR);
                     }).build());

    public static void init() {
        LOGGER.info("item.ModItemGroups init");
    }
}
