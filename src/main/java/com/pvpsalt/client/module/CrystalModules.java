package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;
import com.pvpsalt.client.util.ClickEdges;
import com.pvpsalt.client.util.Ctx;
import com.pvpsalt.client.util.Inputs;
import com.pvpsalt.client.util.ItemUtil;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;

/** ClickCrystals-style hotkey modules. Every action still needs a real click from you. */
final class CrystalModules {
    private CrystalModules() {}
}

/** Left click places an end crystal when you aim at obsidian / bedrock. */
final class ClickCrystal extends Module {
    ClickCrystal() { super("Click Crystal", "Left click places an end crystal on obsidian/bedrock.", Category.CPVP); }

    @Override
    public void onTick() {
        var p = mc.player;
        if (p == null || mc.gameMode == null || !ClickEdges.left) return;
        if (!Ctx.held().equals("end_crystal")) return;
        var b = Ctx.block();
        String id = Ctx.blockId(b);
        if (b == null || !(id.equals("obsidian") || id.equals("bedrock"))) return;
        mc.gameMode.useItemOn(p, InteractionHand.MAIN_HAND, b);
        p.swing(InteractionHand.MAIN_HAND);
        mc.gameMode.stopDestroyBlock();
        mc.options.keyAttack.setDown(false);
    }
}

/** Removes an end crystal on your screen the moment you punch it. */
final class ClientCrystals extends Module {
    private final List<Entity> queue = new ArrayList<>();

    ClientCrystals() { super("Client Crystals", "Crystals vanish client-side the moment you hit them.", Category.CPVP); }

    @Override
    public void onAttack(Entity e) { if (e instanceof EndCrystal) queue.add(e); }

    @Override
    public void onTick() {
        for (Entity e : queue) e.discard();
        queue.clear();
    }
}

/** Hit a shielding player with an axe: switch to your sword. */
final class SwordSwap extends Module {
    SwordSwap() { super("Sword Swap", "Hit a blocking player with an axe -> switch to sword.", Category.CPVP); }

    @Override
    public void onTick() {
        if (mc.player == null || !ClickEdges.left || !Ctx.isAxe(Ctx.held())) return;
        LivingEntity t = Ctx.entity();
        if (t == null || !t.isBlocking()) return;
        int s = ItemUtil.findHotbar(ItemUtil::isSword);
        if (s >= 0) ItemUtil.select(s);
    }
}

/** Refills an empty hotbar slot with the same item from your inventory. */
final class AutoReplenish extends Module {
    private final String[] last = new String[9];
    private int cooldown;

    AutoReplenish() { super("Auto Replenish", "Refills emptied hotbar slots from your inventory.", Category.CPVP); }

    @Override
    public void onTick() {
        var p = mc.player;
        if (p == null || mc.gameMode == null || mc.screen != null) return;
        if (cooldown > 0) { cooldown--; return; }
        var inv = p.getInventory();
        for (int i = 0; i < 9; i++) {
            ItemStack s = inv.getItem(i);
            if (!s.isEmpty()) { last[i] = ItemUtil.path(s); continue; }
            if (last[i] == null) continue;
            var menu = p.inventoryMenu;
            for (int slot = 9; slot <= 35; slot++) {
                ItemStack c = menu.getSlot(slot).getItem();
                if (!c.isEmpty() && ItemUtil.path(c).equals(last[i])) {
                    mc.gameMode.handleInventoryMouseClick(menu.containerId, slot, i, ClickType.SWAP, p);
                    cooldown = 3;
                    return;
                }
            }
            last[i] = null;
        }
    }
}

/** Clicks the respawn button for you. */
final class AutoRespawn extends Module {
    private final Setting.Num delay = new Setting.Num("Delay (ticks)", 10, 0, 60, 1);
    private int dead;

    AutoRespawn() {
        super("Auto Respawn", "Respawns automatically after you die.", Category.CPVP);
        settings.add(delay);
    }

    @Override
    public void onTick() {
        var p = mc.player;
        if (p == null) { dead = 0; return; }
        if (p.isDeadOrDying()) {
            if (++dead >= delay.i()) { p.respawn(); dead = 0; }
        } else {
            dead = 0;
        }
    }
}

/** Sends a message when a player you just hit dies. */
final class AutoGg extends Module {
    private final Setting.Text message = new Setting.Text("Message", "gg");
    private Player target;
    private int sinceHit;

    AutoGg() {
        super("Auto GG", "Sends a message when a player you hit dies.", Category.CPVP);
        settings.add(message);
    }

    @Override
    public void onAttack(Entity e) {
        if (e instanceof Player pl) { target = pl; sinceHit = 0; }
    }

    @Override
    public void onTick() {
        if (mc.player == null || target == null) return;
        if (++sinceHit > 200) { target = null; return; }
        if (!target.isAlive() || target.getHealth() <= 0) {
            if (!message.value.isBlank()) mc.player.connection.sendChat(message.value);
            target = null;
        }
    }
}

/** Holds the forward key for you. */
final class AutoWalk extends Module {
    AutoWalk() { super("Auto Walk", "Presses the walk key for you.", Category.CPVP); }

    @Override
    public void onTick() {
        if (mc.player != null && mc.screen == null) mc.options.keyUp.setDown(true);
    }

    @Override
    public void onDisable() { mc.options.keyUp.setDown(false); }
}

/** While you hold left click on a block, switches to the fastest tool in your hotbar. */
final class ToolSwitcher extends Module {
    ToolSwitcher() { super("Tool Switcher", "Mining a block -> switch to the best tool.", Category.CPVP); }

    @Override
    public void onTick() {
        var p = mc.player;
        if (p == null || mc.level == null || mc.screen != null || !Inputs.mouse(0)) return;
        var b = Ctx.block();
        if (b == null) return;
        var state = mc.level.getBlockState(b.getBlockPos());
        int best = -1;
        float speed = 1.0f;
        for (int i = 0; i < 9; i++) {
            float sp = p.getInventory().getItem(i).getDestroySpeed(state);
            if (sp > speed) { speed = sp; best = i; }
        }
        if (best >= 0 && best != ItemUtil.selected()) ItemUtil.select(best);
    }
}

