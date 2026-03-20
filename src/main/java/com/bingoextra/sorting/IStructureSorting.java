package com.bingoextra.sorting;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;

import java.util.Comparator;

@Environment(EnvType.CLIENT)
public interface IStructureSorting extends Comparator<Identifier> {

	@Override
	public int compare(Identifier id1, Identifier id2);

	public Object getValue(Identifier id);

	public IStructureSorting next();

	public String getLocalizedName();

}