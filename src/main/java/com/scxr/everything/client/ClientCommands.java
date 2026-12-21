package com.scxr.everything.client;

import com.mojang.brigadier.context.CommandContext;
import com.scxr.everything.ScxrsEverything;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Registers the client-side /pipeslop command. Client commands work in singleplayer and on servers. */
@Mod.EventBusSubscriber(modid = ScxrsEverything.MODID, value = Dist.CLIENT)
public final class ClientCommands {

    @SubscribeEvent
    public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("pipeslop")
                .executes(ClientCommands::report)
                .then(Commands.literal("sound")
                        .executes(ClientCommands::toggle)
                        .then(Commands.literal("on").executes(ctx -> set(ctx, true)))
                        .then(Commands.literal("off").executes(ctx -> set(ctx, false)))
                        .then(Commands.literal("toggle").executes(ClientCommands::toggle))));
    }

    private static int report(CommandContext<CommandSourceStack> ctx) {
        boolean enabled = ClientSettings.pipeSlopSounds();
        ctx.getSource().sendSuccess(() -> Component.literal(
                "Pipe slop sounds are " + (enabled ? "enabled" : "disabled") + ". Use /pipeslop sound on|off."), false);
        return enabled ? 1 : 0;
    }

    private static int toggle(CommandContext<CommandSourceStack> ctx) {
        return set(ctx, !ClientSettings.pipeSlopSounds());
    }

    private static int set(CommandContext<CommandSourceStack> ctx, boolean enabled) {
        ClientSettings.setPipeSlopSounds(enabled);
        ctx.getSource().sendSuccess(() -> Component.literal(
                "Pipe slop sounds " + (enabled ? "enabled" : "disabled") + "."), false);
        return enabled ? 1 : 0;
    }
}
