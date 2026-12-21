package me.egli.brewui.util;

@SuppressWarnings("unused")
public record Color(int r, int g, int b, int a) {
    public Color(int red, int green, int blue) {
        this(red, green, blue, 255);
    }

    public Color(int r, int g, int b, int a) {
        this.r = channel(r);
        this.g = channel(g);
        this.b = channel(b);
        this.a = channel(a);
    }

    public Color(int argb) {
        this(argb >>> 16 & 255, argb >>> 8 & 255, argb & 255, argb >>> 24);
    }

    public static Color fromHsv(double hue, double saturation, double value) {
        return new Color(java.awt.Color.HSBtoRGB((float) (hue / 360), (float) saturation, (float) value));
    }

    public static Color lerp(Color a, Color b, float t) {
        return new Color(
                (int) (a.r + (b.r - a.r) * t),
                (int) (a.g + (b.g - a.g) * t),
                (int) (a.b + (b.b - a.b) * t),
                (int) (a.a + (b.a - a.a) * t)
        );
    }

    public int getPacked() {
        return a << 24 | r << 16 | g << 8 | b;
    }

    public double luminance() {
        return 0.2126 * linear(r) + 0.7152 * linear(g) + 0.0722 * linear(b);
    }

    public Color contrast() {
        return luminance() > 0.179 ? new Color(0, 0, 0) : new Color(255, 255, 255);
    }

    private static int channel(int value) {
        return Math.clamp(value, 0, 255);
    }

    private static double linear(int c) {
        double s = c / 255.0;
        return s <= 0.03928 ? s / 12.92 : Math.pow((s + 0.055) / 1.055, 2.4);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Color color && getPacked() == color.getPacked();
    }

    @Override
    public int hashCode() {
        return getPacked();
    }

    @Override
    public String toString() {
        return String.format("#%02X%02X%02X%02X", r, g, b, a);
    }
}