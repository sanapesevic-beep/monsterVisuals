package su.magmaworld.monstervisuals.hud.elements;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import su.magmaworld.monstervisuals.hud.HudElement;
import su.magmaworld.monstervisuals.render.Render2DUtils;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class DynamicIslandHudElement extends HudElement {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm");

    public DynamicIslandHudElement(float x, float y, boolean enabled) {
        super("dynamic_island", x, y, enabled);
    }

    @Override
    public void render(DrawContext context, MinecraftClient client, float tickDelta, int accentColor, int bgColor, int textColor) {
        String time = LocalTime.now().format(FMT);
        int fps = client.getCurrentFps();
        String label = "MV  |  " + fps + " FPS  |  " + time;

        int w = Math.max(136, client.textRenderer.getWidth(label) + 24);
        int h = 20;
        setBounds(w, h);

        Render2DUtils.fillRoundedRect(context, 0, 0, w, h, 10, 0xF0090610);
        context.fill(12, h - 2, w - 12, h - 1, accentColor);
        int tx = (w - client.textRenderer.getWidth(label)) / 2;
        context.drawText(client.textRenderer, label, tx, 6, textColor, false);
    }
}
