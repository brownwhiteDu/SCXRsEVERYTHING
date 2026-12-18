package com.scxr.everything.registry;

import com.scxr.everything.ScxrsEverything;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ScxrsEverything.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("scxrs_everything", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.scxrs_everything"))
                    .icon(() -> new ItemStack(ModItems.SCXRITY_GEM.get()))
                    .displayItems((params, output) -> ModItems.ITEMS.getEntries().forEach(item -> output.accept(item.get())))
                    .build());
}
