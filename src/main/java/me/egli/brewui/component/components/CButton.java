package me.egli.brewui.component.components;

import me.egli.brewui.component.Component;
import me.egli.brewui.rendering.Painter;
import me.egli.brewui.theme.Theme;
import me.egli.brewui.theme.Themes;
import me.egli.brewui.util.Color;

public class CButton extends Component {
    private String label;
    private final Runnable action;
    private float hoverAnim, pressAnim;

    public CButton(int x, int y, int w, int h, String label, Runnable action) {
        super(x, y, w, h);
        this.label = label;
        this.action = action;
    }

    public void setLabel(String label) { this.label = label; }

    @Override
    public void update(float dt) {
        super.update(dt);
        float speed = Themes.get().hoverSpeed();
        hoverAnim += ((isHovered() ? 1f : 0f) - hoverAnim) * (1f - (float) Math.exp(-speed * dt));
        pressAnim += ((isCaptured() ? 1f : 0f) - pressAnim) * (1f - (float) Math.exp(-speed * 1.5f * dt));
    }

    @Override
    protected void draw(Painter p) {
        Theme t = Themes.get();
        Color o = t.hoverOverlay();
        p.fillRounded(0, 0, getWidth(), getHeight(), t.smallRadius(), t.surface());
        p.fillRounded(0, 0, getWidth(), getHeight(), t.smallRadius(), new Color(o.r(), o.g(), o.b(), (int) (o.a() * hoverAnim)));
        p.fillRounded(0, 0, getWidth(), getHeight(), t.smallRadius(), new Color(0, 0, 0, (int) (60 * pressAnim)));
        p.outlineRounded(0, 0, getWidth(), getHeight(), t.outlineWidth(), t.smallRadius(), t.outline());
        p.drawCenteredString(t.font(), label, getWidth() / 2f, getHeight() / 2f, t.textSize(), t.text());
    }

    @Override
    protected boolean onClick(int mx, int my, int button) {
        return true;
    }

    @Override
    protected void onRelease(int mx, int my, int button) {
        if (mx >= 0 && mx < getWidth() && my >= 0 && my < getHeight()) action.run();
    }
}