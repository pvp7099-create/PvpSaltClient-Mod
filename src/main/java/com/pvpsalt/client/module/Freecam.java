package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;
import com.pvpsalt.client.util.CameraControl;
import com.pvpsalt.client.util.Inputs;
import org.lwjgl.glfw.GLFW;

/** Press the key (default G) to fly the camera around while your player stays put; press again to return. */
public class Freecam extends Module {
    private final Setting.Num speed = add(new Setting.Num("Speed", 0.8, 0.1, 5.0, 0.1));

    public Freecam() {
        super("Freecam", "Fly the camera around (W/A/S/D, Space, Shift) while your player stays put.", Category.VISUALS);
        key = GLFW.GLFW_KEY_G;
    }

    @Override
    public void onEnable() {
        var p = mc.player;
        if (p == null) { enabled = false; return; }
        var eye = p.getEyePosition();
        CameraControl.x = CameraControl.px = eye.x;
        CameraControl.y = CameraControl.py = eye.y;
        CameraControl.z = CameraControl.pz = eye.z;
        CameraControl.yaw = p.getYRot();
        CameraControl.pitch = p.getXRot();
        CameraControl.freecam = true;
    }

    @Override
    public void onDisable() { CameraControl.freecam = false; }

    @Override
    public void onTick() {
        if (mc.player == null || !CameraControl.freecam) return;
        if (mc.screen == null) {
            double fwd = 0, side = 0, up = 0;
            if (Inputs.key(GLFW.GLFW_KEY_W)) fwd += 1;
            if (Inputs.key(GLFW.GLFW_KEY_S)) fwd -= 1;
            if (Inputs.key(GLFW.GLFW_KEY_D)) side += 1;
            if (Inputs.key(GLFW.GLFW_KEY_A)) side -= 1;
            if (Inputs.key(GLFW.GLFW_KEY_SPACE)) up += 1;
            if (Inputs.key(GLFW.GLFW_KEY_LEFT_SHIFT)) up -= 1;
            double yaw = Math.toRadians(CameraControl.yaw), pitch = Math.toRadians(CameraControl.pitch);
            double fx = -Math.sin(yaw) * Math.cos(pitch), fy = -Math.sin(pitch), fz = Math.cos(yaw) * Math.cos(pitch);
            double rx = -Math.cos(yaw), rz = -Math.sin(yaw);
            CameraControl.px = CameraControl.x;
            CameraControl.py = CameraControl.y;
            CameraControl.pz = CameraControl.z;
            double s = speed.value;
            CameraControl.x += (fwd * fx + side * rx) * s;
            CameraControl.y += (fwd * fy + up) * s;
            CameraControl.z += (fwd * fz + side * rz) * s;
        }
        // keep the real player still while the camera flies
        mc.options.keyUp.setDown(false);
        mc.options.keyDown.setDown(false);
        mc.options.keyLeft.setDown(false);
        mc.options.keyRight.setDown(false);
        mc.options.keyJump.setDown(false);
        mc.options.keyShift.setDown(false);
        mc.options.keySprint.setDown(false);
    }
}
