package me.egli.brewui.theme.themes;

import me.egli.brewui.rendering.material.LayeredMaterial;
import me.egli.brewui.rendering.material.Material;
import me.egli.brewui.rendering.material.materials.GlassMaterial;
import me.egli.brewui.rendering.material.materials.ShadowMaterial;
import me.egli.brewui.rendering.material.materials.SolidMaterial;
import me.egli.brewui.theme.Theme;
import me.egli.brewui.util.Color;

public class DefaultTheme implements Theme {
    private static final Color BASE = new Color(30, 30, 46);
    private static final Color SURFACE0 = new Color(49, 50, 68);
    private static final Color SURFACE1 = new Color(69, 71, 90);
    private static final Color TEXT = new Color(205, 214, 244);
    private static final Color SUBTEXT = new Color(166, 173, 200);
    private static final Color MAUVE = new Color(203, 166, 247);

    private final Material background = new SolidMaterial(BASE);
    private final Material accent = new SolidMaterial(MAUVE);
    private final Material surface = new LayeredMaterial(
            new ShadowMaterial(new Color(0, 0, 0, 120), 16f, 0f, 4f),
            new GlassMaterial(new Color(SURFACE0.r(), SURFACE0.g(), SURFACE0.b(), 140), 12f)
    );
    private final Color hoverOverlay = new Color(TEXT.r(), TEXT.g(), TEXT.b(), 18);

    @Override public String name() { return "Default"; }

    @Override public Material background() { return background; }
    @Override public Material surface() { return surface; }
    @Override public Material accent() { return accent; }

    @Override public Color hoverOverlay() { return hoverOverlay; }
    @Override public Color text() { return TEXT; }
    @Override public Color textDim() { return SUBTEXT; }
    @Override public Color outline() { return SURFACE1; }

    @Override public float radius() { return 6f; }
    @Override public float outlineWidth() { return 1f; }
    @Override public float textSize() { return 16f; }
    @Override public float titleTextSize() { return 20f; }
    @Override public float hoverSpeed() { return 12f; }
}