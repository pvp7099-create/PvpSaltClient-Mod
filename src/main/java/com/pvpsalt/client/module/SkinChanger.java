package com.pvpsalt.client.module;

import com.pvpsalt.client.gui.SkinScreen;
import com.pvpsalt.client.setting.Setting;
import com.pvpsalt.client.util.SkinStore;
import com.pvpsalt.client.util.TextureStore;
import net.minecraft.client.Minecraft;

/** Changes the skin of YOUR player on YOUR screen to a PNG from config/pvpsaltclient/skins (others see your real skin). */
public class SkinChanger extends Module {
    public SkinChanger() {
        super("Skin Changer", "Use any skin PNG for your own player (only you see it).", Category.LIVE);
        add(new Setting.Button("Open skin picker", () -> {
            Minecraft m = Minecraft.getInstance();
            m.setScreen(new SkinScreen(m.screen));
        }));
    }

    @Override
    public void onEnable() { if (mc.level != null && SkinStore.selected() != null) TextureStore.reapply(); }

    @Override
    public void onDisable() { if (mc.level != null) TextureStore.reapply(); }
}
