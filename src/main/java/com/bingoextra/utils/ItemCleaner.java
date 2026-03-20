package com.bingoextra.utils;

import com.bingoextra.component.ModDataComponentTypes;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.SetCursorItemS2CPacket;
import net.minecraft.network.packet.s2c.play.SetPlayerInventoryS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public class ItemCleaner {
    /**
     * 彻底移除指定玩家身上及周围所有带有 TEAM 组件的物品
     * 包括：主背包、盔甲、副手、鼠标指针、掉落物
     */
    public static void removeAllMarkedItems(ServerPlayerEntity player) {
        player.playerScreenHandler.sendContentUpdates();
        player.networkHandler.sendPacket(new SetCursorItemS2CPacket(ItemStack.EMPTY));
        player.networkHandler.sendPacket(new SetPlayerInventoryS2CPacket(99, ItemStack.EMPTY));

        PlayerInventory inventory = player.getInventory();
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.getStack(i);
            if (stack.contains(ModDataComponentTypes.TEAM)) inventory.setStack(i, ItemStack.EMPTY);
        }

        ItemStack offhandStack = player.getEquippedStack(EquipmentSlot.OFFHAND);
        if (offhandStack.contains(ModDataComponentTypes.TEAM)) player.equipStack(EquipmentSlot.OFFHAND, ItemStack.EMPTY);

        if (player.currentScreenHandler != null) {
            ItemStack cursorStack = player.currentScreenHandler.getCursorStack();
            if (cursorStack.contains(ModDataComponentTypes.TEAM)) player.currentScreenHandler.setCursorStack(ItemStack.EMPTY);
        }

        ServerWorld world = player.getEntityWorld();
        world.getEntitiesByClass(ItemEntity.class, player.getBoundingBox().expand(100),
                                 itemEntity -> itemEntity.getStack().contains(ModDataComponentTypes.TEAM))
             .forEach(ItemEntity::discard);
    }
}