package com.bingoextra.network;

import java.util.ArrayList;
import java.util.List;

import com.bingoextra.BingoExtra;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.ListMultimap;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record BiomeSyncPacket(boolean canTeleport, List<Identifier> allowedBiomeIDs, ListMultimap<Identifier, Identifier> dimensionIDsForAllowedBiomeIDs) implements CustomPayload {

	public static final CustomPayload.Id<BiomeSyncPacket> PACKET_ID = new CustomPayload.Id<>(Identifier.of(BingoExtra.MOD_ID, "biome_sync"));
	
	public static final PacketCodec<RegistryByteBuf, BiomeSyncPacket> PACKET_CODEC = PacketCodec.of(BiomeSyncPacket::write, BiomeSyncPacket::read);

	public static BiomeSyncPacket read(RegistryByteBuf buf) {
		boolean canTeleport = buf.readBoolean();
		List<Identifier>allowedBiomeIDs = new ArrayList<Identifier>();
		ListMultimap<Identifier, Identifier> dimensionIDsForAllowedBiomeIDs = ArrayListMultimap.create();
		int size = buf.readInt();
		for (int i = 0; i < size; i++) {
			Identifier biomeID = buf.readIdentifier();
			int numDimensions = buf.readInt();
			List<Identifier> dimensionIDs = new ArrayList<Identifier>();
			for (int j = 0; j < numDimensions; j++) {
				dimensionIDs.add(buf.readIdentifier());
			}

			if (biomeID != null) {
				allowedBiomeIDs.add(biomeID);
				dimensionIDsForAllowedBiomeIDs.putAll(biomeID, dimensionIDs);
			}
		}
		
		return new BiomeSyncPacket(canTeleport, allowedBiomeIDs, dimensionIDsForAllowedBiomeIDs);
	}
	
	public void write(RegistryByteBuf buf) {
		buf.writeBoolean(canTeleport);
		buf.writeInt(allowedBiomeIDs.size());
		for (Identifier biomeID : allowedBiomeIDs) {
			buf.writeIdentifier(biomeID);
			List<Identifier> dimensionIDs = dimensionIDsForAllowedBiomeIDs.get(biomeID);
			buf.writeInt(dimensionIDs.size());
			for (Identifier dimensionID : dimensionIDs) {
				buf.writeIdentifier(dimensionID);
			}
		}
	}
	
	@Override
    public Id<? extends CustomPayload> getId() {
        return PACKET_ID;
    }

    public static void apply(BiomeSyncPacket packet, ClientPlayNetworking.Context context) {
		context.client().execute(() -> {
            BingoExtra.canTeleport = packet.canTeleport();
            BingoExtra.allowedBiomes = packet.allowedBiomeIDs();
            BingoExtra.dimensionIDsForAllowedBiomeIDs = packet.dimensionIDsForAllowedBiomeIDs();
		});
	}

}