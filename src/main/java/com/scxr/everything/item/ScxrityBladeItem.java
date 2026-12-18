package com.scxr.everything.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Scxrity Blade: strikes chain to nearby enemies, right-click performs a Static Dash. */
public class ScxrityBladeItem extends SwordItem {
    public ScxrityBladeItem(Tier tier, int damage, float speed, Properties props) {
        super(tier, damage, speed, props);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, target, attacker);
        if (attacker.level() instanceof ServerLevel sl) {
            ShockUtil.chain(sl, attacker, target, 3, 6.0, 5.0F);
            if (attacker.getRandom().nextFloat() < 0.15F) {
                ShockUtil.visualBolt(sl, target.position());
            }
        }
        return result;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        Vec3 look = player.getLookAngle();
        Vec3 dash = new Vec3(look.x, Math.max(look.y * 0.5, 0.08), look.z).normalize().scale(2.1);
        if (level instanceof ServerLevel sl) {
            player.setDeltaMovement(dash);
            player.hurtMarked = true;
            player.fallDistance = 0;
            var box = player.getBoundingBox().expandTowards(dash.scale(2.0)).inflate(1.2);
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive() && !e.isAlliedTo(player))) {
                e.hurt(sl.damageSources().indirectMagic(player, player), 7.0F);
                ShockUtil.arc(sl, player.getEyePosition(), e.getEyePosition());
            }
            sl.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1, player.getZ(), 30, 0.5, 0.7, 0.5, 0.2);
            level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.6F, 1.6F);
            stack.hurtAndBreak(2, player, p -> p.broadcastBreakEvent(hand));
        }
        player.getCooldowns().addCooldown(this, 50);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.scxrs_everything.scxrity_blade.1").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.scxrs_everything.scxrity_blade.2").withStyle(ChatFormatting.AQUA));
    }
}
