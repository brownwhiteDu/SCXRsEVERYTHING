package com.scxr.everything.pipeslop;

import com.scxr.everything.ScxrsEverything;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class PipeSlopNetwork {
    private static final String PROTOCOL_VERSION = "1";
    private static SimpleChannel channel;

    private PipeSlopNetwork() {
    }

    public static void register() {
        channel = NetworkRegistry.ChannelBuilder
                .named(new ResourceLocation(ScxrsEverything.MODID, "pipe_slop"))
                .networkProtocolVersion(() -> PROTOCOL_VERSION)
                .clientAcceptedVersions(PROTOCOL_VERSION::equals)
                .serverAcceptedVersions(PROTOCOL_VERSION::equals)
                .simpleChannel();

        channel.messageBuilder(PipeSlopPacket.class, 0)
                .encoder(PipeSlopPacket::encode)
                .decoder(PipeSlopPacket::decode)
                .consumerMainThread(PipeSlopPacket::handle)
                .add();
    }

    public static void sendTo(ServerPlayer player, ResourceLocation itemId) {
        if (channel == null) {
            return;
        }
        channel.send(PacketDistributor.PLAYER.with(() -> player), new PipeSlopPacket(itemId));
    }
}
