package su.magmaworld.monstervisuals.hud.elements;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import su.magmaworld.monstervisuals.hud.CpsTracker;
import su.magmaworld.monstervisuals.hud.HudElement;
import su.magmaworld.monstervisuals.render.Render2DUtils;

public class KeyStrokesHudElement extends HudElement {
    public KeyStrokesHudElement(float x, float y, boolean enabled) {
        super("key_strokes", x, y, enabled);
    }

    @Override
    public void render(DrawContext context, MinecraftClient client, float tickDelta, int accentColor, int bgColor, int textColor) {
        if (client.options == null) return;

        int keySize = 22;
        int gap = 3;
        int totalW = keySize * 3 + gap * 2;
        int totalH = keySize * 3 + gap * 2;
        setBounds(totalW, totalH);

        drawKey(context, client, keySize + gap, 0, keySize, keySize, "W", client.options.forwardKey.isPressed(), accentColor, bgColor, textColor);
        drawKey(context, client, 0, keySize + gap, keySize, keySize, "A", client.options.leftKey.isPressed(), accentColor, bgColor, textColor);
        drawKey(context, client, keySize + gap, keySize + gap, keySize, keySize, "S", client.options.backKey.isPressed(), accentColor, bgColor, textColor);
        drawKey(context, client, (keySize + gap) * 2, keySize + gap, keySize, keySize, "D", client.options.rightKey.isPressed(), accentColor, bgColor, textColor);

        int halfW = (totalW - gap) / 2;
        int row3Y = (keySize + gap) * 2;
        drawKey(context, client, 0, row3Y, halfW, keySize, "LMB " + CpsTracker.getCps(), client.options.attackKey.isPressed(), accentColor, bgColor, textColor);
        drawKey(context, client, halfW + gap, row3Y, halfW, keySize, "RMB", client.options.useKey.isPressed(), accentColor, bgColor, textColor);
    }

    private void drawKey(DrawContext ctx, MinecraftClient client, int x, int y, int w, int h,
                           String label, boolean pressed, int accent, int bg, int fg) {
        Render2DUtils.fillRoundedRect(ctx, x, y, w, h, 4, pressed ? accent : bg);
        int tx = x + Math.max(2, (w - client.textRenderer.getWidth(label)) / 2);
        int ty = y + (h - 8) / 2;
        ctx.drawText(client.textRenderer, label, tx, ty, pressed ? 0xFFFFFFFF : fg, false);
    }
}
