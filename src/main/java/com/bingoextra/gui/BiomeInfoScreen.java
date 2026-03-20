package com.bingoextra.gui;

import com.bingoextra.utils.BiomeUtils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
import net.minecraft.world.biome.Biome;

@Environment(EnvType.CLIENT)
public class BiomeInfoScreen extends Screen {

	private BiomeCompassScreen parentScreen;
	private Biome biome;
	private ButtonWidget searchButton;
	private ButtonWidget backButton;
	private String source;
	private String tags;
	//private String precipitation;
	private String temperature;
	private String rainfall;
	//private String highHumidity;

	public BiomeInfoScreen(BiomeCompassScreen parentScreen, Biome biome) {
		super(Text.translatable(BiomeUtils.getBiomeNameForDisplay(parentScreen.world, biome)));
		this.parentScreen = parentScreen;
		this.biome = biome;

		source = BiomeUtils.getBiomeSource(parentScreen.world, biome);
		
		tags = BiomeUtils.getBiomeTags(parentScreen.world, biome);
		
		if (biome.getTemperature() <= 0.5) {
			temperature = I18n.translate("string.bingoextra.cold");
		} else if (biome.getTemperature() <= 1.5) {
			temperature = I18n.translate("string.bingoextra.medium");
		} else {
			temperature = I18n.translate("string.bingoextra.warm");
		}

		if (biome.weather.downfall() <= 0) {
			rainfall = I18n.translate("string.bingoextra.none");
		} else if (biome.weather.downfall() < 0.2) {
			rainfall = I18n.translate("string.bingoextra.veryLow");
		} else if (biome.weather.downfall() < 0.3) {
			rainfall = I18n.translate("string.bingoextra.low");
		} else if (biome.weather.downfall() < 0.5) {
			rainfall = I18n.translate("string.bingoextra.average");
		} else if (biome.weather.downfall() < 0.85) {
			rainfall = I18n.translate("string.bingoextra.high");
		} else {
			rainfall = I18n.translate("string.bingoextra.veryHigh");
		}
	}

	@Override
	public void init() {
		clearChildren();
		setupButtons();
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float partialTicks) {
		super.render(context, mouseX, mouseY, partialTicks);
		
		context.drawText(textRenderer, BiomeUtils.getBiomeNameForDisplay(parentScreen.world, biome), (width / 2) - (textRenderer.getWidth(BiomeUtils.getBiomeNameForDisplay(parentScreen.world, biome)) / 2), 20, 0xffffffff, false);

		context.drawText(textRenderer, Text.translatable("string.bingoextra.source"), width / 2 - 100, 40, 0xffffffff, false);
		context.drawText(textRenderer, source, width / 2 - 100, 50, 0xff808080, false);
		
		int tagsMaxWidth = width / 2 - 50; // Margin of 10 on the right side
		String tagsLine = tags;
		if (textRenderer.getWidth(tagsLine) > tagsMaxWidth) {
			tagsLine = textRenderer.trimToWidth(tagsLine + "...", tagsMaxWidth) + "...";
		}

		context.drawText(textRenderer, Text.translatable("string.bingoextra.tags"), width / 2 + 40, 40, 0xffffffff, false);
		context.drawText(textRenderer, tagsLine, width / 2 + 40, 50, 0xff808080, false);

		//context.drawText(textRenderer, Text.translatable("string.bingoextra.precipitation"), width / 2 - 100, 70, 0xffffffff, false);
		//context.drawText(textRenderer, precipitation, width / 2 - 100, 80, 0xff808080, false);
		
		context.drawText(textRenderer, Text.translatable("string.bingoextra.rainfall"), width / 2 + 40, 70, 0xffffffff, false);
		context.drawText(textRenderer, rainfall, width / 2 + 40, 80, 0xff808080, false);
		
		context.drawText(textRenderer, Text.translatable("string.bingoextra.temperature"), width / 2 - 100, 100, 0xffffffff, false);
		context.drawText(textRenderer, temperature, width / 2 - 100, 110, 0xff808080, false);
		
		//context.drawText(textRenderer, Text.translatable("string.bingoextra.highHumidity"), width / 2 + 40, 100, 0xffffffff, false);
		//context.drawText(textRenderer, highHumidity, width / 2 + 40, 110, 0xff808080, false);
	}

	private void setupButtons() {
		backButton = addDrawableChild(new BiomeCompassTransparentButton(10, height - 30, 110, 20, Text.translatable("string.bingoextra.back"), (button) -> {
			client.setScreen(parentScreen);
		}));
		searchButton = addDrawableChild(new BiomeCompassTransparentButton(width - 120, height - 30, 110, 20, Text.translatable("string.bingoextra.search"), (button) -> {
			parentScreen.searchForBiome(biome);
		}));
	}

}