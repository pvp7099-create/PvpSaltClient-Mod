package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public abstract class Module {
    public final String name, description;
    public final Category category;
    public boolean enabled;
    /** GLFW key code, -1 = unbound. */
    public int key = -1;
    /** If true, the module is active only while its key is held (zoom). */
    public boolean hold;
    public final List<Setting> settings = new ArrayList<>();
    protected final Minecraft mc = Minecraft.getInstance();

    protected Module(String name, String description, Category category) {
        this.name = name; this.description = description; this.category = category;
    }

    protected <S extends Setting> S add(S s) { settings.add(s); return s; }

    public void setEnabled(boolean v) {
        if (enabled == v) return;
        enabled = v;
        if (v) onEnable(); else onDisable();
    }

    public void toggle() { setEnabled(!enabled); }

    /** Called when the module's key is pressed (non-hold modules). */
    public void onKey() { toggle(); }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick() {}
    /** Called when the local player attacks an entity (before the packet is sent). */
    public void onAttack(net.minecraft.world.entity.Entity e) {}
    public void onRender(GuiGraphics g) {}
}
