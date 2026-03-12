package com.jenrex.dreamworld.data;

import com.jenrex.dreamworld.DreamWorldMod;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerDreamData {

    // Store each player's overworld position by their UUID
    private static final Map<UUID, OverworldPosition> overworldPositions = new HashMap<>();

    // Store each player's last death position in the Dream World
    private static final Map<UUID, DreamDeathPosition> dreamDeathPositions = new HashMap<>();

    // Save the player's current overworld position
    public static void saveOverworldPosition(ServerPlayer player) {
        OverworldPosition pos = new OverworldPosition(
                player.getX(),
                player.getY(),
                player.getZ(),
                player.getYRot(),
                player.getXRot()
        );
        overworldPositions.put(player.getUUID(), pos);
        DreamWorldMod.LOGGER.info("Saved overworld position for " + player.getName().getString() +
                " at X:" + pos.x + " Y:" + pos.y + " Z:" + pos.z);
    }

    // Get the player's saved overworld position
    public static OverworldPosition getOverworldPosition(ServerPlayer player) {
        return overworldPositions.get(player.getUUID());
    }

    // Clear the player's saved overworld position
    public static void clearOverworldPosition(ServerPlayer player) {
        overworldPositions.remove(player.getUUID());
        DreamWorldMod.LOGGER.info("Cleared overworld position for " + player.getName().getString());
    }

    // Save where the player died in the Dream World
    public static void saveDreamDeathPosition(ServerPlayer player) {
        DreamDeathPosition pos = new DreamDeathPosition(
                player.getX(),
                player.getY(),
                player.getZ()
        );
        dreamDeathPositions.put(player.getUUID(), pos);
        DreamWorldMod.LOGGER.info("Saved Dream World death position for " + player.getName().getString() +
                " at X:" + pos.x + " Y:" + pos.y + " Z:" + pos.z);
    }

    // Get where the player last died in the Dream World
    public static DreamDeathPosition getDreamDeathPosition(ServerPlayer player) {
        return dreamDeathPositions.get(player.getUUID());
    }

    // Simple class to hold overworld position data
    public static class OverworldPosition {
        public final double x;
        public final double y;
        public final double z;
        public final float yRot;
        public final float xRot;

        public OverworldPosition(double x, double y, double z, float yRot, float xRot) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.yRot = yRot;
            this.xRot = xRot;
        }
    }

    // Simple class to hold Dream World death position data
    public static class DreamDeathPosition {
        public final double x;
        public final double y;
        public final double z;

        public DreamDeathPosition(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }
}