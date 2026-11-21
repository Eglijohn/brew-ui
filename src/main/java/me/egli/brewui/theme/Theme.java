package me.egli.brewui.theme;

import me.egli.brewui.font.Fonts;
import me.egli.brewui.skija.material.Material;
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

    float radius();
    float outlineWidth();
    float textSize();
    float titleTextSize();
    float hoverSpeed();

    default String font() {
        return Fonts.DEFAULT;
    };
}