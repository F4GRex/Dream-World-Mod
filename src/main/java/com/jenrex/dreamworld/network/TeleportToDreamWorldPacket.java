package com.jenrex.dreamworld.network;

import com.jenrex.dreamworld.DreamWorldMod;
import com.jenrex.dreamworld.dimension.ModDimensions;
import com.jenrex.dreamworld.data.PlayerDreamData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class TeleportToDreamWorldPacket {

    public TeleportToDreamWorldPacket() {}

    public static void encode(TeleportToDreamWorldPacket packet, FriendlyByteBuf buf) {}

    public static TeleportToDreamWorldPacket decode(FriendlyByteBuf buf) {
        return new TeleportToDreamWorldPacket();
    }

    public static void handle(TeleportToDreamWorldPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();

        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();

            if (player == null) {
                DreamWorldMod.LOGGER.error("No player found for teleport packet!");
                return;
            }

            ServerLevel dreamWorld = player.getServer().getLevel(ModDimensions.DREAM_WORLD_KEY);

            if (dreamWorld == null) {
                DreamWorldMod.LOGGER.error("Dream World dimension not found!");
                return;
            }

            // Save the player's current overworld position before teleporting
            PlayerDreamData.saveOverworldPosition(player);

            // Check if the player has a saved death location in the Dream World
            PlayerDreamData.DreamDeathPosition deathPos = PlayerDreamData.getDreamDeathPosition(player);

            double spawnX;
            double spawnZ;

            if (deathPos != null) {
                spawnX = deathPos.x;
                spawnZ = deathPos.z;
                DreamWorldMod.LOGGER.info("Spawning player at their last Dream World death location!");
            } else {
                spawnX = player.getX();
                spawnZ = player.getZ();
                DreamWorldMod.LOGGER.info("First time entering Dream World!");
            }

            // Find a truly safe Y by walking downward from the sky
            int safeY = findSafeY(dreamWorld, (int) spawnX, (int) spawnZ);

            DreamWorldMod.LOGGER.info("Teleporting " + player.getName().getString() +
                    " to Dream World at X:" + spawnX + " Y:" + safeY + " Z:" + spawnZ);

            player.stopSleepInBed(true, true);

            player.teleportTo(
                    dreamWorld,
                    spawnX + 0.5,
                    safeY,
                    spawnZ + 0.5,
                    player.getYRot(),
                    player.getXRot()
            );
        });

        context.setPacketHandled(true);
    }

    // Check if a block is something we should skip over
    // like leaves, wood logs, plants, vines etc
    private static boolean isPassable(BlockState state) {
        Block block = state.getBlock();

        // Air is passable
        if (state.isAir()) return true;

        // Leaves are passable
        if (block == Blocks.OAK_LEAVES ||
                block == Blocks.BIRCH_LEAVES ||
                block == Blocks.SPRUCE_LEAVES ||
                block == Blocks.JUNGLE_LEAVES ||
                block == Blocks.ACACIA_LEAVES ||
                block == Blocks.DARK_OAK_LEAVES ||
                block == Blocks.MANGROVE_LEAVES ||
                block == Blocks.AZALEA_LEAVES ||
                block == Blocks.FLOWERING_AZALEA_LEAVES) {
            return true;
        }

        // Logs are passable (tree trunks)
        if (block == Blocks.OAK_LOG ||
                block == Blocks.BIRCH_LOG ||
                block == Blocks.SPRUCE_LOG ||
                block == Blocks.JUNGLE_LOG ||
                block == Blocks.ACACIA_LOG ||
                block == Blocks.DARK_OAK_LOG ||
                block == Blocks.MANGROVE_LOG ||
                block == Blocks.CHERRY_LOG) {
            return true;
        }

        // Plants and vines are passable
        if (block == Blocks.GRASS ||
                block == Blocks.TALL_GRASS ||
                block == Blocks.FERN ||
                block == Blocks.LARGE_FERN ||
                block == Blocks.VINE ||
                block == Blocks.SNOW ||
                block == Blocks.DEAD_BUSH) {
            return true;
        }

        return false;
    }

    private static int findSafeY(ServerLevel level, int x, int z) {
        // Start from Y 200 and walk downward
        // This avoids starting inside mountains or trees
        int startY = 200;
        int minY = level.getMinBuildHeight() + 1;

        for (int y = startY; y > minY; y--) {
            BlockPos ground = new BlockPos(x, y, z);
            BlockPos feet = new BlockPos(x, y + 1, z);
            BlockPos head = new BlockPos(x, y + 2, z);

            BlockState groundState = level.getBlockState(ground);
            BlockState feetState = level.getBlockState(feet);
            BlockState headState = level.getBlockState(head);

            // Skip blocks that are part of trees or plants
            if (isPassable(groundState)) continue;

            // Ground must be solid
            // Feet and head must be clear (air or passable)
            boolean groundIsSolid = groundState.isSolid();
            boolean feetIsClear = isPassable(feetState);
            boolean headIsClear = isPassable(headState);

            if (groundIsSolid && feetIsClear && headIsClear) {
                DreamWorldMod.LOGGER.info("Found safe Y: " + (y + 1));
                return y + 1;
            }
        }

        // Fallback
        DreamWorldMod.LOGGER.warn("Could not find safe Y! Defaulting to Y 65");
        return 65;
    }
}