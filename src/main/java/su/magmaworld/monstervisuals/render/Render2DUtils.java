package su.magmaworld.monstervisuals.render;

import net.minecraft.client.gui.DrawContext;

public final class Render2DUtils {
    private Render2DUtils() {}

    public static void fillRoundedRect(DrawContext ctx, int x, int y, int width, int height, int radius, int color) {
        if (width <= 0 || height <= 0) return;
        int r = Math.min(radius, Math.min(width, height) / 2);
        if (r <= 0) {
            ctx.fill(x, y, x + width, y + height, color);
            return;
        }
        ctx.fill(x + r, y, x + width - r, y + height, color);
        ctx.fill(x, y + r, x + r, y + height - r, color);
        ctx.fill(x + width - r, y + r, x + width, y + height - r, color);

        for (int dy = 0; dy < r; dy++) {
            double dist = Math.sqrt(r * r - Math.pow(r - dy - 0.5, 2));
            int inset = Math.max(0, r - (int) Math.ceil(dist));
            ctx.fill(x + inset, y + dy, x + r, y + dy + 1, color);
            ctx.fill(x + width - r, y + dy, x + width - inset, y + dy + 1, color);
            ctx.fill(x + inset, y + height - dy - 1, x + r, y + height - dy, color);
            ctx.fill(x + width - r, y + height - dy - 1, x + width - inset, y + height - dy, color);
        }
    }
}
