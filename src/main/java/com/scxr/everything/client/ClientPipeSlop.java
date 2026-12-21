package com.scxr.everything.client;

import com.scxr.everything.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/** Client-only entry point for the "Pipe slop" toast. */
public final class ClientPipeSlop {
    private static boolean playScreamNext = true;

    private ClientPipeSlop() {
    }

    public static void showToast(ResourceLocation itemId) {
        Item item = ForgeRegistries.ITEMS.getValue(itemId);
        ItemStack icon = item == null ? ItemStack.EMPTY : new ItemStack(item);

        ToastComponent toasts = Minecraft.getInstance().getToasts();
        // Only one "Pipe slop" toast at a time, so placing lots of junctions does not flood the screen.
        if (toasts.getToast(PipeSlopToast.class, PipeSlopToast.TOKEN) == null) {
            toasts.addToast(new PipeSlopToast(icon));
            if (!ClientSettings.pipeSlopSounds()) {
                return;
            }
            // Alternate between the complaint and the scream so both get heard.
            if (playScreamNext) {
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.PAIN_SCREAM.get(), 1.0F, 0.8F));
            } else {
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.PIPE_SLOP.get(), 1.0F));
            }
            playScreamNext = !playScreamNext;
        }
    }
}

