package me.egli.brewui.theme;

import me.egli.brewui.font.Fonts;
import me.egli.brewui.rendering.material.Material;
import me.egli.brewui.util.color.Color;

public interface Theme {
    String name();

    Material background();
    Material surface();
    Material accent();

    Color hoverOverlay();
    Color text();
    Color textDim();
    Color outline();
    default Color secondary() {
        return accent().getColor();
    }

    float radius();
    default float smallRadius() {
        return Math.max(radius() - 4, 0);
    };
    float outlineWidth();
    float textSize();
    float titleTextSize();
    float hoverSpeed();

    default String font() {
        return Fonts.DEFAULT;
    };
}