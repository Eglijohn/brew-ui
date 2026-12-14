package me.egli.brewui.rendering.material.materials;

import io.github.humbleui.skija.*;
import io.github.humbleui.types.RRect;
import me.egli.brewui.rendering.material.Material;
import me.egli.brewui.util.color.Color;

public record ShadowMaterial(Color color, float blur, float offsetX, float offsetY) implements Material {
    @Override
    public void draw(Canvas canvas, RRect shape) {
        try (Paint p = new Paint(); MaskFilter mf = MaskFilter.makeBlur(FilterBlurMode.NORMAL, blur / 2f)) {
            canvas.save();
            canvas.clipRRect(shape, ClipMode.DIFFERENCE, true);
            p.setColor(color.getPacked());
            p.setAntiAlias(true);
            p.setMaskFilter(mf);
            canvas.drawRRect(shape.offset(offsetX, offsetY), p);
            canvas.restore();
        }
    }

    @Override
    public Color getColor() {
        return color;
    }
}