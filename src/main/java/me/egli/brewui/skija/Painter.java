package me.egli.brewui.skija;

import io.github.humbleui.skija.*;
import io.github.humbleui.types.RRect;
import io.github.humbleui.types.Rect;
import me.egli.brewui.font.Fonts;
import me.egli.brewui.util.color.Color;

import java.util.ArrayList;
import java.util.List;

public class Painter {
    private final List<Runnable> deferred = new ArrayList<>();
    private final Canvas canvas;

    public Painter(Canvas canvas) {
        this.canvas = canvas;
    }

    public Canvas canvas() {
        return canvas;
    }

    public void fill(int x1, int y1, int x2, int y2, Color color) {
        if (x2 <= x1 || y2 <= y1) return;
        try (Paint p = new Paint()) {
            p.setColor(color.getPacked());
            canvas.drawRect(Rect.makeXYWH(x1, y1, x2 - x1, y2 - y1), p);
        }
    }

    public void fill(int x1, int y1, int x2, int y2, float outlineWidth, Color outlineColor,  Color color) {
        if (x2 <= x1 || y2 <= y1) return;
        Rect rect = Rect.makeXYWH(x1, y1, x2 - x1, y2 - y1);

        try (Paint p = new Paint()) {
            p.setColor(color.getPacked());
            canvas.drawRect(rect, p);
        }

        try (Paint stroke = new Paint()) {
            stroke.setColor(outlineColor.getPacked());
            stroke.setMode(PaintMode.STROKE);
            stroke.setStrokeWidth(outlineWidth);
            stroke.setAntiAlias(true);
            canvas.drawRect(rect, stroke);
        }
    }

    public void fillRounded(int x1, int y1, int x2, int y2, float rad, Color color) {
        if (x2 <= x1 || y2 <= y1) return;
        float r = Math.clamp(rad, 0f, Math.min((x2 - x1) * 0.5f, (y2 - y1) * 0.5f));
        try (Paint p = new Paint()) {
            p.setColor(color.getPacked());
            p.setAntiAlias(true);
            canvas.drawRRect(RRect.makeXYWH(x1, y1, x2 - x1, y2 - y1, r), p);
        }
    }

    public void fillRounded(int x1, int y1, int x2, int y2, float rad, float outlineWidth, Color outlineColor, Color color) {
        if (x2 <= x1 || y2 <= y1) return;
        float r = Math.clamp(rad, 0f, Math.min((x2 - x1) * 0.5f, (y2 - y1) * 0.5f));
        RRect rect = RRect.makeXYWH(x1, y1, x2 - x1, y2 - y1, r);

        try (Paint p = new Paint()) {
            p.setColor(color.getPacked());
            p.setAntiAlias(true);
            canvas.drawRRect(rect, p);
        }

        try (Paint stroke = new Paint()) {
            stroke.setColor(outlineColor.getPacked());
            stroke.setMode(PaintMode.STROKE);
            stroke.setStrokeWidth(outlineWidth);
            stroke.setAntiAlias(true);
            canvas.drawRRect(rect, stroke);
        }
    }

    public void fillRoundedCorners(int x1, int y1, int x2, int y2, float[] radii, Color color) {
        if (x2 <= x1 || y2 <= y1) return;

        try (Paint p = new Paint()) {
            p.setColor(color.getPacked());
            p.setAntiAlias(true);
            canvas.drawRRect(RRect.makeComplexXYWH(x1, y1, x2 - x1, y2 - y1, radii), p);
        }
    }

    public void fillRoundedCorners(int x1, int y1, int x2, int y2, float[] radii, float outlineWidth, Color outlineColor, Color color) {
        if (x2 <= x1 || y2 <= y1) return;
        RRect rect = RRect.makeComplexXYWH(x1, y1, x2 - x1, y2 - y1, radii);

        try (Paint p = new Paint()) {
            p.setColor(color.getPacked());
            p.setAntiAlias(true);
            canvas.drawRRect(rect, p);
        }

        try (Paint stroke = new Paint()) {
            stroke.setColor(outlineColor.getPacked());
            stroke.setMode(PaintMode.STROKE);
            stroke.setStrokeWidth(outlineWidth);
            stroke.setAntiAlias(true);
            canvas.drawRRect(rect, stroke);
        }
    }

    public void outline(int x1, int y1, int x2, int y2, float width, Color color) {
        if (x2 <= x1 || y2 <= y1) return;
        try (Paint p = new Paint()) {
            p.setColor(color.getPacked());
            p.setMode(PaintMode.STROKE);
            p.setStrokeWidth(width);
            p.setAntiAlias(true);
            canvas.drawRect(Rect.makeXYWH(x1, y1, x2 - x1, y2 - y1), p);
        }
    }

    public void outlineRounded(int x1, int y1, int x2, int y2, float width, float rad, Color color) {
        if (x2 <= x1 || y2 <= y1) return;
        try (Paint p = new Paint()) {
            p.setColor(color.getPacked());
            p.setMode(PaintMode.STROKE);
            p.setStrokeWidth(width);
            p.setAntiAlias(true);
            canvas.drawRRect(RRect.makeXYWH(x1, y1, x2 - x1, y2 - y1, rad), p);
        }
    }

    public void outlineRoundedCorners(int x1, int y1, int x2, int y2, float width, float[] radii, Color color) {
        if (x2 <= x1 || y2 <= y1) return;
        try (Paint p = new Paint()) {
            p.setColor(color.getPacked());
            p.setMode(PaintMode.STROKE);
            p.setStrokeWidth(width);
            p.setAntiAlias(true);
            canvas.drawRRect(RRect.makeComplexXYWH(x1, y1, x2 - x1, y2 - y1, radii), p);
        }
    }

    public void drawString(String text, float x, float y, float size, Color color) {
        Font font = Fonts.get(size);
        try (Paint p = new Paint()) {
            p.setColor(color.getPacked());
            p.setAntiAlias(true);
            canvas.drawString(text, x, y - font.getMetrics().getAscent(), font, p);
        }
    }

    public float textWidth(String text, float size) {
        return Fonts.get(size).measureTextWidth(text);
    }

    public float textHeight(float size) {
        FontMetrics m = Fonts.get(size).getMetrics();
        return m.getDescent() - m.getAscent();
    }

    public void save() {
        canvas.save();
    }

    public void restore() {
        canvas.restore();
    }

    public void clipRect(int x, int y, int w, int h, float[] radii) {
        canvas.clipRRect(RRect.makeComplexXYWH(x, y, w, h, radii));
    }

    public void translate(float dx, float dy) {
        canvas.translate(dx, dy);
    }

    public void defer(Runnable task) {
        deferred.add(task);
    }

    public void flushDeferred() {
        for (int i = 0; i < deferred.size(); i++) deferred.get(i).run();
        deferred.clear();
    }
}