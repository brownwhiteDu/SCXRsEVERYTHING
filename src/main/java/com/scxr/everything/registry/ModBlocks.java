package com.scxr.everything.registry;

import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.block.ScxrPortalBlock;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ScxrsEverything.MODID);

    // ---- ores ----
    public static final RegistryObject<Block> SCXRITE_ORE = reg("scxrite_ore", () ->
            new DropExperienceBlock(BlockBehaviour.Properties.copy(Blocks.IRON_ORE).strength(3.5F, 4.0F), UniformInt.of(1, 3)));
    public static final RegistryObject<Block> DEEPSLATE_SCXRITE_ORE = reg("deepslate_scxrite_ore", () ->
            new DropExperienceBlock(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE_IRON_ORE).strength(4.5F, 4.0F), UniformInt.of(1, 3)));
    public static final RegistryObject<Block> SHOCKITE_ORE = reg("shockite_ore", () ->
            new DropExperienceBlock(BlockBehaviour.Properties.copy(Blocks.IRON_ORE).strength(3.5F, 4.0F).lightLevel(s -> 5), UniformInt.of(2, 5)));
    /** The rare, special ore: Scxrity Oreity. */
    public static final RegistryObject<Block> SCXRITY_OREITY = reg("scxrity_oreity", () ->
            new DropExperienceBlock(BlockBehaviour.Properties.copy(Blocks.DIAMOND_ORE).strength(7.5F, 9.0F).lightLevel(s -> 9), UniformInt.of(8, 14)));

    // ---- storage / utility ----
    public static final RegistryObject<Block> SCXRITE_BLOCK = reg("scxrite_block", () ->
            new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(6.0F, 8.0F)));
    public static final RegistryObject<Block> SHOCKITE_BLOCK = reg("shockite_block", () ->
            new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).lightLevel(s -> 8)));
    public static final RegistryObject<Block> SCXRITY_BLOCK = reg("scxrity_block", () ->
            new Block(BlockBehaviour.Properties.copy(Blocks.DIAMOND_BLOCK).strength(8.0F, 12.0F).lightLevel(s -> 12)));
    public static final RegistryObject<Block> SCXRITE_FRAME = reg("scxrite_frame", () ->
            new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(5.0F, 20.0F).lightLevel(s -> 3)));

    // ---- realm terrain ----
    public static final RegistryObject<Block> SCXR_STONE = reg("scxr_stone", () ->
            new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));
    public static final RegistryObject<Block> SCXR_DIRT = reg("scxr_dirt", () ->
            new Block(BlockBehaviour.Properties.copy(Blocks.DIRT)));
    public static final RegistryObject<Block> NEON_GRASS_BLOCK = reg("neon_grass_block", () ->
            new Block(BlockBehaviour.Properties.copy(Blocks.GRASS_BLOCK).lightLevel(s -> 2)));
    public static final RegistryObject<Block> VOLT_SAND = reg("volt_sand", () ->
            new SandBlock(0x7DEBFF, BlockBehaviour.Properties.copy(Blocks.SAND)));
    public static final RegistryObject<Block> SCXR_LOG = reg("scxr_log", () ->
            new RotatedPillarBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LOG)));
    public static final RegistryObject<Block> SCXR_PLANKS = reg("scxr_planks", () ->
            new Block(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)));
    public static final RegistryObject<Block> SCXR_LEAVES = reg("scxr_leaves", () ->
            new LeavesBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES).lightLevel(s -> 4)));

    // ---- portal (no item) ----
    public static final RegistryObject<Block> SCXR_PORTAL = BLOCKS.register("scxr_portal", ScxrPortalBlock::new);

    private static <T extends Block> RegistryObject<T> reg(String name, Supplier<T> supplier) {
        RegistryObject<T> block = BLOCKS.register(name, supplier);
        ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }
}
