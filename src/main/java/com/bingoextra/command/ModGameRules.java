package com.bingoextra.command;

import net.fabricmc.fabric.api.gamerule.v1.GameRuleFactory;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleRegistry;
import net.minecraft.world.GameRules;

import static com.bingoextra.BingoExtra.LOGGER;

public class ModGameRules {
    public static final GameRules.Key<GameRules.IntRule> MAX_EXPLORER_LAYERS = GameRuleRegistry.register("bingoextra:MaxExplorerLayers", GameRules.Category.MISC, GameRuleFactory.createIntRule(15, 0, 100));

    public static void init() {
        LOGGER.info("command.ModGameRule init");
    }
}