package com.bingoextra.gui;

import com.bingoextra.BingoExtra;
import com.bingoextra.item.StructureCompassItem;
import com.bingoextra.network.StructureSearchPacket;
import com.bingoextra.network.StructureTeleportPacket;
import com.bingoextra.sorting.IStructureSorting;
import com.bingoextra.sorting.NameStructureSorting;
import com.bingoextra.utils.CompassState;
import com.bingoextra.utils.StructureUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Environment(EnvType.CLIENT)
public class StructureCompassScreen extends Screen {

	private World world;
	private PlayerEntity player;
	private List<Identifier> allowedStructureIDs;
	private List<Identifier> structureIDsMatchingSearch;
	private ItemStack stack;
	private StructureCompassItem explorersCompass;
	private ButtonWidget searchButton;
	private ButtonWidget searchForGroupButton;
	private ButtonWidget sortByButton;
	private ButtonWidget teleportButton;
	private ButtonWidget cancelButton;
	private StructureCompassTransparentTextField searchTextField;
	private StructureSearchList selectionList;
	private IStructureSorting sortingCategory;

	public StructureCompassScreen(World world, PlayerEntity player, ItemStack stack, StructureCompassItem explorersCompass, List<Identifier> allowedStructureIDs) {
		super(Text.translatable("string.bingoextra.selectStructure"));
		this.world = world;
		this.player = player;
		this.stack = stack;
		this.explorersCompass = explorersCompass;
		
		this.allowedStructureIDs = new ArrayList<Identifier>(allowedStructureIDs);
		structureIDsMatchingSearch = new ArrayList<Identifier>(allowedStructureIDs);
		sortingCategory = new NameStructureSorting();
	}

	@Override
	public boolean mouseScrolled(double par1, double par2, double par3, double par4) {
		return selectionList.mouseScrolled(par1, par2, par3, par4);
	}

	@Override
	protected void init() {
		clearChildren();
		setupButtons();
		setupTextFields();
		if (selectionList == null) {
			selectionList = new StructureSearchList(this, client, width + 110, height - 40, 40, 45);
		}
		addDrawableChild(selectionList);
	}

	@Override
	public void tick() {
		teleportButton.active = explorersCompass.getState(stack) == CompassState.FOUND;
		
		// Check if the allowed structure list has synced
		if (allowedStructureIDs.size() != BingoExtra.allowedStructureIDs.size()) {
			remove(selectionList);
			allowedStructureIDs = BingoExtra.allowedStructureIDs;
			structureIDsMatchingSearch = new ArrayList<Identifier>(allowedStructureIDs);
			selectionList = new StructureSearchList(this, client, width + 110, height - 40, 40, 45);
			addDrawableChild(selectionList);
		}
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float partialTicks) {
		super.render(context, mouseX, mouseY, partialTicks);
		context.drawCenteredTextWithShadow(textRenderer, title, 65, 15, 0xffffffff);
	}
	
	@Override
	public boolean keyPressed(KeyInput input) {
		boolean ret = super.keyPressed(input);
		if (searchTextField.isFocused()) {
			processSearchTerm();
			return true;
		}
		return ret;
	}

	public void selectStructure(StructureSearchEntry entry) {
		boolean enable = entry != null;
		searchButton.active = enable;
		searchForGroupButton.active = enable;
	}

	public void searchForStructure(Identifier structureID) {
		ClientPlayNetworking.send(new StructureSearchPacket(structureID, List.of(structureID), player.getBlockPos()));
		client.setScreen(null);
	}
	
	public void searchForStructureGroup(Identifier structureID) {
		ClientPlayNetworking.send(new StructureSearchPacket(structureID, BingoExtra.groupIDsToStructureIDs.get(structureID), player.getBlockPos()));
		client.setScreen(null);
	}

	public void teleport() {
		ClientPlayNetworking.send(new StructureTeleportPacket());
		client.setScreen(null);
	}
	
	public void processSearchTerm() {
		structureIDsMatchingSearch = new ArrayList<Identifier>();
		String searchTerm = searchTextField.getText().toLowerCase();
		for (Identifier id : allowedStructureIDs) {
			if (searchTerm.startsWith("@")) {
				if (StructureUtils.getStructureSource(id).toLowerCase().contains(searchTerm.substring(1))) {
					structureIDsMatchingSearch.add(id);
				}
			} else if (StructureUtils.getStructureName(id).toLowerCase().contains(searchTerm)) {
				structureIDsMatchingSearch.add(id);
			}
		}
		selectionList.refreshList();
	}

	public List<Identifier> sortStructures() {
		final List<Identifier> structures = structureIDsMatchingSearch;
		Collections.sort(structures, new NameStructureSorting());
		Collections.sort(structures, sortingCategory);
		return structures;
	}

	private void setupButtons() {
		searchButton = addDrawableChild(new StructureCompassTransparentButton(10, 40, 110, 20, Text.translatable("string.bingoextra.search"), (onPress) -> {
			if (selectionList.hasSelection()) {
				selectionList.getSelectedOrNull().searchForStructure();
			}
		}));
		searchForGroupButton = addDrawableChild(new StructureCompassTransparentButton(10, 65, 110, 20, Text.translatable("string.bingoextra.searchForGroup"), (onPress) -> {
			if (selectionList.hasSelection()) {
				selectionList.getSelectedOrNull().searchForStructureGroup();
			}
		}));
		sortByButton = addDrawableChild(new StructureCompassTransparentButton(10, 90, 110, 20, Text.translatable("string.bingoextra.sortBy").append(": " + sortingCategory.getLocalizedName()), (onPress) -> {
			sortingCategory = sortingCategory.next();
			sortByButton.setMessage(Text.translatable("string.bingoextra.sortBy").append(": " + sortingCategory.getLocalizedName()));
			selectionList.refreshList();
		}));
		cancelButton = addDrawableChild(new StructureCompassTransparentButton(10, height - 30, 110, 20, Text.translatable("gui.cancel"), (onPress) -> {
			client.setScreen(null);
		}));
		teleportButton = addDrawableChild(new StructureCompassTransparentButton(width - 120, 10, 110, 20, Text.translatable("string.bingoextra.teleport"), (onPress) -> {
			teleport();
		}));

		searchButton.active = false;
		searchForGroupButton.active = false;

		teleportButton.visible = BingoExtra.canTeleport;
	}

	private void setupTextFields() {
		searchTextField = new StructureCompassTransparentTextField(textRenderer, width / 2 - 82, 10, 140, 20, Text.translatable("string.bingoextra.search"));
		addDrawableChild(searchTextField);
	}

}
