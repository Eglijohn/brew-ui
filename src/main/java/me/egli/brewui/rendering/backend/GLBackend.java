package me.egli.brewui.rendering.backend;

import io.github.humbleui.skija.*;

public class GLBackend implements Backend {
    private static final int GL_RGBA8 = 0x8058;

    private final DirectContext context;

    private BackendRenderTarget target;
    private Surface surface;
    private Canvas canvas;

    private int curW = 0, curH = 0;

    public GLBackend() {
        context = DirectContext.makeGL();
    }

    @Override
    public void beginFrame(int widthPx, int heightPx, float scale) {
        if (surface == null || widthPx != curW || heightPx != curH) {
            if (surface != null) surface.close();
            if (target != null) target.close();
            curW = widthPx;
            curH = heightPx;
            target = BackendRenderTarget.makeGL(curW, curH, 0, 8, 0, GL_RGBA8);
            surface = Surface.wrapBackendRenderTarget(context, target, SurfaceOrigin.BOTTOM_LEFT, ColorType.RGBA_8888, ColorSpace.getSRGB());
        }

        context.resetAll();
        canvas = surface.getCanvas();
        canvas.save();
        canvas.scale(scale, scale);
    }

    @Override
    public Canvas getCanvas() {
        if (canvas == null) throw new IllegalStateException("getCanvas() called outside a frame");
        return canvas;
    }

    @Override
    public void endFrame() {
        canvas.restore();
        canvas = null;
        context.flushAndSubmit(surface);
    }

    @Override
    public void close() {
        if (surface != null) surface.close();
        if (target != null) target.close();
        context.close();
    }
}