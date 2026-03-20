package com.bingoextra.item;

import java.util.List;
import java.util.Optional;

import com.bingoextra.component.ModDataComponentTypes;
import com.bingoextra.gui.BiomeCompassGuiWrapper;
import com.bingoextra.network.BiomeSyncPacket;
import com.bingoextra.utils.BiomeCompassItemUtils;
import com.bingoextra.workers.BiomeSearchWorker;
import com.bingoextra.config.BiomeCompassConfig;
import com.bingoextra.utils.BiomeUtils;
import com.bingoextra.utils.CompassState;
import com.bingoextra.utils.PlayerUtils;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LodestoneTrackerComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import org.jetbrains.annotations.Nullable;

public class BiomeCompassItem extends Item {
	private BiomeSearchWorker worker;
	
	public BiomeCompassItem(Settings settings) {
        super(settings.maxCount(1));
    }
	
	@Override
    public ActionResult use(World world, PlayerEntity player, Hand hand) {
		if (world.isClient()) {
			final ItemStack stack = BiomeCompassItemUtils.getHeldNatureCompass(player);
			if (!stack.getComponents().contains(ModDataComponentTypes.DISPLAY_COORDS)) BiomeCompassGuiWrapper.openGUI(world, player, stack);
		} else {
			final ServerWorld serverWorld = (ServerWorld) world;
			final ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;
			final boolean canTeleport = BiomeCompassConfig.allowTeleport && PlayerUtils.canTeleport(player);
			final List<Identifier> allowedBiomeIDs = BiomeUtils.getAllowedBiomeIDs(world);
			ServerPlayNetworking.send(serverPlayer, new BiomeSyncPacket(canTeleport, allowedBiomeIDs, BiomeUtils.getGeneratingDimensionsForAllowedBiomes(serverWorld)));
		}
		//if (!player.isSneaking()) {
		//} else {
		//	if (worker != null) {
		//		worker.stop();
		//		worker = null;
		//	}
		//	setState(player.getStackInHand(hand), null, CompassState.INACTIVE, player);
		//}
		return ActionResult.CONSUME;
	}

	public void searchForBiome(ServerWorld world, PlayerEntity player, Identifier biomeID, BlockPos pos, ItemStack stack) {
		stack.remove(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE);
		setSearching(stack, biomeID, player);
		Optional<Biome> optionalBiome = BiomeUtils.getBiomeForIdentifier(world, biomeID);
 		if (optionalBiome.isPresent()) {
 			if (worker != null) worker.stop();
 			worker = new BiomeSearchWorker(world, player, stack, optionalBiome.get(), pos);
 			worker.start();
 		}
	}
	
	public void succeed(ItemStack stack, PlayerEntity player, int x, int z, int samples, boolean displayCoordinates) {
		setFound(stack, x, z, samples, player);
		setDisplayCoordinates(stack, displayCoordinates);
		stack.set(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
		worker = null;
	}
	
	public void fail(ItemStack stack, PlayerEntity player, int searchRadius, int samples) {
		setNotFound(stack, player, searchRadius, samples);
		stack.remove(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE);
		worker = null;
	}

	public boolean isActive(ItemStack stack) {
		if (BiomeCompassItemUtils.isCompass(stack)) {
			return getState(stack) != CompassState.INACTIVE;
		}

		return false;
	}

	public void setSearching(ItemStack stack, Identifier biomeID, PlayerEntity player) {
		if (BiomeCompassItemUtils.isCompass(stack)) {
			stack.set(ModDataComponentTypes.BIOME_ID, biomeID.toString());
			stack.set(ModDataComponentTypes.COMPASS_STATE, CompassState.SEARCHING.getID());
			stack.set(ModDataComponentTypes.SEARCH_RADIUS, 0);
		}
	}

	public void setFound(ItemStack stack, int x, int z, int samples, PlayerEntity player) {
		if (BiomeCompassItemUtils.isCompass(stack)) {
			stack.set(ModDataComponentTypes.COMPASS_STATE, CompassState.FOUND.getID());
			stack.set(ModDataComponentTypes.FOUND_X, x);
			stack.set(ModDataComponentTypes.FOUND_Z, z);
			stack.set(ModDataComponentTypes.SAMPLE, samples);
		}
	}

	public void setNotFound(ItemStack stack, PlayerEntity player, int searchRadius, int samples) {
		if (BiomeCompassItemUtils.isCompass(stack)) {
			stack.set(ModDataComponentTypes.COMPASS_STATE, CompassState.NOT_FOUND.getID());
			stack.set(ModDataComponentTypes.SEARCH_RADIUS, searchRadius);
			stack.set(ModDataComponentTypes.SAMPLE, samples);
		}
	}

	public void setInactive(ItemStack stack, PlayerEntity player) {
		if (BiomeCompassItemUtils.isCompass(stack)) {
			stack.set(ModDataComponentTypes.COMPASS_STATE, CompassState.INACTIVE.getID());
		}
	}

	public void setState(ItemStack stack, BlockPos pos, CompassState state, PlayerEntity player) {
		if (BiomeCompassItemUtils.isCompass(stack)) {
			stack.set(ModDataComponentTypes.COMPASS_STATE, state.getID());
		}
	}
	
	public void setDisplayCoordinates(ItemStack stack, boolean displayPosition) {
  		if (BiomeCompassItemUtils.isCompass(stack)) {
  			stack.set(ModDataComponentTypes.DISPLAY_COORDS, displayPosition);
  		}
  	}

	public void setFoundBiomeX(ItemStack stack, int x, PlayerEntity player) {
		if (BiomeCompassItemUtils.isCompass(stack)) {
			stack.set(ModDataComponentTypes.FOUND_X, x);
		}
	}

	public void setFoundBiomeZ(ItemStack stack, int z, PlayerEntity player) {
		if (BiomeCompassItemUtils.isCompass(stack)) {
			stack.set(ModDataComponentTypes.FOUND_Z, z);
		}
	}

	public void setBiomeID(ItemStack stack, Identifier biomeID, PlayerEntity player) {
		if (BiomeCompassItemUtils.isCompass(stack)) {
			stack.set(ModDataComponentTypes.BIOME_ID, biomeID.toString());
		}
	}

	public void setSearchRadius(ItemStack stack, int searchRadius, PlayerEntity player) {
		if (BiomeCompassItemUtils.isCompass(stack)) {
			stack.set(ModDataComponentTypes.SEARCH_RADIUS, searchRadius);
		}
	}

	public void setSamples(ItemStack stack, int samples, PlayerEntity player) {
		if (BiomeCompassItemUtils.isCompass(stack)) {
			stack.set(ModDataComponentTypes.SAMPLE, samples);
		}
	}

	public CompassState getState(ItemStack stack) {
		if (BiomeCompassItemUtils.isCompass(stack) && stack.contains(ModDataComponentTypes.COMPASS_STATE)) {
			return CompassState.fromID(stack.get(ModDataComponentTypes.COMPASS_STATE));
		}

		return null;
	}

	public int getFoundBiomeX(ItemStack stack) {
		if (BiomeCompassItemUtils.isCompass(stack) && stack.contains(ModDataComponentTypes.FOUND_X)) {
			return stack.get(ModDataComponentTypes.FOUND_X);
		}

		return 0;
	}

	public int getFoundBiomeZ(ItemStack stack) {
		if (BiomeCompassItemUtils.isCompass(stack) && stack.contains(ModDataComponentTypes.FOUND_Z)) {
			return stack.get(ModDataComponentTypes.FOUND_Z);
		}

		return 0;
	}

	public Identifier getBiomeID(ItemStack stack) {
		if (BiomeCompassItemUtils.isCompass(stack) && stack.contains(ModDataComponentTypes.BIOME_ID)) {
			return Identifier.of(stack.get(ModDataComponentTypes.BIOME_ID));
		}

		return Identifier.of("", "");
	}

	public int getSearchRadius(ItemStack stack) {
		if (BiomeCompassItemUtils.isCompass(stack) && stack.contains(ModDataComponentTypes.SEARCH_RADIUS)) {
			return stack.get(ModDataComponentTypes.SEARCH_RADIUS);
		}

		return -1;
	}

	public int getSamples(ItemStack stack) {
		if (BiomeCompassItemUtils.isCompass(stack) && stack.contains(ModDataComponentTypes.SAMPLE)) {
			return stack.get(ModDataComponentTypes.SAMPLE);
		}

		return -1;
	}
	
	public boolean shouldDisplayCoordinates(ItemStack stack) {
  		if (BiomeCompassItemUtils.isCompass(stack) && stack.contains(ModDataComponentTypes.DISPLAY_COORDS)) {
  			return stack.get(ModDataComponentTypes.DISPLAY_COORDS);
  		}

  		return true;
  	}

	public int getDistanceToBiome(PlayerEntity player, ItemStack stack) {
		return BiomeUtils.getDistanceToBiome(player, getFoundBiomeX(stack), getFoundBiomeZ(stack));
	}

}
