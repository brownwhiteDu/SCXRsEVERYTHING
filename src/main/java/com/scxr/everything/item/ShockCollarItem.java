package com.scxr.everything.item;

import com.scxr.everything.registry.ModArmorMaterials;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** The Shock Collar: charged headwear. See ModEvents for the retaliation and lightning-immunity logic. */
public class ShockCollarItem extends ArmorItem {
    public ShockCollarItem(Properties props) {
        super(ModArmorMaterials.SHOCK_COLLAR, Type.HELMET, props);
    }

    @Override
    public void onArmorTick(ItemStack stack, Level level, Player player) {
        if (!level.isClientSide) {
            if (player.tickCount % 40 == 0) {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 0, true, false, true));
            }
        } else if (level.random.nextInt(14) == 0) {
            level.addParticle(ParticleTypes.ELECTRIC_SPARK,
                    player.getX() + (level.random.nextDouble() - 0.5) * 0.7,
                    player.getEyeY() - 0.1 + (level.random.nextDouble() - 0.5) * 0.4,
                    player.getZ() + (level.random.nextDouble() - 0.5) * 0.7, 0, 0, 0);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.scxrs_everything.shock_collar.1").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.scxrs_everything.shock_collar.2").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.scxrs_everything.shock_collar.3").withStyle(ChatFormatting.AQUA));
    }
}
