package com.pvpsalt.client.module;

public enum Category {
    COMBAT("Combat", "Legit PvP tools"),
    HUD("HUD", "On-screen info"),
    VISUALS("Visuals", "Camera & rendering"),
    UTILITY("Misc", "Chat & helpers");

    public final String label, sub;
    Category(String label, String sub) { this.label = label; this.sub = sub; }
}
