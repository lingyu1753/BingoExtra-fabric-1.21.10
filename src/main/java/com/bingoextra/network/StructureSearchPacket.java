package com.bingoextra.network;

import com.bingoextra.BingoExtra;
import com.bingoextra.item.StructureCompassItem;
import com.bingoextra.item.ModItems;
import com.bingoextra.utils.StructureCompassItemUtils;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;

public record StructureSearchPacket(Identifier groupID, List<Identifier> structureIDs, BlockPos pos) implements CustomPayload {
	
	public static final Id<StructureSearchPacket> PACKET_ID = new Id<>(Identifier.of(BingoExtra.MOD_ID, "search"));
	
	public static final PacketCodec<RegistryByteBuf, StructureSearchPacket> PACKET_CODEC = PacketCodec.of(StructureSearchPacket::write, StructureSearchPacket::read);
	
	public static StructureSearchPacket read(RegistryByteBuf buf) {
		final Identifier groupID = buf.readIdentifier();
		final int numStructures = buf.readInt();
		final List<Identifier> structureIDs = new ArrayList<Identifier>();
		for (int i = 0; i < numStructures; i++) {
			structureIDs.add(buf.readIdentifier());
		}
		final BlockPos pos = buf.readBlockPos();
		return new StructureSearchPacket(groupID, structureIDs, pos);
	}
	
	public void write(RegistryByteBuf buf) {
		buf.writeIdentifier(groupID);
		buf.writeInt(structureIDs.size());
		for (Identifier id : structureIDs) {
			buf.writeIdentifier(id);
		}
		buf.writeBlockPos(pos);
	}
	
	@Override
	public Id<? extends CustomPayload> getId() {
		return PACKET_ID;
	}

	public static void apply(StructureSearchPacket packet, ServerPlayNetworking.Context context) {
		context.server().execute(() -> {
			final ItemStack stack = StructureCompassItemUtils.getHeldItem(context.player(), ModItems.STRUCTURE_COMPASS);
			if (!stack.isEmpty()) {
				final StructureCompassItem explorersCompass = (StructureCompassItem) stack.getItem();
				explorersCompass.searchForStructure(context.player().getEntityWorld(), context.player(), packet.groupID, packet.structureIDs, packet.pos, stack);
			}
		});
	}

}
