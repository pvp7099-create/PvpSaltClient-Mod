package com.pvpsalt.client.util;

import java.util.ArrayDeque;

public final class CpsTracker {
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();
    private static boolean prevL, prevR;

    private CpsTracker() {}

    /** Call once per rendered frame. */
    public static void update() {
        long now = System.currentTimeMillis();
        boolean l = Inputs.mouse(0), r = Inputs.mouse(1);
        if (l && !prevL) LEFT.add(now);
        if (r && !prevR) RIGHT.add(now);
        prevL = l; prevR = r;
        prune(LEFT, now); prune(RIGHT, now);
    }

    private static void prune(ArrayDeque<Long> q, long now) {
        while (!q.isEmpty() && now - q.peekFirst() > 1000) q.pollFirst();
    }

    public static int left() { return LEFT.size(); }
    public static int right() { return RIGHT.size(); }
}
