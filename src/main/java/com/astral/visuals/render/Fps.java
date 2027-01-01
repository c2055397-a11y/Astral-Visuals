package com.astral.visuals.render;


public final class Fps {
    private static int frames, value;
    private static long since = System.currentTimeMillis();

    public static void frame() {
        frames++;
        long now = System.currentTimeMillis();
        if (now - since >= 1000) {
            value = (int) (frames * 1000L / (now - since));
            frames = 0;
            since = now;
        }
    }

    public static int get() {
        return value;
    }
}
