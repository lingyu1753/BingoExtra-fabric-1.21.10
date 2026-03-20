package com.bingoextra.gui;

import com.bingoextra.BingoExtra;
import com.bingoextra.item.StructureCompassItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class StructureCompassGuiWrapper {
	
	public static void openGUI(World world, PlayerEntity player, ItemStack stack) {
		MinecraftClient.getInstance().setScreen(new StructureCompassScreen(world, player, stack, (StructureCompassItem) stack.getItem(), BingoExtra.allowedStructureIDs));
	}

}
