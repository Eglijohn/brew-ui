package me.egli.brewui;

import io.github.humbleui.skija.*;
import me.egli.brewui.component.components.CTestBox;
import me.egli.brewui.font.Fonts;
import me.egli.brewui.skija.Painter;
import me.egli.brewui.skija.backend.Backend;
import me.egli.brewui.skija.backend.GLBackend;
import me.egli.brewui.util.color.Color;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.opengl.GL;

public class Main {
    static void main(String[] args) {
        GLFWErrorCallback.createPrint(System.err).set();
        if (!GLFW.glfwInit()) throw new RuntimeException("Failed to init GLFW");

        long window = 0;
        Backend backend = null;

        try {
            GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR, 3);
            GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR, 3);
            GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE, GLFW.GLFW_OPENGL_CORE_PROFILE);
            GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_FORWARD_COMPAT, GLFW.GLFW_TRUE);

            window = GLFW.glfwCreateWindow(960, 540, "Brew UI Demo", 0, 0);
            if (window == 0) throw new RuntimeException("Failed to create window");

            GLFW.glfwMakeContextCurrent(window);
            GLFW.glfwSwapInterval(1);
            GL.createCapabilities();

            backend = new GLBackend();
            // Fonts.loadAndSet("/fonts/pixelation.ttf");

            CTestBox outer = new CTestBox(Color.GRAY);
            outer.setBounds(50, 50, 300, 200);
            CTestBox inner = new CTestBox(Color.RED);
            inner.setBounds(10, 10, 100, 100);
            outer.add(inner);

            double[] cursor = new double[2];

            GLFW.glfwSetCursorPosCallback(window, (win, cx, cy) -> {
                cursor[0] = cx;
                cursor[1] = cy;
                int[] p = toLogical(win, cx, cy);
                outer.handleMove(p[0], p[1]);
            });

            GLFW.glfwSetMouseButtonCallback(window, (win, button, action, mods) -> {
                if (action != GLFW.GLFW_PRESS) return;
                int[] p = toLogical(win, cursor[0], cursor[1]);
                outer.handleClick(p[0], p[1], button);
            });

            GLFW.glfwSetKeyCallback(window, (win, key, scancode, action, mods) -> {
                if (action != GLFW.GLFW_PRESS) return;
                if (key == GLFW.GLFW_KEY_F3) Debug.bounds = !Debug.bounds;
                if (key == GLFW.GLFW_KEY_F4) Debug.pointer = !Debug.pointer;
                if (key == GLFW.GLFW_KEY_F5) Debug.stats = !Debug.stats;
            });

            double last = GLFW.glfwGetTime();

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
                canvas.clear(0xFFFFFFFF);

                double now = GLFW.glfwGetTime();
                float dt = (float) (now - last);
                last = now;
                long t0 = System.nanoTime();
                outer.update(dt);

                Painter painter = new Painter(canvas);
                outer.render(painter);
                painter.flushDeferred();
                if (Debug.pointer) {
                    int[] c = toLogical(window, cursor[0], cursor[1]);
                    Debug.drawPointer(painter, c[0], c[1]);
                }

                if (Debug.stats) Debug.drawStats(painter, (int) (w[0] / sx[0]), (int) (h[0] / sx[0]), sx[0]);
                backend.endFrame();
                Debug.record(dt, (System.nanoTime() - t0) / 1e9f);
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