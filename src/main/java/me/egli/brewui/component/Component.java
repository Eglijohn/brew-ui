package me.egli.brewui.component;

import me.egli.brewui.Debug;
import me.egli.brewui.skija.Painter;

import java.util.ArrayList;
import java.util.List;

public abstract class Component {
    private int x, y, width, height;
    private boolean visible = true;

    private Component parent;
    private final List<Component> children = new ArrayList<>();

    private boolean hovered;

    protected abstract void draw(Painter p);

    public void add(Component component) {
        component.setParent(this);
        children.add(component);
    }

    public void remove(Component child) {
        child.parent = null;
        children.remove(child);
    }

    public void render(Painter p) {
        if (!visible) return;
        p.save();
        p.translate(x, y);
        draw(p);
        for (Component child : children) child.render(p);
        if (Debug.bounds) p.outline(0, 0, width, height, 2f, Debug.BOUNDS_COLOR);
        p.restore();
    }

    public void update(float dt) {
        for (Component child : children) child.update(dt);
    }

    public boolean handleClick(int mx, int my, int button) {
        if (!visible || !contains(mx, my)) return false;
        int lx = mx - x;
        int ly = my - y;
        for (int i = children.size() - 1; i >= 0; i--) {
            Component child = children.get(i);
            if (child.contains(lx, ly) && child.handleClick(lx, ly, button)) return true;
        }
        return onClick(lx, ly, button);
    }

    public boolean handleMove(int mx, int my) {
        boolean inside = visible && contains(mx, my);
        boolean childHit = false;
        int lx = mx - x;
        int ly = my - y;
        for (int i = children.size() - 1; i >= 0; i--) {
            Component child = children.get(i);
            if (inside && !childHit) childHit = child.handleMove(lx, ly);
            else child.clearHover();
        }
        hovered = inside && !childHit;
        return inside;
    }

    private void clearHover() {
        hovered = false;
        for (Component child : children) child.clearHover();
    }

    public void setBounds(int x, int y, int w, int h) { this.x = x; this.y = y; this.width = w; this.height = h; }
    public void setVisible(boolean visible) { this.visible = visible; }
    public void setParent(Component parent) { this.parent = parent; }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public boolean isHovered() { return hovered; }

    public boolean contains(int mx, int my) { return mx >= x && mx < x + width && my >= y && my < y + height; }
    protected boolean onClick(int mx, int my, int button) { return false; }
}