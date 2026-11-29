package com.pvpsalt.client.util;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/** All raw input polling goes through here, so a window-API change is a one-line fix. */
public final class Inputs {
    private Inputs() {}

    private static long window() { return Minecraft.getInstance().getWindow().handle(); }

    public static boolean key(int key) {
        return key >= 0 && GLFW.glfwGetKey(window(), key) == GLFW.GLFW_PRESS;
    }

    public static boolean mouse(int button) {
        return GLFW.glfwGetMouseButton(window(), button) == GLFW.GLFW_PRESS;
    }
}
