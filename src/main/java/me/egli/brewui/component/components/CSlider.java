package me.egli.brewui.component.components;

import me.egli.brewui.component.Component;
import me.egli.brewui.rendering.Painter;
import me.egli.brewui.theme.Theme;
import me.egli.brewui.theme.Themes;

import java.util.function.Consumer;

public class CSlider extends Component {
    private final float min, max;
    private float value;
    private final Consumer<Float> onChange;
    private float hoverAnim;

    public CSlider(int x, int y, int w, int h, float min, float max, float value, Consumer<Float> onChange) {
        super(x, y, w, h);
        this.min = min;
        this.max = max;
        this.value = Math.clamp(value, min, max);
        this.onChange = onChange;
    }

    public float getValue() { return value; }

    public void setValue(float value) {
        this.value = Math.clamp(value, min, max);
    }

    private void setFromX(int mx) {
        float f = Math.clamp((mx) / (float) (getWidth()), 0f, 1f);
        float v = min + f * (max - min);
        if (v == value) return;
        value = v;
        onChange.accept(value);
    }

    @Override
    public void update(float dt) {
        super.update(dt);
        float target = isHovered() || isCaptured() ? 1f : 0f;
        hoverAnim += (target - hoverAnim) * (1f - (float) Math.exp(-Themes.get().hoverSpeed() * dt));
    }

    @Override
    protected void draw(Painter p) {
        Theme t = Themes.get();
        int cy = getHeight() / 2;
        int trackH = 4;
        int right = getWidth();
        float f = (value - min) / (max - min);
        int kx = (int) (f * right);
        p.fillRounded(0, cy - trackH / 2, right, cy + trackH / 2, trackH / 2f, t.outline());
        p.fillRounded(0, cy - trackH / 2, kx, cy + trackH / 2, trackH / 2f, t.accent());
        int kr = 6 + (int) (2 * hoverAnim);
        p.fillRounded(kx - kr, cy - kr, kx + kr, cy + kr, kr, t.text());
    }

    @Override
    protected boolean onClick(int mx, int my, int button) {
        if (button != 0) return false;
        setFromX(mx);
        return true;
    }

    @Override
    protected void onDrag(int mx, int my, int button) {
        setFromX(mx);
    }
}