package com.scxr.everything.event;

import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import com.scxr.everything.block.ScxrPortalBlock;
import com.scxr.everything.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityStruckByLightningEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ScxrsEverything.MODID)
public class ModEvents {
    private static boolean wearsCollar(LivingEntity e) {
        return e.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.SHOCK_COLLAR.get());
    }

    /** Anyone who hits a collar wearer in melee gets zapped. */
    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof Player player) || !wearsCollar(player)) return;
        if (!(player.level() instanceof ServerLevel level)) return;
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker) || attacker == player) return;
        if (event.getSource().getDirectEntity() != attacker) return;
        if (player.getCooldowns().isOnCooldown(ModItems.SHOCK_COLLAR.get())) return;

        attacker.hurt(level.damageSources().indirectMagic(player, player), 5.0F);
        attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
        attacker.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, attacker.getX(), attacker.getY() + 1, attacker.getZ(), 25, 0.4, 0.6, 0.4, 0.15);
        level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.5F, 1.8F);
        player.getCooldowns().addCooldown(ModItems.SHOCK_COLLAR.get(), 50);
    }

    /** The collar grounds lightning: no damage or fire, and you absorb the charge as Strength. */
    @SubscribeEvent
    public static void onStruck(EntityStruckByLightningEvent event) {
        if (event.getEntity() instanceof Player player && wearsCollar(player)) {
            event.setCanceled(true);
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 20 * 30, 1));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 30, 1));
        }
    }

    /** Players standing perfectly still don't always trigger block "inside" callbacks, so check the portal every tick. */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player.level() instanceof ServerLevel level)) return;
        Player player = event.player;
        AABB box = player.getBoundingBox();
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY, box.minZ), BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
            var state = level.getBlockState(pos);
            if (!state.is(ModBlocks.SCXR_PORTAL.get())) continue;
            for (AABB part : state.getShape(level, pos).toAabbs()) {
                if (part.move(pos).intersects(box)) {
                    ScxrPortalBlock.handleInside(level, pos.immutable(), player);
                    return;
                }
            }
        }
    }
}
