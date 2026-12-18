package com.scxr.everything.registry;

import com.scxr.everything.ScxrsEverything;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.function.Supplier;

public enum ModArmorMaterials implements ArmorMaterial {
    // defense order: helmet, chestplate, leggings, boots
    SCXRITE("scxrite", 36, new int[]{3, 8, 6, 3}, 20, SoundEvents.ARMOR_EQUIP_NETHERITE, 3.0F, 0.1F,
            () -> Ingredient.of(ModItems.SCXRITE_INGOT.get())),
    SHOCK_COLLAR("shock_collar", 30, new int[]{3, 0, 0, 0}, 25, SoundEvents.ARMOR_EQUIP_CHAIN, 2.0F, 0.0F,
            () -> Ingredient.of(ModItems.SCXRITE_INGOT.get()));

    private static final int[] BASE_DURABILITY = {11, 16, 15, 13};

    private final String name;
    private final int durabilityMultiplier;
    private final int[] defense;
    private final int enchantability;
    private final SoundEvent equipSound;
    private final float toughness;
    private final float knockbackResistance;
    private final Supplier<Ingredient> repair;

    ModArmorMaterials(String name, int durabilityMultiplier, int[] defense, int enchantability, SoundEvent equipSound,
                      float toughness, float knockbackResistance, Supplier<Ingredient> repair) {
        this.name = name;
        this.durabilityMultiplier = durabilityMultiplier;
        this.defense = defense;
        this.enchantability = enchantability;
        this.equipSound = equipSound;
        this.toughness = toughness;
        this.knockbackResistance = knockbackResistance;
        this.repair = repair;
    }

    private static int idx(ArmorItem.Type type) {
        switch (type) {
            case HELMET: return 0;
            case CHESTPLATE: return 1;
            case LEGGINGS: return 2;
            default: return 3;
        }
    }

    @Override public int getDurabilityForType(ArmorItem.Type type) { return BASE_DURABILITY[idx(type)] * durabilityMultiplier; }
    @Override public int getDefenseForType(ArmorItem.Type type) { return defense[idx(type)]; }
    @Override public int getEnchantmentValue() { return enchantability; }
    @Override public SoundEvent getEquipSound() { return equipSound; }
    @Override public Ingredient getRepairIngredient() { return repair.get(); }
    @Override public String getName() { return ScxrsEverything.MODID + ":" + name; }
    @Override public float getToughness() { return toughness; }
    @Override public float getKnockbackResistance() { return knockbackResistance; }
}
