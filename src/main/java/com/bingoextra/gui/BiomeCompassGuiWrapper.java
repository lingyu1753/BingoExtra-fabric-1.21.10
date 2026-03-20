package com.bingoextra.gui;

import com.bingoextra.BingoExtra;
import com.bingoextra.item.BiomeCompassItem;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class BiomeCompassGuiWrapper {
	
	public static void openGUI(World world, PlayerEntity player, ItemStack stack) {
		MinecraftClient.getInstance().setScreen(new BiomeCompassScreen(world, player, stack, (BiomeCompassItem) stack.getItem(), BingoExtra.allowedBiomes));
	}
}
