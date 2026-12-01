package com.pvpsalt.client.util;

/** Shared state for Freelook / Freecam (read by the optional camera mixins). */
public final class CameraControl {
    public static volatile boolean freelook, freecam;
    public static float yaw, pitch;
    public static double x, y, z, px, py, pz;

    private CameraControl() {}

    /** Mouse movement while Freelook/Freecam is active: rotates the camera instead of the player. */
    public static void turn(double dYaw, double dPitch) {
        yaw += (float) (dYaw * 0.15);
        pitch = Math.max(-90f, Math.min(90f, pitch + (float) (dPitch * 0.15)));
    }
}
