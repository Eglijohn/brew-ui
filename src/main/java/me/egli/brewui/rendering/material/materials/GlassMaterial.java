package me.egli.brewui.rendering.material.materials;

import io.github.humbleui.skija.*;
import io.github.humbleui.types.RRect;
import me.egli.brewui.rendering.material.Material;
import me.egli.brewui.util.color.Color;

public record GlassMaterial(Color color, float px) implements Material {
    @Override
    public void draw(Canvas canvas, RRect shape) {
        try (ImageFilter blur = ImageFilter.makeBlur(px, px, FilterTileMode.CLAMP);
             Paint tint = new Paint()) {
            canvas.save();
            canvas.clipRRect(shape, true);
            canvas.saveLayer(new SaveLayerRec(null, null, blur));
            canvas.restore();
            tint.setColor(color.getPacked());
            tint.setAntiAlias(true);
            canvas.drawRRect(shape, tint);
            canvas.restore();
        }
    }

    @Override
    public Color getColor() {
        return color;
    }
}