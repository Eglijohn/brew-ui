package me.egli.brewui.component.components;

import me.egli.brewui.component.Component;
import me.egli.brewui.font.Fonts;
import me.egli.brewui.skija.Painter;
import me.egli.brewui.theme.Theme;
import me.egli.brewui.theme.Themes;
import me.egli.brewui.util.Clipboard;
import me.egli.brewui.util.color.Color;
import org.lwjgl.glfw.GLFW;

import java.util.function.Consumer;
import java.util.function.Predicate;

public class CTextInput extends Component {
    private static final int PAD = 6;

    private String text = "";
    private int cursor, anchor;
    private float scrollX;
    private float blink;
    private float hoverAnim;

    private final Consumer<KeyEvent> onKey;
    private final Predicate<Integer> isAllowed;

    public CTextInput(int x, int y, int w, int h, Consumer<KeyEvent> onKey, Predicate<Integer> isAllowed) {
        super(x, y, w, h);
        this.onKey = onKey;
        this.isAllowed = isAllowed;
    }

    public CTextInput(int x, int y, int w, int h) {
        this(x, y, w, h, _ -> {}, _ -> true);
    }

    public String getText() { return text; }

    public void setText(String text) {
        this.text = text;
        cursor = anchor = text.length();
    }

    private boolean hasSelection() { return cursor != anchor; }
    private int selStart() { return Math.min(cursor, anchor); }
    private int selEnd() { return Math.max(cursor, anchor); }

    private void deleteSelection() {
        if (!hasSelection()) return;
        int s = selStart();
        text = text.substring(0, s) + text.substring(selEnd());
        cursor = anchor = s;
    }

    private void insert(String s) {
        deleteSelection();
        text = text.substring(0, cursor) + s + text.substring(cursor);
        cursor = anchor = cursor + s.length();
    }

    private void moveCursor(int index, boolean select) {
        cursor = Math.clamp(index, 0, text.length());
        if (!select) anchor = cursor;
    }

    private int prevWord(int i) {
        while (i > 0 && text.charAt(i - 1) == ' ') i--;
        while (i > 0 && text.charAt(i - 1) != ' ') i--;
        return i;
    }

    private int nextWord(int i) {
        while (i < text.length() && text.charAt(i) == ' ') i++;
        while (i < text.length() && text.charAt(i) != ' ') i++;
        return i;
    }

    private int indexAt(int mx) {
        Theme t = Themes.get();
        var font = Fonts.get(t.font(), t.textSize());
        float target = mx - PAD + scrollX;
        int best = 0;
        float bestDist = Float.MAX_VALUE;
        for (int i = 0; i <= text.length(); i++) {
            float d = Math.abs(font.measureTextWidth(text.substring(0, i)) - target);
            if (d < bestDist) {
                bestDist = d;
                best = i;
            }
        }
        return best;
    }

    @Override
    public void update(float dt) {
        super.update(dt);
        blink += dt;
        hoverAnim += ((isHovered() ? 1f : 0f) - hoverAnim) * (1f - (float) Math.exp(-Themes.get().hoverSpeed() * dt));
    }

    @Override
    protected void draw(Painter p) {
        Theme t = Themes.get();
        Color o = t.hoverOverlay();
        int w = getWidth();
        int h = getHeight();
        p.fillRounded(0, 0, w, h, t.smallRadius(), t.surface());
        p.fillRounded(0, 0, w, h, t.smallRadius(), new Color(o.r, o.g, o.b, (int) (o.a * hoverAnim)));
        p.outlineRounded(0, 0, w, h, t.outlineWidth(), t.smallRadius(), isFocused() ? t.accent().getColor() : t.outline());

        float ts = t.textSize();
        float th = p.textHeight(t.font(), ts);
        float ty = (h - th) / 2f;
        int innerW = w - PAD * 2;
        float caretX = p.textWidth(t.font(), text.substring(0, cursor), ts);
        float textW = p.textWidth(t.font(), text, ts);

        if (caretX - scrollX > innerW) scrollX = caretX - innerW;
        if (caretX - scrollX < 0) scrollX = caretX;
        scrollX = Math.clamp(scrollX, 0f, Math.max(0f, textW - innerW + 1));

        if (isFocused() && (int) (blink * 2) % 2 == 0) {
            int cx = PAD + (int) (caretX - scrollX);
            p.fill(cx, (int) ty, cx + 1, (int) (ty + th), t.text());
        }

        p.save();
        p.clipRect(PAD, 0, innerW, h, new float[]{0, 0, 0, 0, 0, 0, 0, 0});

        if (hasSelection() && isFocused()) {
            Color a = t.accent().getColor();
            int sx = PAD + (int) (p.textWidth(t.font(), text.substring(0, selStart()), ts) - scrollX);
            int ex = PAD + (int) (p.textWidth(t.font(), text.substring(0, selEnd()), ts) - scrollX);
            p.fill(sx, (int) ty, ex, (int) (ty + th), new Color(a.r, a.g, a.b, 90));
        }

        p.drawString(t.font(), text, PAD - scrollX, ty, ts, t.text());
        p.restore();
    }

    @Override
    protected boolean onClick(int mx, int my, int button) {
        if (button != 0) return false;
        focus();
        moveCursor(indexAt(mx), false);
        blink = 0;
        return true;
    }

    @Override
    protected void onDrag(int mx, int my, int button) {
        moveCursor(indexAt(mx), true);
        blink = 0;
    }

    @Override
    protected boolean onChar(int codepoint) {
        if (codepoint < 32 || codepoint == 127) return true;
        if (!isAllowed.test(codepoint)) return true;
        insert(Character.toString(codepoint));
        blink = 0;
        return true;
    }

    @Override
    protected boolean onKey(int key, int action, int mods) {
        if (action != GLFW.GLFW_PRESS && action != GLFW.GLFW_REPEAT) return true;
        onKey.accept(new KeyEvent(key, action, mods, getText()));
        boolean ctrl = (mods & (GLFW.GLFW_MOD_CONTROL | GLFW.GLFW_MOD_SUPER)) != 0;
        boolean shift = (mods & GLFW.GLFW_MOD_SHIFT) != 0;

        switch (key) {
            case GLFW.GLFW_KEY_BACKSPACE -> {
                if (hasSelection()) deleteSelection();
                else if (ctrl) {
                    int s = prevWord(cursor);
                    text = text.substring(0, s) + text.substring(cursor);
                    cursor = anchor = s;
                } else if (cursor > 0) {
                    text = text.substring(0, cursor - 1) + text.substring(cursor);
                    cursor = anchor = cursor - 1;
                }
            }
            case GLFW.GLFW_KEY_DELETE -> {
                if (hasSelection()) deleteSelection();
                else if (ctrl) {
                    int e = nextWord(cursor);
                    text = text.substring(0, cursor) + text.substring(e);
                } else if (cursor < text.length()) {
                    text = text.substring(0, cursor) + text.substring(cursor + 1);
                }
            }
            case GLFW.GLFW_KEY_LEFT -> {
                if (hasSelection() && !shift) moveCursor(selStart(), false);
                else moveCursor(ctrl ? prevWord(cursor) : cursor - 1, shift);
            }
            case GLFW.GLFW_KEY_RIGHT -> {
                if (hasSelection() && !shift) moveCursor(selEnd(), false);
                else moveCursor(ctrl ? nextWord(cursor) : cursor + 1, shift);
            }
            case GLFW.GLFW_KEY_HOME -> moveCursor(0, shift);
            case GLFW.GLFW_KEY_END -> moveCursor(text.length(), shift);
            case GLFW.GLFW_KEY_A -> {
                if (ctrl) {
                    anchor = 0;
                    cursor = text.length();
                }
            }
            case GLFW.GLFW_KEY_C -> {
                if (ctrl && hasSelection()) Clipboard.put(text.substring(selStart(), selEnd()));
            }
            case GLFW.GLFW_KEY_X -> {
                if (ctrl && hasSelection()) {
                    Clipboard.put(text.substring(selStart(), selEnd()));
                    deleteSelection();
                }
            }
            case GLFW.GLFW_KEY_V -> {
                if (ctrl) {
                    String clip = Clipboard.get();
                    if (clip != null) insert(clip.replaceAll("[\\r\\n\\t]", " "));
                }
            }
        }
        blink = 0;
        return true;
    }

    @Override
    public boolean capturesText() {
        return true;
    }

    public record KeyEvent(int key, int action, int mods, String currentText) {}
}