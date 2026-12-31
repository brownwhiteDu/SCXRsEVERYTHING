package com.scxr.everything.registry;

import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.item.*;
import net.minecraft.world.item.*;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ScxrsEverything.MODID);

    // ---- materials ----
    public static final RegistryObject<Item> RAW_SCXRITE = ITEMS.register("raw_scxrite", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SCXRITE_INGOT = ITEMS.register("scxrite_ingot", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SHOCKITE_CRYSTAL = ITEMS.register("shockite_crystal", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SCXRITY_GEM = ITEMS.register("scxrity_gem", () -> new Item(new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    // ---- portal key ----
    public static final RegistryObject<Item> SCXR_SPARK = ITEMS.register("scxr_spark", () -> new ScxrSparkItem(new Item.Properties().durability(64).rarity(Rarity.UNCOMMON)));

    // ---- scxrite tools ----
    public static final RegistryObject<Item> SCXRITE_SWORD = ITEMS.register("scxrite_sword", () -> new SwordItem(ModTiers.SCXRITE, 3, -2.4F, new Item.Properties()));
    public static final RegistryObject<Item> SCXRITE_PICKAXE = ITEMS.register("scxrite_pickaxe", () -> new PickaxeItem(ModTiers.SCXRITE, 1, -2.8F, new Item.Properties()));
    public static final RegistryObject<Item> SCXRITE_AXE = ITEMS.register("scxrite_axe", () -> new AxeItem(ModTiers.SCXRITE, 5.0F, -3.0F, new Item.Properties()));
    public static final RegistryObject<Item> SCXRITE_SHOVEL = ITEMS.register("scxrite_shovel", () -> new ShovelItem(ModTiers.SCXRITE, 1.5F, -3.0F, new Item.Properties()));
    public static final RegistryObject<Item> SCXRITE_HOE = ITEMS.register("scxrite_hoe", () -> new HoeItem(ModTiers.SCXRITE, -4, 0.0F, new Item.Properties()));

    // ---- scxrite armor ----
    public static final RegistryObject<Item> SCXRITE_HELMET = ITEMS.register("scxrite_helmet", () -> new ArmorItem(ModArmorMaterials.SCXRITE, ArmorItem.Type.HELMET, new Item.Properties()));
    public static final RegistryObject<Item> SCXRITE_CHESTPLATE = ITEMS.register("scxrite_chestplate", () -> new ArmorItem(ModArmorMaterials.SCXRITE, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final RegistryObject<Item> SCXRITE_LEGGINGS = ITEMS.register("scxrite_leggings", () -> new ArmorItem(ModArmorMaterials.SCXRITE, ArmorItem.Type.LEGGINGS, new Item.Properties()));
    public static final RegistryObject<Item> SCXRITE_BOOTS = ITEMS.register("scxrite_boots", () -> new ArmorItem(ModArmorMaterials.SCXRITE, ArmorItem.Type.BOOTS, new Item.Properties()));

    // ---- headwear ----
    public static final RegistryObject<Item> SHOCK_COLLAR = ITEMS.register("shock_collar", () -> new ShockCollarItem(new Item.Properties().rarity(Rarity.RARE)));

    // ---- special weapons ----
    public static final RegistryObject<Item> SCXRITY_BLADE = ITEMS.register("scxrity_blade", () -> new ScxrityBladeItem(ModTiers.SCXRITY, 3, -2.2F, new Item.Properties().rarity(Rarity.EPIC).fireResistant()));
    public static final RegistryObject<Item> VOLTCRUSHER_HAMMER = ITEMS.register("voltcrusher_hammer", () -> new VoltcrusherHammerItem(ModTiers.SCXRITE, 7, -3.4F, new Item.Properties().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> STATIC_STAFF = ITEMS.register("static_staff", () -> new StaticStaffItem(new Item.Properties().durability(520).rarity(Rarity.EPIC).fireResistant()));

    // ---- drops of Lord Scxr, the 37th sin ----
    public static final RegistryObject<Item> USELESSNESS_ESSENCE = ITEMS.register("uselessness_essence", () -> new LoreItem(new Item.Properties().rarity(Rarity.UNCOMMON).fireResistant()));
    public static final RegistryObject<Item> THIRTY_SEVEN_SINS_SWORD = ITEMS.register("thirty_seven_sins_sword", () -> new SinsSwordItem(ModTiers.SCXRITY, 31, -2.0F, new Item.Properties().rarity(Rarity.EPIC).fireResistant()));
    public static final RegistryObject<Item> BUNNY_EARS = ITEMS.register("reverse_bunny_ears", () -> new CostumeItem(ModArmorMaterials.BUNNY, ArmorItem.Type.HELMET, new Item.Properties().rarity(Rarity.EPIC).fireResistant()));
    public static final RegistryObject<Item> BUNNY_TOP = ITEMS.register("reverse_bunny_top", () -> new CostumeItem(ModArmorMaterials.BUNNY, ArmorItem.Type.CHESTPLATE, new Item.Properties().rarity(Rarity.EPIC).fireResistant()));
    public static final RegistryObject<Item> BUNNY_TIGHTS = ITEMS.register("reverse_bunny_tights", () -> new CostumeItem(ModArmorMaterials.BUNNY, ArmorItem.Type.LEGGINGS, new Item.Properties().rarity(Rarity.EPIC).fireResistant()));
    public static final RegistryObject<Item> BUNNY_HEELS = ITEMS.register("reverse_bunny_boots", () -> new CostumeItem(ModArmorMaterials.BUNNY, ArmorItem.Type.BOOTS, new Item.Properties().rarity(Rarity.EPIC).fireResistant()));
    public static final RegistryObject<Item> MAID_DRESS = ITEMS.register("maid_dress", () -> new CostumeItem(ModArmorMaterials.MAID, ArmorItem.Type.CHESTPLATE, new Item.Properties().rarity(Rarity.EPIC).fireResistant()));
    public static final RegistryObject<Item> STAR_FIGHTER_PILLOW = ITEMS.register("star_fighter_pillow", () -> new BodyPillowItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));

    // ---- pipe stuff ----
    public static final RegistryObject<Item> PIPE_ARTIFACT = ITEMS.register("artifact_of_the_37th_pipe", () -> new PipeArtifactItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
    public static final RegistryObject<Item> COBBLE_GEN_SWORD = ITEMS.register("cobble_gen_sword", () -> new CobbleGenSwordItem(new Item.Properties().rarity(Rarity.RARE).fireResistant()));

    public static final RegistryObject<Item> VOID_BUBBLER = ITEMS.register("void_bubbler", () -> new VoidBubblerItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> VOID_JOINT = ITEMS.register("void_joint", () -> new VoidJointItem(new Item.Properties().durability(VoidJointItem.PUFFS).setNoRepair().rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> STORM_WYRM_BONG = ITEMS.register("storm_wyrm_bong", () -> new StormWyrmBongItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<Item> GAS_MASK_BONG = ITEMS.register("gas_mask_bong", () -> new GasMaskBongItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> BLOOD_BUBBLER = ITEMS.register("blood_bubbler", () -> new BloodBubblerItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));

    // ---- spawn eggs ----
    public static final RegistryObject<Item> DOE_SPAWN_EGG = ITEMS.register("doe_spawn_egg", () -> new net.minecraftforge.common.ForgeSpawnEggItem(ModEntities.DOE, 0x6B4A2C, 0xE8B93F, new Item.Properties()));
    public static final RegistryObject<Item> SHADOW_WOLF_SPAWN_EGG = ITEMS.register("shadow_wolf_spawn_egg", () -> new net.minecraftforge.common.ForgeSpawnEggItem(ModEntities.SHADOW_WOLF, 0x050308, 0xE01B3C, new Item.Properties()));
    public static final RegistryObject<Item> CAPTAIN_47_SPAWN_EGG = ITEMS.register("captain_47_spawn_egg", () -> new net.minecraftforge.common.ForgeSpawnEggItem(ModEntities.CAPTAIN_47, 0x14213A, 0xC9963B, new Item.Properties()));
    public static final RegistryObject<Item> PIPE_DECKHAND_SPAWN_EGG = ITEMS.register("pipe_deckhand_spawn_egg", () -> new net.minecraftforge.common.ForgeSpawnEggItem(ModEntities.PIPE_DECKHAND, 0xC9963B, 0x5FF6E8, new Item.Properties()));
    public static final RegistryObject<Item> LORD_SCXR_SPAWN_EGG = ITEMS.register("lord_scxr_spawn_egg", () -> new net.minecraftforge.common.ForgeSpawnEggItem(ModEntities.LORD_SCXR, 0x0B0710, 0xD11A3A, new Item.Properties()));
}
