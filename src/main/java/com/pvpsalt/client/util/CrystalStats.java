package com.pvpsalt.client.util;

import java.util.ArrayDeque;

/** Crystal placement / break speed (fed by Fabric callbacks for your own right/left clicks). */
public final class CrystalStats {
    private static final ArrayDeque<Long> PLACED = new ArrayDeque<>(), BROKEN = new ArrayDeque<>();
    private static int totalPlaced, totalBroken, bestPlaced, bestBroken;

    private CrystalStats() {}

    private static void prune(ArrayDeque<Long> q) {
        long now = System.currentTimeMillis();
        while (!q.isEmpty() && now - q.peekFirst() > 1000) q.pollFirst();
    }

    public static synchronized void placed() {
        PLACED.add(System.currentTimeMillis());
        totalPlaced++;
        prune(PLACED);
        bestPlaced = Math.max(bestPlaced, PLACED.size());
    }

    public static synchronized void broken() {
        BROKEN.add(System.currentTimeMillis());
        totalBroken++;
        prune(BROKEN);
        bestBroken = Math.max(bestBroken, BROKEN.size());
    }

    public static synchronized int placedPerSec() { prune(PLACED); return PLACED.size(); }
    public static synchronized int brokenPerSec() { prune(BROKEN); return BROKEN.size(); }
    public static int bestPlaced() { return bestPlaced; }
    public static int bestBroken() { return bestBroken; }
    public static int totalPlaced() { return totalPlaced; }
    public static int totalBroken() { return totalBroken; }
}
