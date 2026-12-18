package com.scxr.everything.registry;

import com.scxr.everything.ScxrsEverything;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public class ModDimensions {
    public static final ResourceKey<Level> SCXR_REALM =
            ResourceKey.create(Registries.DIMENSION, new ResourceLocation(ScxrsEverything.MODID, "scxr_realm"));
}
