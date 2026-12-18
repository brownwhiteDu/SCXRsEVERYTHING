package com.scxr.everything.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Shared lightning-themed helpers for the Scxr weapons. */
public final class ShockUtil {
    private ShockUtil() {}

    /** Draws a jagged line of electric sparks between two points. */
    public static void arc(ServerLevel level, Vec3 from, Vec3 to) {
        Vec3 d = to.subtract(from);
        int steps = Math.max(2, (int) (d.length() * 3));
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            Vec3 p = from.add(d.scale(t));
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 1, 0.08, 0.08, 0.08, 0.0);
        }
    }

    /** Chain lightning that jumps from the first target to nearby living entities. */
    public static void chain(ServerLevel level, LivingEntity source, LivingEntity first, int jumps, double radius, float damage) {
        Set<Entity> hit = new HashSet<>();
        hit.add(first);
        hit.add(source);
        LivingEntity current = first;
        for (int i = 0; i < jumps; i++) {
            final LivingEntity from = current;
            List<LivingEntity> candidates = level.getEntitiesOfClass(LivingEntity.class, from.getBoundingBox().inflate(radius),
                    e -> e.isAlive() && !hit.contains(e) && !(e instanceof ArmorStand) && !e.isAlliedTo(source));
            LivingEntity next = null;
            double best = Double.MAX_VALUE;
            for (LivingEntity c : candidates) {
                double dist = c.distanceToSqr(from);
                if (dist < best) {
                    best = dist;
                    next = c;
                }
            }
            if (next == null) break;
            arc(level, from.getEyePosition(), next.getEyePosition());
            next.hurt(level.damageSources().indirectMagic(source, source), damage);
            hit.add(next);
            current = next;
        }
    }

    /** A harmless (no fire, no damage) lightning bolt for effect. */
    public static void visualBolt(ServerLevel level, Vec3 pos) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(pos);
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
    }
}
