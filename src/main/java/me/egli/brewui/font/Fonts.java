package me.egli.brewui.font;

import io.github.humbleui.skija.*;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class Fonts {
    public static String DEFAULT = "default";

    private record Key(String name, float size) {}

    private static final Map<String, Typeface> typefaces = new HashMap<>();
    private static final Map<Key, Font> cache = new HashMap<>();

    static {
        typefaces.put(DEFAULT, FontMgr.getDefault().matchFamilyStyle("Arial", FontStyle.NORMAL));
    }

    public static void setDefault(String def) {
        Fonts.DEFAULT = def;
    }

    public static void register(String name, Typeface tf) {
        Typeface old = typefaces.put(name, tf);
        if (old != null) {
            evict(name);
            old.close();
        }
    }

    public static void load(String name, String resource) {
        try {
            byte[] data;

            if (resource.startsWith("/") || resource.startsWith("\\") || resource.contains(":\\")) {
                Path path = java.nio.file.Path.of(resource);

                if (!Files.exists(path)) {
                    throw new IllegalArgumentException("Font not found: " + resource);
                }

                data = Files.readAllBytes(path);
            } else {
                try (InputStream in = Fonts.class.getResourceAsStream(resource)) {
                    if (in == null) {
                        throw new IllegalArgumentException("Font not found: " + resource);
                    }

                    data = in.readAllBytes();
                }
            }

            register(name, FontMgr.getDefault().makeFromData(Data.makeFromBytes(data)));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static Font get(float size) {
        return get(DEFAULT, size);
    }

    public static Font get(String name, float size) {
        Typeface tf = typefaces.get(name);
        if (tf == null) throw new IllegalArgumentException("Unknown font: " + name);
        return cache.computeIfAbsent(new Key(name, size), k -> new Font(tf, size)
                .setSubpixel(true)
                .setEdging(FontEdging.SUBPIXEL_ANTI_ALIAS));
    }

    private static void evict(String name) {
        Iterator<Map.Entry<Key, Font>> it = cache.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Key, Font> e = it.next();
            if (e.getKey().name().equals(name)) {
                e.getValue().close();
                it.remove();
            }
        }
    }

    public static void close() {
        for (Font font : cache.values()) font.close();
        cache.clear();
    }
}