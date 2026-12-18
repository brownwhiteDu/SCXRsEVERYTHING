package com.scxr.everything.event;

import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.world.PortalHelper;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ScxrsEverything.MODID)
public class ModCommands {
    /** /scxr ignite <pos>: light a Scxr Portal inside a Scxrite Frame without needing a Scxr Spark. */
    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("scxr").requires(s -> s.hasPermission(2))
                .then(Commands.literal("ignite")
                        .then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(ctx -> {
                            BlockPos pos = BlockPosArgument.getLoadedBlockPos(ctx, "pos");
                            boolean ok = PortalHelper.trySpawnPortal(ctx.getSource().getLevel(), pos);
                            ctx.getSource().sendSuccess(() -> Component.literal(ok ? "Scxr Portal lit." : "No valid Scxrite Frame found there."), true);
                            return ok ? 1 : 0;
                        }))));
    }
}
