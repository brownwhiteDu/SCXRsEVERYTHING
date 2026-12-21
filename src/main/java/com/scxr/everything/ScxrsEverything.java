package com.scxr.everything;

import com.scxr.everything.pipeslop.PipeSlopNetwork;
import com.scxr.everything.registry.ModBlocks;
import com.scxr.everything.registry.ModCreativeTabs;
import com.scxr.everything.registry.ModItems;
import com.scxr.everything.registry.ModSounds;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ScxrsEverything.MODID)
public class ScxrsEverything {
    public static final String MODID = "scxrs_everything";

    public ScxrsEverything() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModCreativeTabs.TABS.register(bus);
        ModSounds.SOUNDS.register(bus);
        PipeSlopNetwork.register();
    }
}
