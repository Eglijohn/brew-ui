package me.egli.brewui.component.components;

import me.egli.brewui.component.Component;
import me.egli.brewui.rendering.Painter;
import me.egli.brewui.theme.Theme;
import me.egli.brewui.theme.Themes;

public class CWindow extends Component {
    private static final int TITLE_H = 28;
    private static final int PAD = 8;

    private static class Content extends Component {
        Content() {
            super(0, 0, 0, 0);
        }

        @Override
        protected void draw(Painter p) {
        }
    }

    private final Content content = new Content();
    private String title;
    private int grabX, grabY;
    private boolean dragging;

    public CWindow(int x, int y, int w, String title) {
        super(x, y, w, TITLE_H + PAD * 2);
        this.title = title;
        super.add(content);
    }

    public String getTitle() { return title; }

    public void setTitle(String title) { this.title = title; }

    @Override
    public void add(Component component) {
        content.add(component);
    }

    @Override
    public void remove(Component child) {
        content.remove(child);
    }

    @Override
    public void update(float dt) {
        super.update(dt);
        int bottom = 0;
        for (Component child : content.getChildren()) {
            if (child.isVisible()) bottom = Math.max(bottom, child.getY() + child.getHeight());
        }
        content.setBounds(PAD, TITLE_H + PAD, getWidth() - PAD * 2, bottom);
        setHeight(TITLE_H + PAD * 2 + bottom);
    }

    @Override
    protected void draw(Painter p) {
        Theme t = Themes.get();
        int w = getWidth();
        int h = getHeight();
        p.fillRounded(0, 0, w, h, t.radius(), t.surface());
        p.fill(0, TITLE_H, w, TITLE_H + 1, t.outline());
        p.outlineRounded(0, 0, w, h, t.outlineWidth(), t.radius(), t.outline());
        float ts = t.titleTextSize();
        p.drawString(t.font(), title, PAD, (TITLE_H - p.textHeight(t.font(), ts)) / 2f, ts, t.text());
    }

    @Override
    protected boolean onClick(int mx, int my, int button) {
        focus();
        dragging = button == 0 && my < TITLE_H;
        grabX = mx;
        grabY = my;
        return true;
    }

    @Override
    protected void onDrag(int mx, int my, int button) {
        if (!dragging) return;
        setX(getX() + mx - grabX);
        setY(getY() + my - grabY);
    }

    @Override
    protected void onRelease(int mx, int my, int button) {
        dragging = false;
    }
}