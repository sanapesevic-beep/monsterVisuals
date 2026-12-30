package su.magmaworld.monstervisuals.hud.elements;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import su.magmaworld.monstervisuals.MonsterVisualsClient;
import su.magmaworld.monstervisuals.hud.HudElement;
import su.magmaworld.monstervisuals.hud.NotificationManager;
import su.magmaworld.monstervisuals.render.Render2DUtils;

import java.util.List;

public class NotificationsHudElement extends HudElement {
    public NotificationsHudElement(float x, float y, boolean enabled) {
        super("notifications", x, y, enabled);
    }

    @Override
    public void render(DrawContext context, MinecraftClient client, float tickDelta, int accentColor, int bgColor, int textColor) {
        List<NotificationManager.Notification> list = MonsterVisualsClient.notifications().active();
        if (list.isEmpty()) {
            setBounds(120, 16);
            return;
        }

        long now = System.currentTimeMillis();
        int yPos = 0;
        int maxW = 140;

        for (NotificationManager.Notification n : list) {
            String line = n.title() + ": " + n.message();
            int rowW = Math.max(130, client.textRenderer.getWidth(line) + 16);
            maxW = Math.max(maxW, rowW);
            int rowH = 22;

            Render2DUtils.fillRoundedRect(context, 0, yPos, rowW, rowH, 5, bgColor);
            float rem = 1f - n.progress(now);
            context.fill(0, yPos + rowH - 2, Math.round(rowW * rem), yPos + rowH, accentColor);
            context.drawText(client.textRenderer, line, 7, yPos + 6, textColor, false);
            yPos += rowH + 4;
        }
        setBounds(maxW, yPos);
    }
}
