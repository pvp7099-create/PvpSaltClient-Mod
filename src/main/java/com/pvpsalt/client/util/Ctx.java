package com.pvpsalt.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** What the player is holding / looking at, as plain ids. */
public final class Ctx {
    private Ctx() {}

    public static String held() {
        var p = Minecraft.getInstance().player;
        return p == null ? "" : ItemUtil.path(p.getMainHandItem());
    }

    public static BlockHitResult block() {
        var mc = Minecraft.getInstance();
        if (mc.hitResult instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK) return b;
        return null;
    }

    public static String blockId(BlockHitResult b) {
        var mc = Minecraft.getInstance();
        if (b == null || mc.level == null) return "";
        return BuiltInRegistries.BLOCK.getKey(mc.level.getBlockState(b.getBlockPos()).getBlock()).getPath();
    }

    public static LivingEntity entity() {
        var mc = Minecraft.getInstance();
        if (mc.hitResult instanceof EntityHitResult e && e.getEntity() instanceof LivingEntity le) return le;
        return null;
    }

    public static boolean isSword(String id) { return id.endsWith("_sword"); }
    public static boolean isAxe(String id) { return id.endsWith("_axe"); }

    public static int slotOf(String id) { return ItemUtil.findHotbar(s -> ItemUtil.path(s).equals(id)); }
    public static int slotOfAny(String... ids) {
        for (String id : ids) { int s = slotOf(id); if (s >= 0) return s; }
        return -1;
    }
}
