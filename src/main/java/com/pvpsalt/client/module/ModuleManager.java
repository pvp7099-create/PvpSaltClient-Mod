package com.pvpsalt.client.module;

import com.pvpsalt.client.gui.ClickGuiScreen;
import com.pvpsalt.client.util.CombatStats;
import com.pvpsalt.client.util.CpsTracker;
import com.pvpsalt.client.util.Inputs;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

public class ModuleManager {
    /** Right Shift opens the click GUI (same as Prestige). */
    public static final int GUI_KEY = GLFW.GLFW_KEY_RIGHT_SHIFT;

    /** Frame partial tick, updated before HUD modules render. */
    public static float partialTick;

    public final List<Module> modules = new ArrayList<>();
    private final Map<Module, Boolean> keyState = new HashMap<>();
    private boolean guiKeyDown;

    public ModuleManager() {
        // Combat
        reg(new Keystrokes());
        reg(new Cps());
        reg(new ReachDisplay());
        reg(new ComboDisplay());
        reg(new ToggleSprint());
        reg(new ToggleSneak());
        reg(new JumpReset());
        reg(new DamageIndicator());
        reg(new AutoSpearSwap());
        reg(new AutoStunSlam());
        // CpvpCrystal
        reg(new CrystalSwap());
        reg(new AutoHitCrystal());
        reg(new AutoTotem());
        reg(new QuickPearl());
        reg(new AxeSwap());
        reg(new SwordSwap());
        reg(new GapSwap());
        reg(new PearlSwitch());
        reg(new ObsidianSwitch());
        reg(new CrystalSwitch());
        reg(new CrystalAnchor());
        reg(new AnchorSwitch());
        reg(new BreachSwap());
        reg(new ElytraSwitch());
        reg(new ClickCrystal());
        reg(new ClientCrystals());
        reg(new AutoReplenish());
        reg(new AutoRespawn());
        reg(new AutoGg());
        reg(new AutoWalk());
        reg(new ToolSwitcher());
        reg(new TotemOverlay());
        reg(new NoViewBob());
        reg(new CrystalSpeed());
        reg(new ModuleList());
        // Live
        reg(new ClientName());
        reg(new NickHider());
        reg(new AntiVanish());
        reg(new FakeFps());
        reg(new ServerAddress());
        reg(new FakeChat());
        reg(new SkinChanger());
        // HUD
        reg(new FpsDisplay());
        reg(new PingDisplay());
        reg(new Coordinates());
        reg(new ItemCounter());
        reg(new ArmorStatus());
        reg(new PotionEffects());
        reg(new SpeedDisplay());
        reg(new ClockDisplay());
        reg(new MemoryDisplay());
        reg(new ServerInfo());
        reg(new PackDisplay());
        reg(new BlockIndicator());
        reg(new ItemInfo());
        reg(new AutoHideHud());
        reg(new NowPlaying());
        reg(new SkyTitle());
        // Visuals
        reg(new Zoom());
        reg(new Fullbright());
        reg(new AutoPerspective());
        reg(new Hitbox());
        reg(new Freelook());
        reg(new Freecam());
        reg(new TextureManagerModule());
        // Utility
        reg(new DropPrevention());
        reg(new ElytraSwap());
        reg(new MusicModule());
        reg(new Soundboard());
        reg(new AutoText(1, "/spawn"));
        reg(new AutoText(2, "gg"));
        reg(new AutoText(3, "/kit"));
    }

    private void reg(Module m) { modules.add(m); }

    public <T extends Module> T get(Class<T> c) {
        for (Module m : modules) if (c.isInstance(m)) return c.cast(m);
        return null;
    }

    public List<Module> byCategory(Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : modules) if (m.category == c) out.add(m);
        return out;
    }

    public void tick() {
        Minecraft mc = Minecraft.getInstance();
        CombatStats.tick(mc);
        if (mc.player == null || mc.level == null) return;
        com.pvpsalt.client.util.ClickEdges.tick();

        boolean gui = Inputs.key(GUI_KEY);
        if (mc.screen == null) {
            if (gui && !guiKeyDown) mc.setScreen(new ClickGuiScreen());
            for (Module m : modules) {
                if (m.key < 0) continue;
                boolean down = Inputs.key(m.key);
                boolean prev = keyState.getOrDefault(m, false);
                if (m.hold) m.setEnabled(down);
                else if (down && !prev) m.onKey();
                keyState.put(m, down);
            }
        } else {
            for (Module m : modules) if (m.hold && m.enabled) m.setEnabled(false);
            for (Module m : modules) keyState.put(m, m.key >= 0 && Inputs.key(m.key));
        }
        guiKeyDown = gui;

        for (Module m : modules) if (m.enabled) m.onTick();
    }

    public void render(GuiGraphics g, float pt) {
        partialTick = pt;
        Minecraft mc = Minecraft.getInstance();
        CpsTracker.update();
        if (mc.player == null || mc.options.hideGui) return;
        AutoHideHud ah = get(AutoHideHud.class);
        boolean hide = ah != null && ah.enabled && ah.hidden();
        for (Module m : modules) {
            if (!m.enabled) continue;
            if (hide && m instanceof HudModule) continue;
            m.onRender(g);
        }
    }

    public void onAttack(net.minecraft.world.entity.Entity e) {
        for (Module m : modules) if (m.enabled) m.onAttack(e);
    }

    public void shutdown() {
        com.pvpsalt.client.util.MusicPlayer.stop();
        for (Module m : modules) if (m.hold && m.enabled) m.setEnabled(false);
    }
}
