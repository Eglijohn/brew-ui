package me.egli.brewui.theme;

import me.egli.brewui.theme.themes.DefaultTheme;

import java.util.ArrayList;
import java.util.List;

public class Themes {
    private static final List<Theme> themes = new ArrayList<>();
    private static Theme current = new DefaultTheme();

    static {
        themes.add(current);
    }

    public static Theme get() { return current; }

    public static List<Theme> all() { return themes; }

    public static void add(Theme theme) { themes.add(theme); }

    public static void set(Theme theme) { current = theme; }

    public static void set(String name) {
        for (Theme t : themes) {
            if (t.name().equalsIgnoreCase(name)) {
                current = t;
                return;
            }
        }
    }
}