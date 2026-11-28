package com.example.visualhud;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

public class VisualScreen extends Screen {
    private static final int W = 320, ROW = 26, SLIDER_ROW = 30, HEADER = 52;
    private static final int WHITE = 0xFFFFFFFF, DIM = 0xFF8A90A2;

    private int px, py, h;
    private int activeSlider = -1; // 0 = opacity, 1 = hue

    public VisualScreen() {
        super(Text.literal("Visual HUD"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        HudConfig.save();
        super.close();
    }

    private void layout() {
        int n = HudConfig.NAMES.length;
        h = HEADER + n * ROW + 8 + 2 * SLIDER_ROW + 8 + 20 + 12;
        px = (width - W) / 2;
        py = (height - h) / 2;
    }

    private int accent(int a) {
        return (a << 24) | HudConfig.accent();
    }

    // ---------- geometry helpers ----------
    private int rowY(int i) { return py + HEADER + i * ROW; }
    private int sliderY(int i) { return py + HEADER + HudConfig.NAMES.length * ROW + 8 + i * SLIDER_ROW; }
    private int resetY() { return sliderY(2) + 8; }
    private int trackX() { return px + 16; }
    private int trackW() { return W - 32; }

    // ---------- rendering ----------
    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        layout();
        ctx.fill(0, 0, width, height, 0x99050710);

        // panel
        ctx.fill(px, py, px + W, py + h, 0xEE0B0D16);
        ctx.fill(px, py, px + W, py + 1, 0x33FFFFFF);
        ctx.fill(px, py, px + 2, py + h, accent(0xFF));

        // header
        ctx.drawText(textRenderer, "Visual HUD", px + 16, py + 14, WHITE, true);
        ctx.drawText(textRenderer, "Overlay toggles & style. Visuals only.", px + 16, py + 28, DIM, false);
        ctx.fill(px + 16, py + HEADER - 6, px + W - 16, py + HEADER - 5, 0x22FFFFFF);

        // toggles
        for (int i = 0; i < HudConfig.NAMES.length; i++) {
            int y = rowY(i);
            boolean hover = mx >= px + 8 && mx < px + W - 8 && my >= y && my < y + ROW;
            if (hover) ctx.fill(px + 8, y, px + W - 8, y + ROW - 2, 0x14FFFFFF);
            ctx.drawText(textRenderer, HudConfig.NAMES[i], px + 16, y + 3, WHITE, true);
            ctx.drawText(textRenderer, HudConfig.DESCS[i], px + 16, y + 13, DIM, false);
            drawSwitch(ctx, px + W - 16 - 26, y + 5, HudConfig.enabled[i]);
        }

        // sliders
        drawSlider(ctx, 0, "Background opacity", HudConfig.opacity, false);
        drawSlider(ctx, 1, "Accent colour", HudConfig.hue, true);

        // reset button
        int ry = resetY();
        boolean rh = mx >= px + 16 && mx < px + 116 && my >= ry && my < ry + 20;
        ctx.fill(px + 16, ry, px + 116, ry + 20, rh ? 0x33FFFFFF : 0x1AFFFFFF);
        ctx.drawText(textRenderer, "Reset to defaults", px + 16 + (100 - textRenderer.getWidth("Reset to defaults")) / 2,
                ry + 6, WHITE, true);
        String esc = "Esc to close";
        ctx.drawText(textRenderer, esc, px + W - 16 - textRenderer.getWidth(esc), ry + 6, DIM, false);
    }

    private void drawSwitch(DrawContext ctx, int x, int y, boolean on) {
        ctx.fill(x, y, x + 26, y + 12, on ? accent(0xFF) : 0xFF2A2E3C);
        int kx = on ? x + 15 : x + 1;
        ctx.fill(kx, y + 1, kx + 10, y + 11, 0xFFFFFFFF);
    }

    private void drawSlider(DrawContext ctx, int i, String label, float value, boolean rainbow) {
        int y = sliderY(i);
        ctx.drawText(textRenderer, label, px + 16, y + 2, WHITE, true);
        String pct = rainbow ? "" : Math.round(value * 100) + "%";
        ctx.drawText(textRenderer, pct, px + W - 16 - textRenderer.getWidth(pct), y + 2, DIM, false);

        int tx = trackX(), tw = trackW(), ty = y + 16;
        if (rainbow) {
            int segs = 40;
            for (int s = 0; s < segs; s++) {
                int c = 0xFF000000 | (MathHelper.hsvToRgb(s / (float) segs, 0.65f, 1f) & 0xFFFFFF);
                ctx.fill(tx + s * tw / segs, ty, tx + (s + 1) * tw / segs, ty + 4, c);
            }
        } else {
            ctx.fill(tx, ty, tx + tw, ty + 4, 0xFF2A2E3C);
            ctx.fill(tx, ty, tx + (int) (tw * value), ty + 4, accent(0xFF));
        }
        int kx = tx + (int) (tw * value);
        ctx.fill(kx - 3, ty - 3, kx + 3, ty + 7, 0xFFFFFFFF);
    }

    // ---------- input ----------
    private void setSlider(int which, double mouseX) {
        float v = (float) MathHelper.clamp((mouseX - trackX()) / trackW(), 0.0, 1.0);
        if (which == 0) HudConfig.opacity = v;
        else if (which == 1) HudConfig.hue = v;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return super.mouseClicked(click, doubled);
        double mx = click.x(), my = click.y();
        layout();

        for (int i = 0; i < HudConfig.NAMES.length; i++) {
            int y = rowY(i);
            if (mx >= px + 8 && mx < px + W - 8 && my >= y && my < y + ROW - 2) {
                HudConfig.enabled[i] = !HudConfig.enabled[i];
                return true;
            }
        }
        for (int i = 0; i < 2; i++) {
            int y = sliderY(i) + 10;
            if (mx >= trackX() - 4 && mx <= trackX() + trackW() + 4 && my >= y && my <= y + 18) {
                activeSlider = i;
                setSlider(i, mx);
                return true;
            }
        }
        int ry = resetY();
        if (mx >= px + 16 && mx < px + 116 && my >= ry && my < ry + 20) {
            HudConfig.reset();
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (activeSlider >= 0) {
            setSlider(activeSlider, click.x());
            return true;
        }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (activeSlider >= 0) {
            activeSlider = -1;
            HudConfig.save();
            return true;
        }
        return super.mouseReleased(click);
    }
}
