package com.bingoextra.network;

import com.bingoextra.BingoExtra;
import com.bingoextra.item.BiomeCompassItem;
import com.bingoextra.utils.BiomeCompassItemUtils;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public record BiomeSearchPacket(Identifier biomeID, BlockPos pos) implements CustomPayload {
	
	public static final CustomPayload.Id<BiomeSearchPacket> PACKET_ID = new CustomPayload.Id<>(Identifier.of(BingoExtra.MOD_ID, "biome_search"));
	
	public static final PacketCodec<RegistryByteBuf, BiomeSearchPacket> PACKET_CODEC = PacketCodec.of(BiomeSearchPacket::write, BiomeSearchPacket::read);
	
	public static BiomeSearchPacket read(RegistryByteBuf buf) {
		return new BiomeSearchPacket(buf.readIdentifier(), buf.readBlockPos());
	}
	
	public void write(RegistryByteBuf buf) {
		buf.writeIdentifier(biomeID);
		buf.writeBlockPos(pos);
	}
	
	@Override
    public Id<? extends CustomPayload> getId() {
        return PACKET_ID;
    }

    public static void apply(BiomeSearchPacket packet, ServerPlayNetworking.Context context) {
    	context.server().execute(() -> {
	    	final ItemStack stack = BiomeCompassItemUtils.getHeldNatureCompass(context.player());
			if (!stack.isEmpty()) {
				final BiomeCompassItem natureCompass = (BiomeCompassItem) stack.getItem();
				final ServerWorld world = context.player().getEntityWorld();
				natureCompass.searchForBiome(world, context.player(), packet.biomeID(), packet.pos(), stack);
			}
		});
	}

}