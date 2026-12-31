package com.scxr.everything.event;

import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.item.VoidBubblerItem;
import com.scxr.everything.registry.ModSounds;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

/** The exhale after a puff from the Void Bubbler: smoke rolls out of the player's mouth and dazes hostile mobs in it. */
@Mod.EventBusSubscriber(modid = ScxrsEverything.MODID)
public class BubblerEvents {
    private static final DustParticleOptions VIOLET = new DustParticleOptions(new Vector3f(0.62F, 0.35F, 0.95F), 1.3F);
    private static final DustParticleOptions RED = new DustParticleOptions(new Vector3f(0.85F, 0.04F, 0.10F), 1.8F);
    private static final DustParticleOptions STORM = new DustParticleOptions(new Vector3f(0.78F, 0.55F, 1.0F), 1.5F);
    private static final DustParticleOptions GREY = new DustParticleOptions(new Vector3f(0.55F, 0.52F, 0.60F), 1.3F);

    /** Mobs can't pick a useless player as a target. Bosses still can. */
    @SubscribeEvent
    public static void onTarget(LivingChangeTargetEvent event) {
        if (event.getNewTarget() instanceof ServerPlayer player && event.getEntity().canChangeDimensions()
                && player.level().getGameTime() < player.getPersistentData().getLong(VoidBubblerItem.IGNORED_UNTIL)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        CompoundTag data = player.getPersistentData();
        int left = data.getInt(VoidBubblerItem.EXHALE);
        if (left <= 0) return;
        if (left == 1) data.remove(VoidBubblerItem.EXHALE); else data.putInt(VoidBubblerItem.EXHALE, left - 1);
        ServerLevel level = player.serverLevel();
        int kind = data.getInt(VoidBubblerItem.SMOKE_KIND);
        boolean useless = kind == VoidBubblerItem.KIND_USELESS, blood = kind == VoidBubblerItem.KIND_BLOOD, storm = kind == VoidBubblerItem.KIND_STORM;
        Vec3 look = player.getLookAngle(), mouth = player.getEyePosition().add(look.scale(0.9)).add(0, -0.45, 0);
        if (left == VoidBubblerItem.EXHALE_TICKS) level.playSound(null, player.blockPosition(), ModSounds.BUBBLER_EXHALE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        // count 0 = one particle with an exact velocity, so the smoke really streams forward
        for (int i = 0; i < 2; i++) {
            Vec3 v = look.scale(0.10 + level.random.nextDouble() * 0.10).add(level.random.nextGaussian() * 0.012, 0.012 + level.random.nextGaussian() * 0.012, level.random.nextGaussian() * 0.012);
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, mouth.x, mouth.y, mouth.z, 0, v.x, v.y, v.z, 1);
        }
        double reach = (VoidBubblerItem.EXHALE_TICKS - left) * 0.12;
        Vec3 p = mouth.add(look.scale(reach));
        level.sendParticles(blood ? RED : storm ? STORM : useless ? GREY : VIOLET, p.x, p.y, p.z, blood ? 6 : 2, 0.15 + reach * 0.12, 0.15 + reach * 0.1, 0.15 + reach * 0.12, 0);
        if (storm && left % 3 == 0) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 3, 0.2 + reach * 0.12, 0.2, 0.2 + reach * 0.12, 0.05);
        if (left == VoidBubblerItem.EXHALE_TICKS / 2 && useless) {
            // you're not worth fighting: mobs around you forget about you (bosses don't)
            for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(12), m -> m.getTarget() == player && m.canChangeDimensions())) {
                mob.setTarget(null);
                mob.setLastHurtByMob(null);
                mob.getNavigation().stop();
            }
        } else if (left == VoidBubblerItem.EXHALE_TICKS / 2) {
            double range = storm ? 10 : 6;
            int bolts = 5;
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(range), e -> e instanceof Enemy && e.isAlive())) {
                Vec3 d = e.getBoundingBox().getCenter().subtract(mouth);
                if (d.length() > range || (d.length() > 1.5 && d.normalize().dot(look) < 0.6)) continue;
                if (blood) {
                    e.setSecondsOnFire(8);
                    e.hurt(level.damageSources().indirectMagic(player, player), 16.0F);
                }
                if (storm && bolts-- > 0) {
                    // only for show: no fire and no charged creepers. The damage is dealt here, so it can't hit you or your pets
                    LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
                    if (bolt != null) {
                        bolt.moveTo(e.position());
                        bolt.setVisualOnly(true);
                        level.addFreshEntity(bolt);
                    }
                    e.hurt(level.damageSources().indirectMagic(player, player), 12.0F);
                }
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 2), player);
                e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 1), player);
                e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 0), player);
            }
        }
    }
}
