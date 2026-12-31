package com.scxr.everything.item;

import com.scxr.everything.client.JointClient;
import com.scxr.everything.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

/**
 * Void Joint: rolled void, lit once and good for six puffs. Each puff burns it down a bit (durability, with a shorter model),
 * then it's gone. Weaker than the Void Bubbler, but needs no fuel. The exhale and the cough are shared with the bubbler.
 */
public class VoidJointItem extends VoidBubblerItem {
    public static final int PUFFS = 6;
    private static final int DRAW_TICKS = 32;

    public VoidJointItem(Properties props) { super(props); }

    @Override public int getUseDuration(ItemStack stack) { return DRAW_TICKS; }
    @Override public boolean isEnchantable(ItemStack stack) { return false; }
    @Override public boolean isBookEnchantable(ItemStack stack, ItemStack book) { return false; }
    /** Burning down doesn't make the hand dip as if you had switched items. */
    @Override public boolean shouldCauseReequipAnimation(ItemStack from, ItemStack to, boolean slotChanged) { return slotChanged || !to.is(from.getItem()); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isUnderWater()) return InteractionResultHolder.fail(stack);
        player.startUsingItem(hand);
        // only a fresh one needs the lighter
        if (!stack.isDamaged()) level.playSound(null, player.blockPosition(), ModSounds.BUBBLER_LIGHT.get(), SoundSource.PLAYERS, 0.8F, 1.1F);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        user.yBodyRot = Mth.rotLerp(0.5F, user.yBodyRot, user.getYHeadRot());
        if (!(level instanceof ServerLevel sl)) return;
        int drawn = DRAW_TICKS - remaining;
        if (drawn >= 5 && drawn < 27 && (drawn - 5) % 9 == 0) sl.playSound(null, user.blockPosition(), ModSounds.JOINT_DRAW.get(), SoundSource.PLAYERS, 0.8F, 0.95F + drawn * 0.005F);
        if (remaining % 8 == 0) {
            Vec3 p = user.getEyePosition().add(user.getLookAngle().scale(0.95)).add(0, -0.12, 0);
            sl.sendParticles(ParticleTypes.SMOKE, p.x, p.y, p.z, 1, 0.01, 0.01, 0.01, 0.002);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (!(level instanceof ServerLevel sl) || !(user instanceof Player player)) return stack;
        if (!puff(sl, player, KIND_VOID)) {
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0));
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 400, 0));
            player.addEffect(new MobEffectInstance(MobEffects.JUMP, 400, 1));
        }
        player.getCooldowns().addCooldown(this, EXHALE_TICKS + 6);
        stack.hurtAndBreak(1, player, p -> {
            sl.playSound(null, p.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.3F, 1.6F);
            p.displayClientMessage(Component.translatable("message.scxrs_everything.void_joint.gone").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC), true);
        });
        return stack;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) { consumer.accept(JointClient.EXTENSIONS); }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        for (int i = 1; i <= 4; i++) tooltip.add(Component.translatable("tooltip.scxrs_everything.void_joint." + i).withStyle(i == 4 ? ChatFormatting.DARK_GRAY : ChatFormatting.LIGHT_PURPLE));
    }
}
