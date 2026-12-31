package com.scxr.everything.pipeslop;

import com.scxr.everything.event.GasMaskEvents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client to server: the puff key of the Gas Mask Bong went down or up. */
public record MaskPuffPacket(boolean puffing) {
    public void encode(FriendlyByteBuf buf) { buf.writeBoolean(puffing); }
    public static MaskPuffPacket decode(FriendlyByteBuf buf) { return new MaskPuffPacket(buf.readBoolean()); }

    public void handle(Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        if (player != null) GasMaskEvents.setPuffing(player, puffing);
    }
}
