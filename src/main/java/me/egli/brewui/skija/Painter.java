package me.egli.brewui.skija;

import io.github.humbleui.skija.*;
import io.github.humbleui.types.RRect;
import io.github.humbleui.types.Rect;
import me.egli.brewui.font.Fonts;
import me.egli.brewui.skija.material.Material;
import me.egli.brewui.skija.material.materials.SolidMaterial;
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

    public void fill(int x1, int y1, int x2, int y2, Material m) {
        if (x2 <= x1 || y2 <= y1) return;
        m.draw(canvas, RRect.makeXYWH(x1, y1, x2 - x1, y2 - y1, 0));
    }

    public void fill(int x1, int y1, int x2, int y2, Color color) {
        fill(x1, y1, x2, y2, new SolidMaterial(color));
    }

    public void fill(int x1, int y1, int x2, int y2, float outlineWidth, Color outlineColor, Material m) {
        fill(x1, y1, x2, y2, m);
        outline(x1, y1, x2, y2, outlineWidth, outlineColor);
    }

    public void fill(int x1, int y1, int x2, int y2, float outlineWidth, Color outlineColor, Color color) {
        fill(x1, y1, x2, y2, outlineWidth, outlineColor, new SolidMaterial(color));
    }

    public void fillRounded(int x1, int y1, int x2, int y2, float rad, Material m) {
        if (x2 <= x1 || y2 <= y1) return;
        float r = Math.clamp(rad, 0f, Math.min((x2 - x1) * 0.5f, (y2 - y1) * 0.5f));
        m.draw(canvas, RRect.makeXYWH(x1, y1, x2 - x1, y2 - y1, r));
    }

    public void fillRounded(int x1, int y1, int x2, int y2, float rad, Color color) {
        fillRounded(x1, y1, x2, y2, rad, new SolidMaterial(color));
    }

    public void fillRounded(int x1, int y1, int x2, int y2, float rad, float outlineWidth, Color outlineColor, Material m) {
        fillRounded(x1, y1, x2, y2, rad, m);
        outlineRounded(x1, y1, x2, y2, outlineWidth, rad, outlineColor);
    }

    public void fillRounded(int x1, int y1, int x2, int y2, float rad, float outlineWidth, Color outlineColor, Color color) {
        fillRounded(x1, y1, x2, y2, rad, outlineWidth, outlineColor, new SolidMaterial(color));
    }

    public void fillRoundedCorners(int x1, int y1, int x2, int y2, float[] radii, Material m) {
        if (x2 <= x1 || y2 <= y1) return;
        m.draw(canvas, RRect.makeComplexXYWH(x1, y1, x2 - x1, y2 - y1, radii));
    }

    public void fillRoundedCorners(int x1, int y1, int x2, int y2, float[] radii, Color color) {
        fillRoundedCorners(x1, y1, x2, y2, radii, new SolidMaterial(color));
    }

    public void fillRoundedCorners(int x1, int y1, int x2, int y2, float[] radii, float outlineWidth, Color outlineColor, Material m) {
        fillRoundedCorners(x1, y1, x2, y2, radii, m);
        outlineRoundedCorners(x1, y1, x2, y2, outlineWidth, radii, outlineColor);
    }

    public void fillRoundedCorners(int x1, int y1, int x2, int y2, float[] radii, float outlineWidth, Color outlineColor, Color color) {
        fillRoundedCorners(x1, y1, x2, y2, radii, outlineWidth, outlineColor, new SolidMaterial(color));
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
        drawString(Fonts.DEFAULT, text, x, y, size, color);
    }

    public void drawString(String font, String text, float x, float y, float size, Color color) {
        Font f = Fonts.get(font, size);
        try (Paint p = new Paint()) {
            p.setColor(color.getPacked());
            p.setAntiAlias(true);
            canvas.drawString(text, x, y - f.getMetrics().getAscent(), f, p);
        }
    }

    public void drawCenteredString(String font, String text, float x, float y, float size, Color color) {
        Font f = Fonts.get(font, size);
        FontMetrics m = f.getMetrics();
        try (Paint p = new Paint()) {
            p.setColor(color.getPacked());
            p.setAntiAlias(true);
            float h = m.getDescent() - m.getAscent();
            canvas.drawString(text, x - f.measureTextWidth(text) / 2f, y - h / 2f - m.getAscent(), f, p);
        }
    }

    public float textWidth(String text, float size) {
        return textWidth(Fonts.DEFAULT, text, size);
    }

    public float textWidth(String font, String text, float size) {
        return Fonts.get(font, size).measureTextWidth(text);
    }

    public float textHeight(float size) {
        return textHeight(Fonts.DEFAULT, size);
    }

    public float textHeight(String font, float size) {
        FontMetrics m = Fonts.get(font, size).getMetrics();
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