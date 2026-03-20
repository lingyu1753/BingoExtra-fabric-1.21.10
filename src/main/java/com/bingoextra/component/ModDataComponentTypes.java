package com.bingoextra.component;

import com.mojang.serialization.Codec;
import net.minecraft.component.ComponentType;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

import static com.bingoextra.BingoExtra.MOD_ID;

public class ModDataComponentTypes {
    public static final ComponentType<String> BIOME_ID = ComponentType.<String>builder().codec(Codec.STRING).packetCodec(PacketCodecs.STRING).build();
    public static final ComponentType<String> STRUCTURE_ID = ComponentType.<String>builder().codec(Codec.STRING).packetCodec(PacketCodecs.STRING).build();
    public static final ComponentType<Integer> COMPASS_STATE = ComponentType.<Integer>builder().codec(Codec.INT).packetCodec(PacketCodecs.INTEGER).build();
    public static final ComponentType<Integer> FOUND_X = ComponentType.<Integer>builder().codec(Codec.INT).packetCodec(PacketCodecs.INTEGER).build();
    public static final ComponentType<Integer> FOUND_Z = ComponentType.<Integer>builder().codec(Codec.INT).packetCodec(PacketCodecs.INTEGER).build();
    public static final ComponentType<Integer> SEARCH_RADIUS = ComponentType.<Integer>builder().codec(Codec.INT).packetCodec(PacketCodecs.INTEGER).build();
    public static final ComponentType<Integer> SAMPLE = ComponentType.<Integer>builder().codec(Codec.INT).packetCodec(PacketCodecs.INTEGER).build();
    public static final ComponentType<Boolean> DISPLAY_COORDS = ComponentType.<Boolean>builder().codec(Codec.BOOL).packetCodec(PacketCodecs.BOOLEAN).build();
    public static final ComponentType<Boolean> CHAINING_BREAKABLE = ComponentType.<Boolean>builder().codec(Codec.BOOL).packetCodec(PacketCodecs.BOOLEAN).build();
    public static final ComponentType<Boolean> AUTO_SMELTING = ComponentType.<Boolean>builder().codec(Codec.BOOL).packetCodec(PacketCodecs.BOOLEAN).build();
    public static final ComponentType<Boolean> EXPLORER = ComponentType.<Boolean>builder().codec(Codec.BOOL).packetCodec(PacketCodecs.BOOLEAN).build();
    public static final ComponentType<List<String>> EXPLORED_BIOMES = ComponentType.<List<String>>builder()
                                                                                   .codec(Codec.list(Codec.STRING))
                                                                                   .packetCodec(PacketCodecs.collection(ArrayList::new, PacketCodecs.STRING))
                                                                                   .build();
    public static final ComponentType<String> TEAM = ComponentType.<String>builder().codec(Codec.STRING).packetCodec(PacketCodecs.STRING).build();


    public static void init() {
        Registry.register(Registries.DATA_COMPONENT_TYPE, Identifier.of(MOD_ID, "structure_id"), STRUCTURE_ID);
        Registry.register(Registries.DATA_COMPONENT_TYPE, Identifier.of(MOD_ID, "biome_id"), BIOME_ID);
        Registry.register(Registries.DATA_COMPONENT_TYPE, Identifier.of(MOD_ID, "compass_state"), COMPASS_STATE);
        Registry.register(Registries.DATA_COMPONENT_TYPE, Identifier.of(MOD_ID, "found_x"), FOUND_X);
        Registry.register(Registries.DATA_COMPONENT_TYPE, Identifier.of(MOD_ID, "found_z"), FOUND_Z);
        Registry.register(Registries.DATA_COMPONENT_TYPE, Identifier.of(MOD_ID, "search_radius"), SEARCH_RADIUS);
        Registry.register(Registries.DATA_COMPONENT_TYPE, Identifier.of(MOD_ID, "samples"), SAMPLE);
        Registry.register(Registries.DATA_COMPONENT_TYPE, Identifier.of(MOD_ID, "display_coords"), DISPLAY_COORDS);
        Registry.register(Registries.DATA_COMPONENT_TYPE, Identifier.of(MOD_ID, "chaining_breakable"), CHAINING_BREAKABLE);
        Registry.register(Registries.DATA_COMPONENT_TYPE, Identifier.of(MOD_ID, "auto_smelting"), AUTO_SMELTING);
        Registry.register(Registries.DATA_COMPONENT_TYPE, Identifier.of(MOD_ID, "explorer"), EXPLORER);
        Registry.register(Registries.DATA_COMPONENT_TYPE, Identifier.of(MOD_ID, "explored_biomes"), EXPLORED_BIOMES);
        Registry.register(Registries.DATA_COMPONENT_TYPE, Identifier.of(MOD_ID, "team_select"), TEAM);
    }
}
