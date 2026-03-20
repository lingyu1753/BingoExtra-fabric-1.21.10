package com.bingoextra.event;

import com.bingoextra.item.ModItems;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import static com.bingoextra.BingoExtra.LOGGER;
import static com.bingoextra.item.ModItems.TEAM_SELECTOR;

public class ModServerTickEvent {

    private static boolean isInLobbyDimension(ServerPlayerEntity player) {
        return player.getEntityWorld().getRegistryKey().getValue().equals(Identifier.of("bingo", "lobby"));
    }

    private static boolean hasTeamSelector(ServerPlayerEntity player) {
        PlayerInventory inventory = player.getInventory();
        for (int i = 0; i < inventory.size(); i++) if (inventory.getStack(i).isOf(ModItems.TEAM_SELECTOR)) return true;
        return false;
    }

    private static void giveTeamSelector(ServerPlayerEntity player) {
        player.getInventory().offerOrDrop(TEAM_SELECTOR.getDefaultStack());
    }

    public static void registerTeamSelectorItem() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList())
                if (player.age % 20 == 0)
                    if (isInLobbyDimension(player) && !hasTeamSelector(player))
                        giveTeamSelector(player);
        });
    }

    public static void init() {
        registerTeamSelectorItem();
        LOGGER.info("event.ModServerTickEvent init");
    }
}
