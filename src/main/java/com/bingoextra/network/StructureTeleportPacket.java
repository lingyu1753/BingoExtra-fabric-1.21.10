package com.bingoextra.network;

import com.bingoextra.BingoExtra;
import com.bingoextra.config.StructureCompassConfig;
import com.bingoextra.item.StructureCompassItem;
import com.bingoextra.item.ModItems;
import com.bingoextra.utils.CompassState;
import com.bingoextra.utils.StructureCompassItemUtils;
import com.bingoextra.utils.PlayerUtils;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public record StructureTeleportPacket() implements CustomPayload {

	public static final Id<StructureTeleportPacket> PACKET_ID = new Id<>(Identifier.of(BingoExtra.MOD_ID, "teleport"));
	
	public static final PacketCodec<RegistryByteBuf, StructureTeleportPacket> PACKET_CODEC = PacketCodec.of(StructureTeleportPacket::write, StructureTeleportPacket::read);

	public static StructureTeleportPacket read(RegistryByteBuf buf) {
		return new StructureTeleportPacket();
	}
	
	public void write(RegistryByteBuf buf) {
	}

	public static void apply(StructureTeleportPacket packet, ServerPlayNetworking.Context context) {
		context.server().execute(() -> {
			final ItemStack stack = StructureCompassItemUtils.getHeldItem(context.player(), ModItems.STRUCTURE_COMPASS);
			if (!stack.isEmpty()) {
				final StructureCompassItem explorersCompass = (StructureCompassItem) stack.getItem();
				if (StructureCompassConfig.allowTeleport && PlayerUtils.canTeleport(context.player())) {
					if (explorersCompass.getState(stack) == CompassState.FOUND) {
						final int x = explorersCompass.getFoundStructureX(stack);
						final int z = explorersCompass.getFoundStructureZ(stack);
						final int y = findValidTeleportHeight(context.player().getEntityWorld(), x, z);

						context.player().stopRiding();
						context.player().networkHandler.requestTeleport(x, y, z, context.player().getYaw(), context.player().getPitch());

						if (!context.player().isGliding()) {
							context.player().setVelocity(context.player().getVelocity().getX(), 0, context.player().getVelocity().getZ());
							context.player().setOnGround(true);
						}
					}
				} else {
					BingoExtra.LOGGER.warn("Player " + context.player().getDisplayName().getString() + " tried to teleport but does not have permission.");
				}
			}
		});
	}
	
	@Override
	public Id<? extends CustomPayload> getId() {
		return PACKET_ID;
	}

	private static int findValidTeleportHeight(World world, int x, int z) {
		int upY = world.getSeaLevel();
		int downY = world.getSeaLevel();
		while ((!world.isOutOfHeightLimit(upY) || !world.isOutOfHeightLimit(downY)) && !(isValidTeleportPosition(world, new BlockPos(x, upY, z)) || isValidTeleportPosition(world, new BlockPos(x, downY, z)))) {
			upY++;
			downY--;
		}
		BlockPos upPos = new BlockPos(x, upY, z);
		BlockPos downPos = new BlockPos(x, downY, z);
		if (isValidTeleportPosition(world, upPos)) {
			return upY;
		}
		if (isValidTeleportPosition(world, downPos)) {
			return downY;
		}
		return 256;
	}
	
	private static boolean isValidTeleportPosition(World world, BlockPos pos) {
		return isFree(world, pos) && isFree(world, pos.up()) && !isFree(world, pos.down());
	}
	
	private static boolean isFree(World world, BlockPos pos) {
		return world.getBlockState(pos).isAir() || world.getBlockState(pos).isIn(BlockTags.FIRE) || world.getBlockState(pos).isLiquid() || world.getBlockState(pos).isReplaceable();
	}

}
