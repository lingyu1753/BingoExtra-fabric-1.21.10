package com.bingoextra.mixin;

import com.bingoextra.config.StructureCompassConfig;
import com.bingoextra.item.StructureCompassItem;
import com.bingoextra.item.ModItems;
import com.bingoextra.utils.CompassState;
import com.bingoextra.utils.StructureCompassItemUtils;
import com.bingoextra.utils.StructureRenderUtils;
import com.bingoextra.utils.StructureUtils;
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
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(InGameHud.class)
public class StructureCompassHUDMixin {

	@Shadow
	@Final
	private MinecraftClient client;

	@Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V", at = @At(value = "TAIL"))
	private void renderCompassInfo(DrawContext context, RenderTickCounter tickCounter, CallbackInfo info) {
		if (client.player != null && !client.options.hudHidden && !client.getDebugHud().shouldShowDebugHud() && (client.currentScreen == null || (StructureCompassConfig.displayWithChatOpen && client.currentScreen instanceof ChatScreen))) {
			final PlayerEntity player = client.player;
			final ItemStack stack = StructureCompassItemUtils.getHeldItem(player, ModItems.STRUCTURE_COMPASS);
			if (stack != null && stack.getItem() instanceof StructureCompassItem) {
				final StructureCompassItem compass = (StructureCompassItem) stack.getItem();
				if (compass.getState(stack) == CompassState.SEARCHING) {
					StructureRenderUtils.drawConfiguredStringOnHUD(context, I18n.translate("string.bingoextra.status"), client.textRenderer, 5, 5, 0xffffffff, 0);
					StructureRenderUtils.drawConfiguredStringOnHUD(context, I18n.translate("string.bingoextra.searching"), client.textRenderer, 5, 5, 0xffaaaaaa, 1);

					StructureRenderUtils.drawConfiguredStringOnHUD(context, I18n.translate("string.bingoextra.structure"), client.textRenderer, 5, 5, 0xffffffff, 3);
					StructureRenderUtils.drawConfiguredStringOnHUD(context, StructureUtils.getStructureName(compass.getStructureID(stack)), client.textRenderer, 5, 5, 0xffaaaaaa, 4);
					
					StructureRenderUtils.drawConfiguredStringOnHUD(context, I18n.translate("string.bingoextra.radius"), client.textRenderer, 5, 5, 0xffffffff, 6);
 					StructureRenderUtils.drawConfiguredStringOnHUD(context, String.valueOf(compass.getSearchRadius(stack)), client.textRenderer, 5, 5, 0xffaaaaaa, 7);
				} else if (compass.getState(stack) == CompassState.FOUND) {
					StructureRenderUtils.drawConfiguredStringOnHUD(context, I18n.translate("string.bingoextra.status"), client.textRenderer, 5, 5, 0xffffffff, 0);
					StructureRenderUtils.drawConfiguredStringOnHUD(context, I18n.translate("string.bingoextra.found"), client.textRenderer, 5, 5, 0xffaaaaaa, 1);

					StructureRenderUtils.drawConfiguredStringOnHUD(context, I18n.translate("string.bingoextra.structure"), client.textRenderer, 5, 5, 0xffffffff, 3);
					StructureRenderUtils.drawConfiguredStringOnHUD(context, StructureUtils.getStructureName(compass.getStructureID(stack)), client.textRenderer, 5, 5, 0xffaaaaaa, 4);

					if (compass.shouldDisplayCoordinates(stack)) {
						StructureRenderUtils.drawConfiguredStringOnHUD(context, I18n.translate("string.bingoextra.coordinates"), client.textRenderer, 5, 5, 0xffffffff, 6);
						StructureRenderUtils.drawConfiguredStringOnHUD(context, compass.getFoundStructureX(stack) + ", " + compass.getFoundStructureZ(stack), client.textRenderer, 5, 5, 0xffaaaaaa, 7);

						StructureRenderUtils.drawConfiguredStringOnHUD(context, I18n.translate("string.bingoextra.distance"), client.textRenderer, 5, 5, 0xffffffff, 9);
						StructureRenderUtils.drawConfiguredStringOnHUD(context, String.valueOf(StructureUtils.getHorizontalDistanceToLocation(player, compass.getFoundStructureX(stack), compass.getFoundStructureZ(stack))), client.textRenderer, 5, 5, 0xffaaaaaa, 10);
					}
				} else if (compass.getState(stack) == CompassState.NOT_FOUND) {
					StructureRenderUtils.drawConfiguredStringOnHUD(context, I18n.translate("string.bingoextra.status"), client.textRenderer, 5, 5, 0xffffffff, 0);
					StructureRenderUtils.drawConfiguredStringOnHUD(context, I18n.translate("string.bingoextra.notFound"), client.textRenderer, 5, 5, 0xffaaaaaa, 1);

					StructureRenderUtils.drawConfiguredStringOnHUD(context, I18n.translate("string.bingoextra.structure"), client.textRenderer, 5, 5, 0xffffffff, 3);
					StructureRenderUtils.drawConfiguredStringOnHUD(context, StructureUtils.getStructureName(compass.getStructureID(stack)), client.textRenderer, 5, 5, 0xffaaaaaa, 4);

					StructureRenderUtils.drawConfiguredStringOnHUD(context, I18n.translate("string.bingoextra.radius"), client.textRenderer, 5, 5, 0xffffffff, 6);
					StructureRenderUtils.drawConfiguredStringOnHUD(context, String.valueOf(compass.getSearchRadius(stack)), client.textRenderer, 5, 5, 0xffaaaaaa, 7);
				}
			}
		}
	}

}