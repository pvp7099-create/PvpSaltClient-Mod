package com.pvpsalt.client.module;

import com.pvpsalt.client.util.Inputs;
import com.pvpsalt.client.util.ItemUtil;
import java.util.function.Predicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * ClickCrystals-style helper: it only reacts to YOUR real left/right clicks (edge of the mouse button)
 * and switches hotbar slots; it never clicks for you.
 */
public abstract class ClickModule extends Module {
    private boolean prevL, prevR;

    protected ClickModule(String name, String description) { super(name, description, Category.CPVP); }

    protected abstract void onClick(boolean left, boolean right);

    @Override
    public void onTick() {
        if (mc.player == null || mc.screen != null) { prevL = prevR = false; return; }
        boolean l = Inputs.mouse(0), r = Inputs.mouse(1);
        boolean le = l && !prevL, re = r && !prevR;
        prevL = l; prevR = r;
        if (le || re) onClick(le, re);
    }

    protected ItemStack held() { return mc.player.getMainHandItem(); }
    protected boolean holdsSword() { return ItemUtil.isSword(held()); }
    protected boolean holds(String id) { return ItemUtil.path(held()).equals(id); }

    protected LivingEntity targetEntity() {
        return mc.hitResult instanceof EntityHitResult ehr && ehr.getEntity() instanceof LivingEntity le ? le : null;
    }

    /** Registry path of the block under the crosshair (e.g. "obsidian"), or null. */
    protected String targetBlock() {
        if (mc.level == null || !(mc.hitResult instanceof BlockHitResult bhr) || bhr.getType() != HitResult.Type.BLOCK) return null;
        return BuiltInRegistries.BLOCK.getKey(mc.level.getBlockState(bhr.getBlockPos()).getBlock()).getPath();
    }

    protected boolean swapTo(Predicate<ItemStack> p) {
        int i = ItemUtil.findHotbar(p);
        if (i < 0 || i == ItemUtil.selected()) return false;
        ItemUtil.select(i);
        return true;
    }

    protected static Predicate<ItemStack> is(String id) { return s -> ItemUtil.path(s).equals(id); }
}
