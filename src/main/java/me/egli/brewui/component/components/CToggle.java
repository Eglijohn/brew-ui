package me.egli.brewui.component.components;

import me.egli.brewui.component.Component;
import me.egli.brewui.rendering.Painter;
import me.egli.brewui.theme.Theme;
import me.egli.brewui.theme.Themes;
import me.egli.brewui.util.Color;

import java.util.function.Consumer;

public class CToggle extends Component {
    private boolean value;
    private final Consumer<Boolean> onChange;
    private float hoverAnim;

    public CToggle(int x, int y, int size, boolean value, Consumer<Boolean> onChange) {
        super(x, y, size, size);
        this.value = value;
        this.onChange = onChange;
    }

    public boolean getValue() { return value; }

    public void setValue(boolean value) { this.value = value; }

    @Override
    public void setWidth(int width) {
    }

    @Override
    public void setHeight(int height) {
    }

    @Override
    public void update(float dt) {
        super.update(dt);
        hoverAnim += ((isHovered() ? 1f : 0f) - hoverAnim) * (1f - (float) Math.exp(-Themes.get().hoverSpeed() * dt));
    }

    @Override
    protected void draw(Painter p) {
        Theme t = Themes.get();
        Color o = t.hoverOverlay();
        int s = getWidth();
        p.fillRounded(0, 0, s, s, 2f, t.surface().getColor());
        p.fillRounded(0, 0, s, s, 2f, new Color(o.r(), o.g(), o.b(), (int) (o.a() * hoverAnim)));
        if (value) p.fillRounded(3, 3, s - 3, s - 3, 1.5f, t.accent());
        p.outlineRounded(0, 0, s, s, t.outlineWidth(), 2f, t.outline());
    }

    @Override
    protected boolean onClick(int mx, int my, int button) {
        return button == 0;
    }

    @Override
    protected void onRelease(int mx, int my, int button) {
        if (mx < 0 || mx >= getWidth() || my < 0 || my >= getHeight()) return;
        value = !value;
        onChange.accept(value);
    }
}