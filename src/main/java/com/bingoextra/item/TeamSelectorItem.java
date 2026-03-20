package com.bingoextra.item;

import com.bingoextra.component.ModDataComponentTypes;
import com.bingoextra.inventory.TeamSelectInventory;
import com.bingoextra.screen.TeamSelectScreenHandler;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TeamSelectorItem extends Item {
    public TeamSelectorItem(Settings settings) {
        super(settings);
    }

    private static class Team {
        public Item displayItem;
        public String color;
        public Formatting format;
        public Team(Item displayItem, String color, Formatting format) {
            this.displayItem = displayItem;
            this.color = color;
            this.format = format;
        }
    }

    private static final Team[] TEAMS = {
            new Team(Items.RED_WOOL, "red", Formatting.RED),
            new Team(Items.BLUE_WOOL, "blue", Formatting.BLUE),
            new Team(Items.YELLOW_WOOL, "yellow", Formatting.YELLOW),
            new Team(Items.LIME_WOOL, "green", Formatting.GREEN),
            new Team(Items.CYAN_WOOL, "aqua", Formatting.AQUA),
            new Team(Items.ORANGE_WOOL, "orange", Formatting.GOLD),
            new Team(Items.PINK_WOOL, "pink", Formatting.LIGHT_PURPLE),
            new Team(Items.GRAY_WOOL, "gray", Formatting.GRAY),
            new Team(Items.BARRIER, "spectators", Formatting.WHITE)
    };

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (!world.isClient()) {
            MinecraftServer server = world.getServer();
            TeamSelectInventory inventory = new TeamSelectInventory();
            int slot = 0;
            for (Team team : TEAMS) {
                ItemStack stack = new ItemStack(team.displayItem);
                stack.set(ModDataComponentTypes.TEAM, team.color);
                stack.set(DataComponentTypes.ITEM_NAME,
                          Text.translatable("bingo.team." + team.color).styled(style -> style.withColor(team.format)));

                List<Text> loreLines = new ArrayList<>();
                if (team.color.equals("spectators")) {
                    List<String> spectators = new ArrayList<>();
                    if (server != null) {
                        for (PlayerEntity player : server.getPlayerManager().getPlayerList()) {
                            boolean inTeam = false;
                            for (Team t : TEAMS)
                                if (server.getScoreboard().getTeam("bingo_" + t.color) != null &&
                                    Objects.requireNonNull(server.getScoreboard().getTeam("bingo_" + t.color)).getPlayerList().contains(player.getName().getString())) {
                                    inTeam = true;
                                    break;
                                }
                            if (!inTeam) spectators.add(player.getName().getString());
                        }
                    }
                    for (String name : spectators) loreLines.add(Text.literal(name).styled(style -> style.withColor(Formatting.WHITE).withItalic(Boolean.FALSE)));
                } else {
                    String teamName = "bingo_" + team.color;
                    net.minecraft.scoreboard.Team scoreboardTeam = null;
                    if (server != null) scoreboardTeam = server.getScoreboard().getTeam(teamName);
                    if (scoreboardTeam != null)
                        for (String playerName : scoreboardTeam.getPlayerList())
                            loreLines.add(Text.literal(playerName).styled(style -> style.withColor(team.format).withItalic(Boolean.FALSE)));
                }

                if (!loreLines.isEmpty()) {
                    stack.set(DataComponentTypes.LORE, new LoreComponent(loreLines));
                }

                inventory.setStack(slot, stack);
                slot++;
            }

            user.openHandledScreen(new NamedScreenHandlerFactory() {
                @Override
                public Text getDisplayName() {
                    return Text.translatable("container.bingoextra.team_select");
                }

                @Override
                public ScreenHandler createMenu(int syncId, PlayerInventory inv, PlayerEntity player) {
                    return new TeamSelectScreenHandler(syncId, inv, inventory);
                }
            });
        }
        return ActionResult.SUCCESS;
    }
}