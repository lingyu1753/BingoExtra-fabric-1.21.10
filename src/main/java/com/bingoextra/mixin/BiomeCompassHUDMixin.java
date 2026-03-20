package com.bingoextra.mixin;

import com.bingoextra.item.BiomeCompassItem;
import com.bingoextra.utils.CompassState;
import com.bingoextra.utils.BiomeCompassItemUtils;
import com.bingoextra.utils.BiomeRenderUtils;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.bingoextra.config.BiomeCompassConfig;
import com.bingoextra.utils.BiomeUtils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
@Mixin(InGameHud.class)
public class BiomeCompassHUDMixin {
	
	@Shadow
	@Final
	private MinecraftClient client;

	@Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V", at = @At(value = "TAIL"))
	private void renderCompassInfo(DrawContext context, RenderTickCounter tickCounter, CallbackInfo info) {
		if (client.player != null && client.world != null && !client.options.hudHidden && !client.getDebugHud().shouldShowDebugHud() && (client.currentScreen == null || (BiomeCompassConfig.displayWithChatOpen && client.currentScreen instanceof ChatScreen))) {
			final PlayerEntity player = client.player;
			final ItemStack stack = BiomeCompassItemUtils.getHeldNatureCompass(player);
			if (stack != null && stack.getItem() instanceof BiomeCompassItem) {
				final BiomeCompassItem compass = (BiomeCompassItem) stack.getItem();
				if (compass.getState(stack) == CompassState.SEARCHING) {
					BiomeRenderUtils.drawConfiguredStringOnHUD(context, I18n.translate("string.bingoextra.status"), client.textRenderer, 5, 5, 0xffffffff, 0);
					BiomeRenderUtils.drawConfiguredStringOnHUD(context, I18n.translate("string.bingoextra.searching"), client.textRenderer, 5, 5, 0xffaaaaaa, 1);
	
					BiomeRenderUtils.drawConfiguredStringOnHUD(context, I18n.translate("string.bingoextra.biome"), client.textRenderer, 5, 5, 0xffffffff, 3);
					BiomeRenderUtils.drawConfiguredStringOnHUD(context, BiomeUtils.getBiomeName(client.world, compass.getBiomeID(stack)), client.textRenderer, 5, 5, 0xffaaaaaa, 4);
	
					BiomeRenderUtils.drawConfiguredStringOnHUD(context, I18n.translate("string.bingoextra.radius"), client.textRenderer, 5, 5, 0xffffffff, 6);
 					BiomeRenderUtils.drawConfiguredStringOnHUD(context, String.valueOf(compass.getSearchRadius(stack)), client.textRenderer, 5, 5, 0xffaaaaaa, 7);
				} else if (compass.getState(stack) == CompassState.FOUND) {
					BiomeRenderUtils.drawConfiguredStringOnHUD(context, I18n.translate("string.bingoextra.status"), client.textRenderer, 5, 5, 0xffffffff, 0);
					BiomeRenderUtils.drawConfiguredStringOnHUD(context, I18n.translate("string.bingoextra.found"), client.textRenderer, 5, 5, 0xffaaaaaa, 1);
	
					BiomeRenderUtils.drawConfiguredStringOnHUD(context, I18n.translate("string.bingoextra.biome"), client.textRenderer, 5, 5, 0xffffffff, 3);
					BiomeRenderUtils.drawConfiguredStringOnHUD(context, BiomeUtils.getBiomeName(client.world, compass.getBiomeID(stack)), client.textRenderer, 5, 5, 0xffaaaaaa, 4);
	
					if (compass.shouldDisplayCoordinates(stack)) {
						BiomeRenderUtils.drawConfiguredStringOnHUD(context, I18n.translate("string.bingoextra.coordinates"), client.textRenderer, 5, 5, 0xffffffff, 6);
						BiomeRenderUtils.drawConfiguredStringOnHUD(context, compass.getFoundBiomeX(stack) + ", " + compass.getFoundBiomeZ(stack), client.textRenderer, 5, 5, 0xffaaaaaa, 7);
	
						BiomeRenderUtils.drawConfiguredStringOnHUD(context, I18n.translate("string.bingoextra.distance"), client.textRenderer, 5, 5, 0xffffffff, 9);
						BiomeRenderUtils.drawConfiguredStringOnHUD(context, String.valueOf(BiomeUtils.getDistanceToBiome(player, compass.getFoundBiomeX(stack), compass.getFoundBiomeZ(stack))), client.textRenderer, 5, 5, 0xffaaaaaa, 10);
					}
				} else if (compass.getState(stack) == CompassState.NOT_FOUND) {
					BiomeRenderUtils.drawConfiguredStringOnHUD(context, I18n.translate("string.bingoextra.status"), client.textRenderer, 5, 5, 0xffffffff, 0);
					BiomeRenderUtils.drawConfiguredStringOnHUD(context, I18n.translate("string.bingoextra.notFound"), client.textRenderer, 5, 5, 0xffaaaaaa, 1);
	
					BiomeRenderUtils.drawConfiguredStringOnHUD(context, I18n.translate("string.bingoextra.biome"), client.textRenderer, 5, 5, 0xffffffff, 3);
					BiomeRenderUtils.drawConfiguredStringOnHUD(context, BiomeUtils.getBiomeName(client.world, compass.getBiomeID(stack)), client.textRenderer, 5, 5, 0xffaaaaaa, 4);
	
					BiomeRenderUtils.drawConfiguredStringOnHUD(context, I18n.translate("string.bingoextra.radius"), client.textRenderer, 5, 5, 0xffffffff, 6);
					BiomeRenderUtils.drawConfiguredStringOnHUD(context, String.valueOf(compass.getSearchRadius(stack)), client.textRenderer, 5, 5, 0xffaaaaaa, 7);
	
					BiomeRenderUtils.drawConfiguredStringOnHUD(context, I18n.translate("string.bingoextra.samples"), client.textRenderer, 5, 5, 0xffffffff, 9);
					BiomeRenderUtils.drawConfiguredStringOnHUD(context, String.valueOf(compass.getSamples(stack)), client.textRenderer, 5, 5, 0xffaaaaaa, 10);
				}
			}
		}
	}
	
}