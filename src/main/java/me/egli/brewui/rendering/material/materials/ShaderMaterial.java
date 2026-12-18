package me.egli.brewui.rendering.material.materials;

import io.github.humbleui.skija.*;
import io.github.humbleui.types.RRect;
import me.egli.brewui.rendering.material.Material;
import me.egli.brewui.util.color.Color;

import java.util.function.Consumer;

public record ShaderMaterial(RuntimeEffect effect, Color color, Consumer<RuntimeEffectBuilder> uniforms) implements Material {
    public ShaderMaterial(String sksl, Color color, Consumer<RuntimeEffectBuilder> uniforms) {
        this(RuntimeEffect.makeForShader(sksl), color, uniforms);
    }

    public ShaderMaterial(String sksl, Color color) {
        this(sksl, color, _ -> {});
    }

    @Override
    public void draw(Canvas canvas, RRect shape) {
        try (RuntimeEffectBuilder builder = new RuntimeEffectBuilder(effect)) {
            if (effect.getUniform("rect") != null) {
                builder.setUniform("rect", shape.getLeft(), shape.getTop(), shape.getWidth(), shape.getHeight());
            }
            if (effect.getUniform("origin") != null) {
                float[] m = canvas.getLocalToDeviceAsMatrix33().getMat();
                float scaleX = (float) Math.hypot(m[0], m[3]);
                float scaleY = (float) Math.hypot(m[1], m[4]);
                builder.setUniform("origin", m[2] / scaleX, m[5] / scaleY);
            }
            uniforms.accept(builder);

            try (Shader shader = builder.makeShader(); Paint p = new Paint()) {
                p.setShader(shader);
                p.setAntiAlias(true);
                canvas.drawRRect(shape, p);
            }
        }
    }

    @Override
    public Color getColor() {
        return color;
    }
}
