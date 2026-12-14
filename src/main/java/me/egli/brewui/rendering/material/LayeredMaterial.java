package me.egli.brewui.rendering.material;

import io.github.humbleui.skija.Canvas;
import io.github.humbleui.types.RRect;
import me.egli.brewui.util.color.Color;

public record LayeredMaterial(Material... layers) implements Material {
    @Override
    public void draw(Canvas canvas, RRect shape) {
        for (Material m : layers) m.draw(canvas, shape);
    }

    @Override
    public Color getColor() {
        return layers[layers.length - 1].getColor();
    }
}