package com.bingoextra.utils;

import com.mojang.serialization.MapCodec;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.item.property.numeric.NumericProperty;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.ItemStack;
import net.minecraft.util.HeldItemContext;

@Environment(EnvType.CLIENT)
public class BiomeCompassAngle implements NumericProperty {

	public static final MapCodec<BiomeCompassAngle> MAP_CODEC = MapCodec.unit(new BiomeCompassAngle());
	private final BiomeCompassAngleState state;

	public BiomeCompassAngle() {
		this(new BiomeCompassAngleState());
	}

	private BiomeCompassAngle(BiomeCompassAngleState state) {
		this.state = state;
	}
	
	@Override
	public float getValue(ItemStack stack, ClientWorld world, HeldItemContext context, int seed) {
		return state.getValue(stack, world, context, seed);
	}

	@Override
	public MapCodec<BiomeCompassAngle> getCodec() {
		return MAP_CODEC;
	}

}