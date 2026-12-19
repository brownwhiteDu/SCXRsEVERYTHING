package com.scxr.everything.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/** Client-only entry point for the "Pipe slop" toast. */
public final class ClientPipeSlop {
    private ClientPipeSlop() {
    }

    public static void showToast(ResourceLocation itemId) {
        Item item = ForgeRegistries.ITEMS.getValue(itemId);
        ItemStack icon = item == null ? ItemStack.EMPTY : new ItemStack(item);

        ToastComponent toasts = Minecraft.getInstance().getToasts();
        // Only one "Pipe slop" toast at a time, so placing lots of junctions does not flood the screen.
        if (toasts.getToast(PipeSlopToast.class, PipeSlopToast.TOKEN) == null) {
            toasts.addToast(new PipeSlopToast(icon));
        }
    }
}
