package me.egli.brewui.skija.material.materials;

import io.github.humbleui.skija.Canvas;
import io.github.humbleui.skija.Paint;
import io.github.humbleui.types.RRect;
import me.egli.brewui.skija.material.Material;
import me.egli.brewui.util.color.Color;

public record SolidMaterial(Color color) implements Material {
    @Override
    public void draw(Canvas canvas, RRect shape) {
        try (Paint p = new Paint()) {
            p.setColor(color.getPacked());
            p.setAntiAlias(true);
            canvas.drawRRect(shape, p);
        }
    }

    @Override
    public Color getColor() {
        return color;
    }
}