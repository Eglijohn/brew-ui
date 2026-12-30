package me.egli.brewui.component.components;

import me.egli.brewui.component.Component;
import me.egli.brewui.rendering.Painter;
import me.egli.brewui.theme.Theme;
import me.egli.brewui.theme.Themes;

public class CScrollbar extends Component {
    private static final int WIDTH = 4;
    private static final int MARGIN = 2;
    private static final int HIT_WIDTH = WIDTH + MARGIN * 2;
    private static final float MIN_THUMB = 20f;
    private static final float WHEEL_SPEED = 25f;

    private float scroll, velocity;
    private float thumbY, thumbHeight, maxScroll, grab;

    public CScrollbar(Component parent) {
        super(0, 0, 0, 0);
        setParent(parent);
    }

    public float getScroll() {
        return scroll;
    }

    public void setScroll(float scroll) {
        this.scroll = scroll;
        velocity = 0;
    }

    public void wheel(double dy) {
        velocity = (float) dy * WHEEL_SPEED;
    }

    @Override
    public void update(float dt) {
        if (Math.abs(velocity) > 0.1f) {
            velocity *= (float) Math.pow(0.65, dt * 60);
            scroll -= velocity * dt * 60;
        } else {
            velocity = 0;
        }
    }

    public void layout(int right, int y, int view, int content) {
        setVisible(view > 0 && content > view);
        setBounds(right - HIT_WIDTH, y, HIT_WIDTH, view);
        maxScroll = Math.max(0, content - view);
        scroll = Math.clamp(scroll, 0f, maxScroll);
        if (scroll <= 0 || scroll >= maxScroll) velocity = 0;
        if (!isVisible()) return;
        thumbHeight = Math.clamp((float) view * view / content, Math.min(MIN_THUMB, view), view);
        thumbY = scroll / maxScroll * (view - thumbHeight);
    }

    public boolean isOver(int mx, int my) {
        return isVisible() && contains(mx, my);
    }

    @Override
    protected void draw(Painter p) {
        Theme t = Themes.get();
        p.fillRounded(MARGIN, (int) thumbY, MARGIN + WIDTH, (int) (thumbY + thumbHeight), t.radius(), isCaptured() ? t.accent().getColor() : t.outline());
    }

    @Override
    protected boolean onClick(int mx, int my, int button) {
        if (button != 0) return false;
        boolean onThumb = my >= (int) thumbY && my < thumbY + thumbHeight;
        grab = onThumb ? my - thumbY : thumbHeight / 2f;
        scrollTo(my);
        return true;
    }

    @Override
    protected void onDrag(int mx, int my, int button) {
        scrollTo(my);
    }

    private void scrollTo(int my) {
        float track = getHeight() - thumbHeight;
        if (track <= 0) return;
        setScroll(Math.clamp((my - grab) / track, 0f, 1f) * maxScroll);
    }
}
