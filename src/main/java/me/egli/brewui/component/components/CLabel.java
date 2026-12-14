package me.egli.brewui.component.components;

import io.github.humbleui.skija.Font;
import io.github.humbleui.skija.FontMetrics;
import me.egli.brewui.component.Component;
import me.egli.brewui.font.Fonts;
import me.egli.brewui.rendering.Painter;
import me.egli.brewui.theme.Theme;
import me.egli.brewui.theme.Themes;

public class CLabel extends Component {
    private String text;
    private final boolean dim;

    public CLabel(int x, int y, String text, boolean dim) {
        super(x, y, 0, 0);
        this.text = text;
        this.dim = dim;
        measure();
    }

    public String getText() { return text; }

    public void setText(String text) {
        this.text = text;
        measure();
    }

    private void measure() {
        Theme t = Themes.get();
        Font f = Fonts.get(t.font(), t.textSize());
        FontMetrics m = f.getMetrics();
        setWidth((int) Math.ceil(f.measureTextWidth(text)));
        setHeight((int) Math.ceil(m.getDescent() - m.getAscent()));
    }

    @Override
    public void update(float dt) {
        super.update(dt);
        measure();
    }

    @Override
    protected void draw(Painter p) {
        Theme t = Themes.get();
        p.drawString(t.font(), text, 0, 0, t.textSize(), dim ? t.textDim() : t.text());
    }
}