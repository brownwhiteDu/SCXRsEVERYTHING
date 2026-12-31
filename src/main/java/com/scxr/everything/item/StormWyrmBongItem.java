package com.scxr.everything.item;

import com.scxr.everything.client.BubblerClient;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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

/** Storm Wyrm Bong: the upgraded Void Bubbler. Makes you fast and strong, and the smoke calls lightning on what's in front of you (see BubblerEvents). */
public class StormWyrmBongItem extends VoidBubblerItem {
    public StormWyrmBongItem(Properties props) { super(props); }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        super.onUseTick(level, user, stack, remaining);
        if (!(level instanceof ServerLevel sl) || remaining % 2 != 0) return;
        // smoke streams out of the wyvern's two nostrils while you draw
        Vec3 look = user.getLookAngle(), side = new Vec3(-look.z, 0, look.x).normalize().scale(0.07);
        Vec3 nose = user.getEyePosition().add(look.scale(1.0)).add(0, -0.08, 0);
        for (int s = -1; s <= 1; s += 2) {
            Vec3 p = nose.add(side.scale(s)), v = look.scale(0.09).add(side.scale(s * 0.35));
            sl.sendParticles(ParticleTypes.SMOKE, p.x, p.y, p.z, 0, v.x, v.y - 0.01, v.z, 1);
        }
        if (remaining % 6 == 0) sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, nose.x, nose.y, nose.z, 2, 0.25, 0.15, 0.25, 0.02);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (!(level instanceof ServerLevel sl) || !(user instanceof Player player) || !burnFuel(player)) return stack;
        if (!puff(sl, player, KIND_STORM)) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 400, 1));
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 400, 1));
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
        }
        player.getCooldowns().addCooldown(this, 200);
        return stack;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) { consumer.accept(BubblerClient.STORM_WYRM); }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        for (int i = 1; i <= 4; i++) tooltip.add(Component.translatable("tooltip.scxrs_everything.storm_wyrm_bong." + i).withStyle(i == 4 ? ChatFormatting.DARK_GRAY : ChatFormatting.LIGHT_PURPLE));
    }
}
