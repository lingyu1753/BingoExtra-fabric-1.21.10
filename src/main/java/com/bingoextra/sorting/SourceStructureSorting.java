package com.bingoextra.sorting;

import com.bingoextra.utils.StructureUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class SourceStructureSorting implements IStructureSorting {
	
	@Override
	public int compare(Identifier id1, Identifier id2) {
		return StructureUtils.getStructureSource(id1).compareTo(StructureUtils.getStructureSource(id2));
	}

	@Override
	public Object getValue(Identifier id) {
		return StructureUtils.getStructureSource(id);
	}

	@Override
	public IStructureSorting next() {
		return new DimensionStructureSorting();
	}

	@Override
	public String getLocalizedName() {
		return I18n.translate("string.bingoextra.source");
	}

}
