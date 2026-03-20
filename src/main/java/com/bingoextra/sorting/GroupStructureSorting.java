package com.bingoextra.sorting;

import com.bingoextra.BingoExtra;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class GroupStructureSorting implements IStructureSorting {
	
	@Override
	public int compare(Identifier id1, Identifier id2) {
		return BingoExtra.structureIDsToGroupIDs.get(id1).compareTo(BingoExtra.structureIDsToGroupIDs.get(id2));
	}

	@Override
	public Object getValue(Identifier id) {
		return BingoExtra.structureIDsToGroupIDs.get(id);
	}

	@Override
	public IStructureSorting next() {
		return new NameStructureSorting();
	}

	@Override
	public String getLocalizedName() {
		return I18n.translate("string.bingoextra.group");
	}

}
