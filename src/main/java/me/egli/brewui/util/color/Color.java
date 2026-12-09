package me.egli.brewui.util.color;

// We love the Meteor Color class <3
@SuppressWarnings("unused")
public class Color {
    public static final Color WHITE = new Color(java.awt.Color.WHITE);
    public static final Color LIGHT_GRAY = new Color(java.awt.Color.LIGHT_GRAY);
    public static final Color GRAY = new Color(java.awt.Color.GRAY);
    public static final Color DARK_GRAY = new Color(java.awt.Color.DARK_GRAY);
    public static final Color BLACK = new Color(java.awt.Color.BLACK);
    public static final Color RED = new Color(java.awt.Color.RED);
    public static final Color PINK = new Color(java.awt.Color.PINK);
    public static final Color ORANGE = new Color(java.awt.Color.ORANGE);
    public static final Color YELLOW = new Color(java.awt.Color.YELLOW);
    public static final Color GREEN = new Color(java.awt.Color.GREEN);
    public static final Color MAGENTA = new Color(java.awt.Color.MAGENTA);
    public static final Color CYAN = new Color(java.awt.Color.CYAN);
    public static final Color BLUE = new Color(java.awt.Color.BLUE);

    public int r, g, b, a;

    public Color() {
        this(255, 255, 255, 255);
    }

    public Color(int r, int g, int b) {
        this(r, g, b, 255);
    }

    public Color(int r, int g, int b, int a) {
        this.r = r;
        this.g = g;
        this.b = b;
        this.a = a;
        validate();
    }

    public Color(float r, float g, float b, float a) {
        this((int)(r * 255), (int)(g * 255), (int)(b * 255), (int)(a * 255));
    }

    public Color(int packed) {
        this(toRGBAR(packed), toRGBAG(packed), toRGBAB(packed), toRGBAA(packed));
    }

    public Color(Color color) {
        this(color.r, color.g, color.b, color.a);
    }

    public Color(java.awt.Color color) {
        this(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
    }

    public static int fromRGBA(int r, int g, int b, int a) {
        return (r << 16) + (g << 8) + b + (a << 24);
    }

    public static int toRGBAR(int color) { return (color >> 16) & 0xFF; }
    public static int toRGBAG(int color) { return (color >> 8) & 0xFF; }
    public static int toRGBAB(int color) { return color & 0xFF; }
    public static int toRGBAA(int color) { return (color >> 24) & 0xFF; }

    public static Color fromHsv(double h, double s, double v) {
        if (s <= 0.0) {
            int gray = (int) (v * 255);
            return new Color(gray, gray, gray, 255);
        }

        double hh = (h >= 360.0) ? 0.0 : h;
        hh /= 60.0;

        int i = (int) hh;
        double ff = hh - i;
        double p = v * (1.0 - s);
        double q = v * (1.0 - (s * ff));
        double t = v * (1.0 - (s * (1.0 - ff)));

        double r, g, b;
        switch (i) {
            case 0 -> { r = v; g = t; b = p; }
            case 1 -> { r = q; g = v; b = p; }
            case 2 -> { r = p; g = v; b = t; }
            case 3 -> { r = p; g = q; b = v; }
            case 4 -> { r = t; g = p; b = v; }
            default -> { r = v; g = p; b = q; }
        }

        return new Color((int) (r * 255), (int) (g * 255), (int) (b * 255), 255);
    }

    public int[] toHsv() {
        float rf = r / 255f;
        float gf = g / 255f;
        float bf = b / 255f;

        float max = Math.max(rf, Math.max(gf, bf));
        float min = Math.min(rf, Math.min(gf, bf));
        float delta = max - min;

        float hue = 0;
        if (delta != 0) {
            if (max == rf) {
                hue = ((gf - bf) / delta) % 6;
            } else if (max == gf) {
                hue = (bf - rf) / delta + 2;
            } else {
                hue = (rf - gf) / delta + 4;
            }
            hue *= 60;
            if (hue < 0) hue += 360;
        }

        float sat = (max == 0) ? 0 : (delta / max);

        return new int[]{
                (int) (hue * 255 / 360),
                (int) (sat * 255),
                (int) (max * 255)
        };
    }

    public Color set(int r, int g, int b, int a) {
        this.r = r;
        this.g = g;
        this.b = b;
        this.a = a;
        validate();
        return this;
    }

    public Color r(int r) { this.r = r; validate(); return this; }
    public Color g(int g) { this.g = g; validate(); return this; }
    public Color b(int b) { this.b = b; validate(); return this; }
    public Color a(int a) { this.a = a; validate(); return this; }

    public Color set(Color value) {
        return set(value.r, value.g, value.b, value.a);
    }

    public void validate() {
        r = Math.clamp(r, 0, 255);
        g = Math.clamp(g, 0, 255);
        b = Math.clamp(b, 0, 255);
        a = Math.clamp(a, 0, 255);
    }

    public int getPacked() {
        return fromRGBA(r, g, b, a);
    }

    public int getARGB() {
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static Color lerp(Color a, Color b, float t) {
        return new Color(
                (int) (a.r + (b.r - a.r) * t),
                (int) (a.g + (b.g - a.g) * t),
                (int) (a.b + (b.b - a.b) * t),
                (int) (a.a + (b.a - a.a) * t)
        );
    }

    public double luminance() {
        return 0.2126 * linear(r) + 0.7152 * linear(g) + 0.0722 * linear(b);
    }

    private static double linear(int c) {
        double s = c / 255.0;
        return s <= 0.03928 ? s / 12.92 : Math.pow((s + 0.055) / 1.055, 2.4);
    }

    public Color contrast() {
        return luminance() > 0.179 ? Color.BLACK : Color.WHITE;
    }

    @Override
    public String toString() {
        return r + " " + g + " " + b + " " + a;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Color c) return c.a == this.a && c.r == this.r && c.g == this.g && c.b == this.b;
        return false;
    }
}