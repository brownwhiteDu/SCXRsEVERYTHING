package com.scxr.everything.world;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.ITeleporter;

import java.util.function.Function;

/** Moves an entity between the Overworld (or any dimension) and the Scxr Realm, 1:1, building a portal if needed. */
public class ScxrTeleporter implements ITeleporter {
    @Override
    public boolean isVanilla() {
        return false;
    }

    @Override
    public PortalInfo getPortalInfo(Entity entity, ServerLevel dest, Function<ServerLevel, PortalInfo> defaultPortalInfo) {
        Vec3 pos = PortalHelper.findOrCreateExit(dest, entity.getX(), entity.getZ());
        return new PortalInfo(pos, Vec3.ZERO, entity.getYRot(), entity.getXRot());
    }

    @Override
    public Entity placeEntity(Entity entity, ServerLevel currentWorld, ServerLevel destWorld, float yaw, Function<Boolean, Entity> repositionEntity) {
        Entity e = repositionEntity.apply(false);
        e.setPortalCooldown();
        return e;
    }
}
