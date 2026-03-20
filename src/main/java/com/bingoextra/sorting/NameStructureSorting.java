package com.bingoextra.sorting;

import com.bingoextra.utils.StructureUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class NameStructureSorting implements IStructureSorting {
	
	@Override
	public int compare(Identifier id1, Identifier id2) {
		return StructureUtils.getStructureName(id1).compareTo(StructureUtils.getStructureName(id2));
	}

	@Override
	public Object getValue(Identifier id) {
		return StructureUtils.getStructureName(id);
	}

	@Override
	public IStructureSorting next() {
		return new SourceStructureSorting();
	}

	@Override
	public String getLocalizedName() {
		return I18n.translate("string.bingoextra.name");
	}

}
