package com.bingoextra.screen;

import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreens;

import static com.bingoextra.BingoExtra.LOGGER;

public class ModHandledScreens {
    public static void init() {
        HandledScreens.register(ModScreenHandlerType.TEAM_SELECT, GenericContainerScreen::new);
        LOGGER.info("screen.ModHandledScreens init");
    }
}
