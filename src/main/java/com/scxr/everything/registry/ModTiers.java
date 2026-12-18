package com.scxr.everything.registry;

import com.scxr.everything.ScxrsEverything;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.common.TierSortingRegistry;

import java.util.List;

public class ModTiers {
    public static final Tier SCXRITE = TierSortingRegistry.registerTier(
            new ForgeTier(4, 2400, 9.0F, 4.0F, 18, ModTags.NEEDS_SCXRITE_TOOL,
                    () -> Ingredient.of(ModItems.SCXRITE_INGOT.get())),
            new ResourceLocation(ScxrsEverything.MODID, "scxrite"),
            List.of(Tiers.NETHERITE), List.of());

    public static final Tier SCXRITY = TierSortingRegistry.registerTier(
            new ForgeTier(5, 3400, 11.0F, 5.0F, 25, ModTags.NEEDS_SCXRITY_TOOL,
                    () -> Ingredient.of(ModItems.SCXRITY_GEM.get())),
            new ResourceLocation(ScxrsEverything.MODID, "scxrity"),
            List.of(new ResourceLocation(ScxrsEverything.MODID, "scxrite")), List.of());
}
