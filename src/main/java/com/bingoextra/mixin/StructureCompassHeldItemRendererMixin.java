package com.bingoextra.mixin;

import com.bingoextra.item.StructureCompassItem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(HeldItemRenderer.class)
public class StructureCompassHeldItemRendererMixin {

	@Shadow
	private ItemStack mainHand;

	@Shadow
	private ItemStack offHand;

	@Shadow
	@Final
	private MinecraftClient client;

	@Inject(method = "updateHeldItems()V", at = @At("HEAD"))
	private void cancelCompassAnimation(CallbackInfo ci) {
		ItemStack newMainStack = client.player.getMainHandStack();
		if (newMainStack.getItem() instanceof StructureCompassItem && mainHand.getItem() instanceof StructureCompassItem) {
			StructureCompassItem newMainCompass = (StructureCompassItem) newMainStack.getItem();
			StructureCompassItem mainCompass = (StructureCompassItem) mainHand.getItem();
			if (newMainCompass.getState(newMainStack) == mainCompass.getState(mainHand)) {
				mainHand = newMainStack;
			}
		}

		ItemStack newOffStack = client.player.getOffHandStack();
		if (newOffStack.getItem() instanceof StructureCompassItem && offHand.getItem() instanceof StructureCompassItem) {
			StructureCompassItem newOffCompass = (StructureCompassItem) newOffStack.getItem();
			StructureCompassItem offCompass = (StructureCompassItem) offHand.getItem();
			if (newOffCompass.getState(newOffStack) == offCompass.getState(offHand)) {
				offHand = newOffStack;
			}
		}
	}

}