package com.scxr.everything.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** A small toast that reads "Pipe slop" and shows the offending pipe. */
public class PipeSlopToast implements Toast {
    public static final Object TOKEN = new Object();

    private static final long DISPLAY_TIME_MS = 5000L;

    private final ItemStack icon;
    private long firstDrawTime;
    private boolean newDisplay = true;

    public PipeSlopToast(ItemStack icon) {
        this.icon = icon;
    }

    @Override
    public Visibility render(GuiGraphics graphics, ToastComponent toastComponent, long timeSinceLastVisible) {
        if (this.newDisplay) {
            this.firstDrawTime = timeSinceLastVisible;
            this.newDisplay = false;
        }

        graphics.blit(TEXTURE, 0, 0, 0, 64, 160, 32);

        int textX = 18;
        if (!this.icon.isEmpty()) {
            graphics.renderItem(this.icon, 8, 8);
            textX = 28;
        }

        Font font = Minecraft.getInstance().font;
        graphics.drawString(font, Component.translatable("toast.scxrs_everything.pipe_slop"), textX, 7, 0xFFAA00, false);
        if (!this.icon.isEmpty()) {
            graphics.drawString(font, this.icon.getHoverName(), textX, 18, 0xFFFFFF, false);
        }

        return (double) (timeSinceLastVisible - this.firstDrawTime)
                < (double) DISPLAY_TIME_MS * toastComponent.getNotificationDisplayTimeMultiplier()
                        ? Visibility.SHOW
                        : Visibility.HIDE;
    }

    @Override
    public Object getToken() {
        return TOKEN;
    }
}
