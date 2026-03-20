package com.bingoextra.item;

import com.bingoextra.component.ModDataComponentTypes;
import com.bingoextra.config.StructureCompassConfig;
import com.bingoextra.gui.StructureCompassGuiWrapper;
import com.bingoextra.network.StructureSyncPacket;
import com.bingoextra.utils.CompassState;
import com.bingoextra.utils.StructureCompassItemUtils;
import com.bingoextra.utils.PlayerUtils;
import com.bingoextra.utils.StructureUtils;
import com.bingoextra.workers.StructureSearchWorkerManager;
import com.google.common.collect.ListMultimap;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.Structure;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class StructureCompassItem extends Item {
	
	private StructureSearchWorkerManager workerManager;

	public StructureCompassItem(Settings settings) {
		super(settings.maxCount(1));
		workerManager = new StructureSearchWorkerManager();
	}

	@Override
	public ActionResult use(World world, PlayerEntity player, Hand hand) {
		if (world.isClient()) {
			final ItemStack stack = StructureCompassItemUtils.getHeldItem(player, ModItems.STRUCTURE_COMPASS);
			if (!stack.getComponents().contains(ModDataComponentTypes.DISPLAY_COORDS)) StructureCompassGuiWrapper.openGUI(world, player, stack);
		} else {
			final ServerWorld serverWorld = (ServerWorld) world;
			final ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;
			final boolean canTeleport = StructureCompassConfig.allowTeleport && PlayerUtils.canTeleport(player);
			final List<Identifier> allowedStructures = StructureUtils.getAllowedStructureIDs(serverWorld);
			final ListMultimap<Identifier, Identifier> dimensionsForAllowedStructures = StructureUtils.getGeneratingDimensionIDsForAllowedStructures(serverWorld);
			final Map<Identifier, Identifier> structureIDsToGroupIDs = StructureUtils.getStructureIDsToGroupIDs(serverWorld);
			final ListMultimap<Identifier, Identifier> groupIDsToStructureIDs = StructureUtils.getGroupIDsToStructureIDs(serverWorld);
			ServerPlayNetworking.send(serverPlayer, new StructureSyncPacket(canTeleport, allowedStructures, dimensionsForAllowedStructures, structureIDsToGroupIDs, groupIDsToStructureIDs));
		}
		//if (!player.isSneaking()) {
		//
		//} else {
		//	workerManager.stop();
		//	workerManager.clear();
		//	setState(player.getStackInHand(hand), null, CompassState.INACTIVE);
		//}

		return ActionResult.CONSUME;
	}

	public void searchForStructure(World world, PlayerEntity player, Identifier structureID, List<Identifier> structureIDs, BlockPos pos, ItemStack stack) {
		setSearching(stack, structureID);
		setSearchRadius(stack, 0);
		if (world instanceof ServerWorld) {
			ServerWorld serverWorld = (ServerWorld) world;
			List<Structure> structures = new ArrayList<Structure>();
			for (Identifier id : structureIDs) {
				structures.add(StructureUtils.getStructureForID(serverWorld, id));
			}
			workerManager.stop();
			workerManager.createWorkers(serverWorld, player, stack, structures, pos);
			boolean started = workerManager.start();
			if (!started) {
				setNotFound(stack, 0, 0);
			}
		}
	}
	
	public void succeed(ItemStack stack, Identifier structureID, int x, int z, int samples, boolean displayCoordinates) {
		setFound(stack, structureID, x, z, samples);
		setDisplayCoordinates(stack, displayCoordinates);
		stack.set(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
		workerManager.clear();
	}
	
	public void fail(ItemStack stack, int radius, int samples) {
		workerManager.pop();
		boolean started = workerManager.start();
		if (!started) {
			setNotFound(stack, radius, samples);
		}
	}

	public boolean isActive(ItemStack stack) {
		if (StructureCompassItemUtils.isCompass(stack)) {
			return getState(stack) != CompassState.INACTIVE;
		}

		return false;
	}

	public void setSearching(ItemStack stack, Identifier structureID) {
		if (StructureCompassItemUtils.isCompass(stack)) {
			stack.set(ModDataComponentTypes.STRUCTURE_ID, structureID.toString());
			stack.set(ModDataComponentTypes.COMPASS_STATE, CompassState.SEARCHING.getID());
		}
	}

	public void setFound(ItemStack stack, Identifier structureID, int x, int z, int samples) {
		if (StructureCompassItemUtils.isCompass(stack)) {
			stack.set(ModDataComponentTypes.STRUCTURE_ID, structureID.toString());
			stack.set(ModDataComponentTypes.COMPASS_STATE, CompassState.FOUND.getID());
			stack.set(ModDataComponentTypes.FOUND_X, x);
			stack.set(ModDataComponentTypes.FOUND_Z, z);
			stack.set(ModDataComponentTypes.SAMPLE, samples);
		}
	}

	public void setNotFound(ItemStack stack, int searchRadius, int samples) {
		if (StructureCompassItemUtils.isCompass(stack)) {
			stack.set(ModDataComponentTypes.COMPASS_STATE, CompassState.NOT_FOUND.getID());
			stack.set(ModDataComponentTypes.SEARCH_RADIUS, searchRadius);
			stack.set(ModDataComponentTypes.SAMPLE, samples);
		}
	}

	public void setInactive(ItemStack stack) {
		if (StructureCompassItemUtils.isCompass(stack)) {
			stack.set(ModDataComponentTypes.COMPASS_STATE, CompassState.INACTIVE.getID());
		}
	}

	public void setState(ItemStack stack, BlockPos pos, CompassState state) {
		if (StructureCompassItemUtils.isCompass(stack)) {
			stack.set(ModDataComponentTypes.COMPASS_STATE, state.getID());
		}
	}

	public void setFoundStructureX(ItemStack stack, int x) {
		if (StructureCompassItemUtils.isCompass(stack)) {
			stack.set(ModDataComponentTypes.FOUND_X, x);
		}
	}

	public void setFoundStructureZ(ItemStack stack, int z) {
		if (StructureCompassItemUtils.isCompass(stack)) {
			stack.set(ModDataComponentTypes.FOUND_Z, z);
		}
	}

	public void setStructureKey(ItemStack stack, Identifier structureID) {
		if (StructureCompassItemUtils.isCompass(stack)) {
			stack.set(ModDataComponentTypes.STRUCTURE_ID, structureID.toString());
		}
	}

	public void setSearchRadius(ItemStack stack, int searchRadius) {
		if (StructureCompassItemUtils.isCompass(stack)) {
			stack.set(ModDataComponentTypes.SEARCH_RADIUS, searchRadius);
		}
	}

	public void setSamples(ItemStack stack, int samples) {
		if (StructureCompassItemUtils.isCompass(stack)) {
			stack.set(ModDataComponentTypes.SAMPLE, samples);
		}
	}
	
	public void setDisplayCoordinates(ItemStack stack, boolean displayPosition) {
		if (StructureCompassItemUtils.isCompass(stack)) {
			stack.set(ModDataComponentTypes.DISPLAY_COORDS, displayPosition);
		}
	}

	public CompassState getState(ItemStack stack) {
		if (StructureCompassItemUtils.isCompass(stack) && stack.contains(ModDataComponentTypes.COMPASS_STATE)) {
			return CompassState.fromID(stack.get(ModDataComponentTypes.COMPASS_STATE));
		}

		return null;
	}

	public int getFoundStructureX(ItemStack stack) {
		if (StructureCompassItemUtils.isCompass(stack) && stack.contains(ModDataComponentTypes.FOUND_X)) {
			return stack.get(ModDataComponentTypes.FOUND_X);
		}

		return 0;
	}

	public int getFoundStructureZ(ItemStack stack) {
		if (StructureCompassItemUtils.isCompass(stack) && stack.contains(ModDataComponentTypes.FOUND_Z)) {
			return stack.get(ModDataComponentTypes.FOUND_Z);
		}

		return 0;
	}

	public Identifier getStructureID(ItemStack stack) {
		if (StructureCompassItemUtils.isCompass(stack) && stack.contains(ModDataComponentTypes.STRUCTURE_ID)) {
			return Identifier.of(stack.get(ModDataComponentTypes.STRUCTURE_ID));
		}

		return Identifier.of("", "");
	}

	public int getSearchRadius(ItemStack stack) {
		if (StructureCompassItemUtils.isCompass(stack) && stack.contains(ModDataComponentTypes.SEARCH_RADIUS)) {
			return stack.get(ModDataComponentTypes.SEARCH_RADIUS);
		}

		return -1;
	}

	public int getSamples(ItemStack stack) {
		if (StructureCompassItemUtils.isCompass(stack) && stack.contains(ModDataComponentTypes.SAMPLE)) {
			return stack.get(ModDataComponentTypes.SAMPLE);
		}

		return -1;
	}

	public int getDistanceToBiome(PlayerEntity player, ItemStack stack) {
		return StructureUtils.getHorizontalDistanceToLocation(player, getFoundStructureX(stack), getFoundStructureZ(stack));
	}
	
	public boolean shouldDisplayCoordinates(ItemStack stack) {
		if (StructureCompassItemUtils.isCompass(stack) && stack.contains(ModDataComponentTypes.DISPLAY_COORDS)) {
			return stack.get(ModDataComponentTypes.DISPLAY_COORDS);
		}

		return true;
	}

}
