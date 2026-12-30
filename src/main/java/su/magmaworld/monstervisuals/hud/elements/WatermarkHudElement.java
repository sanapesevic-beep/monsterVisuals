package su.magmaworld.monstervisuals.hud.elements;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import su.magmaworld.monstervisuals.hud.HudElement;
import su.magmaworld.monstervisuals.render.Render2DUtils;

public class WatermarkHudElement extends HudElement {
    public WatermarkHudElement(float x, float y, boolean enabled) {
        super("watermark", x, y, enabled);
    }

    @Override
    public void render(DrawContext context, MinecraftClient client, float tickDelta, int accentColor, int bgColor, int textColor) {
        String user = client.getSession() != null ? client.getSession().getUsername() : "Player";
        int fps = client.getCurrentFps();
        String text = "MonsterVisuals | " + user + " | " + fps + " FPS";
        int w = client.textRenderer.getWidth(text) + 14;
        int h = 18;
        setBounds(w, h);

        Render2DUtils.fillRoundedRect(context, 0, 0, w, h, 5, bgColor);
        context.fill(0, 0, w, 2, accentColor);
        context.drawText(client.textRenderer, text, 7, 5, textColor, false);
    }
}
