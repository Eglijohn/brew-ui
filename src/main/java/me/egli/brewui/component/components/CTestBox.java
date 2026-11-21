package me.egli.brewui.component.components;

import me.egli.brewui.component.Component;
import me.egli.brewui.skija.Painter;
import me.egli.brewui.util.color.Color;

public class CTestBox extends Component {
    private Color color;
    private float hoverAnim;

    public CTestBox(Color color) {
        this.color = color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    @Override
    public void update(float dt) {
        super.update(dt);
        float target = isHovered() ? 1f : 0f;
        hoverAnim += (target - hoverAnim) * (1f - (float) Math.exp(-12f * dt));
    }

    @Override
    protected void draw(Painter p) {
        p.fill(0, 0, getWidth(), getHeight(), Color.lerp(color, Color.LIGHT_GRAY, hoverAnim));
        String text = "Box";
        float size = 16f;
        float tx = (getWidth() - p.textWidth(text, size)) / 2f;
        float ty = (getHeight() - p.textHeight(size)) / 2f;
        p.drawString(text, tx, ty, size, Color.BLACK);
    }

    @Override
    protected boolean onClick(int mx, int my, int button) {
        color = Color.BLUE;
        return true;
    }
}