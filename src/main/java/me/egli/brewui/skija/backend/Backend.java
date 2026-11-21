package me.egli.brewui.skija.backend;

import io.github.humbleui.skija.Canvas;

public interface Backend extends AutoCloseable {
    void beginFrame(int widthPx, int heightPx, float scale);
    Canvas getCanvas();
    void endFrame();

    @Override
    void close();
}