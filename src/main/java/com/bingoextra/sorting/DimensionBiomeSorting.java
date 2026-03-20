package com.bingoextra.sorting;

import com.bingoextra.BingoExtra;
import com.bingoextra.utils.BiomeUtils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.Identifier;
import net.minecraft.world.biome.Biome;

@Environment(EnvType.CLIENT)
public class DimensionBiomeSorting implements IBiomeSorting<String> {
	
	private static final MinecraftClient client = MinecraftClient.getInstance();

	@Override
	public int compare(Biome biome1, Biome biome2) {
		return getValue(biome1).compareTo(getValue(biome2));
	}

	@Override
	public String getValue(Biome biome) {
		if (client.world != null) {
			Identifier biomeID = BiomeUtils.getIdentifierForBiome(client.world, biome);
			if (biomeID != null) {
				return BiomeUtils.dimensionKeysToString(BingoExtra.dimensionIDsForAllowedBiomeIDs.get(biomeID));
			}
		}
		return "";
	}

	@Override
	public IBiomeSorting<?> next() {
		return new RainfallBiomeSorting();
	}

	@Override
	public String getLocalizedName() {
		return I18n.translate("string.bingoextra.dimension");
	}

}