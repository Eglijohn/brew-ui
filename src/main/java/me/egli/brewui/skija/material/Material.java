package me.egli.brewui.skija.material;

import io.github.humbleui.skija.Canvas;
import io.github.humbleui.types.RRect;
import me.egli.brewui.util.color.Color;

public interface Material {
    void draw(Canvas canvas, RRect shape);
    Color getColor();
}