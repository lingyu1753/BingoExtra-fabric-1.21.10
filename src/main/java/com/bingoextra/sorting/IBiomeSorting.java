package com.bingoextra.sorting;

import java.util.Comparator;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.biome.Biome;

@Environment(EnvType.CLIENT)
public interface IBiomeSorting<T> extends Comparator<Biome> {

	@Override
	public int compare(Biome biome1, Biome biome2);

	public T getValue(Biome biome);

	public IBiomeSorting<?> next();

	public String getLocalizedName();

}