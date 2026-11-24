package me.egli.brewui;

import io.github.humbleui.skija.*;
import me.egli.brewui.component.Component;
import me.egli.brewui.component.components.*;
import me.egli.brewui.font.Fonts;
import me.egli.brewui.skija.Painter;
import me.egli.brewui.skija.backend.Backend;
import me.egli.brewui.skija.backend.GLBackend;
import me.egli.brewui.skija.material.LayeredMaterial;
import me.egli.brewui.skija.material.Material;
import me.egli.brewui.skija.material.materials.GlassMaterial;
import me.egli.brewui.skija.material.materials.ShadowMaterial;
import me.egli.brewui.skija.material.materials.SolidMaterial;
import me.egli.brewui.theme.Theme;
import me.egli.brewui.theme.Themes;
import me.egli.brewui.util.Clipboard;
import me.egli.brewui.util.color.Color;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.opengl.GL;

import java.util.Locale;

public class Main {
    static void main(String[] args) {
        GLFWErrorCallback.createPrint(System.err).set();
        if (!GLFW.glfwInit()) throw new RuntimeException("Failed to init GLFW");

        long window = 0;
        Backend backend = null;

        Clipboard.set(
                () -> GLFW.glfwGetClipboardString(GLFW.glfwGetCurrentContext()),
                s -> GLFW.glfwSetClipboardString(GLFW.glfwGetCurrentContext(), s)
        );

        try {
            GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR, 3);
            GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR, 3);
            GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE, GLFW.GLFW_OPENGL_CORE_PROFILE);
            GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_FORWARD_COMPAT, GLFW.GLFW_TRUE);

            window = GLFW.glfwCreateWindow(960, 540, "Brew UI Demo", 0, 0);
            if (window == 0) throw new RuntimeException("Failed to create window");

            GLFW.glfwMakeContextCurrent(window);
            GLFW.glfwSwapInterval(0);
            GL.createCapabilities();

            backend = new GLBackend();

            boolean[] showStats = {true};

            Component root = new Component(0, 0, 0, 0) {
                @Override
                protected void draw(Painter p) {
                }
            };

            CLabel valueLabel = new CLabel(0, 0, "Value: 50", true);
            CLabel echo = new CLabel(0, 0, "> ", true);
            CTextInput input = new CTextInput(0, 0, 0, 28);

            CList controlsList = new CList(0, 0, 204, CList.Direction.VERTICAL, 6, 0, true);
            controlsList.add(valueLabel);
            controlsList.add(new CSlider(0, 0, 0, 20, 0f, 100f, 50f, v -> valueLabel.setText(String.format(Locale.ROOT, "Value: %.0f", v))));
            controlsList.add(input);
            controlsList.add(new CButton(0, 0, 0, 30, "Echo text", () -> echo.setText("> " + input.getText())));
            controlsList.add(echo);

            CList toggleRow = new CList(0, 0, 0, CList.Direction.HORIZONTAL, 8, 0, false);
            toggleRow.add(new CToggle(0, 0, 16, true, v -> showStats[0] = v));
            toggleRow.add(new CLabel(0, 0, "Show stats", false));
            controlsList.add(toggleRow);

            CWindow controls = new CWindow(20, 20, 220, "Controls");
            controls.add(controlsList);
            root.add(controls);

            CGrid grid = new CGrid(0, 0, 3, 62, 28, 6, 0);
            for (char c = 'A'; c <= 'F'; c++) {
                String name = String.valueOf(c);
                grid.add(new CButton(0, 0, 0, 0, name, () -> System.out.println("cell " + name)));
            }

            CList row = new CList(0, 0, 204, CList.Direction.HORIZONTAL, 6, 0, false);
            for (int i = 1; i <= 3; i++) {
                int n = i;
                row.add(new CButton(0, 0, 64, 28, "R" + n, () -> System.out.println("row " + n)));
            }

            CList layoutList = new CList(0, 0, 204, CList.Direction.VERTICAL, 6, 0, true);
            layoutList.add(new CButton(0, 0, 0, 30, "Toggle grid", () -> grid.setVisible(!grid.isVisible())));
            layoutList.add(grid);
            layoutList.add(row);

            CWindow layout = new CWindow(260, 20, 220, "Layout");
            layout.add(layoutList);
            root.add(layout);

            Component demo = new Component(0, 0, 220, 226) {
                private final Material glass = new GlassMaterial(new Color(255, 255, 255, 40), 8f);
                private final Material card = new LayeredMaterial(
                        new ShadowMaterial(new Color(0, 0, 0, 160), 12f, 0f, 3f),
                        new SolidMaterial(new Color(69, 71, 90))
                );

                @Override
                protected void draw(Painter p) {
                    Theme t = Themes.get();
                    p.drawString(t.font(), "Gradients", 0, 0, t.textSize(), t.textDim());
                    p.fillGradientV(0, 22, 104, 58, new Color(203, 166, 247), new Color(116, 199, 236), 6f);
                    p.fillGradientH(116, 22, 220, 58, new Color(243, 139, 168), new Color(250, 179, 135), new float[]{14, 14, 2, 2});

                    p.drawString(t.font(), "Materials", 0, 68, t.textSize(), t.textDim());
                    p.fillGradientH(0, 90, 220, 150, new Color(116, 199, 236), new Color(203, 166, 247));
                    p.fillRounded(10, 100, 100, 140, 8f, glass);
                    p.fillRounded(120, 100, 210, 140, 8f, card);

                    p.drawString(t.font(), "Shapes", 0, 160, t.textSize(), t.textDim());
                    p.fillRoundedCorners(0, 182, 100, 212, new float[]{14, 14, 2, 2}, 1f, t.outline(), new Color(49, 50, 68));
                    p.outline(116, 182, 220, 212, 1f, t.accent().getColor());
                    p.drawCenteredString(t.font(), "Centered", 168, 197, t.textSize(), t.text());
                }
            };

            CWindow painterWindow = new CWindow(500, 20, 236, "Painter");
            painterWindow.add(demo);
            root.add(painterWindow);

            double[] cursor = new double[2];

            GLFW.glfwSetCursorPosCallback(window, (win, cx, cy) -> {
                cursor[0] = cx;
                cursor[1] = cy;
                int[] p = toLogical(win, cx, cy);
                root.handleMove(p[0], p[1]);
                Component.handleDrag(p[0], p[1]);
            });

            GLFW.glfwSetMouseButtonCallback(window, (win, button, action, mods) -> {
                int[] p = toLogical(win, cursor[0], cursor[1]);
                if (action == GLFW.GLFW_PRESS) {
                    Component.clearFocus();
                    root.handleClick(p[0], p[1], button);
                } else if (action == GLFW.GLFW_RELEASE) {
                    Component.handleRelease(p[0], p[1]);
                }
            });

            GLFW.glfwSetScrollCallback(window, (win, dx, dy) -> {
                int[] p = toLogical(win, cursor[0], cursor[1]);
                root.handleScroll(p[0], p[1], dx, dy);
            });

            GLFW.glfwSetKeyCallback(window, (win, key, scancode, action, mods) -> Component.handleKey(key, action, mods));

            GLFW.glfwSetCharCallback(window, (win, cp) -> Component.handleChar(cp));

            double last = GLFW.glfwGetTime();
            double statTime = 0;
            int statFrames = 0;
            int fps = 0;

            while (!GLFW.glfwWindowShouldClose(window)) {
                int[] w = new int[1], h = new int[1];
                GLFW.glfwGetFramebufferSize(window, w, h);

                if (w[0] == 0 || h[0] == 0) {
                    GLFW.glfwPollEvents();
                    continue;
                }

                float[] sx = new float[1], sy = new float[1];
                GLFW.glfwGetWindowContentScale(window, sx, sy);

                backend.beginFrame(w[0], h[0], sx[0]);
                Canvas canvas = backend.getCanvas();
                canvas.clear(Themes.get().background().getColor().getPacked());

                double now = GLFW.glfwGetTime();
                float dt = (float) (now - last);
                last = now;
                long t0 = System.nanoTime();
                root.update(dt);

                Painter painter = new Painter(canvas);
                root.render(painter);
                painter.flushDeferred();

                float cpuMs = (System.nanoTime() - t0) / 1_000_000f;
                statTime += dt;
                statFrames++;
                if (statTime >= 0.5) {
                    fps = (int) (statFrames / statTime);
                    statTime = 0;
                    statFrames = 0;
                }

                if (showStats[0]) {
                    String[] lines = {
                            fps + " FPS",
                            String.format(Locale.ROOT, "Frame: %.2f ms", dt * 1000f),
                            String.format(Locale.ROOT, "CPU: %.2f ms", cpuMs),
                            w[0] + "x" + h[0] + " @" + sx[0] + "x"
                    };
                    float ts = 14f;
                    float lh = painter.textHeight(ts) + 2;
                    int boxW = 0;
                    for (String line : lines) boxW = Math.max(boxW, (int) painter.textWidth(line, ts));
                    painter.fill(4, 4, 4 + boxW + 12, 4 + (int) (lh * lines.length) + 8, new Color(0, 0, 0, 150));
                    for (int i = 0; i < lines.length; i++) painter.drawString(lines[i], 10, 8 + i * lh, ts, Color.WHITE);
                }

                backend.endFrame();
                GLFW.glfwSwapBuffers(window);
                GLFW.glfwPollEvents();
            }
        } finally {
            Fonts.close();
            if (backend != null) backend.close();
            if (window != 0) GLFW.glfwDestroyWindow(window);
            GLFW.glfwTerminate();
        }
    }

    static int[] toLogical(long win, double cx, double cy) {
        int[] winW = new int[1], winH = new int[1];
        int[] fbW = new int[1], fbH = new int[1];
        float[] sx = new float[1], sy = new float[1];
        GLFW.glfwGetWindowSize(win, winW, winH);
        GLFW.glfwGetFramebufferSize(win, fbW, fbH);
        GLFW.glfwGetWindowContentScale(win, sx, sy);
        int mx = (int) (cx * fbW[0] / winW[0] / sx[0]);
        int my = (int) (cy * fbH[0] / winH[0] / sy[0]);
        return new int[]{mx, my};
    }
}