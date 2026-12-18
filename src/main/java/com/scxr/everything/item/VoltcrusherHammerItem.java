package com.scxr.everything.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Voltcrusher Hammer: heavy hits stun, right-click unleashes a shockwave slam. */
public class VoltcrusherHammerItem extends SwordItem {
    public VoltcrusherHammerItem(Tier tier, int damage, float speed, Properties props) {
        super(tier, damage, speed, props);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, target, attacker);
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 3));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 1));
        if (attacker.level() instanceof ServerLevel sl) {
            ShockUtil.visualBolt(sl, target.position());
        }
        return result;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        if (level instanceof ServerLevel sl) {
            double radius = 6.0;
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius),
                    e -> e != player && e.isAlive() && !e.isAlliedTo(player) && e.distanceToSqr(player) <= radius * radius)) {
                e.hurt(sl.damageSources().playerAttack(player), 10.0F);
                e.knockback(1.5, player.getX() - e.getX(), player.getZ() - e.getZ());
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
                e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
            }
            for (int i = 0; i < 48; i++) {
                double a = i / 48.0 * Math.PI * 2;
                for (double r = 1.0; r <= radius; r += 1.5) {
                    sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX() + Math.cos(a) * r, player.getY() + 0.2,
                            player.getZ() + Math.sin(a) * r, 1, 0.05, 0.05, 0.05, 0.02);
                }
            }
            sl.sendParticles(ParticleTypes.EXPLOSION, player.getX(), player.getY() + 0.5, player.getZ(), 3, 1.0, 0.1, 1.0, 0.0);
            level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 1.2F, 0.7F);
            level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.8F, 0.5F);
            stack.hurtAndBreak(5, player, p -> p.broadcastBreakEvent(hand));
        }
        player.getCooldowns().addCooldown(this, 100);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.scxrs_everything.voltcrusher_hammer.1").withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.translatable("tooltip.scxrs_everything.voltcrusher_hammer.2").withStyle(ChatFormatting.YELLOW));
    }
}
