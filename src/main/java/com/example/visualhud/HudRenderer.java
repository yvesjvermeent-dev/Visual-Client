package com.example.visualhud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class HudRenderer {
    private static final int KEY = 24, GAP = 2;
    private static final int WHITE = 0xFFFFFFFF, DIM = 0xFFB8BCC8;

    private static final ArrayDeque<Long> leftClicks = new ArrayDeque<>();
    private static final ArrayDeque<Long> rightClicks = new ArrayDeque<>();
    private static boolean leftDown, rightDown;

    private HudRenderer() {}

    /** Polls the mouse each frame; counts rising edges as clicks (only while no screen is open). */
    private static void pollClicks(MinecraftClient mc) {
        long win = mc.getWindow().getHandle();
        boolean l = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean r = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        long now = System.currentTimeMillis();
        if (mc.currentScreen == null) {
            if (l && !leftDown) leftClicks.add(now);
            if (r && !rightDown) rightClicks.add(now);
        }
        leftDown = l;
        rightDown = r;
        while (!leftClicks.isEmpty() && now - leftClicks.peek() > 1000) leftClicks.poll();
        while (!rightClicks.isEmpty() && now - rightClicks.peek() > 1000) rightClicks.poll();
    }

    private static int bg() {
        return ((int) (HudConfig.opacity * 255) << 24) | 0x0C0E16;
    }

    private static int accentA(int alpha) {
        return (alpha << 24) | HudConfig.accent();
    }

    public static void render(DrawContext ctx, RenderTickCounter tick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        pollClicks(mc);

        TextRenderer tr = mc.textRenderer;
        int w = ctx.getScaledWindowWidth();
        int h = ctx.getScaledWindowHeight();

        if (HudConfig.enabled[HudConfig.KEYS]) drawKeystrokes(ctx, tr, mc, w, h);
        drawInfo(ctx, tr, mc);
        if (HudConfig.enabled[HudConfig.LIST]) drawModuleList(ctx, tr, w);
    }

    private static void drawKeystrokes(DrawContext ctx, TextRenderer tr, MinecraftClient mc, int w, int h) {
        int total = KEY * 3 + GAP * 2;
        int x = w - total - 8;
        int y = h - (KEY * 2 + 26 + GAP * 2) - 10;

        box(ctx, tr, x + KEY + GAP, y, KEY, KEY, "W", null, mc.options.forwardKey.isPressed());
        y += KEY + GAP;
        box(ctx, tr, x, y, KEY, KEY, "A", null, mc.options.leftKey.isPressed());
        box(ctx, tr, x + KEY + GAP, y, KEY, KEY, "S", null, mc.options.backKey.isPressed());
        box(ctx, tr, x + (KEY + GAP) * 2, y, KEY, KEY, "D", null, mc.options.rightKey.isPressed());
        y += KEY + GAP;

        int mw = (total - GAP) / 2;
        boolean showCps = HudConfig.enabled[HudConfig.CPS];
        box(ctx, tr, x, y, mw, 26, "LMB", showCps ? leftClicks.size() + " CPS" : null, leftDown);
        box(ctx, tr, x + mw + GAP, y, mw, 26, "RMB", showCps ? rightClicks.size() + " CPS" : null, rightDown);
    }

    private static void box(DrawContext ctx, TextRenderer tr, int x, int y, int w, int h,
                            String label, String sub, boolean pressed) {
        ctx.fill(x, y, x + w, y + h, pressed ? accentA(0xB0) : bg());
        // thin top highlight for a glassy edge
        ctx.fill(x, y, x + w, y + 1, pressed ? accentA(0xFF) : 0x22FFFFFF);
        int cx = x + w / 2;
        if (sub == null) {
            ctx.drawText(tr, label, cx - tr.getWidth(label) / 2, y + (h - 8) / 2, WHITE, true);
        } else {
            ctx.drawText(tr, label, cx - tr.getWidth(label) / 2, y + 4, WHITE, true);
            ctx.drawText(tr, sub, cx - tr.getWidth(sub) / 2, y + 15, DIM, true);
        }
    }

    private static void drawInfo(DrawContext ctx, TextRenderer tr, MinecraftClient mc) {
        List<String> lines = new ArrayList<>();
        if (HudConfig.enabled[HudConfig.FPS]) lines.add("FPS  " + mc.getCurrentFps());
        if (HudConfig.enabled[HudConfig.COORDS]) {
            lines.add(String.format("XYZ  %.0f  %.0f  %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ()));
        }
        if (lines.isEmpty()) return;

        int maxW = 0;
        for (String s : lines) maxW = Math.max(maxW, tr.getWidth(s));
        int x = 6, y = 6, pad = 4, lh = 11;
        int boxH = lines.size() * lh + pad * 2 - 2;
        ctx.fill(x, y, x + maxW + pad * 2 + 2, y + boxH, bg());
        ctx.fill(x, y, x + 2, y + boxH, accentA(0xFF));
        int ty = y + pad;
        for (String s : lines) {
            ctx.drawText(tr, s, x + pad + 2, ty, WHITE, true);
            ty += lh;
        }
    }

    private static void drawModuleList(DrawContext ctx, TextRenderer tr, int w) {
        List<String> names = new ArrayList<>();
        for (int i = 0; i < HudConfig.NAMES.length; i++) {
            if (i != HudConfig.LIST && HudConfig.enabled[i]) names.add(HudConfig.NAMES[i]);
        }
        names.sort(Comparator.comparingInt((String s) -> tr.getWidth(s)).reversed());
        int y = 6;
        for (String s : names) {
            int sw = tr.getWidth(s);
            int x2 = w - 6;
            ctx.fill(x2 - sw - 8, y, x2, y + 11, bg());
            ctx.fill(x2 - 2, y, x2, y + 11, accentA(0xFF));
            ctx.drawText(tr, s, x2 - sw - 5, y + 2, WHITE, true);
            y += 11;
        }
    }
}
