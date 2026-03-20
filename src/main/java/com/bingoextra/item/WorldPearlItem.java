package com.bingoextra.item;

import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.WorldProperties;

import java.util.Set;

public class WorldPearlItem extends Item {
    private static final int RADIUS = 200;
    private static final int MAX_ATTEMPTS = 20;

    public WorldPearlItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity player, Hand hand) {
        ItemStack itemStack = player.getStackInHand(hand);

        if (!(world instanceof ServerWorld serverWorld)) {
            return ActionResult.SUCCESS;
        }

        ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;

        boolean success;

        if (world.getRegistryKey() == World.OVERWORLD) success = teleportRandomInOverworld(serverWorld, serverPlayer);
        else if (world.getRegistryKey() == World.NETHER || world.getRegistryKey() == World.END) {
            teleportToPlayerSpawn(serverWorld, serverPlayer);
            success = true;
        } else return ActionResult.PASS;

        if (success) {
            itemStack.decrement(1);
            world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENTITY_PLAYER_TELEPORT, SoundCategory.PLAYERS, 1.0F, 1.0F);
            player.incrementStat(Stats.USED.getOrCreateStat(this));
            return ActionResult.SUCCESS;
        } else return ActionResult.FAIL;
    }

    private boolean teleportRandomInOverworld(ServerWorld world, ServerPlayerEntity player) {
        if (player.getY() > 10) {
            player.sendMessage(Text.translatable("info.bingoextra.world_pearl.too_high"), true);
            return false;
        }

        int seaLevel = world.getSeaLevel();

        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            int dx = world.random.nextInt(2 * RADIUS + 1) - RADIUS;
            int dz = world.random.nextInt(2 * RADIUS + 1) - RADIUS;
            int targetX = MathHelper.floor(player.getX()) + dx;
            int targetZ = MathHelper.floor(player.getZ()) + dz;
            int maxY = world.getTopY(Heightmap.Type.WORLD_SURFACE, targetX, targetZ) - 1;

            BlockPos.Mutable pos = new BlockPos.Mutable(targetX, seaLevel, targetZ);
            for (int y = seaLevel; y <= maxY; y++) {
                pos.setY(y);
                BlockState state = world.getBlockState(pos);
                BlockState stateAbove = world.getBlockState(pos.up());
                if (state.isAir() && stateAbove.isAir()) {
                    player.teleport(world, targetX + 0.5, y, targetZ + 0.5, Set.of(), player.getYaw(), player.getPitch(), false);
                    return true;
                }
            }
        }

        player.sendMessage(Text.translatable("info.bingoextra.world_pearl.failed"), true);
        return false;
    }

    private void teleportToPlayerSpawn(ServerWorld world, ServerPlayerEntity player) {
        MinecraftServer server = world.getServer();

        ServerPlayerEntity.Respawn respawn = player.getRespawn();
        ServerWorld targetWorld;
        BlockPos spawnPos;

        if (respawn != null) {
            WorldProperties.SpawnPoint spawnPoint = respawn.respawnData();
            GlobalPos globalPos = spawnPoint.globalPos();
            RegistryKey<World> dimension = globalPos.dimension();
            targetWorld = server.getWorld(dimension);
            spawnPos = globalPos.pos();
        } else {
            targetWorld = server.getOverworld();
            spawnPos = world.getLevelProperties().getSpawnPoint().getPos();
        }

        player.teleport(targetWorld,
                        spawnPos.getX() + 0.5,
                        spawnPos.getY(),
                        spawnPos.getZ() + 0.5,
                        Set.of(),
                        player.getYaw(),
                        player.getPitch(),
                        false);
    }
}