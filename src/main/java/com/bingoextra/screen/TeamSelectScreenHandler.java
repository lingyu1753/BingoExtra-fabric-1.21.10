package com.bingoextra.screen;

import com.bingoextra.component.ModDataComponentTypes;
import com.bingoextra.utils.ItemCleaner;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

public class TeamSelectScreenHandler extends GenericContainerScreenHandler {
    private final Inventory inventory;
    private final ItemStack[] originalStacks;
    private boolean triggered = false;

    public TeamSelectScreenHandler(int syncId, PlayerInventory playerInventory, Inventory inventory) {
        super(ModScreenHandlerType.TEAM_SELECT, syncId, playerInventory, inventory, 1);
        this.inventory = inventory;
        this.originalStacks = new ItemStack[inventory.size()];
        for (int i = 0; i < inventory.size(); i++) {
            this.originalStacks[i] = inventory.getStack(i).copy();
        }
    }

    @Override
    public void onSlotClick(int slotIndex, int button, SlotActionType actionType, PlayerEntity player) {
        super.onSlotClick(slotIndex, button, actionType, player);
        if (triggered) return;
        if (!player.getEntityWorld().isClient()) {
            for (int i = 0; i < inventory.size(); i++) {
                ItemStack current = inventory.getStack(i);
                if (!ItemStack.areEqual(current, originalStacks[i])) {
                    triggered = true;
                    ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;
                    String team = getTeamFromItem(current, serverPlayer);
                    if (team == null) team = "spectators";
                    this.sendContentUpdates();
                    ItemCleaner.removeAllMarkedItems(serverPlayer);
                    executeJoinCommand(serverPlayer, team);
                    player.getEntityWorld().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENTITY_SNOW_GOLEM_DEATH, SoundCategory.PLAYERS, 1.0F, 1.0F);
                    serverPlayer.closeHandledScreen();
                    return;
                }
            }
        }
    }

    @Override
    public void onClosed(PlayerEntity player) {
        super.onClosed(player);
        if (triggered) return;
        if (!player.getEntityWorld().isClient()) {
            for (int i = 0; i < inventory.size(); i++) {
                ItemStack current = inventory.getStack(i);
                if (!ItemStack.areEqual(current, originalStacks[i])) {
                    triggered = true;
                    ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;
                    String team = getTeamFromItem(current, serverPlayer);
                    if (team == null) team = "spectators";
                    this.sendContentUpdates();
                    ItemCleaner.removeAllMarkedItems(serverPlayer);
                    executeJoinCommand(serverPlayer, team);
                    player.getEntityWorld().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENTITY_SNOW_GOLEM_DEATH, SoundCategory.PLAYERS, 1.0F, 1.0F);
                    return;
                }
            }
        }
    }

    private String getTeamFromItem(ItemStack stack, ServerPlayerEntity player) {
        if (!stack.isEmpty() && stack.contains(ModDataComponentTypes.TEAM)) {
            return stack.get(ModDataComponentTypes.TEAM);
        }
        if (player.currentScreenHandler != null) {
            ItemStack cursor = player.currentScreenHandler.getCursorStack();
            if (cursor.contains(ModDataComponentTypes.TEAM)) {
                return cursor.get(ModDataComponentTypes.TEAM);
            }
        }
        PlayerInventory inv = player.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack s = inv.getStack(i);
            if (s.contains(ModDataComponentTypes.TEAM)) {
                return s.get(ModDataComponentTypes.TEAM);
            }
        }
        return null;
    }

    private void executeJoinCommand(ServerPlayerEntity player, String team) {
        String command = "join " + team + " " + player.getName().getString();
        player.getEntityWorld().getServer().getCommandManager().executeWithPrefix(player.getCommandSource(), command);
    }
}