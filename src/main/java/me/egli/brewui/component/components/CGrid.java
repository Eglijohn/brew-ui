package me.egli.brewui.component.components;

import me.egli.brewui.component.Component;
import me.egli.brewui.rendering.Painter;

public class CGrid extends Component {
    private final int columns, cellW, cellH, gap, pad;

    public CGrid(int x, int y, int columns, int cellW, int cellH, int gap, int pad) {
        super(x, y, 0, 0);
        this.columns = columns;
        this.cellW = cellW;
        this.cellH = cellH;
        this.gap = gap;
        this.pad = pad;
    }

    private void layout() {
        int index = 0;
        for (Component child : getChildren()) {
            if (!child.isVisible()) continue;
            int col = index % columns;
            int row = index / columns;
            child.setBounds(pad + col * (cellW + gap), pad + row * (cellH + gap), cellW, cellH);
            index++;
        }
        int rows = (index + columns - 1) / columns;
        int usedCols = Math.min(index, columns);
        setWidth(usedCols == 0 ? pad * 2 : usedCols * cellW + (usedCols - 1) * gap + pad * 2);
        setHeight(rows == 0 ? pad * 2 : rows * cellH + (rows - 1) * gap + pad * 2);
    }

    @Override
    public void update(float dt) {
        layout();
        super.update(dt);
    }

    @Override
    protected void draw(Painter p) {}
}