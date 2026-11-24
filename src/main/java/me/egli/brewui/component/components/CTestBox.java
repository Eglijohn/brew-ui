package me.egli.brewui.component.components;

import me.egli.brewui.component.Component;
import me.egli.brewui.skija.Painter;
import me.egli.brewui.theme.Theme;
import me.egli.brewui.theme.Themes;
import me.egli.brewui.util.color.Color;
import org.lwjgl.glfw.GLFW;

public class CTestBox extends Component {
    private float hoverAnim;
    private int grabX, grabY;
    private float scroll;
    private String text = "";

    public CTestBox() {
        super(0, 0, 0, 0);
    }

    @Override
    public void update(float dt) {
        super.update(dt);
        float target = isHovered() ? 1f : 0f;
        hoverAnim += (target - hoverAnim) * (1f - (float) Math.exp(-Themes.get().hoverSpeed() * dt));
    }

    @Override
    protected void draw(Painter p) {
        Theme t = Themes.get();
        Color o = t.hoverOverlay();
        p.fillRounded(0, 0, getWidth(), getHeight(), t.radius(), t.surface());
        p.fillRounded(0, 0, getWidth(), getHeight(), t.radius(), new Color(o.r, o.g, o.b, (int) (o.a * hoverAnim)));
        p.outlineRounded(0, 0, getWidth(), getHeight(), t.outlineWidth(), t.radius(), isFocused() ? new Color(110, 90, 255) : t.outline());
        p.drawCenteredString(t.font(), "Box " + (int) scroll, (float) getWidth() / 2, (float) getHeight() / 2, t.textSize(), t.text());
        p.drawCenteredString(t.font(), "Input: " + text, (float) getWidth() / 2, (float) getHeight() / 2 + p.textHeight(t.font(), t.textSize()) + 5, t.textSize(), t.text());
    }

    @Override
    protected boolean onClick(int mx, int my, int button) {
        focus();
        grabX = mx;
        grabY = my;
        return true;
    }

    @Override
    protected void onDrag(int mx, int my, int button) {
        setX(getX() + mx - grabX);
        setY(getY() + my - grabY);
    }

    @Override
    protected boolean onScroll(int mx, int my, double dx, double dy) {
        scroll += (float) dy;
        return true;
    }

    @Override
    protected boolean onChar(int codepoint) {
        text += Character.toString(codepoint);
        return true;
    }

    @Override
    protected boolean onKey(int key, int action, int mods) {
        if (key == GLFW.GLFW_KEY_BACKSPACE && (action == 1 || action == 2) && !text.isEmpty()) text = text.substring(0, text.length() - 1);
        return true;
    }

    @Override
    public boolean capturesText() {
        return true;
    }
}