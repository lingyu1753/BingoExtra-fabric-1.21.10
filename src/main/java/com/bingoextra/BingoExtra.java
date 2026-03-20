package com.bingoextra;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.bingoextra.callback.block.DyeTransformer;
import com.bingoextra.command.ModGameRules;
import com.bingoextra.component.ModDataComponentTypes;
import com.bingoextra.config.StructureCompassConfig;
import com.bingoextra.config.BiomeCompassConfig;
import com.bingoextra.event.ModServerTickEvent;
import com.bingoextra.item.ModItemGroups;
import com.bingoextra.item.ModItems;
import com.bingoextra.item.handler.AutoSmeltingHandler;
import com.bingoextra.item.handler.ChainingBreakableHandler;
import com.bingoextra.item.handler.ExplorerHandler;
import com.bingoextra.network.*;
import com.bingoextra.screen.ModHandledScreens;
import com.bingoextra.screen.ModScreenHandlerType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.ListMultimap;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.util.Identifier;

public class BingoExtra implements ModInitializer {
	public static final String VANILLA_ID = "minecraft";
	public static final String MOD_ID = "bingoextra";

	public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

	public static boolean canTeleport; // TP

	// ==== Biome ====
	public static List<Identifier> allowedBiomes = new ArrayList<Identifier>();
	public static ListMultimap<Identifier, Identifier> dimensionIDsForAllowedBiomeIDs = ArrayListMultimap.create();

	// ==== Structure ===
	public static List<Identifier> allowedStructureIDs = new ArrayList<Identifier>();
	public static ListMultimap<Identifier, Identifier> allowedStructureIDsToDimensionIDs = ArrayListMultimap.create();
	public static Map<Identifier, Identifier> structureIDsToGroupIDs = new HashMap<Identifier, Identifier>();
	public static ListMultimap<Identifier, Identifier> groupIDsToStructureIDs = ArrayListMultimap.create();

	@Override
	public void onInitialize() {
		BiomeCompassConfig.load();
		StructureCompassConfig.load();

		ModGameRules.init();
		ModDataComponentTypes.init();
		ModScreenHandlerType.init();
		ModHandledScreens.init();
		ModItems.init();
		ModItemGroups.init();
		AutoSmeltingHandler.init();
		ChainingBreakableHandler.init();
		ExplorerHandler.init();
		DyeTransformer.EVENT.register(new DyeTransformer());
		ModServerTickEvent.init();

		PayloadTypeRegistry.playC2S().register(BiomeSearchPacket.PACKET_ID, BiomeSearchPacket.PACKET_CODEC);
		PayloadTypeRegistry.playC2S().register(BiomeTeleportPacket.PACKET_ID, BiomeTeleportPacket.PACKET_CODEC);
		PayloadTypeRegistry.playS2C().register(BiomeSyncPacket.PACKET_ID, BiomeSyncPacket.PACKET_CODEC);
		PayloadTypeRegistry.playC2S().register(StructureSearchPacket.PACKET_ID, StructureSearchPacket.PACKET_CODEC);
		PayloadTypeRegistry.playC2S().register(StructureTeleportPacket.PACKET_ID, StructureTeleportPacket.PACKET_CODEC);
		PayloadTypeRegistry.playS2C().register(StructureSyncPacket.PACKET_ID, StructureSyncPacket.PACKET_CODEC);
		
		ServerPlayNetworking.registerGlobalReceiver(BiomeSearchPacket.PACKET_ID, BiomeSearchPacket::apply);
		ServerPlayNetworking.registerGlobalReceiver(BiomeTeleportPacket.PACKET_ID, BiomeTeleportPacket::apply);
		ServerPlayNetworking.registerGlobalReceiver(StructureSearchPacket.PACKET_ID, StructureSearchPacket::apply);
		ServerPlayNetworking.registerGlobalReceiver(StructureTeleportPacket.PACKET_ID, StructureTeleportPacket::apply);
	}

}
