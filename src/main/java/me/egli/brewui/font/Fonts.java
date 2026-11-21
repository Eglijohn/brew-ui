package me.egli.brewui.font;

import io.github.humbleui.skija.*;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class Fonts {
    private static Typeface typeface = FontMgr.getDefault().matchFamilyStyle("Arial", FontStyle.NORMAL);
    private static final Map<Float, Font> cache = new HashMap<>();

    public static void setTypeface(Typeface tf) {
        close();
        typeface = tf;
    }

    public static void loadAndSet(String resource) {
        try (InputStream in = Fonts.class.getResourceAsStream(resource)) {
            if (in == null) throw new IllegalArgumentException("Font not found: " + resource);
            setTypeface(FontMgr.getDefault().makeFromData(Data.makeFromBytes(in.readAllBytes())));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static Font get(float size) {
        return cache.computeIfAbsent(size, s -> new Font(typeface, s)
                .setSubpixel(true)
                .setEdging(FontEdging.SUBPIXEL_ANTI_ALIAS));
    }

    public static void close() {
        for (Font font : cache.values()) font.close();
        cache.clear();
    }
}