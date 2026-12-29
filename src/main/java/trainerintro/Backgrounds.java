package trainerintro;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** Cinco presentaciones con composiciones distintas. */
final class Backgrounds {
    static final String[] NAMES = {"Teselia (clásico)", "Galar (completo)", "Hoenn (franjas)", "Alola (anillos)", "Sinnoh (estallido)"};
    static final int COUNT = NAMES.length;

    /** Dónde va cada entrenador y el VS, en fracciones de la pantalla. */
    record Layout(float lx, float ly, float rx, float ry, float scale, float cutBottom,
                  float vsY, float nameLx, float nameLy, float nameRx, float nameRy) {}

    static Layout layout(int style) {
        return switch (style) {
            case 1 -> new Layout(.25f, .44f, .75f, .44f, .50f, .875f, .76f, .25f, .91f, .75f, .91f);
            case 2 -> new Layout(.24f, .19f, .76f, .63f, .19f, 1f, .46f, .66f, .27f, .34f, .71f);
            case 3 -> new Layout(.22f, .37f, .78f, .37f, .32f, 1f, .46f, .22f, .89f, .78f, .89f);
            case 4 -> new Layout(.22f, .39f, .78f, .39f, .29f, 1f, .72f, .22f, .86f, .78f, .86f);
            default -> new Layout(.23f, .34f, .77f, .34f, .27f, 1f, .68f, .23f, .77f, .77f, .77f);
        };
    }

    /** in = entrada (0..1), out = salida (0..1). */
    static void draw(DrawContext ctx, int style, int w, int h, float t, float in, float out) {
        int lx = (int) (-w * (1 - in) - w * out), rx = -lx;
        int dim = (int) (170 * in * (1 - out)) << 24;
        switch (style) {
            case 1 -> { // pantalla completa, división diagonal
                for (int y = 0; y < h; y += 2) {
                    float f = y / (float) h;
                    float glow = Math.max(0, 1 - Math.abs(f - 0.5f) * 3.2f);
                    int split = (int) (w * (0.5f + (0.5f - f) * 0.1f));
                    ctx.fill(lx, y, lx + split - 2, y + 2, mix(0x1F6FE5, 0xF4FDFF, glow));
                    ctx.fill(rx + split + 2, y, rx + w, y + 2, mix(0xEE2F78, 0xFFF4FA, glow));
                }
                streaks(ctx, w, h / 8, h * 7 / 8, t, lx, rx, 46);
                int bar = (int) (h * 0.125f * in * (1 - out));
                ctx.fill(0, 0, w, bar, 0xFF000000);
                ctx.fill(0, h - bar, w, h, 0xFF000000);
            }
            case 2 -> { // dos franjas que entran por lados opuestos
                ctx.fill(0, 0, w, h, dim);
                band(ctx, lx, w, (int) (h * .09f), (int) (h * .48f), 0x0858C8, 0x35D0FF, t, 1);
                band(ctx, rx, w, (int) (h * .53f), (int) (h * .92f), 0x9A1500, 0xFF7A18, t, -1);
            }
            case 3 -> { // dos mitades con anillos que se expanden
                ctx.fill(lx, 0, lx + w / 2, h, 0xFF0B4FA8);
                ctx.fill(rx + w / 2, 0, rx + w, h, 0xFFA81C10);
                for (int i = 0; i < 5; i++) {
                    float p = frac(t * 0.6f + i / 5f);
                    int alpha = (int) (200 * (1 - p)) << 24;
                    ring(ctx, lx + (int) (w * .22f), (int) (h * .5f), (int) (p * w * .3f), alpha | 0x8FE9FF);
                    ring(ctx, rx + (int) (w * .78f), (int) (h * .5f), (int) (p * w * .3f), alpha | 0xFFD070);
                }
                ctx.fill(w / 2 - 3, (int) (h * out), w / 2 + 3, (int) (h * in), 0xFFFFFFFF);
            }
            case 4 -> { // rayos que giran desde el centro
                ctx.fill(lx, 0, lx + w / 2, h, 0xFF10306E);
                ctx.fill(rx + w / 2, 0, rx + w, h, 0xFF6E1E10);
                var m = ctx.getMatrices();
                int len = (int) (Math.max(w, h) * in * (1 - out));
                for (int i = 0; i < 24; i++) {
                    float angle = i * MathHelper.TAU / 24 + t * 0.5f;
                    m.push();
                    m.translate(w / 2f, h / 2f, 0);
                    m.multiply(RotationAxis.POSITIVE_Z.rotation(angle));
                    int color = MathHelper.cos(angle) < 0 ? 0x6630C8FF : 0x66FFA020;
                    ctx.fill(0, -h / 60, len, h / 60, color);
                    ctx.fill(len / 3, -h / 30, len, h / 30, color);
                    m.pop();
                }
            }
            default -> { // franja central sobre fondo opaco translúcido
                ctx.fill(0, 0, w, h, dim);
                int top = (int) (h * .18f), bottom = (int) (h * .72f), mid = w / 2;
                for (int y = top; y < bottom; y += 2) {
                    float f = (y - top) / (float) (bottom - top);
                    float glow = 1 - Math.abs(f - 0.5f) * 2;
                    int zig = (int) (Math.abs((f * 3) % 1 - 0.5f) * w * 0.07f);
                    int cut = mid - (int) (w * 0.02f) + zig;
                    ctx.fill(lx, y, lx + cut, y + 2, mix(0x0046AA, 0x00B4FA, glow));
                    ctx.fill(rx + cut, y, rx + w, y + 2, mix(0x6E1400, 0xFF5A08, glow));
                }
                streaks(ctx, w, top, bottom, t, lx, rx, 18);
                ctx.fill(lx, top - 4, rx + w, top, 0xFFFFFFFF);
                ctx.fill(lx, bottom, rx + w, bottom + 4, 0xFFFFFFFF);
            }
        }
    }

    private static void band(DrawContext ctx, int x, int w, int top, int bottom, int edge, int center, float t, int dir) {
        for (int y = top; y < bottom; y += 2) {
            float f = (y - top) / (float) (bottom - top);
            ctx.fill(x, y, x + w, y + 2, mix(edge, center, 1 - Math.abs(f - 0.5f) * 2));
        }
        for (int i = 0; i < 22; i++) {
            int y = top + 3 + (i * 29) % Math.max(1, bottom - top - 6);
            int len = w / 12 + (i * 17) % (w / 9 + 1);
            float p = frac(dir * t * (0.8f + (i % 4) * 0.3f) + i * 0.618f);
            int px = x + (int) (p * (w + len)) - len;
            ctx.fill(Math.max(px, x), y, Math.min(px + len, x + w), y + 1 + i % 2, 0xAAFFFFFF);
        }
        ctx.fill(x, top - 3, x + w, top, 0xFFFFFFFF);
        ctx.fill(x, bottom, x + w, bottom + 3, 0xFFFFFFFF);
    }

    private static void streaks(DrawContext ctx, int w, int top, int bottom, float t, int lx, int rx, int count) {
        for (int i = 0; i < count; i++) {
            int y = top + 3 + (i * 37) % Math.max(1, bottom - top - 6);
            int len = w / 14 + (i * 13) % (w / 10 + 1);
            int x = (int) ((t * w * (0.9f + (i % 4) * 0.25f) + i * 97) % (w / 2 + len)) - len;
            int a = Math.max(x, 0), b = Math.min(x + len, w / 2);
            if (a >= b) continue;
            ctx.fill(lx + a, y, lx + b, y + 1, 0xBBE8FFFF);
            ctx.fill(rx + w - b, y, rx + w - a, y + 1, 0xBBFFF0E0);
        }
    }

    private static void ring(DrawContext ctx, int cx, int cy, int r, int color) {
        for (int i = 0; i < 90; i++) {
            float a = i * MathHelper.TAU / 90;
            int x = cx + (int) (MathHelper.cos(a) * r), y = cy + (int) (MathHelper.sin(a) * r);
            ctx.fill(x, y, x + 3, y + 3, color);
        }
    }

    private static float frac(float v) { return v - MathHelper.floor(v); }

    private static int mix(int a, int b, float p) {
        int r = (int) MathHelper.lerp(p, (a >> 16) & 255, (b >> 16) & 255);
        int g = (int) MathHelper.lerp(p, (a >> 8) & 255, (b >> 8) & 255);
        int bl = (int) MathHelper.lerp(p, a & 255, b & 255);
        return 0xFF000000 | r << 16 | g << 8 | bl;
    }
}
