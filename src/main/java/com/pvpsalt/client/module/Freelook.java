package com.pvpsalt.client.module;

import com.pvpsalt.client.util.CameraControl;
import org.lwjgl.glfw.GLFW;

/** Hold the key (default Left Alt) and move the mouse to look around without turning your player. */
public class Freelook extends Module {
    public Freelook() {
        super("Freelook", "Hold the key to look around without turning your player.", Category.VISUALS);
        hold = true;
        key = GLFW.GLFW_KEY_LEFT_ALT;
    }

    @Override
    public void onEnable() {
        if (mc.player == null) return;
        CameraControl.yaw = mc.player.getYRot();
        CameraControl.pitch = mc.player.getXRot();
        CameraControl.freelook = true;
    }

    @Override
    public void onDisable() { CameraControl.freelook = false; }
}
