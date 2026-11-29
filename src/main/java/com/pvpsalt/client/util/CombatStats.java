package com.pvpsalt.client.util;

import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class CombatStats {
    public static int combo;
    public static double lastReach = -1;
    public static long lastHitMs;
    private static int prevHurt;

    private CombatStats() {}

    public static void onAttack(Player p, Entity e) {
        Vec3 eye = p.getEyePosition();
        AABB box = e.getBoundingBox();
        Optional<Vec3> hit = box.clip(eye, eye.add(p.getLookAngle().scale(10)));
        lastReach = hit.isPresent() ? eye.distanceTo(hit.get()) : eye.distanceTo(box.getCenter());
        if (e instanceof LivingEntity) {
            combo++;
            lastHitMs = System.currentTimeMillis();
        }
    }

    public static void tick(Minecraft mc) {
        if (mc.player == null) { combo = 0; prevHurt = 0; return; }
        int h = mc.player.hurtTime;
        if (h > 0 && prevHurt == 0) combo = 0;
        prevHurt = h;
        if (combo > 0 && System.currentTimeMillis() - lastHitMs > 3000) combo = 0;
    }
}
