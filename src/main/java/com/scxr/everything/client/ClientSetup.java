package com.scxr.everything.client;

import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.client.model.CostumeModel;
import com.scxr.everything.client.model.LordScxrModel;
import com.scxr.everything.client.model.PipeCrewModel;
import com.scxr.everything.client.render.PipeCrewRenderer;
import com.scxr.everything.client.render.DoeRenderer;
import com.scxr.everything.client.render.SinSigilRenderer;
import com.scxr.everything.client.render.ShadowWolfRenderer;
import com.scxr.everything.client.render.SinCutsRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import com.scxr.everything.client.render.LordScxrRenderer;
import com.scxr.everything.client.render.VoidBatRenderer;
import com.scxr.everything.registry.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ScxrsEverything.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientSetup {
    @SubscribeEvent
    public static void setup(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent event) {
        event.enqueueWork(BubblerClient::registerProperty);
        event.enqueueWork(JointClient::registerProperties);
        event.enqueueWork(GasMaskClient::registerProperty);
    }

    @SubscribeEvent
    public static void keys(net.minecraftforge.client.event.RegisterKeyMappingsEvent event) { event.register(GasMaskClient.PUFF); }

    @SubscribeEvent
    public static void reload(net.minecraftforge.client.event.RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener) manager -> HighOnLifeFx.reload());
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LordScxrModel.LAYER, LordScxrModel::createLayer);
        event.registerLayerDefinition(VoidBatRenderer.LAYER, VoidBatRenderer::createLayer);
        event.registerLayerDefinition(CostumeModel.BUNNY, CostumeModel::createBunny);
        event.registerLayerDefinition(CostumeModel.MAID, CostumeModel::createMaid);
        event.registerLayerDefinition(ShadowWolfRenderer.LAYER, ShadowWolfRenderer.Model::create);
        event.registerLayerDefinition(DoeRenderer.LAYER, DoeRenderer.Model::create);
        event.registerLayerDefinition(PipeCrewModel.CAPTAIN, PipeCrewModel::createCaptain);
        event.registerLayerDefinition(PipeCrewModel.DECKHAND, PipeCrewModel::createDeckhand);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.LORD_SCXR.get(), LordScxrRenderer::new);
        event.registerEntityRenderer(ModEntities.VOID_BAT.get(), VoidBatRenderer::new);
        event.registerEntityRenderer(ModEntities.SIN_SIGIL.get(), SinSigilRenderer::new);
        event.registerEntityRenderer(ModEntities.SHADOW_WOLF.get(), ShadowWolfRenderer::new);
        event.registerEntityRenderer(ModEntities.SIN_CUTS.get(), SinCutsRenderer::new);
        event.registerEntityRenderer(ModEntities.CAPTAIN_47.get(), ctx -> new PipeCrewRenderer(ctx, PipeCrewModel.CAPTAIN, "captain_47", 1.15F));
        event.registerEntityRenderer(ModEntities.PIPE_DECKHAND.get(), ctx -> new PipeCrewRenderer(ctx, PipeCrewModel.DECKHAND, "pipe_deckhand", 0.95F));
        event.registerEntityRenderer(ModEntities.DOE.get(), DoeRenderer::new);
        event.registerEntityRenderer(ModEntities.COBBLE_SHOT.get(), ctx -> new ThrownItemRenderer<>(ctx, 1.3F, false));
    }
}
