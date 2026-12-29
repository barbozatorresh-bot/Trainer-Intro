package trainerintro;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;

/** Fondos de la franja VS. */
final class Backgrounds {
    static final String[] NAMES = {"Clásico", "Rayo", "Llamas", "Océano", "Galaxia", "Bosque", "Campeón", "Hielo"};
    static final int COUNT = NAMES.length;
    // color del borde y del centro de cada franja
    private static final int[][] COLORS = {
        {0x0046AA, 0x00B4FA}, {0x1C0A3C, 0x6A2FB0}, {0x3A0500, 0xC8300A}, {0x01303F, 0x0FA3B1},
        {0x05051C, 0x2B2170}, {0x0B2E12, 0x3C8C3A}, {0x141008, 0x5C4510}, {0x4A7FB5, 0xBFE9FF}
    };

    /** Dibuja entre x0 y x1. mirrored = lado derecho; zig = borde en zigzag. */
    static void draw(DrawContext ctx, int style, int x0, int x1, int top, int bottom,
                     boolean mirrored, boolean zig, float t) {
        int w = x1 - x0, h = bottom - top;
        if (w <= 0 || h <= 0) return;
        int edge = COLORS[style][0], center = COLORS[style][1];
        if (style == 0 && mirrored) { edge = 0x6E1400; center = 0xFF5A08; }
        int teeth = zig ? (int) (w * 0.14f) : 0;
        for (int y = top; y < bottom; y += 2) {
            float f = (y - top) / (float) h;
            int color = 0xFF000000 | mix(edge, center, 1 - Math.abs(f - 0.5f) * 2);
            int z = (int) (Math.abs((f * 3) % 1 - 0.5f) * teeth);
            int a = mirrored ? x0 + z : x0;
            int b = mirrored ? x1 : x1 - teeth + z;
            ctx.fill(a, y, b, Math.min(y + 2, bottom), color);
        }
        int left = mirrored ? x0 + teeth / 2 : x0;
        int right = mirrored ? x1 : x1 - teeth / 2;
        int rw = Math.max(1, right - left);
        int dir = mirrored ? -1 : 1;
        for (int i = 0; i < 26; i++) {
            float r1 = frac(i * 0.6180339f), r2 = frac(i * 0.7548777f), speed = 0.5f + frac(i * 0.5698403f);
            int x = left + (int) (frac(r1 + dir * t * speed * 0.9f) * rw);
            int y = top + (int) (r2 * h);
            switch (style) {
                case 0 -> rect(ctx, x, y, rw / 8 + i % 9, 1, mirrored ? 0xBBFFE080 : 0xBBE0FFFF, left, right, top, bottom);
                case 1 -> { // rayos que parpadean
                    if (i < 5 && ((int) (t * 9) + i) % 3 != 0) {
                        int bx = left + (int) (frac(r1 + (int) (t * 6) * 0.37f) * rw);
                        for (int s = 0; s < 8; s++) {
                            bx += (s % 2 == 0 ? 6 : -3) * dir;
                            rect(ctx, bx, top + s * h / 8, 3, h / 8 + 1, 0xFFFFE640, left, right, top, bottom);
                        }
                    } else rect(ctx, x, y, 8, 1, 0x88FFF59A, left, right, top, bottom);
                }
                case 2 -> { // brasas que suben
                    float up = frac(r2 + t * speed * 0.8f);
                    int size = 2 + (int) ((1 - up) * 7);
                    int ex = left + (int) (r1 * rw) + (int) (MathHelper.sin(t * 5 + i) * 4);
                    rect(ctx, ex, bottom - (int) (up * h), size, size, up < 0.5f ? 0xDDFFC02A : 0x99FF6A10, left, right, top, bottom);
                }
                case 3 -> { // olas y burbujas
                    if (i < 4) {
                        for (int px = left; px < right; px += 4) {
                            int wy = top + (i + 1) * h / 5 + (int) (MathHelper.sin(px * 0.07f + t * 4 * dir + i) * 5);
                            rect(ctx, px, wy, 4, 2, 0x88BFF6FF, left, right, top, bottom);
                        }
                    } else {
                        int by = bottom - (int) (frac(r2 + t * speed * 0.4f) * h);
                        rect(ctx, left + (int) (r1 * rw), by, 2 + i % 3, 2 + i % 3, 0x99FFFFFF, left, right, top, bottom);
                    }
                }
                case 4 -> { // estrellas y fugaces
                    int alpha = 80 + (int) (170 * Math.abs(MathHelper.sin(t * 3 + i)));
                    rect(ctx, left + (int) (r1 * rw), y, 1 + i % 2, 1 + i % 2, (alpha << 24) | 0xFFFFFF, left, right, top, bottom);
                    if (i < 3) for (int s = 0; s < 12; s++)
                        rect(ctx, x - s * 3 * dir, y + (int) (frac(t * speed) * 20) - s, 3, 1, ((220 - s * 18) << 24) | 0xC9B8FF, left, right, top, bottom);
                }
                case 5 -> { // hojas
                    int ly = top + (int) (frac(r2 + t * speed * 0.35f) * h);
                    int lx = x + (int) (MathHelper.sin(t * 4 + i) * 6);
                    rect(ctx, lx, ly, 5, 3, i % 2 == 0 ? 0xFF9BE15D : 0xFF5FBF3F, left, right, top, bottom);
                    rect(ctx, lx + 2, ly + 3, 3, 2, 0xFF3E8E2E, left, right, top, bottom);
                }
                case 6 -> { // franjas diagonales doradas y destellos
                    if (i < 9) {
                        int base = left + (int) (frac(i / 9f + dir * t * 0.25f) * rw);
                        for (int s = 0; s < h; s += 3)
                            rect(ctx, base - s / 2 * dir, top + s, 7, 3, 0x44FFD45A, left, right, top, bottom);
                    } else if (((int) (t * 7) + i) % 4 == 0) {
                        int sx = left + (int) (r1 * rw);
                        rect(ctx, sx - 3, y, 7, 1, 0xFFFFF2B0, left, right, top, bottom);
                        rect(ctx, sx, y - 3, 1, 7, 0xFFFFF2B0, left, right, top, bottom);
                    }
                }
                default -> { // nieve
                    int sy = top + (int) (frac(r2 + t * speed * 0.45f) * h);
                    rect(ctx, x, sy, 2 + i % 2, 2 + i % 2, 0xEEFFFFFF, left, right, top, bottom);
                }
            }
        }
    }

    private static void rect(DrawContext ctx, int x, int y, int w, int h, int color,
                             int left, int right, int top, int bottom) {
        int a = Math.max(x, left), b = Math.min(x + w, right);
        int c = Math.max(y, top), d = Math.min(y + h, bottom);
        if (a < b && c < d) ctx.fill(a, c, b, d, color);
    }

    private static float frac(float v) { return v - MathHelper.floor(v); }

    private static int mix(int a, int b, float p) {
        int r = (int) MathHelper.lerp(p, (a >> 16) & 255, (b >> 16) & 255);
        int g = (int) MathHelper.lerp(p, (a >> 8) & 255, (b >> 8) & 255);
        int bl = (int) MathHelper.lerp(p, a & 255, b & 255);
        return r << 16 | g << 8 | bl;
    }
}
