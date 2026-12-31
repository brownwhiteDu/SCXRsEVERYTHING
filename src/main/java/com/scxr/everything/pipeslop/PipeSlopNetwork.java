package com.scxr.everything.pipeslop;

import com.scxr.everything.ScxrsEverything;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class PipeSlopNetwork {
    private static final String PROTOCOL_VERSION = "3";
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
        channel.messageBuilder(ItemActivationPacket.class, 1)
                .encoder(ItemActivationPacket::encode)
                .decoder(ItemActivationPacket::decode)
                .consumerMainThread(ItemActivationPacket::handle)
                .add();
        channel.messageBuilder(MaskPuffPacket.class, 2)
                .encoder(MaskPuffPacket::encode)
                .decoder(MaskPuffPacket::decode)
                .consumerMainThread(MaskPuffPacket::handle)
                .add();
    }

    /** Client only: tells the server that the puff key went down or up. */
    public static void sendPuffing(boolean puffing) {
        if (channel != null) channel.sendToServer(new MaskPuffPacket(puffing));
    }

    public static void showActivation(ServerPlayer player, net.minecraft.world.item.ItemStack stack) {
        if (channel != null) channel.send(PacketDistributor.PLAYER.with(() -> player), new ItemActivationPacket(stack));
    }

    public static void sendTo(ServerPlayer player, ResourceLocation itemId) {
        if (channel == null) {
            return;
        }
        channel.send(PacketDistributor.PLAYER.with(() -> player), new PipeSlopPacket(itemId));
    }
}
