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
}
