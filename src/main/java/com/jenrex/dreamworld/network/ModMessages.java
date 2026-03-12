package com.jenrex.dreamworld.network;

import com.jenrex.dreamworld.DreamWorldMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModMessages {

    private static final String PROTOCOL_VERSION = "1";

    public static SimpleChannel INSTANCE;

    private static int packetId = 0;

    private static int id() {
        return packetId++;
    }

    public static void register() {
        SimpleChannel net = NetworkRegistry.ChannelBuilder
                .named(new ResourceLocation(DreamWorldMod.MOD_ID, "messages"))
                .networkProtocolVersion(() -> PROTOCOL_VERSION)
                .clientAcceptedVersions(PROTOCOL_VERSION::equals)
                .serverAcceptedVersions(PROTOCOL_VERSION::equals)
                .simpleChannel();

        INSTANCE = net;

        // Register our teleport packet
        net.messageBuilder(TeleportToDreamWorldPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(TeleportToDreamWorldPacket::decode)
                .encoder(TeleportToDreamWorldPacket::encode)
                .consumerMainThread(TeleportToDreamWorldPacket::handle)
                .add();

        DreamWorldMod.LOGGER.info("Dream World network messages registered!");
    }
}