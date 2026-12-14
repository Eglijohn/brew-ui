package me.egli.brewui.component.components;

import me.egli.brewui.component.Component;
import me.egli.brewui.rendering.Painter;

public class CList extends Component {
    public enum Direction { VERTICAL, HORIZONTAL }

    private final Direction direction;
    private final int size, gap, pad;
    private final boolean stretch;

    public CList(int x, int y, int size, Direction direction, int gap, int pad, boolean stretch) {
        super(x, y, 0, 0);
        this.size = size;
        this.direction = direction;
        this.gap = gap;
        this.pad = pad;
        this.stretch = stretch;
    }

    private void layout() {
        boolean vertical = direction == Direction.VERTICAL;
        int inner = size - pad * 2;
        int pos = pad;
        int cross = 0;
        int count = 0;

        for (Component child : getChildren()) {
            if (!child.isVisible()) continue;
            if (stretch) {
                if (vertical) child.setWidth(inner);
                else child.setHeight(inner);
            }
            if (vertical) {
                child.setX(pad);
                child.setY(pos);
                pos += child.getHeight() + gap;
                cross = Math.max(cross, child.getWidth());
            } else {
                child.setX(pos);
                child.setY(pad);
                pos += child.getWidth() + gap;
                cross = Math.max(cross, child.getHeight());
            }
            count++;
        }

        int main = count == 0 ? pad * 2 : pos - gap + pad;
        int crossSize = stretch ? size : cross + pad * 2;
        if (vertical) {
            setWidth(crossSize);
            setHeight(main);
        } else {
            setWidth(main);
            setHeight(crossSize);
        }
    }

    @Override
    public void update(float dt) {
        layout();
        super.update(dt);
    }

    @Override
    protected void draw(Painter p) {}
}