package com.bingoextra.sorting;

import com.bingoextra.BingoExtra;
import com.bingoextra.utils.StructureUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class DimensionStructureSorting implements IStructureSorting {
	
	@Override
	public int compare(Identifier id1, Identifier id2) {
		return StructureUtils.structureDimensionsToString(BingoExtra.allowedStructureIDsToDimensionIDs.get(id1)).compareTo(StructureUtils.structureDimensionsToString(BingoExtra.allowedStructureIDsToDimensionIDs.get(id2)));
	}

	@Override
	public Object getValue(Identifier id) {
		return StructureUtils.structureDimensionsToString(BingoExtra.allowedStructureIDsToDimensionIDs.get(id));
	}

	@Override
	public IStructureSorting next() {
		return new GroupStructureSorting();
	}

	@Override
	public String getLocalizedName() {
		return I18n.translate("string.bingoextra.dimension");
	}

}
