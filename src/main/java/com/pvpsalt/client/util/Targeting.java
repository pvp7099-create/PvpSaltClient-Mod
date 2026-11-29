package com.pvpsalt.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public final class Targeting {
    public record Result(LivingEntity entity, double dist) {}

    private Targeting() {}

    /** Living entity under the crosshair within the given range (independent of the held item's reach). */
    public static Result find(double range) {
        var p = Minecraft.getInstance().player;
        if (p == null) return null;
        Vec3 eye = p.getEyePosition();
        Vec3 look = p.getLookAngle();
        Vec3 end = eye.add(look.scale(range));
        AABB box = p.getBoundingBox().expandTowards(look.scale(range)).inflate(1.0);
        EntityHitResult r = ProjectileUtil.getEntityHitResult(p, eye, end, box,
                e -> e instanceof LivingEntity && !e.isSpectator() && e.isPickable(), range * range);
        if (r == null || !(r.getEntity() instanceof LivingEntity le)) return null;
        return new Result(le, r.getLocation().distanceTo(eye));
    }
}
