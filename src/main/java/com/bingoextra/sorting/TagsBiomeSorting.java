package com.bingoextra.sorting;

import com.bingoextra.utils.BiomeUtils;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.world.biome.Biome;

public class TagsBiomeSorting implements IBiomeSorting<String> {
	
	private static final MinecraftClient client = MinecraftClient.getInstance();
	
	@Override
	public int compare(Biome biome1, Biome biome2) {
		return getValue(biome1).compareTo(getValue(biome2));
	}

	@Override
	public String getValue(Biome biome) {
		if (client.world != null) {
			return BiomeUtils.getBiomeTags(client.world, biome);
		}
		return "";
	}

	@Override
	public IBiomeSorting<?> next() {
		return new DimensionBiomeSorting();
	}

	@Override
	public String getLocalizedName() {
		return I18n.translate("string.bingoextra.tags");
	}

}