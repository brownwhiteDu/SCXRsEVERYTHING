package com.scxr.everything.registry;

import com.scxr.everything.ScxrsEverything;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class ModTags {
    public static final TagKey<Block> NEEDS_SCXRITE_TOOL = TagKey.create(Registries.BLOCK, new ResourceLocation(ScxrsEverything.MODID, "needs_scxrite_tool"));
    public static final TagKey<Block> NEEDS_SCXRITY_TOOL = TagKey.create(Registries.BLOCK, new ResourceLocation(ScxrsEverything.MODID, "needs_scxrity_tool"));
}
