package com.scxr.everything.pipeslop;

import com.scxr.everything.client.ClientPipeSlop;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Tells a client to show the "Pipe slop" toast for the given pipe item. */
public record PipeSlopPacket(ResourceLocation itemId) {

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeResourceLocation(this.itemId);
    }

    public static PipeSlopPacket decode(FriendlyByteBuf buffer) {
        return new PipeSlopPacket(buffer.readResourceLocation());
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPipeSlop.showToast(this.itemId));
        context.get().setPacketHandled(true);
    }
}
