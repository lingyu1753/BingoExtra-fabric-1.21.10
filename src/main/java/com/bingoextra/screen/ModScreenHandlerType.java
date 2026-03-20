// screen/ModScreenHandlerType.java
package com.bingoextra.screen;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

import static com.bingoextra.BingoExtra.LOGGER;
import static com.bingoextra.BingoExtra.MOD_ID;

public class ModScreenHandlerType {
    public static final ScreenHandlerType<GenericContainerScreenHandler> TEAM_SELECT =
            init("team_select", GenericContainerScreenHandler::createGeneric9x1);

    private static <T extends ScreenHandler> ScreenHandlerType<T> init(String id, ScreenHandlerType.Factory<T> factory) {
        return Registry.register(
                Registries.SCREEN_HANDLER,
                Identifier.of(MOD_ID, id),
                new ScreenHandlerType<>(factory, FeatureFlags.VANILLA_FEATURES)
                                );
    }

    public static void init() {
        LOGGER.info("screen.ModScreenHandlerType init");
    }
}