package me.egli.brewui.component.components;

import io.github.humbleui.skija.Font;
import io.github.humbleui.skija.FontMetrics;
import me.egli.brewui.component.Component;
import me.egli.brewui.font.Fonts;
import me.egli.brewui.rendering.Painter;
import me.egli.brewui.theme.Theme;
import me.egli.brewui.theme.Themes;
import me.egli.brewui.util.Clipboard;
import me.egli.brewui.util.Color;
import me.egli.brewui.input.Keys;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class CTextArea extends Component {
    private static final int PAD = 6;
    private static final int LINE_SPACING = 2;

    private String text = "";
    private String placeholder = "";
    private int cursor, anchor;
    private float blink, hoverAnim;
    private float preferredX = -1;
    private boolean followCaret;
    private final int maxLength;
    private final Consumer<String> onChange;
    private final CScrollbar scrollbar = new CScrollbar(this);

    private List<Line> lines = List.of();
    private String wrappedText;
    private float wrappedWidth = -1, wrappedSize = -1;
    private String wrappedFont;

    private record Line(int start, int end) {}

    public CTextArea(int x, int y, int w, int h, int maxLength, Consumer<String> onChange) {
        super(x, y, w, h);
        this.maxLength = maxLength;
        this.onChange = onChange;
        add(scrollbar);
    }

    public CTextArea(int x, int y, int w, int h) {
        this(x, y, w, h, Integer.MAX_VALUE, _ -> {});
    }

    public String getText() { return text; }

    public void setText(String text) {
        this.text = text.length() > maxLength ? text.substring(0, maxLength) : text;
        cursor = anchor = this.text.length();
        followCaret = true;
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
    }

    private Font font() {
        Theme t = Themes.get();
        return Fonts.get(t.font(), t.textSize());
    }

    private float lineHeight() {
        FontMetrics m = font().getMetrics();
        return m.getDescent() - m.getAscent() + LINE_SPACING;
    }

    private List<Line> lines() {
        Theme t = Themes.get();
        float width = getWidth() - PAD * 2;
        if (!text.equals(wrappedText) || width != wrappedWidth || t.textSize() != wrappedSize || !t.font().equals(wrappedFont)) {
            lines = wrap(font(), width);
            wrappedText = text;
            wrappedWidth = width;
            wrappedSize = t.textSize();
            wrappedFont = t.font();
        }
        return lines;
    }

    private List<Line> wrap(Font f, float maxW) {
        List<Line> out = new ArrayList<>();
        int ps = 0;
        while (true) {
            int nl = text.indexOf('\n', ps);
            int pe = nl < 0 ? text.length() : nl;
            int start = ps;
            do {
                int end = fit(f, start, pe, maxW);
                out.add(new Line(start, end));
                start = end;
            } while (start < pe);
            if (nl < 0) break;
            ps = nl + 1;
        }
        return out;
    }

    private int fit(Font f, int start, int pe, float maxW) {
        if (f.measureTextWidth(text.substring(start, pe)) <= maxW) return pe;
        int end = start + 1;
        while (end < pe && f.measureTextWidth(text.substring(start, end + 1)) <= maxW) end++;
        int space = text.lastIndexOf(' ', end - 1);
        if (space >= start && space + 1 > start && space + 1 <= end) return space + 1;
        return end;
    }

    private int lineOf(int index) {
        List<Line> ls = lines();
        for (int i = 0; i < ls.size(); i++) {
            Line l = ls.get(i);
            boolean last = i == ls.size() - 1;
            if (index >= l.start && (index < l.end || (index == l.end && (last || ls.get(i + 1).start != index)))) return i;
        }
        return ls.size() - 1;
    }

    private float xOf(int index) {
        Line l = lines().get(lineOf(index));
        return font().measureTextWidth(text.substring(l.start, index));
    }

    private int indexInLine(int line, float x) {
        Line l = lines().get(line);
        Font f = font();
        int best = l.start;
        float bestDist = Float.MAX_VALUE;
        for (int i = l.start; i <= l.end; i++) {
            float d = Math.abs(f.measureTextWidth(text.substring(l.start, i)) - x);
            if (d < bestDist) {
                bestDist = d;
                best = i;
            }
        }
        return best;
    }

    private int indexAt(int mx, int my) {
        int line = Math.clamp((int) ((my - PAD + scrollbar.getScroll()) / lineHeight()), 0, lines().size() - 1);
        return indexInLine(line, mx - PAD);
    }

    private boolean hasSelection() { return cursor != anchor; }
    private int selStart() { return Math.min(cursor, anchor); }
    private int selEnd() { return Math.max(cursor, anchor); }

    private void changed() {
        followCaret = true;
        preferredX = -1;
        onChange.accept(text);
    }

    private void deleteSelection() {
        if (!hasSelection()) return;
        int s = selStart();
        text = text.substring(0, s) + text.substring(selEnd());
        cursor = anchor = s;
    }

    private void insert(String s) {
        deleteSelection();
        int room = maxLength - text.length();
        if (room <= 0) return;
        if (s.length() > room) s = s.substring(0, room);
        text = text.substring(0, cursor) + s + text.substring(cursor);
        cursor = anchor = cursor + s.length();
    }

    private void moveCursor(int index, boolean select) {
        cursor = Math.clamp(index, 0, text.length());
        if (!select) anchor = cursor;
        followCaret = true;
    }

    private int prevWord(int i) {
        while (i > 0 && Character.isWhitespace(text.charAt(i - 1))) i--;
        while (i > 0 && !Character.isWhitespace(text.charAt(i - 1))) i--;
        return i;
    }

    private int nextWord(int i) {
        while (i < text.length() && Character.isWhitespace(text.charAt(i))) i++;
        while (i < text.length() && !Character.isWhitespace(text.charAt(i))) i++;
        return i;
    }

    private void moveVertical(int dir, boolean select) {
        int line = lineOf(cursor);
        if (preferredX < 0) preferredX = xOf(cursor);
        int target = line + dir;
        if (target < 0) moveCursor(0, select);
        else if (target >= lines().size()) moveCursor(text.length(), select);
        else moveCursor(indexInLine(target, preferredX), select);
    }

    private float maxScroll() {
        return Math.max(0f, lines().size() * lineHeight() - (getHeight() - PAD * 2));
    }

    @Override
    public void update(float dt) {
        super.update(dt);
        blink += dt;
        hoverAnim += ((isHovered() || scrollbar.isHovered() ? 1f : 0f) - hoverAnim) * (1f - (float) Math.exp(-Themes.get().hoverSpeed() * dt));
        if (followCaret) {
            float lh = lineHeight();
            float caretY = lineOf(cursor) * lh;
            float innerH = getHeight() - PAD * 2;
            if (caretY - scrollbar.getScroll() < 0) scrollbar.setScroll(caretY);
            if (caretY + lh - scrollbar.getScroll() > innerH) scrollbar.setScroll(caretY + lh - innerH);
            followCaret = false;
        }
        int view = getHeight() - PAD;
        scrollbar.layout(getWidth(), PAD / 2, view, view + (int) Math.ceil(maxScroll()));
    }

    @Override
    protected void draw(Painter p) {
        Theme t = Themes.get();
        Color o = t.hoverOverlay();
        int w = getWidth();
        int h = getHeight();
        p.fillRounded(0, 0, w, h, t.smallRadius(), t.surface());
        p.fillRounded(0, 0, w, h, t.smallRadius(), new Color(o.r(), o.g(), o.b(), (int) (o.a() * hoverAnim)));
        p.outlineRounded(0, 0, w, h, t.outlineWidth(), t.smallRadius(), isFocused() ? t.accent().getColor() : t.outline());

        String font = t.font();
        float ts = t.textSize();
        float th = p.textHeight(font, ts);
        float lh = lineHeight();
        List<Line> ls = lines();

        p.save();
        p.clipRect(PAD, PAD / 2, w - PAD * 2, h - PAD, new float[]{0, 0, 0, 0});

        if (text.isEmpty() && !isFocused() && !placeholder.isEmpty()) {
            p.drawString(font, placeholder, PAD, PAD, ts, t.textDim());
        }

        float scrollY = scrollbar.getScroll();
        int first = Math.max(0, (int) (scrollY / lh));
        int last = Math.min(ls.size() - 1, (int) ((scrollY + h) / lh));
        Color a = t.accent().getColor();
        Color sel = new Color(a.r(), a.g(), a.b(), 90);
        for (int i = first; i <= last; i++) {
            Line l = ls.get(i);
            float y = PAD + i * lh - scrollY;
            if (hasSelection() && isFocused()) {
                int s = Math.max(selStart(), l.start);
                int e = Math.min(selEnd(), l.end);
                boolean spansBreak = selEnd() > l.end && selStart() <= l.end;
                if (s < e || spansBreak) {
                    float sx = p.textWidth(font, text.substring(l.start, Math.max(s, l.start)), ts);
                    float ex = p.textWidth(font, text.substring(l.start, Math.max(e, l.start)), ts) + (spansBreak ? 4 : 0);
                    p.fill(PAD + (int) sx, (int) y, PAD + (int) ex, (int) (y + th), sel);
                }
            }
            p.drawString(font, text.substring(l.start, l.end), PAD, y, ts, t.text());
        }

        if (isFocused() && (int) (blink * 2) % 2 == 0) {
            int line = lineOf(cursor);
            float cx = PAD + xOf(cursor);
            float cy = PAD + line * lh - scrollY;
            p.fill((int) cx, (int) cy, (int) cx + 1, (int) (cy + th), t.text());
        }
        p.restore();
    }

    @Override
    public boolean handleClick(int mx, int my, int button) {
        boolean handled = super.handleClick(mx, my, button);
        if (scrollbar.isCaptured()) focus();
        return handled;
    }

    @Override
    protected boolean onClick(int mx, int my, int button) {
        if (button != 0) return false;
        focus();
        moveCursor(indexAt(mx, my), false);
        preferredX = -1;
        blink = 0;
        return true;
    }

    @Override
    protected void onDrag(int mx, int my, int button) {
        moveCursor(indexAt(mx, my), true);
        preferredX = -1;
        blink = 0;
    }

    @Override
    protected boolean onScroll(int mx, int my, double dx, double dy) {
        if (maxScroll() <= 0) return false;
        scrollbar.wheel(dy);
        return true;
    }

    @Override
    protected boolean onChar(int codepoint) {
        if (codepoint < 32 || codepoint == 127) return true;
        insert(Character.toString(codepoint));
        changed();
        blink = 0;
        return true;
    }

    @Override
    protected boolean onKey(int key, int action, int mods) {
        if (action != Keys.PRESS && action != Keys.REPEAT) return true;
        boolean ctrl = (mods & (Keys.MOD_CONTROL | Keys.MOD_SUPER)) != 0;
        boolean shift = (mods & Keys.MOD_SHIFT) != 0;

        switch (key) {
            case Keys.KEY_ENTER, Keys.KEY_KP_ENTER -> {
                insert("\n");
                changed();
            }
            case Keys.KEY_BACKSPACE -> {
                if (hasSelection()) deleteSelection();
                else if (ctrl) {
                    int s = prevWord(cursor);
                    text = text.substring(0, s) + text.substring(cursor);
                    cursor = anchor = s;
                } else if (cursor > 0) {
                    text = text.substring(0, cursor - 1) + text.substring(cursor);
                    cursor = anchor = cursor - 1;
                }
                changed();
            }
            case Keys.KEY_DELETE -> {
                if (hasSelection()) deleteSelection();
                else if (ctrl) text = text.substring(0, cursor) + text.substring(nextWord(cursor));
                else if (cursor < text.length()) text = text.substring(0, cursor) + text.substring(cursor + 1);
                changed();
            }
            case Keys.KEY_LEFT -> {
                if (hasSelection() && !shift) moveCursor(selStart(), false);
                else moveCursor(ctrl ? prevWord(cursor) : cursor - 1, shift);
                preferredX = -1;
            }
            case Keys.KEY_RIGHT -> {
                if (hasSelection() && !shift) moveCursor(selEnd(), false);
                else moveCursor(ctrl ? nextWord(cursor) : cursor + 1, shift);
                preferredX = -1;
            }
            case Keys.KEY_UP -> moveVertical(-1, shift);
            case Keys.KEY_DOWN -> moveVertical(1, shift);
            case Keys.KEY_HOME -> {
                moveCursor(ctrl ? 0 : lines().get(lineOf(cursor)).start, shift);
                preferredX = -1;
            }
            case Keys.KEY_END -> {
                moveCursor(ctrl ? text.length() : lines().get(lineOf(cursor)).end, shift);
                preferredX = -1;
            }
            case Keys.KEY_A -> {
                if (ctrl) {
                    anchor = 0;
                    cursor = text.length();
                }
            }
            case Keys.KEY_C -> {
                if (ctrl && hasSelection()) Clipboard.put(text.substring(selStart(), selEnd()));
            }
            case Keys.KEY_X -> {
                if (ctrl && hasSelection()) {
                    Clipboard.put(text.substring(selStart(), selEnd()));
                    deleteSelection();
                    changed();
                }
            }
            case Keys.KEY_V -> {
                if (ctrl) {
                    String clip = Clipboard.get();
                    if (clip != null) {
                        insert(clip.replace("\r\n", "\n").replace('\r', '\n').replace('\t', ' '));
                        changed();
                    }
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
}