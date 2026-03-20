package com.bingoextra.utils;

import com.mojang.serialization.MapCodec;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.item.property.numeric.NumericProperty;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.ItemStack;
import net.minecraft.util.HeldItemContext;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class StructureCompassAngle implements NumericProperty {

	public static final MapCodec<StructureCompassAngle> MAP_CODEC = MapCodec.unit(new StructureCompassAngle());
	private final StructureCompassAngleState state;

	public StructureCompassAngle() {
		this(new StructureCompassAngleState());
	}

	private StructureCompassAngle(StructureCompassAngleState state) {
		this.state = state;
	}

	@Override
	public float getValue(ItemStack stack, @Nullable ClientWorld level, @Nullable HeldItemContext context, int seed) {
		return state.getValue(stack, level, context, seed);
	}

	@Override
	public MapCodec<StructureCompassAngle> getCodec() {
		return MAP_CODEC;
	}

}