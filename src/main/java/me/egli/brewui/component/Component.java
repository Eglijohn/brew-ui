package me.egli.brewui.component;

import me.egli.brewui.rendering.Painter;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public abstract class Component {
    private int x, y, width, height;
    private boolean visible = true;

    private Component parent;
    private final List<Component> children = new ArrayList<>();

    private boolean hovered;

    private static Component captured;
    private static int capturedButton;
    private static Component focused;
    private static Consumer<Component> focusListener;

    private static Component popup;
    private static Runnable popupClose;
    private static Component popupAnchor;

    public Component(int x, int y, int w, int h) {
        this.setBounds(x, y, w, h);
    }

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
        p.restore();
    }

    public void update(float dt) {
        for (Component child : children) child.update(dt);
    }

    public boolean handleClick(int mx, int my, int button) {
        if (!visible) return false;
        int lx = mx - x;
        int ly = my - y;
        for (int i = children.size() - 1; i >= 0; i--) {
            if (children.get(i).handleClick(lx, ly, button)) return true;
        }
        if (!contains(mx, my)) return false;
        boolean handled = onClick(lx, ly, button);
        if (handled) {
            captured = this;
            capturedButton = button;
        }
        return handled;
    }

    public static void handleRelease(int mx, int my) {
        if (captured == null) return;
        Component c = captured;
        captured = null;
        c.onRelease(mx - c.getAbsX(), my - c.getAbsY(), capturedButton);
    }

    public static void handleDrag(int mx, int my) {
        if (captured == null) return;
        captured.onDrag(mx - captured.getAbsX(), my - captured.getAbsY(), capturedButton);
    }

    public boolean handleMove(int mx, int my) {
        boolean inside = visible && contains(mx, my);
        boolean childHit = false;
        int lx = mx - x;
        int ly = my - y;
        for (int i = children.size() - 1; i >= 0; i--) {
            Component child = children.get(i);
            if (visible && !childHit) childHit = child.handleMove(lx, ly);
            else child.clearHover();
        }
        hovered = inside && !childHit;
        return inside || childHit;
    }

    public boolean handleScroll(int mx, int my, double dx, double dy) {
        if (!visible) return false;
        int lx = mx - x;
        int ly = my - y;
        for (int i = children.size() - 1; i >= 0; i--) {
            if (children.get(i).handleScroll(lx, ly, dx, dy)) return true;
        }
        if (!contains(mx, my)) return false;
        return onScroll(lx, ly, dx, dy);
    }

    public static boolean handleKey(int key, int action, int mods) {
        return focused != null && focused.onKey(key, action, mods);
    }

    public static boolean handleChar(int codepoint) {
        return focused != null && focused.onChar(codepoint);
    }

    public static void openPopup(Component c, Runnable onClose) {
        openPopup(c, onClose, null);
    }

    public static void openPopup(Component c, Runnable onClose, Component anchor) {
        closePopup();
        c.parent = null;
        popup = c;
        popupClose = onClose;
        popupAnchor = anchor;
    }

    public static void closePopup() {
        if (popup == null) return;
        Component old = popup;
        Runnable close = popupClose;
        popup = null;
        popupClose = null;
        popupAnchor = null;
        if (focused != null && focused.isInside(old)) clearFocus();
        if (captured != null && captured.isInside(old)) captured = null;
        if (close != null) close.run();
    }

    public static boolean hasPopup() { return popup != null; }
    public static Component getPopup() { return popup; }

    public static void updateAll(Component root, float dt) {
        root.update(dt);
        if (popup == null) return;
        popup.update(dt);
        if (root.width > 0) popup.x = Math.clamp(popup.x, 0, Math.max(0, root.width - popup.width));
        if (root.height > 0) popup.y = Math.clamp(popup.y, 0, Math.max(0, root.height - popup.height));
    }

    public static void renderAll(Component root, Painter p) {
        root.render(p);
        if (popup != null) popup.render(p);
    }

    public static void dispatchMove(Component root, int mx, int my) {
        if (popup != null && popup.handleMove(mx, my)) root.clearHover();
        else root.handleMove(mx, my);
    }

    public static boolean dispatchClick(Component root, int mx, int my, int button) {
        if (popup == null) return root.handleClick(mx, my, button);
        if (popup.handleClick(mx, my, button) || popup.contains(mx, my)) return true;
        Component anchor = popupAnchor;
        closePopup();
        boolean handled = root.handleClick(mx, my, button);
        if (anchor != null && popup != null && popupAnchor == anchor) closePopup();
        return handled;
    }

    public static boolean dispatchScroll(Component root, int mx, int my, double dx, double dy) {
        if (popup == null) return root.handleScroll(mx, my, dx, dy);
        if (popup.contains(mx, my)) popup.handleScroll(mx, my, dx, dy);
        return true;
    }

    private boolean isInside(Component ancestor) {
        for (Component c = this; c != null; c = c.parent) if (c == ancestor) return true;
        return false;
    }

    private void clearHover() {
        hovered = false;
        for (Component child : children) child.clearHover();
    }

    public void setBounds(int x, int y, int w, int h) { this.x = x; this.y = y; this.width = w; this.height = h; }
    public void setVisible(boolean visible) { this.visible = visible; }
    public void setParent(Component parent) { this.parent = parent; }
    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }
    public void setWidth(int width) { this.width = width; }
    public void setHeight(int height) { this.height = height; }
    public static void setFocusListener(Consumer<Component> listener) { focusListener = listener; }
    public static void clearFocus() { setFocused(null); }
    private static void setFocused(Component c) {
        focused = c;
        if (focusListener != null) focusListener.accept(c);
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getAbsX() { return x + (parent != null ? parent.getAbsX() : 0); }
    public int getAbsY() { return y + (parent != null ? parent.getAbsY() : 0); }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public List<Component> getChildren() { return children; }
    public Component getParent() { return parent; }
    public boolean isVisible() { return visible; }
    public boolean isHovered() { return hovered; }
    public boolean isFocused() { return focused == this; }
    public boolean isCaptured() { return captured == this; }
    public boolean capturesText() { return false; }
    public void focus() { setFocused(this); }

    public boolean contains(int mx, int my) { return mx >= x && mx < x + width && my >= y && my < y + height; }
    protected boolean onClick(int mx, int my, int button) { return false; }
    protected void onRelease(int mx, int my, int button) {}
    protected void onDrag(int mx, int my, int button) {}
    protected boolean onScroll(int mx, int my, double dx, double dy) { return false; }
    protected boolean onKey(int key, int action, int mods) { return false; }
    protected boolean onChar(int codepoint) { return false; }
}