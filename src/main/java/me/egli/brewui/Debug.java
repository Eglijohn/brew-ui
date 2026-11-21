package me.egli.brewui;

import me.egli.brewui.skija.Painter;
import me.egli.brewui.util.color.Color;

public class Debug {
    public static boolean bounds;
    public static final Color BOUNDS_COLOR = new Color(255, 0, 255, 160);

    public static boolean pointer;
    public static final Color POINTER_COLOR = new Color(0, 200, 255);

    public static void drawPointer(Painter p, int mx, int my) {
        p.fill(mx - 6, my, mx + 7, my + 1, POINTER_COLOR);
        p.fill(mx, my - 6, mx + 1, my + 7, POINTER_COLOR);
        p.drawString(mx + ", " + my, mx + 10, my + 10, 12f, POINTER_COLOR);
    }

    public static boolean stats;
    private static float fps, frameMs, renderMs;

    public static void record(float dt, float workSeconds) {
        float k = 0.05f;
        frameMs += (dt * 1000f - frameMs) * k;
        renderMs += (workSeconds * 1000f - renderMs) * k;
        fps = frameMs > 0 ? 1000f / frameMs : 0;
    }

    public static void drawStats(Painter p, int w, int h, float scale) {
        String[] lines = {
                "FPS: " + Math.round(fps),
                String.format("Frame: %.2f ms", frameMs),
                String.format("CPU: %.2f ms", renderMs),
                "Size: " + w + "x" + h + " @" + scale + "x"
        };
        float size = 12f;
        int lh = (int) p.textHeight(size) + 2;
        float maxW = 0;
        for (String line : lines) maxW = Math.max(maxW, p.textWidth(line, size));
        p.fillRounded(4, 4, 4 + (int) maxW + 12, 4 + lines.length * lh + 8, 4f, new Color(0, 0, 0, 160));
        for (int i = 0; i < lines.length; i++) p.drawString(lines[i], 10, 8 + i * lh, size, Color.WHITE);
    }
}