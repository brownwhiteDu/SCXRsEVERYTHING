package com.scxr.everything.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.item.GasMaskBongItem;
import com.scxr.everything.pipeslop.PipeSlopNetwork;
import com.scxr.everything.registry.ModItems;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/** The puff key and the view through the lenses. */
@Mod.EventBusSubscriber(modid = ScxrsEverything.MODID, value = Dist.CLIENT)
public final class GasMaskClient {
    static final KeyMapping PUFF = new KeyMapping("key.scxrs_everything.mask_puff", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.scxrs_everything");
    private static final ResourceLocation OVERLAY = new ResourceLocation(ScxrsEverything.MODID, "textures/misc/gas_mask_overlay.png");
    private static final ResourceLocation GLOW = new ResourceLocation(ScxrsEverything.MODID, "textures/misc/gas_mask_glow.png");
    private static boolean sent;
    private static float glow, glowO;

    private GasMaskClient() {}

    public static final IClientItemExtensions EXTENSIONS = new IClientItemExtensions() {
        @Override
        public void renderHelmetOverlay(ItemStack stack, Player player, int width, int height, float partialTick) {
            Minecraft mc = Minecraft.getInstance();
            GuiGraphics gui = new GuiGraphics(mc, mc.renderBuffers().bufferSource());
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            gui.blit(OVERLAY, 0, 0, -90, 0, 0, width, height, width, height);
            float g = Mth.lerp(partialTick, glowO, glow);
            if (g > 0.01F) {
                gui.setColor(1, 1, 1, g);
                gui.blit(GLOW, 0, 0, -90, 0, 0, width, height, width, height);
                gui.setColor(1, 1, 1, 1);
            }
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
        }
    };

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) { sent = false; glow = glowO = 0; return; }
        ItemStack mask = GasMaskBongItem.worn(mc.player);
        boolean puffing = !mask.isEmpty() && mc.screen == null && PUFF.isDown();
        if (puffing != sent) {
            sent = puffing;
            PipeSlopNetwork.sendPuffing(puffing);
        }
        glowO = glow;
        glow = Mth.approach(glow, GasMaskBongItem.isLit(mask) ? 1 : 0, 0.08F);
    }

    static void registerProperty() {
        ItemProperties.register(ModItems.GAS_MASK_BONG.get(), new ResourceLocation(ScxrsEverything.MODID, "lit"), (stack, level, entity, seed) -> GasMaskBongItem.isLit(stack) ? 1.0F : 0.0F);
    }
}
