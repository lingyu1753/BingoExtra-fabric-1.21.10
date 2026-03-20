package com.bingoextra.item.handler;

import com.bingoextra.command.ModGameRules;
import com.bingoextra.component.ModDataComponentTypes;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.text.TextContent;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.bingoextra.BingoExtra.MOD_ID;

public class ExplorerHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final Identifier MOVEMENT_SPEED_MODIFIER_ID = Identifier.of(MOD_ID, "sneaker_movement_speed");
    private static final Identifier STEP_HEIGHT_MODIFIER_ID = Identifier.of(MOD_ID, "sneaker_step_height");
    private static final Identifier WATER_MOVEMENT_MODIFIER_ID = Identifier.of(MOD_ID, "sneaker_water_movement");
    private static final Identifier SAFE_FALL_DISTANCE_MODIFIER_ID = Identifier.of(MOD_ID, "sneaker_safe_fall_distance");

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            int maxLayers = server.getGameRules().getInt(ModGameRules.MAX_EXPLORER_LAYERS);
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                ItemStack feetStack = player.getEquippedStack(EquipmentSlot.FEET);
                if (feetStack.contains(ModDataComponentTypes.EXPLORER)) {
                    updateExploredBiomes(player, feetStack);
                    updateComponents(feetStack, maxLayers);
                }
            }
        });
    }

    private static void updateExploredBiomes(ServerPlayerEntity player, ItemStack feetStack) {
        World world = player.getEntityWorld();
        RegistryEntry<Biome> biomeHolder = world.getBiome(player.getBlockPos());
        Optional<RegistryKey<Biome>> currentBiomeKey = biomeHolder.getKey();
        if (currentBiomeKey.isEmpty()) return;

        List<String> explored = feetStack.get(ModDataComponentTypes.EXPLORED_BIOMES);
        if (explored == null) explored = new ArrayList<>();
        else explored = new ArrayList<>(explored);

        String currentBiomeStr = currentBiomeKey.get().getValue().toString();

        if (!explored.contains(currentBiomeStr)) {
            explored.add(currentBiomeStr);
            feetStack.set(ModDataComponentTypes.EXPLORED_BIOMES, explored);
        }
    }

    private static void updateComponents(ItemStack feetStack, int maxLayers) {
        List<String> explored = feetStack.get(ModDataComponentTypes.EXPLORED_BIOMES);
        int count = explored == null ? 0 : Math.min(explored.size(), maxLayers);

        // 更新属性（保持不变）
        AttributeModifiersComponent modifiers = AttributeModifiersComponent.builder()
                                                                           .add(EntityAttributes.MOVEMENT_SPEED,
                                                                                new EntityAttributeModifier(MOVEMENT_SPEED_MODIFIER_ID, 0.01 * count, EntityAttributeModifier.Operation.ADD_VALUE),
                                                                                AttributeModifierSlot.FEET)
                                                                           .add(EntityAttributes.STEP_HEIGHT,
                                                                                new EntityAttributeModifier(STEP_HEIGHT_MODIFIER_ID, 0.15 * count, EntityAttributeModifier.Operation.ADD_VALUE),
                                                                                AttributeModifierSlot.FEET)
                                                                           .add(EntityAttributes.WATER_MOVEMENT_EFFICIENCY,
                                                                                new EntityAttributeModifier(WATER_MOVEMENT_MODIFIER_ID, 0.02 * count, EntityAttributeModifier.Operation.ADD_VALUE),
                                                                                AttributeModifierSlot.FEET)
                                                                           .add(EntityAttributes.SAFE_FALL_DISTANCE,
                                                                                new EntityAttributeModifier(SAFE_FALL_DISTANCE_MODIFIER_ID, 0.15 * count, EntityAttributeModifier.Operation.ADD_VALUE),
                                                                                AttributeModifierSlot.FEET)
                                                                           .build();
        feetStack.set(DataComponentTypes.ATTRIBUTE_MODIFIERS, modifiers);

        LoreComponent currentLore = feetStack.get(DataComponentTypes.LORE);
        if (currentLore != null) {
            List<Text> originalLines = currentLore.lines();
            List<Text> newLines = new ArrayList<>();
            boolean replaced = false;

            for (Text line : originalLines) if (isLayerLine(line)) {
                    newLines.add(createLayerLine(count, maxLayers));
                    replaced = true;
                } else newLines.add(line);
            if (!replaced) newLines.add(createLayerLine(count, maxLayers));

            feetStack.set(DataComponentTypes.LORE, new LoreComponent(newLines));
        }
    }

    private static boolean isLayerLine(Text text) {
        TextContent content = text.getContent();
        if (content instanceof TranslatableTextContent translatable) return "info.bingoextra.layers".equals(translatable.getKey());
        return false;
    }

    private static Text createLayerLine(int count, int maxLayers) {
        return Text.translatable("info.bingoextra.layers")
                   .append(Text.literal(": " + count + " / " + maxLayers)
                               .styled(style -> style.withColor(Formatting.WHITE).withItalic(Boolean.FALSE)));
    }

    public static void init() {
        register();
        LOGGER.info("item.handler.ExplorerHandler init");
    }
}